# Pro TV Live v0.8.0 — Support AI FAQ Chatbot (28 Dec 2026)

User order: AI chat bot add karo jo app support mein logo ko reply de. Pehle simple FAQ chatbot best hai — paisa nahi lagega, ghalat jawab nahi dega. Baad mein asal AI lag sakta hai.

## Kya banaya
- More tab mein sab se upar **💬 Support Chat** button (Urdu/Hindi/English labels).
- Chat screen: greeting, aam sawalon ke quick buttons (aik tap par jawab), neeche likhne ki jagah + Send, chat history phone par save (60 messages), Clear chat button, Back.
- Bot ka dimagh phone ke andar hai (`SupportBot.kt`) — koi server, API key ya kharcha nahi, internet ke baghair bhi jawab deta hai.
- **Zuban pehchanta hai:** Urdu script, Hindi (Devanagari), Roman Urdu, English — jis zuban mein sawal, usi mein jawab.
- **Topics:** channel na chalna (internet/geo-block/official app button steps), login (guest, password kabhi nahi), match/sports/reminder (PKT+IST, permission), ads (sirf Home/list, player par kabhi nahi, abhi chalu nahi), paid channels/Discovery/premium (free nahi, guide, chhupa charge nahi), ganay/video search, social cards login, favorites/recent, zuban/mulk/filters, internet/offline/data, movies/cartoon/drama/news categories, TV/PC (agla step), download/background (nahi hai), channel list update, privacy, insan/contact, salam/shukriya.
- **Na samjhe to** saaf maazrat + topics ki list usi zuban mein — jhoota jawab kabhi nahi.

## Verify
- Bot logic alag se test ki: 9 sawal (Roman Urdu, Urdu script, Hindi, English, na-samajh wala) — sab sahi topic aur sahi zuban mein jawab. Hindi test mein aik bug mila (Devanagari vowel marks) aur theek kiya.
- v0.8.0, versionCode 8, APK 1.6 MB, sign verify OK (wahi permanent key, v0.7.0 par update install hoga).
- APK ke andar SupportActivity/SupportBot confirm, 115 channels waisay hi, 0 khali link.
- Phone test baqi hai: More se Support Chat kholna, quick button, Roman Urdu sawal, Urdu sawal, na-samajh wala sawal, Clear chat.

## Imaandar note
- Ye FAQ chatbot hai, asal AI (LLM) nahi: sirf sikhaye hue topics par jawab deta hai, is liye ghalat waada nahi karta. Asal AI baad mein server/API ke sath lag sakta hai, us par kharcha aur ghalat jawab ka risk hoga.
- User ke sawal kahin bheje nahi jate, chat sirf phone par rehti hai. Is liye team ko sawal khud nahi pohanchta — woh hissa baad mein contact/email ke sath jurega.

Publish nahi kiya.
