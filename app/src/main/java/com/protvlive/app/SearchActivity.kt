package com.protvlive.app

import android.app.Activity
import android.content.Intent
import android.content.pm.ActivityInfo
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.KeyEvent
import android.view.View
import android.view.inputmethod.EditorInfo
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.webkit.JavascriptInterface
import android.widget.*
import java.net.URLEncoder
import java.net.HttpURLConnection
import java.net.URL

/**
 * v0.6 — Videos / Songs: channel ki tarha aik card, lekin apna naam/icon.
 * Kisi doosri service ka logo ya trademark istemal nahi hota.
 * Tap par official video search/results app ke andar khulte hain;
 * song/video ka naam likh kar seedha results milte hain.
 * Download, background play ya ad-block hamari taraf se nahi hai.
 */
class SearchActivity : Activity() {
    private lateinit var web: WebView
    private lateinit var playerFrame: FrameLayout
    private var cropMode = false
    private lateinit var searchBox: EditText
    private lateinit var status: TextView
    private var customView: View? = null
    private var customCallback: WebChromeClient.CustomViewCallback? = null
    private var lang = "English"

    private val bg = Color.parseColor("#050B1A")
    private val card = Color.parseColor("#162B52")
    private val gold = Color.parseColor("#F2C14E")
    private val muted = Color.parseColor("#B9C8E8")

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
    private fun t(ur: String, hi: String, en: String) = en
    private fun round(color: Int, radius: Int): GradientDrawable {
        fun sh(v: Int, f: Float) = if (f >= 0f) (v + (255 - v) * f).toInt()
            else (v * (1f + f)).toInt()
        val light = Color.rgb(sh(Color.red(color), .18f), sh(Color.green(color), .18f), sh(Color.blue(color), .18f))
        val dark = Color.rgb(sh(Color.red(color), -.25f), sh(Color.green(color), -.25f), sh(Color.blue(color), -.25f))
        return GradientDrawable(GradientDrawable.Orientation.TL_BR,
            intArrayOf(light, color, dark)).apply { cornerRadius = dp(radius).toFloat() }
    }
    private fun isOnline(): Boolean {
        val cm = getSystemService(CONNECTIVITY_SERVICE) as ConnectivityManager
        val net = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(net) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }
    private fun resultsUrl(q: String) =
        "https://m.youtube.com/results?search_query=" + URLEncoder.encode(q, "UTF-8")

    private var embedMode = false
    private var currentVid = ""
    private var watchFallbackDone = false
    // v1.7: embed disabled/region error (152-4, 101, 150) par error
    // screen kabhi nahi — official watch page app ke andar khulta hai.
    inner class EmbedBridge {
        @JavascriptInterface fun onEmbedError(code: String) {
            runOnUiThread {
                if (isFinishing || isDestroyed || watchFallbackDone || currentVid.isBlank()) return@runOnUiThread
                watchFallbackDone = true
                // v1.8: official watch page par sirf video area (crop),
                // YouTube header/search/comments nazar nahi aayenge.
                setCropMode()
                status.text = "This video cannot play in the embedded player here. Playing from the official source — tap the video if it does not start."
                web.loadUrl("https://m.youtube.com/watch?v=$currentVid&autoplay=1")
            }
        }
        @JavascriptInterface fun onVideoUnavailable(reason: String) {
            runOnUiThread {
                if (!isFinishing && !isDestroyed)
                    status.text = "This video is not available in your country. Go back and pick another result."
            }
        }
        @JavascriptInterface fun onPlayerTop(topCss: Float, heightCss: Float) {
            runOnUiThread {
                if (isFinishing || isDestroyed || !cropMode) return@runOnUiThread
                val d = resources.displayMetrics.density
                val targetY = -(topCss * d).coerceIn(0f, dp(140).toFloat())
                if (kotlin.math.abs(web.translationY - targetY) > dp(2))
                    web.translationY = targetY
                if (heightCss > 60f) {
                    val fh = (heightCss * d).toInt()
                    val cur = playerFrame.layoutParams?.height ?: 0
                    if (kotlin.math.abs(cur - fh) > dp(2)) {
                        playerFrame.layoutParams = LinearLayout.LayoutParams(-1, fh)
                        web.layoutParams = FrameLayout.LayoutParams(-1, fh + dp(240))
                    }
                }
            }
        }
    }
    private fun setEmbedMode(on: Boolean) {
        embedMode = on
        cropMode = false
        web.settings.useWideViewPort = !on
        web.settings.loadWithOverviewMode = !on
        web.translationY = 0f
        web.layoutParams = FrameLayout.LayoutParams(-1, -1)
        playerFrame.layoutParams = if (on) LinearLayout.LayoutParams(
            -1, resources.displayMetrics.widthPixels * 9 / 16)
            else LinearLayout.LayoutParams(-1, 0, 1f)
    }
    // v1.8: official video page crop — frame sirf video jitna (16:9),
    // WebView header-height upar shift, JS asal position se theek kare.
    private fun setCropMode() {
        embedMode = false
        cropMode = true
        web.settings.useWideViewPort = true
        web.settings.loadWithOverviewMode = true
        val fh = resources.displayMetrics.widthPixels * 9 / 16
        playerFrame.layoutParams = LinearLayout.LayoutParams(-1, fh)
        web.layoutParams = FrameLayout.LayoutParams(-1, fh + dp(240))
        web.translationY = -dp(48).toFloat()
    }
    // v1.7: search/chip 1 tap par pehla official result seedha autoplay.
    // Results page par dusra tap lazmi tha; ab pehla embed-allowed
    // video resolve + oEmbed verify ho kar chalta hai. Na mile to
    // official results page app ke andar khulta hai.
    private fun resolveFirstVideoId(query: String): String? {
        return try {
            val conn = URL("https://www.youtube.com/results?search_query=" +
                URLEncoder.encode(query, "UTF-8")).openConnection() as HttpURLConnection
            conn.connectTimeout = 8000; conn.readTimeout = 10000
            conn.setRequestProperty("User-Agent",
                "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 Chrome/120 Safari/537.36")
            conn.setRequestProperty("Accept-Language", "en-US")
            val html = conn.inputStream.bufferedReader().use { r ->
                val sb = StringBuilder(); val buf = CharArray(16384)
                while (sb.length < 4000000) {
                    val n = r.read(buf); if (n < 0) break; sb.append(buf, 0, n)
                }
                sb.toString()
            }
            val vids = Regex("\"videoRenderer\":\\{\"videoId\":\"([\\w-]{11})\"")
                .findAll(html).map { it.groupValues[1] }.distinct().take(8).toList()
            for (vid in vids) {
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
    private fun loadEmbed(vid: String) {
        currentVid = vid; watchFallbackDone = false
        setEmbedMode(true)
        val html = "<!DOCTYPE html><html><head><meta charset='utf-8'>" +
            "<meta name='viewport' content='width=device-width,initial-scale=1,maximum-scale=1'>" +
            "<style>html,body{margin:0;padding:0;width:100%;height:100%;background:#000;overflow:hidden}" +
            "iframe{position:absolute;left:0;top:0;width:100%;height:100%;border:0;display:block}</style></head>" +
            "<body><iframe id='yt' src='https://www.youtube.com/embed/$vid?autoplay=1&mute=0&playsinline=1&rel=0&enablejsapi=1' " +
            "allow='autoplay; encrypted-media; fullscreen; picture-in-picture' allowfullscreen></iframe>" +
            "<script>var f=document.getElementById('yt');" +
            "function cmd(c){try{f.contentWindow.postMessage(JSON.stringify({event:'command',func:c,args:''}),'*')}catch(e){}}" +
            "window.addEventListener('message',function(e){try{var d=typeof e.data==='string'?JSON.parse(e.data):e.data;" +
            "if(d&&d.event==='onError'&&window.AndroidBridge)AndroidBridge.onEmbedError(String(d.info||d.data||''))}catch(x){}});" +
            "f.onload=function(){try{f.contentWindow.postMessage(JSON.stringify({event:'listening',id:1}),'*')}catch(e){};" +
            "[300,900,1800,3200].forEach(function(t){setTimeout(function(){cmd('unMute');cmd('playVideo')},t)})};" +
            "</script></body></html>"
        web.loadDataWithBaseURL("https://www.youtube.com", html, "text/html", "utf-8", null)
    }
    private fun doSearch(q: String) {
        val query = q.trim()
        if (query.isBlank()) return
        if (!isOnline()) {
            status.text = t("انٹرنیٹ نہیں ہے، تلاش ابھی نہیں ہوگی۔ انٹرنیٹ آن کر کے دوبارہ کوشش کریں۔",
                "इंटरनेट नहीं है, खोज अभी नहीं होगी। इंटरनेट चालू करके फिर कोशिश करें।",
                "No internet, search cannot run right now. Turn internet on and retry.")
            return
        }
        status.text = "Finding and starting the first official result…"
        Thread {
            val vid = resolveFirstVideoId(query)
            runOnUiThread {
                if (isFinishing || isDestroyed) return@runOnUiThread
                if (vid != null) {
                    status.text = "▶ Playing the first official result. Tap More results for other videos."
                    loadEmbed(vid)
                } else {
                    setEmbedMode(false)
                    status.text = "Opening official results…"
                    web.loadUrl(resultsUrl(query))
                }
            }
        }.start()
    }

    override fun onCreate(s: Bundle?) {
        super.onCreate(s)
        AppFonts.init(this)
        lang = intent.getStringExtra("lang") ?: "English"
        val startQuery = intent.getStringExtra("query") ?: ""

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = GradientDrawable(GradientDrawable.Orientation.TL_BR,
                intArrayOf(Color.parseColor("#0A1E46"), Color.parseColor("#123B7A"),
                    Color.parseColor("#25165C"), bg))
        }
        // Header: apna Videos/Songs naam, koi bahari logo nahi
        val bar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(8), dp(10), dp(16), dp(4))
        }
        // v2.0: drawn professional arrow button (font glyph nahi)
        bar.addView(backArrowButton(this) { finish() })
        bar.addView(TextView(this).apply {
            text = "▶ " + t("ویڈیوز / گانے", "वीडियो / गाने", "Videos / Songs")
            textSize = 20f; setTextColor(gold); typeface = AppFonts.bold
        })
        root.addView(bar)
        root.addView(TextView(this).apply {
            text = t("گانے یا ویڈیو کا نام لکھیں، آفیشل نتائج ایپ کے اندر آئیں گے۔",
                "गाने या वीडियो का नाम लिखें, आधिकारिक परिणाम ऐप के अंदर आएँगे।",
                "Type a song or video name, official results open inside the app.")
            textSize = 14f; setTextColor(muted); setPadding(dp(16), 0, dp(16), dp(8))
        })

        // Search row
        val searchRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(16), 0, dp(16), dp(8))
        }
        searchBox = EditText(this).apply {
            hint = t("گانا تلاش کریں… (misal: coke studio, naat, cartoon)",
                "गाना खोजें… (misal: coke studio, bhajan, cartoon)",
                "Search a song… (e.g. coke studio, naat, cartoon)")
            setHintTextColor(muted); setTextColor(Color.WHITE); textSize = 15f
            background = round(card, 28); setPadding(dp(20), dp(10), dp(20), dp(10))
            layoutParams = LinearLayout.LayoutParams(0, -2, 1f).apply { rightMargin = dp(8) }
            imeOptions = EditorInfo.IME_ACTION_SEARCH
            setSingleLine(true)
            if (startQuery.isNotBlank()) setText(startQuery)
            setOnEditorActionListener { _, actionId, _ ->
                if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                    doSearch(text.toString()); true
                } else false
            }
        }
        searchRow.addView(searchBox)
        searchRow.addView(Button(this).apply {
            text = "🎤"; isAllCaps = false; textSize = 18f
            contentDescription = "Voice search"
            setTextColor(Color.WHITE); background = round(card, 28)
            layoutParams = LinearLayout.LayoutParams(dp(60), dp(54)).apply { rightMargin = dp(8) }
            setPadding(0, 0, 0, 0)
            setOnClickListener { TvMode.startVoice(this@SearchActivity, 78, "Gana ya video bolen") }
        })
        searchRow.addView(Button(this).apply {
            text = "🔍 " + t("تلاش", "खोजें", "Search"); isAllCaps = false; textSize = 15f
            setTextColor(Color.parseColor("#081733")); typeface = AppFonts.bold; background = round(gold, 28)
            layoutParams = LinearLayout.LayoutParams(-2, dp(54))
            setPadding(dp(16), 0, dp(16), 0)
            setOnClickListener { doSearch(searchBox.text.toString()) }
        })
        root.addView(searchRow)

        // Quick chips — aam user intent, aik tap
        val chips = listOf(
            "Urdu Songs" to "urdu songs", "Hindi Songs" to "hindi songs",
            "Punjabi Songs" to "punjabi songs", "Naat" to "naat sharif",
            "Quran Recitation" to "tilawat quran", "Bhajan" to "bhajan",
            "Cartoon" to "cartoon urdu hindi", "Cricket" to "cricket highlights",
            "Drama" to "pakistani drama", "Film" to "hindi full movie")
        val chipRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        for ((label, q) in chips) chipRow.addView(Button(this).apply {
            text = label; isAllCaps = false; textSize = 14f
            setTextColor(Color.WHITE); background = round(card, 20)
            layoutParams = LinearLayout.LayoutParams(-2, dp(44)).apply { rightMargin = dp(8) }
            setPadding(dp(14), 0, dp(14), 0)
            setOnClickListener { searchBox.setText(q); doSearch(q) }
        })
        root.addView(HorizontalScrollView(this).apply {
            isHorizontalScrollBarEnabled = false
            setPadding(dp(16), 0, dp(16), dp(8)); addView(chipRow)
        })

        status = TextView(this).apply {
            textSize = 14f; setTextColor(muted); setPadding(dp(16), 0, dp(16), dp(4))
        }
        root.addView(status)

        web = WebView(this).apply {
            layoutParams = FrameLayout.LayoutParams(-1, -1)
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.mediaPlaybackRequiresUserGesture = false
            settings.userAgentString =
                "Mozilla/5.0 (Linux; Android 13) AppleWebKit/537.36 Chrome/120 Mobile Safari/537.36"
            settings.loadWithOverviewMode = true
            settings.useWideViewPort = true
            addJavascriptInterface(EmbedBridge(), "AndroidBridge")
            webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(
                    v: WebView?, r: WebResourceRequest?): Boolean {
                    val u = r?.url ?: return false
                    if (u.scheme == "http" || u.scheme == "https") return false
                    // intent://, market:// waghera bahari app mein, warna yahin roko
                    return try {
                        startActivity(Intent(Intent.ACTION_VIEW, u)); true
                    } catch (e: Exception) { true }
                }
                // v1.8: results/list se video tap ho ya SPA se watch
                // page khule to crop; list/results par wapis full.
                fun applyCropForUrl(v: WebView?, u: String?) {
                    if (v == null || u.isNullOrBlank() || !YoutubeCrop.isYoutube(u)) return
                    if (YoutubeCrop.isVideoPage(u)) {
                        if (!cropMode) setCropMode()
                        v.evaluateJavascript(YoutubeCrop.js, null)
                    } else if (cropMode) {
                        setEmbedMode(false)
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
                    if (embedMode) return
                    if (cropMode) { status.text = "▶ Playing from the official source."; return }
                    status.text = t(
                        "نتائج آفیشل سورس سے ہیں۔ ویڈیو نہ چلے تو دوبارہ تلاش کریں یا نیچے والا بٹن دبائیں۔",
                        "परिणाम आधिकारिक स्रोत से हैं। वीडियो न चले तो फिर खोजें या नीचे वाला बटन दबाएँ।",
                        "Results are from the official source. If a video does not play, search again or use the button below.")
                }
                override fun onReceivedError(
                    v: WebView?, r: WebResourceRequest?, e: WebResourceError?) {
                    if (r?.isForMainFrame == true) status.text = t(
                        "نتائج اس وقت نہیں آ رہے۔ انٹرنیٹ دیکھ کر دوبارہ کوشش کریں۔",
                        "परिणाम अभी नहीं आ रहे। इंटरनेट देखकर फिर कोशिश करें।",
                        "Results are not loading right now. Check your internet and retry.")
                }
            }
            webChromeClient = object : WebChromeClient() {
                override fun onShowCustomView(view: View?, cb: CustomViewCallback?) {
                    customView = view; customCallback = cb
                    requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                    (window.decorView as FrameLayout).addView(view, FrameLayout.LayoutParams(-1, -1))
                }
                override fun onHideCustomView() {
                    requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                    customView?.let { (window.decorView as FrameLayout).removeView(it) }
                    customView = null; customCallback?.onCustomViewHidden()
                }
            }
        }
        playerFrame = FrameLayout(this).apply {
            setBackgroundColor(Color.BLACK)
            layoutParams = LinearLayout.LayoutParams(-1, 0, 1f)
            addView(web)
        }
        root.addView(playerFrame)

        root.addView(Button(this).apply {
            text = "☰  More results (official list)"; isAllCaps = false
            setTextColor(Color.WHITE); typeface = AppFonts.bold; textSize = 15f; background = round(card, 16)
            layoutParams = LinearLayout.LayoutParams(-1, dp(54)).apply {
                setMargins(dp(16), dp(8), dp(16), 0) }
            setOnClickListener {
                val q = searchBox.text.toString().trim()
                setEmbedMode(false)
                status.text = "Opening official results…"
                web.loadUrl(if (q.isBlank()) "https://m.youtube.com/" else resultsUrl(q))
            }
        })
        root.addView(Button(this).apply {
            text = t("آفیشل ایپ / سائٹ میں کھولیں", "आधिकारिक ऐप / साइट में खोलें",
                "Open in official app / site")
            isAllCaps = false
            setTextColor(Color.parseColor("#081733")); typeface = AppFonts.bold; textSize = 16f; background = round(gold, 16)
            layoutParams = LinearLayout.LayoutParams(-1, dp(58)).apply {
                setMargins(dp(16), dp(8), dp(16), dp(16)) }
            setOnClickListener {
                val q = searchBox.text.toString().trim()
                val target = if (q.isBlank()) "https://m.youtube.com/" else resultsUrl(q)
                try { startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(target))) }
                catch (e: Exception) {
                    Toast.makeText(this@SearchActivity,
                        t("آفیشل ایپ نہیں کھلی", "आधिकारिक ऐप नहीं खुली", "Official app did not open"),
                        Toast.LENGTH_SHORT).show()
                }
            }
        })
        setContentView(root)
        AppFonts.applyTo(root)
        TvMode.overscan(root); TvMode.apply(root)
        if (TvMode.isTv(this))
            requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE

        if (!isOnline()) {
            status.text = t("انٹرنیٹ نہیں ہے۔ گانے/ویڈیوز آفیشل سورس سے چلتے ہیں، انٹرنیٹ ضروری ہے۔",
                "इंटरनेट नहीं है। गाने/वीडियो आधिकारिक स्रोत से चलते हैं, इंटरनेट ज़रूरी है।",
                "No internet. Songs/videos play from the official source, so internet is needed.")
        } else if (startQuery.isNotBlank()) {
            doSearch(startQuery)
        } else {
            // Channel ki tarha khulta hai: official home/results feed andar
            status.text = t("لوڈ ہو رہا ہے…", "लोड हो रहा है…", "Loading…")
            web.loadUrl("https://m.youtube.com/")
        }
    }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        if (event.action == KeyEvent.ACTION_DOWN) {
            when (event.keyCode) {
                KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE, KeyEvent.KEYCODE_MEDIA_PLAY,
                KeyEvent.KEYCODE_MEDIA_PAUSE -> {
                    if (::web.isInitialized) TvMode.togglePlayPause(web); return true }
                KeyEvent.KEYCODE_SEARCH, KeyEvent.KEYCODE_ASSIST -> {
                    TvMode.startVoice(this, 78, "Gana ya video bolen"); return true }
                KeyEvent.KEYCODE_DPAD_CENTER, KeyEvent.KEYCODE_ENTER -> {
                    val f = currentFocus
                    if ((f == null || f is WebView) && ::web.isInitialized) {
                        TvMode.togglePlayPause(web); return true }
                }
            }
        }
        return super.dispatchKeyEvent(event)
    }
    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        @Suppress("DEPRECATION") super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 78 && resultCode == RESULT_OK) {
            TvMode.voiceResult(data)?.let { searchBox.setText(it); doSearch(it) }
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        if (customView != null) {
            (window.decorView as FrameLayout).removeView(customView)
            customView = null; customCallback?.onCustomViewHidden(); return
        }
        if (::web.isInitialized && web.canGoBack()) { web.goBack(); return }
        @Suppress("DEPRECATION") super.onBackPressed()
    }

    override fun onPause() { super.onPause(); if (::web.isInitialized) web.onPause() }
    override fun onResume() { super.onResume(); if (::web.isInitialized) web.onResume() }
    override fun onDestroy() { if (::web.isInitialized) web.destroy(); super.onDestroy() }
}
