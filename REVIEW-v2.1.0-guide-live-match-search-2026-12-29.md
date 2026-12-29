# Pro TV Live v2.1.0 — Guide live section + Live Match Search (29 Dec 2026)

Test APK, publish nahi kiya.
Direct link (31 Dec 2026 tak): https://muse.ai/files/1344802038720112/1657795862701972/ljsv84l6gtgjxdnoa5dt3nks/pro-tv-live-v2.1.0-test.apk
APK 3,117,007 bytes, version 2.1.0 code 21, sign verify OK (wahi permanent key, v2.0.0 par update install).
SHA-256 4ce5b9e5cf268576a7563ff78a5158a75ea3f703a207ddaa6ff0c35f1b901d8a

## Guide pages (Tamasha/Tapmad screenshots)
- Tapmad seedha official Live Premium page khulta hai:
  https://www.tapmad.com/sports/live-premium/100064/2
  (homepage se Live link follow kar ke verify kiya)
- Tamasha homepage official hai; page ke andar Live heading/section
  par auto-scroll hota hai.
- Sab GUIDE channels (social ke ilawa, wahan login/feed hi content hai)
  par GuideClean JS: install-app banner, store badges aur footer
  (About/Terms/Privacy/Powered by wala block) hide, phir Live
  Premium/Live TV/Live Channels heading par scroll. User khud scroll
  kare to auto-scroll ruk jata hai. Login/subscription/content ko
  haath nahi lagaya.
- Status: "Opening the official live section…"

## Live Match Search (Tamasha style, legal only)
- Home quick row mein sab se pehle 🏏 Live Match button.
- Search mein live match / cricket / free match / muft / psl / khel
  likhne par upar "Official Live Match Search" card: Tamasha (free
  ads tier), Tapmad (free + premium), PTV Sports (TV free), Myco,
  DD Sports, PCB, ICC, PSL — sirf verified official sources.
- Team naam likhne par matching upcoming match cards bhi aate hain
  (countdown + Play Live + Free/Paid label waisay hi).
- Sports tab par bhi ye card upcoming matches se pehle hai.
- Paid match ko free nahi kaha gaya; pirated stream koi nahi.

## Verify
- Build exit 0, aapt2 badging versionCode 21 / 2.1.0.
- APK ke andar channels.json mein Tapmad live URL aur classes.dex
  mein GuideClean + Live Match Search strings confirm.
- Imaandar note: banner hide/scroll ka asal saboot phone test hai —
  official page ka layout phone par hi final dikhta hai.

Phone test: Tamasha (banner/footer kam, live section), Tapmad
(seedha Live Premium), Home Live Match button, search "pakistan match".
