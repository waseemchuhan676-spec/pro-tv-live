# Pro TV Live v1.4.0 — Player Root Cause Fix + All Channels Audit (28 Dec 2026)

Geo News screenshot: black screen, top-left tiny Android icon, status
"Tap play on the official page".

## Asal root cause
v1.3 watchdog parent document mein <video> dhoondta tha. YouTube embed
iframe cross-origin hai — parent ko video kabhi nahi milta. To watchdog
khud theek-thaak embed hata kar m.youtube official page load kar deta tha,
jo WebView mein tiny icon + black screen ban jata tha. Masla channel ka
nahi, hamaray fallback logic ka tha.

## Fix
- Destructive watchdog khatam. Sirf iframe wrapper (youtube.com), asal
  main-frame error par hi nocookie wrapper, phir saaf message + official
  app button. Tiny official page auto-load kabhi nahi.
- Player explicit 16:9 height (screen width x 9/16) FrameLayout mein,
  WebView MATCH_PARENT — height collapse mumkin nahi. Controls neeche
  ScrollView mein.
- useWideViewPort/loadWithOverviewMode band (page shrink hota tha),
  textZoom 100, initialScale 100, hardware layer on.
- Wrapper CSS: html,body 100%x100%, #wrap fixed inset full, iframe
  absolute full size.

## All channels audit (115)
Detail table: CHANNEL-AUDIT-ALL-115-2026-12-28.md
- LIVE 34, VIDEOS 60, GUIDE 21
- Embed wale 91/91 endpoint 200
- Official link 200/206: 110; bot-block 403/400: 4 (ZEE5, PTV Sports,
  Madani, Friends Feed — dead sabit nahi, phone verify)
- Dead 404: 1 Green Entertainment (pehle se maloom, faisla pending)

## Verify
APK 3.0 MB, version 1.4.0 code 14, sign OK, v1.3.0 par update install.
SHA-256 60824f43cc446252631faab2f3a392584c60cca70a7af31c47564a36826d956d
Phone test baqi: Geo/ARY/Aaj Tak live — ab player 16:9 mein aana chahiye,
tiny icon nahi. Agar koi channel embed band rakhta hai to saaf message
aayega, black tiny screen nahi.
