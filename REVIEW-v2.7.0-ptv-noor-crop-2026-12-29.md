# Pro TV Live v2.7.0 — PTV Sports + Noor TV crop fix (29 Dec 2026)

Test APK, publish nahi kiya.
Direct link (31 Dec 2026, 3:22 PM PKT tak): https://muse.ai/files/1344802038720112/1648025519942422/xj9kxr159i9xtp8rl6f2wrn7/pro-tv-live-v2.7.0-test.apk

## PTV Sports (screenshot: YouTube header/comments)
- Root cause: PlayerActivity.applyCropForUrl mein GUIDE branch sab se pehle GuideClean chala kar return kar deta tha. Guide se khula YouTube watch page is liye kabhi crop nahi hota tha — header/search, title, subscribe, comments, related sab dikhta tha.
- Fix: YouTube video page (watch/live/shorts) ab SAB se pehle crop hota hai, channel GUIDE/LIVE/VIDEOS koi bhi ho. Sirf video area, frame 16:9.
- Guide live fallback: PTV official site error/block de to official handle @PTVSPORTSOFFICIALpk ka live page crop mein khud khulta hai, error screen nahi. Status text bhi theek ("Playing from the official source").
- GuideClean ab sirf non-YouTube guide pages par lagta hai (Tamasha/Tapmad banner/footer + live scroll barqarar).

## Noor TV (guide video chota, header/text)
- Noor TV single-live guide site hai, list/login guide nahi. Ab is par ARY Qtv wala OfficialVideoCrop lagta hai: asal player full-width top pin, header/text/footer hide, frame sirf video jitna.
- Sound autoplay: video muted=false, volume=1 se play try; muted fallback se chale to chalney ke baad sound khud on (sirf shuru ke 9s window mein, user pause/mute ka ehtaram barqarar). Iframe player par autoplay allow attribute bhi set hota hai.
- Tamasha/Tapmad/Myco jaisi guide list pages ko crop nahi kiya gaya (wahan list/login chahiye).

## Verify
- APK 3.6 MB (3,708,568 bytes), version 2.7.0 code 27, wohi permanent sign key — v2.6.0 par update install, favorites mehfooz, channels 139.
- APK andar PTV fallback handle, Noor crop code confirm (dex strings).
- Asal saboot phone test hai: PTV Sports tap par sirf video (header/comments nahi), Noor TV full-width top video sound ke sath autoplay.
