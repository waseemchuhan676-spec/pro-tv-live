# Pro TV Live — Cartoons + English/Urdu Learning Research (29 Dec 2026)
Research only, implement nahi kiya. User ask: Mowgli, Bheem, Shiva, Motu Patlu, Pakistani cartoons, English/Urdu learning videos/channels.

## Current state (channels.json, 139 total)
- Kids / Cartoons: 9 — PBS KIDS, Sesame Street, Numberblocks, Nat Geo Kids, Discovery Kids India, ChuChu TV, Infobells Hindi, Pinkfong, Cocomelon. Zyada tar rhymes/English, desi cartoon (Motu/Bheem/Mowgli/Shiva) aik bhi nahi, Pakistani kids aik bhi nahi.
- Education: 4 — Khan Academy, Khan Academy Kids, CrashCourse, TED-Ed. Urdu learning zero, kids English-learning dedicated zero.

## Desi cartoons — official channels mile
| Channel | Handle/ID | Content | Note |
|---|---|---|---|
| WowKidz | @wowkidzofficialtv, 41.4M subs | Motu Patlu, Vir Robot Boy, Kicko, Rudra | Cosmos-Maya official, roz naye episodes (23 Dec 2026 latest) |
| Green Gold TV | @greengoldtv, ~22M | Chhota Bheem, Super Bheem, Mighty Raju, Krishna Balram | Green Gold Animation official, roz episode |
| PowerKids TV | @powerkidstv, 50.9M | Mowgli/Jungle Book Hindi kahaniyan | PowerKids Entertainment, roz upload, Hindi mega episodes |
| Jungle Book Official | @thejunglebookofficial, 3.53M | Mowgli English episodes | PowerKids ka English channel |
| Shiva (Sonic/Nick India) | channel UC_nG9utuUtB_fxoMSx7j4sQ | Shiva Hindi episodes/shorts | Nick/Sonic official, JioHotstar push hai — Pakistan geo-block check lazmi |
| Sony YAY! | @sonyyay, ~6.6M | Honey Bunny, Kicko Super Speedo, Guru Bhole | Sony official, India channel — PK block check lazmi |

## Pakistani / Urdu kids
| Channel | Handle | Content | Note |
|---|---|---|---|
| Kids Madani Channel | @kidsmadanichannel, 3.57M | Ghulam Rasool, Kaneez Fatima, Quran learning, poems | Dawat-e-Islami official, 10,705 videos, active |
| Pakkay Dost | handle implement time verify | Bilal Maqsood Urdu puppet show, alphabet songs, diction | 92K subs, Season 4 Aug 2026, Urdu learning ka best Pakistani option |
| Urdu Fairy Tales | @urdufairytales, 3.8M | Urdu dubbed fairy tales/stories | Dub network, owner content lagta hai, embed check |
| A4Alif-School | @a4alif-school | Urdu rhymes, Alif Bey alphabet learning | Chota naya channel, Urdu alphabet focus |
| Sim Sim Hamara | youtube user/simsimhamaraofficial | Pakistani Sesame Street Urdu | 2011-12 ka show, band ho chuka, archive episodes — optional |
| Burka Avenger / Team Muhafiz / Quaid Se Baatein | dedicated active official channel NAHI mila | Pakistani animated series | Episodes Geo/ISPR par hain; re-upload channels add nahi karne, owner playlist verify ho to hi |

## English learning (kids)
- British Council LearnEnglish Kids — channel UC-qWJlvaPME3MWvrY-yjXeA, age 5-12, songs/stories/grammar, sab se trusted.
- English Singsing — dialogues, phonics, stories, repeat-after-me.
- Dream English Kids — ABC, numbers, colours songs.
- Super Simple Songs — preschool slow English songs.
- Alphablocks — BBC phonics, letter sounds.
Handles (BC ke ilawa) implement time canonical verify karne hain, guess nahi.

## Urdu learning
Pakkay Dost (upar) + A4Alif-School (alphabet/rhymes) + Kids Madani (Quran/poems) + Urdu Fairy Tales (stories sun kar Urdu). Dedicated Urdu-learning set isi se ban jata hai.

## Risks / imaandar notes
1. Indian kids channels (Shiva, Sony YAY) Pakistan mein geo-block ho sakte hain; WowKidz/Green Gold/PowerKids aam tor par worldwide hain lekin phone test hi saboot hai.
2. Made-for-kids videos par embed band ho sakta hai — app ka crop fallback maujood hai, phir bhi har channel 1-tap test lazmi.
3. Re-upload cartoon channels bohat hain (Mowgli/Bheem naam se) — sirf upar walay official hi add hon, warna copyright risk.
4. Burka Avenger type Pakistani series ka saaf official channel nahi, is liye woh Phase 1 mein nahi.

## Tajweez (Phase 1, 12 channels, 139 -> 151)
Desi cartoons 5: WowKidz, Green Gold, PowerKids, Shiva, Sony YAY
Pakistani/Urdu 4: Kids Madani, Pakkay Dost, Urdu Fairy Tales, A4Alif-School
English learning 3: British Council LearnEnglish Kids, English Singsing, Super Simple Songs
Structure: Kids/Cartoons category barqarar + Home par "Cartoons" aur "Kids Learning (English/Urdu)" sections; search synonyms: mowgli, bheem, motu, shiva, cartoon, urdu seekho, english seekho, bachay.
Har channel: official logo bundle, 1-tap latest episode, embed/country phone test.
