package com.gray010.companion

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Done
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** One update inside a halo. [open] jumps straight to it (e.g. the exact WhatsApp chat), if the app allows. */
class HaloItem(val title: String, val text: String, val time: String, val open: (() -> Unit)? = null)

enum class HaloKind { App, Tasks, Setup, More }

/** A floating halo: one app with news (or Boo's own tasks / a setup step / the overflow). [note] beats the preview, e.g. Kite's P&L. */
class Halo(
    val key: String,
    val label: String,
    val icon: ImageBitmap?,
    val tint: Color,
    val items: List<HaloItem>,
    val kind: HaloKind = HaloKind.App,
    val hasWidget: Boolean = false,
    val note: String? = null,
    val more: List<Halo> = emptyList(),
) {
    val weight get() = if (note != null) maxOf(items.size, 3) else items.size
    val preview get() = if (kind == HaloKind.More) more.joinToString { it.label } else note ?: items.firstOrNull()?.let { if (it.text.isBlank() || kind == HaloKind.Tasks) it.title else "${it.title}: ${it.text}" } ?: ""
}

class UpNextApp(val pkg: String, val label: String, val icon: ImageBitmap)

class GlanceState(
    val line: String,
    val halos: List<Halo>,
    val upNext: List<UpNextApp>,
    val usageAccess: Boolean,
)

/** What the sheet can do; the activity supplies the real actions. */
class GlanceActions(
    val open: (Halo) -> Unit = {},
    val openApp: (String) -> Unit = {},
    val setup: (Halo) -> Unit = {},
    val taskDone: (String) -> Unit = {},
    val askUsageAccess: () -> Unit = {},
    val widget: @Composable (Halo) -> Unit = {},
)

private val Black = Color(0xFF000000)
private val Disc = Color(0xFF0B0E13)
private val Sheet = Color(0xFF14181E)
private val Lilac = Color(0xFF9C8CFF)
val BooBlue = Color(0xFF8FCBEF)
private val Dim = Color(0xB3FFFFFF) // 70% white on black: 11:1 contrast

private const val ORBIT = 5 // halos around Boo; the rest fold into a "+N" halo so nothing is hidden

// Orbit slots around Boo, as angles (0 = right, 90 = down). Biggest news first, starting bottom-right in thumb reach.
private val Angles = listOf(54f, 126f, -34f, 214f, -90f)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GlanceScreen(state: GlanceState, booMood: Mood, booName: String, actions: GlanceActions, reduceMotion: Boolean = false) {
    var open by remember { mutableStateOf<Halo?>(null) }
    var taps by remember { mutableIntStateOf(0) }
    MaterialTheme(darkColorScheme(primary = BooBlue, onPrimary = Black, background = Black, surface = Sheet)) {
        Box(Modifier.fillMaxSize().background(Black)) {
            Bokeh(state.halos.map { it.tint }, reduceMotion)
            Column(Modifier.fillMaxSize().safeDrawingPadding().padding(horizontal = 20.dp)) {
                BooLine(state.line)
                Orbit(orbitHalos(state.halos), booMood, booName, reduceMotion, taps, Modifier.weight(1f).fillMaxWidth()) { open = it; taps++ }
                UpNextRow(state, actions)
            }
        }

        open?.let { halo ->
            ModalBottomSheet(onDismissRequest = { open = null }, containerColor = Sheet, contentColor = Color.White) {
                HaloSheet(halo, actions, onPick = { open = it }) { open = null }
            }
        }
    }
}

/** Keeps 5 around Boo and folds the rest into one "+N" halo. */
private fun orbitHalos(all: List<Halo>): List<Halo> {
    val sorted = all.sortedByDescending { it.weight }
    if (sorted.size <= ORBIT) return sorted
    val rest = sorted.drop(ORBIT - 1)
    return sorted.take(ORBIT - 1) + Halo("more", "+${rest.size} more", null, Lilac, rest.flatMap { it.items }, HaloKind.More, more = rest)
}

@Composable
private fun BooLine(line: String) {
    val text = buildAnnotatedString {
        val colon = line.indexOf(": ")
        if (line.startsWith("Since ") && colon > 0) {
            withStyle(SpanStyle(color = BooBlue)) { append(line.substring(0, colon + 1)) }
            append(line.substring(colon + 1))
        } else append(line)
    }
    Text(
        text,
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Medium,
        color = Color.White,
        modifier = Modifier.padding(top = 20.dp, bottom = 4.dp, end = 24.dp),
    )
}

/** Soft out-of-focus lights behind everything, tinted from the apps on screen. Drifts very slowly; static if he turned animations off. */
@Composable
private fun Bokeh(tints: List<Color>, reduceMotion: Boolean) {
    val drift = if (reduceMotion) 0f else rememberInfiniteTransition(label = "bokeh")
        .animateFloat(0f, 2 * PI.toFloat(), infiniteRepeatable(tween(40_000, easing = LinearEasing)), label = "drift").value
    val palette = (tints + listOf(BooBlue, Lilac)).distinct()
    Canvas(Modifier.fillMaxSize()) {
        // (x, y, radius in dp, alpha): fixed so the scene is calm and the same every open.
        val lights = listOf(
            floatArrayOf(0.12f, 0.18f, 90f, 0.22f), floatArrayOf(0.85f, 0.10f, 60f, 0.20f), floatArrayOf(0.70f, 0.38f, 120f, 0.14f),
            floatArrayOf(0.08f, 0.55f, 70f, 0.18f), floatArrayOf(0.92f, 0.62f, 100f, 0.16f), floatArrayOf(0.35f, 0.80f, 130f, 0.12f),
            floatArrayOf(0.78f, 0.88f, 55f, 0.21f), floatArrayOf(0.45f, 0.08f, 40f, 0.24f), floatArrayOf(0.25f, 0.40f, 35f, 0.22f),
        )
        lights.forEachIndexed { i, l ->
            val c = Offset(l[0] * size.width + cos(drift + i) * 14.dp.toPx(), l[1] * size.height + sin(drift * 0.7f + i * 1.3f) * 14.dp.toPx())
            val r = l[2].dp.toPx()
            val tint = palette[i % palette.size]
            drawCircle(Brush.radialGradient(listOf(tint.copy(alpha = l[3]), tint.copy(alpha = l[3] * 0.6f), Color.Transparent), c, r), r, c)
        }
    }
}

@Composable
private fun Orbit(halos: List<Halo>, booMood: Mood, booName: String, reduceMotion: Boolean, taps: Int, modifier: Modifier, onTap: (Halo) -> Unit) {
    // Entrance: halos float out from Boo once when the screen opens.
    val out = remember { Animatable(if (reduceMotion) 1f else 0f) }
    LaunchedEffect(Unit) { out.animateTo(1f, tween(650, easing = FastOutSlowInEasing)) }
    // Boo hops a little when he taps a halo.
    val hop = remember { Animatable(0f) }
    LaunchedEffect(taps) { if (taps > 0 && !reduceMotion) { hop.animateTo(-12f, tween(120)); hop.animateTo(0f, spring(Spring.DampingRatioMediumBouncy)) } }

    val t = rememberInfiniteTransition(label = "halos")
    val phase = if (reduceMotion) 0f else t.animateFloat(0f, 2 * PI.toFloat(), infiniteRepeatable(tween(12_000, easing = LinearEasing)), label = "phase").value
    val breathe = if (reduceMotion) 0.8f else t.animateFloat(0.6f, 1f, infiniteRepeatable(tween(2600), RepeatMode.Reverse), label = "breathe").value

    BoxWithConstraints(modifier) {
        if (halos.isEmpty()) {
            Boo(booMood, booName, Modifier.align(Alignment.Center).size(220.dp))
            return@BoxWithConstraints
        }
        val boo = 112.dp
        val cx = maxWidth / 2
        val cy = maxHeight * 0.52f
        val rx = maxWidth / 2 - 54.dp
        val ry = maxHeight / 2 - 92.dp
        val ryTop = cy - 56.dp // the top halo's label sits below it, so it can ride closer to the top edge
        Boo(booMood, booName, Modifier.offset(cx - boo / 2, cy - boo / 2 + hop.value.dp).size(boo))
        halos.forEachIndexed { i, halo ->
            val d = haloSize(halo)
            val a = Angles[i] * PI.toFloat() / 180f
            val drift = 4f
            val x = cx + rx * (cos(a) * out.value) + (cos(phase + i * 1.7f) * drift).dp
            val y = cy + (if (Angles[i] == -90f) ryTop else ry) * (sin(a) * out.value) + (sin(phase * 1.3f + i * 2.1f) * drift).dp
            HaloBubble(halo, d, breathe, Modifier.offset(x - 60.dp, y - d / 2).alpha(out.value)) { onTap(halo) }
        }
    }
}

private fun haloSize(h: Halo): Dp = (68 + minOf(h.weight, 5) * 6).dp

@Composable
private fun HaloBubble(halo: Halo, d: Dp, breathe: Float, modifier: Modifier, onTap: () -> Unit) {
    val count = halo.items.size
    val desc = when (halo.kind) {
        HaloKind.Setup -> "${halo.label}. Tap to set up."
        else -> listOfNotNull(halo.label, "$count new".takeIf { count > 0 }, halo.note).joinToString(", ")
    }
    Column(
        modifier
            .width(120.dp)
            .semantics(mergeDescendants = true) { contentDescription = desc }
            .clickable(role = Role.Button, onClick = onTap),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(Modifier.size(d), contentAlignment = Alignment.Center) {
            // Bloom: a wide soft haze plus a tighter rim of light, breathing together.
            Canvas(Modifier.requiredSize(d * 2f)) {
                val r = size.minDimension / 2
                drawCircle(Brush.radialGradient(listOf(halo.tint.copy(alpha = 0.30f * breathe), Color.Transparent), center, r), r)
                val r2 = r * 0.66f
                drawCircle(Brush.radialGradient(0.70f to halo.tint.copy(alpha = 0.55f * breathe), 1f to Color.Transparent, center = center, radius = r2), r2)
            }
            val filled = halo.kind == HaloKind.Tasks
            Box(
                Modifier
                    .size(d)
                    .clip(CircleShape)
                    .background(if (filled) Brush.radialGradient(listOf(halo.tint, halo.tint.copy(alpha = 0.75f))) else Brush.radialGradient(listOf(halo.tint.copy(alpha = 0.28f), Disc)))
                    .border(1.5.dp, halo.tint.copy(alpha = 0.55f + 0.45f * breathe), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                when {
                    halo.icon != null -> Image(halo.icon, null, Modifier.size(d * 0.48f).clip(RoundedCornerShape(12.dp)))
                    else -> Icon(
                        when (halo.kind) { HaloKind.Tasks -> Icons.Rounded.Done; HaloKind.More -> Icons.Rounded.MoreVert; else -> Icons.Rounded.Notifications },
                        null, Modifier.size(d * 0.42f), tint = if (filled) Black else halo.tint,
                    )
                }
            }
            if (count > 0 && halo.kind != HaloKind.More) {
                Text(
                    if (count > 99) "99+" else "$count",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = Black,
                    modifier = Modifier.align(Alignment.TopEnd).background(halo.tint, CircleShape).padding(horizontal = 7.dp, vertical = 1.dp),
                )
            }
        }
        Text(halo.label, style = MaterialTheme.typography.labelLarge, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 8.dp))
        if (halo.preview.isNotBlank()) {
            Text(
                halo.preview,
                style = MaterialTheme.typography.labelMedium,
                color = if (halo.note != null) halo.tint else Dim,
                maxLines = 1, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun UpNextRow(state: GlanceState, actions: GlanceActions) {
    if (!state.usageAccess) {
        TextButton(onClick = actions.askUsageAccess, modifier = Modifier.fillMaxWidth().height(48.dp)) {
            Text("Let Boo guess your next apps", color = BooBlue)
        }
        return
    }
    if (state.upNext.isEmpty()) return
    // Rounded squares, not circles: these launch apps, halos open news.
    Row(Modifier.fillMaxWidth().padding(vertical = 12.dp), horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
        Text("Up next", style = MaterialTheme.typography.labelLarge, color = Dim)
        Spacer(Modifier.weight(1f))
        state.upNext.forEach { app ->
            Image(
                app.icon, null,
                Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .semantics { contentDescription = "Open ${app.label}" }
                    .clickable(role = Role.Button) { actions.openApp(app.pkg) },
            )
        }
    }
}

@Composable
private fun HaloSheet(halo: Halo, actions: GlanceActions, onPick: (Halo) -> Unit, close: () -> Unit) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 24.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(12.dp).clip(CircleShape).background(halo.tint))
            Text(halo.label, style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(start = 10.dp).weight(1f))
            if (halo.kind == HaloKind.App) {
                Button(onClick = { close(); actions.open(halo) }, colors = ButtonDefaults.buttonColors(containerColor = halo.tint, contentColor = Black)) {
                    Text("Open")
                }
            }
        }
        halo.note?.let { Text(it, style = MaterialTheme.typography.headlineSmall, color = halo.tint, modifier = Modifier.padding(top = 8.dp)) }
        Spacer(Modifier.height(12.dp))
        when (halo.kind) {
            HaloKind.Setup -> {
                Text(halo.items.firstOrNull()?.text.orEmpty(), style = MaterialTheme.typography.bodyLarge, color = Dim)
                Spacer(Modifier.height(16.dp))
                Button(onClick = { close(); actions.setup(halo) }, modifier = Modifier.fillMaxWidth().height(48.dp)) { Text("Open settings") }
            }
            HaloKind.Tasks -> halo.items.forEach { item ->
                Row(Modifier.fillMaxWidth().height(56.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(item.title, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                    TextButton(onClick = { actions.taskDone(item.title); close() }) { Text("Done", color = BooBlue) }
                }
                HorizontalDivider(color = Color(0x1FFFFFFF))
            }
            HaloKind.More -> halo.more.forEach { app ->
                Row(Modifier.fillMaxWidth().height(56.dp).clickable { onPick(app) }, verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(10.dp).clip(CircleShape).background(app.tint))
                    Text(app.label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(start = 12.dp).weight(1f))
                    Text("${app.items.size} new", style = MaterialTheme.typography.labelLarge, color = Dim)
                }
                HorizontalDivider(color = Color(0x1FFFFFFF))
            }
            HaloKind.App -> {
                actions.widget(halo)
                if (halo.items.isEmpty() && halo.note == null) Text("Nothing new here.", style = MaterialTheme.typography.bodyLarge, color = Dim)
                LazyColumn(Modifier.fillMaxWidth()) {
                    items(halo.items) { item ->
                        Column(
                            Modifier
                                .fillMaxWidth()
                                .clickable(enabled = item.open != null) { close(); item.open?.invoke() }
                                .padding(vertical = 12.dp),
                        ) {
                            Row {
                                Text(item.title, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(item.time, style = MaterialTheme.typography.labelMedium, color = Dim)
                            }
                            if (item.text.isNotBlank()) Text(item.text, style = MaterialTheme.typography.bodyMedium, color = Dim, maxLines = 3, overflow = TextOverflow.Ellipsis)
                        }
                        HorizontalDivider(color = Color(0x1FFFFFFF))
                    }
                }
            }
        }
    }
}
