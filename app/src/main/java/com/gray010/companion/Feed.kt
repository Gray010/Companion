package com.gray010.companion

import android.Manifest
import android.app.ActivityOptions
import android.app.AlarmManager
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
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.Drawable
import android.net.Uri
import android.os.BatteryManager
import android.os.Environment
import android.os.Parcelable
import android.os.StatFs
import android.provider.CalendarContract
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
import com.gray010.companion.brain.Status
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
        val floater = prefs.getBoolean("floater", false)
        val setup = permissions(ctx, start).filter { (row, on) -> !on && (floater || row.title != OVERLAY) }.map { it.first }
        val eyes = BooEyes.on(ctx)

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

    private fun nextApps(): List<NextApp> {
        if (!usageAccess(ctx)) return emptyList()
        val now = System.currentTimeMillis()
        val events = ctx.getSystemService(UsageStatsManager::class.java).queryEvents(now - 14 * 86_400_000L, now)
        val opens = ArrayList<Pair<String, Instant>>()
        val e = UsageEvents.Event()
        while (events.getNextEvent(e)) if (e.eventType == UsageEvents.Event.ACTIVITY_RESUMED) opens += e.packageName to Instant.ofEpochMilli(e.timeStamp)
        val home = pm.queryIntentActivities(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME), 0).map { it.activityInfo.packageName }
        val skip = home.toSet() + ctx.packageName + "com.android.systemui" + "com.android.settings"
        return Predict.apps(opens, ZonedDateTime.now(), skip, top = 5).mapNotNull { pkg ->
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

    /** Opens an app's own start screen (the HUD's Kite card). */
    fun openApp(pkg: String) { pm.getLaunchIntentForPackage(pkg)?.let { start(it.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)); done() } }

    // ---- the camera HUD's extra rows ----

    /** Only what's off right now: low battery, a hot phone, storage nearly full. Read once per open. */
    fun warnings(): List<String> {
        val bm = ctx.getSystemService(BatteryManager::class.java)
        val sticky = ctx.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED), Context.RECEIVER_NOT_EXPORTED) // sticky read, nothing stays registered
        val temp = (sticky?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) ?: 0) / 10f
        val disk = runCatching { StatFs(Environment.getDataDirectory().path) }.getOrNull()
        return Status.warnings(bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY), bm.isCharging, temp, disk?.availableBytes ?: 0, disk?.totalBytes ?: 0)
    }

    /** Amazon orders still in the shade, with where each one is (deals and ads drop out). */
    fun orders(): List<Order> = BooNotifications.instance?.updates().orEmpty()
        .filter { it.packageName == AMAZON && it.key !in gone }
        .sortedByDescending { it.postTime }
        .mapNotNull { sbn ->
            val ex = sbn.notification.extras
            val title = ex.getCharSequence(Notification.EXTRA_TITLE)?.toString().orEmpty()
            val text = (ex.getCharSequence(Notification.EXTRA_BIG_TEXT) ?: ex.getCharSequence(Notification.EXTRA_TEXT))?.toString().orEmpty()
            val step = Status.orderStep("$title $text") ?: return@mapNotNull null
            Order(text.ifBlank { title }, step, time(sbn.postTime), icon(AMAZON), sbn.notification.contentIntent?.let { pi -> { send(pi) } })
        }

    /** The next reminder (overdue in the last 6 h counts) or calendar event in the next 12 h; null = nothing, so the card vanishes. */
    fun comingUp(): Coming? {
        val now = System.currentTimeMillis()
        val tasks = prefs.getString("tasks", "").orEmpty().lines().filter { it.isNotBlank() }.mapNotNull { raw ->
            val (text, due) = Glance.task(raw)
            due?.takeIf { it in now - 6 * 3_600_000L..now + 12 * 3_600_000L }?.let { d ->
                Coming(text, time(d), "Reminder · " + Status.inWords(d, now), d, { snoozeTask(raw) }, { finishTask(raw) })
            }
        }
        return (tasks + events(now)).minByOrNull { it.at }
    }

    private fun events(now: Long): List<Coming> {
        if (ctx.checkSelfPermission(Manifest.permission.READ_CALENDAR) != PackageManager.PERMISSION_GRANTED) return emptyList()
        val out = mutableListOf<Coming>()
        val cols = arrayOf(CalendarContract.Instances.EVENT_ID, CalendarContract.Instances.TITLE, CalendarContract.Instances.BEGIN, CalendarContract.Instances.END, CalendarContract.Instances.ALL_DAY)
        runCatching {
            CalendarContract.Instances.query(ctx.contentResolver, cols, now, now + 12 * 3_600_000L)?.use { c ->
                while (c.moveToNext()) {
                    val begin = c.getLong(2)
                    val key = "hideEvent:${c.getLong(0)}:$begin"
                    if (c.getInt(4) == 1 || begin < now || prefs.getLong(key, 0) > now) continue
                    val end = c.getLong(3)
                    out += Coming(c.getString(1) ?: "Event", time(begin), "Calendar · " + Status.inWords(begin, now), begin,
                        { prefs.edit().putLong(key, now + 10 * 60_000L).apply() }, { prefs.edit().putLong(key, end).apply() })
                }
            }
        }
        return out
    }

    private fun snoozeTask(raw: String) {
        val (text, due) = Glance.task(raw)
        val at = Status.snoozed(due ?: return, System.currentTimeMillis())
        // shortcut: reminders saved before alarm ids were stored can't have their first alarm cancelled, so a snooze before it's due may ring twice.
        val id = Glance.taskId(raw) ?: (at % Int.MAX_VALUE).toInt()
        val am = ctx.getSystemService(AlarmManager::class.java)
        am.cancel(Alarms.reminder(ctx, id, text))
        if (am.canScheduleExactAlarms()) am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, Alarms.reminder(ctx, id, text))
        replaceTask(raw, "$text\t$at\t$id")
    }

    private fun finishTask(raw: String) {
        Glance.taskId(raw)?.let { ctx.getSystemService(AlarmManager::class.java).cancel(Alarms.reminder(ctx, it, Glance.task(raw).first)) }
        replaceTask(raw, null)
    }

    private fun replaceTask(raw: String, with: String?) {
        val lines = prefs.getString("tasks", "").orEmpty().lines().filter { it.isNotBlank() }.mapNotNull { if (it == raw) with else it }
        prefs.edit().putString("tasks", lines.joinToString("\n")).apply()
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
        runCatching { pm.getApplicationIcon(pkg) }.getOrNull()?.toBitmap((56 * ctx.resources.displayMetrics.density).toInt())?.asImageBitmap() // big enough for the HUD's full-size app icons
    }

    companion object {
        const val KITE = Seen.KITE
        const val AMAZON = "in.amazon.mShop.android.shopping"
        private const val OVERLAY = "Let me float on your screen"

        /** Every permission Boo uses, with whether it's granted. Settings lists them all; the catch-up shows the missing ones. */
        fun permissions(ctx: Context, start: (Intent) -> Boolean): List<Pair<Setup, Boolean>> {
            val me = ComponentName(ctx, BooNotifications::class.java)
            val pkg = Uri.parse("package:${ctx.packageName}")
            return listOf(
                Setup("Let me read notifications", "WhatsApp, Kite, Amazon and co. Nothing leaves the phone. Blocked? App info › ⋮ › Allow restricted settings.", false) {
                    start(Intent(Settings.ACTION_NOTIFICATION_LISTENER_DETAIL_SETTINGS).putExtra(Settings.EXTRA_NOTIFICATION_LISTENER_COMPONENT_NAME, me.flattenToString()))
                } to ctx.getSystemService(NotificationManager::class.java).isNotificationListenerAccessGranted(me),
                Setup(OVERLAY, "For the floater on the screen edge.", true) {
                    start(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, pkg))
                } to Settings.canDrawOverlays(ctx),
                Setup("Let me read your screen", "So I know what you're up to. Banking apps start off, passwords never. Blocked? App info › ⋮ › Allow restricted settings.", true) {
                    start(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) // the per-service page isn't public API; he taps Installed apps › Companion
                } to BooEyes.on(ctx),
                Setup("Let me see which apps you open", "So I can line up the next one. Stays on the phone.", true) {
                    if (!start(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS, pkg))) start(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))
                } to usageAccess(ctx),
            )
        }

        private fun usageAccess(ctx: Context) = ctx.getSystemService(AppOpsManager::class.java)
            .unsafeCheckOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS, ctx.applicationInfo.uid, ctx.packageName) == AppOpsManager.MODE_ALLOWED
    }
}

private fun Drawable.toBitmap(px: Int): Bitmap {
    val b = Bitmap.createBitmap(px, px, Bitmap.Config.ARGB_8888)
    setBounds(0, 0, px, px)
    draw(Canvas(b))
    return b
}
