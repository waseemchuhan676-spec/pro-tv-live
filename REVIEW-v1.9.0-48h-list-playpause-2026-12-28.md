# Review v1.9.0 — Play/Pause Fix + Last 48 Hours List
Date: 28 Dec 2026 (raat) | Research: RESEARCH-48H-EPISODES-PLAYPAUSE-2026-12-28.md
Status: test APK, publish nahi kiya

Direct link (30 Dec 2026 tak):
https://muse.ai/files/1344802038720112/1483600103927658/lz7ongy0v5j9gwp8uan2hutt/pro-tv-live-v1.9.0-test.apk
APK 3.0 MB, version 1.9.0 code 19, sign OK (permanent key), v1.8.0 par update install.
SHA-256 2ae1806f0905487e4303493b58534788c90bfc3848b009228461efd726b32553

## 1. Play/pause fix
- Crop JS (YoutubeCrop.kt): autoplay sirf shuru mein — video pehli dafa
  play ho jaye ya user pause kar de to code kabhi khud play nahi karta;
  autoplay koshish zyada se zyada ~6 second. Naya video (SPA/tap) par
  autoplay dobara sirf shuru ke liye. Pehle har 700ms tick paused video
  zabardasti chala deta tha (Colors screenshot wala masla).
- Embed wrapper: playing/pause state aate hi autoplay timers band, user
  pause embed mein bhi override nahi hoga.
- Crop frame mein 4dp safety margin taake seek bar clip na ho.

## 2. Last 48 Hours list
- Sirf Drama Pakistan (7 yt walay; Green ka yt nahi, list nahi banegi),
  Drama India (5), Sports Highlights (PCB/ICC/PSL; BCCI guide hai).
- Live news, movies, kids, music waghera par list bilkul nahi (category
  check code mein hai).
- Player ke neeche "Latest Episodes — Last 48 Hours" (sports: "Latest
  Videos"), har row: official thumbnail 128x72, title 2 line, "x hours
  ago", chal raha video gold "▶ Now Playing" highlight.
- Data: official RSS (latest 15) + app cache (SharedPreferences ep48_<yt>)
  merge, 48h se purana prune, shorts (/shorts/ link + #shorts) aur
  teaser/trailer/promo/recap/preview/announcement filter. Cache ki wajah
  se list waqt ke sath waqai 48h ki banti hai; pehli dafa sirf latest 15
  filtered milenge — list ke neeche ye note saaf likha hai.
- Row tap = wohi video upar 1 tap play: oEmbed embed-allowed ho to embed
  autoplay, warna official watch page crop mode mein (error screen nahi).
  Now Playing row tap par kuch nahi hota.
- List khali ho to saaf message "No new episodes/videos in the last 48
  hours." (PSL jaisa case). More episodes (official list) button waisa hi.
- Favorite/Share/Related list ke neeche hain; player upar fixed, list
  neeche scroll hoti hai.

## Verify (server-side, 28 Dec raat)
- RSS filter simulation: HUM 7, Colors 15, PCB 6 entries 48h filtered;
  PSL 0 (khali message aayega).
- classes.dex mein crop pause-fix JS, 48h strings, ep48_ cache key confirm.
- APK mein 111 logos, 115 channels. Gradle daemon memory par gira to
  manual build script se build kiya (wahi signing key).
- Imaandar note: asal saboot phone test hai — Colors pause rukna chahiye,
  HUM/Colors list se episode select, PCB list, PSL khali message,
  ARY News par list na aana.
