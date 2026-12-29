# Pro TV Live v1.3.0 — Live Black Screen Fix (28 Dec 2026)

User screenshot: ARY News LIVE, poori screen black, stream play nahi ho rahi.

## Asal masla
Purana player iframe wrapper load karta tha:
`<body style='margin:0;background:#000'><iframe width='100%' height='100%' ...>`
html/body ki height set nahi thi, is liye iframe `height:100%` collapse ho
jata tha — player tiny/black, baqi screen khali kaali (screenshot mein upar
chhota sa nishan wahi collapsed player hai). Kuch channels embed band bhi
rakhte hain, un par bhi black screen hi rehti thi, koi auto fallback nahi tha.

## Fix — 3-stage auto fallback chain (PlayerActivity)
1. **Official embed seedha WebView mein** (poori screen):
   `youtube.com/embed/live_stream?channel=<yt>&autoplay=1&playsinline=1&rel=0`
   VIDEOS ke liye `embed/videoseries?list=UU...` waisa hi.
2. **youtube-nocookie embed** sahi full-height CSS ke sath
   (html,body height:100%, iframe position:absolute inset:0).
3. **Official live page auto**: `m.youtube.com/@channel/live`
   (ARY: m.youtube.com/@arynewstvofficial/live).

- **Watchdog**: har stage par 5s aur phir 9s par JS check — video element
  asal chal raha hai (`!paused && readyState>=2`) to status "playing from
  the official source"; error/unavailable/embed-disabled text mile ya time
  par na chale to khud agla stage. Stage 3 ke baad loop nahi, saaf message.
- JS `video.play()` bhi try karta hai (autoplay ruk jaye to).
- Main-frame error / HTTP >=400 par bhi foran agla stage.
- Third-party cookies allow, database/cache on, mixed content band,
  bahar ke scheme (intent:// waghera) official app mein, http(s) andar.
- Retry button chain dobara stage 1 se shuru karta hai. Gold official
  app/site button waisa hi hai.

## Sab live channels logic test
- LIVE total 34: 33 ke yt IDs valid format (UC + 22), teeno stages bante
  hain, fallback official /live page hai. 1 (ARY Qtv) direct official site
  live.aryqtv.tv, single stage.
- VIDEOS with yt: 58, sab IDs valid, playlist embed + fallback chain wahi.
- Problems: koi nahi. (Phone par asal play test user ke phone par hoga;
  jo channel embed band rakhta hai woh stage 3 official page par jayega.)

## Verify
- APK 3.0 MB, version 1.3.0 code 13, sign verify OK, v1.2.0 par update
  install hoga. Dex mein live_stream/nocookie/fallback strings confirm,
  111 logos + channels andar.
- SHA-256 2d2be11eaa4e34228ef471c7ea72c88091da3327d089d0f825be52a5e8ce0236
- Publish nahi kiya. Phone test: ARY News, Geo, Aaj Tak live 1-tap;
  agar koi channel stage 3 par jaye to status mein saaf likha aayega.
