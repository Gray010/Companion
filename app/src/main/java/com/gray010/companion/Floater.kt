package com.gray010.companion

import android.content.Context
import android.graphics.PixelFormat
import android.graphics.Rect
import android.os.Handler
import android.os.Looper
import android.os.PowerManager
import android.view.Gravity
import android.view.WindowManager
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import kotlin.math.roundToInt

/**
 * Boo's island at the camera cutout, Dynamic Island style.
 * At rest nothing is drawn: the window is just an invisible tap target around the hole.
 * News (or a tap) grows a black pill out of the hole on a spring, Boo on the left of the camera, the sender on the right;
 * it shrinks back into the hole after a few seconds. Tap = the catch-up card grows down out of the island.
 * Only the pill's own area is ours, so taps anywhere else reach the app underneath. Nothing animates at rest.
 */
class Floater(private val ctx: Context, private val onTap: (Anchor) -> Unit) {

    private val dp = ctx.resources.displayMetrics.density
    private val wm = ctx.getSystemService(WindowManager::class.java)
    private val owner = OverlayOwner()
    private val handler = Handler(Looper.getMainLooper())
    private val tuckIn = Runnable { out = false }
    private var view: ComposeView? = null

    var count by mutableIntStateOf(0)
    private var out by mutableStateOf(false) // pill showing
    private var text by mutableStateOf("")

    // Geometry, in screen px, from the cutout rect (see place()).
    private var hole = Rect()
    private var winY = 0
    private var pillH = 0
    private val outW = (240 * dp).toInt()
    private val outWin = outW + (24 * dp).toInt() // room for the spring's overshoot so the pill's ends aren't clipped
    private val restW get() = hole.width() + (32 * dp).toInt()

    fun show() {
        if (view != null) return
        place()
        val v = ComposeView(ctx).apply {
            setViewTreeLifecycleOwner(owner)
            setViewTreeSavedStateRegistryOwner(owner)
            setContent { Island() }
        }
        owner.start()
        wm.addView(v, params(restW))
        view = v
    }

    fun hide() {
        handler.removeCallbacks(tuckIn)
        view?.let { runCatching { wm.removeView(it) } }
        view = null
        owner.destroy()
    }

    /** Re-measure the cutout after the screen changes (rotation, folding). */
    fun redock() { place(); resize(if (out) outWin else restW) }

    /** Grow out of the hole with a line (the sender of a new notification), then tuck back in. Silent with the screen off. */
    fun say(line: String) {
        if (view == null || !ctx.getSystemService(PowerManager::class.java).isInteractive) return
        text = line
        if (!out) { resize(outWin); out = true }
        handler.removeCallbacks(tuckIn)
        handler.postDelayed(tuckIn, PEEK_MS)
    }

    private fun tap() {
        handler.removeCallbacks(tuckIn)
        out = false
        onTap(Anchor(hole.centerX(), winY + pillH))
    }

    /** Where the hole is: the window's cutout rect, or a small top-centre spot when the phone reports none. */
    private fun place() {
        val m = wm.currentWindowMetrics
        hole = m.windowInsets.displayCutout?.boundingRects?.firstOrNull()
            ?: Rect(m.bounds.centerX() - (6 * dp).toInt(), (8 * dp).toInt(), m.bounds.centerX() + (6 * dp).toInt(), (20 * dp).toInt())
        winY = maxOf(0, hole.top - (6 * dp).toInt())
        pillH = maxOf((36 * dp).toInt(), hole.bottom - winY + (6 * dp).toInt())
    }

    private fun params(w: Int) = WindowManager.LayoutParams(
        w, pillH + (8 * dp).toInt(),
        WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
        WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
        PixelFormat.TRANSLUCENT,
    ).apply {
        gravity = Gravity.TOP or Gravity.START
        // Full-screen coordinates, so the cutout doesn't push the window off the hole.
        layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS
        x = hole.centerX() - w / 2
        y = winY
    }

    /** The window is resized only twice per peek (out, then back to rest), never per frame. */
    private fun resize(w: Int) { view?.takeIf { it.isAttachedToWindow }?.let { wm.updateViewLayout(it, params(w)) } }

    /**
     * p = 0: nothing drawn. As p grows the pill swells from a hole-sized dot (centred on the camera) into the full pill;
     * the spring's slight overshoot is the "alive" bounce. Content fades in only once the pill is mostly open.
     */
    @Composable
    private fun Island() {
        val t = remember { Animatable(0f) }
        LaunchedEffect(out) {
            if (out) t.animateTo(1f, spring(dampingRatio = 0.75f, stiffness = Spring.StiffnessMediumLow))
            else { t.animateTo(0f, spring(dampingRatio = 1f, stiffness = Spring.StiffnessMedium)); resize(restW) }
        }
        val d = LocalDensity.current
        Box(
            Modifier.fillMaxSize()
                .semantics { contentDescription = if (count > 0) "Boo, $count new. Tap to catch up." else "Boo. Tap to catch up." }
                .pointerInput(Unit) { detectTapGestures { tap() } },
        ) {
            val p = t.value
            if (p > 0.01f) {
                val dot = minOf(hole.width(), hole.height()).toFloat()
                val w = dot + (outW - dot) * p
                val h = dot + (pillH - dot) * p
                val top = (hole.centerY() - winY - dot / 2) * (1 - p) // collapsed: on the camera; open: the window's top
                Box(
                    Modifier.align(Alignment.TopCenter).offset { IntOffset(0, top.roundToInt()) }
                        .size(with(d) { w.toDp() }, with(d) { h.toDp() })
                        .clip(RoundedCornerShape(50)).background(Color.Black),
                ) {
                    Row(
                        Modifier.fillMaxSize().graphicsLayer { alpha = ((p - 0.6f) / 0.4f).coerceIn(0f, 1f) }.padding(horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(Modifier.weight(1f)) { Image(painterResource(R.drawable.boo_peek), null, Modifier.size(26.dp)) }
                        Spacer(Modifier.width(with(d) { (dot + 12 * dp).toDp() })) // the camera sits here
                        Box(Modifier.weight(1f), contentAlignment = Alignment.CenterEnd) {
                            Text(text, style = type(13.sp, 600), maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }
    }

    private companion object { const val PEEK_MS = 3500L }
}
