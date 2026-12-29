package com.protvlive.app

/**
 * v2.4 (user screenshot ARY Qtv): LIVE channel jo YouTube embed
 * nahi hai, us ka official page app ke andar khulta tha to upar
 * site header, beech mein bari khali jagah aur video chota sa
 * neeche nazar aata tha. User: video full width, top par, crop,
 * autoplay.
 *
 * JS official page ke asal player (video / player iframe) ko
 * dhoond kar screen ke top par full-width 16:9 pin kar deta hai,
 * baqi page (header, khali jagah, footer) hide ho jata hai.
 * Player der se load ho to tick dobara dhoondta hai. Autoplay
 * sirf shuru mein; user pause kar de to code khud play nahi
 * karta (v1.9 wala usool). Login/content ko haath nahi lagata —
 * sirf presentation hai, stream official site se hi aati hai.
 */
object OfficialVideoCrop {
    val js: String = """
(function(){
  try{
    if(window.__ptvOffCrop){ if(window.__ptvOffCropTick) window.__ptvOffCropTick(); return; }
    window.__ptvOffCrop = true;
    var started = Date.now(), hasPlayed=false, userPaused=false,
        playClicks=0, pinned=null;
    function ensureStyle(){
      if(document.getElementById('ptv-off-crop-style')) return;
      var s=document.createElement('style'); s.id='ptv-off-crop-style';
      s.textContent=[
        'html,body{overflow:hidden!important;background:#000!important;margin:0!important;padding:0!important}',
        'header,nav,footer,[role="banner"],[role="navigation"],[role="contentinfo"]{display:none!important}',
        'body *{visibility:hidden!important}',
        '.ptv-keep,.ptv-keep *{visibility:visible!important}'
      ].join('\n');
      (document.head||document.documentElement).appendChild(s);
    }
    function score(el){
      var r=el.getBoundingClientRect();
      if(r.width<80 || r.height<45) return -1;
      var src=((el.getAttribute&&el.getAttribute('src'))||'').toLowerCase();
      if(src.indexOf('doubleclick')>=0 || src.indexOf('googlesyndication')>=0 ||
         src.indexOf('facebook.com/plugins')>=0) return -1;
      var sc=r.width*r.height/1000;
      if(el.tagName==='VIDEO') sc+=5000;
      ['player','stream','live','embed','video','jw','vjs'].forEach(function(k){
        if(src.indexOf(k)>=0) sc+=800;
        var idc=((el.id||'')+' '+(el.className||'')).toLowerCase();
        if(idc.indexOf(k)>=0) sc+=300;
      });
      return sc;
    }
    function candidate(){
      var els=document.querySelectorAll('video,iframe');
      var best=null, bestScore=0;
      for(var i=0;i<els.length;i++){
        var sc=score(els[i]);
        if(sc>bestScore){ bestScore=sc; best=els[i]; }
      }
      // Player aksar aik wrapper div ke andar hota hai (controls
      // samait) — video mila to us ke qareebi player wrapper ko
      // pin karo taake controls bhi sath aayen, warna element khud.
      if(best && best.tagName==='VIDEO'){
        var cur=best.parentElement;
        for(var j=0;j<3 && cur && cur!==document.body;j++){
          var idc=((cur.id||'')+' '+(cur.className||'')).toLowerCase();
          if(/player|video|stream|jw|vjs|plyr/.test(idc)) return cur;
          cur=cur.parentElement;
        }
      }
      return best;
    }
    function pin(el){
      ensureStyle();
      var cur=el;
      while(cur && cur!==document.documentElement){
        if(cur.classList) cur.classList.add('ptv-keep');
        cur=cur.parentElement;
      }
      el.style.setProperty('position','fixed','important');
      el.style.setProperty('top','0','important');
      el.style.setProperty('left','0','important');
      el.style.setProperty('width','100vw','important');
      el.style.setProperty('height','56.25vw','important');
      el.style.setProperty('max-width','100vw','important');
      el.style.setProperty('margin','0','important');
      el.style.setProperty('padding','0','important');
      el.style.setProperty('border','0','important');
      el.style.setProperty('background','#000','important');
      el.style.setProperty('display','block','important');
      el.style.setProperty('visibility','visible','important');
      el.style.setProperty('opacity','1','important');
      el.style.setProperty('transform','none','important');
      el.style.setProperty('z-index','2147483647','important');
      if(el.tagName==='IFRAME'){
        try{ el.setAttribute('allow','autoplay; encrypted-media; fullscreen; picture-in-picture'); }catch(e){}
      }
      var v=el.tagName==='VIDEO'?el:el.querySelector('video');
      if(v){
        v.style.setProperty('width','100%','important');
        v.style.setProperty('height','100%','important');
        v.style.setProperty('object-fit','contain','important');
        v.style.setProperty('background','#000','important');
      }
      pinned=el;
    }
    function autoplay(){
      if(userPaused || Date.now()-started>9000) return;
      var v=document.querySelector('video');
      if(v){
        if(!v.__ptvOffHook){
          v.__ptvOffHook=true;
          v.addEventListener('playing',function(){hasPlayed=true;});
          v.addEventListener('pause',function(){if(hasPlayed)userPaused=true;});
        }
        if(!v.paused){
          hasPlayed=true;
          // v2.7 Noor TV: sound ke sath autoplay. Muted fallback
          // se chala ho to chalney ke baad sound khud on karo
          // (user ne khud mute kiya ho to dobara nahi — ye sirf
          // shuru ke 9s window mein hai, userPaused par rukta hai).
          try{ if(v.muted){ v.muted=false; v.volume=1; } }catch(e){}
          return;
        }
        if(hasPlayed) return;
        try{
          v.muted=false; v.volume=1;
          var pr=v.play();
          if(pr&&pr.catch)pr.catch(function(){
            try{ v.muted=true; var p2=v.play();
              if(p2&&p2.catch)p2.catch(function(){}); }catch(e){}
          });
        }catch(e){}
        return;
      }
      // Iframe player: sirf wazeh play button par click (overlay
      // sirf paused halat mein dikhta hai), zyada se zyada 3 dafa.
      if(playClicks<3){
        var btn=document.querySelector(
          '.jw-icon-display,.vjs-big-play-button,.plyr__control--overlaid,'+
          '[class*="play-button"],[class*="playButton"],[aria-label="Play"]');
        if(btn){
          var r=btn.getBoundingClientRect();
          if(r.width>0 && r.height>0){ playClicks++; try{btn.click();}catch(e){} }
        }
      }
    }
    function tick(){
      try{
        ensureStyle();
        window.scrollTo(0,0);
        var el=candidate();
        if(el) pin(el);
        autoplay();
        if(window.AndroidBridge && AndroidBridge.onPlayerTop)
          AndroidBridge.onPlayerTop(0, window.innerWidth*9/16);
      }catch(e){}
    }
    window.__ptvOffCropTick=tick;
    tick();
    setInterval(tick,700);
  }catch(e){}
})();
""".trimIndent()
}
