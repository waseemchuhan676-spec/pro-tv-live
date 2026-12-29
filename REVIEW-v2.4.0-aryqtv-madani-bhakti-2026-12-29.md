# Pro TV Live v2.4.0 — ARY Qtv crop + Madani live fallback + 152-4 fallback (29 Dec 2026)

Publish nahi kiya. Test APK: pro-tv-live-v2.4.0-test.apk
3,589,631 bytes, version 2.4.0 code 24, same permanent key sign,
v2.3.0 par update install hoga. Channels 139 hi hain, IDs nahi badle.

## 1. ARY Qtv (user screenshot)
Masla: official site khulta tha — upar brown header, beech mein
bari khali cream jagah, video chota sa neeche, status "Loading
official page…" par ruka hua.
Wajah: ARY Qtv akela LIVE channel hai jo YouTube embed nahi,
is liye video-only crop us par lagta hi nahi tha.
Fix (naya OfficialVideoCrop.kt): official page ka asal player
(video / player iframe) dhoond kar top par full-width 16:9 pin,
header/nav/footer aur baqi page hide, khali jagah khatam.
Autoplay sirf shuru mein (video play, warna wazeh play-button
click, zyada se zyada 3 dafa); user pause kare to code khud
play nahi karta. Status ab "Live from the official source…".
Stream official site se hi aati hai, sirf presentation crop hai.

## 2. Madani Channel (site down 522)
Madani ab GUIDE/site ki jagah LIVE hai: official YouTube live
@madanichannelurdulive (24/7, Dawat-e-Islami), channel ID
UCuUocUAnPTUkwGtC8GuNKow. 1 tap par live video resolve + embed
autoplay; embed na chale to official live page crop mein.
madanichannel.tv ab khulta hi nahi, 522 screen aayegi hi nahi.
Extra safety: kisi channel ka official page 5xx/error de aur
official YouTube mojood ho to error screen ki jagah official
YouTube live khud khul jata hai.

## 3. T-Series Bhakti error 152-4 (sab VIDEOS channels)
Masla: 152-4 embed error kabhi onError event bhejta hi nahi
(ya listening register honay se pehle aa jata hai), is liye
purana fallback chalta hi nahi tha aur error screen ruk jati thi.
Fix sab VIDEOS + LIVE embed channels par:
- Wrapper ab listening bar bar bhejta hai aur player state
  (playing/buffering) native ko report karta hai.
- Watchdog: 7 second mein playing signal na mile to official
  watch page crop mein khud khul jata hai (sirf video, header/
  comments nahi), autoplay attempt ke sath. Buffering ho to
  2 dafa 5 second aur intezar (slow net par galat fallback nahi).
- Embed error event aaye to foran wahi fallback; playlist embed
  (currentVid na ho) par bhi error screen nahi, official page.

## Verify
APK andar channels.json confirm: ARY Qtv LIVE official site,
Madani LIVE official YouTube live + ID, T-Series Bhakti VIDEOS.
Dex mein crop + embed-state watchdog strings confirm. Sign OK.
Server/code verify ko phone play nahi kaha gaya — asal saboot
phone test hai: ARY Qtv full-width top video, Madani live play,
T-Series Bhakti par error screen ki jagah video crop mein.
