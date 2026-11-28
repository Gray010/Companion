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
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.service.notification.StatusBarNotification
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.dp
import com.gray010.companion.brain.Glance
import com.gray010.companion.brain.Glance.Section
import com.gray010.companion.brain.Predict
import com.gray010.companion.brain.Rules
import kotlinx.coroutines.delay
import java.time.Instant
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter

/**
 * The catch-up (mockup C): a bottom sheet over whatever he was doing. Opened by tapping the floater or the app icon.
 * Everything is read on the phone when it opens; nothing leaves it. Missing permissions show as rows at the top,
 * so the first open doubles as setup.
 */
class GlanceActivity : ComponentActivity() {

    private val prefs by lazy { getSharedPreferences("boo", Context.MODE_PRIVATE) }
    private val host by lazy { AppWidgetHost(this, 1024) }
    private val widgets by lazy { AppWidgetManager.getInstance(this) }
    private val actions by lazy { Actions(applicationContext) }
    private val clock = DateTimeFormatter.ofPattern("h:mm a")

    private var state by mutableStateOf(CatchUpState(null, null, emptyList(), emptyList(), false))
    private var tab by mutableStateOf(Tab.All)
    private var reply by mutableStateOf<Reply?>(null)
    private var lastCommand = ""
    private var next = emptyList<NextApp>() // read once per open: two weeks of usage events isn't free
    private var pendingWidget: Pair<String, Int>? = null // (package, widget id) while he approves/configures it
    private val readers = HashMap<String, AppWidgetHostView>() // off-screen widget views we read text from (Kite's P&L)

    private val bindWidget = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { r ->
        val (pkg, id) = pendingWidget ?: return@registerForActivityResult
        if (r.resultCode == RESULT_OK) configureOrKeep(pkg, id) else { host.deleteAppWidgetId(id); pendingWidget = null }
    }

    // A command needed a runtime permission: ask, then retry the same command once.
    private val permission = registerForActivityResult(ActivityResultContracts.RequestPermission()) { ok ->
        reply = if (ok) actions.run(Rules.parse(lastCommand)) else Reply("Fine. Can't do it without that though.", Mood.Sassy)
    }

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(SystemBarStyle.dark(android.graphics.Color.TRANSPARENT), SystemBarStyle.dark(android.graphics.Color.TRANSPARENT))
        super.onCreate(savedInstanceState)
        tabFrom(intent)
        // Read pinned widgets before the host starts listening, so their current content lands in these views.
        prefs.all.keys.filter { it.startsWith("widget:") }.forEach { key ->
            val id = prefs.getInt(key, 0)
            widgets.getAppWidgetInfo(id)?.let { readers[key.removePrefix("widget:")] = host.createView(applicationContext, id, it) }
        }
        val name = prefs.getString("name", "Boo") ?: "Boo"
        setContent {
            val sheet = rememberModalBottomSheetState(skipPartiallyExpanded = true)
            ModalBottomSheet(
                onDismissRequest = ::finish,
                sheetState = sheet,
                shape = SheetShape,
                containerColor = SheetBg,
                scrimColor = Scrim,
                dragHandle = null, // drawn by CatchUp to the comp's size
                contentWindowInsets = { WindowInsets(0) },
            ) {
                CatchUp(
                    state, tab, { tab = it }, reply, name,
                    CatchUpActions(clear = ::clear, taskDone = ::taskDone, send = ::send, pick = { reply = Reply(it.run(), Mood.Happy) }, cancel = { reply = Reply("Cancelled. Nothing happened.") }),
                    Modifier.navigationBarsPadding().imePadding().fillMaxHeight(0.7f),
                )
            }
            LaunchedEffect(reply) {
                val r = reply ?: return@LaunchedEffect
                r.needs?.let { permission.launch(it) }
                if (r.confirm.isNotEmpty()) { delay(10_000); reply = Reply("Cancelled. Nothing happened.") }
            }
        }
    }

    override fun onNewIntent(intent: Intent) { super.onNewIntent(intent); tabFrom(intent) }

    private fun tabFrom(i: Intent) {
        i.getStringExtra("tab")?.let { t -> Tab.entries.firstOrNull { it.name.equals(t, ignoreCase = true) }?.let { tab = it } }
    }

    override fun onStart() { super.onStart(); host.startListening() }
    override fun onStop() { super.onStop(); host.stopListening() } // widgets stop updating while hidden: battery

    override fun onResume() {
        super.onResume()
        BooNotifications.instance?.refreshFloater() // he may have just granted "Appear on top"
        next = nextApps()
        state = load()
        // Widgets may deliver their content a moment after the host starts listening; read again once.
        window.decorView.postDelayed({ if (!isFinishing) state = load() }, 1500)
    }

    // ---- gathering ----

    private fun load(): CatchUpState {
        val now = System.currentTimeMillis()
        val cleared = prefs.getLong("clearedAt", 0)
        val setup = mutableListOf<Setup>()
        val nm = getSystemService(NotificationManager::class.java)
        val me = ComponentName(this, BooNotifications::class.java)
        if (!nm.isNotificationListenerAccessGranted(me)) setup += Setup(
            "Let me read notifications", "WhatsApp, Kite, Amazon and co. Nothing leaves the phone. Blocked? App info › ⋮ › Allow restricted settings.", false,
        ) { start(Intent(Settings.ACTION_NOTIFICATION_LISTENER_DETAIL_SETTINGS).putExtra(Settings.EXTRA_NOTIFICATION_LISTENER_COMPONENT_NAME, me.flattenToString())) }
        if (!Settings.canDrawOverlays(this)) setup += Setup(
            "Let me float on your screen", "So you can tap me from any app.", true,
        ) { start(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName"))) }
        val eyes = BooEyes.on(this)
        if (!eyes) setup += Setup(
            "Let me read your screen", "So I know what you're up to. Banking apps start off, passwords never. Blocked? App info › ⋮ › Allow restricted settings.", true,
        ) { start(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) } // the per-service page isn't public API; he taps Installed apps › Companion
        if (!usageAccess()) setup += Setup(
            "Let me see which apps you open", "So I can line up the next one. Stays on the phone.", true,
        ) { start(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS, Uri.parse("package:$packageName"))).onFailure { start(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)) } }

        val waiting = BooNotifications.instance?.updates().orEmpty().filter { it.postTime > cleared }
        val bySection = waiting.groupBy { sectionOf(it.packageName) }
        val taskLines = prefs.getString("tasks", "").orEmpty().lines().filter { it.isNotBlank() }.map { raw ->
            val (text, due) = Glance.task(raw)
            Triple(raw, text, due)
        }.sortedBy { it.third ?: Long.MAX_VALUE }
        val soon = taskLines.any { Glance.dueSoon(it.third, now) }
        val groups = Glance.order(ZonedDateTime.now(), soon).filter { it != Section.Tasks }.map { s -> Group(s, lines(bySection[s].orEmpty())) }

        return CatchUpState(
            since = cleared.takeIf { now - it < 20 * 3_600_000L }?.let(::time),
            kite = kite(),
            groups = groups,
            tasks = taskLines.map { (raw, text, due) -> TaskLine(raw, text, due?.let(::time)) },
            tasksFirst = soon,
            setup = setup,
            addKite = if (!eyes && KITE !in readers && hasWidget(KITE)) ({ addWidget(KITE) }) else null,
            kiteIcon = icon(KITE),
            kiteHint = when {
                eyes -> "Open Kite's holdings once and I'll grab today's P&L off the screen."
                KITE in readers -> "Kite's widget hasn't shown a number yet. Open Kite once so it logs in."
                else -> null
            },
            next = next,
            seen = if (eyes) ({ start(Intent(this, ReadingActivity::class.java)) }) else null,
        )
    }

    /** One line per conversation: the newest notification's text, and the messages it holds. */
    private fun lines(sbns: List<StatusBarNotification>): List<Line> =
        sbns.groupBy { it.packageName to (it.notification.extras.getCharSequence("android.title")?.toString() ?: "") }
            .map { (key, list) -> key to list }
            .sortedByDescending { (_, list) -> list.maxOf { it.postTime } }
            .map { (key, list) ->
                val latest = list.maxBy { it.postTime }
                val ex = latest.notification.extras
                Line(
                    key = key.first + "/" + key.second,
                    icon = icon(key.first),
                    title = key.second.ifEmpty { label(key.first) },
                    text = ex.getCharSequence("android.text")?.toString().orEmpty(),
                    count = list.sumOf(BooNotifications::messages),
                    time = time(latest.postTime),
                    open = latest.notification.contentIntent?.let { pi -> { send(pi) } },
                )
            }

    private fun sectionOf(pkg: String) = when (pkg) {
        KITE -> Section.Money
        "in.amazon.mShop.android.shopping", "com.samsung.android.calendar", "com.google.android.calendar" -> Section.Updates
        else -> Section.Messages
    }

    /** Today's P&L read off Kite's pinned widget; "updated" is when the figure last changed. */
    private fun kite(): Kite? {
        readers[KITE]?.let { Glance.todayPnl(texts(it)) }?.let { Seen.kite(this, it) }
        val text = prefs.getString("kiteText", null) ?: return null
        return Kite(text, prefs.getBoolean("kiteUp", true), time(prefs.getLong("kiteAt", 0)))
    }

    // ---- apps he's about to open (Usage access) ----

    private fun usageAccess() = getSystemService(AppOpsManager::class.java)
        .unsafeCheckOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS, applicationInfo.uid, packageName) == AppOpsManager.MODE_ALLOWED

    private fun nextApps(): List<NextApp> {
        if (!usageAccess()) return emptyList()
        val now = System.currentTimeMillis()
        val events = getSystemService(UsageStatsManager::class.java).queryEvents(now - 14 * 86_400_000L, now)
        val opens = ArrayList<Pair<String, Instant>>()
        val e = UsageEvents.Event()
        while (events.getNextEvent(e)) if (e.eventType == UsageEvents.Event.ACTIVITY_RESUMED) opens += e.packageName to Instant.ofEpochMilli(e.timeStamp)
        val home = packageManager.queryIntentActivities(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME), 0).map { it.activityInfo.packageName }
        val skip = home.toSet() + packageName + "com.android.systemui" + "com.android.settings"
        return Predict.apps(opens, ZonedDateTime.now(), skip).mapNotNull { pkg ->
            val launch = packageManager.getLaunchIntentForPackage(pkg) ?: return@mapNotNull null
            NextApp(label(pkg), icon(pkg)) { start(launch); finish() }
        }
    }

    // ---- actions ----

    private fun clear() {
        prefs.edit().putLong("clearedAt", System.currentTimeMillis()).apply()
        BooNotifications.instance?.refreshFloater()
        state = load()
    }

    private fun send(text: String) {
        lastCommand = text
        reply = actions.run(Rules.parse(text))
        state = load() // "add task …" lands in the list right away
    }

    private fun taskDone(t: TaskLine) {
        val left = prefs.getString("tasks", "").orEmpty().lines().filter { it.isNotBlank() && it != t.raw }
        prefs.edit().putString("tasks", left.joinToString("\n")).apply()
        state = load()
    }

    private fun start(i: Intent) = runCatching { startActivity(i) }

    /** Opens the exact chat/order the notification points to. Android 14 needs us to vouch for the other app's screen start. */
    private fun send(pi: PendingIntent) {
        val opts = ActivityOptions.makeBasic().setPendingIntentBackgroundActivityStartMode(ActivityOptions.MODE_BACKGROUND_ACTIVITY_START_ALLOWED)
        runCatching { pi.send(this, 0, null, null, null, null, opts.toBundle()) }
        finish()
    }

    // ---- hosted widget (Kite's P&L, read off-screen, never shown) ----

    private fun hasWidget(pkg: String) = widgets.installedProviders.any { it.provider.packageName == pkg }

    private fun addWidget(pkg: String) {
        val provider = widgets.installedProviders.firstOrNull { it.provider.packageName == pkg }?.provider ?: return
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
    private fun texts(v: View): List<String> = when (v) {
        is TextView -> if (v.visibility == View.VISIBLE) listOf(v.text.toString()) else emptyList()
        is ViewGroup -> (0 until v.childCount).flatMap { texts(v.getChildAt(it)) }
        else -> emptyList()
    }

    private fun time(ms: Long) = Instant.ofEpochMilli(ms).atZone(ZoneId.systemDefault()).format(clock).lowercase()

    private fun label(pkg: String) = runCatching { packageManager.getApplicationLabel(packageManager.getApplicationInfo(pkg, 0)).toString() }.getOrDefault(pkg)

    private val icons = HashMap<String, androidx.compose.ui.graphics.ImageBitmap?>()
    private fun icon(pkg: String) = icons.getOrPut(pkg) {
        runCatching { packageManager.getApplicationIcon(pkg) }.getOrNull()?.toBitmap((32 * resources.displayMetrics.density).toInt())?.asImageBitmap()
    }

    private companion object {
        const val CONFIGURE = 41
        const val KITE = Seen.KITE
    }
}

private fun Drawable.toBitmap(px: Int): Bitmap {
    val b = Bitmap.createBitmap(px, px, Bitmap.Config.ARGB_8888)
    setBounds(0, 0, px, px)
    draw(Canvas(b))
    return b
}
