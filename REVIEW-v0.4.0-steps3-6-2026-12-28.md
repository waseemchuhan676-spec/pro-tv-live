# Pro TV Live v0.4.0 — Steps 3–6 Review (28 Dec 2026)

## Build
- Test APK v0.4.0 (code 4), 1.6 MB, Android 7+, package com.protvlive.app
- SHA-256: 97350b027b8d4a73717cd6ae033a1a0f724104df8f58c09e30aabb55dd0ecdd8
- Direct link (30 Dec 2026 tak): https://muse.ai/files/1344802038720112/1906751427303214/1gllo5c5qsqs9tmp8i1dompp/pro-tv-live-v0.4.0-test.apk
- Publish nahi kiya. Purani v0.3.0 par update install hoga (wahi signing key, sign verify OK).
- Step 7 (Android TV / PC website / premium) alag approval par hai, abhi nahi kiya.

## Step 3 — Wapsi visits
1. **Recently watched:** channel kholte hi save hota hai, Home par upar "Recently watched" shelf (aakhri 6, kul 10 yaad). More se clear bhi hai.
2. **Offline screen:** internet na ho to Home par saaf warning + Retry button. Channel tap karne par khali player ki jagah saaf dialog: internet nahi, Retry/Cancel. Crash nahi.
3. **Rating prompt:** 5 channel kholne + 3 dafa app khulne ke baad, player se wapis aane par aik dafa. 30 din mein dobara nahi, "Dobara na poochhen" bhi hai. Note: app abhi Play Store par nahi, rating button publish ke baad asal kaam karega, abhi fail ho to saaf message aata hai.
4. **Share button:** More tab mein, WhatsApp waghera par app ka text share hota hai. Koi jhoota download link nahi dala.

## Step 4 — Sports guide + reminder (verified schedule, 28 Dec 2026 check)
Sports tab par ab "Upcoming matches" cards hain: time PKT + IST dono, venue, kahan chalega, Free/Paid saaf label, official button, aur 🔔 reminder (match se 30 min pehle notification, phone restart ke baad bhi yaad rehta hai).
- India vs Zimbabwe ODIs: 3, 6, 9 Jan 2027, 2:00 PM IST (1:30 PM PKT), Kolkata/Hyderabad/Mumbai. BCCI advisory 23 Dec 2026. India mein Star Sports TV + JioHotstar, label: Paid.
- Pakistan vs Ireland ODIs: 20, 22, 24 Jan 2027, Lahore. PCB announce 26 Nov 2026, day matches. ICC listing 10:00 AM PKT, app mein saaf likha hai "Start time PCB se confirm karein". PTV Sports TV / Tamasha app, label: TV free / App check.
- India vs Australia 1st Test Day 1: 21 Jan 2027, Nagpur, 9:30 AM IST (9:00 AM PKT). Label: Paid.
- PSL 12: 18 Mar – 2 May 2027 (PCB), fixtures abhi nahi aaye, card par saaf likha hai, reminder 17 Mar subah.
- Fake "match live hai" notification kabhi nahi: reminder sirf user ke tap par lagta hai.
- Notification permission Android 13+ par reminder lagate waqt mangi jati hai.

## Step 5 — Remote config + fallback
- Channel list ab teen darjay se aati hai: server ki nayi list (cache) > purani cache > app ke andar wali bundled list (v4, 111 channels).
- Nayi list sirf tab active hoti hai jab valid ho: version zyada, kam az kam 50 channels, duplicate id nahi, sirf https links, sahi qisam. Kharab list kabhi app nahi toray gi.
- App khulte hi background mein update check hota hai; server down/internet na ho to purani list chup chaap chalti rehti hai.
- More tab mein list version/source dikhta hai aur "Channel list update check" button bhi hai.
- **Imaandar note:** update server (hosting) abhi decide nahi hua, is liye REMOTE_URL abhi khali hai aur koi jhoota server nahi dala. Button dabane par saaf message aata hai ke server abhi nahi laga, bundled list chal rahi hai. Jab channels.json kisi asal HTTPS jagah par rakha jaye ga, sirf aik line badalni hai, phir baghair app update channel add/band ho sakay ga.

## Step 6 — AdMob (placeholder, had ke andar)
- Home par Live list ke baad aur Categories ke aakhir mein aik ad jagah rakhi hai, saaf likha hai ke asal ad IDs abhi nahi, is liye abhi koi ad nahi chal raha.
- Player par ad kabhi nahi, har click par popup kabhi nahi. More tab mein earning note bhi hai.
- **Imaandar note:** asal AdMob IDs (app ID + ad unit ID) user ke AdMob account se aayein ge; woh milne par SDK laga kar asal ads chalu honge. IDs baghair ad chalana mumkin nahi, is liye placeholder hai.

## Verify (code/APK level)
- APK ke andar channels.json v4: 111 entries, PK 38 / IN 41 / WORLD 32, LIVE 34 / VIDEOS 59 / GUIDE 18, 0 khali link
- Version code 4 / 0.4.0, sign verify OK, min Android 7 (API 24)
- Nayi permissions: POST_NOTIFICATIONS, RECEIVE_BOOT_COMPLETED (reminder ke liye)
- Phone test abhi nahi hua, user ke phone par hoga

## Phone test list
1. Koi channel kholein, wapis Home par "Recently watched" mein aaye
2. Internet band kar ke app kholein: offline warning + Retry; channel tap par saaf dialog
3. Sports tab: upcoming matches, PKT/IST time, kisi match par 🔔 reminder lagayein aur hatayein
4. More: Share button, channel list version, update check ka saaf message
5. Home par ad jagah ka note parhein, player par koi ad nahi hona chahiye
Jo farq aaye screenshot bhej dein.

## Agla step (alag approval par)
Step 7: Android TV/LED version, PC website/PWA, premium subscription. Us se pehle asal AdMob IDs aur remote-config hosting ka faisla.
