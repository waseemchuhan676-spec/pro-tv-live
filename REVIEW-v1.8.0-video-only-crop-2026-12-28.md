# Pro TV Live v1.8.0 — sirf video area, YouTube page crop (28 Dec 2026)

User screenshot (Har Pal Geo): official watch page app ke andar khulta
tha to upar YouTube header/search/Open App aur neeche title, likes,
Subscribe, comments nazar aate thay. User order: ye sab nazar na aaye,
sirf video area dikhe — sab channels par (live, videos, songs), har
jagah jahan video page khulta hai.

## Kya implement hua
- Naya shared helper `YoutubeCrop.kt` — Player (sab LIVE + VIDEOS
  channels) aur Videos/Songs search dono istemal karte hain.
- Official VIDEO page (watch/live/shorts) khulte hi crop mode:
  1. JS official page mein header/search, title, likes/subscribe,
     comments, related hide karta hai, player top par pin.
  2. JS asal player position (CSS px) bridge se native ko bhejta hai;
     native WebView ko utna upar shift kar deta hai aur frame sirf
     video jitna (16:9) rakhta hai — neeche wala hissa clip.
  3. JS fail ho jaye to bhi native default 48dp header shift + 16:9
     frame se header/comments nazar nahi aate (fallback).
  4. Autoplay attempt JS se bhi (video.play) — 1 tap waisa hi.
- Sab jagah cover:
  - LIVE channels: embed fail/not-live par official /live page crop.
  - VIDEOS channels (drama/movies/kids/music/cooking/travel/science/
    sports/religious/education): embed error 152-4 par official
    watch page crop (Har Pal Geo / ARY Films / StarPlus case).
  - Videos/Songs: embed error par watch page crop; results/list se
    video tap ho (SPA navigation) to bhi crop khud lag jata hai.
  - More episodes/videos list se video tap ho to bhi crop.
- List/results/channel page par crop NAHI lagta (wahan list chahiye
  hoti hai); video khulte hi crop, wapis list par full.
- Embed walay channels bilkul waisay hi — koi change nahi.
- GUIDE/social official sites (WAVES, Tamasha, Facebook waghera)
  waisay hi full page — woh video page nahi, login/list chahiye.

## Verify
APK 3.0 MB, version 1.8.0 code 18, sign OK (wahi permanent key),
v1.7.0 par update install hoga. 111 logos + 115 channels andar
confirm, crop JS classes.dex mein confirm.
SHA-256 daa664e5f0ad8af606d5e456640594597d58a87b471d202cf85d6e87deb33097
Direct link (30 Dec 2026 tak):
https://muse.ai/files/1344802038720112/1205624671920394/lq73dqqdn487tf0dcinle5pk/pro-tv-live-v1.8.0-test.apk

Imaandar note: crop ka asal saboot phone test hai — official page ka
layout phone/WebView par hi final dikhta hai. Agar kisi channel par
video upar/neeche kata lage ya header ka hissa dikhe to screenshot
bhejein, shift usi hisab se theek ho jayega. Fullscreen button video
par waisa hi chalega.
Phone test: Har Pal Geo, ARY Films, StarPlus (sirf video, header/
comments nahi), koi live channel, Songs chip, More episodes list se
video tap.
Publish nahi kiya.
