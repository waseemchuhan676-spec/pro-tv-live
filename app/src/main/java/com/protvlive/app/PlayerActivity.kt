package com.protvlive.app

import android.app.Activity
import android.content.Intent
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.webkit.CookieManager
import android.webkit.WebResourceResponse
import android.view.Gravity
import android.view.KeyEvent
import android.view.View
import android.view.WindowManager
import android.content.pm.ActivityInfo
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.webkit.JavascriptInterface
import android.widget.*
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone
import org.json.JSONArray
import org.json.JSONObject

private data class Episode48(val vid: String, val title: String,
    val publishedMs: Long, val thumb: String)

class PlayerActivity : Activity() {
    private lateinit var web: WebView
    private var customView: View? = null
    private var customCallback: WebChromeClient.CustomViewCallback? = null
    private var curChannelId = -1
    private var curCategory = ""
    private var curLang = "English"

    override fun onCreate(s: Bundle?) {
        super.onCreate(s)
        AppFonts.init(this)
        val name = intent.getStringExtra("name") ?: "Channel"
        val url = intent.getStringExtra("url") ?: ""
        val note = intent.getStringExtra("note") ?: ""
        val kind = intent.getStringExtra("kind") ?: ""
        val lang = intent.getStringExtra("lang") ?: "English"
        val yt = intent.getStringExtra("yt") ?: ""
        val category = intent.getStringExtra("category") ?: ""
        val playlist = intent.getStringExtra("playlist") ?: ""
        // v2.6 Latest Movies: card tap par wahi film, channel ki
        // latest nahi. Embed band ho to official watch crop.
        val startVid = intent.getStringExtra("vid") ?: ""
        val startTitle = intent.getStringExtra("vidTitle") ?: ""
        val isWebSeries = category == "Web Series" && playlist.isNotBlank()
        val channelId = intent.getIntExtra("id", -1)
        curChannelId = channelId; curCategory = category; curLang = lang
        if (TvMode.isTv(this))
            requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
        fun t(ur: String, hi: String, en: String) = en
        fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
        fun roundBg(color: String, radius: Int = 16): GradientDrawable {
            val c = Color.parseColor(color)
            fun sh(v: Int, f: Float) = if (f >= 0f) (v + (255 - v) * f).toInt()
                else (v * (1f + f)).toInt()
            val light = Color.rgb(sh(Color.red(c), .18f), sh(Color.green(c), .18f), sh(Color.blue(c), .18f))
            val dark = Color.rgb(sh(Color.red(c), -.25f), sh(Color.green(c), -.25f), sh(Color.blue(c), -.25f))
            return GradientDrawable(GradientDrawable.Orientation.TL_BR,
                intArrayOf(light, c, dark)).apply { cornerRadius = dp(radius).toFloat() }
        }
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        // v1.4 ROOT CAUSE (Geo screenshot): v1.3 watchdog parent document
        // mein <video> dhoondta tha. Embed iframe cross-origin hai, wahan
        // video kabhi nahi milta, to watchdog khud working embed hata kar
        // m.youtube page load kar deta tha jo WebView mein tiny Android
        // icon + black screen ban jata tha. Ab: sirf iframe wrapper,
        // explicit 16:9 player height, koi destructive watchdog nahi.
        // Fallback sirf asal main-frame error par nocookie wrapper, phir
        // saaf message + official app button (tiny page auto-load nahi).
        // v1.5 (ARY screenshot "Video unavailable"): purana
        // /embed/live_stream?channel=ID tareeqa toot chuka hai — channel
        // live hota hai phir bhi embed "Video unavailable" deta hai.
        // Ab: channel tap (1 tap) -> background mein official /live page
        // se ASAL live video ID resolve + oEmbed se embed-allowed verify
        // -> /embed/VIDEO_ID autoplay (dusra tap nahi). Embed band ho ya
        // live na mile (masalan Neo) to official live page seedha app
        // ke andar bari screen par khulta hai, black/unavailable nahi.
        var embedPath = when {
            yt.isBlank() -> ""
            kind == "VIDEOS" -> "/embed/videoseries?list=UU${yt.drop(2)}&autoplay=1&mute=0&playsinline=1&rel=0&enablejsapi=1"
            else -> ""
        }
        val playUrl = if (url.contains("youtube.com/@") || url.contains("youtube.com/c/") ||
            url.contains("youtube.com/playlist"))
            url.replace("www.youtube.com", "m.youtube.com") else url
        var stage = 0
        var playing = false
        var officialMode = false
        var cropMode = false
        // v2.4: LIVE channel official site par (ARY Qtv) — video
        // full-width top crop. Madani jaisay channel official
        // YouTube live par hain, site down (522) error screen nahi.
        val genericLiveSite = kind == "LIVE" && yt.isBlank() &&
            !url.contains("youtube.com")
        // v2.7 Noor TV screenshot: GUIDE official site par video
        // chota, upar header/text. Ye single-live guide site hai,
        // Tamasha/Tapmad jaisi list/login guide nahi — is par bhi
        // ARY Qtv wala full-width top crop + sound autoplay.
        val guideVideoCrop = kind == "GUIDE" && name == "Noor TV"
        var ytFallbackDone = false
        var currentVid = ""
        var watchFallbackDone = false
        // v2.4 T-Series Bhakti 152-4: ye embed error kabhi
        // onError event bhejta hi nahi (ya listening se pehle aa
        // jata hai), is liye error screen ruk jati thi. Ab embed
        // playing signal na de to watchdog official watch crop
        // khud khol deta hai — sab VIDEOS/LIVE channels par.
        var embedGen = 0
        var embedPlaying = false
        var embedState = -99
        var embedExtensions = 0
        var renderEpisodes: () -> Unit = {}
        lateinit var statusRef: TextView
        // v2.0 (Sony SAB screenshot): country-block videos. Drama/
        // Sports list mein aisi video aaye to usay yaad kar lo (dobara
        // list mein na aaye), list se hatao aur agli available khud
        // chala do. Embed error par pehle official page try hota hai
        // (Har Pal Geo wahan chalta hai); skip sirf tab jab official
        // page bhi country-unavailable bole.
        val is48Category = kind == "VIDEOS" && yt.isNotBlank() &&
            (category == "Drama Pakistan" || category == "Drama India" ||
             category == "Sports Highlights")
        val blockedPrefs = getSharedPreferences("protv", MODE_PRIVATE)
        val blockedVids = (blockedPrefs.getStringSet("blocked_$yt", emptySet())
            ?: emptySet()).toMutableSet()
        val triedVids = mutableSetOf<String>()
        var episodes48: List<Episode48> = emptyList()
        var episodesLoaded = false
        var pendingSkip = false
        var lastUnavailableVid = ""
        var playEpisodeRef: (Episode48) -> Unit = {}
        fun dedupeEpisodes(list: List<Episode48>): List<Episode48> {
            // Screenshot mein aik hi title do dafa tha (alag video id,
            // dobara upload). Vid ke sath normalized title par bhi
            // dedupe — sab se nayi wali rakho.
            val seenVid = mutableSetOf<String>()
            val seenTitle = mutableSetOf<String>()
            return list.sortedByDescending { it.publishedMs }.filter { ep ->
                val titleKey = ep.title.lowercase()
                    .replace(Regex("[^a-z0-9]"), "")
                ep.vid !in blockedVids && seenVid.add(ep.vid) &&
                    (titleKey.isBlank() || seenTitle.add(titleKey))
            }
        }
        fun handleUnavailable() {
            val vid = currentVid
            if (vid.isBlank() || vid == lastUnavailableVid) return
            lastUnavailableVid = vid
            blockedVids.add(vid)
            if (yt.isNotBlank()) blockedPrefs.edit()
                .putStringSet("blocked_$yt", blockedVids).apply()
            val oldList = episodes48
            episodes48 = dedupeEpisodes(oldList.filter { it.vid != vid })
            renderEpisodes()
            if (!is48Category && !isWebSeries) {
                statusRef.text = "This video is not available in your country. The channel owner has blocked it here — try another video or the official app/site button below."
                return
            }
            if (!episodesLoaded) {
                pendingSkip = true
                statusRef.text = "That video is not available in your country — skipping to the next available one…"
                return
            }
            val idx = oldList.indexOfFirst { it.vid == vid }
            val ordered = if (idx >= 0)
                oldList.drop(idx + 1) + oldList.take(idx) else oldList
            val next = ordered.firstOrNull {
                it.vid != vid && it.vid !in blockedVids && it.vid !in triedVids }
                ?: episodes48.firstOrNull { it.vid !in triedVids }
            if (next != null) {
                statusRef.text = "That video is not available in your country, so we skipped it. Playing the next available one…"
                playEpisodeRef(next)
            } else {
                statusRef.text = "These videos are not available in your country right now. The channel owner has blocked them here. Try another channel, or tap More episodes for the official list."
            }
        }
        var playerFrameRef: FrameLayout? = null
        fun wrapperHtml(host: String) =
            "<!DOCTYPE html><html><head><meta charset='utf-8'>" +
            "<meta name='viewport' content='width=device-width,initial-scale=1,maximum-scale=1'>" +
            "<style>html,body{margin:0;padding:0;width:100%;height:100%;background:#000;overflow:hidden}" +
            "#wrap{position:fixed;left:0;top:0;width:100%;height:100%}" +
            "iframe{position:absolute;left:0;top:0;width:100%;height:100%;border:0;display:block}</style></head>" +
            "<body><div id='wrap'><iframe id='yt' src='https://$host$embedPath' " +
            "allow='autoplay; encrypted-media; fullscreen; picture-in-picture' allowfullscreen></iframe></div>" +
            "<script>var f=document.getElementById('yt');" +
            "function cmd(c){try{f.contentWindow.postMessage(JSON.stringify({event:'command',func:c,args:''}),'*')}catch(e){}}" +
            "var timers=[],played=false;" +
            "window.addEventListener('message',function(e){try{var d=typeof e.data==='string'?JSON.parse(e.data):e.data;" +
            "if(d&&d.event==='onError'&&window.AndroidBridge)AndroidBridge.onEmbedError(String(d.info||d.data||''));" +
            "if(d&&d.event==='onStateChange'){if(d.info===1)played=true;" +
            "if(window.AndroidBridge&&AndroidBridge.onEmbedState)AndroidBridge.onEmbedState(d.info);" +
            "if(d.info===1||(d.info===2&&played))timers.forEach(clearTimeout)}" +
            "if(d&&d.event==='infoDelivery'&&d.info&&typeof d.info.playerState==='number'&&window.AndroidBridge&&AndroidBridge.onEmbedState)AndroidBridge.onEmbedState(d.info.playerState)}" +
            "catch(x){}});" +
            "function listen(){try{f.contentWindow.postMessage(JSON.stringify({event:'listening',id:1}),'*')}catch(e){}}" +
            "f.onload=function(){listen();[400,1000,2000,3500].forEach(function(t){setTimeout(listen,t)});" +
            "[300,900,1800,3200,5000].forEach(function(t){timers.push(setTimeout(function(){cmd('unMute');cmd('playVideo')},t))})};" +
            "</script></body></html>"
        // v1.8: official VIDEO page (watch/live) par sirf video area —
        // frame 16:9, WebView lamba + header-height upar shift (crop),
        // JS asal player position bhej kar shift theek kar deta hai.
        // Header/search/comments frame se bahar clip. List/guide page
        // par crop nahi (wahan list/login chahiye hota hai).
        fun setOfficialMode(on: Boolean, crop: Boolean = false) {
            officialMode = on
            cropMode = on && crop
            web.settings.useWideViewPort = on
            web.settings.loadWithOverviewMode = on
            val frameH = when {
                cropMode -> resources.displayMetrics.widthPixels * 9 / 16 + dp(4)
                on -> (resources.displayMetrics.heightPixels * if (kind == "GUIDE") 0.74 else 0.62).toInt()
                else -> resources.displayMetrics.widthPixels * 9 / 16
            }
            playerFrameRef?.layoutParams = LinearLayout.LayoutParams(-1, frameH)
            if (cropMode) {
                web.layoutParams = FrameLayout.LayoutParams(-1, frameH + dp(240))
                web.translationY = -dp(48).toFloat()
            } else {
                web.layoutParams = FrameLayout.LayoutParams(-1, -1)
                web.translationY = 0f
            }
        }
        fun loadOfficialPage(msg: String) {
            // LIVE channel ka official /live page bhi video page hai:
            // wahan bhi sirf video area. /videos list par crop nahi.
            // v2.4 ARY Qtv: official site ka video bhi full-width
            // top crop (header/khali jagah nahi), shift 0 se shuru.
            setOfficialMode(true, crop = YoutubeCrop.isVideoPage(playUrl) ||
                genericLiveSite || guideVideoCrop)
            if (genericLiveSite || guideVideoCrop) web.translationY = 0f
            statusRef.text = msg
            web.loadUrl(playUrl)
        }
        // v2.4 Madani: official site down ho (522 waghera) to error
        // screen kabhi nahi — official YouTube live khud khul jaye.
        fun loadYoutubeLiveFallback(): Boolean {
            if (ytFallbackDone) return false
            // v2.7 PTV Sports: official site error/block ho to
            // official handle ka live page crop mein (screenshot
            // par @PTVSPORTSOFFICIALpk verified handle dikha tha).
            val fb = when {
                yt.isNotBlank() -> "https://m.youtube.com/channel/$yt/live"
                name == "PTV Sports" ->
                    "https://m.youtube.com/@PTVSPORTSOFFICIALpk/live"
                else -> return false
            }
            ytFallbackDone = true
            setOfficialMode(true, crop = true)
            statusRef.text = "Official site is down right now — playing the official live stream instead…"
            web.loadUrl(fb)
            return true
        }
        // v1.7 (Har Pal Geo / ARY Films / StarPlus error 152-4): embed
        // region/disabled ho to error screen kabhi nahi — official
        // watch page app ke andar, autoplay attempt ke sath.
        fun loadOfficialWatch() {
            if (watchFallbackDone || currentVid.isBlank()) return
            watchFallbackDone = true
            setOfficialMode(true, crop = true)
            statusRef.text = "This video cannot play in the embedded player in this region. Playing from the official source — tap the video if it does not start."
            web.loadUrl("https://m.youtube.com/watch?v=$currentVid&autoplay=1")
        }
        fun loadEmbed(host: String) {
            setOfficialMode(false)
            embedGen++
            val gen = embedGen
            embedPlaying = false; embedState = -99; embedExtensions = 0
            web.loadDataWithBaseURL("https://$host", wrapperHtml(host), "text/html", "utf-8", null)
            // 152-4 jaisa error event na bhi aaye to 7s mein playing
            // signal na mile = official watch/live crop fallback.
            // Buffering (state 3) ho to 2 dafa 5s aur intezar.
            fun check() {
                web.postDelayed({
                    if (isFinishing || isDestroyed || gen != embedGen ||
                        officialMode || embedPlaying) return@postDelayed
                    if (embedState == 3 && embedExtensions < 2) {
                        embedExtensions++; check(); return@postDelayed
                    }
                    if (currentVid.isNotBlank()) {
                        if (kind == "LIVE") loadOfficialPage(
                            "Live stream is not playing in the embedded player. Official live page opened inside the app — tap play there.")
                        else loadOfficialWatch()
                    } else {
                        loadOfficialPage(
                            "This video cannot play in the embedded player here. Official page opened inside the app — tap a video there.")
                    }
                }, 7000)
            }
            check()
        }
        // Official /live page se asal live video ID + embed permission.
        // Return: videoId agar live hai AUR embed allowed hai, warna null.
        fun resolveLiveVideoId(): String? {
            return try {
                val conn = URL(url).openConnection() as HttpURLConnection
                conn.instanceFollowRedirects = true
                conn.connectTimeout = 8000; conn.readTimeout = 10000
                conn.setRequestProperty("User-Agent",
                    "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 Chrome/120 Safari/537.36")
                conn.setRequestProperty("Accept-Language", "en-US")
                val html = conn.inputStream.bufferedReader().use { r ->
                    val sb = StringBuilder(); val buf = CharArray(16384)
                    while (sb.length < 3000000) {
                        val n = r.read(buf); if (n < 0) break; sb.append(buf, 0, n)
                    }
                    sb.toString()
                }
                val vid = Regex("property=\"og:url\" content=\"[^\"]*v=([\\w-]{11})\"")
                    .find(html)?.groupValues?.get(1) ?: return null
                if (!html.contains("\"isLive\":true")) return null
                val oe = URL("https://www.youtube.com/oembed?url=https://www.youtube.com/watch?v=$vid&format=json")
                    .openConnection() as HttpURLConnection
                oe.connectTimeout = 6000; oe.readTimeout = 6000
                oe.setRequestProperty("User-Agent", "Mozilla/5.0")
                if (oe.responseCode == 200) vid else null
            } catch (e: Exception) { null }
        }
        // v1.6: VIDEOS channels (ARY/Geo Films, HUM, drama) — playlist
        // embed kabhi teaser/shorts ya unavailable deta tha. Ab official
        // RSS se latest asal episode/film (shorts/teaser/trailer/promo
        // skip) resolve + oEmbed embed-allowed verify -> 1 tap autoplay.
        fun resolveLatestVideoId(): String? {
            return try {
                val conn = URL("https://www.youtube.com/feeds/videos.xml?channel_id=$yt")
                    .openConnection() as HttpURLConnection
                conn.connectTimeout = 8000; conn.readTimeout = 10000
                conn.setRequestProperty("User-Agent", "Mozilla/5.0")
                val xml = conn.inputStream.bufferedReader().use { it.readText() }
                val entries = Regex("<entry>(.*?)</entry>", RegexOption.DOT_MATCHES_ALL)
                    .findAll(xml).mapNotNull { e ->
                        val vid = Regex("<yt:videoId>([\\w-]{11})</yt:videoId>")
                            .find(e.value)?.groupValues?.get(1) ?: return@mapNotNull null
                        val title = Regex("<title>([^<]+)</title>")
                            .find(e.value)?.groupValues?.get(1)?.lowercase() ?: ""
                        vid to title
                    }.toList()
                val bad = listOf("#shorts", "#short", "teaser", "trailer", "promo", "recap", "coming soon", "preview", "announcement")
                val candidates = entries.filter { (_, t) -> bad.none { t.contains(it) } }
                    .ifEmpty { entries }
                for ((vid, _) in candidates.filter { it.first !in blockedVids }.take(15)) {
                    try {
                        val oe = URL("https://www.youtube.com/oembed?url=https://www.youtube.com/watch?v=$vid&format=json")
                            .openConnection() as HttpURLConnection
                        oe.connectTimeout = 6000; oe.readTimeout = 6000
                        oe.setRequestProperty("User-Agent", "Mozilla/5.0")
                        if (oe.responseCode == 200) return vid
                    } catch (e: Exception) { }
                }
                null
            } catch (e: Exception) { null }
        }

        // v2.3 web series: official playlist RSS se episodes (playlist
        // order), title mein episode number ho to usi tartib mein
        // (kuch playlists reverse hoti hain — Cheaters/Phir Youn).
        fun episodeSortKey(title: String): Pair<Int, Int>? {
            val t = title.lowercase()
            if (t.contains("last episode")) return 1 to 999
            Regex("s(\\d{1,2})\\s*e(\\d{1,3})").find(t)?.let {
                return it.groupValues[1].toInt() to it.groupValues[2].toInt() }
            Regex("(?:episode|ep)\\s*#?\\s*0*(\\d{1,3})").find(t)?.let {
                return 1 to it.groupValues[1].toInt() }
            val words = mapOf("one" to 1, "two" to 2, "three" to 3, "four" to 4,
                "five" to 5, "six" to 6, "seven" to 7, "eight" to 8, "nine" to 9,
                "ten" to 10, "eleven" to 11, "twelve" to 12)
            Regex("episode\\s+(one|two|three|four|five|six|seven|eight|nine|ten|eleven|twelve)")
                .find(t)?.let { return 1 to (words[it.groupValues[1]] ?: 0) }
            return null
        }
        fun sortEpisodes(list: List<Episode48>): List<Episode48> {
            val keyed = list.map { it to episodeSortKey(it.title) }
            val withKey = keyed.count { it.second != null }
            if (withKey < 2 || withKey * 2 < list.size) return list
            return keyed.sortedWith(compareBy(
                { it.second?.first ?: 99 }, { it.second?.second ?: 999 }))
                .map { it.first }
        }
        fun fetchPlaylistEpisodes(): List<Episode48> {
            repeat(2) { attempt ->
                try {
                    val conn = URL("https://www.youtube.com/feeds/videos.xml?playlist_id=$playlist")
                        .openConnection() as HttpURLConnection
                    conn.connectTimeout = 8000; conn.readTimeout = 10000
                    conn.setRequestProperty("User-Agent", "Mozilla/5.0")
                    if (conn.responseCode != 200) throw Exception("http")
                    val xml = conn.inputStream.bufferedReader().use { it.readText() }
                    val fmt = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssXXX", Locale.US)
                    fmt.timeZone = TimeZone.getTimeZone("UTC")
                    val eps = Regex("<entry>(.*?)</entry>", RegexOption.DOT_MATCHES_ALL)
                        .findAll(xml).mapNotNull { e ->
                            val vid = Regex("<yt:videoId>([\\w-]{11})</yt:videoId>")
                                .find(e.value)?.groupValues?.get(1) ?: return@mapNotNull null
                            var title = Regex("<title>([^<]+)</title>")
                                .find(e.value)?.groupValues?.get(1) ?: return@mapNotNull null
                            title = android.text.Html.fromHtml(title,
                                android.text.Html.FROM_HTML_MODE_LEGACY).toString().trim()
                            val pubMs = try { fmt.parse(Regex("<published>([^<]+)</published>")
                                .find(e.value)?.groupValues?.get(1) ?: "")?.time ?: 0L }
                                catch (ex: Exception) { 0L }
                            val thumb = Regex("<media:thumbnail url=\"([^\"]+)\"")
                                .find(e.value)?.groupValues?.get(1)
                                ?: "https://i.ytimg.com/vi/$vid/mqdefault.jpg"
                            Episode48(vid, title, pubMs, thumb)
                        }.toList()
                    if (eps.isNotEmpty()) {
                        val seen = mutableSetOf<String>()
                        val clean = eps.filter { it.vid !in blockedVids && seen.add(it.vid) }
                        return sortEpisodes(clean.ifEmpty { eps })
                    }
                } catch (e: Exception) {
                    if (attempt == 0) try { Thread.sleep(1200) } catch (x: Exception) { }
                }
            }
            return emptyList()
        }
        lateinit var loadStage: (Int) -> Unit
        loadStage = { st ->
            stage = st; playing = false
            when {
                st == 2 -> loadOfficialPage(
                    "Opening the official page inside the app…")
                kind == "LIVE" && yt.isNotBlank() && st == 0 -> {
                    setOfficialMode(false)
                    statusRef.text = "Starting live stream…"
                    Thread {
                        val vid = resolveLiveVideoId()
                        runOnUiThread {
                            if (isFinishing || isDestroyed) return@runOnUiThread
                            if (vid != null) {
                                currentVid = vid; watchFallbackDone = false
                                embedPath = "/embed/$vid?autoplay=1&mute=0&playsinline=1&rel=0&enablejsapi=1"
                                statusRef.text = "Live stream starting…"
                                loadEmbed("www.youtube.com")
                            } else {
                                loadOfficialPage("This channel does not allow in-app embedding or is not live right now. Official live page opened inside the app — tap play there.")
                            }
                        }
                    }.start()
                }
                isWebSeries && st == 0 -> {
                    // 1 tap: pehli episode khud chalegi, list neeche.
                    setOfficialMode(false)
                    statusRef.text = "Starting first episode…"
                    Thread {
                        val eps = fetchPlaylistEpisodes()
                        var firstVid: String? = null
                        for (ep in eps) {
                            if (ep.vid in blockedVids) continue
                            try {
                                val oe = URL("https://www.youtube.com/oembed?url=https://www.youtube.com/watch?v=${ep.vid}&format=json")
                                    .openConnection() as HttpURLConnection
                                oe.connectTimeout = 6000; oe.readTimeout = 6000
                                oe.setRequestProperty("User-Agent", "Mozilla/5.0")
                                if (oe.responseCode == 200) { firstVid = ep.vid; break }
                            } catch (e: Exception) { }
                        }
                        runOnUiThread {
                            if (isFinishing || isDestroyed) return@runOnUiThread
                            if (eps.isNotEmpty()) {
                                episodes48 = eps; episodesLoaded = true
                                renderEpisodes()
                            }
                            if (firstVid != null) {
                                currentVid = firstVid; watchFallbackDone = false
                                embedPath = "/embed/$firstVid?autoplay=1&mute=0&playsinline=1&rel=0&enablejsapi=1"
                                statusRef.text = "First episode starting… Episodes list below."
                                renderEpisodes()
                                loadEmbed("www.youtube.com")
                            } else {
                                // RSS na mile to official playlist embed:
                                // pehli episode wahi se chalegi, error nahi.
                                embedPath = "/embed/videoseries?list=$playlist&autoplay=1&mute=0&playsinline=1&rel=0&enablejsapi=1"
                                statusRef.text = "Starting from the official playlist…"
                                loadEmbed("www.youtube.com")
                            }
                        }
                    }.start()
                }
                kind == "VIDEOS" && yt.isNotBlank() && st == 0 &&
                    startVid.isNotBlank() -> {
                    setOfficialMode(false)
                    currentVid = startVid; watchFallbackDone = false
                    statusRef.text = if (startTitle.isNotBlank())
                        "Starting: $startTitle" else "Starting movie…"
                    Thread {
                        val embedOk = try {
                            val oe = URL("https://www.youtube.com/oembed?url=https://www.youtube.com/watch?v=$startVid&format=json")
                                .openConnection() as HttpURLConnection
                            oe.connectTimeout = 6000; oe.readTimeout = 6000
                            oe.setRequestProperty("User-Agent", "Mozilla/5.0")
                            oe.responseCode == 200
                        } catch (e: Exception) { false }
                        runOnUiThread {
                            if (isFinishing || isDestroyed) return@runOnUiThread
                            if (embedOk) {
                                embedPath = "/embed/$startVid?autoplay=1&mute=0&playsinline=1&rel=0&enablejsapi=1"
                                statusRef.text = if (startTitle.isNotBlank())
                                    "▶ $startTitle" else "Movie starting…"
                                loadEmbed("www.youtube.com")
                            } else loadOfficialWatch()
                        }
                    }.start()
                }
                kind == "VIDEOS" && yt.isNotBlank() && st == 0 -> {
                    setOfficialMode(false)
                    statusRef.text = "Starting latest video…"
                    Thread {
                        val vid = resolveLatestVideoId()
                        runOnUiThread {
                            if (isFinishing || isDestroyed) return@runOnUiThread
                            if (vid != null) {
                                currentVid = vid; watchFallbackDone = false
                                embedPath = "/embed/$vid?autoplay=1&mute=0&playsinline=1&rel=0&enablejsapi=1"
                                statusRef.text = "Latest video starting…"
                                renderEpisodes()
                                loadEmbed("www.youtube.com")
                            } else if (is48Category) {
                                // Sab latest country-block / unavailable:
                                // list load hotay hi agli available chalegi.
                                pendingSkip = true
                                statusRef.text = "Latest videos are not available in your country — checking the list for an available one…"
                                if (episodesLoaded) {
                                    pendingSkip = false
                                    val next = episodes48.firstOrNull { it.vid !in triedVids }
                                    if (next != null) playEpisodeRef(next)
                                    else statusRef.text = "No available videos from this channel in your country right now. Try another channel below."
                                }
                            } else {
                                statusRef.text = "Starting stream…"
                                loadEmbed("www.youtube.com")
                            }
                        }
                    }.start()
                }
                embedPath.isBlank() -> loadOfficialPage(
                    if (guideVideoCrop)
                        "Starting live stream from the official source…"
                    else if (kind == "GUIDE" && category != "Social")
                        "Opening the official live section…"
                    else if (kind == "LIVE")
                        "Starting live stream from the official source…"
                    else "Loading official page…")
                st == 0 -> {
                    statusRef.text = "Starting stream…"
                    loadEmbed("www.youtube.com")
                }
                else -> {
                    statusRef.text = "Trying another official player…"
                    loadEmbed("www.youtube-nocookie.com")
                }
            }
        }
        fun loadPlay(web: WebView) { loadStage(0) }
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = GradientDrawable(GradientDrawable.Orientation.TL_BR,
                intArrayOf(Color.parseColor("#0A1E46"), Color.parseColor("#123B7A"),
                    Color.parseColor("#25165C"), Color.parseColor("#050B1A")))
        }
        val bar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL
            setPadding(16, 12, 16, 8)
        }
        // v2.0: drawn professional arrow button (font glyph nahi)
        bar.addView(backArrowButton(this) { finish() })
        bar.addView(TextView(this).apply {
            text = name; textSize = 21f; setTextColor(Color.WHITE); typeface = AppFonts.bold
        })
        root.addView(bar)
        root.addView(TextView(this).apply {
            text = (if (kind == "LIVE") "🔴 " + t("لائیو","लाइव","LIVE") + " • "
                    else if (kind == "GUIDE") t("گائیڈ • آفیشل ایپ/سائٹ","गाइड • आधिकारिक ऐप/साइट","Guide • Official app/site") + " • "
                    else "▶ " + t("ویڈیوز","वीडियो","Videos") + " • ") + note +
                if (kind == "GUIDE") "\n" + t(
                    "یہ چینل آفیشل ایپ/سائٹ میں کھلے گا۔ وہاں لاگ اِن یا سبسکرپشن ان کی اپنی ہوگی، Pro TV Live پیسا نہیں مانگتی۔",
                    "यह चैनल आधिकारिक ऐप/साइट में खुलेगा। वहाँ लॉगिन या सब्सक्रिप्शन उनकी अपनी होगी, Pro TV Live पैसा नहीं माँगती।",
                    "This channel opens in the official app/site. Any login or subscription there is theirs; Pro TV Live charges nothing.") else ""
            textSize = 14f; setTextColor(Color.parseColor("#B9C8E8")); setPadding(dp(16), 0, dp(16), dp(8))
        })
        val status = TextView(this).apply {
            text = t("لوڈ ہو رہا ہے…","लोड हो रहा है…","Loading…"); textSize = 14f
            setTextColor(Color.parseColor("#B9C8E8")); setPadding(dp(16), dp(6), dp(16), dp(6))
        }
        statusRef = status
        web = WebView(this).apply {
            layoutParams = FrameLayout.LayoutParams(-1, -1)
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.mediaPlaybackRequiresUserGesture = false
            settings.userAgentString = "Mozilla/5.0 (Linux; Android 13) AppleWebKit/537.36 Chrome/120 Mobile Safari/537.36"
            settings.loadWithOverviewMode = false
            settings.useWideViewPort = false
            settings.textZoom = 100
            setInitialScale(100)
            setLayerType(View.LAYER_TYPE_HARDWARE, null)
            settings.databaseEnabled = true
            settings.cacheMode = android.webkit.WebSettings.LOAD_DEFAULT
            settings.mixedContentMode = android.webkit.WebSettings.MIXED_CONTENT_NEVER_ALLOW
            setBackgroundColor(Color.BLACK)
            CookieManager.getInstance().setAcceptCookie(true)
            CookieManager.getInstance().setAcceptThirdPartyCookies(this, true)
            addJavascriptInterface(object {
                @JavascriptInterface fun onEmbedError(code: String) {
                    runOnUiThread {
                        if (isFinishing || isDestroyed || officialMode) return@runOnUiThread
                        if (kind == "LIVE") loadOfficialPage(
                            "Live stream cannot play in the embedded player here. Official live page opened inside the app — tap play there.")
                        else if (currentVid.isNotBlank()) loadOfficialWatch()
                        else loadOfficialPage(
                            "This video cannot play in the embedded player here. Official page opened inside the app — tap a video there.")
                    }
                }
                @JavascriptInterface fun onEmbedState(state: Int) {
                    runOnUiThread {
                        embedState = state
                        if (state == 1) embedPlaying = true
                    }
                }
                // v2.0: official page bhi country-unavailable bole to
                // video skip + agli available (drama/sports).
                @JavascriptInterface fun onVideoUnavailable(reason: String) {
                    runOnUiThread {
                        if (!isFinishing && !isDestroyed && kind == "VIDEOS")
                            handleUnavailable()
                    }
                }
                // v1.8: JS se asal player position (CSS px) — native
                // crop shift usi ke mutabiq, frame sirf video jitna.
                @JavascriptInterface fun onPlayerTop(topCss: Float, heightCss: Float) {
                    runOnUiThread {
                        if (isFinishing || isDestroyed || !cropMode) return@runOnUiThread
                        val d = resources.displayMetrics.density
                        val targetY = -(topCss * d).coerceIn(0f, dp(140).toFloat())
                        if (kotlin.math.abs(web.translationY - targetY) > dp(2))
                            web.translationY = targetY
                        if (heightCss > 60f) {
                            val fh = (heightCss * d).toInt() + dp(4)
                            val cur = playerFrameRef?.layoutParams?.height ?: 0
                            if (kotlin.math.abs(cur - fh) > dp(2)) {
                                playerFrameRef?.layoutParams = LinearLayout.LayoutParams(-1, fh)
                                web.layoutParams = FrameLayout.LayoutParams(-1, fh + dp(240))
                            }
                        }
                    }
                }
            }, "AndroidBridge")
            webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(v: WebView?, r: WebResourceRequest?): Boolean {
                    val u = r?.url?.toString() ?: return false
                    if (u.startsWith("http://") || u.startsWith("https://")) return false
                    return try { startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(u))); true }
                    catch (e: Exception) { true }
                }
                // v1.8: jahan bhi official video page khule (watch/live,
                // list se tap, SPA navigation) wahan crop; list/results
                // page par wapis full. Embed page (data:) par kuch nahi.
                fun u2IsYoutube(r: WebResourceRequest?): Boolean =
                    YoutubeCrop.isYoutube(r?.url?.toString())
                fun applyCropForUrl(v: WebView?, u: String?) {
                    if (v == null || u.isNullOrBlank()) return
                    // v2.7 PTV Sports screenshot ROOT CAUSE: GUIDE
                    // branch sab se pehle GuideClean chala kar return
                    // kar deta tha, is liye guide se khula YouTube
                    // watch page kabhi crop nahi hota tha — header,
                    // title, comments, related sab dikhta tha.
                    // Ab YouTube video page SAB se pehle crop hoga,
                    // channel GUIDE ho ya LIVE/VIDEOS.
                    if (YoutubeCrop.isYoutube(u)) {
                        if (YoutubeCrop.isVideoPage(u)) {
                            if (!cropMode) setOfficialMode(true, crop = true)
                            v.evaluateJavascript(YoutubeCrop.js, null)
                            status.text = "▶ Playing from the official source. Tap the video for controls or fullscreen."
                        } else if (cropMode) {
                            setOfficialMode(true, crop = false)
                        }
                        return
                    }
                    // v2.7 Noor TV + v2.4 ARY Qtv: official site ka
                    // asal player full-width top pin/crop, header/
                    // text hide. GuideClean se pehle, warna chota
                    // video header ke neeche hi reh jata.
                    if ((genericLiveSite || guideVideoCrop) && officialMode &&
                        (u.startsWith("http://") || u.startsWith("https://"))) {
                        if (!cropMode) {
                            setOfficialMode(true, crop = true)
                            v.translationY = 0f
                        }
                        v.evaluateJavascript(OfficialVideoCrop.js, null)
                        return
                    }
                    // v2.1: baqi GUIDE channels (social ke ilawa) par
                    // install banner/footer hide + live section scroll.
                    if (kind == "GUIDE" && category != "Social" && officialMode &&
                        (u.startsWith("http://") || u.startsWith("https://"))) {
                        v.evaluateJavascript(GuideClean.js, null)
                        return
                    }
                }
                override fun doUpdateVisitedHistory(v: WebView?, u: String?, isReload: Boolean) {
                    super.doUpdateVisitedHistory(v, u, isReload)
                    applyCropForUrl(v, u)
                }
                override fun onPageCommitVisible(v: WebView?, u: String?) {
                    super.onPageCommitVisible(v, u)
                    applyCropForUrl(v, u)
                }
                override fun onPageFinished(v: WebView?, u: String?) {
                    applyCropForUrl(v, u)
                    if (officialMode && (kind == "LIVE" || guideVideoCrop ||
                        (cropMode && YoutubeCrop.isVideoPage(u))))
                        status.text = "▶ Live from the official source. Tap the video for controls or fullscreen."
                    if (!officialMode && embedPath.isNotBlank() && stage < 2)
                        status.text = if (kind == "LIVE") "▶ Live playing from the official source." else "▶ Playing from the official source. More episodes: official button below."
                }
                override fun onReceivedError(v: WebView?, r: WebResourceRequest?, e: WebResourceError?) {
                    if (r?.isForMainFrame == true && !playing) {
                        // v1.7: official/guide page (PTV, Madani, social) error par
                        // wahi page bar bar reload nahi — saaf message + official button.
                        if (!officialMode && stage < 2) loadStage(stage + 1)
                        else if (officialMode && !(u2IsYoutube(r)) &&
                            loadYoutubeLiveFallback()) { }
                        else status.text = "Official page did not load inside the app. Check your internet, or tap the gold official app/site button below."
                    }
                }
                override fun onReceivedHttpError(v: WebView?, r: WebResourceRequest?, resp: WebResourceResponse?) {
                    if (r?.isForMainFrame == true && !playing && (resp?.statusCode ?: 0) >= 400) {
                        if (!officialMode && stage < 2) loadStage(stage + 1)
                        // v2.4: site down (522) par error screen nahi,
                        // official YouTube live fallback khud chalega.
                        else if (officialMode && !u2IsYoutube(r) &&
                            loadYoutubeLiveFallback()) { }
                        else if (officialMode) status.text = "This official site is blocking in-app view right now. Tap the gold official app/site button below to open it directly."
                    }
                }
            }
            webChromeClient = object : WebChromeClient() {
                override fun onShowCustomView(view: View?, cb: CustomViewCallback?) {
                    customView = view; customCallback = cb
                    requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                    (window.decorView as FrameLayout).addView(view,
                        FrameLayout.LayoutParams(-1, -1))
                }
                override fun onHideCustomView() {
                    requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                    customView?.let { (window.decorView as FrameLayout).removeView(it) }
                    customView = null; customCallback?.onCustomViewHidden()
                }
            }
        }
        val playerFrame = FrameLayout(this).apply {
            setBackgroundColor(Color.BLACK)
            val w = resources.displayMetrics.widthPixels
            val h = resources.displayMetrics.heightPixels
            // TV landscape: video screen se bahar na jaye, controls bhi dikhen
            val ph = if (TvMode.isTv(this@PlayerActivity))
                minOf(w * 9 / 16, (h * 0.60f).toInt()) else w * 9 / 16
            layoutParams = LinearLayout.LayoutParams(-1, ph)
            addView(web)
        }
        playerFrameRef = playerFrame
        root.addView(playerFrame)
        val scroll = ScrollView(this).apply { layoutParams = LinearLayout.LayoutParams(-1, 0, 1f) }
        val controls = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        scroll.addView(controls); root.addView(scroll)
        controls.addView(status)

        // v1.9: Last 48 Hours list — SIRF Drama Pakistan, Drama India
        // aur Sports Highlights par (user demand). Live news / movies /
        // baqi categories par bilkul nahi. Data: official RSS feed
        // (latest 15) + app cache jama kar ke 48h (research report).
        // Row tap = wohi video upar 1 tap play (embed ya crop watch).
        val show48 = is48Category || isWebSeries
        if (show48) {
            val isSports = category == "Sports Highlights"
            val epBox = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
            controls.addView(epBox)
            fun ago(ms: Long): String {
                val diff = (System.currentTimeMillis() - ms).coerceAtLeast(0)
                val mins = diff / 60000
                return when {
                    mins < 2 -> "just now"
                    mins < 60 -> "$mins minutes ago"
                    mins < 120 -> "1 hour ago"
                    mins < 60 * 24 -> "${mins / 60} hours ago"
                    mins < 60 * 48 -> "1 day ago"
                    else -> "${mins / (60 * 24)} days ago"
                }
            }
            fun playEpisode(ep: Episode48) {
                if (ep.vid == currentVid || ep.vid in blockedVids) return
                triedVids.add(ep.vid)
                currentVid = ep.vid; watchFallbackDone = false
                statusRef.text = "Starting: ${ep.title}"
                renderEpisodes()
                scroll.smoothScrollTo(0, 0)
                Thread {
                    val embedOk = try {
                        val oe = URL("https://www.youtube.com/oembed?url=https://www.youtube.com/watch?v=${ep.vid}&format=json")
                            .openConnection() as HttpURLConnection
                        oe.connectTimeout = 6000; oe.readTimeout = 6000
                        oe.setRequestProperty("User-Agent", "Mozilla/5.0")
                        oe.responseCode == 200
                    } catch (e: Exception) { false }
                    runOnUiThread {
                        if (isFinishing || isDestroyed || currentVid != ep.vid) return@runOnUiThread
                        if (embedOk) {
                            embedPath = "/embed/${ep.vid}?autoplay=1&mute=0&playsinline=1&rel=0&enablejsapi=1"
                            loadEmbed("www.youtube.com")
                        } else loadOfficialWatch()
                    }
                }.start()
            }
            playEpisodeRef = { ep -> playEpisode(ep) }
            renderEpisodes = {
                epBox.removeAllViews()
                epBox.addView(TextView(this).apply {
                    text = when {
                        isWebSeries -> "🍿 Episodes (${episodes48.size})"
                        isSports -> "Latest Videos — Last 48 Hours"
                        else -> "Latest Episodes — Last 48 Hours" }
                    textSize = 17f; setTextColor(Color.WHITE); typeface = AppFonts.bold
                    setPadding(dp(16), dp(14), dp(16), dp(2))
                })
                epBox.addView(TextView(this).apply {
                    text = if (isWebSeries)
                        "Tap any episode to watch it above — free, from the official playlist."
                    else "Tap any " + (if (isSports) "video" else "episode") +
                        " to watch it above. The list builds up as you open this channel."
                    textSize = 12f; setTextColor(Color.parseColor("#8FA3CC"))
                    setPadding(dp(16), 0, dp(16), dp(6))
                })
                if (episodes48.isEmpty()) {
                    epBox.addView(TextView(this).apply {
                        text = when {
                            isWebSeries -> "Episodes list could not load right now — the first episode still plays above. Tap More episodes for the official list."
                            isSports -> "No new videos in the last 48 hours."
                            else -> "No new episodes in the last 48 hours." }
                        textSize = 14f; setTextColor(Color.parseColor("#B9C8E8"))
                        setPadding(dp(16), dp(4), dp(16), dp(8))
                    })
                }
                for (ep in episodes48.take(40)) {
                    val nowPlaying = ep.vid == currentVid
                    val row = LinearLayout(this).apply {
                        orientation = LinearLayout.HORIZONTAL
                        gravity = Gravity.CENTER_VERTICAL
                        background = roundBg(if (nowPlaying) "#4A3808" else "#162B52", 14)
                        setPadding(dp(8), dp(8), dp(10), dp(8))
                        layoutParams = LinearLayout.LayoutParams(-1, -2).apply {
                            setMargins(dp(16), dp(4), dp(16), dp(4)) }
                        setOnClickListener { playEpisode(ep) }
                    }
                    val thumb = ImageView(this).apply {
                        scaleType = ImageView.ScaleType.CENTER_CROP
                        setBackgroundColor(Color.parseColor("#0A1E46"))
                        layoutParams = LinearLayout.LayoutParams(dp(128), dp(72))
                    }
                    row.addView(thumb)
                    Thread {
                        try {
                            val bmp = URL(ep.thumb).openStream().use {
                                BitmapFactory.decodeStream(it) }
                            if (bmp != null) runOnUiThread {
                                if (!isFinishing && !isDestroyed) thumb.setImageBitmap(bmp) }
                        } catch (e: Exception) { }
                    }.start()
                    val texts = LinearLayout(this).apply {
                        orientation = LinearLayout.VERTICAL
                        layoutParams = LinearLayout.LayoutParams(0, -2, 1f).apply {
                            leftMargin = dp(10) }
                    }
                    texts.addView(TextView(this).apply {
                        text = ep.title; textSize = 14f; maxLines = 2
                        ellipsize = android.text.TextUtils.TruncateAt.END
                        setTextColor(Color.WHITE); typeface = AppFonts.bold
                    })
                    texts.addView(TextView(this).apply {
                        text = (if (nowPlaying) "▶ Now Playing • " else "") +
                            if (isWebSeries) "Episode ${episodes48.indexOf(ep) + 1}"
                            else ago(ep.publishedMs)
                        textSize = 12f
                        setTextColor(Color.parseColor(if (nowPlaying) "#F2C14E" else "#8FA3CC"))
                        setPadding(0, dp(3), 0, 0)
                    })
                    row.addView(texts)
                    epBox.addView(row)
                }
                AppFonts.applyTo(epBox)
            }
            epBox.addView(TextView(this).apply {
                text = if (isWebSeries) "Loading episodes…" else "Loading latest " + (if (isSports) "videos…" else "episodes…")
                textSize = 14f; setTextColor(Color.parseColor("#B9C8E8"))
                setPadding(dp(16), dp(12), dp(16), dp(8))
            })
            if (!isWebSeries) Thread {
                val prefs48 = getSharedPreferences("protv", MODE_PRIVATE)
                val cutoff = System.currentTimeMillis() - 48L * 60 * 60 * 1000
                val byVid = LinkedHashMap<String, Episode48>()
                try {
                    val arr = JSONArray(prefs48.getString("ep48_$yt", "[]") ?: "[]")
                    for (i in 0 until arr.length()) {
                        val o = arr.getJSONObject(i)
                        val ep = Episode48(o.getString("v"), o.getString("t"),
                            o.getLong("p"), o.optString("th"))
                        if (ep.publishedMs >= cutoff && ep.vid !in blockedVids) byVid[ep.vid] = ep
                    }
                } catch (e: Exception) { }
                try {
                    val conn = URL("https://www.youtube.com/feeds/videos.xml?channel_id=$yt")
                        .openConnection() as HttpURLConnection
                    conn.connectTimeout = 8000; conn.readTimeout = 10000
                    conn.setRequestProperty("User-Agent", "Mozilla/5.0")
                    val xml = conn.inputStream.bufferedReader().use { it.readText() }
                    val bad = listOf("#shorts", "#short", "teaser", "trailer",
                        "promo", "recap", "coming soon", "preview", "announcement")
                    val fmt = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssXXX", Locale.US)
                    fmt.timeZone = TimeZone.getTimeZone("UTC")
                    for (e in Regex("<entry>(.*?)</entry>", RegexOption.DOT_MATCHES_ALL)
                        .findAll(xml)) {
                        val block = e.value
                        val vid = Regex("<yt:videoId>([\\w-]{11})</yt:videoId>")
                            .find(block)?.groupValues?.get(1) ?: continue
                        if (block.contains("/shorts/") || vid in blockedVids) continue
                        var title = Regex("<title>([^<]+)</title>")
                            .find(block)?.groupValues?.get(1) ?: continue
                        title = android.text.Html.fromHtml(title,
                            android.text.Html.FROM_HTML_MODE_LEGACY).toString().trim()
                        if (bad.any { title.lowercase().contains(it) }) continue
                        val pubStr = Regex("<published>([^<]+)</published>")
                            .find(block)?.groupValues?.get(1) ?: continue
                        val pubMs = try { fmt.parse(pubStr)?.time ?: 0L }
                            catch (ex: Exception) { 0L }
                        if (pubMs < cutoff) continue
                        val thumbUrl = Regex("<media:thumbnail url=\"([^\"]+)\"")
                            .find(block)?.groupValues?.get(1)
                            ?: "https://i.ytimg.com/vi/$vid/mqdefault.jpg"
                        byVid[vid] = Episode48(vid, title, pubMs, thumbUrl)
                    }
                } catch (e: Exception) { /* cache se list chalegi */ }
                val merged = dedupeEpisodes(byVid.values
                    .filter { it.publishedMs >= cutoff }).take(80)
                try {
                    val arr = JSONArray()
                    for (ep in merged) arr.put(JSONObject().apply {
                        put("v", ep.vid); put("t", ep.title)
                        put("p", ep.publishedMs); put("th", ep.thumb)
                    })
                    prefs48.edit().putString("ep48_$yt", arr.toString()).apply()
                } catch (e: Exception) { }
                runOnUiThread {
                    if (isFinishing || isDestroyed) return@runOnUiThread
                    episodes48 = merged
                    episodesLoaded = true
                    renderEpisodes()
                    if (pendingSkip) {
                        pendingSkip = false
                        val next = episodes48.firstOrNull {
                            it.vid != currentVid && it.vid !in triedVids }
                        if (next != null) {
                            statusRef.text = "That video is not available in your country, so we skipped it. Playing the next available one…"
                            playEpisodeRef(next)
                        } else if (currentVid.isBlank() ||
                            currentVid in blockedVids) {
                            statusRef.text = "No available videos from this channel in your country right now. Try another channel below."
                        }
                    }
                }
            }.start()
        }

        // v0.5: player dead-end nahi — favorite + share yahin
        val prefs = getSharedPreferences("protv", MODE_PRIVATE)
        fun isFav() = (prefs.getStringSet("favs", emptySet()) ?: emptySet())
            .contains(channelId.toString())
        val actionRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(dp(16), dp(6), dp(16), 0)
        }
        val favBtn = Button(this).apply {
            isAllCaps = false; textSize = 15f; typeface = AppFonts.bold
            setTextColor(Color.WHITE); background = roundBg("#162B52")
            layoutParams = LinearLayout.LayoutParams(0, dp(54), 1f).apply { rightMargin = dp(8) }
        }
        fun refreshFav() { favBtn.text = (if (isFav()) "♥ " else "♡ ") +
            t("پسندیدہ","पसंदीदा","Favorite") }
        refreshFav()
        favBtn.setOnClickListener {
            val f = (prefs.getStringSet("favs", emptySet()) ?: emptySet()).toMutableSet()
            if (isFav()) f.remove(channelId.toString()) else f.add(channelId.toString())
            prefs.edit().putStringSet("favs", f).apply(); refreshFav()
        }
        actionRow.addView(favBtn)
        actionRow.addView(Button(this).apply {
            text = "↗  " + t("شیئر کریں","शेयर करें","Share"); isAllCaps = false
            textSize = 15f; typeface = AppFonts.bold
            setTextColor(Color.WHITE); background = roundBg("#162B52")
            layoutParams = LinearLayout.LayoutParams(0, dp(54), 1f)
            setOnClickListener {
                try { startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, "$name — watch from the official source on Pro TV Live: $url")
                }, t("شیئر کریں","शेयर करें","Share"))) } catch (e: Exception) { }
            }
        })
        controls.addView(actionRow)
        // v0.5: related channels (usi category ke)
        try {
            val related = Channels.load(this)
                .filter { it.category == category && it.id != channelId && it.url.isNotBlank() }
                .take(8)
            if (related.isNotEmpty()) {
                controls.addView(TextView(this).apply {
                    text = t("اسی قسم کے اور چینلز","इसी श्रेणी के और चैनल","More in this category")
                    textSize = 17f; setTextColor(Color.WHITE); typeface = AppFonts.bold
                    setPadding(dp(16), dp(14), dp(16), dp(6))
                })
                val relRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
                for (r in related) relRow.addView(Button(this).apply {
                    text = r.name; isAllCaps = false; textSize = 14f
                    typeface = AppFonts.bold
                    setTextColor(Color.WHITE); background = roundBg("#162B52", 22)
                    setPadding(dp(16), 0, dp(16), 0)
                    layoutParams = LinearLayout.LayoutParams(-2, dp(46)).apply { rightMargin = dp(8) }
                    setOnClickListener {
                        startActivity(Intent(this@PlayerActivity, PlayerActivity::class.java).apply {
                            putExtra("id", r.id); putExtra("name", r.name)
                            putExtra("url", r.url); putExtra("note", r.note)
                            putExtra("kind", r.kind); putExtra("lang", lang)
                            putExtra("yt", r.yt); putExtra("category", r.category)
                            putExtra("playlist", r.playlist)
                        }); finish()
                    }
                })
                controls.addView(HorizontalScrollView(this).apply {
                    isHorizontalScrollBarEnabled = false
                    setPadding(dp(16), 0, dp(16), dp(4)); addView(relRow)
                })
            }
        } catch (e: Exception) { /* related na mile to player waisa hi */ }
        if (kind == "VIDEOS") controls.addView(Button(this).apply {
            text = if (category.contains("Drama") || category == "Movies" || isWebSeries) "☰  More episodes (official list)" else "☰  More videos (official list)"; isAllCaps = false
            textSize = 15f; typeface = AppFonts.bold
            setTextColor(Color.WHITE); background = roundBg("#162B52")
            layoutParams = LinearLayout.LayoutParams(-1, dp(54)).apply { setMargins(dp(16), dp(8), dp(16), 0) }
            setOnClickListener { loadOfficialPage("Official list — tap any video to watch.") }
        })
        controls.addView(Button(this).apply {
            text = "↻  " + t("دوبارہ کوشش کریں","फिर कोशिश करें","Retry")
            isAllCaps = false; textSize = 15f; typeface = AppFonts.bold
            setTextColor(Color.WHITE); background = roundBg("#162B52")
            layoutParams = LinearLayout.LayoutParams(-1, dp(54)).apply { setMargins(dp(16), dp(8), dp(16), 0) }
            setOnClickListener { status.text = t("لوڈ ہو رہا ہے…","लोड हो रहा है…","Loading…"); loadPlay(web) }
        })
        controls.addView(Button(this).apply {
            text = t("آفیشل ایپ / سائٹ میں کھولیں","आधिकारिक ऐप / साइट में खोलें","Open in official app / site") + if (kind == "GUIDE") " →" else ""
            isAllCaps = false; textSize = 16f; typeface = AppFonts.bold
            setTextColor(Color.parseColor("#081733")); background = roundBg("#F2C14E")
            layoutParams = LinearLayout.LayoutParams(-1, dp(58)).apply { setMargins(dp(16), dp(8), dp(16), dp(16)) }
            setOnClickListener {
                try { startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
                catch (e: Exception) {
                    Toast.makeText(this@PlayerActivity, t("آفیشل ایپ نہیں کھلی","आधिकारिक ऐप नहीं खुली","Official app did not open"), Toast.LENGTH_SHORT).show()
                }
            }
        })
        if (TvMode.isTv(this)) controls.addView(TextView(this).apply {
            text = "🎮 Remote: OK = Play/Pause  •  CH+ / CH- = Next/Previous channel  •  Back = Channel list"
            textSize = 14f; setTextColor(Color.parseColor("#F2C14E"))
            typeface = AppFonts.bold; gravity = Gravity.CENTER
            setPadding(dp(16), dp(10), dp(16), dp(4))
        })
        setContentView(root)
        AppFonts.applyTo(root)
        TvMode.overscan(root); TvMode.apply(root)
        loadPlay(web)
    }

    // v2.5 TV remote keys: OK/media = play-pause, CH+/- = channel zap
    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        if (event.action == KeyEvent.ACTION_DOWN) {
            when (event.keyCode) {
                KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE, KeyEvent.KEYCODE_MEDIA_PLAY,
                KeyEvent.KEYCODE_MEDIA_PAUSE -> {
                    if (::web.isInitialized) TvMode.togglePlayPause(web); return true }
                KeyEvent.KEYCODE_DPAD_CENTER, KeyEvent.KEYCODE_ENTER,
                KeyEvent.KEYCODE_NUMPAD_ENTER -> {
                    // Button focused ho to OK usi ko dabaye; warna play/pause
                    val f = currentFocus
                    if ((f == null || f is WebView) && ::web.isInitialized) {
                        TvMode.togglePlayPause(web); return true }
                }
                KeyEvent.KEYCODE_CHANNEL_UP, KeyEvent.KEYCODE_MEDIA_NEXT -> { zap(1); return true }
                KeyEvent.KEYCODE_CHANNEL_DOWN, KeyEvent.KEYCODE_MEDIA_PREVIOUS -> { zap(-1); return true }
            }
        }
        return super.dispatchKeyEvent(event)
    }
    private fun zap(dir: Int) {
        try {
            val all = Channels.load(this)
            val pool = all.filter { it.category == curCategory && it.url.isNotBlank() }
                .ifEmpty { all.filter { it.kind == "LIVE" && it.url.isNotBlank() } }
            if (pool.size < 2) return
            val idx = pool.indexOfFirst { it.id == curChannelId }
            val next = pool[(idx + dir).mod(pool.size)]
            Toast.makeText(this, next.name, Toast.LENGTH_SHORT).show()
            startActivity(Intent(this, PlayerActivity::class.java).apply {
                putExtra("id", next.id); putExtra("name", next.name)
                putExtra("url", next.url); putExtra("note", next.note)
                putExtra("kind", next.kind); putExtra("lang", curLang)
                putExtra("yt", next.yt); putExtra("category", next.category)
                putExtra("playlist", next.playlist)
            }); finish()
        } catch (e: Exception) { }
    }

    override fun onBackPressed() {
        if (customView != null) {
            (window.decorView as FrameLayout).removeView(customView)
            customView = null; customCallback?.onCustomViewHidden(); return
        }
        super.onBackPressed()   // v0.5: Back seedha channel list par
    }

    override fun onPause() { super.onPause(); web.onPause() }
    override fun onResume() { super.onResume(); web.onResume() }
    override fun onDestroy() { web.destroy(); super.onDestroy() }
}
