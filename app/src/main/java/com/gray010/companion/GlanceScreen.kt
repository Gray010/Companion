package com.gray010.companion

import androidx.compose.animation.core.LinearEasing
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
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Done
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** One update inside a halo. [open] jumps straight to it (e.g. the exact WhatsApp chat), if the app allows. */
class HaloItem(val title: String, val text: String, val time: String, val open: (() -> Unit)? = null)

enum class HaloKind { App, Tasks, Setup }

/** A floating halo: one app with news (or Boo's own tasks / a setup step). */
class Halo(
    val key: String,
    val label: String,
    val icon: ImageBitmap?,
    val tint: Color,
    val items: List<HaloItem>,
    val kind: HaloKind = HaloKind.App,
    val hasWidget: Boolean = false,
)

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
private val Disc = Color(0xFF0D1015)
private val Sheet = Color(0xFF14181E)
val BooBlue = Color(0xFF8FCBEF)
private val Dim = Color(0xB3FFFFFF) // 70% white: secondary text on black, 11:1 contrast

// Halo centres inside the cluster area (fractions), biggest first: a zigzag down two columns,
// so neighbours never overlap on a phone even at the largest halo size.
private val Slots = listOf(0.28f to 0.11f, 0.72f to 0.25f, 0.28f to 0.41f, 0.72f to 0.56f, 0.28f to 0.72f, 0.72f to 0.87f)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GlanceScreen(state: GlanceState, booMood: Mood, booName: String, actions: GlanceActions) {
    var open by remember { mutableStateOf<Halo?>(null) }
    MaterialTheme(darkColorScheme(primary = BooBlue, onPrimary = Black, background = Black, surface = Sheet)) {
        Column(Modifier.fillMaxSize().background(Black).safeDrawingPadding().padding(horizontal = 20.dp)) {
            Text(
                state.line,
                style = MaterialTheme.typography.headlineSmall,
                color = Color.White,
                modifier = Modifier.padding(top = 24.dp, bottom = 8.dp),
            )
            if (state.halos.isEmpty()) {
                // Nothing to show: Boo takes the stage instead of an empty black void.
                Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) { Boo(booMood, booName, Modifier.size(240.dp)) }
                UpNextRow(state, actions)
            } else {
                HaloCluster(state.halos.take(Slots.size), Modifier.weight(1f).fillMaxWidth()) { open = it }
                UpNextRow(state, actions)
                Boo(booMood, booName, Modifier.align(Alignment.CenterHorizontally).size(132.dp))
            }
        }

        open?.let { halo ->
            ModalBottomSheet(onDismissRequest = { open = null }, containerColor = Sheet, contentColor = Color.White) {
                HaloSheet(halo, actions) { open = null }
            }
        }
    }
}

@Composable
private fun HaloCluster(halos: List<Halo>, modifier: Modifier, onTap: (Halo) -> Unit) {
    val t = rememberInfiniteTransition(label = "halos")
    // One clock drives every halo's drift and glow; it stops when the screen isn't visible.
    val phase by t.animateFloat(0f, 2 * PI.toFloat(), infiniteRepeatable(tween(9000, easing = LinearEasing)), label = "phase")
    val breathe by t.animateFloat(0.55f, 1f, infiniteRepeatable(tween(2200), RepeatMode.Reverse), label = "breathe")

    BoxWithConstraints(modifier) {
        val sorted = halos.sortedByDescending { it.items.size }
        sorted.forEachIndexed { i, halo ->
            val d = haloSize(halo)
            val (fx, fy) = Slots[i]
            val drift = 5f
            val x = maxWidth * fx - d / 2 + (cos(phase + i * 1.7f) * drift).dp
            val y = maxHeight * fy - d / 2 + (sin(phase * 1.3f + i * 2.1f) * drift).dp
            HaloBubble(halo, d, breathe, Modifier.offset(x, y)) { onTap(halo) }
        }
    }
}

private fun haloSize(h: Halo): Dp = (80 + minOf(h.items.size, 8) * 6).dp

@Composable
private fun HaloBubble(halo: Halo, d: Dp, breathe: Float, modifier: Modifier, onTap: () -> Unit) {
    val count = halo.items.size
    val desc = when (halo.kind) {
        HaloKind.Setup -> "${halo.label}. Tap to set up."
        else -> "${halo.label}, $count new"
    }
    Column(
        modifier
            .width(d + 28.dp)
            .semantics(mergeDescendants = true) { contentDescription = desc }
            .clickable(role = Role.Button, onClick = onTap),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(Modifier.size(d), contentAlignment = Alignment.Center) {
            Canvas(Modifier.requiredSize(d * 1.6f)) { // glow spills past the disc
                val r = size.minDimension / 2
                drawCircle(Brush.radialGradient(listOf(halo.tint.copy(alpha = 0.45f * breathe), Color.Transparent), center, r), r)
            }
            Box(
                Modifier.size(d).clip(CircleShape).background(Disc).border(2.dp, halo.tint.copy(alpha = 0.6f + 0.4f * breathe), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                when {
                    halo.icon != null -> Image(halo.icon, null, Modifier.size(d * 0.46f).clip(RoundedCornerShape(12.dp)))
                    else -> Icon(if (halo.kind == HaloKind.Tasks) Icons.Rounded.Done else Icons.Rounded.Notifications, null, Modifier.size(d * 0.4f), tint = halo.tint)
                }
            }
            if (count > 0) {
                Text(
                    if (count > 99) "99+" else "$count",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = Black,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .background(halo.tint, RoundedCornerShape(12.dp))
                        .padding(horizontal = 8.dp, vertical = 2.dp),
                )
            }
        }
        Text(
            halo.items.firstOrNull()?.title ?: halo.label,
            style = MaterialTheme.typography.labelLarge,
            color = Dim,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 6.dp),
        )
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
    Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
        Text("Up next", style = MaterialTheme.typography.labelLarge, color = Dim)
        Spacer(Modifier.weight(1f))
        state.upNext.forEach { app ->
            Box(
                Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(Disc)
                    .border(1.dp, Color(0x33FFFFFF), CircleShape)
                    .semantics { contentDescription = "Open ${app.label}" }
                    .clickable(role = Role.Button) { actions.openApp(app.pkg) },
                contentAlignment = Alignment.Center,
            ) { Image(app.icon, null, Modifier.size(30.dp).clip(RoundedCornerShape(8.dp))) }
        }
    }
}

@Composable
private fun HaloSheet(halo: Halo, actions: GlanceActions, close: () -> Unit) {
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
            HaloKind.App -> {
                actions.widget(halo)
                if (halo.items.isEmpty()) Text("Nothing new here.", style = MaterialTheme.typography.bodyLarge, color = Dim)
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
