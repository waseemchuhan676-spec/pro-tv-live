package com.protvlive.app

import android.app.Activity
import android.app.UiModeManager
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.speech.RecognizerIntent
import android.util.TypedValue
import android.view.View
import android.view.ViewGroup
import android.webkit.WebView
import android.widget.TextView
import android.widget.Toast
import java.util.Collections
import java.util.WeakHashMap

/**
 * v2.5 TV mode (user order: sab implement) — aik hi APK mobile + LED TV.
 * TV detect ho to: gold focus highlight + scale, bara text (10-foot UI),
 * overscan safe margin. Mobile par ye sab bilkul apply nahi hota.
 */
object TvMode {
    private var cached: Boolean? = null
    private val scaled: MutableSet<View> =
        Collections.newSetFromMap(WeakHashMap<View, Boolean>())

    fun isTv(ctx: Context): Boolean {
        cached?.let { return it }
        val ui = ctx.getSystemService(Context.UI_MODE_SERVICE) as? UiModeManager
        val tv = ui?.currentModeType == Configuration.UI_MODE_TYPE_TELEVISION ||
            ctx.packageManager.hasSystemFeature("android.software.leanback")
        cached = tv
        return tv
    }

    /** Overscan: purani LED par kinara na kate — 5% safe margin. */
    fun overscan(root: View) {
        if (!isTv(root.context)) return
        val dm = root.resources.displayMetrics
        val px = (dm.widthPixels * 0.05f).toInt()
        val py = (dm.heightPixels * 0.05f).toInt()
        root.setPadding(px, py, px, py)
    }

    private fun focusBorder(ctx: Context): GradientDrawable {
        val d = ctx.resources.displayMetrics.density
        return GradientDrawable().apply {
            setColor(Color.TRANSPARENT)
            cornerRadius = 18 * d
            setStroke((3 * d).toInt().coerceAtLeast(2), Color.parseColor("#F2C14E"))
        }
    }

    /**
     * Poori view tree par TV focus + bara text. Dynamic render ke baad
     * dobara bulana safe hai (text scale aik hi dafa lagta hai).
     */
    fun apply(root: View) {
        if (!isTv(root.context)) return
        walk(root)
    }

    private fun walk(v: View) {
        if (v is ViewGroup) {
            v.clipChildren = false
            v.clipToPadding = false
        }
        if (v is TextView && v !is android.widget.EditText && scaled.add(v)) {
            // 10-foot UI: body text kam az kam ~18sp ke qareeb
            v.setTextSize(TypedValue.COMPLEX_UNIT_PX, v.textSize * 1.32f)
        }
        if (v.isFocusable && v !is WebView) {
            v.setOnFocusChangeListener { view, hasFocus ->
                if (hasFocus) {
                    view.foreground = focusBorder(view.context)
                    view.animate().scaleX(1.06f).scaleY(1.06f).setDuration(120).start()
                    view.elevation = 12f * view.resources.displayMetrics.density
                    view.bringToFront()
                } else {
                    view.foreground = null
                    view.animate().scaleX(1f).scaleY(1f).setDuration(120).start()
                    view.elevation = 0f
                }
            }
        }
        if (v is ViewGroup) {
            for (i in 0 until v.childCount) walk(v.getChildAt(i))
        }
    }

    /** Voice search: system recognizer (TV remote mic / phone mic), koi permission nahi chahiye. */
    fun startVoice(activity: Activity, requestCode: Int, prompt: String) {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_PROMPT, prompt)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
        }
        try {
            activity.startActivityForResult(intent, requestCode)
        } catch (e: Exception) {
            Toast.makeText(activity,
                "Voice search is device par available nahi hai.",
                Toast.LENGTH_LONG).show()
        }
    }

    fun voiceResult(data: Intent?): String? =
        data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            ?.firstOrNull()?.trim()?.takeIf { it.isNotBlank() }

    /**
     * Remote OK / media play-pause: official page ka <video> toggle,
     * embed iframe ho to YouTube player ko postMessage command.
     * User pause kare to code khud dobara play nahi karta — sirf
     * remote dabane par hi toggle hota hai.
     */
    fun togglePlayPause(web: WebView) {
        web.evaluateJavascript(
            "(function(){var v=document.querySelector('video');" +
            "if(v){if(v.paused){v.play();}else{v.pause();}return;}" +
            "var f=document.querySelector('iframe');" +
            "if(f&&f.contentWindow){window.__ptvPaused=!window.__ptvPaused;" +
            "var cmd=window.__ptvPaused?'pauseVideo':'playVideo';" +
            "f.contentWindow.postMessage(JSON.stringify({event:'command',func:cmd,args:[]}),'*');}" +
            "})();", null)
    }
}
