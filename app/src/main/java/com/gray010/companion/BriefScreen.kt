package com.gray010.companion

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DateRange
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gray010.companion.brain.Glance

// --- the look, from his reference image: navy glass, glowing blue edges, rounded friendly type ---
private val Night = Color(0xFF070D1C)
private val Glass = Color(0xFF0E1830)
private val CardFill = Color(0xFF111E38)
private val CardEdge = Color(0xFF26416E)
private val BubbleFill = Color(0xFF0F1B38)
private val Edge = Color(0xFF4A86FF)
private val Electric = Color(0xFF55C2FF)
private val Text1 = Color(0xFFF2F6FF)
private val Text2 = Color(0xFFAFC0DD) // 9.6:1 on CardFill
private val Up = Color(0xFF4BE08F)
private val Down = Color(0xFFFF6B6B)

@OptIn(androidx.compose.ui.text.ExperimentalTextApi::class)
private fun nunito(w: Int) = Font(R.font.nunito, FontWeight(w), variationSettings = FontVariation.Settings(FontVariation.weight(w)))

@OptIn(androidx.compose.ui.text.ExperimentalTextApi::class)
private val Rounded = FontFamily(nunito(500), nunito(600), nunito(700), nunito(800))

private fun t(size: Int, weight: Int, color: Color = Text1) = TextStyle(fontFamily = Rounded, fontSize = size.sp, fontWeight = FontWeight(weight), color = color)

/** One app's news in the Updates card. */
class BriefUpdate(val app: String, val icon: ImageBitmap?, val tint: Color, val who: String, val what: String, val count: Int, val open: () -> Unit = {})

class BriefReminder(val text: String, val due: String?)

/** Which card leads; the activity picks the order from what matters right now (market hours, piles of messages, due reminders). */
enum class BriefCard { Updates, Kite, Reminders }

class BriefState(
    val greeting: String,         // "Good evening!"
    val booLine: String,          // Boo's one-liner in the speech bubble
    val updates: List<BriefUpdate>,
    val pnl: Glance.Money?,       // null = Kite's widget not added yet
    val reminders: List<BriefReminder>,
    val tip: String,
    val order: List<BriefCard> = listOf(BriefCard.Updates, BriefCard.Kite, BriefCard.Reminders),
)

class BriefActions(
    val close: () -> Unit = {},
    val settings: () -> Unit = {},
    val allUpdates: () -> Unit = {},
    val addKite: () -> Unit = {},
    val openKite: () -> Unit = {},
    val reminderDone: (BriefReminder) -> Unit = {},
)

@Composable
fun BriefScreen(state: BriefState, booName: String, actions: BriefActions, reduceMotion: Boolean = false) {
    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xCC0A1226), Color(0xE6050A16)))).safeDrawingPadding()) {
        Box(Modifier.fillMaxWidth().align(Alignment.Center).padding(horizontal = 14.dp)) {
            Column {
                Box(Modifier.fillMaxWidth().height(122.dp)) {
                    SpeechBubble(state.greeting, state.booLine, Modifier.align(Alignment.CenterEnd).padding(top = 4.dp).width(188.dp))
                }
                Panel(state, actions)
            }
            // Drawn after the panel so his paws rest over its rim, like the mock.
            Peek(booName, reduceMotion, Modifier.offset(x = 6.dp, y = 22.dp).width(152.dp)) // paws land on the rim
        }
    }
}

/** Boo peeking (cut from his mock), bobbing gently while visible; still if he turned animations off. */
@Composable
private fun Peek(booName: String, reduceMotion: Boolean, modifier: Modifier) {
    val bob = if (reduceMotion) 0f else rememberInfiniteTransition(label = "peek")
        .animateFloat(0f, -3f, infiniteRepeatable(tween(1600), RepeatMode.Reverse), label = "bob").value
    Image(
        painterResource(R.drawable.boo_peek), "$booName peeking over the panel",
        modifier.graphicsLayer { translationY = bob * density },
    )
}

@Composable
private fun SpeechBubble(greeting: String, line: String, modifier: Modifier) {
    val shape = RoundedCornerShape(30.dp)
    Box(modifier) {
        Column(
            Modifier
                .shadow(18.dp, shape, ambientColor = Edge, spotColor = Edge)
                .background(Brush.verticalGradient(listOf(Color(0xFF16284F), BubbleFill)), shape)
                .border(1.5.dp, Brush.linearGradient(listOf(Electric, Edge)), shape)
                .padding(horizontal = 18.dp, vertical = 14.dp),
        ) {
            Text(greeting, style = t(20, 800))
            Text(line, style = t(14, 600, Text2), maxLines = 3, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 2.dp))
        }
        // Tail pointing left at Boo, drawn over the bubble's rim so it reads as one shape.
        Canvas(Modifier.align(Alignment.BottomStart).offset(x = (-13).dp, y = (-16).dp).size(width = 26.dp, height = 22.dp)) {
            val tail = Path().apply { moveTo(size.width, 0f); lineTo(0f, size.height); lineTo(size.width, size.height * 0.62f); close() }
            drawPath(tail, BubbleFill)
            drawLine(Edge, Offset(size.width, 0f), Offset(0f, size.height), 1.5.dp.toPx())
            drawLine(Edge, Offset(0f, size.height), Offset(size.width, size.height * 0.62f), 1.5.dp.toPx())
        }
    }
}

@Composable
private fun Panel(state: BriefState, actions: BriefActions) {
    val shape = RoundedCornerShape(30.dp)
    Column(
        Modifier
            .fillMaxWidth()
            .shadow(28.dp, shape, ambientColor = Edge, spotColor = Edge)
            .background(Brush.verticalGradient(listOf(Color(0xFF132447), Glass)), shape)
            .border(1.5.dp, Brush.linearGradient(listOf(Electric, Edge, Color(0xFF7B6CFF))), shape)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(Modifier.padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.DateRange, null, tint = Electric, modifier = Modifier.size(30.dp))
            Text("Today's Brief", style = t(23, 700), modifier = Modifier.padding(start = 10.dp).weight(1f))
            IconButton(onClick = actions.close, modifier = Modifier.semantics { contentDescription = "Close" }) {
                Icon(Icons.Rounded.Close, null, tint = Text2)
            }
        }

        val lead = state.order.first()
        val side = state.order.drop(1)
        // Leading card on the left, the other two stacked on the right, like his mock.
        Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Card(lead, state, actions, Modifier.weight(1.3f).fillMaxHeight())
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                side.forEach { Card(it, state, actions, Modifier.fillMaxWidth()) }
            }
        }

        TipCard(state.tip, booName = "Boo")

        Row(Modifier.fillMaxWidth().padding(top = 4.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
            Row(
                Modifier
                    .height(56.dp)
                    .width(200.dp)
                    .shadow(16.dp, CircleShape, ambientColor = Electric, spotColor = Electric)
                    .background(Brush.verticalGradient(listOf(Color(0xFF4FA6FF), Color(0xFF2A74E8), Color(0xFF1C55C4))), CircleShape)
                    .background(Brush.verticalGradient(0f to Color(0x40FFFFFF), 0.45f to Color(0x10FFFFFF), 0.5f to Color.Transparent), CircleShape) // gloss
                    .border(1.5.dp, Color(0xCCD6ECFF), CircleShape)
                    .clip(CircleShape)
                    .clickable(role = Role.Button, onClick = actions.close),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Rounded.Check, null, tint = Text1)
                Text("Got it!", style = t(20, 700), modifier = Modifier.padding(start = 8.dp))
            }
            Spacer(Modifier.width(14.dp))
            Box(
                Modifier
                    .size(56.dp)
                    .shadow(12.dp, CircleShape, ambientColor = Edge, spotColor = Edge)
                    .background(Brush.radialGradient(listOf(Color(0xFF1A3466), Color(0xFF0E1A36))), CircleShape)
                    .border(1.5.dp, Color(0xFF3B66B8), CircleShape)
                    .clip(CircleShape)
                    .semantics { contentDescription = "Settings" }
                    .clickable(role = Role.Button, onClick = actions.settings),
                contentAlignment = Alignment.Center,
            ) { Icon(Icons.Rounded.Settings, null, tint = Text2) }
        }
    }
}

@Composable
private fun Card(which: BriefCard, state: BriefState, actions: BriefActions, modifier: Modifier) = when (which) {
    BriefCard.Updates -> UpdatesCard(state.updates, actions, modifier)
    BriefCard.Kite -> KiteCard(state.pnl, actions, modifier)
    BriefCard.Reminders -> RemindersCard(state.reminders, actions, modifier)
}

@Composable
private fun CardShell(modifier: Modifier, content: @Composable () -> Unit) {
    Column(
        modifier
            .background(Brush.verticalGradient(listOf(Color(0xFF15284F), CardFill)), RoundedCornerShape(22.dp))
            .border(1.dp, Brush.verticalGradient(listOf(Color(0xFF34588F), CardEdge)), RoundedCornerShape(22.dp))
            .padding(14.dp),
    ) { content() }
}

@Composable
private fun CardTitle(icon: ImageVector, title: String, tint: Color, action: String? = null, onAction: () -> Unit = {}) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = tint, modifier = Modifier.size(20.dp))
        Text(title, style = t(16, 700), modifier = Modifier.padding(start = 6.dp).weight(1f), maxLines = 1, softWrap = false)
        if (action != null) Text(action, style = t(13, 700, Electric), modifier = Modifier.clickable(onClick = onAction).padding(4.dp))
    }
}

@Composable
private fun UpdatesCard(updates: List<BriefUpdate>, actions: BriefActions, modifier: Modifier) = CardShell(modifier) {
    CardTitle(Icons.Rounded.Notifications, "Updates", Electric, "All →", actions.allUpdates)
    Spacer(Modifier.height(10.dp))
    if (updates.isEmpty()) Text("Nobody needs you. Enjoy it.", style = t(14, 600, Text2))
    updates.take(4).forEach { u ->
        Row(
            Modifier.fillMaxWidth().clickable(onClick = u.open).padding(vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (u.icon != null) Image(u.icon, null, Modifier.size(26.dp).clip(RoundedCornerShape(8.dp)))
            else Box(Modifier.size(10.dp).background(u.tint, CircleShape))
            Column(Modifier.padding(start = 10.dp).weight(1f)) {
                Text(u.who, style = t(14, 800), maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(u.what, style = t(13, 600, Text2), maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            if (u.count > 1) Text("${u.count}", style = t(12, 800, Night), modifier = Modifier.background(u.tint, CircleShape).padding(horizontal = 7.dp, vertical = 1.dp))
        }
    }
}

@Composable
private fun KiteCard(pnl: Glance.Money?, actions: BriefActions, modifier: Modifier) = CardShell(modifier.clickable(onClick = if (pnl == null) actions.addKite else actions.openKite)) {
    if (pnl == null) {
        CardTitle(Icons.Rounded.KeyboardArrowUp, "Kite", Electric)
        Text("Add Kite's widget once and I'll show today's P&L here.", style = t(13, 600, Text2), modifier = Modifier.padding(top = 6.dp))
        return@CardShell
    }
    val c = if (pnl.up) Up else Down
    Text("Kite · today", style = t(13, 700, Text2))
    // The sign already says up or down, so the figure gets the whole width.
    Text(pnl.text, style = t(19, 800, c), maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 2.dp))
}

@Composable
private fun RemindersCard(reminders: List<BriefReminder>, actions: BriefActions, modifier: Modifier) = CardShell(modifier) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(22.dp).background(Brush.radialGradient(listOf(Color(0xFF5FF0A8), Color(0xFF1FB874))), CircleShape), contentAlignment = Alignment.Center) {
            Icon(Icons.Rounded.Check, null, tint = Night, modifier = Modifier.size(15.dp))
        }
        Text("Reminders", style = t(15, 700), modifier = Modifier.padding(start = 7.dp), maxLines = 1, softWrap = false)
    }
    Spacer(Modifier.height(6.dp))
    if (reminders.isEmpty()) Text("Nothing pending. Suspicious.", style = t(13, 600, Text2))
    reminders.take(3).forEach { r ->
        Row(
            Modifier.fillMaxWidth().clickable { actions.reminderDone(r) }.padding(vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(Modifier.size(20.dp).border(1.5.dp, Text2, CircleShape))
            Column(Modifier.padding(start = 10.dp)) {
                Text(r.text, style = t(14, 700), maxLines = 1, overflow = TextOverflow.Ellipsis)
                r.due?.let { Text(it, style = t(12, 600, Electric)) }
            }
        }
    }
}

@Composable
private fun TipCard(tip: String, booName: String) = Box(Modifier.fillMaxWidth()) {
    CardShell(Modifier.fillMaxWidth()) {
        Column(Modifier.fillMaxWidth(0.62f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Star, null, tint = Color(0xFFFFD15C), modifier = Modifier.size(20.dp))
                Text("$booName's tip", style = t(16, 700), modifier = Modifier.padding(start = 8.dp))
            }
            Text(tip, style = t(14, 600, Text2), modifier = Modifier.padding(top = 4.dp))
        }
    }
    Image(
        painterResource(R.drawable.boo_lying), "$booName lying down, winking",
        Modifier.align(Alignment.BottomEnd).offset(x = 6.dp, y = 14.dp).width(128.dp),
    )
}
