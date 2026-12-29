# Pro TV Live v0.7.0 — Animated Splash (28 Dec 2026)

User order: splash add karo, video ho sirf pic na ho, logo style. HV Player ki tarha app khulte hi logo screen.

## Kya banaya
- Nayi `SplashActivity` launcher hai; app khulte hi pehle splash, phir Home (MainActivity).
- Sirf static pic nahi, code-drawn animation (~1.9 sec):
  1. Gold/blue logo zoom + bounce se aata hai, phir halki breathing harkat.
  2. Logo se gold broadcast rings/lehrain lagataar phailti hain.
  3. Logo par shine sweep (roshni ki patti) guzarta hai.
  4. "Pro TV Live" naam aur "Pakistan • India • Live TV" tagline fade/slide-in.
  5. Neeche gold loading line bharti hai.
  6. Deep blue gradient background, logo gold kinare ke sath gol clip (safed corners nahi).
- Tap karne se splash skip ho kar seedha Home. Back/home ke baad splash wapis nahi aata (finish).
- Asal video file nahi lagayi: animation code se hai, is liye APK size nahi barha aur har phone par smooth chalega. Dikhne mein video-style harkat hai.

## Verify
- v0.7.0, versionCode 7, APK 1.6 MB, sign verify OK (wahi permanent key, v0.6.0 par update install hoga).
- Manifest mein SplashActivity launcher confirm, classes.dex mein SplashActivity confirm.
- 115 channels waisay hi (111 + Videos/Songs + 3 Social), 0 khali link.
- Phone test baqi hai: splash animation, tap skip, phir Home.

Publish nahi kiya.
