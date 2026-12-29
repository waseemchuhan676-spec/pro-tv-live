# Pro TV Live — Implement Plan Report (28 Dec 2026)
Report pehle, implement user approval ke baad. Code abhi nahi chhua.

## Abhi haal (v0.1.0)
111 channels, 87 official link verified, 24 guide-only. 32 Live, 46 Episodes, 33 Guide.
Pages: zuban/mulk select, Home, Categories, Sports, Favorites, More, Search, Player, Guide message.
Kami: zuban/mulk choice save hoti hai lekin apply nahi hoti. Alag category page nahi. Recently watched nahi. Offline screen nahi. Remote config nahi. Sports reminder nahi. Ads nahi.

## KIA ADD KAREIN GE — steps mein

### Step 1 — Bharosa wala (sab se pehle)
1. 24 guide channels ke official links verify kar ke dalna, jo verify na ho usay saaf Guide label par rakhna, andaza link kabhi nahi.
2. Player mein official YouTube embed (channel ID verify kar ke), taake live seedha app ke andar chale.
Faida: grey apps yahin marte hain — channel na chalna sab se bari shikayat hai. Rating aur bharosa sab se zyada yahin se bane ga.
Risk: kuch channel embed band rakhtay hain, woh official app/site button par jayein ge. Ye normal hai, saaf likha hoga.

### Step 2 — Zuban, mulk, design
3. Urdu/Hindi/English labels asal mein apply, mulk ke hisab se channel tartib (Pakistan pehle ya India pehle, Bahar walon ke liye dono).
4. Har category ka alag page + grid tiles, saaf LIVE/Episodes/Guide label.
5. Filters: Pakistan/India, Live/Episodes/Guide, zuban — JustWatch style chips.
Faida: JioTV/WAVES ki taqat language tartib hai, JustWatch ki 4.4 rating saaf filters se hai. Dono mulk aik jagah koi bara player nahi deta — ye hamari khaas jagah hai.
Risk: kam. Sirf design ka kaam hai, content nahi badalta.

### Step 3 — Wapsi visits
6. Recently watched shelf Home par.
7. Internet na ho to saaf screen + retry button, crash kabhi nahi.
8. Rating prompt sahi waqt par (kuch dafa use ke baad), share button.
Faida: user wapas aata hai, rating prompt se Play ranking behtar hoti hai.
Risk: rating prompt jaldi ya baar baar aaye to ulta gussa. Had mein rakhein ge.

### Step 4 — Sports guide + reminder (sab se zyada demand)
9. Aaj ke matches: time PKT + IST, kis official channel/app par chalega, Free/Paid saaf label, reminder notification.
Faida: cricket sab se bara traffic hai, rights har season badaltay hain, confusion hi hamari value hai. Tamasha/Tapmad/Myco ke rights ka jawab hum guide se dein ge.
Risk: schedule ghalat ho to bharosa toot-ta hai. Sirf verified schedule, fake "match live hai" notification kabhi nahi — Tamasha par is ki shikayat mili hai.

### Step 5 — Remote config
10. Channel list server se update: baghair app update channel add/band, band channel khud chhup jaye. App ke andar fallback list + cache, internet na ho to purani list chale.
Faida: list hamesha zinda, har chhoti tabdeeli par Play update nahi bhejna parta.
Risk: server down ho to cache se chalega, is liye fallback lazmi hai.

### Step 6 — Earning shuru (had ke andar)
11. AdMob ads sirf Home/list par, had ke andar. Player par kabhi nahi, har click par popup kabhi nahi.
Faida: earning yahin se shuru hogi.
Risk: ads zyada hue to wohi ghalti jo Tamasha/grey apps karte hain — 2 minute ads ki shikayat rating gira deti hai. Kam ads, zyada rating, lambi earning.

### Step 7 — Baad walay baray steps (alag approval)
12. Android TV / LED version, remote D-pad, mobile jaisi hi list.
13. PC website/PWA + category SEO pages, Google se installs + AdSense.
14. Premium subscription: ads band, zyada lists, themes. Price, renewal, cancel aik screen par saaf, aik tap cancel.
15. Chhote channels se revenue-share licence.
Faida: TV/PC naya bara user group hai, premium saaf earning hai.
Risk: ye baray kaam hain, pehle phone app rating par khari ho, phir ye.

## KIA BILKUL NAHI KAREIN GE
1. Paid channel free ka dawa nahi — Discovery, Star Sports, ESPN, PSL/IPL live free nahi likhein ge. Jo paid hai, saaf Paid Guide.
2. Pirated stream / ghair-official link nahi — sirf official source, warna Play se app aur account dono ja sakte hain.
3. Download, background play, ad-block nahi — YouTube policy ke khilaf, app band ho sakti hai.
4. Popup ads har click par nahi, player par ads nahi.
5. Chhupa charge / khamosh auto-renew nahi — Tapmad/Tamasha ki sab se bari shikayat yehi hai.
6. Login lazmi nahi — app khulte hi channels, 2 tap play. Account sirf premium/sync ke liye baad mein, woh bhi optional.
7. Fake notification nahi — match live na ho to "live hai" kabhi nahi bhejein ge.
8. Trademark naam title mein nahi — Tamasha, Geo, Discovery, PSL naam app ke title mein kabhi nahi, sirf description mein factual zikr ehtiyat se.
9. Catch-up ka jhoota dawa nahi — rights baghair catch-up nahi, us ki jagah official episodes/highlights shelf imaandari se.
10. Channel count ki race nahi — 1000 channel ka dawa nahi, 111 verified entries ko fresh rakhna hai. Jo band ho, chhupa dein ge.

## Salah — tartib
Pehle Step 1 se 3 (bharosa + zuban/design + wapsi), phir Step 4 sports reminder, phir Step 5 remote config, phir Step 6 AdMob. Step 7 alag approval par.
Har step ke baad test APK + review report, publish sirf user ke kehne par.
