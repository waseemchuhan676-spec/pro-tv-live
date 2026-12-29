# Review v2.0.0 — Country-Block Skip + Duplicate Fix + Back Button
Date: 28 Dec 2026 (raat) | Status: test APK, publish nahi kiya
APK 3.0 MB, version 2.0.0 code 20, sign OK (permanent key), v1.9.0 par update install.
SHA-256 41c371eb8f93a78b5df02826fdfce7fc0e166e1a606d3214c915a700dfa7c880
Direct link: upload approval decline ho gayi, link nahi bana. APK local hai:
pro-tv-live-v2.0.0-test.apk

## 1. Country-block videos (Sony SAB screenshot)
- Masla: kuch Indian drama videos Pakistan mein country-block hain.
  Embed bhi fail, official page par bhi "The uploader has not made
  this video available in your country" — error screen par ruk jata tha.
- Fix: crop JS official page ke player area ka text parhta hai.
  Country-unavailable mile aur video chal na raha ho to native ko
  onVideoUnavailable bhejta hai.
- Drama Pakistan / Drama India / Sports Highlights par: woh video
  blocked yaad ho jati hai (phone par save, dobara list mein nahi
  aayegi), list se hat jati hai, aur agli available episode khud
  play ho jati hai. Status mein saaf likha aata hai ke video country
  mein available nahi thi, skip kar di.
- List abhi load na hui ho to pending skip: list aate hi agli
  available chalti hai. Koi available na bache to saaf message:
  videos is country mein available nahi, doosra channel try karein.
- Embed error par pehle official page hi try hota hai (Har Pal Geo /
  Colors wahan chalte hain) — skip sirf tab jab official page bhi
  country-unavailable bole. Chalti video kabhi skip nahi hoti.
- Latest-video resolve bhi blocked videos skip karta hai.
- Baqi categories (movies waghera) aur Videos/Songs par saaf country
  message aata hai, error screen par nahi rukta.

## 2. Duplicate list fix
- Screenshot mein aik hi episode title do dafa tha. Ab dedupe video
  id ke sath normalized title par bhi hai — sab se nayi wali rehti
  hai, duplicate hat jata hai. Cache aur RSS dono par lagta hai.

## 3. Top back button professional arrow
- Masla: "IJ BACK" — bundled font mein ← glyph nahi tha.
- Fix: naya BackArrowView — gol glass button (44dp), gold bareek
  kinara, Canvas se draw kiya hua safed professional arrow, dabane
  par gehra rang. "BACK" text khatam, sirf arrow.
- Sab jagah: Player, Videos/Songs, Support Chat, category page.

## Verify
- Build manual script, sign verify OK, badging versionCode 20 /
  versionName 2.0.0. Dex mein onVideoUnavailable, blocked_ cache,
  BackArrowView confirm. APK mein 111 logos.
- Dedupe simulation: screenshot walay 3 titles -> 2.
- Imaandar note: asal saboot phone test hai — Sony SAB khol kar
  dekhein, country-block episode skip ho kar agli available chalni
  chahiye, list mein duplicate nahi hona chahiye, aur top par gol
  arrow button dikhna chahiye.
