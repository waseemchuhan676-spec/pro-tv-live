# Pro TV Live v1.6.0 — PK Drama/Movies + Indian channels 1-tap test (28 Dec 2026)

Screenshot channels (ARY/Geo Films, HUM Telefilms, Farid Nawaz, Internet
Archive, Plex, HUM TV, ARY Digital, Har Pal Geo) + tamam Pakistani drama/
movies aur tamam Indian channels test hue. Detail:
PK-DRAMA-MOVIES-INDIA-AUDIT-2026-12-28.txt, EPISODE-AUDIT-v1.6-2026-12-28.txt

## Test result (53 entries, server verify)
- Indian LIVE news 13/13: asal live video ID resolve, isLive true, oEmbed 200
- VIDEOS 34/35: official RSS se latest asal episode/film chuna, oEmbed 200
  (PK drama 7, PK movies 4, India drama 5, India movies 10, music/kids/
  religious/cooking 8)
- GUIDE 4/5 page 200 (WAVES, MX Player, DD Sports, BCCI)
- Fail: Green Entertainment 404 (channel deleted report, rakhein/hataein
  user faisla pending), ZEE5 Free 403 bot-block (phone par check hoga)

## Fix
- VIDEOS: playlist embed ki jagah 1 tap par official RSS se latest asal
  episode/film resolve, shorts/teaser/trailer/promo/recap/preview skip,
  oEmbed embed-allowed verify, phir autoplay embed (dusra tap nahi).
  Fail ho to playlist embed, phir official page app ke andar.
- "More episodes (official list)" button player mein.
- Internet Archive seedha feature films page par.
- Tile naam clip fix: tile height 168->192dp, pic 86->80, naam 2 line
  fixed height — HUM Telefilms/Farid Nawaz/Har Pal Geo poora dikhega,
  subtitle clip nahi hoga.

## Verify
APK 3.0 MB, version 1.6.0 code 16, sign OK, v1.5.0 par update install.
111 logos + 115 channels APK andar confirm.
SHA-256 79b15637a90edd653040df8e51ded514a2f9384e9f693066ff2cc495b2fe849b
Imaandar note: server verify hai, phone autoplay asal saboot phone test hai.
Phone test: ARY Films, HUM TV, Aaj Tak, Goldmines 1 tap; tile naam check.
