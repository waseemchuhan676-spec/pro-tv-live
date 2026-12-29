# Pro TV Live v0.1.0 — Phase 1 Test Build Review (28 Dec 2026)

## Build
- Test APK: `~/workspace/pro-tv-live/pro-tv-live-v0.1.0-test.apk`, 1.5 MB, version 0.1.0 (code 1)
- Package: com.protvlive.app, minSdk 24 (Android 7+), targetSdk 34
- SHA-256: 2a2afa8ff0551a367be5f6d9678bddb076bdca20939b05aa35257e89da5f2409
- Permanent signing key banayi gayi, `~/workspace/.pro-tv-live-keystore/` mein (repo/chat se bahar). Har agli build isi key se hogi taake update purani app par install ho.
- Direct download link: upload approval expire ho gayi, link abhi nahi bana. User approval milte hi upload kar ke link bhejna hai. APK tayyar hai.
- Publish nahi kiya. Play Store nahi gaya.

## Kya banaya
- Native Kotlin app (Compose ki jagah halki programmatic Views, kamzor phone ke liye; size sirf 1.5 MB, target 15 MB se bohat kam)
- Deep blue + gold theme, gold/blue logo icon
- Pehli dafa zuban (Urdu/Hindi/English) + mulk (Pakistan/India/Dono/Bahar) select, login bilkul nahi
- 5 bottom tabs: Home, Categories, Sports, Favorites, More
- Search har screen ke upar
- Home: Live Now, Favorites, Movies, Drama Pakistan
- Categories: saari 15 categories, har channel card par LIVE/Episodes/Guide label + "Official source" + note, favorite dil
- Player screen: official YouTube live/videos page ya official site app ke andar WebView mein, fullscreen support, back pehle WebView phir pichli screen, "Official app/site mein kholen" gold button, load fail par saaf Roman Urdu message
- Sports: guide + Paid Guide saaf likha, premium free ka koi waada nahi
- More: Paid Guide, Privacy, favorites clear, zuban/mulk dobara select
- Channel list app ke andar bundled (internet na ho to list dikhti hai, crash nahi)

## Channel data — imaandar hisaab
- Total 111 entries, 15 categories (approved list ke mutabiq)
- 87 entries ke official URL verify kar ke dalay (plan files + 28 Dec search se handles check)
- 24 entries guide-only hain, official link abhi verify nahi hua, tap par saaf message aata hai ke link verify ho raha hai / official app mein milega. Andazay se koi handle nahi dala.
- Live news official YouTube live page khulta hai. Embed (live_stream channel ID) wala tareeqa aglay version mein, jab har channel ID verify ho jaye.
- Pirated stream, paid channel free, download, background play, ad-block: kuch nahi hai.

## Build note
- Gradle daemon is cell mein client se connect nahi ho raha tha (daemon start hota, socket toot jata), is liye manual build use kiya: kotlinc 2.0.21 + aapt2 + d8 + zipalign + apksigner, wohi SDK 34 toolchain jo HV/LiteTube ke liye hai.
- Gradle project files bhi maujood hain (settings/build.gradle.kts), daemon theek ho to wohi code Gradle se bhi build hoga.
- Code compile ho gaya, APK sign verify ho gaya, 111 channels APK ke andar confirm. Phone test abhi nahi hua, woh user ke phone par hoga.

## Phone test list (user ke liye)
1. App khule, zuban/mulk select aaye, phir Home
2. Geo News / Aaj Tak tap, live chale ya saaf message aaye
3. Movie channel (Goldmines) tap, full movies list khule
4. Search mein "cartoon", "movie", "geo" likh kar dekhen
5. Favorite dil tap, Favorites tab mein aaye
6. Back button: player se wapas list par aaye, app band na ho
7. Guide channel (Tamasha) tap, saaf message aaye
Jo farq nazar aaye us ka screenshot bhej dein.

## Agla step (approval ke baad)
1. Upload approval par direct test link
2. 24 guide entries ke official links verify kar ke remote config
3. YouTube embed channel IDs verify, player aur saaf
4. Sports match guide + reminder, AdMob, privacy policy page
5. Phone test pass ho to Play Store tayyari ($25 fee us waqt)
