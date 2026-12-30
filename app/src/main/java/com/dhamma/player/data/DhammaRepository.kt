package com.dhamma.player.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import org.jsoup.Jsoup
import java.net.URI
import java.util.Locale

class DhammaRepository(context: Context) {
    private val app = context.applicationContext
    private val prefs = app.getSharedPreferences("dhamma_cache", Context.MODE_PRIVATE)
    private val timeoutMs = 25_000

    private fun directoryUrl(): String = app.assets.open("sayadaws_catalog.json").bufferedReader().use {
        JSONObject(it.readText()).getString("directory_url")
    }

    suspend fun getSayadaws(): List<Sayadaw> = withContext(Dispatchers.IO) {
        val cached = readCache()
        if (cached.isNotEmpty()) return@withContext cached
        runCatching { scrapeSayadaws() }.getOrDefault(emptyList())
    }

    suspend fun refreshSayadaws(): List<Sayadaw> = withContext(Dispatchers.IO) {
        scrapeSayadaws()
    }

    private fun scrapeSayadaws(): List<Sayadaw> {
        val base = directoryUrl()
        val doc = Jsoup.connect(base).userAgent("Mozilla/5.0 (Linux; Android 10) AppleWebKit/537.36 Chrome/120 Mobile Safari/537.36")
            .timeout(timeoutMs).get()
        val found = linkedMapOf<String, Sayadaw>()
        doc.select("a[href]").forEach { a ->
            val url = a.absUrl("href").ifBlank { resolve(base, a.attr("href")) }
            val path = runCatching { URI(url).path.orEmpty() }.getOrDefault("")
            val title = a.text().replace(Regex("\\s+"), " ").trim()
            if (path.lowercase(Locale.ROOT).endsWith(".htm") && title.isNotBlank() &&
                !title.equals("click here", true) && url.substringBefore("?") != base.substringBefore("?")) {
                found.putIfAbsent(url, Sayadaw(title, url))
            }
        }
        return found.values.toList().also { if (it.isNotEmpty()) writeCache(it) }
    }

    suspend fun getTracks(sayadaw: Sayadaw): List<DhammaTrack> = withContext(Dispatchers.IO) {
        val doc = Jsoup.connect(sayadaw.pageUrl).userAgent("Mozilla/5.0").timeout(timeoutMs).get()
        val tracks = linkedMapOf<String, DhammaTrack>()
        doc.select("a[href], audio[src], source[src]").forEach { node ->
            val attribute = if (node.hasAttr("href")) "href" else "src"
            val url = node.absUrl(attribute)
            val path = runCatching { URI(url).path.orEmpty() }.getOrDefault("")
            val mime = node.attr("type").lowercase(Locale.ROOT)
            val isAudio = path.lowercase(Locale.ROOT).endsWith(".mp3") ||
                path.lowercase(Locale.ROOT).endsWith(".m4a") ||
                path.lowercase(Locale.ROOT).endsWith(".ogg") ||
                mime.startsWith("audio/")
            if (url.startsWith("https://") && isAudio) {
                val title = node.text().replace(Regex("\\s+"), " ").trim()
                    .ifBlank { path.substringAfterLast('/').substringBeforeLast('.').replace('-', ' ') }
                tracks.putIfAbsent(url, DhammaTrack(title, url))
            }
        }
        tracks.values.toList()
    }

    private fun readCache(): List<Sayadaw> = runCatching {
        val raw = prefs.getString("sayadaws_json", null) ?: return emptyList()
        val a = JSONArray(raw)
        (0 until a.length()).map { i -> a.getJSONObject(i).let { Sayadaw(it.getString("title"), it.getString("pageUrl")) } }
    }.getOrDefault(emptyList())

    private fun writeCache(items: List<Sayadaw>) {
        val a = JSONArray()
        items.forEach { a.put(JSONObject().put("title", it.title).put("pageUrl", it.pageUrl)) }
        prefs.edit().putString("sayadaws_json", a.toString()).putLong("updated_at", System.currentTimeMillis()).apply()
    }

    private fun resolve(base: String, path: String) = runCatching { URI(base).resolve(path).toString() }.getOrDefault(path)
}
