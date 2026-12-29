# Pro TV Live v2.6.0 — Latest Movies (29 Dec 2026)

Test APK hai, publish nahi kiya. Aik hi APK mobile + LED TV.

## Kya add hua
- Home quick row mein **🆕 Latest Movies** button (Live Match ke baad).
- Home par **🆕 Latest Movies section**: poster cards horizontal scroll,
  thumbnail + film title + channel naam + time ("2 hours ago").
  Neeche gold "See all latest movies" button.
- Alag **Latest Movies page**: sab films vertical list, back arrow se Home.
- Data: sab 24 official Movies channels (South Hindi-dubbed, Bollywood,
  Pakistani) ke official YouTube RSS feeds se nayi asal full films.
  Scenes, songs, trailers, teasers, shorts, clips filter out — sirf
  "full movie / hindi dubbed / telefilm / movie / film" title walay.
  Sab se nayi pehle, aik channel se zyada se zyada 2, kul 36 tak.
- Card tap = **wahi film** 1 tap play (channel ki latest nahi):
  embed autoplay, embed band ho to official watch page crop mode.
- Cache: memory + phone par 30 minute fresh; offline par purani list.
  Load na ho to saaf message + Retry, error screen nahi.
- Search mein "latest" / "nayi" likhne par movie channels aate hain.
  Support chat ka movies jawab bhi update.

## Server verify (29 Dec, phone play ka dawa nahi)
- 24 movie channels ke RSS live check: selection simulate karne par
  36 films, 20 channels se. Sab se nayi us waqt HUM Telefilms aur
  Shemaroo ki films theen (usi din ki).
- Kuch channels (masalan Aditya, Pen Multiplex) ke latest 15 mein sirf
  scenes/shorts thay, woh list mein nahi aaye — ye filter ka sahi natija hai.
- APK 3,708,568 bytes, version 2.6.0 code 26, wohi permanent sign key,
  v2.5.0 par update install hoga, favorites mehfooz. Channels 139.
- Gradle daemon memory par gira, manual build route use hua (kotlinc+d8).

## Imaandar notes
- Asal saboot phone test hai: Home section load, poster tap par wahi
  film, Latest Movies page list.
- Country-block film official page par bhi band ho to saaf message
  aayega; woh film dobara list mein nahi aayegi (blocked yaad rehta hai).
- "Latest" ka matlab official channels par sab se nayi upload hui free
  full films hain, nayi cinema releases free nahi hotin.
- Source repo staging mein sync hai, push nahi kiya.

Phone test: Home 🆕 Latest Movies section, koi poster tap, button se
poori list, search "latest".
