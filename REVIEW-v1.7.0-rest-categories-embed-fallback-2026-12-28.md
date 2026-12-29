# Pro TV Live v1.7.0 — baqi categories + embed error fallback (28 Dec 2026)

Audit detail: REST-CATEGORIES-AUDIT-v1.7-2026-12-28.txt (57 entries)
- World News LIVE 5/5: asal live ID, isLive true, oEmbed 200
  (Al Jazeera, DW, France 24, TRT, NHK)
- Wildlife/Science LIVE 2/2 (WildEarth, NASA); VIDEOS 4/4; cams GUIDE 3/3 page 200
- Kids VIDEOS 8/8 latest asal video oEmbed 200 (shorts skip verify:
  Numberblocks, Discovery Kids, ChuChu); PBS KIDS guide 200
- Music 6/6 (Coke Studio coming-soon skip, Zee shorts skip)
- Religious: ARY Qtv live page 200, Bhakti videos 200, Noor 200,
  Madani 403 bot-block (dead sabit nahi, phone verify)
- Cooking 4/4, Travel 3/3, Education videos 3/3 + Khan Kids 200
- Sports Highlights videos 3/3 (PCB latest live match), BCCI 200;
  Sports Guide Tamasha/Tapmad/Myco/DD 200, PTV Sports 403 Cloudflare
  bot-block (phone verify)
- Social: Photos/Short Clips + Short Videos page 200, Friends Feed
  400 bot-block (phone verify; apna login un ka apna hai)
- Videos/Songs search page 200

## Fix
- VIDEOS sab channels (drama/movies/kids/music/cooking/travel/science/
  sports/religious/education): embed disabled/region error 152-4 /
  101 / 150 player se JS bridge par aata hai, foran official watch
  page (m.youtube.com/watch?v=ID&autoplay=1) app ke andar bari screen
  par khulta hai. Error screen par rukna nahi. Har Pal Geo, ARY Films,
  StarPlus wala case isi se cover hai. LIVE embed error par bhi yahi.
- Videos/Songs: search/chip 1 tap par pehla official result resolve +
  oEmbed verify + autoplay embed; embed error par official watch page
  in-app; "More results" button official list ke liye.
- Guide/official page (PTV, Madani, social) error par wahi page bar bar
  reload nahi; saaf message + gold official button. Guide page height
  62% -> 74% (cams/social/login asan).
- VIDEOS status "latest episode" -> "latest video"; More episodes
  sirf Drama/Movies, baqi "More videos". RSS candidate scan 6 -> 15.
- More page version label 1.5.0 stale tha, 1.7.0 kar diya.

## Verify
APK 3.0 MB, version 1.7.0 code 17, sign OK, v1.6.0 par update install.
SHA-256 d2825277dc154e8504709ee317618c92894f902eeae029762b47fdeffcf29508
Imaandar note: server verify hai; embed region error phone par hi
aata hai, is liye Har Pal Geo / ARY Films / StarPlus aur Videos/Songs
chip ka asal saboot phone test hai. Official watch page par autoplay
official page ki apni shart hai, na chale to wahan play tap hoga —
status mein saaf likha aata hai.
Phone test: Al Jazeera live, Cocomelon, Coke Studio, Food Fusion,
NASA, Har Pal Geo (error ki jagah watch page), Songs chip 1 tap.
