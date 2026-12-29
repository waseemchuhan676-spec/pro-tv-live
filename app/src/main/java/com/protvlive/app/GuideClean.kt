package com.protvlive.app

/**
 * v2.1 (Tamasha/Tapmad screenshots): GUIDE official pages app ke
 * andar khultay thay to install-app banner aur footer asal live
 * content se pehle nazar aata tha. User order: seedha live section
 * khule, install banner/footer hide/kam ho — sab guide channels.
 *
 * JS sirf presentation saaf karta hai: install/store banner aur
 * footer hide, phir Live heading/section par auto-scroll. Login,
 * subscription, video aur asal content ko haath nahi lagata.
 * Social guide cards par nahi lagta (wahan login/feed hi content hai).
 */
object GuideClean {
    val js: String = """
(function(){
  try{
    if(window.__ptvGuideClean){ if(window.__ptvGuideTick) window.__ptvGuideTick(); return; }
    window.__ptvGuideClean = true;
    var userMoved=false, scrolledTo='', started=Date.now();
    ['touchstart','wheel','keydown'].forEach(function(ev){
      window.addEventListener(ev,function(){userMoved=true;},{passive:true});
    });
    function norm(s){ return (s||'').replace(/\s+/g,' ').trim().toLowerCase(); }
    function visible(el){
      if(!el || !el.getBoundingClientRect) return false;
      var r=el.getBoundingClientRect(), st=getComputedStyle(el);
      return r.width>0 && r.height>0 && st.display!=='none' && st.visibility!=='hidden';
    }
    function hide(el){
      if(el && el!==document.body && el!==document.documentElement)
        el.style.setProperty('display','none','important');
    }
    function bannerRoot(el){
      var cur=el, best=null;
      for(var i=0;i<6 && cur && cur!==document.body;i++){
        var r=cur.getBoundingClientRect();
        var txt=norm(cur.innerText||cur.textContent);
        if(r.width>=window.innerWidth*0.55 && r.height>=28 && r.height<=300 &&
           txt.length<=260 && !cur.querySelector('video'))
          best=cur;
        cur=cur.parentElement;
      }
      return best || el;
    }
    function clean(){
      try{
        var css=document.getElementById('ptv-guide-clean-style');
        if(!css){
          css=document.createElement('style'); css.id='ptv-guide-clean-style';
          css.textContent=[
            'footer,[role="contentinfo"],.footer,#footer,.site-footer,.page-footer,',
            '[class*="app-install"],[id*="app-install"],[class*="install-app"],',
            '[id*="install-app"],[class*="smart-banner"],[id*="smart-banner"],',
            '[class*="app-banner"],[id*="app-banner"],[class*="download-app"],',
            '[id*="download-app"]{display:none!important}'
          ].join('');
          (document.head||document.documentElement).appendChild(css);
        }
        var phrases=['install our app','install app','for a better experience',
          'get it on google play','download on the app store',
          'explore it on appgallery','watch on your phone or tablet',
          'download our app','get the app'];
        var els=document.querySelectorAll('a,button,div,section,aside,span,p');
        for(var i=0;i<els.length;i++){
          var el=els[i];
          if(!visible(el) || el.querySelector('video')) continue;
          var txt=norm(el.innerText||el.textContent);
          if(!txt || txt.length>220) continue;
          for(var j=0;j<phrases.length;j++){
            if(txt.indexOf(phrases[j])>=0){ hide(bannerRoot(el)); break; }
          }
        }
        // Footer links wala bara block (About/Terms/Privacy + store badges)
        var blocks=document.querySelectorAll('div,section,aside');
        for(var k=0;k<blocks.length;k++){
          var b=blocks[k], bt=norm(b.innerText||b.textContent);
          if(bt.length>40 && bt.length<700 && !b.querySelector('video') &&
             bt.indexOf('privacy policy')>=0 &&
             (bt.indexOf('terms of use')>=0 || bt.indexOf('terms & conditions')>=0) &&
             (bt.indexOf('google play')>=0 || bt.indexOf('app store')>=0 ||
              bt.indexOf('appgallery')>=0 || bt.indexOf('powered by')>=0))
            hide(b);
        }
      }catch(e){}
    }
    function liveTarget(){
      var wanted=['live premium','live tv','live channels','live now',
        'watch live','live sports','live cricket','live matches','live'];
      var els=document.querySelectorAll('h1,h2,h3,h4,a,button,[role="heading"]');
      var best=null, bestScore=999;
      for(var i=0;i<els.length;i++){
        var el=els[i];
        if(!visible(el)) continue;
        var txt=norm(el.innerText||el.textContent);
        if(!txt || txt.length>60) continue;
        for(var j=0;j<wanted.length;j++){
          if(txt===wanted[j] || txt.indexOf(wanted[j])===0){
            var score=j*10 + txt.length;
            if(score<bestScore){ bestScore=score; best=el; }
            break;
          }
        }
      }
      return best;
    }
    function tick(){
      clean();
      if(userMoved || Date.now()-started>12000) return;
      var key=location.href;
      if(scrolledTo===key) return;
      var t=liveTarget();
      if(t){
        var y=t.getBoundingClientRect().top + window.pageYOffset - 54;
        if(y>40){
          window.scrollTo(0,y);
          scrolledTo=key;
        } else if(y>-80) scrolledTo=key;
      }
    }
    window.__ptvGuideTick=tick;
    tick();
    [400,900,1600,2600,4200,6500,9500].forEach(function(ms){setTimeout(tick,ms);});
    try{
      new MutationObserver(function(){ clean(); })
        .observe(document.documentElement,{childList:true,subtree:true});
    }catch(e){}
  }catch(e){}
})();
""".trimIndent()
}
