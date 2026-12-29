package com.protvlive.app

import android.content.Context
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

data class Channel(val id: Int, val name: String, val category: String,
                   val kind: String, val url: String, val note: String,
                   val country: String = "WORLD",   // PK / IN / WORLD (Step 2)
                   val yt: String = "", val avatar: String = "",
                   val playlist: String = "")  // v2.3: web series official playlist

/**
 * Step 5 — Remote config with fallback:
 * 1) Agar server par nayi valid list mile to cache file mein save, app baghair update ke fresh.
 * 2) Server down / internet na ho / list kharab ho to cache, warna app ke andar wali bundled list.
 * REMOTE_URL abhi khali hai: hosting abhi decide nahi hui, is liye koi jhoota server nahi dala.
 * Jab channels.json kisi asal HTTPS jagah par rakha jaye, sirf ye aik line badalni hai.
 */
object Channels {
    const val REMOTE_URL = ""   // e.g. "https://example.com/pro-tv-live/channels.json"
    private var cache: List<Channel>? = null
    var activeVersion: Int = 0; private set
    var activeSource: String = "bundled"; private set   // bundled / cache / remote

    private fun parse(text: String): Pair<Int, List<Channel>> {
        val root = JSONObject(text)
        val version = root.optInt("version", 0)
        val arr = root.getJSONArray("channels")
        val list = ArrayList<Channel>(arr.length())
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            list.add(Channel(o.getInt("id"), o.getString("name"), o.getString("category"),
                o.getString("kind"), o.optString("url"), o.optString("note"),
                o.optString("country", "WORLD"), o.optString("yt"), o.optString("avatar"),
                o.optString("playlist")))
        }
        // Validation: kharab/adhuri list kabhi active nahi hogi
        require(version > 0) { "version missing" }
        require(list.size >= 50) { "list too small" }
        require(list.map { it.id }.distinct().size == list.size) { "duplicate ids" }
        require(list.all { it.url.isBlank() || it.url.startsWith("https://") }) { "non-https url" }
        require(list.all { it.kind in setOf("LIVE", "VIDEOS", "GUIDE") }) { "bad kind" }
        return version to list
    }

    private fun cacheFile(ctx: Context) = File(ctx.filesDir, "channels_remote.json")

    fun load(ctx: Context): List<Channel> {
        cache?.let { return it }
        val bundledText = ctx.assets.open("channels.json").bufferedReader().use { it.readText() }
        val (bundledVersion, bundled) = parse(bundledText)
        var bestVersion = bundledVersion; var best = bundled; var source = "bundled"
        try {
            val f = cacheFile(ctx)
            if (f.exists()) {
                val (v, list) = parse(f.readText())
                if (v > bestVersion) { bestVersion = v; best = list; source = "cache" }
            }
        } catch (e: Exception) { /* kharab cache ignore, bundled chalegi */ }
        activeVersion = bestVersion; activeSource = source; cache = best
        return best
    }

    /** Background mein server se nayi list; result callback main thread par caller sambhale. */
    fun fetchRemote(ctx: Context, onDone: (Boolean, String) -> Unit) {
        if (REMOTE_URL.isBlank()) { onDone(false, "no-server"); return }
        Thread {
            try {
                val conn = URL(REMOTE_URL).openConnection() as HttpURLConnection
                conn.connectTimeout = 8000; conn.readTimeout = 8000
                conn.setRequestProperty("User-Agent", "ProTVLive/0.6")
                if (conn.responseCode != 200) { onDone(false, "http-${conn.responseCode}"); return@Thread }
                val text = conn.inputStream.bufferedReader().use { it.readText() }
                val (version, list) = parse(text)
                if (version <= activeVersion) { onDone(false, "up-to-date"); return@Thread }
                cacheFile(ctx).writeText(text)
                cache = list; activeVersion = version; activeSource = "remote"
                onDone(true, "updated-v$version")
            } catch (e: Exception) {
                onDone(false, "offline-or-error")   // fallback: cache/bundled waisi ki waisi
            }
        }.start()
    }

    fun categories(list: List<Channel>): List<String> =
        list.map { it.category }.distinct()
}
