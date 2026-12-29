# Pro TV Live v1.5.0 — Asal Live Video ID + 1-Tap Autoplay (28 Dec 2026)

ARY News screenshot: player size theek ho gaya lekin "Video unavailable".
Asal masla: purana /embed/live_stream?channel=CHANNEL_ID tareeqa toot
chuka hai — channel live hota hai phir bhi embed unavailable deta hai.

## Fix
- Channel par 1 tap: app background mein official /live page se ASAL
  live video ID resolve karti hai (og:url), "isLive":true confirm karti
  hai, oEmbed se embed-allowed verify karti hai.
- Phir /embed/VIDEO_ID?autoplay=1&mute=0 — dusra tap nahi. Wrapper JS
  IFrame API se unMute+playVideo bhi bhejta hai, media gesture off hai.
- Embed band ho / live na mile to official live page seedha app ke
  andar bari screen (62% height, sahi viewport) par khulta hai —
  "Video unavailable" black screen nahi. Wahan play tap official page
  ki apni shart hai, status mein saaf likha hai.
- Player error par nocookie embed, phir official page in-app.
- VIDEOS playlist embed par bhi autoplay+unMute JS.

## All live audit (28 Dec raat, server se)
Detail: LIVE-AUDIT-v1.5-2026-12-28.txt
- LIVE 34: 33 YouTube wale, 1 direct official site (ARY Qtv)
- 32/33 ka asal live video ID resolve + isLive true + oEmbed 200
  (embed allowed) — Geo, ARY, Samaa, Aaj Tak, Al Jazeera sab shamil
- Neo News: is waqt koi live stream nahi mila (NONE) — app official
  live page in-app kholegi. Channel rakhein/hataein user faisla pending
  (Green ki tarah).
- Imaandar note: ye server-side resolve/verify hai; phone par asal
  autoplay ka saboot user phone test hai. Agar koi channel region/
  embed rokta hai to ab official page in-app aayega, unavailable nahi.

## Verify
APK 3.0 MB, version 1.5.0 code 15, sign OK, v1.4.0 par update install.
111 logos + 115 channels APK andar confirm. Gradle daemon memory ki
wajah se manual build route use hua, wahi keystore.
SHA-256 a7bd488dd25eacbfedaddf64a7dc551ad24a284a36835964dd2ae736f5f1703f
Phone test: ARY/Geo/Aaj Tak 1 tap — seedha live chalni chahiye,
dusra tap nahi. Neo check karein official page aata hai ya nahi.
