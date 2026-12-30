#!/usr/bin/env python3
"""Podcast-first Myanmar media discovery; catalogs verified direct links only."""
import hashlib, ipaddress, json, logging, os, re, socket, time
from datetime import datetime, timezone
from urllib.parse import urljoin, urlparse, urldefrag, quote_plus
import feedparser, requests, firebase_admin
from bs4 import BeautifulSoup
from ddgs import DDGS
from dotenv import load_dotenv
from firebase_admin import credentials, firestore
from google import genai
from google.genai import types

load_dotenv()
logging.basicConfig(level=os.getenv("LOG_LEVEL", "INFO"), format="%(asctime)s %(levelname)s %(message)s")
log = logging.getLogger("myanmar-audio-fetcher")
MODEL = os.getenv("GEMINI_MODEL", "gemini-3.5-flash-lite")
COLLECTION = os.getenv("FIRESTORE_COLLECTION", "media_catalog")
MAX_RESULTS = max(1, min(int(os.getenv("MAX_RESULTS_PER_QUERY", "8")), 20))
MAX_PAGES = max(1, min(int(os.getenv("MAX_PAGES_PER_RUN", "35")), 100))
DELAY = max(1.0, min(float(os.getenv("REQUEST_DELAY_SECONDS", "2")), 15.0))
EXT = {".mp3":"MP3", ".mp4":"MP4", ".pdf":"PDF", ".epub":"EPUB"}
MIME = {
 ".mp3":{"audio/mpeg","audio/mp3","audio/x-mpeg","application/octet-stream"},
 ".mp4":{"video/mp4","application/mp4","application/octet-stream"},
 ".pdf":{"application/pdf","application/octet-stream"},
 ".epub":{"application/epub+zip","application/zip","application/octet-stream"}}
CATEGORIES = ["Podcast","Audiobook","Story","Novel","Horror","Music","Dhamma","Other"]
PODCAST_WORDS = ("podcast","pod cast","ပေါ့ဒ်ကတ်","အသံအစီအစဉ်","စကားဝိုင်း")
QUERIES = [
 '"မြန်မာ podcast" mp3','"Myanmar podcast" audio mp3','"Burmese podcast" listen',
 '"မြန်မာအသံ podcast" mp3','"မြန်မာ podcast" RSS','"Myanmar podcast" filetype:mp3',
 '"မြန်မာ audiobook" mp3','"မြန်မာ audio story" mp3','"မြန်မာ ဝတ္ထု အသံဖိုင်" mp3',
 '"မြန်မာ ပုံပြင်" mp3','"မြန်မာ သရဲ ပုံပြင်" mp3','"တရားတော်" mp3 မြန်မာ',
 '"မြန်မာ သီချင်း" mp3','Burmese audio podcast RSS','Myanmar audiobook mp3 direct',
 'Myanmar story audio mp3 direct','မြန်မာ စာအုပ် pdf epub','Myanmar ebook pdf epub']
HTTP = requests.Session()
HTTP.headers.update({"User-Agent":"MyanmarDigitalLibraryFetcher/1.0",
 "Accept":"text/html,application/rss+xml,application/xml,*/*;q=0.7"})

def safe_url(url):
    try:
        p=urlparse(url)
        if p.scheme!="https" or not p.hostname or p.username or p.password: return False
        host=p.hostname.rstrip(".").lower()
        if host=="localhost" or host.endswith((".local",".localhost")): return False
        try: ips=[ipaddress.ip_address(host)]
        except ValueError:
            ips=[ipaddress.ip_address(x[4][0]) for x in socket.getaddrinfo(host,p.port or 443,type=socket.SOCK_STREAM)]
        return bool(ips) and all(x.is_global and not x.is_multicast for x in ips)
    except Exception: return False

def clean_url(url):
    url,_=urldefrag((url or "").strip())
    return url if urlparse(url).scheme=="https" else ""

def ext_of(url):
    path=urlparse(url).path.lower()
    return next((e for e in EXT if path.endswith(e)),"")

def checked_request(url,method):
    current=url
    for _ in range(5):
        if not safe_url(current): return None
        try: r=HTTP.request(method,current,allow_redirects=False,timeout=(8,18),stream=True)
        except requests.RequestException: return None
        if r.is_redirect:
            loc=r.headers.get("Location"); r.close()
            if not loc: return None
            current=urljoin(current,loc); continue
        return r
    return None

def verify_file(url):
    ext=ext_of(url)
    if not ext: return False
    r=checked_request(url,"HEAD")
    if r is None: return False
    ok=r.status_code==200 and r.headers.get("Content-Type","").split(";",1)[0].strip().lower() in MIME[ext]
    r.close()
    return ok

def fetch_page(url):
    r=checked_request(url,"GET")
    if r is None: return ""
    try:
        if r.status_code!=200 or not safe_url(r.url): return ""
        data=bytearray()
        for chunk in r.iter_content(32768):
            data.extend(chunk)
            if len(data)>2_000_000: return ""
        return bytes(data).decode(r.encoding or "utf-8",errors="replace")
    except requests.RequestException: return ""
    finally: r.close()

def extract_links(page_url,html):
    soup=BeautifulSoup(html,"html.parser")
    page_title=soup.title.get_text(" ",strip=True) if soup.title else ""
    found={}
    for tag in soup.find_all(["a","audio","video","source"]):
        url=clean_url(urljoin(page_url,tag.get("href") or tag.get("src") or ""))
        if url and ext_of(url):
            label=tag.get("title") or tag.get("aria-label") or tag.get_text(" ",strip=True) or page_title
            found.setdefault(url,{"url":url,"title":label[:300]})
    if "<rss" in html[:6000].lower() or "<feed" in html[:6000].lower():
        feed=feedparser.parse(html)
        for entry in feed.entries:
            for enc in entry.get("enclosures",[]):
                url=clean_url(urljoin(page_url,enc.get("href","")))
                if url and ext_of(url):
                    found.setdefault(url,{"url":url,"title":entry.get("title",page_title)[:300]})
    return list(found.values())

def add_search_result(pages, href, title=""):
    url=clean_url(href)
    if url and safe_url(url):
        pages.setdefault(url, title or "")

def bing_rss_search(query):
    """Use Bing's public RSS endpoint as a fallback independent of DDGS engines."""
    endpoint="https://www.bing.com/search?format=rss&q="+quote_plus(query)
    try:
        response=HTTP.get(endpoint,timeout=(8,18),allow_redirects=False)
        if response.is_redirect:
            location=urljoin(endpoint,response.headers.get("Location",""))
            response.close()
            if not safe_url(location): return []
            response=HTTP.get(location,timeout=(8,18),allow_redirects=False)
        if response.status_code!=200: return []
        parsed=feedparser.parse(response.content)
        return [(entry.get("link",""),entry.get("title","")) for entry in parsed.entries]
    except Exception as exc:
        log.warning("Bing RSS fallback failed (%s): %s",query,exc)
        return []
    finally:
        try: response.close()
        except Exception: pass

def search_pages():
    pages={}
    # Pin individual DDGS backends: the default "auto" aggregator also contacts
    # optional engines (including Wikipedia) that may fail DNS/rate limits and
    # abort an otherwise useful search response.
    backends=[x.strip() for x in os.getenv("SEARCH_BACKENDS","bing,yahoo").split(",") if x.strip()]
    for i,q in enumerate(QUERIES):
        query_hits=0
        for backend in backends:
            try:
                with DDGS(timeout=15) as search:
                    results=search.text(q,region="wt-wt",max_results=MAX_RESULTS,backend=backend) or []
                count=0
                for item in results:
                    before=len(pages)
                    add_search_result(pages,item.get("href",""),item.get("title",""))
                    if len(pages)>before: count+=1
                query_hits+=count
                log.info("Search backend=%s query=%r results=%d",backend,q,count)
            except Exception as exc:
                log.warning("Search backend=%s failed (%s): %s",backend,q,exc)
            time.sleep(DELAY)
        # Bing RSS provides a second route when both DDGS backends return no
        # usable pages for a query. It uses the same public search index, no key.
        if query_hits==0:
            for href,title in bing_rss_search(q):
                add_search_result(pages,href,title)
            log.info("Bing RSS fallback query=%r total_unique_pages=%d",q,len(pages))
        if len(pages)>=MAX_PAGES: break
        time.sleep(DELAY)
    log.info("Search complete: unique_pages=%d backends=%s",len(pages),",".join(backends))
    return list(pages.items())[:MAX_PAGES]

def fallback(title,url):
    t=(title+" "+url).lower()
    if "podcast" in t or any(x in t for x in PODCAST_WORDS): cat="Podcast"
    elif any(x in t for x in ("သရဲ","horror","ghost")): cat="Horror"
    elif any(x in t for x in ("audiobook","အသံစာအုပ်")): cat="Audiobook"
    elif any(x in t for x in ("ဝတ္ထု","novel")): cat="Novel"
    elif any(x in t for x in ("ပုံပြင်","story")): cat="Story"
    elif any(x in t for x in ("တရား","ဓမ္မ","dhamma")): cat="Dhamma"
    elif any(x in t for x in ("သီချင်း","music","song")): cat="Music"
    else: cat="Other"
    return {"title":re.sub(r"\s+"," ",title).strip()[:240] or urlparse(url).path.rsplit("/",1)[-1],
            "category":cat,"sub_category":"Podcast" if cat=="Podcast" else "","author_or_artist":""}

def classify(ai,title,url):
    base=fallback(title,url)
    prompt=("Classify this verified Myanmar media file. Return JSON only with keys title, category, "
      "sub_category, author_or_artist. Allowed categories: "+", ".join(CATEGORIES)+
      ". Podcast is priority when source indicates a podcast/audio discussion. Preserve Burmese Unicode. "
      "Never invent title or creator; use empty string if unknown. Use only supplied title and URL; "
      "if uncertain choose Other.\nSource title: "+title+"\nDirect URL: "+url)
    try:
        res=ai.models.generate_content(model=MODEL,contents=prompt,
          config=types.GenerateContentConfig(temperature=0.1,response_mime_type="application/json"))
        obj=json.loads(res.text or "{}")
        cat=obj.get("category","Other")
        if cat not in CATEGORIES: cat="Other"
        creator=str(obj.get("author_or_artist") or "").strip()[:160]
        if creator and creator.casefold() not in (title+" "+url).casefold(): creator=""
        return {"title":str(obj.get("title") or base["title"]).strip()[:240],"category":cat,
          "sub_category":str(obj.get("sub_category") or "").strip()[:120],"author_or_artist":creator}
    except Exception as exc:
        log.warning("Gemini failed; fallback labels used: %s",exc)
        return base

def get_firestore():
    raw=os.getenv("FIREBASE_SERVICE_ACCOUNT_JSON","").strip()
    if not raw: raise RuntimeError("Missing FIREBASE_SERVICE_ACCOUNT_JSON.")
    try: info=json.loads(raw)
    except json.JSONDecodeError as exc: raise RuntimeError("Firebase secret must be valid JSON.") from exc
    try: app=firebase_admin.get_app()
    except ValueError: app=firebase_admin.initialize_app(credentials.Certificate(info))
    return firestore.client(app=app)

def main():
    key=os.getenv("GEMINI_API_KEY","").strip()
    if not key: raise RuntimeError("Missing GEMINI_API_KEY.")
    db=get_firestore(); ai=genai.Client(api_key=key)
    pages=search_pages()
    log.info("%d pages found; podcast queries were searched first.",len(pages))
    seen=set(); checked=0; saved=0
    for page_url,search_title in pages:
        html=fetch_page(page_url); time.sleep(DELAY)
        if not html: continue
        for item in extract_links(page_url,html):
            url=item["url"]
            if url in seen: continue
            seen.add(url); checked+=1
            if not verify_file(url): continue
            meta=classify(ai,item["title"] or search_title,url)
            record={"title":meta["title"],"category":meta["category"],
              "sub_category":meta["sub_category"],"author_or_artist":meta["author_or_artist"],
              "file_type":EXT[ext_of(url)],"direct_url":url,"source_domain":urlparse(url).hostname or "",
              "created_at":datetime.now(timezone.utc).isoformat()}
            doc_id=hashlib.sha256(url.encode("utf-8")).hexdigest()
            ref=db.collection(COLLECTION).document(doc_id)
            try:
                if not ref.get().exists:
                    ref.create(record); saved+=1
                    log.info("Saved [%s] %s",record["category"],record["title"])
                else: log.info("Duplicate skipped: %s",url)
            except Exception as exc: log.warning("Firestore write failed: %s",exc)
            time.sleep(DELAY)
    log.info("Done: pages=%d files_checked=%d new_records=%d",len(pages),checked,saved)

if __name__=="__main__":
    try: main()
    except KeyboardInterrupt: log.warning("Stopped."); raise SystemExit(130)
    except Exception: log.exception("Fetcher failed."); raise SystemExit(1)
