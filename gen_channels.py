#!/usr/bin/env python3
"""Generate channels.json (151 entries). URLs only from plan files / verified search 28 Dec 2026.
Empty url = guide entry, official link to be verified before enabling play."""
import json, os
Y="https://www.youtube.com/@{}/{}"
def live(h): return Y.format(h,"live")
def vid(h): return Y.format(h,"videos")
# (name, category, kind, url, note) kind: LIVE/VIDEOS/GUIDE
E=[
# Pakistan News 13
("Geo News","Pakistan News","LIVE",live("geonews"),"Official YouTube live"),
("ARY News","Pakistan News","LIVE",live("arynewstvofficial"),"Official YouTube live"),
("Samaa TV","Pakistan News","LIVE",live("samaatv"),"Official YouTube live"),
("Dunya News","Pakistan News","LIVE",live("dunyanewsofficial"),"Official YouTube live"),
("Hum News","Pakistan News","LIVE",live("humnewspakistan"),"Official YouTube live"),
("Express News","Pakistan News","LIVE",live("expressnewspkofficial"),"Official YouTube live"),
("92 News HD","Pakistan News","LIVE",live("92newshdtv"),"Official YouTube live"),
("Aaj News","Pakistan News","LIVE",live("aajtvofficial"),"Official YouTube live"),
("BOL News","Pakistan News","LIVE",live("bolnewsofficial"),"Official YouTube live"),
("GNN","Pakistan News","LIVE",live("gnnhdofficial"),"Official YouTube live"),
("Dawn News","Pakistan News","LIVE",live("dawnnewspakistan"),"Official YouTube live"),
("Neo News","Pakistan News","LIVE",live("neonewshd"),"Official YouTube live"),
("24 News HD","Pakistan News","LIVE",live("24NewsHD"),"Official YouTube live"),
# India News 13
("Aaj Tak","India News","LIVE",live("aajtak"),"Official YouTube live"),
("India TV","India News","LIVE",live("indiatv"),"Official YouTube live"),
("NDTV India","India News","LIVE",live("ndtvindia"),"Official YouTube live"),
("India Today","India News","LIVE",live("indiatoday"),"Official YouTube live"),
("DD News","India News","LIVE",live("ddnews"),"Official YouTube live"),
("ABP News","India News","LIVE",live("ABPNews"),"Official YouTube live"),
("Zee News","India News","LIVE",live("zeenews"),"Official YouTube live"),
("Republic Bharat","India News","LIVE",live("republicbharat"),"Official YouTube live (Hindi)"),
("Times Now Navbharat","India News","LIVE",live("timesnownavbharat"),"Official YouTube live"),
("WION","India News","LIVE",live("WION"),"Official YouTube live"),
("News18 India","India News","LIVE",live("news18india"),"Official YouTube live"),
("CNN-News18","India News","LIVE",live("cnnnews18"),"Official YouTube live"),
("TV9 Bharatvarsh","India News","LIVE",live("tv9bharatvarsh"),"Official YouTube live"),
# Drama Pakistan 8
("HUM TV","Drama Pakistan","VIDEOS",vid("HUMTV"),"Official episodes"),
("ARY Digital","Drama Pakistan","VIDEOS",vid("arydigitalasia"),"Official episodes; new shows on ARY Plus"),
("Har Pal Geo","Drama Pakistan","VIDEOS",vid("HarPalGeoOfficial"),"Official episodes"),
("Green Entertainment","Drama Pakistan","VIDEOS",vid("GreenEntertainmentTV"),"Official episodes"),
("Express Entertainment","Drama Pakistan","VIDEOS",vid("ExpressEntertainment"),"Official episodes"),
("A Plus Entertainment","Drama Pakistan","VIDEOS",vid("aplusentertainmenttv"),"Official episodes"),
("Aaj Entertainment","Drama Pakistan","VIDEOS",vid("aajentertainment"),"Official episodes"),
("Geo Kahani","Drama Pakistan","VIDEOS",vid("GeoKahani"),"Official episodes"),
# Drama India 5
("SET India","Drama India","VIDEOS",vid("setindia"),"Official episodes/clips; some on the paid app"),
("Sony SAB","Drama India","VIDEOS",vid("sonysab"),"Official episodes/clips; some on Sony LIV"),
("Zee TV","Drama India","VIDEOS",vid("zeetv"),"Official episodes/clips"),
("Colors TV","Drama India","VIDEOS",vid("colorstv"),"Official episodes/clips"),
("StarPlus","Drama India","VIDEOS",vid("starplus"),"Official episodes/clips"),
# India Guide 3
("WAVES (Prasar Bharati)","India Guide","GUIDE","https://prasarbharati.gov.in/en/waves/","Official app, DD channels"),
("Amazon MX Player","India Guide","GUIDE","https://www.primevideo.com","Free official section in the Amazon/Prime Video app; India focus"),
("ZEE5 Free","India Guide","GUIDE","https://www.zee5.com/free5","Official free section; titles with a Watch Free badge"),
# Sports Guide 5
("PTV Sports","Sports Guide","GUIDE","https://sports.ptv.com.pk","Free on TV; digital live on Tamasha/Tapmad/Myco"),
("Tamasha","Sports Guide","GUIDE","https://tamashaweb.com","Official app/site, free ads tier + Pro, Pakistan"),
("Tapmad","Sports Guide","GUIDE","https://www.tapmad.com/sports/live-premium/100064/2","Official app/site, free + premium, Pakistan"),
("Myco","Sports Guide","GUIDE","https://myco.io","Official app free ads tier, Pakistan"),
("DD Sports","Sports Guide","GUIDE","https://prasarbharati.gov.in/en/waves/","WAVES official app, India"),
# Sports Highlights 4
("Pakistan Cricket (PCB)","Sports Highlights","VIDEOS",vid("pakistancricket"),"Official highlights"),
("ICC","Sports Highlights","VIDEOS",vid("icc"),"Official highlights; not live matches"),
("BCCI","Sports Highlights","GUIDE","https://www.bcci.tv","Official site, videos/highlights wahan"),
("Pakistan Super League","Sports Highlights","VIDEOS",vid("pakistansuperleagueofficial"),"Official highlights; not live matches"),
# Religious 4
("ARY Qtv","Religious","LIVE","https://live.aryqtv.tv","Official live site"),
("Madani Channel","Religious","LIVE",live("madanichannelurdulive"),"Official YouTube live 24/7"),  # v2.4: site down 522, official YT live fallback
("T-Series Bhakti Sagar","Religious","VIDEOS",vid("tseriesbhaktisagar"),"Official bhajan"),
("Noor TV","Religious","GUIDE","https://thenoor.tv","Official site"),
# Wildlife/Science 9
("WildEarth Live Safari","Wildlife / Science","LIVE",live("WildEarth"),"Live safari, schedule South Africa time"),
("explore.org Live Cams","Wildlife / Science","GUIDE","https://explore.org","Free live wildlife cams"),
("Monterey Bay Aquarium Cams","Wildlife / Science","GUIDE","https://www.montereybayaquarium.org/cams-videos/live-cams","Live hours Pacific time"),
("Smithsonian Zoo Cams","Wildlife / Science","GUIDE","https://nationalzoo.si.edu/webcams","Panda cam hours Eastern time"),
("Nat Geo Animals","Wildlife / Science","VIDEOS",vid("natgeoanimals"),"Official full episodes/clips"),
("BBC Earth","Wildlife / Science","VIDEOS",vid("BBCEarth"),"Official compilations/clips"),
("Animal Planet","Wildlife / Science","VIDEOS",vid("animalplanet"),"Official clips; the live channel is paid"),
("Discovery","Wildlife / Science","VIDEOS",vid("discovery"),"Official clips; live Discovery is paid"),
("NASA Live","Wildlife / Science","LIVE",live("NASA"),"Official live, worldwide free"),
# Education 4
("Khan Academy","Education","VIDEOS",vid("khanacademy"),"Completely free"),
("Khan Academy Kids","Education","GUIDE","https://learn.khanacademy.org/khan-academy-kids/","Official free app, ages 2-8, no ads"),
("CrashCourse","Education","VIDEOS",vid("crashcourse"),"Official lessons"),
("TED-Ed","Education","VIDEOS",vid("teded"),"Official lessons"),
# Kids 9
("PBS KIDS","Kids / Cartoons","GUIDE","https://pbskids.org","Official site/app; US focus, some videos are regional"),
("Sesame Street","Kids / Cartoons","VIDEOS",vid("SesameStreet"),"Official episodes/clips"),
("Numberblocks","Kids / Cartoons","VIDEOS",vid("numberblocks"),"Official episodes"),
("Nat Geo Kids","Kids / Cartoons","VIDEOS",vid("natgeokids"),"Official kids videos"),
("Discovery Kids India","Kids / Cartoons","VIDEOS",vid("discoverykidsin"),"Official cartoons"),
("ChuChu TV","Kids / Cartoons","VIDEOS",vid("chuchutv"),"Nursery rhymes"),
("Infobells Hindi","Kids / Cartoons","VIDEOS",vid("infobellshindirhymes"),"Hindi rhymes/stories"),
("Pinkfong Baby Shark","Kids / Cartoons","VIDEOS",vid("pinkfong"),"Kids songs"),
("Cocomelon","Kids / Cartoons","VIDEOS",vid("cocomelon"),"Nursery rhymes"),
# Music 6
("Coke Studio Pakistan","Music","VIDEOS",vid("cokestudio"),"Official songs"),
("T-Series","Music","VIDEOS",vid("tseries"),"Official songs"),
("Zee Music Company","Music","VIDEOS",vid("zeemusiccompany"),"Official songs"),
("NESCAFE Basement","Music","VIDEOS","https://www.youtube.com/channel/UC9Nx8Ep_41tfGbuZtqJ4Yyg/videos","Official NESCAFE Pakistan channel, Basement songs"),
("Sony Music India","Music","VIDEOS",vid("sonymusicindia"),"Official songs"),
("Tips Official","Music","VIDEOS",vid("tipsofficial"),"Official songs"),
# Cooking 4
("Food Fusion","Cooking","VIDEOS",vid("foodfusionpk"),"Official recipes"),
("Masala TV Recipes","Cooking","VIDEOS",vid("masalatvrecipes"),"Official recipes"),
("Ruby Ka Kitchen","Cooking","VIDEOS",vid("rubykakitchen"),"Official recipes"),
("Kitchen with Amna","Cooking","VIDEOS",vid("kitchenwithamna"),"Official recipes"),
# Travel 3
("DW Travel","Travel","VIDEOS",vid("dwtravel"),"Official travel"),
("Euronews Travel","Travel","VIDEOS",vid("euronewstravel"),"Official travel channel"),
("DW Documentary","Travel","VIDEOS",vid("DWDocumentary"),"Official documentaries"),
# World News 5
("Al Jazeera English","World News","LIVE",live("AlJazeeraEnglish"),"Official 24/7 live"),
("DW News","World News","LIVE",live("DWNews"),"Official live"),
("France 24 English","World News","LIVE",live("France24_en"),"Official 24/7 live"),
("TRT World","World News","LIVE",live("TRTWorld"),"Official live"),
("NHK World-Japan","World News","LIVE",live("NHKWORLDJAPAN"),"Official live"),
# Movies 16
("Goldmines","Movies","VIDEOS",vid("goldminestelefilms"),"South Indian Hindi-dubbed full movies, free with ads"),
("Goldmines Bollywood","Movies","VIDEOS",vid("goldminesbollywood"),"Hindi full movies"),
("Shemaroo Movies","Movies","VIDEOS",vid("shemaroomovies"),"Bollywood full movies"),
("Ultra Bollywood","Movies","VIDEOS",vid("ultrabollywood"),"Classic Hindi hits"),
("Ultra Movie Parlour","Movies","VIDEOS",vid("ultramovieparlour"),"Full movies"),
("Rajshri","Movies","VIDEOS",vid("rajshri"),"Official Hindi full movies"),
("B4U Movies","Movies","VIDEOS",vid("b4umovies"),"Bollywood full movies"),
("Pen Movies","Movies","VIDEOS",vid("penmovies"),"Hindi full movies"),
("Venus Movies","Movies","VIDEOS",vid("venus_movies"),"Hindi full movies"),
("Aditya Movies","Movies","VIDEOS",vid("adityamovies"),"South Indian Hindi-dubbed full movies"),
("ARY Films","Movies","VIDEOS",vid("aryfilms"),"Selected full films/telefilms"),
("Geo Films","Movies","VIDEOS",vid("geofilms3717"),"Selected full films/telefilms"),
("HUM Telefilms","Movies","VIDEOS",vid("HUMTVTelefilms"),"Official full telefilms"),
("Farid Nawaz Productions","Movies","VIDEOS",vid("faridnawazproductions"),"Selected full films"),
("Internet Archive Films","Movies","GUIDE","https://archive.org/details/feature_films","Public-domain classics, worldwide"),
("Plex Free Movies","Movies","GUIDE","https://www.plex.tv/free","Official free movies; catalogue varies by country"),
# Videos / Songs 1 — v0.6: channel ki tarha card, apna naam/icon (koi bahari logo/trademark nahi).
# Tap par app ke andar official video search/results khulte hain (SearchActivity).
("Videos / Songs","Videos / Songs","VIDEOS","https://m.youtube.com/","Search any song or video; official results inside the app"),
# Social 3 — apne cards/naam, kisi service ka original logo ya trademark naam card par nahi.
# Tap par official site app ke andar khulti hai; login wahan unka apna hai, hum password nahi mangte.
("Friends Feed","Social","GUIDE","https://m.facebook.com/","Friends and family posts on the official social site. Their own login applies"),
("Photos / Short Clips","Social","GUIDE","https://www.instagram.com/","Photos and short clips on the official site. Their own login applies"),
("Short Videos","Social","GUIDE","https://www.tiktok.com/","Short videos on the official site. Their own login applies"),
# South (Madrasi) Hindi-dubbed movies 10 — v2.2, IDs 116-125 (append, purane IDs/favorites mehfooz)
("RKD Studios","Movies","VIDEOS",vid("rkddigital"),"South Indian Hindi-dubbed full movies"),
("RKD South","Movies","VIDEOS",vid("rkdsouthcinema"),"South Indian Hindi-dubbed full movies"),
("RKD Movies","Movies","VIDEOS",vid("rkdmovies536"),"South Indian Hindi-dubbed full movies"),
("Goldmines Cineplex","Movies","VIDEOS",vid("goldminescineplex"),"South Indian Hindi-dubbed full movies"),
("Goldmines Housefull","Movies","VIDEOS",vid("goldmineshousefull"),"South Indian Hindi-dubbed full movies"),
("ADMD South Flix","Movies","VIDEOS",vid("ADMDSouthFlix"),"South Indian Hindi-dubbed full movies"),
("Action Digiplex","Movies","VIDEOS",vid("ActionMoviesDigiplex"),"South Indian Hindi-dubbed full movies"),
("Wamindia Movies","Movies","VIDEOS",vid("wamindiamovies"),"South Indian Hindi-dubbed full movies"),
("Pen Multiplex","Movies","VIDEOS",vid("penmultiplex"),"South Indian Hindi-dubbed full movies"),
("B4U Kadak","Movies","VIDEOS",vid("b4ukadak"),"South Indian Hindi-dubbed full movies"),

# Web Series 14 — v2.3, IDs 126-139 (append). Sirf official free playlists,
# owner channel + pehli episode oEmbed server par verify (29 Dec 2026).
# Paid series (Netflix/Amazon/ZEE5 waghera) add nahi — sirf official free.
("Aagay Barho","Web Series","VIDEOS","https://www.youtube.com/playlist?list=PLL3iCmUh6N35kYaAHv5w_jeUhpVcsd22b","Free Pakistani web series \u2022 SeePrime official playlist"),
("Ayesha","Web Series","VIDEOS","https://www.youtube.com/playlist?list=PLL3iCmUh6N34erqutbZNLssJbZzCVVCK3","Free Pakistani web series \u2022 SeePrime official playlist"),
("Cheaters","Web Series","VIDEOS","https://www.youtube.com/playlist?list=PLL3iCmUh6N36cMALPod0AUvrZjmENXH6T","Free Pakistani mini web series \u2022 SeePrime official playlist"),
("Karachi Kahaani","Web Series","VIDEOS","https://www.youtube.com/playlist?list=PLL3iCmUh6N37dZRxp6tmlcRL6mODsB8Rz","Free Pakistani mini series \u2022 SeePrime official playlist"),
("Phir Youn Love Hua","Web Series","VIDEOS","https://www.youtube.com/playlist?list=PLL3iCmUh6N36KkQVcmHM3X2lLepUfAWpf","Free Pakistani web series \u2022 SeePrime official playlist"),
("Saat Mulaqatain","Web Series","VIDEOS","https://www.youtube.com/playlist?list=PLNGRp6zc1uUulGYgCXj132JQOS-OiGy5d","Free Pakistani web series \u2022 Nashpati official playlist"),
("Aspirants","Web Series","VIDEOS","https://www.youtube.com/playlist?list=PLTB0eCoUXErY_KvRNKOERQtYSDPjOb8jw","Free Indian web series Season 1 \u2022 TVF official playlist"),
("Kota Factory","Web Series","VIDEOS","https://www.youtube.com/playlist?list=PLTB0eCoUXErb7pV0Sj1hXWrxerSZX1qgh","Free Indian web series Season 1 \u2022 TVF official playlist"),
("Very Parivarik","Web Series","VIDEOS","https://www.youtube.com/playlist?list=PLTB0eCoUXErbTuRIjjfxLc_i0nSqIlxvb","Free Indian web series \u2022 TVF official playlist"),
("Family Kirana Store","Web Series","VIDEOS","https://www.youtube.com/playlist?list=PLTB0eCoUXErad66TVHty82yoeizb6VXku","Free Indian web series \u2022 TVF official playlist"),
("Cubicles","Web Series","VIDEOS","https://www.youtube.com/playlist?list=PLTB0eCoUXEraMJ3V8BH5iI4lOcciZ-UHI","Free Indian web series \u2022 TVF official playlist"),
("Operation MBBS","Web Series","VIDEOS","https://www.youtube.com/playlist?list=PL4x7Of-X4XhhZ9VLUQlD_RlWdkrFWjMl9","Free Indian web series Season 1 \u2022 Dice Media official playlist"),
("What The Folks","Web Series","VIDEOS","https://www.youtube.com/playlist?list=PL4x7Of-X4XhiK_gmCcJF8xfrlQN_46nmj","Free Indian web series Season 1 \u2022 Dice Media official playlist"),
("Please Find Attached","Web Series","VIDEOS","https://www.youtube.com/playlist?list=PL4x7Of-X4Xhg6s9C4ft6BRmIw1nxrLnOF","Free Indian mini web series Season 1 \u2022 Dice Media official playlist"),

# Cartoons + Kids Learning 12 — v2.8, IDs 140-151 (append, purane IDs/favorites mehfooz)
# Sirf official channels, canonical ID + avatar 29 Dec 2026 verify. Re-upload nahi.
("WowKidz (Motu Patlu)","Kids / Cartoons","VIDEOS",vid("wowkidzofficialtv"),"Motu Patlu, Vir, Rudra official cartoon episodes"),
("Green Gold TV (Chhota Bheem)","Kids / Cartoons","VIDEOS",vid("greengoldtv"),"Chhota Bheem official cartoon episodes"),
("PowerKids TV (Mowgli)","Kids / Cartoons","VIDEOS",vid("powerkidstv"),"Mowgli Jungle Book Hindi cartoon stories"),
("Sonic Gang (Shiva)","Kids / Cartoons","VIDEOS",vid("Sonic-Gang"),"Shiva official cartoon episodes, Sonic/Nick India"),
("Sony YAY!","Kids / Cartoons","VIDEOS",vid("sonyyay"),"Honey Bunny, Kicko official cartoon episodes"),
("Kids Madani Channel","Kids / Cartoons","VIDEOS",vid("kidsmadanichannel"),"Pakistani kids cartoon, Ghulam Rasool, Quran learning poems"),
("Urdu Fairy Tales","Kids / Cartoons","VIDEOS",vid("urdufairytales"),"Urdu cartoon fairy tales stories for kids"),
("Pakkay Dost","Kids Learning","VIDEOS",vid("pakkaydost"),"Urdu learning puppet show, alphabet songs, Pakistani kids"),
("A4Alif School","Kids Learning","VIDEOS",vid("a4alif-school"),"Urdu learning alphabet rhymes Alif Bey for kids"),
("British Council LearnEnglish Kids","Kids Learning","VIDEOS",vid("BritishCouncilLEKids"),"English learning songs stories grammar, ages 5-12"),
("English Singsing","Kids Learning","VIDEOS",vid("EnglishSingsing"),"English learning dialogues phonics stories for kids"),
("Super Simple Songs","Kids Learning","VIDEOS",vid("SuperSimpleSongs"),"English learning preschool songs ABC counting"),
]
assert len(E)==151, len(E)
# Step 2: har channel ka mulk (PK / IN / WORLD) — filters aur tartib ke liye
CAT_COUNTRY={"Pakistan News":"PK","Drama Pakistan":"PK","India News":"IN","Drama India":"IN","India Guide":"IN"}
NAME_COUNTRY={
 "PTV Sports":"PK","Tamasha":"PK","Tapmad":"PK","Myco":"PK","DD Sports":"IN",
 "Pakistan Cricket (PCB)":"PK","Pakistan Super League":"PK","BCCI":"IN","ICC":"WORLD",
 "ARY Qtv":"PK","Madani Channel":"PK","T-Series Bhakti Sagar":"IN","Noor TV":"WORLD",
 "Discovery Kids India":"IN","Infobells Hindi":"IN",
 "Coke Studio Pakistan":"PK","NESCAFE Basement":"PK","T-Series":"IN","Zee Music Company":"IN",
 "Sony Music India":"IN","Tips Official":"IN",
 "Food Fusion":"PK","Masala TV Recipes":"PK","Kitchen with Amna":"PK","Ruby Ka Kitchen":"IN",
 "Goldmines":"IN","Goldmines Bollywood":"IN","Shemaroo Movies":"IN","Ultra Bollywood":"IN",
 "Ultra Movie Parlour":"IN","Rajshri":"IN","B4U Movies":"IN","Pen Movies":"IN",
 "Venus Movies":"IN","Aditya Movies":"IN","ARY Films":"PK","Geo Films":"PK",
 "HUM Telefilms":"PK","Farid Nawaz Productions":"PK",
 "RKD Studios":"IN","RKD South":"IN","RKD Movies":"IN","Goldmines Cineplex":"IN",
 "Goldmines Housefull":"IN","ADMD South Flix":"IN","Action Digiplex":"IN",
 "Wamindia Movies":"IN","Pen Multiplex":"IN","B4U Kadak":"IN",
 "Aagay Barho":"PK","Ayesha":"PK","Cheaters":"PK","Karachi Kahaani":"PK",
 "Phir Youn Love Hua":"PK","Saat Mulaqatain":"PK",
 "Aspirants":"IN","Kota Factory":"IN","Very Parivarik":"IN",
 "Family Kirana Store":"IN","Cubicles":"IN","Operation MBBS":"IN",
 "What The Folks":"IN","Please Find Attached":"IN",
 "WowKidz (Motu Patlu)":"IN","Green Gold TV (Chhota Bheem)":"IN",
 "PowerKids TV (Mowgli)":"IN","Sonic Gang (Shiva)":"IN","Sony YAY!":"IN",
 "Kids Madani Channel":"PK","Urdu Fairy Tales":"PK","Pakkay Dost":"PK",
 "A4Alif School":"PK",
}
# v2.3 web series: official owner channel id + pehli episode ka thumbnail (tile poster)
SERIES_META={
 "Aagay Barho":("UC1KDZjOD5ybBKONyIjBOSZw","9mox8ZlYAvU"),
 "Ayesha":("UC1KDZjOD5ybBKONyIjBOSZw","pUEt_munKv4"),
 "Cheaters":("UC1KDZjOD5ybBKONyIjBOSZw","WxCc5g818Hk"),
 "Karachi Kahaani":("UC1KDZjOD5ybBKONyIjBOSZw","-yMxxxc6MNM"),
 "Phir Youn Love Hua":("UC1KDZjOD5ybBKONyIjBOSZw","tiiIE7jFIK4"),
 "Saat Mulaqatain":("UCRfxnK9cc4b6w6B-tGrpZag","0sMlz9kA5pw"),
 "Aspirants":("UCNJcSUSzUeFm8W9P7UUlSeQ","0Kl1ucZuSZ8"),
 "Kota Factory":("UCNJcSUSzUeFm8W9P7UUlSeQ","JWbnEt3xuos"),
 "Very Parivarik":("UCNJcSUSzUeFm8W9P7UUlSeQ","OaimMVSKU_U"),
 "Family Kirana Store":("UCNJcSUSzUeFm8W9P7UUlSeQ","z5orlqLCvv4"),
 "Cubicles":("UCNJcSUSzUeFm8W9P7UUlSeQ","JbBsqmKclXE"),
 "Operation MBBS":("UCZ_8G-59MoyBgO0RMfSwDRQ","aK-wgYKdBVE"),
 "What The Folks":("UCZ_8G-59MoyBgO0RMfSwDRQ","ZFV-sju3UEk"),
 "Please Find Attached":("UCZ_8G-59MoyBgO0RMfSwDRQ","IYWK4f1cvy0"),
}
def country_of(n,c): return NAME_COUNTRY.get(n, CAT_COUNTRY.get(c,"WORLD"))
import re
YT=json.load(open(os.path.join(os.path.dirname(__file__),"yt_ids.json"))) if os.path.exists(os.path.join(os.path.dirname(__file__),"yt_ids.json")) else {}
def yt_of(u):
    m=re.search(r"youtube\.com/@([^/]+)",u)
    return YT.get(m.group(1),{}) if m else {}
AVATAR_BY_NAME={
 "WAVES (Prasar Bharati)":"https://www.wavespb.com/assets/images/fav_wave.png",
 "ZEE5 Free":"https://www.google.com/s2/favicons?domain=zee5.com&sz=256",
 "PTV Sports":"https://www.google.com/s2/favicons?domain=sports.ptv.com.pk&sz=256",
 "Tamasha":"https://tamashaweb.com/images/fav.png?v=1",
 "Tapmad":"https://www.tapmad.com/favicon.ico",
 "Myco":"https://assets.myco.io/public/generic/myco-white.png",
 "DD Sports":"https://prasarbharati.gov.in/wp-content/uploads/2024/03/cropped-Logo-192x192.png",
 "BCCI":"https://www.bcci.tv/cms/images/gtykgr9m2ngt/6EwCnz0pWt7S6UJ13Uiuxi/05ac62da7af4593e023bc0ded912f79d/og_image_1200x630PX.png",
 "ARY Qtv":"https://live.aryqtv.tv/assets/images/ary-qtv-logo.png",
 "Madani Channel":"https://yt3.googleusercontent.com/ytc/AIdro_mDDP7Sz8CXDdWL2zO1KIPL5viwCeIsfNWgCRkZI8tCkaA=s900-c-k-c0x00ffffff-no-rj",
 "Noor TV":"https://www.thenoor.tv/wp-content/uploads/2020/08/cropped-Noor-TV-Logo-New-192x192.png",
 "explore.org Live Cams":"https://explore.org/apple-icon.png",
 "Monterey Bay Aquarium Cams":"https://www.montereybayaquarium.org/apple-touch-icon.png",
 "Smithsonian Zoo Cams":"https://nationalzoo.si.edu/themes/custom/tailwind_nzp/favicon.ico",
 "Khan Academy Kids":"https://www.google.com/s2/favicons?domain=learn.khanacademy.org&sz=256",
 "PBS KIDS":"https://pbskids.org/_next/image?url=%2Fpuma%2Fimages%2Fpwa%2FPBSKidsLogo.png&w=1024&q=75",
 "Internet Archive Films":"https://archive.org/offshoot_assets/apple-touch-icon.png",
 "Plex Free Movies":"https://www.plex.tv/wp-content/themes/plex/assets/img/favicons/plex-192.png",
 "Amazon MX Player":"https://www.google.com/s2/favicons?domain=mxplayer.in&sz=256",
 "Green Entertainment":"https://www.google.com/s2/favicons?domain=greenentertainment.tv&sz=256",
 "Pinkfong Baby Shark":"https://www.google.com/s2/favicons?domain=pinkfong.com&sz=256",
}
def playlist_of(u):
    m=re.search(r"[?&]list=(PL[\w-]+)",u)
    return m.group(1) if m else ""
out=[{"id":i+1,"name":n,"category":c,"kind":k,"url":u,"note":note,"country":country_of(n,c),
      "yt":SERIES_META.get(n,("",))[0] or yt_of(u).get("id") or ("UC9Nx8Ep_41tfGbuZtqJ4Yyg" if n=="NESCAFE Basement" else ""),
      "avatar":(f"https://i.ytimg.com/vi/{SERIES_META[n][1]}/hqdefault.jpg" if n in SERIES_META else yt_of(u).get("avatar") or ("https://yt3.googleusercontent.com/LETCke5ULI4rYpy5XgYAWVv2ecCbAFWTr-JB5UTaekLBaTjuFjDEx0FaJR67TqZ5fwN7DTtt=s900-c-k-c0x00ffffff-no-rj" if n=="NESCAFE Basement" else AVATAR_BY_NAME.get(n,""))),
      "playlist":playlist_of(u)} for i,(n,c,k,u,note) in enumerate(E)]
p=os.path.join(os.path.dirname(__file__),"app/src/main/assets/channels.json")
json.dump({"version":11,"updated":"2026-12-29","channels":out},open(p,"w"),ensure_ascii=False,indent=1)
print("channels",len(out),"with_url",sum(1 for x in out if x["url"]),"guide_no_url",sum(1 for x in out if not x["url"]))
from collections import Counter; print(Counter(x["category"] for x in out)); print("country",Counter(x["country"] for x in out)); print("kind",Counter(x["kind"] for x in out))
