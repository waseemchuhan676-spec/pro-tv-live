# Pro TV Live v2.8.0 — Cartoons + Kids Learning (29 Dec 2026)
Test APK, publish nahi kiya. Version 2.8.0 code 28, wohi permanent sign key,
v2.7.0 par update install, favorites mehfooz (purane IDs 1-139 nahi badle).

## 12 naye official channels (IDs 140-151, kul 139 -> 151)
Cartoons (Kids / Cartoons, ab 16):
- WowKidz (Motu Patlu) @wowkidzofficialtv
- Green Gold TV (Chhota Bheem) @greengoldtv
- PowerKids TV (Mowgli) @powerkidstv
- Sonic Gang (Shiva) @Sonic-Gang (Nick/Sonic India official)
- Sony YAY! @sonyyay (Honey Bunny, Kicko)
- Kids Madani Channel @kidsmadanichannel (Pakistani, Ghulam Rasool)
- Urdu Fairy Tales @urdufairytales

Kids Learning (nayi category, 5):
- Pakkay Dost @pakkaydost (Urdu learning, Bilal Maqsood puppet show)
- A4Alif School @a4alif-school (Urdu alphabet/rhymes)
- British Council LearnEnglish Kids @BritishCouncilLEKids
- English Singsing @EnglishSingsing
- Super Simple Songs @SuperSimpleSongs

Har channel ka canonical ID + official avatar 29 Dec 2026 verify kiya,
logos APK ke andar bundle (contact sheet se dekh kar verify), internet ke
baghair bhi dikhein ge. Re-upload channels add nahi kiye.

## Home / search / 1-tap
- Home par banner + "🧸 Cartoons (7)" section aur
  "📚 Kids Learning — English / Urdu (5)" section.
- Quick row mein Kids Learning button; Categories mein Kids Learning page.
- Search synonyms: mowgli, bheem, motu, patlu, shiva, honey,
  urdu/english seekho, alphabet, phonics, abc, bachay, cartoon.
- 1-tap: tap par official RSS se latest episode resolve + oEmbed verify
  ho kar autoplay; embed band ho to official watch page crop mode mein.
- Support chat mein cartoons/learning ka jawab add.

## Verify (server, phone play ka dawa nahi)
- 12/12 channels RSS 15 entries + latest video oEmbed 200.
- APK 3,893,680 bytes (3.8 MB), sign verify OK, badging 2.8.0/28.
- APK andar channels.json version 11, 151 channels, logos 140-151 maujood.
- Source repo staging mein sync, push nahi kiya.

## Imaandar notes
- Sonic Gang (Shiva) aur Sony YAY India channels hain: Pakistan geo-block
  ya made-for-kids embed band phone test par hi confirm hoga; crop
  fallback maujood hai, error screen nahi aani chahiye.
- Urdu Fairy Tales ka latest RSS item live-time type tha; app ka
  latest-video logic phir bhi wahi uthayega, phone par check karein.

Phone test: Home Cartoons section, Motu Patlu + Bheem + Mowgli 1 tap,
Shiva/Sony YAY block check, Pakkay Dost, search "mowgli" / "urdu seekho".
