package com.gray010.companion

import android.content.Context
import android.content.Intent
import android.graphics.PixelFormat
import android.view.Gravity
import android.view.KeyEvent
import android.view.WindowManager
import android.widget.FrameLayout
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.gray010.companion.brain.Rules
import kotlinx.coroutines.delay

/** Where Boo sits: the x of his side facing the screen, the y of his middle (screen px), and which edge he's on. */
class Anchor(val edgeX: Int, val y: Int, val left: Boolean)

/**
 * The HUD: a small catch-up card that grows out of Boo over whatever app is open, and shrinks back into him.
 * Not an activity: an overlay window that exists only while it's open (nothing runs or draws once it's closed).
 * Tap outside or press back to close. "Open" goes to the full app screen.
 */
class Hud(private val ctx: Context) {

    private val wm = ctx.getSystemService(WindowManager::class.java)
    private val prefs = ctx.getSharedPreferences("boo", Context.MODE_PRIVATE)
    private var root: FrameLayout? = null
    private var owner: Owner? = null
    private var closing by mutableStateOf(false)

    val isOpen get() = root != null

    fun toggle(a: Anchor) = if (isOpen) close() else open(a)

    fun close() { closing = true }

    /** Right away, no animation (the service is going away). */
    fun remove() {
        root?.let { runCatching { wm.removeView(it) } }
        root = null
        owner?.destroy(); owner = null
    }

    private fun open(a: Anchor) {
        closing = false
        val feed = Feed(ctx, ::start, ::close)
        val actions = Actions(ctx.applicationContext)
        feed.refreshNext()
        val name = prefs.getString("name", "Boo") ?: "Boo"
        val o = Owner().also { owner = it }
        val view = ComposeView(ctx).apply {
            setContent {
                var state by remember { mutableStateOf(feed.load()) }
                var tab by remember { mutableStateOf(Tab.All) }
                var reply by remember { mutableStateOf<Reply?>(null) }
                val send = { text: String ->
                    val r = actions.run(Rules.parse(text))
                    // A runtime permission can only be asked from an app screen: hand the command over and let it retry there.
                    if (r.needs != null) { start(Intent(ctx, GlanceActivity::class.java).putExtra("cmd", text)); close() } else reply = r
                    state = feed.load()
                }
                Frame(a, ::close, ::remove) {
                    CatchUp(
                        state, tab, { tab = it }, reply, name,
                        CatchUpActions(
                            clear = { feed.clear(); state = feed.load() },
                            taskDone = { feed.taskDone(it); state = feed.load() },
                            send = send,
                            pick = { reply = Reply(it.run(), Mood.Happy) },
                            cancel = { reply = Reply("Cancelled. Nothing happened.") },
                        ),
                        handle = false,
                        expand = { start(Intent(ctx, GlanceActivity::class.java)); close() },
                    )
                }
                LaunchedEffect(reply) {
                    if (reply?.confirm?.isNotEmpty() == true) { delay(10_000); reply = Reply("Cancelled. Nothing happened.") }
                }
            }
        }
        val frame = object : FrameLayout(ctx) {
            override fun dispatchKeyEvent(e: KeyEvent): Boolean {
                if (e.keyCode != KeyEvent.KEYCODE_BACK) return super.dispatchKeyEvent(e)
                if (e.action == KeyEvent.ACTION_UP) close()
                return true
            }
        }
        frame.setViewTreeLifecycleOwner(o)
        frame.setViewTreeSavedStateRegistryOwner(o)
        frame.addView(view)
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            // Focusable so he can type to Boo; the window is only up while the card is.
            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED,
            PixelFormat.TRANSLUCENT,
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            softInputMode = WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE or WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN
        }
        o.start()
        wm.addView(frame, params)
        root = frame
    }

    /** From an overlay, a screen start needs its own task. */
    private fun start(i: Intent) = runCatching { ctx.startActivity(i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }.isSuccess

    /**
     * Places the card beside Boo, at his height (kept on screen and above the keyboard), and grows it out of him:
     * scale and fade from his edge on open, back into him on close. Taps outside the card close it.
     */
    @Composable
    private fun Frame(a: Anchor, close: () -> Unit, gone: () -> Unit, content: @Composable () -> Unit) {
        val grow = remember { Animatable(0f) }
        LaunchedEffect(closing) {
            if (closing) { grow.animateTo(0f, tween(160)); gone() } else grow.animateTo(1f, spring(dampingRatio = 0.8f, stiffness = 600f))
        }
        val top = WindowInsets.systemBars.getTop(LocalDensity.current)
        val shape = RoundedCornerShape(22.dp)
        Layout(
            content = {
                Box(
                    Modifier.pointerInput(Unit) { detectTapGestures { } } // taps on the card's blank parts don't close it
                        .clip(shape).background(SheetBg).border(1.dp, SheetEdge, shape),
                ) { content() }
            },
            modifier = Modifier
                .drawBehind { drawRect(Color.Black.copy(alpha = 0.3f * grow.value.coerceIn(0f, 1f))) }
                .pointerInput(Unit) { detectTapGestures { close() } },
        ) { m, c ->
            val margin = 12.dp.roundToPx()
            val gap = 6.dp.roundToPx()
            val w = minOf(340.dp.roundToPx(), c.maxWidth - 2 * margin)
            val h = minOf((c.maxHeight * 0.6f).toInt(), c.maxHeight - top - 2 * margin)
            val card = m[0].measure(Constraints(minWidth = w, maxWidth = w, maxHeight = h.coerceAtLeast(0)))
            val x = (if (a.left) a.edgeX + gap else a.edgeX - gap - w).coerceIn(margin, (c.maxWidth - w - margin).coerceAtLeast(margin))
            val y = (a.y - 40.dp.roundToPx()).coerceIn(top + margin, (c.maxHeight - card.height - margin).coerceAtLeast(top + margin))
            val origin = TransformOrigin((a.edgeX - x).toFloat() / card.width, (a.y - y).toFloat() / card.height.coerceAtLeast(1))
            layout(c.maxWidth, c.maxHeight) {
                card.placeWithLayer(x, y) {
                    val t = grow.value
                    scaleX = 0.15f + 0.85f * t
                    scaleY = 0.15f + 0.85f * t
                    alpha = t.coerceIn(0f, 1f)
                    transformOrigin = origin
                }
            }
        }
    }

    /** A window outside an activity has no lifecycle of its own; Compose needs one (and saved state) to run. */
    private class Owner : LifecycleOwner, SavedStateRegistryOwner {
        private val life = LifecycleRegistry(this)
        private val saved = SavedStateRegistryController.create(this)
        override val lifecycle: Lifecycle get() = life
        override val savedStateRegistry: SavedStateRegistry get() = saved.savedStateRegistry
        fun start() { saved.performRestore(null); life.currentState = Lifecycle.State.RESUMED }
        fun destroy() { life.currentState = Lifecycle.State.DESTROYED }
    }
}
