package com.gray010.companion

import android.app.ActivityOptions
import android.app.AppOpsManager
import android.app.Notification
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
import android.os.Parcelable
import android.provider.Settings
import android.service.notification.StatusBarNotification
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.gray010.companion.brain.Glance
import com.gray010.companion.brain.Glance.Section
import com.gray010.companion.brain.Predict
import java.time.Instant
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter

/**
 * Everything the catch-up shows, read on the phone when it opens: notifications, Kite, tasks, apps up next.
 * Shared by the app screen (GlanceActivity) and the HUD over other apps (Hud). Nothing leaves the phone.
 * [start] opens a screen and says if it could (the HUD needs NEW_TASK), [done] closes whichever surface is showing after it hands off to another app.
 */
class Feed(private val ctx: Context, private val start: (Intent) -> Boolean, private val done: () -> Unit) {

    private val prefs = ctx.getSharedPreferences("boo", Context.MODE_PRIVATE)
    private val pm = ctx.packageManager
    private val clock = DateTimeFormatter.ofPattern("h:mm a")
    val host = AppWidgetHost(ctx.applicationContext, 1024)
    val widgets: AppWidgetManager = AppWidgetManager.getInstance(ctx)
    val readers = HashMap<String, AppWidgetHostView>() // off-screen widget views we read text from (Kite's P&L)
    private var next = emptyList<NextApp>()

    /** Read pinned widgets before the host starts listening, so their current content lands in these views. */
    fun attachWidgets() {
        prefs.all.keys.filter { it.startsWith("widget:") }.forEach { key ->
            val id = prefs.getInt(key, 0)
            widgets.getAppWidgetInfo(id)?.let { readers[key.removePrefix("widget:")] = host.createView(ctx.applicationContext, id, it) }
        }
    }

    /** Two weeks of usage events isn't free: read once per open. */
    fun refreshNext() { next = nextApps() }

    fun load(addKite: (() -> Unit)? = null): CatchUpState {
        val now = System.currentTimeMillis()
        val cleared = prefs.getLong("clearedAt", 0)
        val setup = mutableListOf<Setup>()
        val nm = ctx.getSystemService(NotificationManager::class.java)
        val me = ComponentName(ctx, BooNotifications::class.java)
        if (!nm.isNotificationListenerAccessGranted(me)) setup += Setup(
            "Let me read notifications", "WhatsApp, Kite, Amazon and co. Nothing leaves the phone. Blocked? App info › ⋮ › Allow restricted settings.", false,
        ) { start(Intent(Settings.ACTION_NOTIFICATION_LISTENER_DETAIL_SETTINGS).putExtra(Settings.EXTRA_NOTIFICATION_LISTENER_COMPONENT_NAME, me.flattenToString())) }
        if (!Settings.canDrawOverlays(ctx)) setup += Setup(
            "Let me float on your screen", "So you can tap me from any app.", true,
        ) { start(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:${ctx.packageName}"))) }
        val eyes = BooEyes.on(ctx)
        if (!eyes) setup += Setup(
            "Let me read your screen", "So I know what you're up to. Banking apps start off, passwords never. Blocked? App info › ⋮ › Allow restricted settings.", true,
        ) { start(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) } // the per-service page isn't public API; he taps Installed apps › Companion
        if (!usageAccess()) setup += Setup(
            "Let me see which apps you open", "So I can line up the next one. Stays on the phone.", true,
        ) { if (!start(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS, Uri.parse("package:${ctx.packageName}")))) start(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)) }

        val waiting = BooNotifications.instance?.updates().orEmpty().filter { it.postTime > cleared && it.key !in gone }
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
            addKite = if (!eyes && KITE !in readers && hasWidget(KITE)) addKite else null,
            kiteIcon = icon(KITE),
            kiteHint = when {
                eyes -> "Open Kite's holdings once and I'll grab today's P&L off the screen."
                KITE in readers -> "Kite's widget hasn't shown a number yet. Open Kite once so it logs in."
                else -> null
            },
            next = next,
            seen = if (eyes) ({ start(Intent(ctx, ReadingActivity::class.java)) }) else null,
        )
    }

    // Swiped away: the system removes them a beat later, so hide them now rather than flash them back on reload.
    private val gone = HashSet<String>()

    /** Swipe = dismiss for real: clears the conversation's notifications from the phone too. */
    private fun dismiss(keys: List<String>) {
        gone += keys
        BooNotifications.instance?.let { s -> keys.forEach { runCatching { s.cancelNotification(it) } } }
    }

    /** One line per conversation: the newest notification's text, and the messages it holds. */
    private fun lines(sbns: List<StatusBarNotification>): List<Line> =
        sbns.groupBy { it.packageName to (it.notification.extras.getCharSequence(Notification.EXTRA_TITLE)?.toString() ?: "") }
            .entries.sortedByDescending { (_, list) -> list.maxOf { it.postTime } }
            .map { (key, list) ->
                val latest = list.maxBy { it.postTime }
                val keys = list.map { it.key }
                Line(
                    key = key.first + "/" + key.second,
                    icon = icon(key.first),
                    title = key.second.ifEmpty { label(key.first) },
                    text = latest.notification.extras.getCharSequence(Notification.EXTRA_TEXT)?.toString().orEmpty(),
                    count = list.sumOf(BooNotifications::messages),
                    time = time(latest.postTime),
                    open = latest.notification.contentIntent?.let { pi -> { send(pi) } },
                    full = list.sortedBy { it.postTime }.flatMap(::fullText).takeLast(8).joinToString("\n"),
                    dismiss = { dismiss(keys) },
                )
            }

    /** The whole notification: each chat message ("Rahul: …"), else the expanded text, else the inbox lines, else the short text. */
    private fun fullText(sbn: StatusBarNotification): List<String> {
        val ex = sbn.notification.extras
        ex.getParcelableArray(Notification.EXTRA_MESSAGES, Parcelable::class.java)?.let { arr ->
            val msgs = Notification.MessagingStyle.Message.getMessagesFromBundleArray(arr)
            if (msgs.isNotEmpty()) return msgs.map { m -> listOfNotNull(m.senderPerson?.name?.toString(), m.text?.toString()).joinToString(": ") }
        }
        ex.getCharSequence(Notification.EXTRA_BIG_TEXT)?.let { return listOf(it.toString()) }
        ex.getCharSequenceArray(Notification.EXTRA_TEXT_LINES)?.let { return it.map(CharSequence::toString) }
        return listOfNotNull(ex.getCharSequence(Notification.EXTRA_TEXT)?.toString())
    }

    private fun sectionOf(pkg: String) = when (pkg) {
        KITE -> Section.Money
        "in.amazon.mShop.android.shopping", "com.samsung.android.calendar", "com.google.android.calendar" -> Section.Updates
        else -> Section.Messages
    }

    /** Today's P&L read off Kite's pinned widget or his Kite screen; "updated" is when the figure last changed. */
    private fun kite(): Kite? {
        readers[KITE]?.let { Glance.todayPnl(texts(it)) }?.let { Seen.kite(ctx, it) }
        val text = prefs.getString("kiteText", null) ?: return null
        return Kite(text, prefs.getBoolean("kiteUp", true), time(prefs.getLong("kiteAt", 0)))
    }

    // ---- apps he's about to open (Usage access) ----

    private fun usageAccess() = ctx.getSystemService(AppOpsManager::class.java)
        .unsafeCheckOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS, ctx.applicationInfo.uid, ctx.packageName) == AppOpsManager.MODE_ALLOWED

    private fun nextApps(): List<NextApp> {
        if (!usageAccess()) return emptyList()
        val now = System.currentTimeMillis()
        val events = ctx.getSystemService(UsageStatsManager::class.java).queryEvents(now - 14 * 86_400_000L, now)
        val opens = ArrayList<Pair<String, Instant>>()
        val e = UsageEvents.Event()
        while (events.getNextEvent(e)) if (e.eventType == UsageEvents.Event.ACTIVITY_RESUMED) opens += e.packageName to Instant.ofEpochMilli(e.timeStamp)
        val home = pm.queryIntentActivities(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME), 0).map { it.activityInfo.packageName }
        val skip = home.toSet() + ctx.packageName + "com.android.systemui" + "com.android.settings"
        return Predict.apps(opens, ZonedDateTime.now(), skip).mapNotNull { pkg ->
            val launch = pm.getLaunchIntentForPackage(pkg)?.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) ?: return@mapNotNull null
            NextApp(label(pkg), icon(pkg)) { start(launch); done() }
        }
    }

    // ---- his actions ----

    fun clear() {
        prefs.edit().putLong("clearedAt", System.currentTimeMillis()).apply()
        BooNotifications.instance?.refreshFloater()
    }

    fun taskDone(t: TaskLine) {
        val left = prefs.getString("tasks", "").orEmpty().lines().filter { it.isNotBlank() && it != t.raw }
        prefs.edit().putString("tasks", left.joinToString("\n")).apply()
    }

    /** Opens the exact chat/order the notification points to. Android 14 needs us to vouch for the other app's screen start. */
    private fun send(pi: PendingIntent) {
        val opts = ActivityOptions.makeBasic().setPendingIntentBackgroundActivityStartMode(ActivityOptions.MODE_BACKGROUND_ACTIVITY_START_ALLOWED)
        runCatching { pi.send(ctx, 0, null, null, null, null, opts.toBundle()) }
        done()
    }

    fun hasWidget(pkg: String) = widgets.installedProviders.any { it.provider.packageName == pkg }

    // ---- helpers ----

    /** Visible texts of a widget in reading order (depth-first). */
    private fun texts(v: View): List<String> = when (v) {
        is TextView -> if (v.visibility == View.VISIBLE) listOf(v.text.toString()) else emptyList()
        is ViewGroup -> (0 until v.childCount).flatMap { texts(v.getChildAt(it)) }
        else -> emptyList()
    }

    private fun time(ms: Long) = Instant.ofEpochMilli(ms).atZone(ZoneId.systemDefault()).format(clock).lowercase()

    private fun label(pkg: String) = runCatching { pm.getApplicationLabel(pm.getApplicationInfo(pkg, 0)).toString() }.getOrDefault(pkg)

    private val icons = HashMap<String, ImageBitmap?>()
    private fun icon(pkg: String) = icons.getOrPut(pkg) {
        runCatching { pm.getApplicationIcon(pkg) }.getOrNull()?.toBitmap((32 * ctx.resources.displayMetrics.density).toInt())?.asImageBitmap()
    }

    companion object { const val KITE = Seen.KITE }
}

private fun Drawable.toBitmap(px: Int): Bitmap {
    val b = Bitmap.createBitmap(px, px, Bitmap.Config.ARGB_8888)
    setBounds(0, 0, px, px)
    draw(Canvas(b))
    return b
}
