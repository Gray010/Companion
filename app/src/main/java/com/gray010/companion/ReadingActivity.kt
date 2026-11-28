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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/** "What Boo read": every app with its switch, the last screen read from it, and a wipe button. All local. */
class ReadingActivity : ComponentActivity() {

    private class AppRow(val pkg: String, val label: String, val icon: ImageBitmap?, val allowed: Boolean, val at: Long?, val text: String?)

    private var rows by mutableStateOf(emptyList<AppRow>())
    private var open by mutableStateOf<String?>(null)
    private val clock = DateTimeFormatter.ofPattern("d MMM, h:mm a")
    private val icons = HashMap<String, ImageBitmap?>()

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(SystemBarStyle.dark(android.graphics.Color.TRANSPARENT), SystemBarStyle.dark(android.graphics.Color.TRANSPARENT))
        super.onCreate(savedInstanceState)
        setContent {
            Column(Modifier.fillMaxSize().background(SheetBg).safeDrawingPadding()) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("What I read", style = Title, modifier = Modifier.semantics { heading() })
                        Text("Last screen per app. Stays on this phone.", style = Sub)
                    }
                    Box(
                        Modifier.clip(RoundedCornerShape(12.dp)).background(Accent).clickable(onClickLabel = "Wipe everything Boo read") { Seen.wipe(this@ReadingActivity); load() }
                            .height(36.dp).padding(horizontal = 14.dp),
                        contentAlignment = Alignment.Center,
                    ) { Text("Wipe", style = Button) }
                }
                LazyColumn(Modifier.weight(1f)) {
                    items(rows, key = { it.pkg }) { r -> AppItem(r) }
                }
            }
        }
    }

    override fun onResume() { super.onResume(); load() }

    @androidx.compose.runtime.Composable
    private fun AppItem(r: AppRow) {
        val expanded = open == r.pkg && r.text != null
        Column(Modifier.fillMaxWidth().clickable(enabled = r.text != null, onClickLabel = if (expanded) "Hide" else "Show what was read") { open = if (expanded) null else r.pkg }) {
            Row(Modifier.heightIn(min = 60.dp).padding(horizontal = 16.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(Modifier.size(32.dp).clip(RoundedCornerShape(9.dp))) { r.icon?.let { Image(it, contentDescription = null, modifier = Modifier.size(32.dp)) } }
                Column(Modifier.weight(1f)) {
                    Text(r.label, style = RowTitle, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(
                        when { !r.allowed -> "Off"; r.at == null -> "Nothing read yet"; else -> "Read " + Instant.ofEpochMilli(r.at).atZone(ZoneId.systemDefault()).format(clock).lowercase() },
                        style = RowText,
                    )
                }
                Switch(
                    checked = r.allowed,
                    onCheckedChange = { Seen.set(this@ReadingActivity, r.pkg, it); load() },
                    colors = SwitchDefaults.colors(checkedTrackColor = Accent, checkedThumbColor = OnAccent),
                )
            }
            if (expanded) Text(r.text!!, style = RowText.copy(color = Fg), modifier = Modifier.padding(start = 60.dp, end = 16.dp, bottom = 12.dp))
            Box(Modifier.fillMaxWidth().height(1.dp).background(Divider))
        }
    }

    /** Launcher apps, the ones read most recently first, then A to Z. */
    private fun load() {
        val seen = Seen.all(this)
        val pm = packageManager
        rows = pm.queryIntentActivities(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER), 0)
            .map { it.activityInfo.packageName }.distinct().filter { it != packageName }
            .map { pkg ->
                val label = runCatching { pm.getApplicationLabel(pm.getApplicationInfo(pkg, 0)).toString() }.getOrDefault(pkg)
                AppRow(pkg, label, icon(pkg), Seen.allowed(this, pkg), seen[pkg]?.first, seen[pkg]?.second)
            }
            .sortedWith(compareByDescending<AppRow> { it.at ?: 0 }.thenBy { it.label.lowercase() })
    }

    private fun icon(pkg: String) = icons.getOrPut(pkg) {
        runCatching { packageManager.getApplicationIcon(pkg) }.getOrNull()?.let { d ->
            val px = (32 * resources.displayMetrics.density).toInt()
            Bitmap.createBitmap(px, px, Bitmap.Config.ARGB_8888).also { d.setBounds(0, 0, px, px); d.draw(Canvas(it)) }.asImageBitmap()
        }
    }
}
