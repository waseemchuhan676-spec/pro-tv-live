# Pro TV Live v0.1.0 — Pages aur Additions Report (28 Dec 2026)

Code check: MainActivity.kt, PlayerActivity.kt, Channels.kt, channels.json (111 entries).

## Abhi kon konse pages/screens hain
1. First-run dialogs: zuban (Urdu/Hindi/English), phir mulk (Pakistan/India/Dono/Bahar). Note: choice save hoti hai lekin abhi UI zuban ya channel tartib us se badalti nahi.
2. Header + Search (har tab par): Pro TV Live naam, search box. Search naam/category/note mein dhoondta hai, results usi screen par aa jate hain.
3. Home tab: intro line, Live Now (pehle 14 LIVE), Favorites (agar hon), Movies (6), Drama Pakistan (saare).
4. Categories tab: saari categories aik hi lambi scroll mein, har channel card: pehla harf wala gold icon, naam, LIVE/Episodes/Guide label, note, favorite dil. Alag category page nahi hai. Data mein 16 categories hain.
5. Sports tab: Sports Guide channels, Paid Guide note (Discovery/premium paid, free waada nahi).
6. Favorites tab: dil wale channels, khaali ho to rehnumai line.
7. More tab: version, channel count, zuban/mulk, Paid Guide, Privacy note, Favorites clear button, zuban/mulk dobara select.
8. Guide dialog: jis channel ka official link verify nahi (24 entries), tap par saaf message.
9. Player screen: channel naam, LIVE/official note, WebView mein official YouTube/site, fullscreen, back pehle WebView phir wapas, neeche "Official app/site mein kholen" gold button, load fail par Roman Urdu message.

Channel hisaab: 111 total, 32 LIVE, 46 Videos/Episodes, 33 Guide; 87 ke official URL hain, 24 guide-only.

## Kia kia add kar sakte hain — asan se mushkil, ranked
1. 24 guide channels ke official links verify + YouTube embed IDs (asan, rating/trust sab se zyada faida)
2. Zuban/mulk asal mein apply: labels Urdu/Hindi, mulk ke hisab se channel tartib (asan, rating)
3. Category alag page + grid design, channel logos ki jagah saaf tiles (asan, rating)
4. Recently watched + Home tartib behtar (asan, wapsi visits)
5. Internet na ho to saaf screen + retry button (asan, rating)
6. Remote config channel list: baghair app update channel add/band, cache fallback (darmiyana, chalana asan)
7. Sports match schedule + reminder notification, Free/Paid label (darmiyana, sab se zyada demand)
8. AdMob ads home/list par, player par nahi, had ke andar (darmiyana, earning shuru)
9. Crash/analytics + rating mangne ka saaf prompt + share button (darmiyana, rating/ growth)
10. Player polish: embed player, rotate fullscreen, screen on rakhna, related official channels (darmiyana, rating)
11. Notifications: match/channel khabar, user band kar sakay (darmiyana, wapsi)
12. Android TV / LED version remote D-pad ke sath (mushkil, naya bara user group)
13. PC website/PWA + category SEO pages (mushkil, Google se installs + AdSense)
14. Premium subscription: ads band, favorites sync, themes; saaf price, aik tap cancel (mushkil, earning)
15. Chhote channels se revenue-share licence (sab se mushkil, lambi earning)

Nahi add karna: paid channel free, download, background play, ad-block — ye app band karwa sakte hain.
