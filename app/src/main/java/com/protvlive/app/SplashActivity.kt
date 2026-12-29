package com.protvlive.app

import android.app.Activity
import android.content.Intent
import android.content.pm.ActivityInfo
import android.view.KeyEvent
import android.graphics.*
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import kotlin.math.min
import kotlin.math.sin

/**
 * HV Player style animated splash: sirf static pic nahi.
 * Gold/blue logo zoom-bounce se aata hai, broadcast rings phailti hain,
 * logo par shine sweep guzarta hai, naam/tagline fade-in hota hai,
 * neeche gold loading line bharti hai. ~1.9 sec, tap se skip, phir Home.
 */
class SplashActivity : Activity() {
    private val handler = Handler(Looper.getMainLooper())
    private var navigated = false
    private val goHome = Runnable { navigate() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        AppFonts.init(this)
        if (TvMode.isTv(this)) requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        setContentView(SplashView(this))
        handler.postDelayed(goHome, 1900)
    }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        if (event.action == KeyEvent.ACTION_DOWN) { navigate(); return true }
        return super.dispatchKeyEvent(event)
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (event.action == MotionEvent.ACTION_DOWN) navigate()
        return true
    }

    private fun navigate() {
        if (navigated || isFinishing) return
        navigated = true
        handler.removeCallbacks(goHome)
        startActivity(Intent(this, MainActivity::class.java))
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
        finish()
    }

    override fun onDestroy() {
        handler.removeCallbacks(goHome)
        super.onDestroy()
    }

    private inner class SplashView(activity: Activity) : View(activity) {
        private val start = System.currentTimeMillis()
        private val navy = Color.parseColor("#123B7A")
        private val navyDeep = Color.parseColor("#050B1A")
        private val gold = Color.parseColor("#F2C14E")
        private val goldLight = Color.parseColor("#FFE9A8")
        private val logo: Bitmap? = run {
            val id = resources.getIdentifier("ic_launcher", "mipmap", packageName)
            if (id != 0) BitmapFactory.decodeResource(resources, id) else null
        }
        private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = AppFonts.bold; textAlign = Paint.Align.CENTER
        }

        private fun easeOutBack(t: Float): Float {
            val c = 1.70158f; val u = t - 1f
            return 1f + (c + 1f) * u * u * u + c * u * u
        }
        private fun clamp01(v: Float) = v.coerceIn(0f, 1f)

        override fun onDraw(canvas: Canvas) {
            val elapsed = (System.currentTimeMillis() - start).toFloat()
            val w = width.toFloat(); val h = height.toFloat()
            val cx = w / 2f; val cy = h * 0.42f

            // Deep blue gradient background
            paint.shader = LinearGradient(0f, 0f, w, h,
                intArrayOf(navy, Color.parseColor("#25165C"), navyDeep), null, Shader.TileMode.CLAMP)
            paint.style = Paint.Style.FILL
            canvas.drawRect(0f, 0f, w, h, paint)
            paint.shader = null

            // Broadcast rings: logo se gold lehrain phailti hain (video style)
            val baseR = min(w, h) * 0.30f
            for (i in 0..2) {
                val phase = ((elapsed / 1400f) + i * 0.33f) % 1f
                val r = baseR * (0.55f + phase * 1.15f)
                val alpha = ((1f - phase) * 130f).toInt().coerceIn(0, 255)
                paint.style = Paint.Style.STROKE
                paint.strokeWidth = 3f + (1f - phase) * 4f
                paint.color = gold; paint.alpha = alpha
                canvas.drawCircle(cx, cy, r, paint)
            }
            paint.alpha = 255

            // Logo: zoom + bounce + halki si saans (breathing) harkat
            val inT = clamp01(elapsed / 650f)
            val breathe = 1f + 0.015f * sin(elapsed / 280f)
            val scale = (0.55f + 0.45f * easeOutBack(inT)) * breathe
            val size = baseR * 1.55f * scale
            val logoAlpha = (clamp01(elapsed / 350f) * 255f).toInt()
            if (logo != null) {
                val half = size / 2f
                val dst = RectF(cx - half, cy - half, cx + half, cy + half)
                canvas.save()
                val clip = Path().apply { addCircle(cx, cy, half * 0.99f, Path.Direction.CW) }
                canvas.clipPath(clip)
                paint.style = Paint.Style.FILL; paint.alpha = logoAlpha
                canvas.drawBitmap(logo, null, dst, paint)
                // Shine sweep: roshni ki patti logo ke upar se guzarti hai
                val sweepT = clamp01((elapsed - 550f) / 750f)
                if (sweepT in 0.01f..0.99f) {
                    val sx = cx - half + sweepT * size * 1.4f
                    paint.shader = LinearGradient(
                        sx - size * 0.28f, cy - half, sx + size * 0.28f, cy + half,
                        intArrayOf(Color.TRANSPARENT, Color.argb(90, 255, 240, 190), Color.TRANSPARENT),
                        null, Shader.TileMode.CLAMP
                    )
                    canvas.drawRect(dst, paint)
                    paint.shader = null
                }
                canvas.restore()
                paint.alpha = 255
                // Gold kinara
                paint.style = Paint.Style.STROKE; paint.strokeWidth = 4f
                paint.color = gold; paint.alpha = logoAlpha
                canvas.drawCircle(cx, cy, half * 0.99f, paint)
                paint.alpha = 255
            }

            // Naam + tagline fade/slide-in
            val nameT = clamp01((elapsed - 500f) / 500f)
            val nameY = cy + baseR * 1.05f + (1f - nameT) * 36f
            textPaint.color = goldLight
            textPaint.alpha = (nameT * 255f).toInt()
            textPaint.textSize = min(w, h) * 0.085f
            canvas.drawText("Pro TV Live", cx, nameY, textPaint)
            val tagT = clamp01((elapsed - 800f) / 500f)
            textPaint.color = Color.parseColor("#B9C6E4")
            textPaint.alpha = (tagT * 255f).toInt()
            textPaint.textSize = min(w, h) * 0.038f
            textPaint.typeface = AppFonts.regular
            canvas.drawText("Pakistan • India • Live TV", cx, nameY + min(w, h) * 0.075f, textPaint)
            textPaint.typeface = AppFonts.bold
            textPaint.alpha = 255

            // Neeche gold loading line
            val loadT = clamp01(elapsed / 1750f)
            val barW = w * 0.52f; val barX = cx - barW / 2f; val barY = h * 0.86f
            paint.style = Paint.Style.FILL
            paint.color = Color.parseColor("#1B3568")
            canvas.drawRoundRect(RectF(barX, barY, barX + barW, barY + 8f), 4f, 4f, paint)
            paint.color = gold
            if (loadT > 0f) canvas.drawRoundRect(
                RectF(barX, barY, barX + barW * loadT, barY + 8f), 4f, 4f, paint)

            if (elapsed < 2100f) postInvalidateDelayed(16)
        }
    }
}
