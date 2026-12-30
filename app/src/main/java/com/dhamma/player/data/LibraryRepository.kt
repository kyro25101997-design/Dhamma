package com.dhamma.player.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import org.jsoup.Jsoup
import org.jsoup.parser.Parser
import java.net.URI
import java.net.URLEncoder
import java.util.Locale

class LibraryRepository(context: Context) {
    private val app = context.applicationContext
    private val cacheFile = "direct_media_library.json"
    private val timeoutMs = 25_000

    private data class FeedSource(
        val name: String,
        val url: String = "",
        val appleId: String = "",
        val section: LibrarySection
    )

    private val feeds = listOf(
        FeedSource("Alin Sagar", "https://feeds.feedburner.com/alinnsagar", section = LibrarySection.AUDIOBOOK),
        FeedSource("Rodiobook", "https://anchor.fm/s/2472beb4/podcast/rss", section = LibrarySection.AUDIOBOOK),
        FeedSource("ညပုံပြင်", "https://anchor.fm/s/f16f79ac/podcast/rss", section = LibrarySection.HORROR),
        FeedSource("Myanmar Tales", "https://anchor.fm/s/46232d00/podcast/rss", section = LibrarySection.STORY),
        FeedSource("Burmese Wave", "https://anchor.fm/s/cbb7b134/podcast/rss", section = LibrarySection.PODCAST),
        FeedSource("K Sharing Audiobook", appleId = "1578826397", section = LibrarySection.AUDIOBOOK),
        FeedSource("Read By Su", appleId = "1567334258", section = LibrarySection.AUDIOBOOK),
        FeedSource("စာဖတ်ပြမယ် - Myanmar Audiobook", appleId = "1574862502", section = LibrarySection.AUDIOBOOK),
        FeedSource("Audiobooks by Ei Mya", appleId = "1522297791", section = LibrarySection.AUDIOBOOK),
        FeedSource("Audio Book Series", appleId = "1696463129", section = LibrarySection.AUDIOBOOK),
        FeedSource("Linyeik Taryar", "https://anchor.fm/s/65c29858/podcast/rss", section = LibrarySection.AUDIOBOOK),
        FeedSource("Burmese Podcast Nerd", "https://anchor.fm/s/354976d8/podcast/rss", section = LibrarySection.NOVEL),
        FeedSource("Brain Farts Myanmar Podcast", "https://anchor.fm/s/3d8e0a34/podcast/rss", section = LibrarySection.PODCAST),
        FeedSource("ညိုကီ FM", "https://anchor.fm/s/e96c2890/podcast/rss", section = LibrarySection.PODCAST),
        FeedSource("Knowledge Bank", "https://anchor.fm/s/1088e79bc/podcast/rss", section = LibrarySection.PODCAST),
        FeedSource("EHS Myanmar Monthly", "https://anchor.fm/s/4db23c64/podcast/rss", section = LibrarySection.PODCAST)
    )

    suspend fun loadCached(): List<LibraryItem> = withContext(Dispatchers.IO) {
        runCatching {
            val file = app.getFileStreamPath(cacheFile)
            if (!file.exists()) return@withContext emptyList()
            val array = JSONArray(file.readText())
            (0 until array.length()).mapNotNull { index ->
                val obj = array.optJSONObject(index) ?: return@mapNotNull null
                runCatching {
                    LibraryItem(
                        title = obj.getString("title"),
                        mediaUrl = obj.getString("mediaUrl"),
                        section = LibrarySection.valueOf(obj.getString("section")),
                        mediaType = MediaType.valueOf(obj.getString("mediaType")),
                        source = obj.optString("source"),
                        creator = obj.optString("creator"),
                        description = obj.optString("description"),
                        mimeType = obj.optString("mimeType"),
                        license = obj.optString("license")
                    )
                }.getOrNull()
            }
        }.getOrDefault(emptyList())
    }

    suspend fun refreshAll(): List<LibraryItem> = withContext(Dispatchers.IO) {
        val previous = loadCached()
        val collected = linkedMapOf<String, LibraryItem>()
        fun addAll(items: List<LibraryItem>) = items.forEach { item ->
            if (item.mediaUrl.startsWith("https://")) collected.putIfAbsent(item.mediaUrl, item)
        }

        addAll(scrapeDhammaDirectory("https://dhammadownload.com/AudioInMyanmar.htm", LibrarySection.DHAMMA_AUDIO))
        addAll(scrapeDhammaDirectory("https://dhammadownload.com/VideoInMyanmar.htm", LibrarySection.DHAMMA_VIDEO))
        addAll(scrapeDhammaDirectory("https://dhammadownload.com/eBook-Myanmar.htm", LibrarySection.EBOOK))
        addAll(scrapeWinMettaBooks())

        feeds.forEach { feed ->
            runCatching { addAll(scrapePodcast(feed)) }
        }
        addAll(scrapeCommonsMusic())
        addAll(scrapeAmoMusic())

        val result = collected.values.toList()
        if (result.isNotEmpty()) saveCache(result)
        if (result.isEmpty()) previous else result
    }

    private fun connect(url: String) = Jsoup.connect(url)
        .userAgent("Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 Chrome/124 Mobile Safari/537.36")
        .timeout(timeoutMs)
        .ignoreHttpErrors(true)

    private suspend fun scrapeDhammaDirectory(directoryUrl: String, section: LibrarySection): List<LibraryItem> {
        val root = runCatching { connect(directoryUrl).get() }.getOrNull() ?: return emptyList()
        val found = linkedMapOf<String, LibraryItem>()
        addDirectFiles(root, directoryUrl, section, "Dhamma Download", "", found)
        val pages = root.select("a[href]").mapNotNull { anchor ->
            val url = anchor.absUrl("href")
            val path = runCatching { URI(url).path.orEmpty() }.getOrDefault("")
            if (url.startsWith("https://dhammadownload.com/", true) &&
                path.lowercase(Locale.ROOT).endsWith(".htm") &&
                url.substringBefore("#") != directoryUrl.substringBefore("#")) {
                url to anchor.text().replace(Regex("\\s+"), " ").trim()
            } else null
        }.distinctBy { it.first }.take(280)

        // Keep the crawl bounded and polite; each directory links to the actual Sayadaw/topic pages.
        val gate = Semaphore(4)
        val pageItems = coroutineScope {
            pages.map { (pageUrl, pageTitle) ->
                async(Dispatchers.IO) {
                    gate.withPermit {
                        val pageFound = linkedMapOf<String, LibraryItem>()
                        runCatching {
                            val doc = connect(pageUrl).get()
                            addDirectFiles(doc, pageUrl, section, "Dhamma Download", pageTitle, pageFound)
                        }
                        pageFound.values.toList()
                    }
                }
            }.awaitAll().flatten()
        }
        return (found.values + pageItems).distinctBy { it.mediaUrl }
    }

    private fun addDirectFiles(
        doc: org.jsoup.nodes.Document,
        pageUrl: String,
        section: LibrarySection,
        source: String,
        creator: String,
        found: MutableMap<String, LibraryItem>
    ) {
        doc.select("a[href], audio[src], video[src], source[src]").forEach { node ->
            val attribute = if (node.hasAttr("href")) "href" else "src"
            val url = node.absUrl(attribute).ifBlank { return@forEach }
            if (!url.startsWith("https://")) return@forEach
            val mime = node.attr("type").ifBlank { guessMime(url) }
            val type = mediaType(url, mime) ?: return@forEach
            val rawTitle = node.text().replace(Regex("\\s+"), " ").trim()
            val title = rawTitle.ifBlank {
                runCatching { URI(url).path.substringAfterLast('/').substringBeforeLast('.') }
                    .getOrDefault("Media file")
            }
            found.putIfAbsent(url, LibraryItem(
                title = title,
                mediaUrl = url,
                section = if (type == MediaType.PDF) LibrarySection.EBOOK else section,
                mediaType = type,
                source = source,
                creator = creator,
                mimeType = mime
            ))
        }
    }

    private fun scrapePodcast(feed: FeedSource): List<LibraryItem> {
        val feedUrl = feed.url.ifBlank { discoverAppleFeed(feed.appleId) }
        if (feedUrl.isBlank()) return emptyList()
        val doc = connect(feedUrl).parser(Parser.xmlParser()).get()
        val result = mutableListOf<LibraryItem>()
        doc.select("item").forEach { item ->
            val enclosure = item.selectFirst("enclosure[url]")
            val mediaUrl = enclosure?.attr("url").orEmpty()
                .ifBlank { item.selectFirst("media|content[url]")?.attr("url").orEmpty() }
            if (!mediaUrl.startsWith("https://")) return@forEach
            val mime = enclosure?.attr("type").orEmpty().ifBlank { guessMime(mediaUrl) }
            val type = mediaType(mediaUrl, mime) ?: return@forEach
            if (type == MediaType.PDF || type == MediaType.VIDEO) return@forEach
            val title = item.selectFirst("title")?.text()?.trim().orEmpty().ifBlank { "Podcast episode" }
            val description = item.selectFirst("description")?.text()?.trim().orEmpty()
            val creator = item.selectFirst("author")?.text()?.trim().orEmpty()
                .ifBlank { feed.name }
            result += LibraryItem(
                title = title,
                mediaUrl = mediaUrl,
                section = classifyPodcast(feed.section, title, description),
                mediaType = MediaType.AUDIO,
                source = feed.name,
                creator = creator,
                description = description,
                mimeType = mime
            )
        }
        return result
    }

    private fun discoverAppleFeed(id: String): String {
        if (id.isBlank()) return ""

        // Apple Podcasts availability differs by storefront. Try several public
        // storefronts so a show listed in SG/UK/AU is not silently treated as empty.
        val storefronts = listOf("us", "sg", "gb", "au", "ca")
        for (country in storefronts) {
            val feedUrl = runCatching {
                val endpoint = "https://itunes.apple.com/lookup?id=$id&entity=podcast&country=$country"
                val response = connect(endpoint)
                    .ignoreContentType(true)
                    .header("Accept", "application/json")
                    .execute()
                if (response.statusCode() !in 200..299) return@runCatching ""
                val json = JSONObject(response.body())
                val results = json.optJSONArray("results") ?: return@runCatching ""
                for (index in 0 until results.length()) {
                    val candidate = results.optJSONObject(index)?.optString("feedUrl").orEmpty()
                    if (candidate.startsWith("https://")) return@runCatching candidate
                }
                ""
            }.getOrDefault("")
            if (feedUrl.isNotBlank()) return feedUrl
        }
        return ""
    }

    private fun classifyPodcast(default: LibrarySection, title: String, description: String): LibrarySection {
        val text = (title + " " + description).lowercase()
        return when {
            listOf("သရဲ", "တစ္ဆေ", "ဂမ္ဘီရ", "စုန်း", "ကြောက်စရာ", "horror", "ghost").any(text::contains) -> LibrarySection.HORROR
            listOf("ကလေးပုံပြင်", "အိပ်ယာဝင်", "ပုံပြင်", "myanmar tales", "kids story").any(text::contains) -> LibrarySection.STORY
            listOf("ဝတ္ထု", "အချစ်ဝတ္ထု", "ဝတ္ထုတို", "novel").any(text::contains) -> LibrarySection.NOVEL
            else -> default
        }
    }

    private fun scrapeWinMettaBooks(): List<LibraryItem> {
        val rootUrl = "https://app.winmetta.org/en/dhamma-library/"
        val root = runCatching { connect(rootUrl).get() }.getOrNull() ?: return emptyList()
        val pages = root.select("a[href]").map { it.absUrl("href") }
            .filter { it.startsWith("https://app.winmetta.org/") && it.contains("dhamma-library") }
            .distinct().take(100)
        val docs = mutableListOf<Pair<String, org.jsoup.nodes.Document>>()
        docs += rootUrl to root
        pages.forEach { url -> runCatching { docs += url to connect(url).get() } }
        val found = linkedMapOf<String, LibraryItem>()
        docs.forEach { (pageUrl, doc) ->
            addDirectFiles(doc, pageUrl, LibrarySection.EBOOK, "WIN METTA", "", found)
        }
        return found.values.toList()
    }

    private fun scrapeAmoMusic(): List<LibraryItem> {
        val pageUrl = "https://www.archivodemusicaoriginal.com/myanmar"
        val doc = runCatching { connect(pageUrl).get() }.getOrNull() ?: return emptyList()
        val found = linkedMapOf<String, LibraryItem>()
        addDirectFiles(doc, pageUrl, LibrarySection.MUSIC, "Myanmar Music Archive", "", found)
        return found.values
            .filter { it.mediaType == MediaType.AUDIO }
            .map { it.copy(license = "Creative Commons archive; non-commercial use only") }
    }

    private fun scrapeCommonsMusic(): List<LibraryItem> {
        val searches = listOf("Myanmar traditional music filetype:audio", "Burmese traditional song filetype:audio")
        val found = linkedMapOf<String, LibraryItem>()
        searches.forEach { query ->
            runCatching {
                val encoded = URLEncoder.encode(query, "UTF-8")
                val api = "https://commons.wikimedia.org/w/api.php?action=query&generator=search&gsrsearch=$encoded&gsrnamespace=6&gsrlimit=50&prop=imageinfo&iiprop=url%7Cextmetadata&format=json"
                val body = connect(api).ignoreContentType(true).execute().body()
                val pages = JSONObject(body).optJSONObject("query")?.optJSONObject("pages") ?: return@runCatching
                val keys = pages.keys()
                while (keys.hasNext()) {
                    val page = pages.optJSONObject(keys.next()) ?: continue
                    val info = page.optJSONArray("imageinfo")?.optJSONObject(0) ?: continue
                    val url = info.optString("url")
                    val licenseData = info.optJSONObject("extmetadata")
                    val license = licenseData?.optJSONObject("LicenseShortName")?.optString("value").orEmpty()
                    val allowed = license.contains("Public domain", true) ||
                        license.contains("CC0", true) ||
                        license.contains("CC BY", true) ||
                        license.contains("CC-BY", true)
                    if (!allowed || !url.startsWith("https://")) continue
                    val mime = guessMime(url)
                    if (mediaType(url, mime) != MediaType.AUDIO) continue
                    val artist = licenseData?.optJSONObject("Artist")?.optString("value").orEmpty()
                    found.putIfAbsent(url, LibraryItem(
                        title = page.optString("title").removePrefix("File:"),
                        mediaUrl = url,
                        section = LibrarySection.MUSIC,
                        mediaType = MediaType.AUDIO,
                        source = "Wikimedia Commons",
                        creator = artist,
                        mimeType = mime,
                        license = license
                    ))
                }
            }
        }
        return found.values.toList()
    }

    private fun mediaType(url: String, mime: String): MediaType? {
        val path = runCatching { URI(url).path.orEmpty().lowercase(Locale.ROOT) }.getOrDefault("")
        return when {
            path.endsWith(".mp3") || path.endsWith(".m4a") || path.endsWith(".m4b") ||
                path.endsWith(".ogg") || path.endsWith(".oga") || path.endsWith(".wav") ||
                path.endsWith(".flac") || mime.startsWith("audio/") -> MediaType.AUDIO
            path.endsWith(".mp4") || path.endsWith(".m4v") || path.endsWith(".webm") ||
                mime.startsWith("video/") -> MediaType.VIDEO
            path.endsWith(".pdf") || mime == "application/pdf" -> MediaType.PDF
            else -> null
        }
    }

    private fun guessMime(url: String): String {
        val path = runCatching { URI(url).path.orEmpty().lowercase(Locale.ROOT) }.getOrDefault("")
        return when {
            path.endsWith(".mp3") -> "audio/mpeg"
            path.endsWith(".m4a") || path.endsWith(".m4b") -> "audio/mp4"
            path.endsWith(".ogg") || path.endsWith(".oga") -> "audio/ogg"
            path.endsWith(".wav") -> "audio/wav"
            path.endsWith(".flac") -> "audio/flac"
            path.endsWith(".mp4") || path.endsWith(".m4v") -> "video/mp4"
            path.endsWith(".webm") -> "video/webm"
            path.endsWith(".pdf") -> "application/pdf"
            else -> ""
        }
    }

    private fun saveCache(items: List<LibraryItem>) {
        val array = JSONArray()
        items.forEach { item ->
            array.put(JSONObject()
                .put("title", item.title)
                .put("mediaUrl", item.mediaUrl)
                .put("section", item.section.name)
                .put("mediaType", item.mediaType.name)
                .put("source", item.source)
                .put("creator", item.creator)
                .put("description", item.description)
                .put("mimeType", item.mimeType)
                .put("license", item.license))
        }
        app.openFileOutput(cacheFile, Context.MODE_PRIVATE).bufferedWriter().use { it.write(array.toString()) }
    }
}
