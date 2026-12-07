package com.gray010.companion

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.animation.animateContentSize
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.gray010.companion.brain.Glance.Section

// ---- the comp's palette (docs/mockups/C-bottom-sheet.html + base.css) ----
val SheetBg = Color(0xFF12171E)
val SheetEdge = Color(0xFF2A323D)
val Scrim = Color(0x9E04080E) // rgba(4,8,14,.62)
private val Handle = Color(0xFF3A4452)
internal val Divider = Color(0xFF1D242E)
internal val Fg = Color(0xFFE8EDF4)
internal val Muted = Color(0xFF93A0B2) // 6.9:1 on the sheet
internal val Accent = Color(0xFF5AB4F0)
internal val OnAccent = Color(0xFF04121C)
private val Gain = Color(0xFF4BE08F)
private val Loss = Color(0xFFFF6B6B)
private val SegBg = Color(0xFF0C1015)
internal val SegEdge = Color(0xFF29313C)
private val SegOn = Color(0xFF1F2833)
internal val CardBg = Color(0xFF181E27)
internal val TileBg = Color(0xFF1C2430)
internal val TileEdge = Color(0xFF2C3644)
private val Check = Color(0xFF5B6778)
val SheetShape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp)

@OptIn(ExperimentalTextApi::class) // variable-font weights; stable on API 26+, which we exceed
private fun inter(w: Int) = Font(R.font.inter, FontWeight(w), variationSettings = FontVariation.Settings(FontVariation.weight(w)))
private val Inter = FontFamily(inter(400), inter(500), inter(600), inter(700))
internal fun type(size: TextUnit, weight: Int, color: Color = Fg, nums: Boolean = false) =
    TextStyle(fontFamily = Inter, fontSize = size, fontWeight = FontWeight(weight), color = color, fontFeatureSettings = if (nums) "tnum" else null)

internal val Title = type(18.sp, 700)
internal val Sub = type(13.sp, 400, Muted)
internal val RowTitle = type(14.sp, 600)
internal val RowText = type(13.sp, 400, Muted)
internal val Meta = type(12.sp, 500, Muted, nums = true)
internal val Label = type(12.sp, 600, Muted).copy(letterSpacing = 0.02.em)
private val Seg = type(13.sp, 600, Muted)
internal val Button = type(14.sp, 600, OnAccent)

// ---- what the sheet shows ----

/** One conversation or update: the latest notification, with how many messages it holds. */
class Line(
    val key: String, val icon: ImageBitmap?, val title: String, val text: String, val count: Int, val time: String,
    val open: (() -> Unit)? = null,
    val full: String = text, // tap expands to this: every message, or the notification's long text
    val dismiss: (() -> Unit)? = null, // swipe it away; clears it from the phone too
)

class Group(val section: Section, val lines: List<Line>)

class TaskLine(val raw: String, val text: String, val due: String?)

class Kite(val figure: String, val up: Boolean, val updated: String)

/** An app he's likely to open now (from Usage access). */
class NextApp(val label: String, val icon: ImageBitmap?, val open: () -> Unit)

/** An Amazon order and where it is, read off its notification. */
class Order(val text: String, val step: com.gray010.companion.brain.Status.Step, val time: String, val icon: ImageBitmap?, val open: (() -> Unit)?)

/** The next reminder or calendar event. [at] = epoch millis, for picking the soonest. */
class Coming(val title: String, val time: String, val sub: String, val at: Long, val snooze: () -> Unit, val done: () -> Unit)

/** A permission Boo still needs, shown as a row at the top (the app has no separate setup screen). */
class Setup(val title: String, val text: String, val isBoo: Boolean, val icon: ImageBitmap? = null, val fix: () -> Unit)

enum class Tab(val label: String) { All("All"), Messages("Messages"), Money("Money"), Tasks("Tasks") }

class CatchUpState(
    val since: String?,
    val kite: Kite?,
    val groups: List<Group>, // already in Glance.order
    val tasks: List<TaskLine>,
    val tasksFirst: Boolean,
    val setup: List<Setup> = emptyList(),
    val addKite: (() -> Unit)? = null, // Kite is installed but its widget isn't pinned yet
    val kiteIcon: ImageBitmap? = null,
    val kiteHint: String? = null, // a source is set up (widget or screen reading) but no number read yet
    val next: List<NextApp> = emptyList(),
    val seen: (() -> Unit)? = null, // opens "What Boo read" (screen reading is on)
    val quiet: String = "All quiet. Go touch grass.",
) {
    val items = groups.sumOf { g -> g.lines.sumOf { it.count } } + tasks.size
}

class CatchUpActions(
    val clear: () -> Unit = {},
    val taskDone: (TaskLine) -> Unit = {},
    val send: (String) -> Unit = {},
    val pick: (Option) -> Unit = {},
    val cancel: () -> Unit = {},
)

// ---- the sheet body (the activity puts it in a Material bottom sheet) ----
// Controls keep the comp's 36dp height: Compose widens the tap area of anything smaller than 48dp on its own.

@Composable
fun CatchUp(
    state: CatchUpState, tab: Tab, onTab: (Tab) -> Unit, reply: Reply?, booName: String, actions: CatchUpActions, modifier: Modifier = Modifier,
    handle: Boolean = true, // the sheet's drag handle; the app screen and the HUD have none
    expand: (() -> Unit)? = null, // the HUD's "open the full app" button
    settings: (() -> Unit)? = null, // the app screen's gear
) {
    Column(modifier) {
        if (handle) Box(Modifier.padding(top = 10.dp, bottom = 6.dp).align(Alignment.CenterHorizontally).size(36.dp, 4.dp).background(Handle, RoundedCornerShape(2.dp)))
        else Spacer(Modifier.height(8.dp))
        Header(state, booName, actions.clear, expand, settings)
        Tabs(tab, onTab)
        LazyColumn(Modifier.weight(1f), contentPadding = PaddingValues(bottom = 8.dp)) { body(state, tab, actions) }
        Ask(booName, reply, actions)
    }
}

@Composable
private fun Header(state: CatchUpState, booName: String, clear: () -> Unit, expand: (() -> Unit)?, settings: (() -> Unit)?) {
    Row(Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        Face(40.dp)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text("Catch-up", style = Title, modifier = Modifier.semantics { heading() })
            val count = when (state.items) { 0 -> "Nothing new"; 1 -> "1 item"; else -> "${state.items} items" }
            Text(listOfNotNull(state.since?.let { "Since $it" }, count).joinToString(" · "), style = Sub)
        }
        if (state.items > 0) {
            Box(
                Modifier.clip(RoundedCornerShape(12.dp)).background(Accent)
                    .clickable(onClickLabel = "Clear the catch-up for $booName", onClick = clear)
                    .height(36.dp).padding(horizontal = 14.dp),
                contentAlignment = Alignment.Center,
            ) { Text("Clear", style = Button) }
        }
        expand?.let { open ->
            Spacer(Modifier.width(8.dp))
            Box(
                Modifier.clip(RoundedCornerShape(12.dp)).border(1.dp, TileEdge, RoundedCornerShape(12.dp)).background(TileBg)
                    .clickable(onClickLabel = "Open $booName's app", onClick = open).height(36.dp).padding(horizontal = 12.dp),
                contentAlignment = Alignment.Center,
            ) { Text("Open", style = type(14.sp, 600)) }
        }
        settings?.let { open ->
            Spacer(Modifier.width(8.dp))
            Box(
                Modifier.size(36.dp).clip(RoundedCornerShape(12.dp)).border(1.dp, TileEdge, RoundedCornerShape(12.dp)).background(TileBg)
                    .clickable(onClickLabel = "Open settings", role = Role.Button, onClick = open),
                contentAlignment = Alignment.Center,
            ) { Icon(Icons.Rounded.Settings, contentDescription = "Settings", tint = Fg, modifier = Modifier.size(20.dp)) }
        }
    }
}

/** Boo himself, whole: no crop, no frame. */
@Composable
internal fun Face(size: androidx.compose.ui.unit.Dp) {
    Image(painterResource(R.drawable.boo_peek), contentDescription = null, modifier = Modifier.size(size))
}

@Composable
private fun Tabs(tab: Tab, onTab: (Tab) -> Unit) {
    Row(
        Modifier.padding(horizontal = 16.dp).fillMaxWidth()
            .border(1.dp, SegEdge, RoundedCornerShape(12.dp)).background(SegBg, RoundedCornerShape(12.dp))
            .padding(3.dp).selectableGroup(),
    ) {
        Tab.entries.forEach { t ->
            val on = t == tab
            Box(
                Modifier.weight(1f).height(36.dp).clip(RoundedCornerShape(9.dp)).background(if (on) SegOn else Color.Transparent)
                    .selectable(on, role = Role.Tab) { onTab(t) },
                contentAlignment = Alignment.Center,
            ) { Text(t.label, style = if (on) Seg.copy(color = Fg) else Seg) }
        }
    }
}

private fun LazyListScope.body(state: CatchUpState, tab: Tab, actions: CatchUpActions) {
    if (state.setup.isNotEmpty() && tab == Tab.All) {
        label("SET UP", state.setup.size)
        items(state.setup, key = { "setup:" + it.title }) { SetupRow(it) }
    }
    val showKite = tab == Tab.All || tab == Tab.Money
    if (showKite) state.kite?.let { k -> item(key = "kite") { KiteCard(k) } }
    if (tab == Tab.All && state.next.isNotEmpty()) {
        item(key = "label:UP NEXT") { Text("UP NEXT", style = Label, modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 4.dp).semantics { heading() }) }
        item(key = "next") { NextRow(state.next) }
    }
    if (tab == Tab.Money) {
        state.addKite?.let { add -> item(key = "addKite") { SetupRow(Setup("Show Kite's P&L here", "Pin Kite's widget once. I read the number off it, nothing leaves the phone.", false, state.kiteIcon, add)) } }
        if (state.kite == null) state.kiteHint?.let { h -> item(key = "kiteWait") { Note(h) } }
    }
    val groups = when (tab) {
        Tab.All -> state.groups
        Tab.Messages -> state.groups.filter { it.section == Section.Messages }
        Tab.Money -> state.groups.filter { it.section == Section.Money }
        Tab.Tasks -> emptyList()
    }
    val tasks = tab == Tab.All || tab == Tab.Tasks
    if (tasks && state.tasksFirst) tasks(state, actions)
    for (g in groups) {
        if (g.lines.isEmpty()) continue
        label(g.section.name.uppercase(), g.lines.sumOf { it.count })
        items(g.lines, key = { it.key }) { LineRow(it) }
    }
    if (tasks && !state.tasksFirst) tasks(state, actions)

    val empty = groups.all { it.lines.isEmpty() } && (!tasks || state.tasks.isEmpty())
    if (empty) when (tab) {
        Tab.All -> if (state.setup.isEmpty() && state.kite == null) item(key = "quiet") { Note(state.quiet) }
        Tab.Messages -> item(key = "none") { Note("No messages waiting.") }
        Tab.Money -> if (state.kite == null && state.addKite == null && state.kiteHint == null) item(key = "none") { Note("Nothing from Kite.") }
        Tab.Tasks -> item(key = "none") { Note("No tasks. Tell me one below.") }
    }
    if (tab == Tab.All) state.seen?.let { open ->
        item(key = "seen") {
            Text(
                "What I read ›", style = Meta.copy(color = Accent),
                modifier = Modifier.fillMaxWidth().clickable(onClickLabel = "See what Boo read", onClick = open).padding(horizontal = 16.dp, vertical = 16.dp),
            )
        }
    }
}

@Composable
private fun NextRow(apps: List<NextApp>) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp)) {
        apps.forEach { a ->
            Column(
                Modifier.weight(1f).clip(RoundedCornerShape(12.dp)).clickable(onClickLabel = "Open ${a.label}", onClick = a.open).padding(vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(Modifier.size(40.dp).clip(RoundedCornerShape(11.dp))) { a.icon?.let { Image(it, contentDescription = null, modifier = Modifier.size(40.dp)) } }
                Text(a.label, style = Meta.copy(color = Fg), maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 6.dp, start = 4.dp, end = 4.dp))
            }
        }
        repeat(4 - apps.size) { Spacer(Modifier.weight(1f)) }
    }
}

private fun LazyListScope.tasks(state: CatchUpState, actions: CatchUpActions) {
    if (state.tasks.isEmpty()) return
    label("TASKS", state.tasks.size)
    items(state.tasks, key = { "task:" + it.raw }) { TaskRow(it) { actions.taskDone(it) } }
}

private fun LazyListScope.label(text: String, n: Int) = item(key = "label:$text") {
    Text("$text · $n", style = Label, modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 4.dp).semantics { heading() })
}

@Composable
private fun KiteCard(k: Kite) {
    Column(
        Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp).fillMaxWidth()
            .border(1.dp, SegEdge, RoundedCornerShape(14.dp)).background(CardBg, RoundedCornerShape(14.dp)).padding(14.dp)
            .semantics(mergeDescendants = true) {},
    ) {
        Row {
            Text("KITE TODAY", style = Label, modifier = Modifier.weight(1f).alignByBaseline())
            Text("updated ${k.updated}", style = type(13.sp, 500, Muted, nums = true), modifier = Modifier.alignByBaseline())
        }
        Text(k.figure, style = type(22.sp, 700, if (k.up) Gain else Loss, nums = true), modifier = Modifier.padding(top = 2.dp))
    }
}

@Composable
private fun Item(onClick: (() -> Unit)?, label: String?, divider: Boolean = true, content: @Composable RowScope.() -> Unit) {
    Row(
        Modifier.fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClickLabel = label, onClick = onClick) else Modifier)
            .heightIn(min = 60.dp).padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) { content() }
    if (divider) Box(Modifier.fillMaxWidth().height(1.dp).background(Divider))
}

/** Tap = expand (whole text + Open), swipe either way = dismiss, like the notification shade. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun LineRow(l: Line, bg: Color = SheetBg, rule: Color = Divider, back: Color = CardBg) {
    val dismiss = l.dismiss
    if (dismiss == null) { LineBody(l, bg, rule); return }
    val swipe = rememberSwipeToDismissBoxState(confirmValueChange = { v -> if (v != SwipeToDismissBoxValue.Settled) dismiss(); true })
    SwipeToDismissBox(
        swipe,
        backgroundContent = {
            Box(Modifier.fillMaxSize().background(back).padding(horizontal = 20.dp), contentAlignment = if (swipe.dismissDirection == SwipeToDismissBoxValue.EndToStart) Alignment.CenterEnd else Alignment.CenterStart) {
                Text("Cleared", style = Meta)
            }
        },
        modifier = Modifier.semantics { customActions = listOf(CustomAccessibilityAction("Dismiss") { dismiss(); true }) },
    ) { LineBody(l, bg, rule) }
}

@Composable
private fun LineBody(l: Line, bg: Color, rule: Color) {
    var open by remember(l.key) { mutableStateOf(false) }
    Column(Modifier.fillMaxWidth().background(bg).animateContentSize()) {
        Item({ open = !open }, if (open) "Collapse" else "Expand", divider = false) {
            Box(Modifier.size(32.dp).clip(RoundedCornerShape(9.dp))) {
                if (l.icon != null) Image(l.icon, contentDescription = null, modifier = Modifier.size(32.dp))
            }
            Column(Modifier.weight(1f)) {
                Text(l.title, style = RowTitle, maxLines = 1, overflow = TextOverflow.Ellipsis)
                if (open) Text(l.full.ifEmpty { l.text }, style = RowText.copy(color = Fg), modifier = Modifier.padding(top = 2.dp))
                else if (l.text.isNotEmpty()) Text(l.text, style = RowText, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Text(if (l.count > 1) "${l.count} · ${l.time}" else l.time, style = Meta, maxLines = 1)
        }
        if (open) l.open?.let { go ->
            Box(
                Modifier.padding(start = 60.dp, bottom = 10.dp).clip(RoundedCornerShape(12.dp)).background(Accent)
                    .clickable(onClickLabel = "Open in the app", onClick = go).height(36.dp).padding(horizontal = 14.dp),
                contentAlignment = Alignment.Center,
            ) { Text("Open", style = Button) }
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(rule))
    }
}

@Composable
private fun TaskRow(t: TaskLine, done: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().toggleable(false, role = Role.Checkbox) { done() }
            .semantics { contentDescription = "${t.text}${t.due?.let { ", due $it" } ?: ""}. Mark done" }
            .heightIn(min = 60.dp).padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(20.dp).border(1.5.dp, Check, RoundedCornerShape(6.dp)))
        Spacer(Modifier.width(12.dp))
        Text(t.text, style = RowTitle, modifier = Modifier.weight(1f), maxLines = 2, overflow = TextOverflow.Ellipsis)
        t.due?.let { Text(it, style = Meta) }
    }
    Box(Modifier.fillMaxWidth().height(1.dp).background(Divider))
}

@Composable
private fun SetupRow(s: Setup) = Item(s.fix, "Allow") {
    if (s.isBoo) Face(32.dp)
    else if (s.icon != null) Image(s.icon, contentDescription = null, modifier = Modifier.size(32.dp).clip(RoundedCornerShape(9.dp)))
    else Box(Modifier.size(32.dp).border(1.dp, TileEdge, RoundedCornerShape(9.dp)).background(TileBg, RoundedCornerShape(9.dp)), contentAlignment = Alignment.Center) {
        Icon(Icons.Rounded.Notifications, contentDescription = null, tint = Accent, modifier = Modifier.size(18.dp))
    }
    Column(Modifier.weight(1f)) {
        Text(s.title, style = RowTitle)
        Text(s.text, style = RowText)
    }
    Text("Allow", style = Meta.copy(color = Accent))
}

@Composable
private fun Note(text: String) = Text(text, style = RowText, modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 24.dp))

// ---- talking to Boo (rules brain now; confirm card before anything runs) ----

@Composable
internal fun Ask(
    booName: String, reply: Reply?, actions: CatchUpActions,
    bg: Color = SheetBg, fill: Color = SegBg, edge: Color = SegEdge, radius: androidx.compose.ui.unit.Dp = 12.dp, top: Boolean = true,
    hint: String = "Tell $booName…", accent: Color = Accent,
) {
    var input by remember { mutableStateOf("") }
    Column(Modifier.fillMaxWidth().background(bg)) {
        if (top) Box(Modifier.fillMaxWidth().height(1.dp).background(Divider))
        if (reply != null && reply.confirm.isNotEmpty()) {
            Confirm(reply, actions)
        } else {
            reply?.let { Text(it.text, style = type(14.sp, 500), modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp)) }
            BasicTextField(
                value = input,
                onValueChange = { input = it },
                singleLine = true,
                textStyle = type(14.sp, 400),
                cursorBrush = SolidColor(accent),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = { if (input.isNotBlank()) { actions.send(input.trim()); input = "" } }),
                modifier = Modifier.padding(16.dp, 12.dp).fillMaxWidth().semantics { contentDescription = "Tell $booName" },
                decorationBox = { field ->
                    Box(
                        Modifier.fillMaxWidth().height(48.dp).border(1.dp, edge, RoundedCornerShape(radius)).background(fill, RoundedCornerShape(radius)).padding(horizontal = 14.dp),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        if (input.isEmpty()) Text(hint, style = type(14.sp, 400, Muted))
                        field()
                    }
                },
            )
        }
    }
}

/** Nothing runs until he taps "Do it" (his rule until the brain is trained). The activity cancels it after 10 s. */
@Composable
private fun Confirm(reply: Reply, actions: CatchUpActions) {
    Column(Modifier.padding(16.dp, 12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(reply.text, style = type(14.sp, 500))
        reply.confirm.forEach { opt ->
            Row(
                Modifier.fillMaxWidth().border(1.dp, SegEdge, RoundedCornerShape(14.dp)).background(CardBg, RoundedCornerShape(14.dp)).padding(start = 14.dp, end = 8.dp, top = 6.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(opt.label, style = RowTitle)
                    Text(opt.detail, style = RowText, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Box(
                    Modifier.clip(RoundedCornerShape(12.dp)).background(Accent).clickable { actions.pick(opt) }.height(36.dp).padding(horizontal = 14.dp),
                    contentAlignment = Alignment.Center,
                ) { Text("Do it", style = Button) }
            }
        }
        Box(
            Modifier.fillMaxWidth().height(48.dp).clip(RoundedCornerShape(12.dp)).border(BorderStroke(1.dp, TileEdge), RoundedCornerShape(12.dp)).background(TileBg)
                .clickable(onClick = actions.cancel),
            contentAlignment = Alignment.Center,
        ) { Text("Cancel", style = type(15.sp, 600)) }
    }
}
