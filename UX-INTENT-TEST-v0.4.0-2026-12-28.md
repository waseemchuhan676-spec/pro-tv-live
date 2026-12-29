# Pro TV Live v0.4.0 — User Intent + UX Test Report (28 Dec 2026)
Method: code flow trace (MainActivity 778 lines, PlayerActivity, Sports, channels.json 111) + tap-count simulation. Phone screenshot test abhi nahi hua — ye code-level UX test hai, asal phone par visual confirm baqi hai. Implement kuch nahi kiya.

## 1. User intent map — har feature kis intent ke liye hai
| User intent (user kia chahta hai) | Feature | Flow (tap) | Verdict |
|---|---|---|---|
| "Abhi khabrain chalao" | Home Live Now 34 live, 14 pehle | App kholo → channel tap = 1 tap, phir YouTube page par play tap | Acha, lekin asal play 2nd tap YouTube ke andar |
| "Mera mulk pehle" | Country select + tartib PK38/IN41/World32 | Pehli dafa 2 dialog | Acha |
| "Meri zuban" | Urdu/Hindi/English labels | Pehli dafa / More se badlo, foran apply | Acha; channel naam English (sahi) |
| "Channel dhoondo" | Search har tab par upar | Type karo, live results | Darmiyana — Roman Urdu synonyms nahi (neeche) |
| "Sirf Pakistan live" | Filters mulk + Live/Videos/Guide | 2 chip tap | Acha |
| "Drama/movie/cartoon" | 16 categories, alag page har aik ka | Categories → card → channel = 3 tap | Acha |
| "Match kab, kahan chalega" | Sports guide, PKT+IST, Free/Paid, official button | Sports tab, card par sab | Bohat acha — yehi khaas value |
| "Match yaad dilana" | Reminder 30 min pehle, restart-proof | 🔔 1 tap (+ permission Android13+) | Acha |
| "Mere pasandeeda" | Favorites ♡ | Channel par ♡, Favorites tab | Acha, lekin ♡ chhota/unlabelled |
| "Kal jo dekha tha" | Recently watched Home shelf 6 | Home par upar | Acha |
| "Paid channel free?" | Paid Guide saaf note Sports/More/player | Parhna parta hai | Imaandar, lekin Home intro lamba |
| "Internet nahi" | Offline warning + dialog + Retry | Khud dikhta hai | Acha, crash nahi |
| "Dost ko bhejo / rating" | Share, rating prompt had mein | More tab | Acha; rating publish ke baad |
| "List fresh rahe" | Remote config + fallback | Khud background; More mein button | Mechanism tayyar, server nahi — user ko "server nahi laga" message confusing |
| Earning (owner intent) | AdMob placeholder Home/Categories | — | Jagah sahi, asal IDs baqi; placeholder text user ko dikhana ghalat hai |

Intent coverage: core intents (live news, drama, movies, kids, match guide, favorites) sab cover hain. Missing intents: "aaj ka match live score", "channel number se chalao (TV aadat)", "sirf awaz/data saver", "bachon ke liye lock/simple mode", "kal ka episode dobara" (catch-up guide), "neend timer".

## 2. Flow test results (code trace)
1. First run: language dialog (non-cancelable) → country dialog (non-cancelable) → Home. 2 tap. Masla: galat zuban select ho jaye to wapis nahi, More tak jana parega; "skip" nahi hai — pehle din rukawat, no-login waada ke khilaf mehsoos hota hai.
2. Live dekhna: Home → Geo tap → PlayerActivity WebView m.youtube.com/@geonews/live khulta hai. Video khud play hona YouTube page par munhasir hai; aksar aik aur play tap lagega. "2 tap play" waada asal mein 2-3 tap hai.
3. Search: "geo" 6 hits, "cartoon" 9, "movie" 16, "drama" 13 — acha. "khabrain" 0, "bachay" 0, "cricket" sirf 1, "match" 2 — Roman Urdu user ki asal zuban fail hoti hai. Search hint khud "geo, cartoon, movie, match" suggest karta hai lekin "match" se sports guide/matches nahi aate, sirf 2 channels.
4. Filters: Home par filter lagao to Live/Movies/Drama sections filter hote hain lekin Recently watched aur Favorites filter NAHI hote — user ko lagega filter kaam nahi kar raha.
5. Tab badalte hi filters + search clear ho jate hain (code mein reset). User Pakistan+Live filter laga kar Categories jaye to sab reset — hairani hogi.
6. Category page: Back button + phone Back dono theek. Lekin category page par filter bar dobara aata hai — wahan mulk filter aksar bekaar (Pakistan News mein India filter = khali page).
7. Player Back: pehle WebView history back, phir app. YouTube page ke andar 2-3 page ghoom liye to Back dabate rehna parega, seedha Home nahi. Upar ← button hai lekin chhota, label nahi.
8. Player mein related channels, favorite button, share — kuch nahi. Video khatam = dead end, wapis ja kar dhoondo.
9. Sports: match card par official button BCCI/Tamasha site kholta hai, asal stream app (JioHotstar/Tamasha app) deep-link nahi. Reminder permission Android 13+ par mangta hai lekin permission deny ho jaye to bhi "reminder lag gaya" toast aata hai (code permission result check nahi karta) — jhooti tasalli, notification nahi aayegi.
10. Rating prompt onResume par aata hai — player se wapis aate hi; 5 opens + 3 launches ke baad. Theek had hai lekin pehli khushi ke lamhe mein rukawat ban sakta hai.
11. Offline: Home warning sirf Home par hai; Categories/Sports par offline ka pata channel tap ke baad chalta hai.
12. More tab: user ke kaam ki cheezain (share, zuban) developer notes (list version, earning note, AdMob placeholder) ke sath mili hui hain. Aam user ke liye "channel list v4 (bundled)" aur "server nahi laga" be-maani/confusing hai.

## 3. Visual / screenshot-level maslay (code se andaza, phone confirm baqi)
- Channel logo ki jagah sirf pehla harf gold box mein: 13 channels "A" se, 10 "N" se — sab aik jaisay lagte hain, pehchan mushkil. Asal logo/thumbnail sab se bara visual farq hoga.
- Har row aik jaisi list hai, grid/tiles nahi — TV app wali feel nahi, 33+ rows Home par lambi scroll (Live14+Movies6+Drama13+recent/fav). Home par "sab kuch" hai, focus nahi.
- Chhota text: row note 12sp, tab labels 12sp, match card 12sp — buzurg/kam parhe user ke liye mushkil. Touch target chips 38dp, match buttons 40dp (48dp standard se kam).
- ♡/♥ favorite aur ← back par koi text label nahi, contentDescription bhi nahi — accessibility (TalkBack) fail.
- Urdu labels RTL hain lekin layout LTR hai: Urdu text left-aligned, ← wapis arrow Urdu mein ulta mehsoos hoga. Mixed direction screenshot mein ajeeb lagega.
- Ad placeholder box Home ke beech mein user ko dikhta hai ("IDs nahi hain") — ye developer note hai, user ke liye kharab first impression.
- Header mein logo image nahi, sirf text "Pro TV Live" — brand pehchan kamzor.
- Player screen: upar naam+note, beech WebView, neeche 2 bare button — video chhota mehsoos hoga portrait mein; fullscreen sirf YouTube ke apne button se.

## 4. Kamiyan ranked (asar ke hisab se)
1. **Play tak asal tap zyada** — YouTube channel page khulta hai, seedha live video embed nahi. Ye core intent hai; embed/live-video ID se 1 tap play hoga to rating aur wapsi dono barhenge.
2. **Search Roman Urdu samajhta nahi** — khabrain/bachay/cricket/match fail. Synonym map (khabrain=news, bachay=kids, film=movie, match=sports) sasta aur bara faida.
3. **Ad placeholder + developer notes user ko dikhte hain** — placeholder chhupao jab tak asal ads nahi; More tab saaf karo.
4. **Reminder permission deny par jhoota "lag gaya"** — bharosa tootta hai, fix lazmi publish se pehle.
5. **Home bohat lamba, logo nahi** — tiles/grid + asal channel pehchan; Home sections kam (Live, Recent, Favorites) baqi Categories mein.
6. **Filter reset + Recent/Fav unfiltered** — filter tab badalne par yaad rakho ya saaf batao.
7. **Player dead-end + Back history** — player mein favorite/share/related, Back seedha list par.
8. **Chhota text/touch, no accessibility labels, Urdu RTL layout** — buzurg user hamara asal user hai.
9. **First-run 2 non-cancelable dialog** — skip/default (Urdu+Pakistan) ke sath 1 screen karo.
10. **Sports official button site kholta hai, app deep-link nahi; live score nahi** — match intent adhoora.

## 5. Verdict
Intent coverage mazboot hai aur imaandari (Paid Guide, offline, fake notification nahi) competitors se behtar hai. UX ka sab se bara gap "channel tap = video chal gaya" wala lamha hai, doosra Roman Urdu search, teesra developer-note wali safai. Ye teen theek hon to app publish-ready feel degi; baqi polish hai.
