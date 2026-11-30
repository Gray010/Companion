package com.gray010.companion

import android.content.Context
import android.content.Intent
import android.graphics.PixelFormat
import android.view.Gravity
import android.view.KeyEvent
import android.view.WindowManager
import android.widget.FrameLayout
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.gray010.companion.brain.Glance
import com.gray010.companion.brain.Glance.Section
import com.gray010.companion.brain.Rules
import com.gray010.companion.brain.Status
import kotlinx.coroutines.delay
import androidx.compose.material3.Text

/** Where the camera hole is on screen (px): its centre and radius. The HUD grows out of it. */
class Hole(val x: Int, val y: Int, val r: Int)

/**
 * The camera HUD (his setup, docs/mockups/G-setup.json): tap the camera hole and it grows out of it over any app.
 * Warnings and Boo's line on top, Messages + Coming up as swipe cards, Kite and Orders as rows that open,
 * Up next and the command bar pinned at the bottom. Empty parts vanish.
 * An accessibility overlay window (so it can sit over the status bar), hosted by BooEyes; it exists only while open.
 */
class Hud(private val ctx: Context) {

    private val wm = ctx.getSystemService(WindowManager::class.java)
    private val prefs = ctx.getSharedPreferences("boo", Context.MODE_PRIVATE)
    private var root: FrameLayout? = null
    private var owner: Owner? = null
    private var closing by mutableStateOf(false)

    val isOpen get() = root != null

    fun toggle(h: Hole) = if (isOpen) close() else open(h)

    fun close() { closing = true }

    /** Right away, no animation (the service is going away). */
    fun remove() {
        root?.let { runCatching { wm.removeView(it) } }
        root = null
        owner?.destroy(); owner = null
    }

    private fun open(h: Hole) {
        closing = false
        val feed = Feed(ctx, ::start, ::close)
        val actions = Actions(ctx.applicationContext)
        feed.refreshNext()
        val name = prefs.getString("name", "Boo") ?: "Boo"
        val o = Owner().also { owner = it }
        val view = ComposeView(ctx).apply {
            setContent {
                var state by remember { mutableStateOf(HudState.of(feed)) }
                var reply by remember { mutableStateOf<Reply?>(null) }
                val reload = { state = HudState.of(feed) }
                val send = { text: String ->
                    val r = actions.run(Rules.parse(text))
                    // A runtime permission can only be asked from an app screen: hand the command over and let it retry there.
                    if (r.needs != null) { start(Intent(ctx, GlanceActivity::class.java).putExtra("cmd", text)); close() } else reply = r
                    reload()
                }
                Grow(h, ::close, ::remove) {
                    CameraHud(
                        state, name, reply,
                        CatchUpActions(send = send, pick = { reply = Reply(it.run(), Mood.Happy) }, cancel = { reply = Reply("Cancelled. Nothing happened.") }),
                        reload = reload,
                        kite = { feed.openApp(Feed.KITE) },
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
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            // Focusable so he can type in the command bar; the window is only up while the HUD is.
            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS or WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED,
            PixelFormat.TRANSLUCENT,
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS
            softInputMode = WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE or WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN
        }
        o.start()
        runCatching { wm.addView(frame, params) }.onSuccess { root = frame }.onFailure { o.destroy(); owner = null }
    }

    /** From an overlay, a screen start needs its own task. */
    private fun start(i: Intent) = runCatching { ctx.startActivity(i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }.isSuccess

    /**
     * Grows the HUD out of the camera hole: its outline starts as the hole and opens into the full card (240 ms),
     * the app behind dims 20%. Closing runs it back into the hole. Taps outside the card close it.
     */
    @Composable
    private fun Grow(h: Hole, close: () -> Unit, gone: () -> Unit, content: @Composable () -> Unit) {
        val t = remember { Animatable(0f) }
        LaunchedEffect(closing) {
            if (closing) { t.animateTo(0f, tween(180, easing = FastOutSlowInEasing)); gone() }
            else t.animateTo(1f, tween(240, easing = FastOutSlowInEasing))
        }
        Layout(
            content = {
                Box(Modifier.pointerInput(Unit) { detectTapGestures { } }) { content() } // taps on the card itself don't close it
            },
            modifier = Modifier
                .drawBehind { drawRect(Color.Black.copy(alpha = 0.2f * t.value.coerceIn(0f, 1f))) }
                .pointerInput(Unit) { detectTapGestures { close() } },
        ) { m, c ->
            val side = 8.dp.roundToPx()
            val top = 6.dp.roundToPx()
            val w = c.maxWidth - 2 * side
            val maxH = (c.maxHeight * 0.7f).toInt()
            val card = m[0].measure(Constraints(minWidth = w, maxWidth = w, maxHeight = maxH))
            val hole = RoundRect(
                (h.x - side - h.r).toFloat(), (h.y - top - h.r).toFloat(), (h.x - side + h.r).toFloat(), (h.y - top + h.r).toFloat(),
                CornerRadius(h.r.toFloat()),
            )
            val full = 42.dp.toPx()
            layout(c.maxWidth, c.maxHeight) {
                card.placeWithLayer(side, top) {
                    val p = t.value
                    clip = true
                    shape = GrowShape(hole, full, p)
                    alpha = if (p < 0.05f) p * 20 else 1f
                }
            }
        }
    }

    /** The outline between the camera hole ([p] = 0) and the whole card ([p] = 1). */
    private class GrowShape(val hole: RoundRect, val radius: Float, val p: Float) : Shape {
        override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
            val r = lerp(hole.topLeftCornerRadius.x, radius, p)
            return Outline.Rounded(
                RoundRect(lerp(hole.left, 0f, p), lerp(hole.top, 0f, p), lerp(hole.right, size.width, p), lerp(hole.bottom, size.height, p), CornerRadius(r)),
            )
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

// ---- what the HUD shows ----

class HudState(
    val warnings: List<String>,
    val line: String,
    val messages: List<Line>,
    val coming: Coming?,
    val kite: Kite?,
    val orders: List<Order>,
    val next: List<NextApp>,
) {
    companion object {
        fun of(feed: Feed): HudState {
            val s = feed.load()
            val msgs = s.groups.filter { it.section == Section.Messages }.flatMap { it.lines }
            val news = msgs.map { it.title to it.count }.sortedByDescending { it.second }
            val line = Glance.line(news, s.tasks.count { it.due == null }, s.kite?.let { Glance.Money(it.figure, it.up) }, s.since)
            return HudState(feed.warnings(), line, msgs, feed.comingUp(), s.kite, feed.orders(), s.next)
        }
    }
}

// ---- the look (G-setup: black, mint accent, deep cards, text at 90%) ----

private val HudBg = Color(0xFF07090C)
private val HudEdge = Color(0xFF1A2029)
private val HudChip = Color(0xFF161C24)
private val Mint = Color(0xFF4BE08F)
private val Gain = Color(0xFF4BE08F)
private val Loss = Color(0xFFFF6B6B)
private val WarnDot = Color(0xFFF2B33D)
private val WarnText = Color(0xFFF7D58F)
private val CardInk = Color(0xFFEEF2F7)

/** A deep card: its tint at 20% over near-black, a muted ink from the same tint. */
private class Tint(val bg: Color, val mut: Color, val rule: Color = Color(0x17FFFFFF), val chip: Color = Color(0x14FFFFFF))
private val MintCard = Tint(Color(0xFF2C3937), Color(0xFFA2C2B8))
private val SlateCard = Tint(Color(0xFF2D333A), Color(0xFFA5B1BF))
private val SandCard = Tint(Color(0xFF383831), Color(0xFFC4BFA7))

private val HudLine = type(13.5.sp, 500)
private val HudTitle = type(12.6.sp, 600)
private val HudText = type(11.5.sp, 400, Muted)
private val CardTitle = type(16.sp, 700, CardInk)

@Composable
fun CameraHud(state: HudState, booName: String, reply: Reply?, actions: CatchUpActions, reload: () -> Unit, kite: () -> Unit) {
    Column(Modifier.border(1.dp, HudEdge, RoundedCornerShape(42.dp)).background(HudBg, RoundedCornerShape(42.dp))) {
        // Only the middle scrolls; Up next and the command bar always stay put (his note).
        Column(Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()).padding(top = 30.dp, bottom = 8.dp)) {
            state.warnings.forEach { w ->
                SlimRow {
                    Box(Modifier.padding(horizontal = 14.dp).size(8.dp).background(WarnDot, RoundedCornerShape(4.dp)))
                    Text(w, style = type(11.7.sp, 500, WarnText))
                }
            }
            SlimRow {
                Face(40.dp)
                Text(state.line, style = HudLine, modifier = Modifier.weight(1f))
            }
            Cards(state, reload)
            state.kite?.let { KiteRow(it, kite) }
            if (state.orders.isNotEmpty()) OrdersRow(state.orders)
        }
        Pinned(state.next, booName, reply, actions)
    }
}

@Composable
private fun SlimRow(content: @Composable androidx.compose.foundation.layout.RowScope.() -> Unit) {
    Column(Modifier.padding(horizontal = 14.dp)) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 9.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp), content = content)
        Box(Modifier.fillMaxWidth().height(1.dp).background(HudEdge))
    }
}

/** Messages and Coming up, swiped sideways; each card is as tall as what's in it, and an empty one isn't there at all. */
@Composable
private fun Cards(state: HudState, reload: () -> Unit) {
    val cards = buildList<@Composable () -> Unit> {
        if (state.messages.isNotEmpty()) add { MessagesCard(state.messages) }
        state.coming?.let { c -> add { ComingCard(c, reload) } }
    }
    if (cards.isEmpty()) return
    val list = rememberLazyListState()
    LazyRow(
        state = list,
        flingBehavior = rememberSnapFlingBehavior(list),
        contentPadding = PaddingValues(horizontal = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.Top,
        modifier = Modifier.padding(top = 10.dp),
    ) {
        itemsIndexed(cards) { _, card -> Box(Modifier.fillParentMaxWidth(if (cards.size > 1) 0.93f else 1f)) { card() } }
    }
    if (cards.size > 1) {
        val at by remember { derivedStateOf { if (list.firstVisibleItemScrollOffset > 0 || list.firstVisibleItemIndex > 0) 1 else 0 } }
        Row(Modifier.fillMaxWidth().padding(top = 10.dp), horizontalArrangement = Arrangement.Center) {
            repeat(cards.size) { i ->
                Box(Modifier.padding(horizontal = 3.dp).size(if (i == at) 18.dp else 6.dp, 6.dp).background(if (i == at) Mint else HudEdge, RoundedCornerShape(3.dp)))
            }
        }
    }
}

@Composable
private fun Card(tint: Tint, title: String, badge: Int = 0, sub: String? = null, content: @Composable () -> Unit) {
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(26.dp)).background(tint.bg).padding(16.dp).animateContentSize()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(title, style = CardTitle)
            if (badge > 0) Text("$badge", style = type(11.sp, 600, CardInk, nums = true), modifier = Modifier.padding(start = 8.dp).background(tint.chip, RoundedCornerShape(10.dp)).padding(horizontal = 8.dp, vertical = 2.dp))
        }
        sub?.let { Text(it, style = type(11.sp, 500, tint.mut), modifier = Modifier.padding(top = 2.dp)) }
        Spacer(Modifier.height(8.dp))
        content()
    }
}

/** Up to 4 conversations; tap one to read it all, swipe it away to clear it from the phone too. */
@Composable
private fun MessagesCard(lines: List<Line>) {
    Card(MintCard, "Messages", lines.sumOf { it.count }) {
        lines.take(4).forEach { LineRow(it, bg = MintCard.bg, rule = MintCard.rule, back = HudChip) }
        if (lines.size > 4) Text("+${lines.size - 4} more chats", style = type(11.5.sp, 500, MintCard.mut), modifier = Modifier.padding(top = 8.dp))
    }
}

@Composable
private fun ComingCard(c: Coming, reload: () -> Unit) {
    Card(SlateCard, "Coming up", sub = c.sub) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(c.title, style = type(15.sp, 700, CardInk), maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
            Text(c.time, style = type(14.sp, 700, CardInk, nums = true), modifier = Modifier.padding(start = 8.dp))
        }
        Row(Modifier.padding(top = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Pill("Snooze 10 min", HudChip, CardInk) { c.snooze(); reload() }
            Pill("Done", Mint, OnAccent) { c.done(); reload() }
        }
    }
}

@Composable
private fun Pill(text: String, bg: Color, fg: Color, onClick: () -> Unit) {
    Box(
        Modifier.clip(RoundedCornerShape(16.dp)).background(bg).clickable(onClickLabel = text, role = Role.Button, onClick = onClick).height(34.dp).padding(horizontal = 14.dp),
        contentAlignment = Alignment.Center,
    ) { Text(text, style = type(12.6.sp, 600, fg)) }
}

/** A slim row that opens into its card right where it sits. */
@Composable
private fun GrowRow(title: String, summary: String, tint: Tint, card: @Composable () -> Unit) {
    var open by remember { mutableStateOf(false) }
    Column(Modifier.padding(horizontal = 14.dp).animateContentSize()) {
        Row(
            Modifier.fillMaxWidth().clickable(onClickLabel = if (open) "Close $title" else "Open $title") { open = !open }.padding(horizontal = 4.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(title, style = HudTitle)
                Text(summary, style = HudText, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Text(if (open) "⌄" else "›", style = type(14.sp, 500, Muted))
        }
        if (open) Column(Modifier.fillMaxWidth().padding(bottom = 8.dp).clip(RoundedCornerShape(26.dp)).background(tint.bg).padding(16.dp)) { card() }
        Box(Modifier.fillMaxWidth().height(1.dp).background(HudEdge))
    }
}

@Composable
private fun KiteRow(k: Kite, open: () -> Unit) = GrowRow("Kite", "Day's P&L ${k.figure}", MintCard) {
    Text("Day's P&L · read ${k.updated}", style = type(11.sp, 500, MintCard.mut))
    Text(k.figure, style = type(32.sp, 700, if (k.up) Gain else Loss, nums = true), modifier = Modifier.padding(top = 4.dp))
    Row(Modifier.padding(top = 10.dp)) { Pill("Open Kite", HudChip, CardInk, open) }
}

@Composable
private fun OrdersRow(orders: List<Order>) = GrowRow("Orders · ${orders.size}", orders.first().let { "${it.step.label} · ${it.text}" }, SandCard) {
    orders.take(4).forEachIndexed { i, o ->
        Column(
            Modifier.fillMaxWidth().then(if (o.open != null) Modifier.clickable(onClickLabel = "Open the order", onClick = o.open) else Modifier).padding(vertical = 6.dp)
                .semantics(mergeDescendants = true) { contentDescription = "${o.step.label}: ${o.text}" },
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(28.dp).clip(RoundedCornerShape(8.dp))) { o.icon?.let { Image(it, contentDescription = null, modifier = Modifier.size(28.dp)) } }
                Column(Modifier.weight(1f).padding(start = 10.dp)) {
                    Text(o.text, style = type(12.6.sp, 600, CardInk), maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text("${o.step.label} · ${o.time}", style = type(11.sp, 400, SandCard.mut))
                }
            }
            Row(Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Status.Step.entries.forEach { s -> Box(Modifier.weight(1f).height(5.dp).background(if (s.ordinal <= o.step.ordinal) CardInk else SandCard.rule, RoundedCornerShape(3.dp))) }
            }
        }
        if (i < orders.size - 1 && i < 3) Box(Modifier.fillMaxWidth().padding(vertical = 4.dp).height(1.dp).background(SandCard.rule))
    }
}

/** Up next (5 full-size icons) and the command bar: always at the bottom, never scrolled away. */
@Composable
private fun Pinned(apps: List<NextApp>, booName: String, reply: Reply?, actions: CatchUpActions) {
    Column(Modifier.fillMaxWidth().background(HudBg, RoundedCornerShape(bottomStart = 42.dp, bottomEnd = 42.dp))) {
        Box(Modifier.fillMaxWidth().height(1.dp).background(HudEdge))
        if (apps.isNotEmpty()) Row(Modifier.fillMaxWidth().padding(start = 10.dp, end = 10.dp, top = 10.dp)) {
            apps.take(5).forEach { a ->
                Column(
                    Modifier.weight(1f).clip(RoundedCornerShape(14.dp)).clickable(onClickLabel = "Open ${a.label}", onClick = a.open).padding(vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(Modifier.size(52.dp).clip(RoundedCornerShape(16.dp))) { a.icon?.let { Image(it, contentDescription = null, modifier = Modifier.size(52.dp)) } }
                    Text(a.label, style = type(10.sp, 500, Muted), maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 5.dp, start = 2.dp, end = 2.dp))
                }
            }
            repeat(5 - apps.size.coerceAtMost(5)) { Spacer(Modifier.weight(1f)) }
        }
        Box(Modifier.padding(bottom = 6.dp)) {
            Ask(booName, reply, actions, bg = Color.Transparent, fill = HudChip, edge = HudChip, radius = 24.dp, top = false, hint = "remind lab 5, msg mom late…", accent = Mint)
        }
    }
}
