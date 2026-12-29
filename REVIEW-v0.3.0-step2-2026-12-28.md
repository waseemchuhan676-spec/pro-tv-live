# Pro TV Live v0.3.0 — Step 2 Review (28 Dec 2026)

## Build
- Test APK v0.3.0 (code 3), 1.5 MB, Android 7+, package com.protvlive.app
- SHA-256: 138324453b17182384c1f1c88bb8f2d7a9a245bb3c2651e1b9b65fad560e45b8
- Direct link (30 Dec 2026 tak): https://muse.ai/files/1344802038720112/2241352203144170/gbmu3xjg534aavuswtjjklhu/pro-tv-live-v0.3.0-test.apk
- Publish nahi kiya. Purani v0.2.0 par update install hoga (wahi signing key, sign verify OK).

## Step 2 — kya implement hua
1. **Urdu/Hindi labels asal apply:** pehle zuban choice sirf save hoti thi. Ab Urdu (Urdu script), Hindi (Devanagari) aur English teeno asal mein lagti hain — header, search, 5 tabs, headings, category naam (16/16), Live/Videos/Guide labels, Sports/Paid Guide, Privacy, buttons, guide message, aur player screen ke labels (loading, retry, official button) tak. More tab se zuban badalte hi labels foran badal jate hain, app restart nahi chahiye. Channel naam aur un ke note English mein rehte hain (channel ke asal naam hain).
2. **Mulk tartib:** har channel ke data mein mulk add (Pakistan 38, India 41, World 32). Pakistan select ho to Pakistan channels/categories pehle, India select ho to India pehle, Dono/Bahar par dono mulk pehle phir World. Home par drama section ki tartib bhi mulk se badalti hai. Purani v0.1/v0.2 ki save choice bhi samajh li jati hai, dobara select lazmi nahi.
3. **Har category alag page:** Categories tab ab lambi list nahi — 16 category cards hain (naam, channel count, live count). Card tap karne par us category ka alag page khulta hai, upar Wapis button, phone ka Back button bhi wapis categories par lata hai.
4. **Filters:** Home, Categories (list + alag page), Sports aur Search par do filter rows — mulk: Sab / Pakistan / India / World; qisam: Sab / Live / Episodes-Videos / Guide. Dono aik sath lag sakte hain, masalan Pakistan + Live. Filter laga ho to Clear button aata hai, khali result par saaf message. Har channel card par mulk bhi likha aata hai. Favorites par filter nahi lagta (apni save list hai).

## Verify (code/APK level)
- APK ke andar channels.json v3: 111 entries, PK 38 / IN 41 / WORLD 32, LIVE 34 / VIDEOS 59 / GUIDE 18, 0 khali link
- Urdu/Hindi label strings APK ke andar confirm
- Version code 3 / 0.3.0, sign verify OK, min Android 7 (API 24)
- Phone test abhi nahi hua, user ke phone par hoga

## Phone test list
1. More se zuban Urdu → Hindi → English badlein, tabs/headings foran badlein
2. Mulk Pakistan select: Home Live mein Pakistan news pehle; India select: India news pehle
3. Categories: card tap par alag page, Back button wapis laye
4. Filter Pakistan + Live: sirf Pakistan live channels; phir Clear karein
5. Geo live aur Tamasha guide pehle ki tarah chalein
Jo farq aaye screenshot bhej dein.

## Agla step (approval par)
Step 3: Recently watched, internet na ho to saaf screen + retry, rating prompt aur share button.
