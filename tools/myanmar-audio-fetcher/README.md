# Myanmar Digital Library — Free Auto-Fetcher

A daily media discovery job that searches Burmese audio podcasts first, then audiobooks, stories, novels, horror stories, Dhamma, music and documents. It stores metadata and direct media URLs in Firestore; it does not download or re-host media.

## Setup — free tiers

### 1. Gemini API key
1. Open https://aistudio.google.com/app/apikey
2. Sign in and create an API key.
3. Keep the key private. Do not commit it.
4. The default model is `gemini-3.5-flash-lite`, a current lightweight model suitable for classification and structured JSON output. Model availability and free quota depend on Google's current policy, region and account.

### 2. Firebase Firestore
1. Open https://console.firebase.google.com/ and create a Firebase project.
2. Choose Build → Firestore Database → Create database, using Native mode.
3. Use the Spark plan and check current quota and regional availability.
4. In Project settings → Service accounts, generate a private key JSON.
5. Keep this JSON secret. Never add it to GitHub as a file or commit it.

### 3. Add GitHub Actions secrets
In the Dhamma repository, go to Settings → Secrets and variables → Actions → New repository secret.

Add these two secrets:
- GEMINI_API_KEY — the key from Google AI Studio.
- FIREBASE_SERVICE_ACCOUNT_JSON — paste the entire service-account JSON contents as the secret value.

Optional Actions variables:
- GEMINI_MODEL (default `gemini-3.5-flash-lite`)
- FIRESTORE_COLLECTION (default media_catalog)
- MAX_RESULTS_PER_QUERY (default 8)
- MAX_PAGES_PER_RUN (default 35)
- REQUEST_DELAY_SECONDS (default 2)

### 4. Run the workflow
Open Actions → Myanmar Audio Podcast Auto-Fetcher → Run workflow. It also runs daily at 00:30 UTC, which is 07:00 Myanmar time.

## Firestore fields
Each new record contains:
- title
- category — Podcast, Audiobook, Story, Novel, Horror, Music, Dhamma or Other
- sub_category
- author_or_artist
- file_type — MP3, MP4, PDF or EPUB
- direct_url
- source_domain
- created_at — UTC ISO-8601 timestamp

The Firestore document ID is the SHA-256 hash of the direct URL, preventing duplicate URL records across runs.

## Validation and limitations
- Podcast-related Burmese search phrases are listed first and get priority.
- Only HTTPS links on public internet hosts are followed. Local/private network addresses are rejected, and redirects are checked hop by hop.
- A candidate must have an MP3/MP4/PDF/EPUB suffix, an HTTP HEAD response of exactly 200, and a matching Content-Type. Hosts that block HEAD or return generic MIME types will be skipped intentionally.
- Search engines can rate-limit or change results; this crawler is not exhaustive.
- Follow each website's terms, robots.txt, copyright and download permissions. Publicly reachable does not mean free to redistribute.
- The Python package formerly named duckduckgo-search has been renamed to ddgs; this project uses the maintained ddgs import.
- Gemini, Firestore and GitHub Actions have quotas and changing free-tier rules. No credit card is requested by this repository, but unlimited or permanently free use cannot be guaranteed.
- The crawler does not bypass logins, paywalls, DRM, anti-bot protections or access controls.

## Local run
Use Python 3.11 or newer. Install requirements.txt, copy .env.example to .env, add GEMINI_API_KEY and FIREBASE_SERVICE_ACCOUNT_JSON, then run: python auto_fetcher.py.
