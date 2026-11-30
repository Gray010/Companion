package com.gray010.companion

import android.animation.ValueAnimator
import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.PixelFormat
import android.graphics.RectF
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.VelocityTracker
import android.view.ViewConfiguration
import android.view.WindowInsets
import android.view.WindowManager
import android.view.animation.DecelerateInterpolator

/**
 * Boo on the screen edge (mockup D-floater): with nothing new he rests at 40%, half tucked into the edge, no badge;
 * when something arrives he slides out full with the count badge. Just Boo himself, 60dp, no frame or ring.
 * Drag it up/down or across; it snaps to the nearest edge and remembers where it sat.
 * Fling him at the edge (or drag him half off it) and he tucks away to a sliver until he's tapped or pulled back out.
 * A plain View drawn once per change: no animation loop, nothing runs while it sits still.
 */
@SuppressLint("ViewConstructor")
class Floater(ctx: Context, private val onTap: (Anchor) -> Unit) : View(ctx) {

    private val dp = resources.displayMetrics.density
    private val wm = ctx.getSystemService(WindowManager::class.java)
    private val prefs = ctx.getSharedPreferences("boo", Context.MODE_PRIVATE)

    private val body = 60 * dp
    private val pad = 12 * dp // room for the shadow; the window is the pill plus this margin
    private val tuck = 34 * dp // at rest, 34 of the 60dp hide past the edge (D-floater-rest)
    private val stashTuck = 46 * dp // tucked away by hand: a 14dp sliver stays out to grab
    private var stashed = prefs.getBoolean("floaterStashed", false)
    private val tucked get() = stashed || count == 0
    private var onLeft = prefs.getBoolean("floaterLeft", false)

    var count = -1 // set to 0 in init, so the first real value counts as a change
        set(v) {
            val was = tucked
            field = v
            contentDescription = if (v == 0) "${name()}. Tap to catch up. Fling to the edge to tuck away." else "${name()}, $v new. Tap to catch up."
            invalidate()
            if (isAttachedToWindow && !dragging && (was != tucked || stashed)) slide() // stashed: just brighten the sliver
        }

    private val params = WindowManager.LayoutParams(
        (body + 2 * pad).toInt(), (body + 2 * pad).toInt(),
        WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
        WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
        PixelFormat.TRANSLUCENT,
    ).apply { gravity = Gravity.TOP or Gravity.START }

    private val face = Paint(Paint.FILTER_BITMAP_FLAG)
    private val badge = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF0A84FF.toInt() }
    private val badgeText = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFFFFFFFF.toInt()
        textSize = 12 * resources.displayMetrics.scaledDensity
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

    fun show() {
        if (isAttachedToWindow) return
        params.y = prefs.getInt("floaterY", (screen().second * 0.2f).toInt())
        params.x = restX()
        alpha = restAlpha()
        wm.addView(this, params)
    }

    fun hide() { if (isAttachedToWindow) wm.removeView(this) }

    /** Screen size in px and the system-bar band to keep clear of, so he can always reach Boo. */
    private fun screen(): Triple<Int, Int, Pair<Int, Int>> {
        val m = wm.currentWindowMetrics
        val bars = m.windowInsets.getInsetsIgnoringVisibility(WindowInsets.Type.systemBars())
        return Triple(m.bounds.width(), m.bounds.height(), bars.top to bars.bottom)
    }

    /** Faded while resting; a stashed Boo with news brightens so the sliver is noticed. */
    private fun restAlpha() = if (!tucked) 1f else if (stashed && count > 0) 0.9f else REST_ALPHA

    /** Where the HUD grows from: his side facing the screen, at his resting spot. */
    private fun anchor(): Anchor {
        val x = restX() + pad.toInt()
        return Anchor(if (onLeft) x + body.toInt() else x, params.y + (pad + body / 2).toInt(), onLeft)
    }

    private fun restX(): Int {
        val hide = if (stashed) stashTuck else if (tucked) tuck else 0f
        return if (onLeft) (-hide - pad).toInt() else (screen().first - body + hide - pad).toInt()
    }

    override fun onDraw(c: Canvas) {
        val l = pad
        val t = pad
        val r = RectF(l, t, l + body, t + body)
        c.drawBitmap(art, null, r, face)

        if (count > 0) {
            val label = if (count > 99) "99+" else count.toString()
            val h = 20 * dp
            val w = maxOf(h, badgeText.measureText(label) + 10 * dp)
            val bx = if (onLeft) r.right - 4 * dp - w else r.left + 4 * dp
            val by = r.top + 4 * dp
            c.drawRoundRect(bx, by, bx + w, by + h, h / 2, h / 2, badge)
            val fm = badgeText.fontMetrics
            c.drawText(label, bx + w / 2, by + h / 2 - (fm.ascent + fm.descent) / 2, badgeText)
        }
    }

    // ---- drag, snap, tap ----

    private val slop = ViewConfiguration.get(ctx).scaledTouchSlop
    private var downX = 0f
    private var downY = 0f
    private var startX = 0
    private var startY = 0
    private var dragging = false
    private var snap: ValueAnimator? = null
    private var velocity: VelocityTracker? = null

    @SuppressLint("ClickableViewAccessibility") // performClick() is called on tap below
    override fun onTouchEvent(e: MotionEvent): Boolean {
        if (e.actionMasked == MotionEvent.ACTION_DOWN) { velocity?.recycle(); velocity = VelocityTracker.obtain() }
        // Screen coords: the window itself moves while he drags, so view-local ones would read as standing still.
        MotionEvent.obtain(e).also { it.setLocation(e.rawX, e.rawY); velocity?.addMovement(it); it.recycle() }
        when (e.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                snap?.cancel()
                animate().cancel()
                alpha = 1f // full while he's holding him
                downX = e.rawX; downY = e.rawY; startX = params.x; startY = params.y; dragging = false
            }
            MotionEvent.ACTION_MOVE -> {
                val dx = e.rawX - downX
                val dy = e.rawY - downY
                if (!dragging && dx * dx + dy * dy > slop * slop) dragging = true
                if (dragging) {
                    params.x = (startX + dx).toInt()
                    params.y = clampY((startY + dy).toInt())
                    wm.updateViewLayout(this, params)
                }
            }
            MotionEvent.ACTION_UP -> {
                velocity?.computeCurrentVelocity(1000)
                val vx = velocity?.xVelocity ?: 0f
                if (dragging) settle(vx)
                else if (stashed) stash(false) // a tap on the sliver brings him back out; the next tap opens the HUD
                else { slide(); performClick() }
                velocity?.recycle(); velocity = null
            }
            MotionEvent.ACTION_CANCEL -> { if (dragging) settle(0f) else slide(); velocity?.recycle(); velocity = null }
        }
        return true
    }

    override fun performClick(): Boolean {
        super.performClick()
        if (stashed) stash(false) else onTap(anchor())
        return true
    }

    private fun stash(on: Boolean) {
        stashed = on
        prefs.edit().putBoolean("floaterStashed", on).apply()
        slide()
    }

    private fun clampY(y: Int): Int {
        val (_, h, bars) = screen()
        return y.coerceIn(bars.first - pad.toInt(), h - bars.second - (body + pad).toInt())
    }

    /**
     * Snap to the nearer edge (animation follows the system animation scale, so "remove animations" makes it instant).
     * Flung toward that edge, or let go with his middle past it: tuck him away. Anywhere else: he's out again.
     */
    private fun settle(vx: Float) {
        val width = screen().first
        val centre = params.x + pad + body / 2
        val left = centre < width / 2
        if (left != onLeft) { onLeft = left; invalidate() }
        val fling = 900 * dp
        val toEdge = if (left) vx < -fling else vx > fling
        val pastEdge = if (left) centre < body / 4 else centre > width - body / 4
        stashed = toEdge || pastEdge
        prefs.edit().putBoolean("floaterLeft", onLeft).putInt("floaterY", params.y).putBoolean("floaterStashed", stashed).apply()
        slide()
    }

    /** Glide to the resting spot for the current state (tucked + faded, or out + full). */
    private fun slide() {
        snap?.cancel()
        animate().alpha(restAlpha()).setDuration(220).start()
        snap = ValueAnimator.ofInt(params.x, restX()).apply {
            duration = 220
            interpolator = DecelerateInterpolator(2f)
            addUpdateListener { if (isAttachedToWindow) { params.x = it.animatedValue as Int; wm.updateViewLayout(this@Floater, params) } }
            start()
        }
    }

    /** Re-dock after the screen size changes (rotation, folding). */
    fun redock() {
        if (!isAttachedToWindow) return
        params.x = restX(); params.y = clampY(params.y); alpha = restAlpha()
        wm.updateViewLayout(this, params)
    }

    private fun name() = prefs.getString("name", "Boo") ?: "Boo"

    private companion object { const val REST_ALPHA = 0.4f }
}
