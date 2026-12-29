# Research Report — Play/Pause Masla + Last 48 Hours Episodes List
Date: 28 Dec 2026 (raat) | Status: SIRF RESEARCH, implement nahi kiya

User ki demand:
1. Crop player (Colors TV screenshot) mein video par play/pause nahi ho raha.
2. Drama serials aur sports channels ke neeche last 48 hours ki episodes/videos list
   YouTube recommend style mein show ho, user jo content chahe select kar ke dekhe.
3. Live news channels par ye list NAHI ho.

---

## 1. Play/Pause kyun nahi ho raha — asal wajah mil gayi

Masla tap ya screen ka nahi, hamaray apne crop code ka hai:

- `YoutubeCrop.kt` ka JS har **700ms** par tick chalata hai, aur har tick mein ye
  line hai: `if(v && v.paused){ v.play(); }`
- Matlab: user pause dabata hai, lekin 700ms ke andar code khud video dobara
  play kar deta hai. User ko lagta hai pause kaam hi nahi kar raha.
- Ye sirf crop mode mein hai (embed band walay channels: Colors, Har Pal Geo,
  ARY Films, StarPlus waghera). Embed walay channels mein autoplay sirf pehle
  5 second tak try hota hai, wahan pause theek kaam karta hai.
- Screenshot mein controls (pause icon, seek bar, time) sahi dikh rahe hain,
  yani crop/position theek hai — sirf ye zabardasti-play wali line masla hai.

### Fix ka tareeqa (implement stage par)
1. Autoplay sirf shuru mein: video pehli dafa play ho jaye to us ke baad code
   kabhi khud play na kare.
2. User ke pause ko yaad rakho (pause event par flag) — phir autoplay bilkul band.
3. Crop tick (header hide/position) chalta rahe, lekin us mein se play wali
   line nikal jaye ya sirf pehle ~6 second tak mehdood ho.
4. Seek bar frame ke bilkul neeche kinare par hai; frame height mein 2-4dp ka
   safety margin rakha jaye taake seek tap clip na ho.

Risk: kam. Ye chhota fix hai, 1-tap autoplay bhi barqarar rahega.

---

## 2. Last 48 hours list — data kahan se aayega

### Option A: Official YouTube RSS feed (bina API key, bina kharcha)
Har channel ka official feed: `youtube.com/feeds/videos.xml?channel_id=UC...`
Is mein milta hai: video ID, title, published time, thumbnail, views.
App pehle se yehi feed "latest episode" resolve karne ke liye use kar rahi hai.

**Aaj raat asal test (28 Dec, 22:49 PKT):**

| Channel | Feed entries | 48h ke andar | Note |
|---|---|---|---|
| HUM TV | 15 | 15 | 15 entries sirf ~23 minute mein upload hue (shorts/promo bohat hain) |
| Har Pal Geo | 15 | 15 | 15 entries ~2.5 ghante mein |
| Colors TV | 15 | 15 | 15 entries ~1.6 ghante mein |
| StarPlus | 15 | 15 | 15 entries ~2.6 ghante mein |
| PCB | 15 | 6 | LIVE matches + highlights |
| ICC | 15 | 2 | kam upload |
| PSL | 15 | 0 | aakhri upload 24 Dec — list khali hogi, saaf message chahiye |

**RSS ki had:** feed mein sirf **latest 15** videos aate hain. Drama channels
din mein darjanon shorts/promo dalte hain, to 15 entries 48 ghante cover nahi
karte — asal episodes beech mein se guzar sakte hain. Sirf RSS se "poori 48h
list" ka dawa imaandar nahi hoga.

### Option B: RSS + cache jama karna (recommended)
- App (ya server) waqt waqt par feed check kar ke entries jama karta rahe,
  48 ghante se purani hata de. Is tarah list waqai 48h ki banti hai.
- **App ke andar cache:** jab user channel khole, feed ki 15 entries save ho
  jayein, purani saved entries ke sath merge. Faida: server nahi chahiye.
  Nuqsan: jo user 2 din baad pehli dafa khole, usay sirf latest 15 milenge.
- **Server par cache (behtar):** remote-config wali hosting par ek chhoti
  script har 10-15 minute mein drama/sports channels ke feed parhe aur 48h ki
  JSON list bana de; app woh list parhe. Faida: har user ko poori list, app
  halki. Nuqsan: hosting decide karna baqi hai (remote config wala faisla).
- HUM jaisay channel 23 minute mein 15 upload karte hain, is liye server poll
  10-15 minute se zyada ka waqfa rakha to entries miss hongi.

### Option C: YouTube Data API (official lekin mehdood)
- `search.list` channel + publishedAfter=48h se asal list milti hai.
- Lekin API key chahiye, quota 10,000 units/day hai aur har search 100 units —
  yani roz sirf ~100 searches. Key app mein dalna bhi risk hai (koi nikaal kar
  istemal kar sakta hai). Is size par ye tareeqa theek nahi.

### Option D: Channel page scrape (ytInitialData) — NAHI
Unofficial hai, layout badalte hi toot jata hai, ToS risk bhi hai. Reject.

**Recommendation:** Pehle Option B ka app-cache version (server ka intezar nahi),
list ka label imaandar rakho. Jab remote hosting decide ho jaye to server-cache
par shift kar do, phir list waqai mukammal 48h hogi.

---

## 3. List kahan aur kin channels par

Sirf ye categories (user ki demand ke mutabiq):
- **Drama Pakistan** (8): HUM, ARY Digital, Har Pal Geo, Express, A Plus,
  Aaj Entertainment, Geo Kahani. Green Entertainment ka channel dead hai aur
  yt ID nahi — list nahi banegi, channel rakhein/hataein faisla pending hai.
- **Drama India** (5): SET India, Sony SAB, Zee TV, Colors TV, StarPlus.
- **Sports Highlights** (3): PCB, ICC, PSL. (BCCI guide hai, yt ID nahi.)
- **NAHI:** Pakistan/India/World live news, Sports Guide (Tamasha/Tapmad/Myco/
  PTV/DD — guide entries hain, episodes nahi), movies/kids/music waghera par
  abhi nahi (baad mein chaho to barha sakte hain).

## 4. UI design (YouTube recommend style, lekin apna design)

- Player ke neeche section: **"Latest Episodes — Last 48 Hours"**
  (sports par "Latest Videos — Last 48 Hours").
- Har row: left par 16:9 thumbnail (official i.ytimg se), right par title
  (2 line), neeche "3 hours ago" jaisa time, LIVE ho to red LIVE badge.
- Jo video abhi chal raha hai woh list mein "Now Playing" highlight, dobara
  tap par kuch nahi.
- Row tap = wohi video upar player mein 1 tap play (embed allowed ho to embed,
  warna crop watch page — bilkul maujooda tareeqa, error screen kabhi nahi).
- Filter: #shorts, promo, teaser, trailer, recap, preview hata kar sirf asal
  episodes/highlights. (HUM ke 15 mein aksar shorts/promo thay — filter lazmi hai.)
- List khali ho (PSL jaisa, 48h mein kuch nahi) to saaf message:
  "No new episodes in the last 48 hours" + official list button.
- "More episodes (official list)" button waisa hi rahega poori list ke liye.
- Favorite/Share/Related buttons list ke neeche chale jayenge; player upar
  fixed rahega, list neeche scroll hogi.

## 5. Risks / imaandar notes

1. **Embed band channels:** Colors/Har Pal Geo jaisay channels region mein
   embed band rakhte hain — list se tap par bhi crop watch page hi khulega
   (play/pause fix ke baad woh theek chalega). Ye channel ki apni pabandi hai.
2. **RSS 15-entry had:** app-cache se pehli dafa list chhoti hogi; server-cache
   ke baghair "mukammal 48h" ka dawa nahi karna chahiye.
3. **Thumbnail:** official YouTube thumbnail URL use hoga — ye aam official
   tareeqa hai, koi download/copy nahi.
4. **Data kharcha:** har channel khulne par ek chhoti RSS request (~15-30KB)
   aur thumbnails — halka hai. Cache se dobara request bhi kam hogi.
5. **Time zone:** feed ka time UTC hota hai; "x hours ago" relative time
   dikhayenge, PKT/IST confusion nahi hoga.
6. **Duration** RSS mein nahi milti — row par duration badge nahi hoga
   (API ke baghair mumkin nahi, jhoota nahi lagayenge).

## 6. Implement ka plan (approval ke baad)

1. Play/pause fix (crop autoplay sirf shuru mein, user pause ki izzat).
2. Drama Pakistan/India + Sports Highlights par 48h list (RSS + app cache,
   shorts/promo filter, thumbnail rows, tap par wohi player).
3. Live news par koi tabdeeli nahi.
4. Test APK + review report, phone test: Colors pause, HUM list se episode
   select, PCB list, PSL khali list message, ARY News par list na aana.
