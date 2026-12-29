# Pro TV Live v1.1.0 — Original Channel Logos (28 Dec 2026)

User order: jin channels par initials (AF, GF, HT waghera) hain un ke original
official logos lagao, baqi 115 bhi check karo.

## Asal masla
ARY Films / Geo Films / Farid Nawaz ke logo links pehle se thay, lekin phone par
net se load fail ho raha tha, is liye initials dikh rahe thay. Sirf link dalna
kaafi nahi tha.

## Kia kiya
1. **111/111 asal channels ke official logos APK ke andar bundle** kar diye
   (assets/logos/<id>.jpg, fetch_logos.py). Ab logo baghair internet bhi dikhega,
   initials sirf tab jab bundled + network dono fail hon.
   - 88 official YouTube channel avatars
   - 23 guide/missing channels ke official site icon / og:image / official YT avatar:
     WAVES, Amazon MX Player (Prime Video icon), ZEE5, PTV Sports, Tamasha, Tapmad,
     Myco, DD Sports (Prasar Bharati parent logo), BCCI, ARY Qtv, Madani, Noor TV,
     explore.org, Monterey Bay, Smithsonian Zoo, Khan Academy Kids, PBS KIDS,
     NESCAFE Basement, Euronews Travel, HUM Telefilms, Pinkfong, Internet Archive, Plex
   - Videos/Songs + 3 Social cards ke apne icons waisay hi (channel nahi,
     original trademark logo nahi lagana — pehle ka faisla)
2. **Tile image**: logo poora dikhta hai (crop nahi), peeche usi logo ka blurred
   background. Chhote source (PTV 48px, Smithsonian 32px) upscale kiye, halka blur hai.
3. **Ghalat handles theek**: HUM Telefilms @humtelefilms (404) → @HUMTVTelefilms,
   Euronews Travel → @euronewstravel, NESCAFE Basement → official channel ID URL.
   Teeno ke yt ID + avatar bhi add, embed ab chalega. channels.json version 8,
   avatar field 111/115 (sirf Videos/Social khali), yt ID 91.
4. Logo sources ki list: logo-sources.json. Contact sheet se khud dekh kar verify kiya.

## Imaandar notes
- **Green Entertainment**: official YouTube channel Dec 2026 mein deleted/off-air
  report hua (@GreenEntertainmentTV 404). Logo official domain icon lagaya hai;
  channel ka link abhi waisa hi hai, episodes shayad na chalein — ye alag faisla hai
  (channel rakhein, note likhein ya hata dein).
- Amazon MX Player par Prime Video ka icon aata hai (MX Player ab Amazon/Prime ke
  andar hai, official domain icon yahi deta hai).
- DD Sports ka apna alag official logo source nahi mila, parent Prasar Bharati ka
  official logo lagaya hai.
- Phone test baqi hai: Movies grid mein ARY Films/Geo Films/HUM Telefilms ke asal
  logo, internet band kar ke bhi logo dikhna check karein.

## Verify
- APK 3.0 MB (logos ki wajah se 1.7 → 3.0 MB), version 1.1.0 code 11, sign verify OK,
  v1.0.0 par update install hoga. SHA-256
  42199b8eed8be1d990903f9637914292e2c2c0c903742fc0c97ad719bd3bea76.
- APK ke andar 111 logo files + 115 channels (list v8) confirm.
- Direct link (30 Dec 2026 tak): https://muse.ai/files/1344802038720112/1456690199787272/ft0ip9oxu1734q8mbc1u13o0/pro-tv-live-v1.1.0-test.apk
- Publish nahi kiya.
