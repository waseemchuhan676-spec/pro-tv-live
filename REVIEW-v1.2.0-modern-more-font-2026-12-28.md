# Pro TV Live v1.2.0 — Modern More Page + Font Fix (28 Dec 2026)

User order: More page modern karo (screenshot). Font asal masla handwritten lag raha,
bundled font verify/fix, glass cards, stats labels, spacing.

## Font ka asal masla (verify kiya)
Bundled Noto Sans res/font mein tha aur theme mein bhi diya tha, lekin code har
jagah `Typeface.DEFAULT` / `DEFAULT_BOLD` zabardasti lagata tha (46 jagah).
Is se phone ka system font aa jata tha — user ke phone par handwritten theme
hai, is liye poori app handwritten lagti thi. Theme wala font kabhi apply hi
nahi hua. Upar se purana subset sirf 202 glyphs tha, bullet (•) bhi missing tha.

## Font fix
- Naya subset full Noto Sans se banaya (206 glyphs, bullet/—/…/› shamil),
  `assets/fonts/app_regular.ttf` + `app_bold.ttf` (33K/32K), res/font bhi update.
- Naya `AppFonts.kt`: font assets se load, har activity onCreate mein init.
- Tamam 46 `Typeface.DEFAULT*` → `AppFonts.regular/bold`.
- `AppFonts.applyTo(root)` har screen par + MainActivity har render ke baad,
  taake jin views par typeface nahi diya tha (body, search, subtitles) un par
  bhi bundled font lage, bold waisa hi rahe.
- Splash canvas text bhi bundled font. Support bubbles bhi.
- Ab phone theme jo bhi ho, app mein saaf Noto Sans hi chalega.
  Urdu/Hindi chatbot text system fallback se aayega (Nastaliq/Devanagari).

## More page modern
- **Glass cards**: halka transparent safed gradient + bareek safed kinara +
  halki elevation — profile header, stats, menu rows sab glass.
- **Profile**: glass header, neeche country chips (Pakistan · 38 / India · 41 /
  World · 36), selected chip gold, "Country: Pakistan" chhoti line.
- **Stats labels fix**: pehle card height fixed 92dp thi, handwritten font mein
  label neeche clip ho jata tha (screenshot mein labels gayab thay). Ab height
  auto, icon rang walay golay mein, value 23sp, label 11.5sp hamesha dikhega:
  Channels / Live Now / Favorites / Recent.
- **Section headings**: chhoti gold caps, letter-spacing ke sath
  (SUPPORT & SHARE / GUIDE & PRIVACY / SETTINGS).
- **Menu rows**: glass, zyada padding (14/13), chevron muted, spacing barabar.
- Version v1.2.0 profile pill + footer mein.

## Verify
- APK 3.0 MB, version 1.2.0 code 12, sign verify OK, v1.1.0 par update install hoga.
- APK ke andar assets/fonts dono files + 111 logos + channels confirm,
  dex mein AppFonts aur font paths confirm.
- SHA-256 464b0d582c667cdf404798083a127e285e720d6b3583df99f662f3e19cae473f
- Direct link (30 Dec 2026 tak): https://muse.ai/files/1344802038720112/1653549352752744/vkfdl1nrqexa2cdrikfuziha/pro-tv-live-v1.2.0-test.apk
- Publish nahi kiya. Phone test baqi: font saaf aana, More page glass cards,
  stats labels dikhna, country chips.
