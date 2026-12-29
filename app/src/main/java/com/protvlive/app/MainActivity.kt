package com.protvlive.app

import android.Manifest
import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.Build
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.Editable
import android.text.TextWatcher
import android.content.pm.ActivityInfo
import android.view.Gravity
import android.view.KeyEvent
import android.view.View
import android.widget.*

class MainActivity : Activity() {
    private val bg = Color.parseColor("#050B1A")
    private val card = Color.parseColor("#162B52")
    private val gold = Color.parseColor("#F2C14E")
    private val white = Color.WHITE
    private val muted = Color.parseColor("#B9C8E8")
    private lateinit var content: LinearLayout
    private lateinit var subtitle: TextView
    private lateinit var searchView: EditText
    private lateinit var tabsLayout: LinearLayout
    private lateinit var historyRow: LinearLayout
    private val tv: Boolean get() = TvMode.isTv(this)
    private lateinit var all: List<Channel>
    private var tab = "Home"
    private var query = ""
    private var selectedCategory: String? = null
    private var countryFilter = "ALL"   // ALL / PK / IN / WORLD
    private var kindFilter = "ALL"      // ALL / LIVE / VIDEOS / GUIDE
    private val prefs by lazy { getSharedPreferences("protv", MODE_PRIVATE) }
    private var ratingShownThisSession = false
    private var pendingMatch: Match? = null
    private val avatarCache = HashMap<Int, Bitmap>()
    // v2.6: Latest Movies — sab movie channels ki nayi asal films
    private data class LatestMovie(val vid: String, val title: String,
        val channelId: Int, val channelName: String,
        val publishedMs: Long, val thumb: String)
    private val latestThumbCache = HashMap<String, Bitmap>()
    private var latestMovies: List<LatestMovie> = emptyList()
    private var latestMoviesAt = 0L
    private var latestFetching = false
    private val latestCallbacks = mutableListOf<(List<LatestMovie>) -> Unit>()
    private val countdownHandler = Handler(Looper.getMainLooper())
    private val countdownTargets = mutableListOf<Pair<Match, Button>>()
    private val countdownRunnable = object : Runnable {
        override fun run() {
            countdownTargets.removeAll { !it.second.isAttachedToWindow }
            countdownTargets.forEach { (m, btn) -> updatePlayButton(m, btn) }
            if (countdownTargets.isNotEmpty()) countdownHandler.postDelayed(this, 1000)
        }
    }

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
    private fun favs(): MutableSet<String> =
        prefs.getStringSet("favs", emptySet())!!.toMutableSet()
    // v1.0: app labels hamesha English; support chatbot phir bhi Urdu/Hindi/English jawab deta hai.
    private fun lang(): String = "English"

    /** Stored values: new PK/IN/BOTH/DIASPORA, old v0.1/v0.2 text values bhi samajh leta hai. */
    private fun countryPref(): String = when (prefs.getString("country", "BOTH")) {
        "PK", "Pakistan" -> "PK"
        "IN", "India" -> "IN"
        "DIASPORA", "Bahar rehta hoon" -> "DIASPORA"
        else -> "BOTH"
    }

    // v1.0: tamam app labels English hain (support chatbot jawab Urdu/Hindi/English deta hai)
    private val en = mapOf(
        "subtitle" to "  Free official channels", "search" to "Search channels… (news, cartoon, movies, match)",
        "Home" to "Home", "Categories" to "Categories", "Sports" to "Sports",
        "Favorites" to "Favorites", "More" to "More",
        "liveNow" to "🔴 Live Now", "homeIntro" to "No login at all. Tap a channel, it plays from the official source. Paid channels are not free; their guide is in Sports/More.",
        "searchResults" to "Search", "channels" to "channels", "noChannel" to "No channel found. Try another name.",
        "noFilter" to "No channels in this filter. Clear the filters.", "clearFilters" to "Clear filters",
        "all" to "All", "pakistan" to "Pakistan", "india" to "India", "world" to "World",
        "live" to "LIVE", "videos" to "Episodes/Videos", "guide" to "Guide",
        "officialSource" to "Official source", "officialApp" to "Official app/site",
        "back" to "Back", "tapCategory" to "Tap a category to open its channels on their own page.",
        "sportsGuide" to "Sports Guide",
        "sportsBody" to "Premium matches will not play free. The match is on the official app/channel; here is the guide and official link. Upcoming matches and reminders are below.",
        "paidGuide" to "Paid Guide",
        "paidBody" to "These are paid: Discovery, Animal Planet, Nat Geo Wild and premium sports. Watch in the official app with your own subscription. Their official free clips are in Wildlife / Science.",
        "favEmpty" to "No favorites yet. Tap ♡ on any channel.",
        "privacy" to "Privacy",
        "privacyBody" to "The app asks for no login. Favorites stay only on your phone. Channels play from official sources and videos/songs searches go to the official source too, where their own privacy policy applies.",
        "clearFav" to "Clear favorites", "reselect" to "Select country again",
        "langWord" to "Language", "countryWord" to "Country", "both" to "Both", "diaspora" to "I live abroad",
        "ok" to "OK",
        "recent" to "Recently watched", "clearRecent" to "Clear recently watched",
        "offline" to "No internet. Channels play from official sources, so internet is needed.",
        "retry" to "Retry", "cancel" to "Cancel",
        "offlineOpen" to "No internet, this channel cannot play right now. Turn internet on and retry.",
        "share" to "Share the app", "rate" to "Rate the app",
        "rateTitle" to "How is Pro TV Live?",
        "rateBody" to "If you like the app, please rate it on the Play Store so more people find it.",
        "later" to "Later", "never" to "Do not ask again",
        "upcoming" to "Upcoming matches", "todayMatch" to "Today's match",
        "remind" to "🔔 Remind me", "remindOn" to "🔔 Reminder set",
        "remindSet" to "Reminder set. You will be notified before the match.",
        "remindOff" to "Reminder removed.", "remindDenied" to "Notification permission was not granted, so no reminder was set. Allow notifications in phone settings and try again.", "watchOn" to "Where to watch",
        "adSlot" to "Ad space (AdMob) — real ad IDs are not set yet, so no ads are running. Ads will only appear here, never over the player.",
        "updateList" to "Check channel list update",
        "listInfo" to "Channel list",
        "noServer" to "Update server is not set up yet; the built-in list is in use.",
        "upToDate" to "The list is already up to date.", "listUpdated" to "New channel list received!",
        "earnNote" to "Earning: AdMob ads only on Home/list, within limits. It will switch on when real IDs are added; never ads over the player.",
        "guideDialog" to "This channel is on a paid/official app or its official link is still being verified. Pirated streams will not play in this app.",
        "videosSongs" to "Videos / Songs", "videosSongsSub" to "Search any song or video, official results inside the app",
        "searchVideosFor" to "Search videos/songs for",
        "support" to "💬 Support Chat", "supportSub" to "Ask a question, get an instant answer"
    )
    private fun s(key: String): String = en[key] ?: key

    private fun catName(cat: String): String = cat

    // ---------- Step 2: mulk ke hisab se tartib ----------
    private fun countryScore(country: String): Int = when (countryPref()) {
        "PK" -> when (country) { "PK" -> 0; "WORLD" -> 1; else -> 2 }
        "IN" -> when (country) { "IN" -> 0; "WORLD" -> 1; else -> 2 }
        else -> if (country == "WORLD") 1 else 0   // BOTH / DIASPORA: dono pehle
    }
    private fun sorted(list: List<Channel>): List<Channel> =
        list.sortedWith(compareBy({ countryScore(it.country) }, { it.id }))

    private fun catCountry(cat: String): String = when (cat) {
        "Pakistan News", "Drama Pakistan" -> "PK"
        "India News", "Drama India", "India Guide" -> "IN"
        else -> "WORLD"
    }
    private fun sortedCategories(): List<String> =
        Channels.categories(all).sortedWith(
            compareBy({ countryScore(catCountry(it)) },
                { Channels.categories(all).indexOf(it) }))

    // ---------- Step 2: Pakistan/India + Live/Guide filters ----------
    private fun filtered(list: List<Channel>): List<Channel> = list.filter {
        (countryFilter == "ALL" || it.country == countryFilter) &&
        (kindFilter == "ALL" || it.kind == kindFilter)
    }
    private fun filtersActive() = countryFilter != "ALL" || kindFilter != "ALL"

    private fun chip(label: String, selected: Boolean, onClick: () -> Unit) = Button(this).apply {
        text = label; textSize = 14f; isAllCaps = false; typeface = AppFonts.bold
        setTextColor(if (selected) Color.parseColor("#081733") else white)
        background = if (selected) round(gold, 22) else strokeRound(card, 22, Color.parseColor("#31549B"))
        layoutParams = LinearLayout.LayoutParams(-2, dp(44)).apply { rightMargin = dp(8) }
        setPadding(dp(14), 0, dp(14), 0)
        setOnClickListener { onClick(); render() }
    }

    private fun filterBar(): View {
        val box = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        val row1 = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        row1.addView(chip(s("all"), countryFilter == "ALL") { countryFilter = "ALL" })
        row1.addView(chip(s("pakistan"), countryFilter == "PK") { countryFilter = "PK" })
        row1.addView(chip(s("india"), countryFilter == "IN") { countryFilter = "IN" })
        row1.addView(chip(s("world"), countryFilter == "WORLD") { countryFilter = "WORLD" })
        box.addView(HorizontalScrollView(this).apply {
            isHorizontalScrollBarEnabled = false; addView(row1)
            layoutParams = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(6) }
        })
        val row2 = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        row2.addView(chip(s("all"), kindFilter == "ALL") { kindFilter = "ALL" })
        row2.addView(chip("🔴 " + s("live"), kindFilter == "LIVE") { kindFilter = "LIVE" })
        row2.addView(chip("▶ " + s("videos"), kindFilter == "VIDEOS") { kindFilter = "VIDEOS" })
        row2.addView(chip(s("guide"), kindFilter == "GUIDE") { kindFilter = "GUIDE" })
        if (filtersActive()) row2.addView(chip("✕ " + s("clearFilters"), false) {
            countryFilter = "ALL"; kindFilter = "ALL"
        })
        box.addView(HorizontalScrollView(this).apply {
            isHorizontalScrollBarEnabled = false; addView(row2)
            layoutParams = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(6) }
        })
        return box
    }


    // ---------- Step 3: recently watched / offline / rating / share ----------
    private fun recentIds(): List<Int> =
        (prefs.getString("recent", "") ?: "").split(",")
            .mapNotNull { it.trim().toIntOrNull() }
    private fun recordRecent(id: Int) {
        val ids = (listOf(id) + recentIds().filter { it != id }).take(10)
        prefs.edit().putString("recent", ids.joinToString(","))
            .putInt("opens", prefs.getInt("opens", 0) + 1).apply()
    }
    private fun isOnline(): Boolean {
        val cm = getSystemService(CONNECTIVITY_SERVICE) as ConnectivityManager
        val net = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(net) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }
    private fun shareApp() {
        val text = "Pro TV Live — Pakistan + India free official live TV channels, drama, movies, sports guide. No login. "
        try {
            startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"; putExtra(Intent.EXTRA_TEXT, text)
            }, s("share")))
        } catch (e: Exception) { Toast.makeText(this, s("share"), Toast.LENGTH_SHORT).show() }
    }
    private fun rateApp() {
        val pkg = packageName
        try { startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=$pkg"))) }
        catch (e: Exception) {
            try { startActivity(Intent(Intent.ACTION_VIEW,
                Uri.parse("https://play.google.com/store/apps/details?id=$pkg"))) }
            catch (e2: Exception) {
                Toast.makeText(this, "Play Store could not open. Ratings will work after the app is published.",
                    Toast.LENGTH_LONG).show()
            }
        }
    }
    /** Rating prompt: kuch istemal ke baad, 30 din mein aik dafa se zyada kabhi nahi. */
    private fun maybeRating() {
        if (ratingShownThisSession || !prefs.getBoolean("setup_done", false)) return
        if (prefs.getBoolean("rating_never", false)) return
        if (prefs.getInt("opens", 0) < 5 || prefs.getInt("launches", 0) < 3) return
        val last = prefs.getLong("rating_last", 0)
        if (System.currentTimeMillis() - last < 30L * 24 * 3600 * 1000) return
        ratingShownThisSession = true
        prefs.edit().putLong("rating_last", System.currentTimeMillis()).apply()
        AlertDialog.Builder(this).setTitle(s("rateTitle")).setMessage(s("rateBody"))
            .setPositiveButton(s("rate")) { _, _ -> rateApp() }
            .setNeutralButton(s("later"), null)
            .setNegativeButton(s("never")) { _, _ ->
                prefs.edit().putBoolean("rating_never", true).apply() }
            .show()
    }

    // ---------- Step 6: AdMob placeholder (asal IDs nahi, koi ad nahi chal raha) ----------
    private fun adSlot(): View = TextView(this).apply {
        text = s("adSlot"); textSize = 12f; setTextColor(muted); gravity = Gravity.CENTER
        background = round(Color.parseColor("#0E2450"), 12)
        setPadding(dp(14), dp(16), dp(14), dp(16))
        layoutParams = LinearLayout.LayoutParams(-1, -2).apply {
            topMargin = dp(12); bottomMargin = dp(4) }
    }

    // ---------- Step 4: sports match card + reminder ----------
    private fun reminderIds(): MutableSet<String> =
        (prefs.getStringSet("reminders", emptySet()) ?: emptySet()).toMutableSet()
    private fun fmtTime(millis: Long, tz: String): String =
        SimpleDateFormat("EEE d MMM, h:mm a", Locale.ENGLISH).apply {
            timeZone = TimeZone.getTimeZone(tz) }.format(Date(millis))
    private fun fmtRemaining(ms: Long): String {
        val totalSec = (ms / 1000).coerceAtLeast(0)
        val d = totalSec / 86400; val h = (totalSec % 86400) / 3600
        val min = (totalSec % 3600) / 60; val sec = totalSec % 60
        return when {
            d > 0 -> "%dd %02d:%02d:%02d".format(d, h, min, sec)
            h > 0 -> "%02d:%02d:%02d".format(h, min, sec)
            else -> "%02d:%02d".format(min, sec)
        }
    }
    private fun isPaid(m: Match) = m.access.contains("Paid", ignoreCase = true)
    private fun isGuideOnly(m: Match) =
        m.access.contains("confirmed", ignoreCase = true)

    /** Play Live button: match se pehle countdown (disabled), live time par active. */
    private fun updatePlayButton(m: Match, btn: Button) {
        val now = System.currentTimeMillis()
        val liveEnd = m.startMillis + 8L * 60 * 60 * 1000
        when {
            now < m.startMillis -> {
                btn.isEnabled = false; btn.alpha = 0.78f
                btn.setTextColor(muted)
                btn.background = round(Color.parseColor("#24365E"), 22)
                btn.text = if (isGuideOnly(m))
                    "▶  Official page opens in " + fmtRemaining(m.startMillis - now)
                else "▶  Play Live in " + fmtRemaining(m.startMillis - now)
            }
            isGuideOnly(m) -> {
                btn.isEnabled = true; btn.alpha = 1f
                btn.setTextColor(Color.parseColor("#081733"))
                btn.background = round(gold, 22)
                btn.text = "▶  Open Official Page"
            }
            now < liveEnd -> {
                btn.isEnabled = true; btn.alpha = 1f
                btn.setTextColor(white)
                btn.background = GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
                    intArrayOf(Color.parseColor("#EF4444"), Color.parseColor("#B91C1C"))).apply {
                    cornerRadius = dp(22).toFloat() }
                btn.text = "🔴  Play Live Now" + if (isPaid(m)) "  •  Paid" else "  •  Free"
            }
            else -> {
                btn.isEnabled = false; btn.alpha = 0.7f
                btn.setTextColor(muted)
                btn.background = round(Color.parseColor("#24365E"), 22)
                btn.text = "Match finished"
            }
        }
    }
    private fun openOfficialMatch(m: Match) {
        // Aik click: official stream/app jahan available hai (paid ho to un ki subscription)
        try { startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(m.url))) }
        catch (e: Exception) {
            Toast.makeText(this, "Official app/site could not open.", Toast.LENGTH_LONG).show() }
    }

    private fun matchCard(m: Match): View {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; background = strokeRound(card, 18, Color.parseColor("#31549B"))
            setPadding(dp(14), dp(12), dp(14), dp(12))
            layoutParams = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(8) }
        }
        val titleRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        titleRow.addView(TextView(this).apply {
            text = "🏏 " + m.title; textSize = 17f; setTextColor(white)
            typeface = AppFonts.bold
            layoutParams = LinearLayout.LayoutParams(0, -2, 1f)
        })
        // Paid / Free label saaf pill mein
        val (pillText, pillColors) = when {
            isPaid(m) -> "🔒 PAID" to intArrayOf(
                Color.parseColor("#8B5CF6"), Color.parseColor("#5B21B6"))
            isGuideOnly(m) -> "TO BE CONFIRMED" to intArrayOf(
                Color.parseColor("#F59E0B"), Color.parseColor("#B45309"))
            else -> "FREE / TV" to intArrayOf(
                Color.parseColor("#22C55E"), Color.parseColor("#166534"))
        }
        titleRow.addView(TextView(this).apply {
            text = pillText; textSize = 11f; typeface = AppFonts.bold
            setTextColor(white); background = gradientBox(pillColors, 14)
            setPadding(dp(10), dp(5), dp(10), dp(5))
        })
        box.addView(titleRow)
        box.addView(TextView(this).apply {
            text = "PKT: ${fmtTime(m.startMillis, "Asia/Karachi")}  •  IST: ${fmtTime(m.startMillis, "Asia/Kolkata")}\n" +
                "${m.venue}\n${s("watchOn")}: ${m.watch}" +
                if (isPaid(m)) "\nPaid match — official app subscription required." else "" +
                if (m.timeNote.isNotBlank()) "\n⚠ ${m.timeNote}" else ""
            textSize = 14f; setTextColor(muted); setPadding(0, dp(4), 0, dp(10))
        })
        // Play Live + countdown
        val playBtn = Button(this).apply {
            isAllCaps = false; textSize = 16f; typeface = AppFonts.bold
            layoutParams = LinearLayout.LayoutParams(-1, dp(56))
                .apply { bottomMargin = dp(8) }
            setOnClickListener { openOfficialMatch(m) }
        }
        updatePlayButton(m, playBtn)
        countdownTargets.add(m to playBtn)
        countdownHandler.removeCallbacks(countdownRunnable)
        countdownHandler.postDelayed(countdownRunnable, 1000)
        box.addView(playBtn)

        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        val isSet = reminderIds().contains(m.id)
        row.addView(Button(this).apply {
            text = if (isSet) s("remindOn") else s("remind"); isAllCaps = false; textSize = 13f
            setTextColor(if (isSet) Color.parseColor("#081733") else white)
            background = round(if (isSet) gold else Color.parseColor("#1B3A7A"), 20)
            layoutParams = LinearLayout.LayoutParams(0, dp(44), 1f).apply { rightMargin = dp(8) }
            setPadding(dp(14), 0, dp(14), 0)
            setOnClickListener { toggleReminder(m) }
        })
        row.addView(Button(this).apply {
            text = s("officialApp"); isAllCaps = false; textSize = 13f
            setTextColor(white); background = round(Color.parseColor("#1B3A7A"), 20)
            layoutParams = LinearLayout.LayoutParams(0, dp(44), 1f)
            setPadding(dp(14), 0, dp(14), 0)
            setOnClickListener { openOfficialMatch(m) }
        })
        box.addView(row)
        return box
    }
    private fun toggleReminder(m: Match) {
        val ids = reminderIds()
        if (ids.contains(m.id)) {
            ids.remove(m.id); Reminders.cancel(this, m)
            prefs.edit().putStringSet("reminders", ids).apply()
            Toast.makeText(this, s("remindOff"), Toast.LENGTH_SHORT).show()
        } else if (Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            // v0.5: pehle permission ka jawab, phir reminder — deny par jhoota "lag gaya" nahi
            pendingMatch = m
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 42)
            return
        } else {
            scheduleReminder(m)
        }
        render()
    }

    private fun scheduleReminder(m: Match) {
        if (Reminders.schedule(this, m)) {
            val ids = reminderIds(); ids.add(m.id)
            prefs.edit().putStringSet("reminders", ids).apply()
            Toast.makeText(this, s("remindSet"), Toast.LENGTH_LONG).show()
        } else {
            Toast.makeText(this, m.title, Toast.LENGTH_SHORT).show()
        }
    }
    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>,
                                            grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode != 42) return
        val m = pendingMatch; pendingMatch = null
        if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            if (m != null) scheduleReminder(m)
        } else {
            Toast.makeText(this, s("remindDenied"), Toast.LENGTH_LONG).show()
        }
        render()
    }

    // v2.5 TV mode: voice search, search history chips, remote channel zap
    private fun saveHistory(q: String) {
        val clean = q.trim().lowercase()
        if (clean.length < 2) return
        val old = (prefs.getString("search_history", "") ?: "")
            .split("|").filter { it.isNotBlank() && it != clean }
        prefs.edit().putString("search_history",
            (listOf(clean) + old).take(8).joinToString("|")).apply()
        refreshHistory()
    }
    private fun refreshHistory() {
        if (!::historyRow.isInitialized) return
        historyRow.removeAllViews()
        val items = (prefs.getString("search_history", "") ?: "")
            .split("|").filter { it.isNotBlank() }
        if (items.isEmpty()) { historyRow.visibility = View.GONE; return }
        historyRow.visibility = View.VISIBLE
        historyRow.addView(TextView(this).apply {
            text = "🕘"; textSize = 16f; gravity = Gravity.CENTER
            setPadding(dp(4), 0, dp(8), 0)
        })
        for (q in items) historyRow.addView(Button(this).apply {
            text = q; isAllCaps = false; textSize = 14f; typeface = AppFonts.bold
            setTextColor(white); background = strokeRound(card, 20, Color.parseColor("#31549B"))
            layoutParams = LinearLayout.LayoutParams(-2, dp(44)).apply { rightMargin = dp(8) }
            setPadding(dp(16), 0, dp(16), 0)
            setOnClickListener { searchView.setText(q) }
        })
        AppFonts.applyTo(historyRow); TvMode.apply(historyRow)
    }
    private fun zapLive(dir: Int) {
        val live = sorted(all.filter { it.kind == "LIVE" && it.url.isNotBlank() })
        if (live.isEmpty()) return
        val cur = live.indexOfFirst { it.id == recentIds().firstOrNull() }
        val next = live[(cur + dir).mod(live.size)]
        Toast.makeText(this, next.name, Toast.LENGTH_SHORT).show()
        open(next)
    }
    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        if (event.action == KeyEvent.ACTION_DOWN) {
            when (event.keyCode) {
                KeyEvent.KEYCODE_SEARCH, KeyEvent.KEYCODE_ASSIST -> {
                    TvMode.startVoice(this, 77, "Channel, match ya drama bolen"); return true }
                KeyEvent.KEYCODE_CHANNEL_UP, KeyEvent.KEYCODE_MEDIA_NEXT -> { zapLive(1); return true }
                KeyEvent.KEYCODE_CHANNEL_DOWN, KeyEvent.KEYCODE_MEDIA_PREVIOUS -> { zapLive(-1); return true }
            }
        }
        return super.dispatchKeyEvent(event)
    }
    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        @Suppress("DEPRECATION") super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 77 && resultCode == RESULT_OK) {
            TvMode.voiceResult(data)?.let { saveHistory(it); searchView.setText(it) }
        }
    }

    private fun menuButton(label: String, action: () -> Unit) = Button(this).apply {
        text = label; isAllCaps = false; textSize = 16f; typeface = AppFonts.bold
        setTextColor(white); background = strokeRound(card, 16, Color.parseColor("#31549B"))
        gravity = Gravity.CENTER_VERTICAL or Gravity.START
        setPadding(dp(18), 0, dp(18), 0)
        layoutParams = LinearLayout.LayoutParams(-1, dp(58)).apply { topMargin = dp(10) }
        setOnClickListener { action() }
    }

    override fun onCreate(s0: Bundle?) {
        super.onCreate(s0)
        AppFonts.init(this)
        all = Channels.load(this)
        prefs.edit().putInt("launches", prefs.getInt("launches", 0) + 1).apply()
        intent?.getStringExtra("tab")?.let { tab = it }
        val root = LinearLayout(this).apply {
            orientation = if (tv) LinearLayout.HORIZONTAL else LinearLayout.VERTICAL
            background = GradientDrawable(GradientDrawable.Orientation.TL_BR,
                intArrayOf(Color.parseColor("#0A1E46"), Color.parseColor("#123B7A"),
                    Color.parseColor("#25165C"), Color.parseColor("#050B1A")))
        }
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(16), dp(14), dp(12), dp(8))
        }
        val logoId = resources.getIdentifier("ic_launcher", "mipmap", packageName)
        if (logoId != 0) header.addView(ImageView(this).apply {
            setImageResource(logoId); contentDescription = "Pro TV Live"
            scaleType = ImageView.ScaleType.CENTER_CROP
            background = strokeRound(Color.parseColor("#0B2A5E"), 14, gold)
            layoutParams = LinearLayout.LayoutParams(dp(50), dp(50)).apply { rightMargin = dp(12) }
        })
        val titleBox = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, -2, 1f)
        }
        titleBox.addView(TextView(this).apply {
            text = "Pro TV Live"; textSize = 26f; setTextColor(white)
            typeface = AppFonts.bold; includeFontPadding = false
        })
        subtitle = TextView(this).apply {
            textSize = 13f; setTextColor(gold); typeface = AppFonts.bold
        }
        titleBox.addView(subtitle)
        header.addView(titleBox)
        fun headerBtn(icon: String, desc: String, action: () -> Unit) = Button(this).apply {
            text = icon; textSize = 19f; isAllCaps = false; contentDescription = desc
            setTextColor(white); background = strokeRound(card, 24, Color.parseColor("#31549B"))
            layoutParams = LinearLayout.LayoutParams(dp(48), dp(48)).apply { leftMargin = dp(8) }
            setPadding(0, 0, 0, 0)
            setOnClickListener { action() }
        }
        header.addView(headerBtn("🎤", "Voice search") {
            TvMode.startVoice(this, 77, "Channel, match ya drama bolen") })
        header.addView(headerBtn("💬", s("support")) {
            startActivity(Intent(this, SupportActivity::class.java)) })
        header.addView(headerBtn("↗", s("share")) { shareApp() })
        val column = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        column.addView(header)
        searchView = EditText(this).apply {
            setHintTextColor(muted); setTextColor(white); textSize = 16f
            background = strokeRound(Color.parseColor("#0E2A5C"), 28, Color.parseColor("#31549B"))
            setPadding(dp(20), 0, dp(20), 0); setSingleLine(true)
            layoutParams = LinearLayout.LayoutParams(-1, dp(56)).apply {
                setMargins(dp(16), dp(4), dp(16), dp(10)) }
        }
        searchView.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(e: Editable?) {
                query = e.toString().trim().lowercase(); render()
            }
            override fun beforeTextChanged(c: CharSequence?, a: Int, b: Int, d: Int) {}
            override fun onTextChanged(c: CharSequence?, a: Int, b: Int, d: Int) {}
        })
        column.addView(searchView)
        historyRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL
            visibility = View.GONE
            layoutParams = LinearLayout.LayoutParams(-1, -2)
                .apply { setMargins(dp(16), 0, dp(16), dp(8)) }
        }
        column.addView(HorizontalScrollView(this).apply {
            isHorizontalScrollBarEnabled = false; addView(historyRow) })
        val scroll = ScrollView(this).apply {
            layoutParams = LinearLayout.LayoutParams(-1, 0, 1f)
        }
        content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; setPadding(dp(14), dp(2), dp(14), dp(20))
        }
        scroll.addView(content); column.addView(scroll)
        tabsLayout = LinearLayout(this).apply {
            orientation = if (tv) LinearLayout.VERTICAL else LinearLayout.HORIZONTAL
            if (tv) layoutParams = LinearLayout.LayoutParams(dp(156), -1)
            background = GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
                intArrayOf(Color.parseColor("#081733"), Color.parseColor("#172554"),
                    Color.parseColor("#081733")))
            setPadding(dp(6), dp(6), dp(6), dp(8))
            elevation = dp(12).toFloat()
        }
        val tabIcons = mapOf("Home" to "🏠", "Categories" to "📺", "Sports" to "🏆",
            "Favorites" to "❤️", "More" to "☰")
        for (tname in listOf("Home", "Categories", "Sports", "Favorites", "More")) {
            val tabBox = LinearLayout(this).apply {
                tag = tname; orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER; isClickable = true; isFocusable = true
                contentDescription = tname
                setPadding(dp(2), dp(5), dp(2), dp(5))
                layoutParams = if (tv) LinearLayout.LayoutParams(-1, dp(92))
                    .apply { setMargins(dp(4), dp(4), dp(4), dp(4)) }
                else LinearLayout.LayoutParams(0, dp(64), 1f)
                    .apply { setMargins(dp(2), 0, dp(2), 0) }
                setOnClickListener {
                    tab = tname; selectedCategory = null
                    query = ""; searchView.setText(""); refreshChrome(); render()
                }
            }
            tabBox.addView(TextView(this).apply {
                text = tabIcons[tname]; textSize = 21f; gravity = Gravity.CENTER
                includeFontPadding = false
            })
            tabBox.addView(TextView(this).apply {
                textSize = 11f; gravity = Gravity.CENTER; maxLines = 1
                ellipsize = android.text.TextUtils.TruncateAt.END
                typeface = AppFonts.bold; includeFontPadding = false
                layoutParams = LinearLayout.LayoutParams(-1, -2)
            })
            tabsLayout.addView(tabBox)
        }
        if (tv) {
            column.layoutParams = LinearLayout.LayoutParams(0, -1, 1f)
            root.addView(tabsLayout); root.addView(column)
        } else {
            column.layoutParams = LinearLayout.LayoutParams(-1, 0, 1f)
            root.addView(column); root.addView(tabsLayout)
        }
        setContentView(root)
        AppFonts.applyTo(root)
        TvMode.overscan(root); TvMode.apply(root)
        if (tv) {
            requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
            tabsLayout.getChildAt(0)?.post { tabsLayout.getChildAt(0)?.requestFocus() }
        }
        refreshHistory()
        refreshChrome()
        if (!prefs.getBoolean("setup_done", false)) firstRun()
        render()
        // Step 5: background remote-config check; fail ho to bundled/cache list waisi rahegi
        Channels.fetchRemote(this) { updated, _ ->
            if (updated) runOnUiThread { all = Channels.load(this); render() }
        }
    }

    /** Zuban badalte hi header, search aur tabs ke labels foran badal jate hain. */
    private fun refreshChrome() {
        subtitle.text = s("subtitle").trim()
        searchView.hint = "🔍  " + s("search")
        for (i in 0 until tabsLayout.childCount) {
            val box = tabsLayout.getChildAt(i) as LinearLayout
            val selected = box.tag == tab
            box.background = if (selected) round(gold, 18) else null
            val label = box.getChildAt(1) as TextView
            label.text = s(box.tag as String)
            label.setTextColor(if (selected) Color.parseColor("#081733") else muted)
            box.contentDescription = label.text
        }
    }

    private fun firstRun() {
        val codes = arrayOf("PK", "IN", "BOTH", "DIASPORA")
        val labels = arrayOf(s("pakistan"), s("india"), s("both"), s("diaspora"))
        AlertDialog.Builder(this).setTitle("Select your country")
            .setItems(labels) { _, c ->
                prefs.edit().putString("lang", "English").putString("country", codes[c])
                    .putBoolean("setup_done", true).apply()
                selectedCategory = null; refreshChrome(); render()
            }.setNegativeButton("Skip") { _, _ ->
                prefs.edit().putString("lang", "English").putString("country", "BOTH")
                    .putBoolean("setup_done", true).apply()
                refreshChrome(); render()
            }.setCancelable(false).show()
    }

    private fun shade(color: Int, factor: Float): Int {
        fun ch(v: Int) = if (factor >= 0f)
            (v + (255 - v) * factor).toInt().coerceIn(0, 255)
        else (v * (1f + factor)).toInt().coerceIn(0, 255)
        return Color.rgb(ch(Color.red(color)), ch(Color.green(color)), ch(Color.blue(color)))
    }
    private fun round(color: Int, radius: Int) = GradientDrawable(
        GradientDrawable.Orientation.TL_BR,
        intArrayOf(shade(color, 0.16f), color, shade(color, -0.22f))).apply {
        cornerRadius = dp(radius).toFloat()
    }
    private fun strokeRound(color: Int, radius: Int, stroke: Int) = GradientDrawable(
        GradientDrawable.Orientation.TL_BR,
        intArrayOf(shade(color, 0.20f), color, shade(color, -0.28f))).apply {
        cornerRadius = dp(radius).toFloat(); setStroke(dp(1), stroke)
    }
    private fun tr(ur: String, hi: String, en: String) = en

    /** Asal official channel logo: pehle APK ke andar bundled (assets/logos/<id>.jpg,
     *  baghair internet bhi dikhega), phir network avatar, fail ho to initials. */
    private fun loadPic(img: ImageView, ch: Channel?) {
        if (ch == null) return
        val cached = avatarCache[ch.id]
        if (cached != null) { img.setImageBitmap(cached); return }
        try {
            val bmp = assets.open("logos/${ch.id}.jpg").use { BitmapFactory.decodeStream(it) }
            if (bmp != null) { avatarCache[ch.id] = bmp; img.setImageBitmap(bmp); return }
        } catch (e: Exception) { /* bundled nahi, network try karo */ }
        if (ch.avatar.isBlank()) return
        Thread {
            try {
                val bmp = java.net.URL(ch.avatar).openStream().use {
                    BitmapFactory.decodeStream(it) }
                if (bmp != null) { avatarCache[ch.id] = bmp
                    runOnUiThread { img.setImageBitmap(bmp) } }
            } catch (e: Exception) { }
        }.start()
    }

    /** Social/Videos cards: apne generic icons, un ke rangon se milte gradient — original logo/trademark nahi. */
    private fun socialStyle(ch: Channel): Triple<String, IntArray, Int>? = when (ch.name) {
        "Friends Feed" -> Triple("👥",
            intArrayOf(Color.parseColor("#38BDF8"), Color.parseColor("#1877F2"), Color.parseColor("#0D47A1")), white)
        "Photos / Short Clips" -> Triple("📷",
            intArrayOf(Color.parseColor("#833AB4"), Color.parseColor("#FD1D1D"), Color.parseColor("#FCB045")), white)
        "Short Videos" -> Triple("▶",
            intArrayOf(Color.parseColor("#25F4EE"), Color.parseColor("#111827"), Color.parseColor("#FE2C55")), white)
        "Videos / Songs" -> Triple("▶",
            intArrayOf(Color.parseColor("#FF6B6B"), Color.parseColor("#E62117"), Color.parseColor("#991B1B")), white)
        else -> null
    }
    private fun gradientBox(colors: IntArray, radius: Int) =
        GradientDrawable(GradientDrawable.Orientation.TL_BR, colors).apply {
            cornerRadius = dp(radius).toFloat() }

    private fun initialsOf(name: String) = name.split(" ").filter { it.isNotBlank() }
        .take(2).joinToString("") { it.take(1) }.uppercase()

    /** v0.9: channel tile — bari asal pic, naam, LIVE badge, favorite dil. */
    private fun channelTile(ch: Channel): View {
        val tile = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = strokeRound(card, 18, Color.parseColor("#31549B"))
            setPadding(dp(8), dp(8), dp(8), dp(10))
            layoutParams = LinearLayout.LayoutParams(0, dp(206), 1f)
                .apply { setMargins(dp(4), dp(4), dp(4), dp(4)) }
            isClickable = true; isFocusable = true; contentDescription = ch.name
            setOnClickListener { open(ch) }
        }
        val picBox = FrameLayout(this).apply {
            layoutParams = LinearLayout.LayoutParams(-1, dp(80))
        }
        val social = socialStyle(ch)
        picBox.addView(TextView(this).apply {
            text = social?.first ?: initialsOf(ch.name)
            textSize = if (social != null) 42f else 26f
            setTextColor(social?.third ?: Color.parseColor("#081733"))
            typeface = AppFonts.bold
            gravity = Gravity.CENTER
            background = if (social != null) gradientBox(social.second, 14)
                else GradientDrawable(GradientDrawable.Orientation.TL_BR,
                    intArrayOf(Color.parseColor("#FDE68A"), gold, Color.parseColor("#D97706"))).apply {
                    cornerRadius = dp(14).toFloat() }
            layoutParams = FrameLayout.LayoutParams(-1, -1)
        })
        val img = ImageView(this).apply {
            scaleType = ImageView.ScaleType.CENTER_CROP; contentDescription = ch.name
            layoutParams = FrameLayout.LayoutParams(-1, -1)
        }
        picBox.addView(img); loadPic(img, ch)
        if (ch.kind == "LIVE") picBox.addView(TextView(this).apply {
            text = "● LIVE"; textSize = 10f; typeface = AppFonts.bold
            setTextColor(white); background = round(Color.parseColor("#D92323"), 10)
            setPadding(dp(7), dp(2), dp(7), dp(2))
            layoutParams = FrameLayout.LayoutParams(-2, -2).apply {
                gravity = Gravity.TOP or Gravity.START
                setMargins(dp(6), dp(6), 0, 0) }
        })
        val fav = favs().contains(ch.id.toString())
        picBox.addView(Button(this).apply {
            text = if (fav) "♥" else "♡"; textSize = 18f; isAllCaps = false
            setTextColor(if (fav) gold else white)
            background = round(Color.argb(150, 5, 15, 38), 18)
            contentDescription = s("Favorites") + ": " + ch.name
            setPadding(0, 0, 0, 0)
            layoutParams = FrameLayout.LayoutParams(dp(38), dp(38)).apply {
                gravity = Gravity.TOP or Gravity.END
                setMargins(0, dp(5), dp(5), 0) }
            setOnClickListener {
                val f = favs()
                if (fav) f.remove(ch.id.toString()) else f.add(ch.id.toString())
                prefs.edit().putStringSet("favs", f).apply(); render()
            }
        })
        tile.addView(picBox)
        tile.addView(TextView(this).apply {
            text = ch.name; textSize = 13.5f; setTextColor(white)
            typeface = AppFonts.bold; maxLines = 2
            ellipsize = android.text.TextUtils.TruncateAt.END
            setPadding(dp(2), dp(8), dp(2), 0)
            minLines = 2; includeFontPadding = false
            layoutParams = LinearLayout.LayoutParams(-1, dp(54))
        })
        tile.addView(TextView(this).apply {
            text = when (ch.kind) {
                "LIVE" -> "🔴 " + s("live")
                "VIDEOS" -> "▶ " + s("videos")
                else -> s("guide")
            } + " • " + when (ch.country) {
                "PK" -> s("pakistan"); "IN" -> s("india"); else -> s("world") }
            textSize = 11f; setTextColor(muted); maxLines = 1
            ellipsize = android.text.TextUtils.TruncateAt.END
            setPadding(dp(2), dp(2), dp(2), 0)
        })
        return tile
    }
    private fun channelGrid(list: List<Channel>, cols: Int = if (tv) 6 else 3): View {
        val box = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        for (chunk in list.chunked(cols)) {
            val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
            chunk.forEach { row.addView(channelTile(it)) }
            repeat(cols - chunk.size) {
                row.addView(View(this).apply {
                    layoutParams = LinearLayout.LayoutParams(0, 1, 1f)
                        .apply { setMargins(dp(4), dp(4), dp(4), dp(4)) } })
            }
            box.addView(row)
        }
        return box
    }
    private fun sectionHeader(title: String, seeAll: (() -> Unit)? = null): View {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL
            setPadding(0, dp(16), 0, dp(6))
        }
        row.addView(TextView(this).apply {
            text = title; textSize = 20f; setTextColor(white)
            typeface = AppFonts.bold
            layoutParams = LinearLayout.LayoutParams(0, -2, 1f)
        })
        if (seeAll != null) row.addView(Button(this).apply {
            text = tr("سب دیکھیں ›", "सभी देखें ›", "See all ›")
            textSize = 13f; isAllCaps = false; typeface = AppFonts.bold
            setTextColor(gold); background = null; setPadding(dp(8), 0, 0, 0)
            layoutParams = LinearLayout.LayoutParams(-2, dp(44))
            setOnClickListener { seeAll() }
        })
        return row
    }
    /** Home banner card — asal channel pic par title + gold button. */
    private fun bannerCard(title: String, sub: String, button: String,
                           pic: Channel?, action: () -> Unit): View {
        val frame = FrameLayout(this).apply {
            background = GradientDrawable(GradientDrawable.Orientation.TL_BR,
                intArrayOf(Color.parseColor("#1D4ED8"), Color.parseColor("#312E81"), Color.parseColor("#081733"))).apply {
                cornerRadius = dp(20).toFloat()
                setStroke(dp(1), Color.parseColor("#31549B")) }
            layoutParams = LinearLayout.LayoutParams(-1, dp(168))
                .apply { topMargin = dp(8); bottomMargin = dp(8) }
            isClickable = true; isFocusable = true; contentDescription = title
            setOnClickListener { action() }
        }
        val img = ImageView(this).apply {
            scaleType = ImageView.ScaleType.CENTER_CROP; contentDescription = title
            layoutParams = FrameLayout.LayoutParams(-1, -1)
        }
        frame.addView(img); loadPic(img, pic)
        frame.addView(View(this).apply {
            background = GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
                intArrayOf(Color.argb(235, 5, 15, 38), Color.argb(70, 5, 15, 38)))
            layoutParams = FrameLayout.LayoutParams(-1, -1)
        })
        val texts = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(18), dp(14), dp(90), dp(14))
            layoutParams = FrameLayout.LayoutParams(-1, -1)
        }
        texts.addView(TextView(this).apply {
            text = title; textSize = 23f; setTextColor(white)
            typeface = AppFonts.bold
        })
        texts.addView(TextView(this).apply {
            text = sub; textSize = 14f; setTextColor(muted)
            setPadding(0, dp(4), 0, dp(10))
        })
        texts.addView(Button(this).apply {
            text = "▶  $button"; textSize = 14f; isAllCaps = false
            typeface = AppFonts.bold
            setTextColor(Color.parseColor("#081733")); background = round(gold, 22)
            setPadding(dp(18), 0, dp(18), 0)
            layoutParams = LinearLayout.LayoutParams(-2, dp(46))
            setOnClickListener { action() }
        })
        frame.addView(texts)
        return frame
    }
    private fun quickRow(): View {
        val newsCat = if (countryPref() == "IN") "India News" else "Pakistan News"
        val dramaCat = if (countryPref() == "IN") "Drama India" else "Drama Pakistan"
        fun goCategory(cat: String) {
            tab = "Categories"; selectedCategory = cat; refreshChrome(); render()
        }
        val items = listOf(
            Triple("🏏", tr("لائیو میچ", "लाइव मैच", "Live Match")) {
                searchView.setText("live match") },
            Triple("🆕", "Latest Movies") {
                tab = "LatestMovies"; refreshChrome(); render() },
            Triple("🔴", tr("لائیو خبریں", "लाइव न्यूज़", "Live News")) { goCategory(newsCat) },
            Triple("🎬", catName("Movies")) { goCategory("Movies") },
            Triple("🍿", "Web Series") { goCategory("Web Series") },
            Triple("🏏", s("Sports")) { tab = "Sports"; refreshChrome(); render() },
            Triple("🧸", tr("کارٹون", "कार्टून", "Cartoon")) { goCategory("Kids / Cartoons") },
            Triple("📚", "Kids Learning") { goCategory("Kids Learning") },
            Triple("🎵", tr("گانے", "गाने", "Songs")) {
                all.firstOrNull { it.category == "Videos / Songs" }?.let { open(it) } },
            Triple("🎭", tr("ڈرامے", "ड्रामा", "Drama")) { goCategory(dramaCat) })
        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        for ((icon, label, action) in items) row.addView(LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER
            background = strokeRound(card, 18, Color.parseColor("#31549B"))
            isClickable = true; isFocusable = true; contentDescription = label
            layoutParams = LinearLayout.LayoutParams(dp(88), dp(92))
                .apply { rightMargin = dp(10) }
            setOnClickListener { action() }
            addView(TextView(this@MainActivity).apply {
                text = icon; textSize = 26f; gravity = Gravity.CENTER
                includeFontPadding = false
            })
            addView(TextView(this@MainActivity).apply {
                text = label; textSize = 12.5f; setTextColor(white)
                typeface = AppFonts.bold; gravity = Gravity.CENTER
                maxLines = 2; ellipsize = android.text.TextUtils.TruncateAt.END
                setPadding(dp(4), dp(4), dp(4), 0)
            })
        })
        return HorizontalScrollView(this).apply {
            isHorizontalScrollBarEnabled = false
            layoutParams = LinearLayout.LayoutParams(-1, -2)
                .apply { topMargin = dp(4); bottomMargin = dp(4) }
            addView(row)
        }
    }



    /** v1.2 modern glass card: halka transparent safed gradient + bareek kinara. */
    private fun glass(radius: Int, alpha: Int = 30) = GradientDrawable(
        GradientDrawable.Orientation.TL_BR,
        intArrayOf(Color.argb(alpha, 255, 255, 255),
            Color.argb(alpha / 2, 255, 255, 255),
            Color.argb(alpha / 3, 160, 190, 255))).apply {
        cornerRadius = dp(radius).toFloat()
        setStroke(dp(1), Color.argb(72, 255, 255, 255))
    }

    private fun sectionHeading(text: String) = TextView(this).apply {
        this.text = text.uppercase(); textSize = 13f; setTextColor(gold)
        typeface = AppFonts.bold; letterSpacing = 0.14f
        setPadding(dp(4), dp(22), 0, dp(4))
    }

    // ---------- More page: profile header, stats, icon menu rows ----------
    private fun statCard(value: String, label: String, icon: String, colors: IntArray): View =
        LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER
            background = glass(20, 34); elevation = dp(4).toFloat()
            setPadding(dp(6), dp(14), dp(6), dp(14))
            layoutParams = LinearLayout.LayoutParams(0, -2, 1f)
                .apply { setMargins(dp(4), dp(6), dp(4), dp(4)) }
            addView(TextView(this@MainActivity).apply {
                text = icon; textSize = 17f; gravity = Gravity.CENTER
                includeFontPadding = false; background = gradientBox(colors, 22)
                layoutParams = LinearLayout.LayoutParams(dp(44), dp(44)) })
            addView(TextView(this@MainActivity).apply {
                text = value; textSize = 23f; setTextColor(white)
                typeface = AppFonts.bold; gravity = Gravity.CENTER
                includeFontPadding = false; setPadding(0, dp(8), 0, 0) })
            addView(TextView(this@MainActivity).apply {
                text = label; textSize = 11.5f; setTextColor(muted)
                typeface = AppFonts.bold; gravity = Gravity.CENTER; maxLines = 1
                includeFontPadding = false; setPadding(0, dp(3), 0, 0) })
        }

    private fun menuRow(icon: String, colors: IntArray, title: String, subtitle: String,
                        action: () -> Unit): View =
        LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL
            background = glass(20, 30); elevation = dp(3).toFloat()
            setPadding(dp(14), dp(13), dp(14), dp(13))
            layoutParams = LinearLayout.LayoutParams(-1, -2)
                .apply { topMargin = dp(10) }
            isClickable = true; isFocusable = true; contentDescription = title
            setOnClickListener { action() }
            addView(TextView(this@MainActivity).apply {
                text = icon; textSize = 21f; gravity = Gravity.CENTER
                includeFontPadding = false; background = gradientBox(colors, 14)
                layoutParams = LinearLayout.LayoutParams(dp(52), dp(52)) })
            addView(LinearLayout(this@MainActivity).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = LinearLayout.LayoutParams(0, -2, 1f)
                    .apply { leftMargin = dp(12); rightMargin = dp(8) }
                addView(TextView(this@MainActivity).apply {
                    text = title; textSize = 16f; setTextColor(white)
                    typeface = AppFonts.bold })
                addView(TextView(this@MainActivity).apply {
                    text = subtitle; textSize = 13f; setTextColor(muted)
                    setPadding(0, dp(2), 0, 0) })
            })
            addView(TextView(this@MainActivity).apply {
                text = "›"; textSize = 26f; setTextColor(muted)
                typeface = AppFonts.bold; gravity = Gravity.CENTER })
        }

    private fun infoDialog(title: String, message: String) {
        AlertDialog.Builder(this).setTitle(title).setMessage(message)
            .setPositiveButton(s("ok"), null).show()
    }
    private fun confirmDialog(title: String, message: String, action: () -> Unit) {
        AlertDialog.Builder(this).setTitle(title).setMessage(message)
            .setPositiveButton("Clear") { _, _ -> action() }
            .setNegativeButton(s("cancel"), null).show()
    }

    private fun heading(text: String) = TextView(this).apply {
        this.text = text; textSize = 20f; setTextColor(white)
        typeface = AppFonts.bold; setPadding(0, dp(14), 0, dp(8))
    }
    private fun body(text: String) = TextView(this).apply {
        this.text = text; textSize = 15f; setTextColor(muted); setLineSpacing(0f, 1.15f); setPadding(0, dp(4), 0, dp(4))
    }

    private fun channelRow(ch: Channel): View {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL
            background = round(card, 14); setPadding(dp(14), dp(12), dp(10), dp(12))
            layoutParams = LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(8) }
            isClickable = true
            setOnClickListener { open(ch) }
        }
        // v0.5: asal channel logo (official avatar), na mile to 2-harf initials
        val initials = ch.name.split(" ").filter { it.isNotBlank() }
            .take(2).joinToString("") { it.take(1) }.uppercase()
        val logoBox = FrameLayout(this).apply {
            layoutParams = LinearLayout.LayoutParams(dp(52), dp(52))
        }
        val social = socialStyle(ch)
        logoBox.addView(TextView(this).apply {
            text = social?.first ?: initials
            textSize = if (social != null) 24f else 17f
            setTextColor(social?.third ?: Color.parseColor("#081733"))
            typeface = AppFonts.bold; gravity = Gravity.CENTER
            background = if (social != null) gradientBox(social.second, 12) else round(gold, 10)
            layoutParams = FrameLayout.LayoutParams(-1, -1)
        })
        val img = ImageView(this).apply {
            scaleType = ImageView.ScaleType.CENTER_CROP
            contentDescription = ch.name
            layoutParams = FrameLayout.LayoutParams(-1, -1)
        }
        logoBox.addView(img); loadPic(img, ch)
        row.addView(logoBox)
        val mid = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, -2, 1f).apply { leftMargin = dp(12) }
        }
        mid.addView(TextView(this).apply {
            text = ch.name; textSize = 17f; setTextColor(white); typeface = AppFonts.bold
        })
        val label = if (ch.category == "Videos / Songs") "▶ " + s("videosSongs") + " • " + s("officialSource")
        else when (ch.kind) {
            "LIVE" -> "🔴 " + s("live") + " • " + s("officialSource")
            "VIDEOS" -> "▶ " + s("videos") + " • " + s("officialSource")
            else -> s("guide") + " • " + s("officialApp")
        }
        val countryLabel = when (ch.country) {
            "PK" -> s("pakistan"); "IN" -> s("india"); else -> s("world")
        }
        mid.addView(TextView(this).apply {
            text = "$label • $countryLabel\n${ch.note}"; textSize = 14f; setTextColor(muted)
        })
        row.addView(mid)
        val fav = favs().contains(ch.id.toString())
        row.addView(Button(this).apply {
            text = if (fav) "♥" else "♡"; textSize = 22f
            contentDescription = if (fav) s("Favorites") + ": " + ch.name else ch.name
            setTextColor(if (fav) gold else muted); background = null
            layoutParams = LinearLayout.LayoutParams(dp(48), dp(48))
            setOnClickListener {
                val f = favs()
                if (fav) f.remove(ch.id.toString()) else f.add(ch.id.toString())
                prefs.edit().putStringSet("favs", f).apply(); render()
            }
        })
        return row
    }

    /** Step 2: har category ka alag page — card tap par detail khulta hai. */
    private fun categoryCard(cat: String, items: List<Channel>): View {
        val liveCount = items.count { it.kind == "LIVE" }
        val icon = when (cat) {
            "Pakistan News", "India News", "World News" -> "📰"
            "Drama Pakistan", "Drama India" -> "🎭"
            "Movies" -> "🎬"; "Web Series" -> "🍿"; "Videos / Songs" -> "🎵"; "Social" -> "👥"
            "Sports Guide", "Sports Highlights" -> "🏏"
            "Kids / Cartoons" -> "🧸"; "Kids Learning" -> "📚"; "Music" -> "🎧"; "Cooking" -> "🍳"
            "Travel" -> "✈️"; "Wildlife / Science" -> "🦁"; "Education" -> "📚"
            "Religious" -> "🕌"; else -> "📺"
        }
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = strokeRound(card, 18, Color.parseColor("#31549B"))
            setPadding(dp(14), dp(14), dp(14), dp(14))
            layoutParams = LinearLayout.LayoutParams(0, dp(132), 1f)
                .apply { setMargins(dp(4), dp(4), dp(4), dp(4)) }
            isClickable = true; isFocusable = true; contentDescription = catName(cat)
            setOnClickListener { selectedCategory = cat; render() }
        }
        val top = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL
        }
        top.addView(TextView(this).apply {
            text = icon; textSize = 30f; includeFontPadding = false
            layoutParams = LinearLayout.LayoutParams(0, -2, 1f)
        })
        if (liveCount > 0) top.addView(TextView(this).apply {
            text = "● $liveCount LIVE"; textSize = 10f; typeface = AppFonts.bold
            setTextColor(white); background = round(Color.parseColor("#D92323"), 10)
            setPadding(dp(7), dp(3), dp(7), dp(3))
        })
        box.addView(top)
        box.addView(TextView(this).apply {
            text = catName(cat); textSize = 17f; setTextColor(white)
            typeface = AppFonts.bold; maxLines = 2
            ellipsize = android.text.TextUtils.TruncateAt.END
            setPadding(0, dp(10), 0, 0)
            layoutParams = LinearLayout.LayoutParams(-1, 0, 1f)
        })
        box.addView(TextView(this).apply {
            text = "${items.size} ${s("channels")}  ›"; textSize = 13f; setTextColor(gold)
            typeface = AppFonts.bold
        })
        return box
    }


    // ---------- v2.6: Latest Movies ----------
    // Sab Movies channels (official YouTube walay) ke RSS feed se nayi
    // asal full films: scenes/songs/trailers/shorts filter, "full movie /
    // hindi dubbed / telefilm" walay title hi list mein. Natija time ke
    // hisab se (sab se nayi pehle), aik channel se zyada se zyada 2.
    // Cache: memory + phone par (30 min fresh), offline par purani list.
    private fun agoText(ms: Long): String {
        if (ms <= 0) return ""
        val mins = ((System.currentTimeMillis() - ms) / 60000).coerceAtLeast(0)
        return when {
            mins < 2 -> "just now"
            mins < 60 -> "$mins minutes ago"
            mins < 120 -> "1 hour ago"
            mins < 60 * 24 -> "${mins / 60} hours ago"
            mins < 60 * 48 -> "1 day ago"
            else -> "${mins / (60 * 24)} days ago"
        }
    }
    private fun loadLatestCache() {
        if (latestMovies.isNotEmpty()) return
        try {
            val arr = org.json.JSONArray(prefs.getString("latest_movies", "[]") ?: "[]")
            val list = ArrayList<LatestMovie>()
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                list.add(LatestMovie(o.getString("v"), o.getString("t"),
                    o.getInt("c"), o.getString("cn"), o.getLong("p"),
                    o.optString("th")))
            }
            latestMovies = list
            latestMoviesAt = prefs.getLong("latest_movies_at", 0)
        } catch (e: Exception) { }
    }
    private fun fetchLatestMovies(done: (List<LatestMovie>) -> Unit) {
        loadLatestCache()
        val fresh = System.currentTimeMillis() - latestMoviesAt < 30L * 60 * 1000
        if (latestMovies.isNotEmpty() && fresh) { done(latestMovies); return }
        synchronized(latestCallbacks) {
            latestCallbacks.add(done)
            if (latestFetching) return
            latestFetching = true
        }
        val movieChannels = all.filter {
            it.category == "Movies" && it.kind == "VIDEOS" && it.yt.isNotBlank() }
        Thread {
            val bad = listOf("#shorts", "#short", "teaser", "trailer", "promo",
                "recap", "coming soon", "preview", "announcement", "scene",
                "song", "jukebox", "clip", "dialogue", "status")
            val good = listOf("full movie", "full film", "telefilm",
                "full hindi", "hindi dubbed", "dubbed movie", "full telefilm")
            val pool = java.util.concurrent.Executors.newFixedThreadPool(6)
            val futures = movieChannels.map { ch ->
                pool.submit<List<LatestMovie>> {
                    val out = ArrayList<LatestMovie>()
                    try {
                        val blocked = prefs.getStringSet("blocked_${ch.yt}",
                            emptySet()) ?: emptySet()
                        val conn = java.net.URL(
                            "https://www.youtube.com/feeds/videos.xml?channel_id=${ch.yt}")
                            .openConnection() as java.net.HttpURLConnection
                        conn.connectTimeout = 8000; conn.readTimeout = 10000
                        conn.setRequestProperty("User-Agent", "Mozilla/5.0")
                        if (conn.responseCode != 200) return@submit out
                        val xml = conn.inputStream.bufferedReader()
                            .use { it.readText() }
                        val fmt = SimpleDateFormat(
                            "yyyy-MM-dd'T'HH:mm:ssXXX", Locale.US)
                        fmt.timeZone = TimeZone.getTimeZone("UTC")
                        for (e in Regex("<entry>(.*?)</entry>",
                            RegexOption.DOT_MATCHES_ALL).findAll(xml)) {
                            val block = e.value
                            if (block.contains("/shorts/")) continue
                            val vid = Regex("<yt:videoId>([\\w-]{11})</yt:videoId>")
                                .find(block)?.groupValues?.get(1) ?: continue
                            if (vid in blocked) continue
                            var title = Regex("<title>([^<]+)</title>")
                                .find(block)?.groupValues?.get(1) ?: continue
                            title = android.text.Html.fromHtml(title,
                                android.text.Html.FROM_HTML_MODE_LEGACY)
                                .toString().trim()
                            val t = title.lowercase()
                            if (bad.any { t.contains(it) }) continue
                            // Sirf asal film: full movie/dubbed/telefilm
                            // ya title mein movie/film lazmi hai.
                            if (good.none { t.contains(it) } &&
                                !t.contains("movie") && !t.contains("film"))
                                continue
                            val pubMs = try { fmt.parse(
                                Regex("<published>([^<]+)</published>")
                                    .find(block)?.groupValues?.get(1) ?: "")
                                ?.time ?: 0L } catch (ex: Exception) { 0L }
                            val thumb = Regex("<media:thumbnail url=\"([^\"]+)\"")
                                .find(block)?.groupValues?.get(1)
                                ?: "https://i.ytimg.com/vi/$vid/mqdefault.jpg"
                            out.add(LatestMovie(vid, title, ch.id, ch.name,
                                pubMs, thumb))
                        }
                    } catch (e: Exception) { }
                    out.sortedByDescending { it.publishedMs }.take(3)
                }
            }
            val allFound = ArrayList<LatestMovie>()
            for (f in futures) try { allFound.addAll(f.get()) }
                catch (e: Exception) { }
            pool.shutdown()
            // Dedupe (vid + title), sab se nayi pehle, channel cap 2
            val seenVid = mutableSetOf<String>()
            val seenTitle = mutableSetOf<String>()
            val sortedFound = allFound.sortedByDescending { it.publishedMs }
                .filter { m ->
                    val key = m.title.lowercase()
                        .replace(Regex("[^a-z0-9]"), "")
                    seenVid.add(m.vid) && (key.isBlank() || seenTitle.add(key))
                }
            val picked = ArrayList<LatestMovie>()
            val perChannel = HashMap<Int, Int>()
            for (m in sortedFound) {
                if (picked.size >= 36) break
                val n = perChannel[m.channelId] ?: 0
                if (n >= 2) continue
                perChannel[m.channelId] = n + 1; picked.add(m)
            }
            if (picked.size < 36) for (m in sortedFound) {
                if (picked.size >= 36) break
                if (m !in picked) picked.add(m)
            }
            val result = picked.sortedByDescending { it.publishedMs }
            runOnUiThread {
                if (result.isNotEmpty()) {
                    latestMovies = result
                    latestMoviesAt = System.currentTimeMillis()
                    try {
                        val arr = org.json.JSONArray()
                        for (m in result) arr.put(org.json.JSONObject().apply {
                            put("v", m.vid); put("t", m.title); put("c", m.channelId)
                            put("cn", m.channelName); put("p", m.publishedMs)
                            put("th", m.thumb) })
                        prefs.edit().putString("latest_movies", arr.toString())
                            .putLong("latest_movies_at", latestMoviesAt).apply()
                    } catch (e: Exception) { }
                }
                val cbs: List<(List<LatestMovie>) -> Unit>
                synchronized(latestCallbacks) {
                    cbs = latestCallbacks.toList(); latestCallbacks.clear()
                    latestFetching = false
                }
                cbs.forEach { it(latestMovies) }
            }
        }.start()
    }
    private fun openLatestMovie(m: LatestMovie) {
        val ch = all.firstOrNull { it.id == m.channelId } ?: return
        if (!isOnline()) {
            AlertDialog.Builder(this).setTitle(m.title)
                .setMessage(s("offlineOpen"))
                .setPositiveButton(s("retry")) { _, _ -> openLatestMovie(m) }
                .setNegativeButton(s("cancel"), null).show()
            return
        }
        recordRecent(ch.id)
        startActivity(Intent(this, PlayerActivity::class.java).apply {
            putExtra("id", ch.id); putExtra("name", ch.name)
            putExtra("url", ch.url); putExtra("note", ch.note)
            putExtra("kind", ch.kind); putExtra("lang", lang())
            putExtra("yt", ch.yt); putExtra("category", ch.category)
            putExtra("playlist", ch.playlist)
            putExtra("vid", m.vid); putExtra("vidTitle", m.title)
        })
    }
    private fun latestMovieCard(m: LatestMovie, horizontal: Boolean): View {
        val cardW = if (horizontal) dp(196) else -1
        val box = LinearLayout(this).apply {
            orientation = if (horizontal) LinearLayout.VERTICAL
                else LinearLayout.HORIZONTAL
            gravity = if (horizontal) Gravity.TOP else Gravity.CENTER_VERTICAL
            background = strokeRound(card, 16, Color.parseColor("#31549B"))
            setPadding(dp(8), dp(8), dp(8), dp(10))
            layoutParams = LinearLayout.LayoutParams(cardW, -2).apply {
                if (horizontal) rightMargin = dp(10)
                else setMargins(0, dp(4), 0, dp(4)) }
            isClickable = true; isFocusable = true; contentDescription = m.title
            setOnClickListener { openLatestMovie(m) }
        }
        val thumb = ImageView(this).apply {
            scaleType = ImageView.ScaleType.CENTER_CROP
            setBackgroundColor(Color.parseColor("#0A1E46"))
            contentDescription = m.title
            layoutParams = if (horizontal)
                LinearLayout.LayoutParams(-1, dp(104))
            else LinearLayout.LayoutParams(dp(140), dp(80))
        }
        box.addView(thumb)
        val cachedBmp = latestThumbCache[m.vid]
        if (cachedBmp != null) thumb.setImageBitmap(cachedBmp)
        else Thread {
            try {
                val bmp = java.net.URL(m.thumb).openStream().use {
                    BitmapFactory.decodeStream(it) }
                if (bmp != null) runOnUiThread {
                    latestThumbCache[m.vid] = bmp
                    if (!isFinishing && !isDestroyed) thumb.setImageBitmap(bmp) }
            } catch (e: Exception) { }
        }.start()
        val texts = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                if (horizontal) -1 else 0, -2, if (horizontal) 0f else 1f)
                .apply { if (!horizontal) leftMargin = dp(10) }
        }
        texts.addView(TextView(this).apply {
            text = "▶ " + m.title; textSize = 13.5f; setTextColor(white)
            typeface = AppFonts.bold; maxLines = 2
            ellipsize = android.text.TextUtils.TruncateAt.END
            if (horizontal) { minLines = 2; setPadding(0, dp(8), 0, 0) }
        })
        texts.addView(TextView(this).apply {
            text = m.channelName + " • " + agoText(m.publishedMs)
            textSize = 11.5f; setTextColor(gold); maxLines = 1
            ellipsize = android.text.TextUtils.TruncateAt.END
            setPadding(0, dp(3), 0, 0)
        })
        box.addView(texts)
        return box
    }
    private fun fillLatestMovies(box: LinearLayout, horizontal: Boolean) {
        loadLatestCache()
        fun show(list: List<LatestMovie>, loading: Boolean) {
            if (!box.isAttachedToWindow && box.parent == null) return
            box.removeAllViews()
            if (list.isEmpty()) {
                box.addView(body(if (loading)
                    "Loading latest movies from official channels…"
                else "Latest movies could not load right now. Check internet and tap Retry."))
                if (!loading) box.addView(menuButton(s("retry")) {
                    latestMoviesAt = 0; fillLatestMovies(box, horizontal) })
                AppFonts.applyTo(box); TvMode.apply(box); return
            }
            val shown = if (horizontal) list.take(12) else list
            if (horizontal) {
                val row = LinearLayout(this).apply {
                    orientation = LinearLayout.HORIZONTAL }
                shown.forEach { row.addView(latestMovieCard(it, true)) }
                box.addView(HorizontalScrollView(this).apply {
                    isHorizontalScrollBarEnabled = false; addView(row) })
                box.addView(Button(this).apply {
                    text = "🆕 See all latest movies ›"; textSize = 14f
                    isAllCaps = false; typeface = AppFonts.bold
                    setTextColor(Color.parseColor("#081733"))
                    background = round(gold, 22)
                    layoutParams = LinearLayout.LayoutParams(-1, dp(48))
                        .apply { topMargin = dp(10) }
                    setOnClickListener {
                        tab = "LatestMovies"; refreshChrome(); render() }
                })
            } else shown.forEach { box.addView(latestMovieCard(it, false)) }
            if (loading) box.addView(body("Refreshing…"))
            AppFonts.applyTo(box); TvMode.apply(box)
        }
        show(latestMovies, loading = true)
        fetchLatestMovies { list -> show(list, loading = false) }
    }

    private fun open(ch: Channel) {
        if (ch.url.isNotBlank() && !isOnline()) {
            AlertDialog.Builder(this).setTitle(ch.name).setMessage(s("offlineOpen"))
                .setPositiveButton(s("retry")) { _, _ -> open(ch) }
                .setNegativeButton(s("cancel"), null).show()
            return
        }
        if (ch.url.isBlank()) {
            AlertDialog.Builder(this).setTitle(ch.name)
                .setMessage("${ch.note}\n\n${s("guideDialog")}")
                .setPositiveButton(s("ok"), null).show()
            return
        }
        recordRecent(ch.id)
        if (query.isNotBlank()) saveHistory(query)
        if (ch.category == "Videos / Songs") {
            startActivity(Intent(this, SearchActivity::class.java).apply {
                putExtra("lang", lang()); putExtra("query", "")
            }); return
        }
        startActivity(Intent(this, PlayerActivity::class.java).apply {
            putExtra("id", ch.id); putExtra("name", ch.name)
            putExtra("url", ch.url); putExtra("note", ch.note)
            putExtra("kind", ch.kind); putExtra("lang", lang())
            putExtra("yt", ch.yt); putExtra("category", ch.category)
            putExtra("playlist", ch.playlist)
        })
    }

    // v0.5: Roman Urdu / Hindi search synonyms — user ki asal zuban
    private val synonyms = mapOf(
        "khabrain" to listOf("news"), "khabar" to listOf("news"), "khabrein" to listOf("news"),
        "bachay" to listOf("kids", "cartoon"), "bacha" to listOf("kids", "cartoon"),
        "bachon" to listOf("kids", "cartoon"), "cartoon" to listOf("kids"),
        "mowgli" to listOf("mowgli", "jungle"), "bheem" to listOf("bheem"),
        "motu" to listOf("motu"), "patlu" to listOf("patlu"),
        "shiva" to listOf("shiva"), "honey" to listOf("honey bunny"),
        "seekho" to listOf("learning"), "seekhna" to listOf("learning"),
        "urdu" to listOf("urdu"), "english" to listOf("english learning"),
        "alphabet" to listOf("alphabet"), "phonics" to listOf("phonics"),
        "abc" to listOf("abc", "alphabet"), "learning" to listOf("learning"),
        "film" to listOf("movies"), "latest" to listOf("movies"),
        "nayi" to listOf("movies"), "web" to listOf("web series"),
        "series" to listOf("web series"), "season" to listOf("web series"),
        "episode" to listOf("web series"), "episodes" to listOf("web series"), "madrasi" to listOf("south indian"),
        "south" to listOf("south indian"), "tamil" to listOf("south indian"),
        "telugu" to listOf("south indian"), "dubbed" to listOf("hindi-dubbed"), "filmain" to listOf("movies"), "movie" to listOf("movies"),
        "match" to listOf("sports"), "cricket" to listOf("sports", "cricket"),
        "khel" to listOf("sports"), "muft" to listOf("sports", "free"),
        "free" to listOf("sports", "free"), "psl" to listOf("sports", "psl"),
        "football" to listOf("sports"), "hockey" to listOf("sports"), "drama" to listOf("drama"), "dramay" to listOf("drama"),
        "ganay" to listOf("music"), "gana" to listOf("music"), "music" to listOf("music"),
        "khana" to listOf("cooking"), "recipe" to listOf("cooking"),
        "safar" to listOf("travel"), "janwar" to listOf("wildlife"),
        "jungli" to listOf("wildlife"), "science" to listOf("wildlife", "education"),
        "parhai" to listOf("education"), "taleem" to listOf("education"),
        "mazhabi" to listOf("religious"), "tilawat" to listOf("religious"),
        "bhajan" to listOf("religious"), "live" to listOf("live"),
        "pakistan" to listOf("pakistan"), "india" to listOf("india"), "bharat" to listOf("india"),
        "song" to listOf("videos / songs", "music"), "songs" to listOf("videos / songs", "music"),
        "video" to listOf("videos / songs"), "videos" to listOf("videos / songs"),
        "youtube" to listOf("videos / songs"), "naat" to listOf("videos / songs", "religious"),
        "facebook" to listOf("friends feed"), "fb" to listOf("friends feed"),
        "instagram" to listOf("photos / short clips"), "insta" to listOf("photos / short clips"),
        "tiktok" to listOf("short videos"), "social" to listOf("social"))
    // v2.1: Tamasha-style live match search — sirf verified official
    // free/guide sources. Paid ko free nahi kaha jata; label saaf hai.
    private fun isMatchSearch(): Boolean {
        val q = " $query "
        return listOf(" match ", " cricket ", " khel ", " psl ", " football ",
            " hockey ", " live match", " free match", " muft match")
            .any { q.contains(it) }
    }
    private fun liveMatchSearchCard(): View {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = gradientBox(intArrayOf(
                Color.parseColor("#14532D"), Color.parseColor("#123B7A"),
                Color.parseColor("#25165C")), 20)
            setPadding(dp(16), dp(14), dp(16), dp(14))
            layoutParams = LinearLayout.LayoutParams(-1, -2)
                .apply { bottomMargin = dp(12) }
        }
        box.addView(TextView(this).apply {
            text = "🏏 Official Live Match Search"; textSize = 19f
            setTextColor(white); typeface = AppFonts.bold
        })
        box.addView(TextView(this).apply {
            text = "Free official options first. Tamasha has a free ads tier, " +
                "Tapmad has free + premium matches, PTV Sports is free on TV. " +
                "Paid matches stay labelled paid — no pirated streams."
            textSize = 14f; setTextColor(Color.parseColor("#D7E3FF"))
            setPadding(0, dp(4), 0, dp(10))
        })
        val names = listOf("Tamasha", "Tapmad", "PTV Sports", "Myco",
            "DD Sports", "Pakistan Cricket (PCB)", "ICC", "Pakistan Super League")
        val picks = names.mapNotNull { n -> all.firstOrNull { it.name == n } }
        if (picks.isNotEmpty()) box.addView(channelGrid(picks))
        return box
    }
    private fun matchesSearch(ch: Channel): Boolean {
        val hay = (ch.name + " " + ch.category + " " + catName(ch.category) + " " +
            ch.note + " " + ch.country + " " + ch.kind).lowercase()
        if (hay.contains(query)) return true
        val terms = query.split(" ").flatMap { synonyms[it] ?: emptyList() }
        return terms.any { hay.contains(it) }
    }

    private fun render() { renderInner(); AppFonts.applyTo(content); TvMode.apply(content) }
    private fun renderInner() {
        if (!::content.isInitialized) return
        countdownTargets.clear()
        countdownHandler.removeCallbacks(countdownRunnable)
        content.removeAllViews()
        if (!isOnline() && query.isEmpty()) {
            content.addView(body("⚠ " + s("offline")))
            content.addView(menuButton(s("retry")) { render() })
        }
        if (query.isNotEmpty()) {
            // v0.6: song/video intent — top search se seedha official results
            content.addView(Button(this).apply {
                text = "▶ " + s("searchVideosFor") + ": \u201C" + query + "\u201D"
                textSize = 16f; isAllCaps = false
                setTextColor(Color.parseColor("#081733")); typeface = AppFonts.bold
                background = round(gold, 14)
                layoutParams = LinearLayout.LayoutParams(-1, dp(54)).apply { bottomMargin = dp(10) }
                setOnClickListener {
                    if (!isOnline()) {
                        AlertDialog.Builder(this@MainActivity).setTitle(s("videosSongs"))
                            .setMessage(s("offlineOpen"))
                            .setPositiveButton(s("ok"), null).show()
                    } else startActivity(Intent(this@MainActivity, SearchActivity::class.java).apply {
                        putExtra("lang", lang()); putExtra("query", query)
                    })
                }
            })
            if (isMatchSearch()) {
                content.addView(liveMatchSearchCard())
                val generic = setOf("live", "match", "cricket", "free", "muft",
                    "khel", "watch", "online", "stream")
                val tokens = query.split(" ").filter { it.length > 2 && it !in generic }
                val found = SportsData.upcoming().filter { m ->
                    tokens.isEmpty() || tokens.any {
                        (m.title + " " + m.watch + " " + m.venue).lowercase().contains(it) }
                }
                if (found.isNotEmpty()) {
                    content.addView(heading("🏏 " + s("upcoming")))
                    found.take(4).forEach { content.addView(matchCard(it)) }
                }
            }
            content.addView(filterBar())
            val hits = sorted(filtered(all.filter {
                matchesSearch(it) &&
                (!isMatchSearch() || it.category.startsWith("Sports"))
            }))
            content.addView(heading("${s("searchResults")}: ${hits.size} ${s("channels")}"))
            if (hits.isEmpty()) content.addView(body(
                if (filtersActive()) s("noFilter") else s("noChannel")))
            if (hits.isNotEmpty()) content.addView(channelGrid(hits))
            return
        }
        when (tab) {
            "Home" -> {
                val newsCat = if (countryPref() == "IN") "India News" else "Pakistan News"
                val heroPic = all.firstOrNull {
                    it.category == newsCat && it.avatar.isNotBlank() }
                content.addView(bannerCard(
                    tr("ابھی لائیو خبریں", "अभी लाइव न्यूज़", "Live News Now"),
                    tr("پاکستان اور بھارت کے آفیشل چینلز، لاگ اِن کے بغیر",
                       "पाकिस्तान और भारत के आधिकारिक चैनल, बिना लॉगिन",
                       "Pakistan + India official channels, no login"),
                    tr("لائیو دیکھیں", "लाइव देखें", "Watch Live"), heroPic) {
                    tab = "Categories"; selectedCategory = newsCat
                    refreshChrome(); render()
                })
                content.addView(quickRow())
                // v2.6: Latest Movies — sab movie channels ki nayi films
                content.addView(sectionHeader("🆕 Latest Movies") {
                    tab = "LatestMovies"; refreshChrome(); render() })
                content.addView(body("Newest full movies from all official movie channels. Tap a poster, the film plays."))
                val latestBox = LinearLayout(this).apply {
                    orientation = LinearLayout.VERTICAL }
                content.addView(latestBox)
                fillLatestMovies(latestBox, horizontal = true)
                // Videos/Songs gold banner
                content.addView(bannerCard(s("videosSongs"), s("videosSongsSub"),
                    tr("گانا تلاش کریں", "गाना खोजें", "Search Songs"),
                    all.firstOrNull { it.category == "Music" && it.avatar.isNotBlank() }) {
                    all.firstOrNull { it.category == "Videos / Songs" }?.let { open(it) }
                })
                val recent = recentIds().mapNotNull { id -> all.firstOrNull { it.id == id } }
                if (recent.isNotEmpty()) {
                    content.addView(sectionHeader("🕘 " + s("recent")))
                    content.addView(channelGrid(filtered(recent).take(6)))
                }
                content.addView(filterBar())
                val live = sorted(filtered(all.filter { it.kind == "LIVE" }))
                content.addView(sectionHeader(s("liveNow") + " (${live.size})") {
                    tab = "Categories"; selectedCategory = newsCat
                    refreshChrome(); render()
                })
                if (live.isEmpty()) content.addView(body(s("noFilter")))
                else content.addView(channelGrid(live.take(9)))
                val f = sorted(filtered(all.filter { favs().contains(it.id.toString()) }))
                if (f.isNotEmpty()) {
                    content.addView(sectionHeader("♥ " + s("Favorites")) {
                        tab = "Favorites"; refreshChrome(); render() })
                    content.addView(channelGrid(f.take(6)))
                }
                val movies = sorted(filtered(all.filter { it.category == "Movies" }))
                content.addView(bannerCard(catName("Movies"),
                    tr("آفیشل فلمیں اور ٹیلی فلمیں مفت دیکھیں",
                       "आधिकारिक फ़िल्में मुफ़्त देखें",
                       "Official movies and telefilms, free"),
                    tr("فلمیں دیکھیں", "फ़िल्में देखें", "Watch Movies"),
                    movies.firstOrNull { it.avatar.isNotBlank() }) {
                    tab = "Categories"; selectedCategory = "Movies"
                    refreshChrome(); render()
                })
                if (movies.isNotEmpty()) content.addView(channelGrid(movies.take(6)))
                val south = sorted(filtered(all.filter {
                    it.category == "Movies" && it.note.contains("South Indian") }))
                if (south.isNotEmpty()) {
                    content.addView(sectionHeader("🎬 South Movies in Hindi (${south.size})") {
                        tab = "Categories"; selectedCategory = "Movies"
                        refreshChrome(); render() })
                    content.addView(channelGrid(south.take(6)))
                }
                // v2.3: free web series (official playlists, PK + IN)
                val series = sorted(filtered(all.filter { it.category == "Web Series" }))
                if (series.isNotEmpty()) {
                    content.addView(bannerCard("🍿 Web Series",
                        "Free Pakistani + Indian web series, official playlists",
                        "Watch Series",
                        series.firstOrNull { it.avatar.isNotBlank() }) {
                        tab = "Categories"; selectedCategory = "Web Series"
                        refreshChrome(); render()
                    })
                    content.addView(sectionHeader("🍿 Web Series (${series.size})") {
                        tab = "Categories"; selectedCategory = "Web Series"
                        refreshChrome(); render() })
                    content.addView(channelGrid(series.take(6)))
                }
                // v2.8: desi cartoons + kids learning (official channels)
                val cartoons = sorted(filtered(all.filter {
                    it.category == "Kids / Cartoons" && it.id >= 140 }))
                if (cartoons.isNotEmpty()) {
                    content.addView(bannerCard("🧸 Cartoons",
                        "Motu Patlu, Chhota Bheem, Mowgli, Shiva + Pakistani cartoons",
                        "Watch Cartoons",
                        cartoons.firstOrNull { it.avatar.isNotBlank() }) {
                        tab = "Categories"; selectedCategory = "Kids / Cartoons"
                        refreshChrome(); render()
                    })
                    content.addView(sectionHeader("🧸 Cartoons (${cartoons.size})") {
                        tab = "Categories"; selectedCategory = "Kids / Cartoons"
                        refreshChrome(); render() })
                    content.addView(channelGrid(cartoons.take(6)))
                }
                val learning = sorted(filtered(all.filter {
                    it.category == "Kids Learning" }))
                if (learning.isNotEmpty()) {
                    content.addView(sectionHeader(
                        "📚 Kids Learning — English / Urdu (${learning.size})") {
                        tab = "Categories"; selectedCategory = "Kids Learning"
                        refreshChrome(); render() })
                    content.addView(channelGrid(learning.take(6)))
                }
                val dramaCats = if (countryPref() == "IN")
                    listOf("Drama India", "Drama Pakistan")
                else listOf("Drama Pakistan", "Drama India")
                for (dc in dramaCats) {
                    val items = sorted(filtered(all.filter { it.category == dc }))
                    if (items.isNotEmpty()) {
                        content.addView(sectionHeader(catName(dc)) {
                            tab = "Categories"; selectedCategory = dc
                            refreshChrome(); render() })
                        content.addView(channelGrid(items.take(6)))
                    }
                }
                val social = all.filter { it.category == "Social" }
                if (social.isNotEmpty()) {
                    content.addView(sectionHeader("👥 " + catName("Social")))
                    content.addView(channelGrid(social))
                }
            }
            "LatestMovies" -> {
                content.addView(backArrowButton(this) {
                    tab = "Home"; refreshChrome(); render() })
                content.addView(heading("🆕 Latest Movies"))
                content.addView(body("Newest full movies from all " +
                    all.count { it.category == "Movies" && it.yt.isNotBlank() } +
                    " official movie channels — South Hindi-dubbed, Bollywood and Pakistani films. " +
                    "Scenes, songs, trailers and shorts are filtered out. Tap any film, it plays from the official source."))
                val latestBox = LinearLayout(this).apply {
                    orientation = LinearLayout.VERTICAL }
                content.addView(latestBox)
                fillLatestMovies(latestBox, horizontal = false)
            }
            "Categories" -> {
                val sel = selectedCategory
                if (sel == null) {
                    content.addView(body(s("tapCategory")))
                    content.addView(filterBar())
                    val cats = sortedCategories().mapNotNull { cat ->
                        val items = filtered(all.filter { it.category == cat })
                        if (items.isEmpty()) null else cat to items
                    }
                    if (cats.isEmpty()) content.addView(body(s("noFilter")))
                    val catCols = if (tv) 4 else 2
                    for (chunk in cats.chunked(catCols)) {
                        val row = LinearLayout(this).apply {
                            orientation = LinearLayout.HORIZONTAL }
                        chunk.forEach { (cat, items) -> row.addView(categoryCard(cat, items)) }
                        repeat(catCols - chunk.size) { row.addView(View(this).apply {
                            layoutParams = LinearLayout.LayoutParams(0, 1, 1f)
                                .apply { setMargins(dp(4), dp(4), dp(4), dp(4)) } }) }
                        content.addView(row)
                    }
                } else {
                    content.addView(backArrowButton(this) {
                        selectedCategory = null; render()
                    })
                    val items = sorted(filtered(all.filter { it.category == sel }))
                    content.addView(heading("${catName(sel)} (${items.size})"))
                    content.addView(filterBar())
                    if (items.isEmpty()) content.addView(body(s("noFilter")))
                    if (items.isNotEmpty()) content.addView(channelGrid(items))
                }
            }
            "Sports" -> {
                content.addView(bannerCard("🏏 " + s("sportsGuide"),
                    tr("میچ کب ہے، کہاں چلے گا، یاد دہانی بھی",
                       "मैच कब है, कहाँ चलेगा, याद दिलाना भी",
                       "When the match is, where to watch, reminders"),
                    tr("میچ دیکھیں", "मैच देखें", "See Matches"),
                    all.firstOrNull { it.category == "Sports Highlights" && it.avatar.isNotBlank() }) {
                    // banner tap: neeche matches waisay hi hain
                })
                content.addView(body(s("sportsBody")))
                content.addView(liveMatchSearchCard())
                val upcoming = SportsData.upcoming()
                if (upcoming.isNotEmpty()) {
                    val today = Calendar.getInstance(TimeZone.getTimeZone("Asia/Karachi"))
                    val hasToday = upcoming.any {
                        val c = Calendar.getInstance(TimeZone.getTimeZone("Asia/Karachi"))
                            .apply { timeInMillis = it.startMillis }
                        c.get(Calendar.YEAR) == today.get(Calendar.YEAR) &&
                        c.get(Calendar.DAY_OF_YEAR) == today.get(Calendar.DAY_OF_YEAR)
                    }
                    content.addView(heading(if (hasToday) "🏏 " + s("todayMatch")
                        else "🏏 " + s("upcoming")))
                    upcoming.take(8).forEach { content.addView(matchCard(it)) }
                }
                content.addView(filterBar())
                val items = sorted(filtered(all.filter { it.category.startsWith("Sports") }))
                if (items.isEmpty()) content.addView(body(s("noFilter")))
                else content.addView(channelGrid(items))
                content.addView(heading(s("paidGuide")))
                content.addView(body(s("paidBody")))
            }
            "Favorites" -> {
                val f = sorted(all.filter { favs().contains(it.id.toString()) })
                content.addView(sectionHeader("♥ ${s("Favorites")} (${f.size})"))
                if (f.isEmpty()) {
                    content.addView(TextView(this).apply {
                        text = "♡"; textSize = 72f; setTextColor(gold)
                        gravity = Gravity.CENTER; setPadding(0, dp(50), 0, dp(6))
                    })
                    content.addView(body(s("favEmpty")).apply { gravity = Gravity.CENTER })
                    content.addView(Button(this).apply {
                        text = "📺  " + tr("چینلز دیکھیں", "चैनल देखें", "Browse Channels")
                        textSize = 16f; isAllCaps = false; typeface = AppFonts.bold
                        setTextColor(Color.parseColor("#081733"))
                        background = round(gold, 16)
                        layoutParams = LinearLayout.LayoutParams(-1, dp(56))
                            .apply { topMargin = dp(18) }
                        setOnClickListener {
                            tab = "Categories"; refreshChrome(); render() }
                    })
                } else content.addView(channelGrid(f))
            }
            else -> {
                val countryLabel = when (countryPref()) {
                    "PK" -> s("pakistan"); "IN" -> s("india")
                    "DIASPORA" -> s("diaspora"); else -> s("both")
                }
                val favCount = favs().size
                val recentCount = recentIds().size
                val liveCount = all.count { it.kind == "LIVE" }

                // Profile header
                val profile = LinearLayout(this).apply {
                    orientation = LinearLayout.VERTICAL
                    background = glass(26, 40); elevation = dp(6).toFloat()
                    setPadding(dp(18), dp(18), dp(18), dp(16))
                    layoutParams = LinearLayout.LayoutParams(-1, -2)
                        .apply { topMargin = dp(10); bottomMargin = dp(4) }
                }
                val profileTop = LinearLayout(this).apply {
                    orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
                val logoId2 = resources.getIdentifier("ic_launcher", "mipmap", packageName)
                if (logoId2 != 0) profileTop.addView(ImageView(this).apply {
                    setImageResource(logoId2); contentDescription = "Pro TV Live"
                    scaleType = ImageView.ScaleType.CENTER_CROP
                    background = strokeRound(Color.parseColor("#0B2A5E"), 20, gold)
                    layoutParams = LinearLayout.LayoutParams(dp(74), dp(74))
                        .apply { rightMargin = dp(14) }
                })
                profileTop.addView(LinearLayout(this).apply {
                    orientation = LinearLayout.VERTICAL
                    layoutParams = LinearLayout.LayoutParams(0, -2, 1f)
                    addView(TextView(this@MainActivity).apply {
                        text = "Pro TV Live"; textSize = 25f; setTextColor(white)
                        typeface = AppFonts.bold; includeFontPadding = false })
                    addView(TextView(this@MainActivity).apply {
                        text = "Free official channels"; textSize = 14f
                        setTextColor(Color.parseColor("#DCE7FF"))
                        setPadding(0, dp(3), 0, 0) })
                    addView(TextView(this@MainActivity).apply {
                        text = "Guest  •  No login"; textSize = 13f; setTextColor(gold)
                        typeface = AppFonts.bold; setPadding(0, dp(3), 0, 0) })
                })
                profileTop.addView(TextView(this).apply {
                    text = "v2.8.0"; textSize = 13f; typeface = AppFonts.bold
                    setTextColor(Color.parseColor("#081733")); background = round(gold, 16)
                    setPadding(dp(12), dp(6), dp(12), dp(6)) })
                profile.addView(profileTop)
                val chipRow = LinearLayout(this).apply {
                    orientation = LinearLayout.HORIZONTAL
                    layoutParams = LinearLayout.LayoutParams(-1, -2)
                        .apply { topMargin = dp(16) }
                }
                fun countryChip(text: String, selected: Boolean) = TextView(this).apply {
                    this.text = text; textSize = 12.5f; gravity = Gravity.CENTER
                    typeface = AppFonts.bold; includeFontPadding = false
                    setTextColor(if (selected) Color.parseColor("#081733") else white)
                    background = if (selected) round(gold, 18) else glass(18, 36)
                    setPadding(dp(10), dp(8), dp(10), dp(8))
                    layoutParams = LinearLayout.LayoutParams(0, -2, 1f)
                        .apply { setMargins(dp(3), 0, dp(3), 0) }
                }
                chipRow.addView(countryChip(
                    "Pakistan · ${all.count { it.country == "PK" }}", countryPref() == "PK"))
                chipRow.addView(countryChip(
                    "India · ${all.count { it.country == "IN" }}", countryPref() == "IN"))
                chipRow.addView(countryChip(
                    "World · ${all.count { it.country == "WORLD" }}",
                    countryPref() == "BOTH" || countryPref() == "DIASPORA"))
                profile.addView(chipRow)
                profile.addView(TextView(this).apply {
                    text = "Country: $countryLabel"
                    textSize = 12f; setTextColor(muted); gravity = Gravity.CENTER
                    setPadding(0, dp(10), 0, 0) })
                content.addView(profile)

                // Stats
                val stats = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
                stats.addView(statCard("${all.size}", "Channels", "📺",
                    intArrayOf(Color.parseColor("#2563EB"), Color.parseColor("#1E3A8A"))))
                stats.addView(statCard("$liveCount", "Live Now", "🔴",
                    intArrayOf(Color.parseColor("#DC2626"), Color.parseColor("#7F1D1D"))))
                stats.addView(statCard("$favCount", "Favorites", "♥",
                    intArrayOf(Color.parseColor("#DB2777"), Color.parseColor("#831843"))))
                stats.addView(statCard("$recentCount", "Recent", "🕘",
                    intArrayOf(Color.parseColor("#D97706"), Color.parseColor("#92400E"))))
                content.addView(stats)

                content.addView(sectionHeading("Support & Share"))
                content.addView(menuRow("💬",
                    intArrayOf(Color.parseColor("#14B8A6"), Color.parseColor("#0F766E")),
                    "Support Chat", "Ask in Urdu, Hindi or English — instant answer") {
                    startActivity(Intent(this@MainActivity, SupportActivity::class.java)) })
                content.addView(menuRow("↗",
                    intArrayOf(Color.parseColor("#38BDF8"), Color.parseColor("#0369A1")),
                    s("share"), "Send Pro TV Live to friends and family") { shareApp() })
                content.addView(menuRow("★",
                    intArrayOf(Color.parseColor("#FDE68A"), Color.parseColor("#D97706")),
                    s("rate"), "Your rating helps more people find the app") { rateApp() })

                content.addView(sectionHeading("Guide & Privacy"))
                content.addView(menuRow("🔒",
                    intArrayOf(Color.parseColor("#8B5CF6"), Color.parseColor("#5B21B6")),
                    s("paidGuide"), "Discovery, premium sports and other paid channels") {
                    infoDialog(s("paidGuide"), s("paidBody")) })
                content.addView(menuRow("🛡",
                    intArrayOf(Color.parseColor("#22C55E"), Color.parseColor("#166534")),
                    s("privacy"), "No login. Favorites stay only on your phone") {
                    infoDialog(s("privacy"), s("privacyBody")) })

                content.addView(sectionHeading("Settings"))
                content.addView(menuRow("🌍",
                    intArrayOf(Color.parseColor("#2563EB"), Color.parseColor("#312E81")),
                    "Country", "Now: $countryLabel — tap to change") { firstRun() })
                content.addView(menuRow("♥",
                    intArrayOf(Color.parseColor("#F43F5E"), Color.parseColor("#9F1239")),
                    s("clearFav"), "$favCount favorite channel(s) saved") {
                    if (favCount == 0) Toast.makeText(this@MainActivity,
                        "No favorites saved yet.", Toast.LENGTH_SHORT).show()
                    else confirmDialog(s("clearFav"),
                        "Remove all $favCount favorite channel(s)?") {
                        prefs.edit().remove("favs").apply(); render() } })
                content.addView(menuRow("🕘",
                    intArrayOf(Color.parseColor("#F59E0B"), Color.parseColor("#B45309")),
                    s("clearRecent"), "$recentCount recently watched channel(s)") {
                    if (recentCount == 0) Toast.makeText(this@MainActivity,
                        "Recently watched is already empty.", Toast.LENGTH_SHORT).show()
                    else confirmDialog(s("clearRecent"),
                        "Clear recently watched channels?") {
                        prefs.edit().remove("recent").apply(); render() } })
                content.addView(TextView(this).apply {
                    text = "Pro TV Live v2.8.0  •  Official sources only  •  No login"
                    textSize = 12f; setTextColor(muted); gravity = Gravity.CENTER
                    setPadding(0, dp(20), 0, dp(6)) })
            }
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        if (selectedCategory != null && tab == "Categories") {
            selectedCategory = null; render(); return
        }
        @Suppress("DEPRECATION") super.onBackPressed()
    }

    override fun onResume() { super.onResume(); if (::content.isInitialized) { render(); maybeRating() } }
    override fun onDestroy() {
        countdownHandler.removeCallbacks(countdownRunnable); super.onDestroy() }
}
