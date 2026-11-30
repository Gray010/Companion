package com.gray010.companion

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.PixelFormat
import android.graphics.Rect
import android.graphics.RectF
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.view.animation.DecelerateInterpolator
import android.view.animation.OvershootInterpolator

/**
 * Boo sits in the camera hole (punch-hole cutout): a 48dp overlay window centred on the cutout, nothing else.
 * Touches outside him pass straight through to the app underneath. Tap him to open the catch-up card (Hud).
 * Badge = items waiting. Idle: a squash-blink every 4-9 s, otherwise nothing animates.
 */
@SuppressLint("ViewConstructor")
class Floater(ctx: Context, private val onTap: (Anchor) -> Unit) : View(ctx) {

    private val dp = resources.displayMetrics.density
    private val wm = ctx.getSystemService(WindowManager::class.java)
    private val size = (48 * dp).toInt()
    private val handler = Handler(Looper.getMainLooper())
    private val blinkTick = Runnable { blink() }

    var count = -1 // set to 0 in init, so the first real value counts as a change
        set(v) {
            val was = field
            field = v
            contentDescription = if (v == 0) "Boo. Tap to catch up." else "Boo, $v new. Tap to catch up."
            invalidate()
            if (isAttachedToWindow && was <= 0 && v > 0) wake()
        }

    private val params = WindowManager.LayoutParams(
        size, size,
        WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
        WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
        PixelFormat.TRANSLUCENT,
    ).apply {
        gravity = Gravity.TOP or Gravity.START
        // Coordinates are full-screen, so the cutout doesn't push him off the spot we place him on.
        layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS
    }

    private val face = Paint(Paint.FILTER_BITMAP_FLAG)
    private val badge = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF0A84FF.toInt() }
    private val badgeText = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFFFFFFFF.toInt()
        textSize = 11 * resources.displayMetrics.scaledDensity
        textAlign = Paint.Align.CENTER
        typeface = resources.getFont(R.font.inter)
        fontVariationSettings = "'wght' 700" // Inter ships as one variable font
        fontFeatureSettings = "tnum"
    }
    private val art: Bitmap = BitmapFactory.decodeResource(resources, R.drawable.boo_peek)

    init {
        isClickable = true
        count = 0
    }

    /** Places him over the cutout and shows him. */
    fun show() {
        if (isAttachedToWindow) return
        place()
        wm.addView(this, params)
        scheduleBlink()
    }

    fun hide() { if (isAttachedToWindow) wm.removeView(this) }

    /** Re-centres him on the cutout after the screen changes (rotation, folding). */
    fun redock() {
        if (!isAttachedToWindow) return
        place()
        wm.updateViewLayout(this, params)
    }

    /** Centre of the camera cutout, from the window's own cutout rect; a top-centre fallback when there is none. */
    private fun place() {
        val m = wm.currentWindowMetrics
        val hole: Rect = m.windowInsets.displayCutout?.boundingRects?.firstOrNull()
            ?: Rect(m.bounds.centerX() - (10 * dp).toInt(), 0, m.bounds.centerX() + (10 * dp).toInt(), (10 * dp).toInt())
        params.x = hole.centerX() - size / 2
        params.y = hole.centerY() - size / 2
    }

    override fun onDraw(c: Canvas) {
        c.drawBitmap(art, null, RectF(0f, 0f, width.toFloat(), height.toFloat()), face)
        if (count > 0) {
            val label = if (count > 99) "99+" else count.toString()
            val h = 18 * dp
            val w = maxOf(h, badgeText.measureText(label) + 8 * dp)
            val bx = width - w
            val by = height - h
            c.drawRoundRect(bx, by, bx + w, by + h, h / 2, h / 2, badge)
            val fm = badgeText.fontMetrics
            c.drawText(label, bx + w / 2, by + h / 2 - (fm.ascent + fm.descent) / 2, badgeText)
        }
    }

    // ---- tap, press, idle blink, wake-up pop ----

    @SuppressLint("ClickableViewAccessibility") // performClick() is called on tap below
    override fun onTouchEvent(e: MotionEvent): Boolean {
        when (e.actionMasked) {
            MotionEvent.ACTION_DOWN -> press(0.9f)
            MotionEvent.ACTION_UP -> { press(1f); performClick() }
            MotionEvent.ACTION_CANCEL -> press(1f)
        }
        return true
    }

    override fun performClick(): Boolean {
        super.performClick()
        onTap(Anchor(params.x + size / 2, params.y + size, false)) // the card grows out from his bottom edge
        return true
    }

    /** Presses in while held and springs back on release. */
    private fun press(s: Float) {
        animate().cancel()
        animate().scaleX(s).scaleY(s).setDuration(120).setInterpolator(DecelerateInterpolator()).start()
    }

    /** New items: he pops up and settles, once. */
    private fun wake() {
        animate().cancel()
        scaleX = 0.7f; scaleY = 0.7f
        animate().scaleX(1f).scaleY(1f).setDuration(380).setInterpolator(OvershootInterpolator(2f)).start()
    }

    /** Squash instead of an eyelid: the art has no eye coordinates yet. shortcut: real eyelid once the art gives eye positions. */
    private fun blink() {
        if (!isAttachedToWindow) return
        animate().scaleY(0.15f).setDuration(90).withEndAction { animate().scaleY(1f).setDuration(120).start() }.start()
        scheduleBlink()
    }

    private fun scheduleBlink() { handler.removeCallbacks(blinkTick); handler.postDelayed(blinkTick, (4000L..9000L).random()) }

    override fun onDetachedFromWindow() {
        handler.removeCallbacks(blinkTick)
        super.onDetachedFromWindow()
    }
}
