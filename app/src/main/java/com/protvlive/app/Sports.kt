package com.protvlive.app

import java.util.Calendar
import java.util.TimeZone

/**
 * Step 4 — Sports guide. Sirf verified schedule (28 Dec 2026 ko check):
 * - India v Zimbabwe ODIs 3/6/9 Jan 2027, 2:00 PM IST (BCCI media advisory 23 Dec 2026).
 *   India mein Star Sports TV + JioHotstar streaming (subscription).
 * - Pakistan v Ireland ODIs 20/22/24 Jan 2027, Lahore, day matches (PCB announce 26 Nov 2026).
 *   ICC listing 10:00 AM PKT; PCB ki final timing confirm karni hai, app mein saaf likha hai.
 *   Pakistan home internationals: PTV TV, Tamasha digital (Oct 2026–Mar 2027 reported).
 * - India v Australia 1st Test 21 Jan 2027, Nagpur, 9:30 AM IST (BCCI home season).
 * - PSL 12: 18 Mar – 2 May 2027 (PCB), fixtures abhi nahi aaye, is liye sirf season note.
 * Fake "match live hai" notification kabhi nahi: reminder sirf user ke tap par, match se pehle.
 */
data class Match(
    val id: String,
    val title: String,
    val startMillis: Long,      // asal start (reminder is se 30 min pehle)
    val remindMillis: Long,
    val venue: String,
    val watch: String,          // kis official channel/app par
    val access: String,         // Free / Paid saaf label
    val url: String,            // official link
    val timeNote: String = ""   // e.g. timing confirm karni hai
)

object SportsData {
    private fun at(tz: String, y: Int, mo: Int, d: Int, h: Int, mi: Int): Long =
        Calendar.getInstance(TimeZone.getTimeZone(tz)).apply {
            set(y, mo - 1, d, h, mi, 0); set(Calendar.MILLISECOND, 0)
        }.timeInMillis

    private fun match(id: String, title: String, tz: String, y: Int, mo: Int, d: Int,
                      h: Int, mi: Int, venue: String, watch: String, access: String,
                      url: String, timeNote: String = ""): Match {
        val start = at(tz, y, mo, d, h, mi)
        return Match(id, title, start, start - 30 * 60 * 1000L, venue, watch, access, url, timeNote)
    }

    val matches: List<Match> = listOf(
        match("ind-zim-1", "India vs Zimbabwe — 1st ODI", "Asia/Kolkata", 2027, 1, 3, 14, 0,
            "Eden Gardens, Kolkata", "Star Sports (TV) / JioHotstar (app) — India",
            "Paid", "https://www.hotstar.com/in/sports/cricket"),
        match("ind-zim-2", "India vs Zimbabwe — 2nd ODI", "Asia/Kolkata", 2027, 1, 6, 14, 0,
            "Rajiv Gandhi Stadium, Hyderabad", "Star Sports (TV) / JioHotstar (app) — India",
            "Paid", "https://www.hotstar.com/in/sports/cricket"),
        match("ind-zim-3", "India vs Zimbabwe — 3rd ODI", "Asia/Kolkata", 2027, 1, 9, 14, 0,
            "Wankhede Stadium, Mumbai", "Star Sports (TV) / JioHotstar (app) — India",
            "Paid", "https://www.hotstar.com/in/sports/cricket"),
        match("pak-ire-1", "Pakistan vs Ireland — 1st ODI", "Asia/Karachi", 2027, 1, 20, 10, 0,
            "Gaddafi Stadium, Lahore", "PTV Sports (TV) / Tamasha (app) — Pakistan",
            "TV free / App check", "https://tamashaweb.com",
            "Start time to be confirmed by PCB"),
        match("pak-ire-2", "Pakistan vs Ireland — 2nd ODI", "Asia/Karachi", 2027, 1, 22, 10, 0,
            "Gaddafi Stadium, Lahore", "PTV Sports (TV) / Tamasha (app) — Pakistan",
            "TV free / App check", "https://tamashaweb.com",
            "Start time to be confirmed by PCB"),
        match("pak-ire-3", "Pakistan vs Ireland — 3rd ODI", "Asia/Karachi", 2027, 1, 24, 10, 0,
            "Gaddafi Stadium, Lahore", "PTV Sports (TV) / Tamasha (app) — Pakistan",
            "TV free / App check", "https://tamashaweb.com",
            "Start time to be confirmed by PCB"),
        match("ind-aus-t1", "India vs Australia — 1st Test (Day 1)", "Asia/Kolkata", 2027, 1, 21, 9, 30,
            "VCA Stadium, Nagpur", "Star Sports (TV) / JioHotstar (app) — India",
            "Paid", "https://www.hotstar.com/in/sports/cricket"),
        // PSL: fixtures abhi nahi, reminder season se aik din pehle subah 10 baje PKT
        Match("psl12-start", "PSL 12 season starts (18 Mar – 2 May 2027)",
            at("Asia/Karachi", 2027, 3, 18, 10, 0),
            at("Asia/Karachi", 2027, 3, 17, 10, 0),
            "Pakistan (fixtures not announced yet)",
            "Official broadcaster to be announced",
            "To be confirmed", "https://www.youtube.com/@pakistansuperleagueofficial/videos",
            "Match-by-match schedule to be announced by PCB")
    ).sortedBy { it.startMillis }

    fun upcoming(now: Long = System.currentTimeMillis()): List<Match> =
        matches.filter { it.startMillis > now - 8 * 60 * 60 * 1000L }
}
