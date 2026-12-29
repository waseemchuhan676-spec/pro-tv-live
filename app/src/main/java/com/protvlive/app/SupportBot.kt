package com.protvlive.app

/**
 * Pro TV Live support chatbot — FAQ brain, phone ke andar hi chalta hai.
 * Koi server / API key / paisa nahi, is liye ghalat ya jhoota jawab nahi deta:
 * sirf wohi jawab jo app ke asal features se match karte hain.
 * Zuban pehchanta hai: Urdu script, Hindi (Devanagari), Roman Urdu, English —
 * jis zuban mein sawal, usi mein jawab. Na samjhe to saaf message + topics.
 */
object SupportBot {

    enum class Lang { URDU, HINDI, ROMAN, ENGLISH }

    private val romanWords = setOf(
        "kaisy", "kaise", "kese", "kia", "kya", "nahi", "nhi", "hai", "hain", "ho", "mera", "meri",
        "mujhe", "mujhy", "channel", "chal", "chalta", "chalega", "kyun", "kyon", "kab", "kahan",
        "kaha", "batao", "batain", "krna", "karna", "karo", "kro", "chahiye", "wala", "wali",
        "lagao", "laga", "aata", "aati", "raha", "rahi", "gaya", "dekhna", "dekh", "sunna",
        "ganay", "gana", "khabrain", "bachay", "muft", "paisa", "paisay", "masla", "theek",
        "shukriya", "salam", "assalam", "zuban", "mulk", "awaz", "band", "khulta", "khul",
        "lagega", "milega", "chalega", "wala", "hoga", "hogi", "sakta", "sakty", "sakte", "ap", "aap", "ye", "is", "main",
        "mein", "par", "sy", "se", "ko", "ka", "ki", "ke", "bhi", "aur", "ya", "to", "phir"
    )

    fun detect(text: String, appLang: String): Lang {
        val t = text.trim()
        if (t.any { it in '\u0600'..'\u06FF' }) return Lang.URDU
        if (t.any { it in '\u0900'..'\u097F' }) return Lang.HINDI
        val words = t.lowercase().split(Regex("[^a-z]+")).filter { it.isNotBlank() }
        val romanHits = words.count { it in romanWords }
        // "channel nahi chal raha" jaisay sawal Roman Urdu; saf English alag rahe
        if (romanHits >= 2 || (romanHits == 1 && words.size <= 3)) return Lang.ROMAN
        if (words.isEmpty()) return when (appLang) {
            "Hindi" -> Lang.HINDI; "English" -> Lang.ENGLISH; else -> Lang.URDU
        }
        return Lang.ENGLISH
    }

    private data class Topic(
        val keys: List<String>,
        val ur: String, val hi: String, val roman: String, val en: String
    ) {
        fun answer(l: Lang) = when (l) {
            Lang.URDU -> ur; Lang.HINDI -> hi; Lang.ROMAN -> roman; Lang.ENGLISH -> en
        }
    }

    private fun norm(text: String) = " " + text.lowercase()
        .replace(Regex("[^\\p{L}\\p{M}\\p{N} ]"), " ")
        .replace(Regex(" +"), " ").trim() + " "

    private val topics = listOf(
        Topic(
            listOf("salam", "assalam", "hello", "hi ", "hey", "namaste", "السلام", "سلام", "नमस्ते", "हेलो"),
            "وعلیکم السلام! میں Pro TV Live سپورٹ ہوں۔ چینل، لاگ اِن، میچ، اشتہار یا کسی بھی مسئلے پر سوال پوچھیں۔",
            "नमस्ते! मैं Pro TV Live सपोर्ट हूँ। चैनल, लॉगिन, मैच, विज्ञापन या किसी भी समस्या पर सवाल पूछें।",
            "Walaikum assalam! Main Pro TV Live support hoon. Channel, login, match, ads ya kisi bhi maslay par sawal poochain.",
            "Hello! I am Pro TV Live support. Ask me about channels, login, matches, ads or any problem."
        ),
        Topic(
            listOf("shukriya", "thanks", "thank", "شکریہ", "धन्यवाद", "shukria"),
            "خوش آمدید! اور کوئی سوال ہو تو پوچھیں۔",
            "स्वागत है! और कोई सवाल हो तो पूछें।",
            "Khush aamdeed! Aur koi sawal ho to poochain.",
            "You are welcome! Ask if you have another question."
        ),
        // Channel na chale — sab se aam sawal
        Topic(
            listOf("channel nahi chal", "nahi chal raha", "nahi chalta", "channel band", "video nahi",
                "play nahi", "not playing", "not working", "channel not", "black screen", "buffer",
                "loading", "ruk gaya", "atak", "چینل نہیں چل", "نہیں چل رہا", "चैनल नहीं चल", "नहीं चल रहा",
                "awaz nahi", "sound nahi", "آواز نہیں", "आवाज़ नहीं", "error", "masla", "problem", "issue"),
            "چینل نہ چلے تو یہ چیک کریں:\n1) انٹرنیٹ آن ہے؟ چینل آفیشل سورس سے چلتا ہے، انٹرنیٹ ضروری ہے۔\n2) واپس جا کر چینل دوبارہ دبائیں۔\n3) پلیئر میں نیچے \"آفیشل ایپ/سائٹ میں کھولیں\" بٹن دبائیں۔\n4) کچھ چینل ملک کی وجہ سے بند ہوتے ہیں (geo-block) یا ایمبیڈ بند رکھتے ہیں، وہ آفیشل ایپ میں چلیں گے۔\nپھر بھی نہ چلے تو چینل کا نام لکھ کر بھیجیں۔",
            "चैनल न चले तो यह जाँचें:\n1) इंटरनेट चालू है? चैनल आधिकारिक स्रोत से चलता है, इंटरनेट ज़रूरी है।\n2) वापस जाकर चैनल फिर दबाएँ।\n3) प्लेयर में नीचे \"आधिकारिक ऐप/साइट में खोलें\" बटन दबाएँ।\n4) कुछ चैनल देश की वजह से बंद होते हैं (geo-block) या एम्बेड बंद रखते हैं, वे आधिकारिक ऐप में चलेंगे।\nफिर भी न चले तो चैनल का नाम लिखकर भेजें।",
            "Channel na chale to ye check karain:\n1) Internet on hai? Channel official source se chalta hai, internet zaroori hai.\n2) Wapis ja kar channel dobara dabain.\n3) Player mein neeche \"Official app/site mein kholain\" button dabain.\n4) Kuch channel mulk ki wajah se band hotay hain (geo-block) ya embed band rakhte hain, woh official app mein chalein ge.\nPhir bhi na chale to channel ka naam likh kar bhejein.",
            "If a channel does not play, check:\n1) Is internet on? Channels play from official sources, so internet is needed.\n2) Go back and tap the channel again.\n3) Tap \"Open in official app/site\" below the player.\n4) Some channels are geo-blocked or disable embedding; those play in the official app.\nStill stuck? Send me the channel name."
        ),
        Topic(
            listOf("login", "log in", "sign in", "account", "password", "لاگ", "پاس ورڈ", "लॉगिन", "पासवर्ड",
                "guest", "register", "otp"),
            "Pro TV Live میں لاگ اِن بالکل نہیں ہے، مہمان (guest) کی طرح استعمال کریں۔ چینل دبائیں اور دیکھیں۔\nہاں، سوشل یا پیڈ آفیشل ایپ کھلے تو وہاں ان کا اپنا لاگ اِن لگ سکتا ہے، وہ ان کا اصول ہے۔ ہم آپ کا پاس ورڈ کبھی نہیں مانگتے۔",
            "Pro TV Live में लॉगिन बिल्कुल नहीं है, मेहमान (guest) की तरह इस्तेमाल करें। चैनल दबाएँ और देखें।\nहाँ, सोशल या पेड आधिकारिक ऐप खुले तो वहाँ उनका अपना लॉगिन लग सकता है, वह उनका नियम है। हम आपका पासवर्ड कभी नहीं माँगते।",
            "Pro TV Live mein login bilkul nahi hai, guest ki tarha use karain. Channel dabain aur dekhain.\nHa, social ya paid official app khule to wahan un ka apna login lag sakta hai, woh un ka rule hai. Hum aap ka password kabhi nahi mangte.",
            "Pro TV Live has no login at all — use it as a guest. Just tap a channel and watch.\nIf a social or paid official app opens, it may ask for its own login; that is their rule. We never ask for your password."
        ),
        Topic(
            listOf("match", "cricket", "sports", "khel", "psl", "ipl", "میچ", "کرکٹ", "खेल", "मैच", "क्रिकेट",
                "reminder", "yaad", "یاد", "याद", "notification", "اطلاع", "सूचना"),
            "میچ کی معلومات کھیل (Sports) ٹیب میں ہیں: آنے والے میچ، وقت PKT اور IST دونوں میں، کہاں چلے گا، اور مفت/پیڈ صاف لکھا ہے۔\nیاد دہانی کے لیے میچ پر 🔔 دبائیں، میچ سے پہلے اطلاع آئے گی۔ اطلاع کی اجازت مانگے تو Allow کریں، ورنہ یاد دہانی نہیں لگے گی۔\nپریمیم میچ مفت نہیں چلے گا، وہ آفیشل ایپ میں ملے گا۔",
            "मैच की जानकारी खेल (Sports) टैब में है: आने वाले मैच, समय PKT और IST दोनों में, कहाँ चलेगा, और मुफ़्त/पेड साफ़ लिखा है।\nयाद दिलाने के लिए मैच पर 🔔 दबाएँ, मैच से पहले सूचना आएगी। सूचना की अनुमति माँगे तो Allow करें, वरना याद दिलाना नहीं लगेगा।\nप्रीमियम मैच मुफ़्त नहीं चलेगा, वह आधिकारिक ऐप में मिलेगा।",
            "Match ki maloomat Sports tab mein hain: aanay walay match, time PKT aur IST dono mein, kahan chalega, aur Free/Paid saaf likha hai.\nReminder ke liye match par 🔔 dabain, match se pehle notification aayegi. Permission mangay to Allow karain, warna reminder nahi lagega.\nPremium match free nahi chalega, woh official app mein milega.",
            "Match info is in the Sports tab: upcoming matches, time in both PKT and IST, where to watch, with Free/Paid clearly marked.\nTap 🔔 on a match for a reminder before it starts. Allow notifications when asked, otherwise the reminder will not be set.\nPremium matches will not play free; they are on the official app."
        ),
        Topic(
            listOf("ads", "ad ", "advert", "ishtihar", "اشتہار", "विज्ञापन", "popup", "admob"),
            "اشتہار صرف Home/لسٹ پر آئے گا، حد کے اندر۔ پلیئر پر اشتہار کبھی نہیں، اور ہر کلک پر پاپ اپ بھی نہیں۔\nابھی اصل اشتہار چالو نہیں ہیں۔ چینل کے اندر آفیشل سورس کے اپنے اشتہار آ سکتے ہیں، وہ ان کے ہیں۔",
            "विज्ञापन सिर्फ़ Home/सूची पर आएगा, हद के अंदर। प्लेयर पर विज्ञापन कभी नहीं, और हर क्लिक पर पॉपअप भी नहीं।\nअभी असली विज्ञापन चालू नहीं हैं। चैनल के अंदर आधिकारिक स्रोत के अपने विज्ञापन आ सकते हैं, वे उनके हैं।",
            "Ads sirf Home/list par aayein ge, had ke andar. Player par ads kabhi nahi, aur har click par popup bhi nahi.\nAbhi asal ads chalu nahi hain. Channel ke andar official source ke apne ads aa sakte hain, woh un ke hain.",
            "Ads will only appear on Home/list screens, within limits. Never over the player, and no popup on every tap.\nReal ads are not switched on yet. Ads inside a channel belong to the official source."
        ),
        Topic(
            listOf("paid", "discovery", "premium", "subscription", "paisa", "price", "qeemat", "پیڈ", "قیمت",
                "पेड", "कीमत", "muft", "free", "مفت", "मुफ़्त", "charge", "پیسے", "पैसे"),
            "ایپ مفت ہے اور لاگ اِن بھی نہیں۔ پیڈ چینلز (Discovery، Animal Planet، Nat Geo Wild، پریمیم کھیل) مفت نہیں چلیں گے، ان کی گائیڈ کھیل/مزید میں ہے اور وہ اپنی سبسکرپشن سے آفیشل ایپ میں ملیں گے۔\nکوئی چھپا چارج نہیں ہے۔ ان کے آفیشل مفت کلپس جنگلی حیات کی قسم میں ہیں۔",
            "ऐप मुफ़्त है और लॉगिन भी नहीं। पेड चैनल (Discovery, Animal Planet, Nat Geo Wild, प्रीमियम खेल) मुफ़्त नहीं चलेंगे, उनकी गाइड खेल/और में है और वे अपनी सब्सक्रिप्शन से आधिकारिक ऐप में मिलेंगे।\nकोई छिपा चार्ज नहीं है। उनके आधिकारिक मुफ़्त क्लिप वन्यजीव श्रेणी में हैं।",
            "App free hai aur login bhi nahi. Paid channels (Discovery, Animal Planet, Nat Geo Wild, premium sports) free nahi chalein ge, un ki guide Sports/More mein hai aur woh apni subscription se official app mein milein ge.\nKoi chhupa charge nahi hai. Un ke official free clips Wildlife category mein hain.",
            "The app is free with no login. Paid channels (Discovery, Animal Planet, Nat Geo Wild, premium sports) will not play free — their guide is in Sports/More and they play in the official app with your own subscription.\nThere are no hidden charges. Their official free clips are in the Wildlife category."
        ),
        Topic(
            listOf("song", "songs", "gana", "ganay", "video search", "youtube", "گانے", "گانا", "गाने", "गाना",
                "search", "talash", "تلاش", "खोज", "dhoond"),
            "گانا یا ویڈیو تلاش کرنے کے لیے Home پر سنہرا \"ویڈیوز / گانے\" کارڈ دبائیں اور نام لکھیں، آفیشل نتائج ایپ کے اندر آئیں گے۔\nاوپر تلاش بار میں لکھیں تو سنہرا بٹن بھی آتا ہے، اس سے وہی لفظ ویڈیوز/گانوں میں تلاش ہو جاتا ہے۔ چینل تلاش میں Roman Urdu بھی چلتا ہے: khabrain، bachay، film، match۔",
            "गाना या वीडियो खोजने के लिए Home पर सुनहरा \"वीडियो / गाने\" कार्ड दबाएँ और नाम लिखें, आधिकारिक परिणाम ऐप के अंदर आएँगे।\nऊपर खोज बार में लिखें तो सुनहरा बटन भी आता है, उससे वही शब्द वीडियो/गानों में खोज हो जाता है। चैनल खोज में Roman Urdu भी चलता है: khabrain, bachay, film, match।",
            "Gana ya video search karne ke liye Home par gold \"Videos / Songs\" card dabain aur naam likhein, official results app ke andar aayein ge.\nUpar search bar mein likhein to gold button bhi aata hai, us se wohi lafz videos/ganon mein search ho jata hai. Channel search mein Roman Urdu bhi chalta hai: khabrain, bachay, film, match.",
            "To search a song or video, tap the gold \"Videos / Songs\" card on Home and type the name — official results open inside the app.\nTyping in the top search bar also shows a gold button that searches the same word in videos/songs. Channel search understands Roman Urdu too: khabrain, bachay, film, match."
        ),
        Topic(
            listOf("facebook", "instagram", "tiktok", "social", "insta", "سوشل", "सोशल"),
            "سوشل کارڈ Home اور اقسام میں ہیں: دوستوں کی فیڈ، تصاویر/شارٹ کلپس اور شارٹ ویڈیوز۔ دبانے پر آفیشل سائٹ ایپ کے اندر کھلتی ہے۔\nوہاں ان کا اپنا لاگ اِن لگ سکتا ہے۔ اگر اندر نہ کھلے تو پلیئر میں \"آفیشل ایپ/سائٹ میں کھولیں\" دبائیں، اصل ایپ کھل جائے گی۔",
            "सोशल कार्ड Home और श्रेणियों में हैं: दोस्तों की फ़ीड, तस्वीरें/शॉर्ट क्लिप और शॉर्ट वीडियो। दबाने पर आधिकारिक साइट ऐप के अंदर खुलती है।\nवहाँ उनका अपना लॉगिन लग सकता है। अगर अंदर न खुले तो प्लेयर में \"आधिकारिक ऐप/साइट में खोलें\" दबाएँ, असली ऐप खुल जाएगी।",
            "Social cards Home aur Categories mein hain: Friends Feed, Photos/Short Clips aur Short Videos. Dabanay par official site app ke andar khulti hai.\nWahan un ka apna login lag sakta hai. Agar andar na khule to player mein \"Official app/site mein kholain\" dabain, asal app khul jayegi.",
            "Social cards are on Home and in Categories: Friends Feed, Photos/Short Clips and Short Videos. Tapping opens the official site inside the app.\nTheir own login may be needed there. If it does not open inside, tap \"Open in official app/site\" in the player to open the real app."
        ),
        Topic(
            listOf("favorite", "favourite", "pasandeeda", "پسندیدہ", "पसंदीदा", "dil", "heart", "recent"),
            "پسندیدہ بنانے کے لیے کسی چینل پر ♡ دبائیں، وہ پسندیدہ ٹیب میں آ جائے گا۔ حال ہی میں دیکھے چینل Home پر خود آ جاتے ہیں۔\nصاف کرنا ہو تو مزید (More) میں \"پسندیدہ صاف کریں\" اور \"حال ہی میں دیکھا صاف کریں\" ہیں۔",
            "पसंदीदा बनाने के लिए किसी चैनल पर ♡ दबाएँ, वह पसंदीदा टैब में आ जाएगा। हाल ही में देखे चैनल Home पर खुद आ जाते हैं।\nसाफ़ करना हो तो और (More) में \"पसंदीदा साफ़ करें\" और \"हाल ही में देखा साफ़ करें\" हैं।",
            "Favorite bananay ke liye kisi channel par ♡ dabain, woh Favorites tab mein aa jayega. Recently watched channels Home par khud aa jate hain.\nClear karna ho to More mein \"Clear favorites\" aur \"Clear recently watched\" hain.",
            "Tap ♡ on any channel to make it a favorite; it appears in the Favorites tab. Recently watched channels appear on Home automatically.\nTo clear them, use \"Clear favorites\" and \"Clear recently watched\" in More."
        ),
        Topic(
            listOf("zuban", "language", "urdu", "hindi", "english", "زبان", "भाषा", "mulk", "country",
                "pakistan", "india", "ملک", "देश"),
            "ایپ کے لیبل انگریزی میں ہیں، لیکن سپورٹ چیٹ اردو، ہندی اور انگریزی میں جواب دیتی ہے۔ ملک بدلنے کے لیے مزید (More) میں \"Select country again\" دبائیں۔\nملک منتخب کرنے سے اس ملک کے چینل پہلے آتے ہیں۔ اوپر فلٹر سے بھی پاکستان/بھارت/دنیا اور لائیو/گائیڈ الگ کر سکتے ہیں۔",
            "ऐप के लेबल English में हैं, लेकिन सपोर्ट चैट उर्दू, हिंदी और English में जवाब देती है। देश बदलने के लिए और (More) में \"Select country again\" दबाएँ।\nदेश चुनने से उस देश के चैनल पहले आते हैं। ऊपर फ़िल्टर से भी पाकिस्तान/भारत/दुनिया और लाइव/गाइड अलग कर सकते हैं।",
            "App ke labels English mein hain, lekin support chat Urdu, Hindi aur English mein jawab deti hai. Mulk badalnay ke liye More mein \"Select country again\" dabain.\nMulk select karne se us mulk ke channel pehle aate hain. Upar filter se bhi Pakistan/India/World aur Live/Guide alag kar sakte hain.",
            "App labels are in English, but support chat replies in Urdu, Hindi and English. To change country, tap \"Select country again\" in More.\nChoosing a country puts its channels first. The top filters also separate Pakistan/India/World and Live/Guide."
        ),
        Topic(
            listOf("internet", "offline", "data", "wifi", "انٹرنیٹ", "इंटरनेट", "net nahi", "net band"),
            "چینل آفیشل سورس سے چلتے ہیں، اس لیے انٹرنیٹ ضروری ہے۔ انٹرنیٹ نہ ہو تو ایپ صاف پیغام دے گی، کریش نہیں ہوگی۔\nڈیٹا بچانے کے لیے ویڈیو کی کوالٹی آفیشل پلیئر کی سیٹنگ سے کم کر لیں۔",
            "चैनल आधिकारिक स्रोत से चलते हैं, इसलिए इंटरनेट ज़रूरी है। इंटरनेट न हो तो ऐप साफ़ संदेश देगी, क्रैश नहीं होगी।\nडेटा बचाने के लिए वीडियो की गुणवत्ता आधिकारिक प्लेयर की सेटिंग से कम कर लें।",
            "Channel official source se chalte hain, is liye internet zaroori hai. Internet na ho to app saaf message degi, crash nahi hogi.\nData bachanay ke liye video quality official player ki setting se kam kar lain.",
            "Channels play from official sources, so internet is needed. Without internet the app shows a clear message instead of crashing.\nTo save data, lower the video quality in the official player's settings."
        ),
        Topic(
            listOf("latest movies", "latest", "nayi film", "web series", "series", "season", "episode", "movie", "movies", "film", "فلمیں", "فلم", "फ़िल्म", "cartoon", "bachay", "kids", "mowgli", "bheem", "motu", "shiva", "urdu seekho", "english seekho", "learning", "بچے", "बच्चे",
                "drama", "ڈرامے", "ड्रामा", "news", "khabrain", "خبریں", "समाचार"),
            "اقسام (Categories) ٹیب میں ہر قسم کا الگ صفحہ ہے: خبریں، ڈرامے، فلمیں، بچے/کارٹون، موسیقی، کھانا، سفر، جنگلی حیات اور مزید۔\nفلمیں آفیشل چینلز کی پرانی فہرست سے مفت (اشتہار کے ساتھ) ملتی ہیں، نئی سینما فلمیں مفت نہیں ہوتیں۔",
            "श्रेणियाँ (Categories) टैब में हर श्रेणी का अलग पेज है: समाचार, ड्रामा, फ़िल्में, बच्चे/कार्टून, संगीत, खाना, यात्रा, वन्यजीव और भी।\nफ़िल्में आधिकारिक चैनलों की पुरानी सूची से मुफ़्त (विज्ञापन के साथ) मिलती हैं, नई सिनेमा फ़िल्में मुफ़्त नहीं होतीं।",
            "Categories tab mein har category ka alag page hai: News, Drama, Movies, Kids/Cartoons, Music, Cooking, Travel, Wildlife aur mazeed.\nHome par Latest Movies button/section hai: sab official movie channels ki sab se nayi full films thumbnail aur time ke sath, tap karne par wahi film chalti hai. Movies official channels ki list se free (ads ke sath) milti hain, nayi cinema films free nahi hotin.\nWeb Series section mein Pakistani aur Indian free series official playlists se hain: series tap karein, pehli episode chalegi aur episodes ki list neeche hogi. Paid series free nahi hoti.\nCartoons section mein Motu Patlu, Chhota Bheem, Mowgli, Shiva aur Pakistani cartoons official channels se hain. Kids Learning mein Urdu (Pakkay Dost, A4Alif) aur English learning (British Council, English Singsing, Super Simple Songs) hai.",
            "The Categories tab has a separate page for each category: News, Drama, Movies, Kids/Cartoons, Music, Cooking, Travel, Wildlife and more.\nHome has a Latest Movies button/section: the newest full films from all official movie channels with thumbnail and time; tap one and that film plays. Movies are free (with ads) from official channels' catalogues; new cinema releases are not free.\nThe Web Series section has free Pakistani and Indian series from official playlists: tap a series, the first episode plays and the episodes list is below. Paid series are not free.\nThe Cartoons section has Motu Patlu, Chhota Bheem, Mowgli, Shiva and Pakistani cartoons from official channels. Kids Learning has Urdu (Pakkay Dost, A4Alif) and English learning (British Council, English Singsing, Super Simple Songs)."
        ),
        Topic(
            listOf("tv par", "led", "android tv", "pc", "computer", "laptop", "ٹی وی", "टीवी", "download",
                "ڈاؤن لوڈ", "डाउनलोड", "background"),
            "ابھی ایپ موبائل کے لیے ہے۔ Android TV/LED اور PC والا ورژن اگلے مرحلے میں آئے گا۔\nڈاؤن لوڈ اور بیک گراؤنڈ پلے ایپ میں نہیں ہے، یہ آفیشل سورس کے اصول کے خلاف ہے۔",
            "अभी ऐप मोबाइल के लिए है। Android TV/LED और PC वाला संस्करण अगले चरण में आएगा।\nडाउनलोड और बैकग्राउंड प्ले ऐप में नहीं है, यह आधिकारिक स्रोत के नियम के ख़िलाफ़ है।",
            "Abhi app mobile ke liye hai. Android TV/LED aur PC wala version aglay step mein aayega.\nDownload aur background play app mein nahi hai, ye official source ke rule ke khilaf hai.",
            "The app is for mobile right now. Android TV/LED and PC versions will come in a later step.\nDownload and background play are not in the app; they go against the official source's rules."
        ),
        Topic(
            listOf("update", "new version", "اپڈیٹ", "अपडेट", "channel add", "naya channel", "نیا چینل"),
            "چینل لسٹ ایپ کے اندر خود تازہ ہو جاتی ہے جب اپڈیٹ آئے، انٹرنیٹ نہ ہو تو پرانی لسٹ چلتی رہتی ہے۔\nنیا چینل تجویز کرنا ہو تو نام یہیں لکھ دیں، صرف آفیشل چینل شامل ہوتا ہے۔",
            "चैनल सूची ऐप के अंदर खुद ताज़ा हो जाती है जब अपडेट आए, इंटरनेट न हो तो पुरानी सूची चलती रहती है।\nनया चैनल सुझाना हो तो नाम यहीं लिख दें, सिर्फ़ आधिकारिक चैनल शामिल होता है।",
            "Channel list app ke andar khud fresh ho jati hai jab update aaye, internet na ho to purani list chalti rehti hai.\nNaya channel suggest karna ho to naam yahin likh dein, sirf official channel shamil hota hai.",
            "The channel list refreshes inside the app when an update arrives; without internet the old list keeps working.\nTo suggest a new channel, write its name here — only official channels are added."
        ),
        Topic(
            listOf("privacy", "data safe", "پرائیویسی", "गोपनीयता", "safe hai", "secure"),
            "ایپ لاگ اِن نہیں مانگتی اور پاس ورڈ کبھی نہیں مانگتی۔ پسندیدہ صرف آپ کے فون پر رہتے ہیں۔\nچینل آفیشل سورس سے چلتا ہے، وہاں ان کی اپنی پرائیویسی پالیسی لگتی ہے۔ تفصیل مزید (More) میں ہے۔",
            "ऐप लॉगिन नहीं माँगती और पासवर्ड कभी नहीं माँगती। पसंदीदा सिर्फ़ आपके फ़ोन पर रहते हैं।\nचैनल आधिकारिक स्रोत से चलता है, वहाँ उनकी अपनी गोपनीयता नीति लागू होती है। विवरण और (More) में है।",
            "App login nahi mangti aur password kabhi nahi mangti. Favorites sirf aap ke phone par rehte hain.\nChannel official source se chalta hai, wahan un ki apni privacy policy lagti hai. Detail More mein hai.",
            "The app asks for no login and never asks for a password. Favorites stay only on your phone.\nChannels play from official sources, where their own privacy policy applies. Details are in More."
        ),
        Topic(
            listOf("insan", "human", "owner", "admin", "contact", "rabta", "رابطہ", "संपर्क", "complaint", "shikayat"),
            "میں خودکار سپورٹ ہوں اور عام سوالوں کا جواب فوراً دیتا ہوں۔ مسئلہ حل نہ ہو تو چینل کا نام اور مسئلہ صاف لکھ دیں، تاکہ ٹیم تک بات پہنچ سکے۔\nعام موضوعات: چینل نہ چلنا، لاگ اِن، میچ/یاد دہانی، اشتہار، پیڈ چینل، گانے تلاش۔",
            "मैं स्वचालित सपोर्ट हूँ और आम सवालों का जवाब तुरंत देता हूँ। समस्या हल न हो तो चैनल का नाम और समस्या साफ़ लिख दें, ताकि टीम तक बात पहुँच सके।\nआम विषय: चैनल न चलना, लॉगिन, मैच/याद दिलाना, विज्ञापन, पेड चैनल, गाने खोज।",
            "Main automatic support hoon aur aam sawalon ka jawab foran deta hoon. Masla hal na ho to channel ka naam aur masla saaf likh dein, taake team tak baat pohanch sake.\nAam topics: channel na chalna, login, match/reminder, ads, paid channel, ganay search.",
            "I am automatic support and answer common questions instantly. If the problem is not solved, write the channel name and the problem clearly so it can reach the team.\nCommon topics: channel not playing, login, match/reminder, ads, paid channels, song search."
        )
    )

    /** Jawab do; na samjhe to saaf message, jhoota jawab kabhi nahi. */
    fun reply(text: String, appLang: String): String {
        val lang = detect(text, appLang)
        val q = norm(text)
        var best: Topic? = null
        var bestScore = 0
        for (t in topics) {
            var score = 0
            for (k in t.keys) if (q.contains(k.lowercase())) score += if (k.length > 4) 2 else 1
            if (score > bestScore) { bestScore = score; best = t }
        }
        if (best != null && bestScore > 0) return best.answer(lang)
        return when (lang) {
            Lang.URDU -> "معذرت، یہ سوال سمجھ نہیں آیا۔ ان موضوعات پر پوچھیں:\n• چینل نہیں چل رہا\n• لاگ اِن ہے یا نہیں\n• میچ کب اور کہاں چلے گا\n• اشتہار / پیڈ چینل\n• گانا کیسے تلاش کروں\nیا نیچے بٹن دبائیں۔"
            Lang.HINDI -> "माफ़ करें, यह सवाल समझ नहीं आया। इन विषयों पर पूछें:\n• चैनल नहीं चल रहा\n• लॉगिन है या नहीं\n• मैच कब और कहाँ चलेगा\n• विज्ञापन / पेड चैनल\n• गाना कैसे खोजूँ\nया नीचे बटन दबाएँ।"
            Lang.ROMAN -> "Maazrat, ye sawal samajh nahi aaya. In topics par poochain:\n• Channel nahi chal raha\n• Login hai ya nahi\n• Match kab aur kahan chalega\n• Ads / paid channel\n• Gana kaisy search karun\nYa neeche button dabain."
            Lang.ENGLISH -> "Sorry, I did not understand that. Ask about:\n• Channel not playing\n• Is there a login\n• When and where is the match\n• Ads / paid channels\n• How to search a song\nOr tap a button below."
        }
    }

    fun greeting(appLang: String): String = when (appLang) {
        "Hindi" -> "नमस्ते! मैं Pro TV Live सपोर्ट हूँ। अपना सवाल लिखें — उर्दू, हिंदी, Roman Urdu या English, जिस भाषा में लिखेंगे उसी में जवाब दूँगा।"
        "English" -> "Hello! I am Pro TV Live support. Write your question — Urdu, Hindi, Roman Urdu or English, I will reply in the same language."
        else -> "السلام علیکم! میں Pro TV Live سپورٹ ہوں۔ اپنا سوال لکھیں — اردو، ہندی، Roman Urdu یا English، جس زبان میں لکھیں گے اسی میں جواب دوں گا۔"
    }

    fun quickQuestions(appLang: String): List<String> = when (appLang) {
        "Hindi" -> listOf("चैनल नहीं चल रहा", "लॉगिन है या नहीं?", "मैच कब और कहाँ चलेगा?",
            "विज्ञापन आएँगे?", "पेड चैनल मुफ़्त है?", "गाना कैसे खोजूँ?")
        "English" -> listOf("Channel not playing", "Is there a login?", "When and where is the match?",
            "Will there be ads?", "Are paid channels free?", "How to search a song?")
        else -> listOf("چینل نہیں چل رہا", "لاگ اِن ہے یا نہیں؟", "میچ کب اور کہاں چلے گا؟",
            "اشتہار آئیں گے؟", "پیڈ چینل مفت ہے؟", "گانا کیسے تلاش کروں؟")
    }
}
