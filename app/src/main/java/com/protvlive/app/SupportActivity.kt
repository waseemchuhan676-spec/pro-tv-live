package com.protvlive.app

import android.app.Activity
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.content.Intent
import android.content.pm.ActivityInfo
import android.os.Bundle
import android.view.Gravity
import android.view.inputmethod.EditorInfo
import android.widget.*

/**
 * Support chat screen — More se khulta hai.
 * Jawab SupportBot deta hai (phone ke andar, koi server nahi).
 * Chat history phone par save rehti hai, Clear se saaf ho jati hai.
 */
class SupportActivity : Activity() {
    private val bg = Color.parseColor("#050B1A")
    private val card = Color.parseColor("#162B52")
    private val gold = Color.parseColor("#F2C14E")
    private val white = Color.WHITE
    private val muted = Color.parseColor("#B9C8E8")
    private lateinit var messages: LinearLayout
    private lateinit var scroll: ScrollView
    private lateinit var input: EditText
    private val prefs by lazy { getSharedPreferences("protv", MODE_PRIVATE) }
    // Labels English; chatbot jawab sawal ki zuban (Urdu/Hindi/Roman/English) mein deta hai.
    private fun appLang() = "English"
    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
    private fun round(color: Int, radius: Int): GradientDrawable {
        fun sh(v: Int, f: Float) = if (f >= 0f) (v + (255 - v) * f).toInt()
            else (v * (1f + f)).toInt()
        val light = Color.rgb(sh(Color.red(color), .18f), sh(Color.green(color), .18f), sh(Color.blue(color), .18f))
        val dark = Color.rgb(sh(Color.red(color), -.25f), sh(Color.green(color), -.25f), sh(Color.blue(color), -.25f))
        return GradientDrawable(GradientDrawable.Orientation.TL_BR,
            intArrayOf(light, color, dark)).apply { cornerRadius = dp(radius).toFloat() }
    }

    private fun title(key: String): String = mapOf(
        "title" to "💬 Support Chat", "hint" to "Write your question in Urdu, Hindi or English…",
        "send" to "Send", "clear" to "Clear chat", "back" to "Back")[key] ?: key

    override fun onCreate(s0: Bundle?) {
        super.onCreate(s0)
        AppFonts.init(this)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = GradientDrawable(GradientDrawable.Orientation.TL_BR,
                intArrayOf(Color.parseColor("#0A1E46"), Color.parseColor("#123B7A"),
                    Color.parseColor("#25165C"), bg))
        }
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(8), dp(10), dp(12), dp(6))
        }
        header.addView(backArrowButton(this) { finish() })
        header.addView(TextView(this).apply {
            text = title("title"); textSize = 20f; setTextColor(gold)
            typeface = AppFonts.bold
            layoutParams = LinearLayout.LayoutParams(0, -2, 1f)
        })
        header.addView(Button(this).apply {
            text = title("clear"); textSize = 14f; isAllCaps = false
            setTextColor(muted); background = null
            setOnClickListener {
                prefs.edit().remove("support_chat").apply()
                messages.removeAllViews()
                addBubble(SupportBot.greeting(appLang()), false, save = true)
            }
        })
        root.addView(header)

        scroll = ScrollView(this).apply {
            layoutParams = LinearLayout.LayoutParams(-1, 0, 1f)
        }
        messages = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(14), dp(8), dp(14), dp(12))
        }
        scroll.addView(messages)
        root.addView(scroll)

        // Aam sawal — aik tap par jawab
        val chipRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        for (q in SupportBot.quickQuestions(appLang())) {
            chipRow.addView(Button(this).apply {
                text = q; textSize = 14f; isAllCaps = false; setTextColor(white)
                background = round(card, 20)
                layoutParams = LinearLayout.LayoutParams(-2, dp(44)).apply {
                    rightMargin = dp(8) }
                setPadding(dp(14), 0, dp(14), 0)
                setOnClickListener { ask(q) }
            })
        }
        root.addView(HorizontalScrollView(this).apply {
            isHorizontalScrollBarEnabled = false; addView(chipRow)
            setPadding(dp(14), dp(4), dp(14), dp(6))
        })

        val inputRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(14), dp(4), dp(14), dp(14))
        }
        input = EditText(this).apply {
            hint = title("hint"); setHintTextColor(muted); setTextColor(white)
            textSize = 16f; background = round(card, 14)
            setPadding(dp(14), dp(12), dp(14), dp(12))
            imeOptions = EditorInfo.IME_ACTION_SEND
            setSingleLine(false); maxLines = 3
            layoutParams = LinearLayout.LayoutParams(0, -2, 1f).apply { rightMargin = dp(8) }
            setOnEditorActionListener { _, actionId, _ ->
                if (actionId == EditorInfo.IME_ACTION_SEND) { sendFromInput(); true }
                else false
            }
        }
        inputRow.addView(input)
        inputRow.addView(Button(this).apply {
            text = "🎤"; isAllCaps = false; textSize = 18f
            contentDescription = "Voice question"
            setTextColor(white); background = round(card, 14)
            layoutParams = LinearLayout.LayoutParams(dp(56), dp(52)).apply { rightMargin = dp(8) }
            setPadding(0, 0, 0, 0)
            setOnClickListener { TvMode.startVoice(this@SupportActivity, 79, "Apna sawal bolen") }
        })
        inputRow.addView(Button(this).apply {
            text = title("send"); textSize = 16f; isAllCaps = false
            setTextColor(Color.parseColor("#081733")); typeface = AppFonts.bold
            background = round(gold, 14)
            layoutParams = LinearLayout.LayoutParams(-2, dp(52))
            setPadding(dp(20), 0, dp(20), 0)
            setOnClickListener { sendFromInput() }
        })
        root.addView(inputRow)
        setContentView(root)
        AppFonts.applyTo(root)
        TvMode.overscan(root); TvMode.apply(root)
        if (TvMode.isTv(this))
            requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE

        restore()
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        @Suppress("DEPRECATION") super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 79 && resultCode == RESULT_OK) {
            TvMode.voiceResult(data)?.let { ask(it) }
        }
    }

    private fun sendFromInput() {
        val text = input.text.toString().trim()
        if (text.isEmpty()) return
        input.setText("")
        ask(text)
    }

    private fun ask(question: String) {
        addBubble(question, true, save = true)
        // Halki si dair, taake chat asal lage; jawab phone ke andar se foran banta hai
        messages.postDelayed({
            addBubble(SupportBot.reply(question, appLang()), false, save = true)
        }, 450)
    }

    private fun addBubble(text: String, mine: Boolean, save: Boolean) {
        val bubble = TextView(this).apply {
            typeface = AppFonts.regular
            this.text = text; textSize = 15f
            setTextColor(if (mine) Color.parseColor("#081733") else white)
            background = round(if (mine) gold else card, 16)
            setPadding(dp(14), dp(10), dp(14), dp(10))
            layoutParams = LinearLayout.LayoutParams(-2, -2).apply {
                gravity = if (mine) Gravity.END else Gravity.START
                bottomMargin = dp(8)
                if (mine) leftMargin = dp(48) else rightMargin = dp(48)
            }
        }
        messages.addView(bubble); TvMode.apply(bubble)
        scroll.post { scroll.fullScroll(ScrollView.FOCUS_DOWN) }
        if (save) {
            val old = prefs.getString("support_chat", "") ?: ""
            val lines = (old.split("\n").filter { it.isNotBlank() } +
                ((if (mine) "U\t" else "B\t") + text.replace("\n", "\\n")))
                .takeLast(60)
            prefs.edit().putString("support_chat", lines.joinToString("\n")).apply()
        }
    }

    private fun restore() {
        val saved = prefs.getString("support_chat", "") ?: ""
        if (saved.isBlank()) {
            addBubble(SupportBot.greeting(appLang()), false, save = true)
            return
        }
        for (line in saved.split("\n")) {
            if (line.length < 2) continue
            addBubble(line.substring(2).replace("\\n", "\n"), line[0] == 'U', save = false)
        }
    }
}
