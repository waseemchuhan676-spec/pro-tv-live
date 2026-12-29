# Pro TV Live TV Version UX Test — 29 Dec 2026 (research only, implement nahi)

## Verdict
TV version abhi mobile app hi hai jo LED par sideload hota hai — alag remote-first TV interface nahi hai. Content (139 channels, 1-tap play, live match, web series) mobile jaisa hi milega, lekin remote se chalana mobile jaisa smooth nahi hoga. Ye baat tv.html par imaandari se likhi bhi hai.

## Code-level test findings
1. **Leanback launcher missing (sab se bari mistake):** Repo staging manifest mein leanback/touchscreen not-required hai, lekin LEANBACK_LAUNCHER category aur TV banner nahi — app TV home screen par nazar hi nahi aayegi, Settings > Apps se kholna parega. Source manifest (v2.4.0 APK) mein leanback lines bhi nahi hain.
2. **Focus highlight nahi:** Tiles focusable hain (isFocusable=true 6 jagah) lekin focused state ka koi visual change nahi (no scale/border/glow). Remote se pata nahi chalega selection kahan hai — TV UX ka sab se basic rule (10-foot UI) miss hai.
3. **Layout portrait-first:** Channel grid 3 columns fixed, bottom tabs mobile style. TV landscape par tiles bohat baray/phaile hue lagenge, aik screen par kam channels.
4. **Text size mobile wala:** 13.5sp tile naam door se chota parega. TV guideline body kam az kam ~18sp.
5. **Overscan margin nahi:** Kenaray tak content hai, kuch purani LED par kinara kat sakta hai. Guideline 5% safe margin.
6. **Search keyboard:** Remote se type karna mushkil, voice search nahi. Mobile par Roman Urdu search asan hai, TV par nahi.
7. **Player controls:** WebView player ke andar play/pause/seek remote D-pad se mushkil; fullscreen landscape phone ke liye bana hai.
8. **Support chat / social login:** TV par typing walay screens taqreeban na-mumkin remote se.
9. **Achi baatein:** 1-tap play, favorites, recently watched, live match countdown, official sources — content parity mobile ke barabar hai. Back button focusable hai. Splash TV par bhi chalega.

## Improvement plan (priority order, jab user kahe)
1. Leanback launcher + TV banner (320x180) — app TV home par dikhe.
2. Focus highlight: gold border + 1.08x scale har tile/button par.
3. TV detect kar ke landscape layout: 5-6 column grid, side rail nav bottom tabs ki jagah, bara text.
4. Overscan 5% padding TV mode mein.
5. Remote keys: OK=play/pause, Back=player band, channel up/down = next/prev channel.
6. Voice search (Android TV speech recognizer) + search history chips.
7. Player mein bare remote-friendly controls overlay.
8. Alag TV build flavor ya aik hi APK mein TV mode — aik APK behtar (update asan).

## Research basis
Android TV guidelines: D-pad navigation har element reachable + clear focused state, 10-foot UI bara text/high contrast, landscape, 5% overscan margin (developer.android.com adaptive TV guide).
