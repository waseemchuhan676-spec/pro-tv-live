# Pro TV Live v0.5.0 — UX Fixes Review (28 Dec 2026)
Publish nahi kiya. Test APK: pro-tv-live-v0.5.0-test.apk (1.6 MB, versionCode 5, sign verify OK, purani app par update install hoga)
Direct link (30 Dec 2026 tak): https://muse.ai/files/1344802038720112/1208043545502190/tp1emcwwxgzb9lljmatwwq9y/pro-tv-live-v0.5.0-test.apk
SHA-256: 73a6e7483ff19ca4c790209d0923202521d928578557c9ea37cfc3c4d9a68e1e

## Kia theek hua (UX report ki kamiyan)
1. **1-tap play** — 88/111 channels ke official YouTube channel IDs verify kar ke (canonical/externalId se, har ID unique) embed lagaya: LIVE = official live_stream embed autoplay, VIDEOS = official uploads playlist embed autoplay. Channel tap = seedha video. 4 YouTube channels (Green Entertainment, NESCAFE Basement, Euronews Travel, HUM Telefilms) ka ID verify nahi hua, woh pehle ki tarah official page kholte hain. Guide channels official app/site par hi. Note: kuch channels embed band rakh sakte hain, tab official app button neeche hai. Phone test lazmi.
2. **Roman Urdu search** — synonyms: khabrain/khabar→news (32 hits, pehle 0), bachay→kids/cartoon (10), film→movies (16), match/cricket→sports (9, pehle 1-2), khana→cooking, ganay→music, safar→travel, janwar→wildlife, parhai→education, mazhabi→religious waghera. Search hint bhi Roman Urdu examples.
3. **Developer notes safai** — AdMob placeholder box Home/Categories se hataya, More se list version/server/earning notes hataye, update check background mein khud hota hai. Share text se test version hataya.
4. **Reminder permission fix** — permission deny ho to reminder set nahi hota aur saaf message aata hai ke ijazat nahi mili; grant ho tab hi schedule + "lag gaya". Pehle deny par bhi jhoota toast aata tha.
5. **Home logo/text** — 88 channels par asal official channel logo (avatar), na mile to 2-harf initials. Header mein app logo. Home chhota: Live 8, Movies 4, Drama 4+4, Recent 4, Favorites 6 (pehle 33+ rows). Text bara: note 12→14sp, naam 17sp, chips 44dp, match buttons 44dp, tabs 13sp/58dp. Favorite/back par labels (accessibility).
6. **Player related/share** — player mein Favorite toggle, Share button, usi category ke related channels ki strip. Back seedha channel list par, YouTube history mein nahi ghoomta. Back button par label.
7. **Extra UX** — filters tab badalne par yaad rehte hain, Recent/Favorites par bhi filter lagta hai, offline warning har tab par, first-run dialogs par Skip (default Urdu+Pakistan / Both).

## Verify
- Build manual toolchain se, sign verify OK, APK ke andar channels.json v5, 111 channels, 88 yt IDs, 88 avatars confirm.
- Search synonym hits code-data simulation se check kiye (upar numbers).
- Phone test abhi nahi hua: Geo/Aaj Tak 1-tap live, Goldmines film, khabrain search, reminder permission deny/grant, logo loading, related strip check karein. Embed kahin band mile to channel naam bata dein, usay official-page par wapis kar dein ge.

## Baqi (is version mein nahi)
Live score, data saver/sirf awaz, kids simple mode, channel number, sports app deep-link, AdMob asal IDs, remote config hosting, Step 7 TV/PC/premium — alag approval par.
