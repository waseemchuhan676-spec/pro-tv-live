# Pro TV Live v2.2.0 — South (Madrasi) movies in Hindi (29 Dec 2026)

Test APK, publish nahi kiya.
APK: pro-tv-live-v2.2.0-test.apk — 3,269,219 bytes, version 2.2.0 code 22,
sign verify OK (wahi permanent key, v2.1.0 par update install).
SHA-256 c5eac5cedbc4d617389a1e0c9cee2e962e7cd036388b87cda5d67c241875b559
Direct link: upload service restart ki wajah se outcome unknown raha,
dobara try nahi kiya — card dobara banay to link ban jayega.

## Naye channels (10, IDs 116–125 append — purane IDs/favorites mehfooz)
Sab official YouTube channels, canonical channel ID + official avatar
verify, logos APK ke andar bundle (contact sheet se dekh kar verify):
- RKD Studios (@rkddigital), RKD South (@rkdsouthcinema),
  RKD Movies (@rkdmovies536)
- Goldmines Cineplex, Goldmines Housefull
- ADMD South Flix, Action Digiplex (@ActionMoviesDigiplex)
- Wamindia Movies, Pen Multiplex, B4U Kadak
Goldmines + Aditya Movies pehle se thay; ab kul 12 South Indian
Hindi-dubbed movie channels, kul channels 115 → 125, Movies 16 → 26.

## Home + search
- Home par naya section "🎬 South Movies in Hindi (12)" Movies grid
  ke baad, See all Movies category kholta hai.
- Search synonyms: madrasi / south / tamil / telugu / dubbed likhne
  par ye channels aate hain.

## 1-tap play
VIDEOS wala wahi rasta: tap → official RSS se latest asal film
(shorts/teaser/trailer skip) + oEmbed embed verify → autoplay,
dusra tap nahi. Embed band ho to official watch page crop mode mein
(sirf video), error screen nahi.
Verify note: channel IDs canonical verify hue; RKD Movies ka latest
film RSS + oEmbed 200 server par confirm hua. Baqi channels par RSS
endpoint ne server ko 503 (rate-limit) diya, is liye un ka latest-film
check phone test par hai — server verify ko phone play nahi kaha gaya.

## Tile naam clip fix (screenshot)
Goldmines Bollywood / Shemaroo Movies / Ultra Movie Parlour ke naam
dusri line mein kat rahe thay. Tile height 192→206dp, naam box
40→54dp, font 14→13.5sp — 2-line naam poora dikhna chahiye.

## Verify
- channels.json APK ke andar: 125 channels, 121 logos, 12 South.
- classes.dex mein "South Movies in Hindi", madrasi synonym, v2.2.0.
- aapt2 badging versionCode 22 / 2.2.0, apksigner verify OK.

Phone test: Home South section, RKD Studios + Goldmines Cineplex
1 tap, search "madrasi", tile par lambay naam poore.
