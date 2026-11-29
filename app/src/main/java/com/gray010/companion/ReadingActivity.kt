package com.gray010.companion

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/**
 * "What Boo read": the apps he read, newest first, with screen, time, how long the read took and the text.
 * "Apps" shows every app with its on/off switch. Everything loads off the main thread, so it opens instantly.
 */
class ReadingActivity : ComponentActivity() {

    private class AppRow(val pkg: String, val label: String, val icon: ImageBitmap?, val allowed: Boolean, val read: Seen.Read?)

    private var read by mutableStateOf<List<AppRow>?>(null) // null = still loading
    private var apps by mutableStateOf<List<AppRow>?>(null)
    private var showApps by mutableStateOf(false)
    private var open by mutableStateOf<String?>(null)
    private var version by mutableStateOf(0) // bump to reload
    private val clock = DateTimeFormatter.ofPattern("d MMM, h:mm a")
    private val icons = HashMap<String, ImageBitmap?>() // touched only on Dispatchers.Default
    private val labels = HashMap<String, String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(SystemBarStyle.dark(android.graphics.Color.TRANSPARENT), SystemBarStyle.dark(android.graphics.Color.TRANSPARENT))
        super.onCreate(savedInstanceState)
        setContent {
            LaunchedEffect(version) { read = withContext(Dispatchers.Default) { loadRead() } }
            LaunchedEffect(showApps, version) { if (showApps) apps = withContext(Dispatchers.Default) { loadApps() } }
            Column(Modifier.fillMaxSize().background(SheetBg).safeDrawingPadding()) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Column(Modifier.weight(1f)) {
                        Text(if (showApps) "Apps I read" else "What I read", style = Title, modifier = Modifier.semantics { heading() })
                        Text(if (showApps) "Switch off what I shouldn't read." else "Last screen per app. Stays on this phone.", style = Sub)
                    }
                    Pill(if (showApps) "Done" else "Apps", filled = false) { showApps = !showApps }
                    if (!showApps) Pill("Wipe", filled = true) { Seen.wipe(this@ReadingActivity); version++ }
                }
                val rows = if (showApps) apps else read
                when {
                    rows == null -> Note("Loading…")
                    rows.isEmpty() -> Note("Nothing read yet. Open an app and come back.")
                    else -> LazyColumn(Modifier.weight(1f)) { items(rows, key = { it.pkg }) { r -> AppItem(r) } }
                }
            }
        }
    }

    override fun onRestart() { super.onRestart(); version++ } // he may have used apps since

    @Composable
    private fun Pill(text: String, filled: Boolean, onClick: () -> Unit) = Box(
        Modifier.clip(RoundedCornerShape(12.dp)).background(if (filled) Accent else Color.Transparent)
            .then(if (filled) Modifier else Modifier.border(1.dp, SegEdge, RoundedCornerShape(12.dp)))
            .clickable(onClick = onClick).height(36.dp).padding(horizontal = 14.dp),
        contentAlignment = Alignment.Center,
    ) { Text(text, style = if (filled) Button else Button.copy(color = Fg)) }

    @Composable
    private fun Note(text: String) = Text(text, style = RowText, modifier = Modifier.padding(16.dp))

    @Composable
    private fun AppItem(r: AppRow) {
        val text = r.read?.text?.takeIf { it.isNotEmpty() }
        val expanded = !showApps && open == r.pkg && text != null
        Column(Modifier.fillMaxWidth().clickable(enabled = !showApps && text != null, onClickLabel = if (expanded) "Hide" else "Show what was read") { open = if (expanded) null else r.pkg }) {
            Row(Modifier.heightIn(min = 60.dp).padding(horizontal = 16.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(Modifier.size(32.dp).clip(RoundedCornerShape(9.dp))) { r.icon?.let { Image(it, contentDescription = null, modifier = Modifier.size(32.dp)) } }
                Column(Modifier.weight(1f)) {
                    Text(r.label, style = RowTitle, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(meta(r), style = RowText, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    if (!showApps && r.read?.hides == true) Text("Hides its text from me", style = Meta.copy(color = Accent))
                }
                if (showApps) Switch(
                    checked = r.allowed,
                    onCheckedChange = { on ->
                        Seen.set(this@ReadingActivity, r.pkg, on)
                        apps = apps?.map { if (it.pkg == r.pkg) AppRow(it.pkg, it.label, it.icon, on, if (on) it.read else null) else it }
                        if (!on) read = read?.filter { it.pkg != r.pkg }
                    },
                    colors = SwitchDefaults.colors(checkedTrackColor = Accent, checkedThumbColor = OnAccent),
                )
            }
            if (expanded) Text(text!!, style = RowText.copy(color = Fg), modifier = Modifier.padding(start = 60.dp, end = 16.dp, bottom = 12.dp))
            Box(Modifier.fillMaxWidth().height(1.dp).background(Divider))
        }
    }

    private fun meta(r: AppRow): String {
        if (showApps) return if (!r.allowed) "Off" else r.read?.let { "Read " + time(it.at) } ?: "On, nothing read yet"
        val x = r.read ?: return ""
        return listOf(x.screen, time(x.at), "${x.ms} ms").filter { it.isNotEmpty() }.joinToString(" · ")
    }

    private fun time(ms: Long) = Instant.ofEpochMilli(ms).atZone(ZoneId.systemDefault()).format(clock).lowercase()

    private fun loadRead(): List<AppRow> = Seen.all(this).entries.sortedByDescending { it.value.at }
        .map { (pkg, r) -> AppRow(pkg, label(pkg), icon(pkg), true, r) }

    /** Launcher apps, the ones read most recently first, then A to Z. */
    private fun loadApps(): List<AppRow> {
        val seen = Seen.all(this)
        return packageManager.queryIntentActivities(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER), 0)
            .map { it.activityInfo.packageName }.distinct().filter { it != packageName }
            .map { pkg -> AppRow(pkg, label(pkg), icon(pkg), Seen.allowed(this, pkg), seen[pkg]) }
            .sortedWith(compareByDescending<AppRow> { it.read?.at ?: 0 }.thenBy { it.label.lowercase() })
    }

    private fun label(pkg: String) = synchronized(labels) {
        labels.getOrPut(pkg) { runCatching { packageManager.getApplicationLabel(packageManager.getApplicationInfo(pkg, 0)).toString() }.getOrDefault(pkg) }
    }

    private fun icon(pkg: String) = synchronized(icons) {
        icons.getOrPut(pkg) {
            runCatching { packageManager.getApplicationIcon(pkg) }.getOrNull()?.let { d ->
                val px = (32 * resources.displayMetrics.density).toInt()
                Bitmap.createBitmap(px, px, Bitmap.Config.ARGB_8888).also { d.setBounds(0, 0, px, px); d.draw(Canvas(it)) }.asImageBitmap()
            }
        }
    }
}
