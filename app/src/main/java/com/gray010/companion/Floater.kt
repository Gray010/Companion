package com.gray010.companion

import android.animation.ValueAnimator
import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.BitmapShader
import android.graphics.Canvas
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PixelFormat
import android.graphics.RectF
import android.graphics.Shader
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.ViewConfiguration
import android.view.WindowInsets
import android.view.WindowManager
import android.view.animation.DecelerateInterpolator

/**
 * Boo on the screen edge (mockup D-floater): with nothing new he rests at 40%, half tucked into the edge, no badge;
 * when something arrives he slides out full with the count badge. A 60dp half-pill with his face.
 * Drag it up/down or across; it snaps to the nearest edge and remembers where it sat.
 * A plain View drawn once per change: no animation loop, nothing runs while it sits still.
 */
@SuppressLint("ViewConstructor")
class Floater(ctx: Context, private val onTap: () -> Unit) : View(ctx) {

    private val dp = resources.displayMetrics.density
    private val wm = ctx.getSystemService(WindowManager::class.java)
    private val prefs = ctx.getSharedPreferences("boo", Context.MODE_PRIVATE)

    private val body = 60 * dp
    private val pad = 12 * dp // room for the shadow; the window is the pill plus this margin
    private val overhang = 6 * dp // the comp tucks 6px past the screen edge, hiding the edge-side border
    private val tuck = 34 * dp // at rest, 34 of the 60dp hide past the edge (D-floater-rest)
    private val tucked get() = count == 0
    private var onLeft = prefs.getBoolean("floaterLeft", false)

    var count = -1 // set to 0 in init, so the first real value counts as a change
        set(v) {
            val was = tucked
            field = v
            contentDescription = if (v == 0) "${name()}. Tap to catch up." else "${name()}, $v new. Tap to catch up."
            invalidate()
            if (was != tucked && isAttachedToWindow && !dragging) slide()
        }

    private val params = WindowManager.LayoutParams(
        (body + 2 * pad).toInt(), (body + 2 * pad).toInt(),
        WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
        WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
        PixelFormat.TRANSLUCENT,
    ).apply { gravity = Gravity.TOP or Gravity.START }

    private val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF151B24.toInt(); setShadowLayer(9 * dp, 0f, 3 * dp, 0x66000000) }
    private val edge = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = dp; color = 0xFF2C3644.toInt() }
    private val faceBg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF0D1117.toInt() }
    private val face = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    private val badge = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF5AB4F0.toInt() }
    private val badgeText = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFF04121C.toInt()
        textSize = 12 * resources.displayMetrics.scaledDensity
        textAlign = Paint.Align.CENTER
        typeface = resources.getFont(R.font.inter)
        fontVariationSettings = "'wght' 700" // Inter ships as one variable font
        fontFeatureSettings = "tnum"
    }
    private val faceSize = 46 * dp
    private val art: Bitmap = BitmapFactory.decodeResource(resources, R.drawable.boo_peek)
    private val shape = Path()

    init {
        setLayerType(LAYER_TYPE_SOFTWARE, null) // the shadow layer on a path needs it; the view is tiny and redraws rarely
        isClickable = true
        count = 0
        face.shader = BitmapShader(art, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP)
    }

    fun show() {
        if (isAttachedToWindow) return
        params.y = prefs.getInt("floaterY", (screen().second * 0.2f).toInt())
        params.x = restX()
        alpha = if (tucked) REST_ALPHA else 1f
        wm.addView(this, params)
    }

    fun hide() { if (isAttachedToWindow) wm.removeView(this) }

    /** Screen size in px and the system-bar band to keep clear of, so he can always reach Boo. */
    private fun screen(): Triple<Int, Int, Pair<Int, Int>> {
        val m = wm.currentWindowMetrics
        val bars = m.windowInsets.getInsetsIgnoringVisibility(WindowInsets.Type.systemBars())
        return Triple(m.bounds.width(), m.bounds.height(), bars.top to bars.bottom)
    }

    private fun restX(): Int {
        val hide = if (tucked) tuck else overhang
        return if (onLeft) (-hide - pad).toInt() else (screen().first - body + hide - pad).toInt()
    }

    override fun onDraw(c: Canvas) {
        val l = pad
        val t = pad
        val r = RectF(l, t, l + body, t + body)
        val round = body / 2
        // Rounded on the side facing the screen, square on the side that tucks under the edge.
        val radii = if (onLeft) floatArrayOf(0f, 0f, round, round, round, round, 0f, 0f) else floatArrayOf(round, round, 0f, 0f, 0f, 0f, round, round)
        shape.reset()
        shape.addRoundRect(r, radii, Path.Direction.CW)
        c.drawPath(shape, fill)
        c.drawPath(shape, edge)

        // Face: object-fit cover into a 46dp circle, focal point 52% / 32% like the comp.
        val cx = r.centerX() + if (onLeft) overhang / 2 else -overhang / 2
        val cy = r.centerY()
        val s = faceSize / minOf(art.width, art.height)
        val m = Matrix().apply {
            setScale(s, s)
            postTranslate(cx - faceSize / 2 + (faceSize - art.width * s) * 0.52f, cy - faceSize / 2 + (faceSize - art.height * s) * 0.32f)
        }
        face.shader.setLocalMatrix(m)
        c.drawCircle(cx, cy, faceSize / 2, faceBg)
        c.drawCircle(cx, cy, faceSize / 2, face)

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

    @SuppressLint("ClickableViewAccessibility") // performClick() is called on tap below
    override fun onTouchEvent(e: MotionEvent): Boolean {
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
            MotionEvent.ACTION_UP -> if (dragging) settle() else { slide(); performClick() }
            MotionEvent.ACTION_CANCEL -> if (dragging) settle() else slide()
        }
        return true
    }

    override fun performClick(): Boolean {
        super.performClick()
        onTap()
        return true
    }

    private fun clampY(y: Int): Int {
        val (_, h, bars) = screen()
        return y.coerceIn(bars.first - pad.toInt(), h - bars.second - (body + pad).toInt())
    }

    /** Snap to the nearer edge (animation follows the system animation scale, so "remove animations" makes it instant). */
    private fun settle() {
        val centre = params.x + pad + body / 2
        val left = centre < screen().first / 2
        if (left != onLeft) { onLeft = left; invalidate() }
        prefs.edit().putBoolean("floaterLeft", onLeft).putInt("floaterY", params.y).apply()
        slide()
    }

    /** Glide to the resting spot for the current state (tucked + faded, or out + full). */
    private fun slide() {
        snap?.cancel()
        animate().alpha(if (tucked) REST_ALPHA else 1f).setDuration(220).start()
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
        params.x = restX(); params.y = clampY(params.y); alpha = if (tucked) REST_ALPHA else 1f
        wm.updateViewLayout(this, params)
    }

    private fun name() = prefs.getString("name", "Boo") ?: "Boo"

    private companion object { const val REST_ALPHA = 0.4f }
}
