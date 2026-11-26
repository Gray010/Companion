package com.gray010.companion

import android.app.ActivityOptions
import android.app.AppOpsManager
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.appwidget.AppWidgetHost
import android.appwidget.AppWidgetHostView
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.Drawable
import android.os.Bundle
import android.os.Process
import android.provider.Settings
import android.text.format.DateUtils
import android.view.ViewGroup
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.gray010.companion.brain.Glance
import com.gray010.companion.brain.Predict
import java.time.Instant
import java.time.ZonedDateTime

/** The unlock catch-up: halos of news around Boo. Everything is read on the phone at open time; nothing is stored. */
class GlanceActivity : ComponentActivity() {

    private val prefs by lazy { getSharedPreferences("boo", Context.MODE_PRIVATE) }
    private val host by lazy { AppWidgetHost(this, 1024) }
    private val widgets by lazy { AppWidgetManager.getInstance(this) }
    private var state by mutableStateOf(GlanceState("", emptyList(), emptyList(), true))
    private var pendingWidget: Pair<String, Int>? = null // (package, widget id) while he approves/configures it
    private val readers = HashMap<String, AppWidgetHostView>() // off-screen widget views we read text from (Kite's P&L)

    private val bindWidget = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { r ->
        val (pkg, id) = pendingWidget ?: return@registerForActivityResult
        if (r.resultCode == RESULT_OK) configureOrKeep(pkg, id) else { host.deleteAppWidgetId(id); pendingWidget = null }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(SystemBarStyle.dark(android.graphics.Color.TRANSPARENT), SystemBarStyle.dark(android.graphics.Color.TRANSPARENT))
        super.onCreate(savedInstanceState)
        val name = prefs.getString("name", "Boo") ?: "Boo"
        // He may have turned animations off in Developer options / Accessibility: respect it.
        val reduceMotion = Settings.Global.getFloat(contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
        // Read pinned widgets once before the host starts listening, so their current content lands in these views.
        prefs.all.keys.filter { it.startsWith("widget:") }.forEach { key ->
            val id = prefs.getInt(key, 0)
            widgets.getAppWidgetInfo(id)?.let { readers[key.removePrefix("widget:")] = host.createView(applicationContext, id, it) }
        }
        setContent {
            GlanceScreen(
                state,
                booMood = if (state.halos.any { it.kind == HaloKind.App && it.items.isNotEmpty() }) Mood.Happy else Mood.Chill,
                booName = name,
                actions = GlanceActions(
                    open = { launch(it.key) },
                    openApp = ::launch,
                    setup = { startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)) },
                    taskDone = ::taskDone,
                    askUsageAccess = { startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)) },
                    widget = { halo -> WidgetSlot(halo.key) },
                ),
                reduceMotion = reduceMotion,
            )
        }
    }

    override fun onStart() { super.onStart(); host.startListening() }
    override fun onStop() { super.onStop(); host.stopListening() } // widgets stop updating while hidden: battery

    override fun onResume() {
        super.onResume()
        val lastLook = prefs.getLong("lastLookAt", 0)
        since = lastLook.takeIf { System.currentTimeMillis() - it < 20 * 3_600_000L }?.let {
            java.time.Instant.ofEpochMilli(it).atZone(java.time.ZoneId.systemDefault()).format(java.time.format.DateTimeFormatter.ofPattern("h:mm a")).lowercase()
        }
        prefs.edit().putLong("lastLookAt", System.currentTimeMillis()).apply()
        getSystemService(NotificationManager::class.java).cancel(BooNotifications.NOTE_ID)
        state = load()
        // Widgets may deliver their content a moment after the host starts listening; read again once.
        window.decorView.postDelayed({ if (!isFinishing) state = load() }, 1500)
    }

    private var since: String? = null

    // ---- gathering ----

    private fun load(): GlanceState {
        val halos = mutableListOf<Halo>()
        var kitePnl: Glance.Money? = null
        val access = getSystemService(NotificationManager::class.java)
            .isNotificationListenerAccessGranted(ComponentName(this, BooNotifications::class.java))
        if (!access) {
            halos += Halo(
                "setup:notifications", "Notifications", null, BooBlue,
                listOf(HaloItem("", "Let me read notifications from WhatsApp, Kite, Amazon and co. Nothing leaves the phone. " +
                    "If Android says it's restricted: App info > ⋮ > Allow restricted settings, then try again.", "")),
                HaloKind.Setup,
            )
        }
        val updates = BooNotifications.instance?.updates().orEmpty().groupBy { it.packageName }
        val pinned = prefs.all.keys.filter { it.startsWith("widget:") }.map { it.removePrefix("widget:") }
        for (pkg in (updates.keys + pinned).distinct()) {
            val icon = runCatching { packageManager.getApplicationIcon(pkg) }.getOrNull() ?: continue
            val bmp = icon.toBitmap(96)
            val items = updates[pkg].orEmpty().sortedByDescending { it.postTime }.map { sbn ->
                val ex = sbn.notification.extras
                HaloItem(
                    ex.getCharSequence("android.title")?.toString().orEmpty(),
                    ex.getCharSequence("android.text")?.toString().orEmpty(),
                    DateUtils.getRelativeTimeSpanString(sbn.postTime, System.currentTimeMillis(), DateUtils.MINUTE_IN_MILLIS).toString(),
                    sbn.notification.contentIntent?.let { pi -> { send(pi) } },
                )
            }
            val pnl = readers[pkg]?.let { Glance.todayPnl(texts(it)) }
            if (pnl != null) kitePnl = pnl
            val tint = when { pnl == null -> tintOf(bmp); pnl.up -> Gain; else -> Loss }
            halos += Halo(pkg, label(pkg), bmp.asImageBitmap(), tint, items, hasWidget = pkg in pinned, note = pnl?.let { "Today ${it.text}" })
        }
        val tasks = prefs.getString("tasks", "").orEmpty().lines().filter { it.isNotBlank() }
        if (tasks.isNotEmpty()) halos += Halo("tasks", "Tasks", null, BooBlue, tasks.map { HaloItem(it, "", "") }, HaloKind.Tasks)

        val news = halos.filter { it.kind == HaloKind.App && it.items.isNotEmpty() }.sortedByDescending { it.items.size }.map { it.label to it.items.size }
        val usage = hasUsageAccess()
        return GlanceState(Glance.line(news, tasks.size, kitePnl, since), halos, if (usage) upNext() else emptyList(), usage)
    }

    private fun upNext(): List<UpNextApp> {
        val now = ZonedDateTime.now()
        val events = getSystemService(UsageStatsManager::class.java).queryEvents(now.minusDays(14).toInstant().toEpochMilli(), now.toInstant().toEpochMilli())
        val opens = ArrayList<Pair<String, Instant>>()
        val e = UsageEvents.Event()
        while (events.getNextEvent(e)) if (e.eventType == UsageEvents.Event.ACTIVITY_RESUMED) opens += e.packageName to Instant.ofEpochMilli(e.timeStamp)
        val home = packageManager.queryIntentActivities(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME), 0).map { it.activityInfo.packageName }
        val skip = (home + packageName + "com.android.systemui").toSet()
        return Predict.apps(opens, now, skip).mapNotNull { pkg ->
            val icon = runCatching { packageManager.getApplicationIcon(pkg) }.getOrNull() ?: return@mapNotNull null
            if (packageManager.getLaunchIntentForPackage(pkg) == null) return@mapNotNull null
            UpNextApp(pkg, label(pkg), icon.toBitmap(72).asImageBitmap())
        }
    }

    private fun hasUsageAccess(): Boolean =
        getSystemService(AppOpsManager::class.java).unsafeCheckOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS, Process.myUid(), packageName) == AppOpsManager.MODE_ALLOWED

    // ---- actions ----

    private fun launch(pkg: String) {
        packageManager.getLaunchIntentForPackage(pkg)?.let { startActivity(it) }
    }

    /** Opens the exact chat/order the notification points to. Android 14 needs us to vouch for the other app's screen start. */
    private fun send(pi: PendingIntent) {
        val opts = ActivityOptions.makeBasic().setPendingIntentBackgroundActivityStartMode(ActivityOptions.MODE_BACKGROUND_ACTIVITY_START_ALLOWED)
        runCatching { pi.send(this, 0, null, null, null, null, opts.toBundle()) }
    }

    private fun taskDone(text: String) {
        val left = prefs.getString("tasks", "").orEmpty().lines().filter { it.isNotBlank() && it != text }
        prefs.edit().putString("tasks", left.joinToString("\n")).apply()
        state = load()
    }

    // ---- hosted widgets (e.g. Kite's P&L widget inside Kite's halo) ----

    @androidx.compose.runtime.Composable
    private fun WidgetSlot(pkg: String) {
        val id = prefs.getInt("widget:$pkg", 0)
        val info = if (id != 0) widgets.getAppWidgetInfo(id) else null
        if (info != null) {
            Column(Modifier.fillMaxWidth().padding(bottom = 12.dp)) {
                AndroidView(
                    factory = { ctx -> host.createView(ctx, id, info).also { readers[pkg] = it }.apply { layoutParams = ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT) } },
                    modifier = Modifier.fillMaxWidth().height(maxOf(info.minHeight / resources.displayMetrics.density, 110f).dp),
                )
                TextButton(onClick = { host.deleteAppWidgetId(id); prefs.edit().remove("widget:$pkg").apply(); state = load() }) {
                    Text("Remove widget", color = Color(0xB3FFFFFF))
                }
            }
            return
        }
        val provider = widgets.installedProviders.firstOrNull { it.provider.packageName == pkg } ?: return
        TextButton(onClick = { addWidget(pkg, provider.provider) }, modifier = Modifier.fillMaxWidth().height(48.dp)) {
            Text("Show ${label(pkg)}'s widget here", color = BooBlue)
        }
    }

    private fun addWidget(pkg: String, provider: ComponentName) {
        val id = host.allocateAppWidgetId()
        pendingWidget = pkg to id
        if (widgets.bindAppWidgetIdIfAllowed(id, provider)) configureOrKeep(pkg, id)
        else bindWidget.launch(
            Intent(AppWidgetManager.ACTION_APPWIDGET_BIND)
                .putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id)
                .putExtra(AppWidgetManager.EXTRA_APPWIDGET_PROVIDER, provider),
        )
    }

    private fun configureOrKeep(pkg: String, id: Int) {
        if (widgets.getAppWidgetInfo(id)?.configure != null) {
            @Suppress("DEPRECATION") host.startAppWidgetConfigureActivityForResult(this, id, 0, CONFIGURE, null)
        } else keepWidget(pkg, id)
    }

    @Deprecated("Widget configure screens only report back through onActivityResult.")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        @Suppress("DEPRECATION") super.onActivityResult(requestCode, resultCode, data)
        if (requestCode != CONFIGURE) return
        val (pkg, id) = pendingWidget ?: return
        if (resultCode == RESULT_OK) keepWidget(pkg, id) else { host.deleteAppWidgetId(id); pendingWidget = null }
    }

    private fun keepWidget(pkg: String, id: Int) {
        prefs.getInt("widget:$pkg", 0).takeIf { it != 0 && it != id }?.let(host::deleteAppWidgetId)
        prefs.edit().putInt("widget:$pkg", id).apply()
        widgets.getAppWidgetInfo(id)?.let { readers[pkg] = host.createView(applicationContext, id, it) }
        pendingWidget = null
        state = load()
    }

    // ---- helpers ----

    /** Visible texts of a widget in reading order (depth-first). */
    private fun texts(v: android.view.View): List<String> = when (v) {
        is android.widget.TextView -> if (v.visibility == android.view.View.VISIBLE) listOf(v.text.toString()) else emptyList()
        is ViewGroup -> (0 until v.childCount).flatMap { texts(v.getChildAt(it)) }
        else -> emptyList()
    }

    private fun label(pkg: String) = runCatching { packageManager.getApplicationLabel(packageManager.getApplicationInfo(pkg, 0)).toString() }.getOrDefault(pkg)

    private companion object { const val CONFIGURE = 41 }
}

private val Gain = Color(0xFF4BE08F)
private val Loss = Color(0xFFFF6B6B)

private fun Drawable.toBitmap(px: Int): Bitmap {
    val b = Bitmap.createBitmap(px, px, Bitmap.Config.ARGB_8888)
    setBounds(0, 0, px, px)
    draw(Canvas(b))
    return b
}

/** The halo's glow colour: the app icon's most vivid colour, lifted so it glows on black. */
internal fun tintOf(icon: Bitmap): Color {
    val small = Bitmap.createScaledBitmap(icon, 16, 16, true)
    var best = 0
    var bestScore = -1f
    val hsv = FloatArray(3)
    for (y in 0 until 16) for (x in 0 until 16) {
        val c = small.getPixel(x, y)
        if (android.graphics.Color.alpha(c) < 200) continue
        android.graphics.Color.colorToHSV(c, hsv)
        val score = hsv[1] * hsv[2]
        if (score > bestScore) { bestScore = score; best = c }
    }
    if (bestScore < 0.15f) return BooBlue // grey/white icon: use Boo's blue
    android.graphics.Color.colorToHSV(best, hsv)
    hsv[2] = maxOf(hsv[2], 0.85f)
    return Color(android.graphics.Color.HSVToColor(hsv))
}
