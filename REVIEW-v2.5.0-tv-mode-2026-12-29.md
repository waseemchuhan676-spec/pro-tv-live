# Pro TV Live v2.5.0 — TV Mode (sab implement) — 29 Dec 2026

User order: "Sab implement kro" (TV UX test ki tamam improvements).
Publish nahi kiya — test APK hai. Aik hi APK mobile + LED TV.

## Kya implement hua
1. **Leanback launcher + TV banner:** Manifest mein LEANBACK_LAUNCHER category,
   `android:banner` (320x180 + xhdpi 640x360, asal gold/blue logo se bana),
   leanback/touchscreen uses-feature required=false. App ab Android TV /
   Google TV home screen par nazar aayegi, Settings se kholna nahi parega.
   `aapt2 dump badging` mein `leanback-launchable-activity` confirm.
2. **Focus highlight:** TV par har focusable tile/button/chip/tab par gold
   border + 1.06x scale + elevation (TvMode.apply, poori view tree,
   dynamic render ke baad bhi). Mobile par bilkul apply nahi hota.
3. **Landscape layout:** TV detect (UiModeManager TV / leanback feature) par
   side rail nav (bottom tabs ki jagah left 156dp rail), channel grid
   3 → 6 columns, categories 2 → 4 columns, tamam screens landscape lock.
4. **Bara text (10-foot UI):** TV par tamam text 1.32x (tile naam 13.5sp →
   ~18sp). Search box text waisa hi (typing ke liye).
5. **Overscan margin:** TV par root par 5% safe padding, purani LED par
   kinara nahi katega.
6. **Remote keys:**
   - Player: OK/Enter (jab button focused na ho) + media play/pause =
     play/pause toggle (official page video ya embed postMessage);
     CH+/CH- aur media next/prev = usi category ka agla/pichla channel.
     Controls mein remote hint line bhi hai.
   - Home: CH+/CH- = live channels zap; Search/Assist key = voice search.
   - Videos/Songs: OK/media play-pause, Search key = voice.
   - Splash: koi bhi remote key = skip.
   - Player video height TV par screen ke 60% tak capped, controls dikhte hain.
7. **Voice search:** Header mein 🎤 button (mobile par bhi), Videos/Songs aur
   Support Chat mein bhi mic button. System speech recognizer, koi extra
   permission nahi; device par na ho to saaf message. Search history chips
   (🕘 row) Home par — voice/channel-open wali searches save hoti hain,
   chip tap = wohi search dobara.

## Verify
- APK 3.6 MB (3,700,376 bytes), version 2.5.0 code 25, 139 channels,
  135 logos andar. Sign permanent key (cert SHA-256 0fb5ad32…, v2.4 wali
  hi) — v2.4.0 par update install hoga, favorites mehfooz.
- Build manual route se hua (Gradle daemon memory full honay par ruk raha
  tha); aapt2/kotlinc/d8/zipalign/apksigner sab verify OK.
- Source repo staging (pro-tv-live-repo) mein sync kar diya, push nahi kiya.

## Imaandar notes
- Asal saboot TV par test hai: home screen banner, remote focus, side rail,
  CH+/- zap, voice search (TV mic). Server/code verify ko TV play nahi kaha.
- Samsung/LG (non-Android) TV par APK nahi chalega — wahan PC version
  browser route hi hai (tv.html par likha hai).
- Embed player mein play/pause postMessage se hai; kuch official sources
  par OK dabana official player ke apne control par bhi ja sakta hai.
