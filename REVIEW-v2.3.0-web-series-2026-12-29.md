# Pro TV Live v2.3.0 — Free Web Series (29 Dec 2026)

Test APK, publish nahi kiya.
APK: pro-tv-live-v2.3.0-test.apk — 3,585,535 bytes, version 2.3.0 code 23,
sign verify OK (wahi permanent key, v2.2.0 par update install).
SHA-256 318bc33153079f7e67fc03eb20c14fb946b3821e03f0f74ec39f1e24b509e3f6
Direct link (31 Dec 2026 10:35 PKT tak):
https://muse.ai/files/1344802038720112/1879282503121961/ahm0v66r8b1y0ckcehrvi76q/pro-tv-live-v2.3.0-test.apk

## Naya section: Web Series (14, IDs 126–139 append)
Sirf official FREE YouTube playlists. Har playlist ka owner channel
aur pehli episode ka oEmbed (embed allowed) server par verify kiya.
Paid series (Netflix/Amazon/ZEE5/Sony LIV waghera) add nahi ki.

Pakistani (6):
- Aagay Barho, Ayesha, Cheaters, Karachi Kahaani, Phir Youn Love Hua
  (SeePrime official)
- Saat Mulaqatain (Nashpati official)

Indian (8):
- Aspirants S1, Kota Factory S1, Very Parivarik, Family Kirana Store,
  Cubicles (TVF official)
- Operation MBBS S1, What The Folks S1, Please Find Attached S1
  (Dice Media official)

Note: Khanabadosh playlist check ki thi lekin us mein Informal Show
ke videos thay (naam/content mismatch) — add nahi ki.

Kul channels 125 → 139. Tile poster pehli episode ka official
thumbnail hai, APK ke andar bundle (contact sheet se dekh kar verify),
internet ke baghair bhi dikhega.

## 1-tap play + episodes list
- Series tap → official playlist RSS se episodes, pehli episode
  oEmbed verify ho kar autoplay, dusra tap nahi.
- Kuch playlists reverse order mein hoti hain (Cheaters EP3 pehle,
  Phir Youn Last Episode pehle) — title ke episode number se list
  sahi tartib (EP1, EP2…) mein sort hoti hai.
- Player ke neeche "🍿 Episodes (N)" list: thumbnail, title,
  Episode number, Now Playing gold highlight. Row tap = wohi
  episode upar 1 tap play (embed ya crop watch page).
- Country-block episode skip ho kar agli available chalegi.
- RSS na mile to official playlist embed se pehli episode chalegi,
  error screen nahi. More episodes button official playlist kholta hai.

## Home + search
- Home par 🍿 Web Series banner + section (South Movies ke baad),
  quick row mein Web Series button, Categories mein alag page.
- Search: web / series / season / episode likhne par series aati hain;
  naam se bhi (aspirants, aagay barho waghera).
- Support chat mein web series ka jawab add.

## Verify
- channels.json APK ke andar: 139 channels, 14 Web Series (6 PK + 8 IN),
  sab ke playlist IDs, 135 logos APK mein (series ke 14 poster shamil).
- classes.dex mein "Web Series", "First episode starting", v2.3.0.
- aapt2 badging versionCode 23 / 2.3.0, apksigner verify OK.
- Imaandar note: server verify phone play ka saboot nahi; asal
  saboot phone test hai (RSS kabhi 503 rate-limit deta hai, app
  retry + playlist embed fallback rakhta hai).

Phone test: Home Web Series section, Aagay Barho + Aspirants 1 tap
(pehli episode + neeche list), Cheaters list EP1 se shuru ho,
search "web series".
