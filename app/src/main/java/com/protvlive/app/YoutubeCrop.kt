package com.protvlive.app

/**
 * v1.8 (user screenshot Har Pal Geo): official watch page app ke
 * andar khulta tha to upar YouTube header/search aur neeche title,
 * comments, related sab nazar aata tha. User: sirf video area dikhe.
 *
 * Tareeqa (sab channels: LIVE + VIDEOS + Videos/Songs, har jagah
 * jahan official video page khulta hai):
 * 1. JS official page mein header/search, title, comments, related
 *    hide karta hai aur player ko top par pin karta hai.
 * 2. JS player ki asal position (CSS px) bridge se native ko bhejta
 *    hai; native WebView ko utna upar shift (crop/clip) kar deta hai
 *    aur frame sirf video jitna (16:9) rakhta hai — neeche wala
 *    hissa frame se bahar clip ho jata hai.
 * 3. JS bilkul fail ho jaye to bhi native default header-height
 *    (48dp) shift + 16:9 frame se header/comments nazar nahi aate.
 * Embed walay channels bilkul waisay hi hain (koi change nahi).
 * List/results/channel page par crop nahi lagta (list chahiye hoti
 * hai); wahan se video tap ho to watch page par crop khud lag jata
 * hai (SPA navigation bhi pakra jata hai).
 */
object YoutubeCrop {
    fun isVideoPage(url: String?): Boolean {
        if (url.isNullOrBlank()) return false
        val u = url.lowercase()
        if (!u.contains("youtube.com") && !u.contains("youtu.be")) return false
        return u.contains("/watch") || u.contains("/live/") ||
            u.contains("/live?") || u.endsWith("/live") ||
            u.contains("/shorts/") || u.contains("youtu.be/")
    }

    fun isYoutube(url: String?): Boolean =
        !url.isNullOrBlank() && (url.contains("youtube.com") || url.contains("youtu.be"))

    // Official watch/live page par inject hota hai. Bridge:
    // AndroidBridge.onPlayerTop(topCssPx, heightCssPx)
    val js: String = """
(function(){
  try{
    if(window.__ptvCrop){ if(window.__ptvCropTick) window.__ptvCropTick(); return; }
    window.__ptvCrop = true;
    var css = [
      'ytm-mobile-topbar-renderer,.mobile-topbar-header,#mobile-topbar,header.mobile-topbar-header{display:none!important}',
      'ytm-single-column-watch-next-results-renderer,ytm-comments-entry-point-header-renderer,ytm-comment-section-renderer,#comments{display:none!important}',
      'ytm-slim-video-metadata-section-renderer,ytm-slim-video-information-renderer,ytm-slim-owner-renderer,ytm-video-description-header-renderer,ytm-engagement-panel-section-list-renderer{display:none!important}',
      'html,body{overflow:hidden!important;background:#000!important;margin:0!important;padding:0!important}',
      '#player-container-id,ytm-player,.player-container{position:fixed!important;top:0!important;left:0!important;width:100%!important;z-index:9999!important;margin:0!important;padding:0!important}'
    ].join('\n');
    function ensureStyle(){
      if(!document.getElementById('ptv-crop-style')){
        var s=document.createElement('style'); s.id='ptv-crop-style';
        s.textContent=css; (document.head||document.documentElement).appendChild(s);
      }
    }
    function playerEl(){
      return document.querySelector('#player-container-id') ||
             document.querySelector('ytm-player') ||
             document.querySelector('.player-container') ||
             document.querySelector('.html5-video-player') ||
             document.querySelector('video');
    }
    var autoKey='', autoStart=0, hasPlayed=false, userPaused=false, unavailKey='';
    function tick(){
      try{
        var p = location.pathname || '';
        var isVideo = p.indexOf('/watch')===0 || p.indexOf('/live/')===0 || p.indexOf('/shorts/')===0 || /\/live$/.test(p);
        if(!isVideo) return;
        ensureStyle();
        window.scrollTo(0,0);
        var el = playerEl();
        if(el && window.AndroidBridge && AndroidBridge.onPlayerTop){
          var r = el.getBoundingClientRect();
          if(r && r.height>40) AndroidBridge.onPlayerTop(r.top, r.height);
        }
        // v1.9 play/pause fix: autoplay SIRF shuru mein (pehli dafa
        // play honay tak, zyada se zyada ~6s). Ek dafa video chal jaye
        // ya user pause kar de to code kabhi khud play nahi karega —
        // pehle har 700ms tick paused video zabardasti chala deta tha,
        // is liye Colors/Har Pal Geo par pause kaam nahi karta tha.
        // v2.0 (Sony SAB screenshot): kuch videos country-block hoti
        // hain — embed bhi fail, official page par bhi "not made this
        // video available in your country". Player area ka text parh
        // kar native ko batao taake woh video skip kar ke agli
        // available chala de. Video chal raha ho to kabhi nahi.
        var v0 = document.querySelector('video');
        if(!(v0 && !v0.paused && v0.currentTime>0)){
          var scope = playerEl() || document.body;
          var txt = ((scope && (scope.innerText||scope.textContent)) || '').toLowerCase();
          var phrases = ['not made this video available in your country',
            'this video is unavailable','video unavailable'];
          for(var i=0;i<phrases.length;i++){
            if(txt.indexOf(phrases[i])>=0){
              var uk = location.href + '|' + phrases[i];
              if(uk !== unavailKey){
                unavailKey = uk;
                if(window.AndroidBridge && AndroidBridge.onVideoUnavailable)
                  AndroidBridge.onVideoUnavailable(phrases[i]);
              }
              break;
            }
          }
        }
        var v = document.querySelector('video');
        if(v){
          var key = location.href + '|' + (v.currentSrc || v.src || '');
          if(key !== autoKey){
            autoKey = key; autoStart = Date.now();
            hasPlayed = false; userPaused = false;
            if(!v.__ptvPauseHook){
              v.__ptvPauseHook = true;
              v.addEventListener('playing', function(){ hasPlayed = true; });
              v.addEventListener('pause', function(){ if(hasPlayed) userPaused = true; });
            }
          }
          if(!v.paused) hasPlayed = true;
          if(v.paused && !hasPlayed && !userPaused && (Date.now()-autoStart) < 6000){
            var pr=v.play(); if(pr&&pr.catch)pr.catch(function(){});
          }
        }
      }catch(e){}
    }
    window.__ptvCropTick = tick;
    tick();
    setInterval(tick, 700);
  }catch(e){}
})();
""".trimIndent()
}
