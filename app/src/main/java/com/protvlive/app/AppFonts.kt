package com.protvlive.app

import android.content.Context
import android.graphics.Typeface
import android.view.View
import android.view.ViewGroup
import android.widget.TextView

/**
 * v1.2 font fix: bundled Noto Sans assets se load hota hai.
 * Pehle code har jagah Typeface.DEFAULT / DEFAULT_BOLD lagata tha, jis se
 * phone ka system font (kuch phones par handwritten theme) aa jata tha aur
 * theme mein diya gaya bundled font apply hi nahi hota tha.
 * Ab har screen par yehi saaf font chalega, phone theme jo bhi ho.
 */
object AppFonts {
    private var regularTf: Typeface? = null
    private var boldTf: Typeface? = null

    val regular: Typeface get() = regularTf ?: Typeface.DEFAULT
    val bold: Typeface get() = boldTf ?: Typeface.DEFAULT_BOLD

    fun init(ctx: Context) {
        if (regularTf != null) return
        try {
            regularTf = Typeface.createFromAsset(ctx.assets, "fonts/app_regular.ttf")
            boldTf = Typeface.createFromAsset(ctx.assets, "fonts/app_bold.ttf")
        } catch (e: Exception) {
            regularTf = Typeface.DEFAULT
            boldTf = Typeface.DEFAULT_BOLD
        }
    }

    /** Jin views par system default font hai un par bundled font lagao, bold waisa hi rakho. */
    fun applyTo(view: View?) {
        if (view == null) return
        if (view is TextView) {
            val tf = view.typeface
            view.typeface = if (tf != null && tf.isBold) bold else regular
        }
        if (view is ViewGroup) {
            for (i in 0 until view.childCount) applyTo(view.getChildAt(i))
        }
    }
}
