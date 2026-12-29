# Pro TV Live v0.9.0 — Professional Design (28 Dec 2026)

User screenshots ke maslay: handwritten jaisa font, bottom tabs Categories/Favorites do lines mein tootna, design professional nahi, buttons aur real pics ki demand.

## Kia change hua
1. **Saaf bara font app ke andar bundle** — Noto Sans regular/bold (subset, ~100 KB) theme fontFamily mein lagaya. Ab phone ka handwritten/system font app par nahi lagega; har phone par aik jaisa saaf font. Urdu/Hindi script system script font se fallback hogi. Headings 20sp, body 15sp, channel naam 14sp bold.
2. **Bottom tabs icons + aik line** — 🏠 Home, 📺 Categories, 🏆 Sports, ❤️ Favorites, ☰ More. Icon upar, label neeche 11sp bold, maxLines=1, selected tab gold pill mein dark text. Categories/Favorites ab nahi tootenge.
3. **Channel tiles grid + real pics** — lambi list khatam. 3-column grid tiles: bari asal official channel pic/logo (88/115 channels ke verified avatar), naam, LIVE red badge pic par, favorite dil pic ke corner par, kind + mulk neeche. Jin 27 ka avatar nahi, gold gradient par initials.
4. **Home banner cards** — Live News Now banner (asal news channel pic + gold Watch Live button), Videos/Songs banner, Movies banner, Sports tab banner. Pic par dark overlay, title/subtitle/button.
5. **Buttons add** — Home quick action buttons: Live News, Movies, Sports, Cartoon, Songs, Drama (icon + label cards, aik tap). Header mein Support 💬 aur Share ↗ round buttons. Section headers par "See all ›" buttons. Favorites khali ho to bara ♡ + Browse Channels gold button. More mein Support gold button, Share/Rate side-by-side buttons.
6. **Categories grid** — 2-column cards, har category ka icon (📰🎬🏏🧸🍳🦁…), live count red badge, channel count.
7. **Search pill** — gol search bar 🔍 ke sath, 56dp.
8. **Player/Songs/Support polish** — gol baray buttons (Favorite/Share/Retry/Official gold), bara bold title, related channel chips, wahi saaf font theme se.
9. Gradient background, card borders, zyada spacing — Tamasha-style saaf look, apne deep blue + gold rangon mein.

## Verify
- APK 1.7 MB, version 0.9.0 code 9, sign verify OK, purani v0.8.0 par update install hoga (wahi permanent key).
- APK ke andar: 115 channels, 88 official avatars, bundled fonts confirm.
- Phone test baqi hai: font saaf aaya ya nahi, tabs aik line, grid tiles par asal pics, banner, quick buttons.

## Imaandar notes
- Banner/tile pics official channel avatars hain jo internet se load hoti hain; slow internet par pehle gold initials dikhenge, pic aate hi lag jayegi.
- 27 guide/social entries ka official avatar verified nahi, un par initials rahenge — andazay se kisi ka logo nahi lagaya, social cards par original logos bilkul nahi (trademark).
- Publish nahi kiya. AdMob/remote config waisay hi pending (IDs/hosting user se).
