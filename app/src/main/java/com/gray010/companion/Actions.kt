package com.gray010.companion

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.media.AudioManager
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.provider.AlarmClock
import android.provider.CalendarContract
import android.provider.ContactsContract
import android.provider.Settings
import android.view.KeyEvent
import com.gray010.companion.brain.Command
import com.gray010.companion.brain.Resolve
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter

enum class Mood { Chill, Happy, Sassy }

/** One choice on the confirm card. Nothing runs until he taps it. */
class Option(val label: String, val detail: String, val run: () -> String)

/** What Boo says back. [needs] = a runtime permission to ask for, then retry. [confirm] = show the confirm card. */
class Reply(
    val text: String,
    val mood: Mood = Mood.Chill,
    val needs: String? = null,
    val confirm: List<Option> = emptyList(),
)

/** Runs a [Command] from the brain on the phone. Everything is local; nothing goes out. */
class Actions(private val ctx: Context) {

    companion object {
        // shortcut: torch state is only known after the first callback, so the very first bare "torch" turns it on; fine for a toggle.
        @Volatile private var torchOn = false
        private var watchingTorch = false
    }

    init {
        if (!watchingTorch) {
            watchingTorch = true
            ctx.getSystemService(CameraManager::class.java).registerTorchCallback(object : CameraManager.TorchCallback() {
                override fun onTorchModeChanged(cameraId: String, enabled: Boolean) { torchOn = enabled }
            }, Handler(Looper.getMainLooper()))
        }
    }

    private val prefs = ctx.getSharedPreferences("boo", Context.MODE_PRIVATE)
    private val hhmm = DateTimeFormatter.ofPattern("h:mm a")

    fun run(c: Command?): Reply {
        if (c == null) return Reply("Not in my tiny brain yet. Big-brain upgrade comes later.")
        val p = c.params
        return try {
            when (c.action) {
                "refuse" -> Reply("Nope. Money, trades and passwords are your job. I can open the app though.", Mood.Sassy)
                "set_reminder" -> reminder(p.getValue("text"), p.getValue("time"))
                "set_timer" -> timer(p.getValue("duration"), p["label"])
                "set_alarm" -> alarm(p.getValue("time"))
                "open_app" -> openApp(p.getValue("app"))
                "call" -> call(p["contact"], p["number"])
                "send_message" -> message(p.getValue("contact"), p["app"] ?: "WhatsApp", p["text"])
                "open_or_chat" -> openOrChat(p.getValue("name"))
                "navigate" -> start(Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=" + Uri.encode(p.getValue("place")))), "Maps is on it.")
                "read_agenda" -> agenda(p.getValue("day"))
                "add_task" -> addTask(p.getValue("text"))
                "flashlight" -> torch(p.getValue("state").let { if (it == "toggle") !torchOn else it == "on" })
                "volume" -> volume(p.getValue("stream"), p.getValue("level"))
                "do_not_disturb" -> dnd(p.getValue("state").let { if (it == "toggle") dndOff() else it == "on" }, p["until"])
                "brightness" -> brightness(p.getValue("level") == "up")
                "open_setting" -> setting(p.getValue("setting"))
                "play_media" -> media(p.getValue("command"))
                "show_glance" -> start(Intent(ctx, GlanceActivity::class.java).putExtra("tab", p["section"]), "Here's what you missed.")
                else -> Reply("I know that one, but my paws can't do it yet.")
            }
        } catch (e: SecurityException) {
            Reply("Android said no to that one. Check my permissions?", Mood.Sassy)
        }
    }

    // --- reminders (our own exact alarm + notification) ---

    private fun reminder(text: String, time: String): Reply {
        val at = Resolve.triggerAt(time, ZonedDateTime.now()) ?: return Reply("Couldn't work out when. Try \"at 5\" or \"in 20 min\".")
        if (!granted(Manifest.permission.POST_NOTIFICATIONS)) return Reply("I need to send you notifications for that.", needs = Manifest.permission.POST_NOTIFICATIONS)
        val am = ctx.getSystemService(AlarmManager::class.java)
        if (!am.canScheduleExactAlarms()) {
            start(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, Uri.parse("package:" + ctx.packageName)), "")
            return Reply("Flip on \"Alarms & reminders\" for me, then ask again. Otherwise I'd be late.")
        }
        val id = (System.currentTimeMillis() % Int.MAX_VALUE).toInt()
        am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at.toInstant().toEpochMilli(), Alarms.reminder(ctx, id, text))
        saveTask("$text\t${at.toInstant().toEpochMilli()}\t$id") // shows under Tasks with its time until he ticks it
        return Reply("Got it. ${at.format(hhmm)}: $text.", Mood.Happy)
    }

    // --- clock app intents ---

    private fun timer(duration: String, label: String?): Reply {
        val secs = Resolve.seconds(duration) ?: return Reply("How long though?")
        val i = Intent(AlarmClock.ACTION_SET_TIMER).putExtra(AlarmClock.EXTRA_LENGTH, secs).putExtra(AlarmClock.EXTRA_SKIP_UI, true)
        label?.let { i.putExtra(AlarmClock.EXTRA_MESSAGE, it) }
        return start(i, "Timer: $duration${label?.let { " for $it" } ?: ""}. Go.")
    }

    private fun alarm(time: String): Reply {
        val (h, m) = time.split(":").map { it.toInt() }
        val i = Intent(AlarmClock.ACTION_SET_ALARM).putExtra(AlarmClock.EXTRA_HOUR, h).putExtra(AlarmClock.EXTRA_MINUTES, m).putExtra(AlarmClock.EXTRA_SKIP_UI, true)
        return start(i, "Alarm set for $time. Don't snooze it 4 times.")
    }

    // --- apps, calls, calendar, tasks ---

    private fun openApp(name: String): Reply {
        val launchers = ctx.packageManager.queryIntentActivities(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER), 0)
        val byLabel = launchers.associateBy { it.loadLabel(ctx.packageManager).toString() }
        val label = Resolve.bestMatch(name, byLabel.keys) ?: return Reply("Which app? I found none or too many called \"$name\".")
        val pkg = byLabel.getValue(label).activityInfo.packageName
        return start(ctx.packageManager.getLaunchIntentForPackage(pkg) ?: return Reply("$label won't open."), "Opening $label.")
    }

    private fun call(contact: String?, number: String?): Reply {
        if (!granted(Manifest.permission.CALL_PHONE)) return Reply("I need phone access to call.", needs = Manifest.permission.CALL_PHONE)
        if (number != null) return Reply("Call this number?", confirm = listOf(Option("Call", number) { dial(number) }))
        if (!granted(Manifest.permission.READ_CONTACTS)) return Reply("I need to see contacts to find them.", needs = Manifest.permission.READ_CONTACTS)
        val unique = contacts(contact.orEmpty())
        if (unique.isEmpty()) return Reply("No \"$contact\" in your contacts.")
        return Reply("Call who?".takeIf { unique.size > 1 } ?: "Call them?", confirm = unique.map { (n, num) -> Option("Call $n", num) { dial(num) } })
    }

    /** Opens their chat with [text] filled in; he presses send himself. */
    private fun message(contact: String, app: String, text: String?): Reply {
        if (!granted(Manifest.permission.READ_CONTACTS)) return Reply("I need to see contacts to find them.", needs = Manifest.permission.READ_CONTACTS)
        val unique = contacts(contact)
        if (unique.isEmpty()) return Reply("No \"$contact\" in your contacts.")
        val what = text?.let { "\"$it\"" } ?: "chat"
        return Reply("$app who?".takeIf { unique.size > 1 } ?: "$app $what?", confirm = unique.map { (n, num) -> Option("$app $n", text ?: num) { chat(num, app, text) } })
    }

    private fun chat(number: String, app: String, text: String?): String {
        val digits = number.filter(Char::isDigit).let { if (it.length == 10) "91$it" else it } // bare Indian mobile -> add country code
        val i = if (app == "SMS") Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:" + Uri.encode(number))).putExtra("sms_body", text.orEmpty())
        // whatsapp:// scheme: only WhatsApp handles it, so nothing falls through to a browser.
        else Intent(Intent.ACTION_VIEW, Uri.parse("whatsapp://send?phone=$digits" + (text?.let { "&text=" + Uri.encode(it) } ?: "")))
        return start(i, "Opened. Your thumb sends it.").text
    }

    /** "kite" -> open Kite; no such app -> their WhatsApp chat (his pick for a bare name). */
    private fun openOrChat(name: String): Reply {
        val launchers = ctx.packageManager.queryIntentActivities(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER), 0)
        if (Resolve.bestMatch(name, launchers.map { it.loadLabel(ctx.packageManager).toString() }) != null) return openApp(name)
        if (!granted(Manifest.permission.READ_CONTACTS)) return Reply("I need to see contacts to find them.", needs = Manifest.permission.READ_CONTACTS)
        if (contacts(name).isNotEmpty()) return message(name, "WhatsApp", null)
        return run(null)
    }

    private fun contacts(name: String): List<Pair<String, String>> {
        val matches = mutableListOf<Pair<String, String>>()
        ctx.contentResolver.query(
            ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
            arrayOf(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME, ContactsContract.CommonDataKinds.Phone.NUMBER),
            "${ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME} LIKE ?", arrayOf("%$name%"), null,
        )?.use { cur -> while (cur.moveToNext() && matches.size < 6) matches += cur.getString(0) to cur.getString(1) }
        return matches.distinctBy { it.second.filter(Char::isDigit).takeLast(10) }
    }

    private fun dial(number: String): String {
        ctx.startActivity(Intent(Intent.ACTION_CALL, Uri.parse("tel:" + Uri.encode(number))).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        return "Calling."
    }

    private fun agenda(day: String): Reply {
        if (!granted(Manifest.permission.READ_CALENDAR)) return Reply("Let me peek at your calendar first.", needs = Manifest.permission.READ_CALENDAR)
        val zone = ZoneId.systemDefault()
        val date = LocalDate.now(zone).plusDays(if (day == "tomorrow") 1 else 0)
        val from = date.atStartOfDay(zone).toInstant().toEpochMilli()
        val to = date.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli()
        val events = mutableListOf<String>()
        CalendarContract.Instances.query(ctx.contentResolver, arrayOf(CalendarContract.Instances.TITLE, CalendarContract.Instances.BEGIN, CalendarContract.Instances.ALL_DAY), from, to)
            ?.use { cur ->
                while (cur.moveToNext()) {
                    val time = if (cur.getInt(2) == 1) "all day" else Instant.ofEpochMilli(cur.getLong(1)).atZone(zone).format(hhmm)
                    events += "$time ${cur.getString(0)}"
                }
            }
        if (events.isEmpty()) return Reply("Nothing $day. Suspiciously free.", Mood.Sassy)
        return Reply(events.sorted().joinToString("\n"))
    }

    private fun addTask(text: String): Reply {
        saveTask(text)
        return Reply("Noted. I'll nag you about \"$text\" later.", Mood.Happy)
    }

    private fun saveTask(line: String) {
        val tasks = prefs.getString("tasks", "").orEmpty().lines().filter { it.isNotBlank() } + line
        prefs.edit().putString("tasks", tasks.joinToString("\n")).apply()
    }

    // --- phone controls ---

    private fun dndOff() = ctx.getSystemService(NotificationManager::class.java).currentInterruptionFilter == NotificationManager.INTERRUPTION_FILTER_ALL

    private fun torch(on: Boolean): Reply {
        val cm = ctx.getSystemService(CameraManager::class.java)
        val id = cm.cameraIdList.firstOrNull { cm.getCameraCharacteristics(it).get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true }
            ?: return Reply("No flashlight found. Weird.")
        cm.setTorchMode(id, on)
        return Reply(if (on) "Lights on." else "Lights off.")
    }

    private fun volume(stream: String, level: String): Reply {
        val audio = ctx.getSystemService(AudioManager::class.java)
        if (level == "mute") {
            if (!ctx.getSystemService(NotificationManager::class.java).isNotificationPolicyAccessGranted) return policyAccess()
            audio.ringerMode = AudioManager.RINGER_MODE_SILENT
            return Reply("Shh. Silent.")
        }
        val dir = if (level == "up") AudioManager.ADJUST_RAISE else AudioManager.ADJUST_LOWER
        audio.adjustStreamVolume(if (stream == "ring") AudioManager.STREAM_RING else AudioManager.STREAM_MUSIC, dir, AudioManager.FLAG_SHOW_UI)
        return Reply(if (level == "up") "Louder." else "Quieter.")
    }

    private fun dnd(on: Boolean, until: String?): Reply {
        val nm = ctx.getSystemService(NotificationManager::class.java)
        if (!nm.isNotificationPolicyAccessGranted) return policyAccess()
        nm.setInterruptionFilter(if (on) NotificationManager.INTERRUPTION_FILTER_PRIORITY else NotificationManager.INTERRUPTION_FILTER_ALL)
        if (!on) return Reply("DND off. The world can reach you again.")
        val end = until?.let { Resolve.triggerAt(it, ZonedDateTime.now()) } ?: return Reply("DND on.")
        val am = ctx.getSystemService(AlarmManager::class.java)
        if (am.canScheduleExactAlarms()) am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, end.toInstant().toEpochMilli(), Alarms.dndOff(ctx))
        else am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, end.toInstant().toEpochMilli(), Alarms.dndOff(ctx))
        return Reply("DND on till ${end.format(hhmm)}.")
    }

    private fun brightness(up: Boolean): Reply {
        if (!Settings.System.canWrite(ctx)) {
            start(Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS, Uri.parse("package:" + ctx.packageName)), "")
            return Reply("Let me \"Modify system settings\", then ask again.")
        }
        val cr = ctx.contentResolver
        Settings.System.putInt(cr, Settings.System.SCREEN_BRIGHTNESS_MODE, Settings.System.SCREEN_BRIGHTNESS_MODE_MANUAL)
        val now = Settings.System.getInt(cr, Settings.System.SCREEN_BRIGHTNESS, 128)
        Settings.System.putInt(cr, Settings.System.SCREEN_BRIGHTNESS, (now + if (up) 50 else -50).coerceIn(5, 255))
        return Reply(if (up) "Brighter." else "Dimmer. Easy on the eyes.")
    }

    private fun setting(which: String): Reply {
        val action = when (which) {
            "wifi" -> Settings.Panel.ACTION_WIFI
            "nfc" -> Settings.Panel.ACTION_NFC
            "mobile data" -> Settings.Panel.ACTION_INTERNET_CONNECTIVITY
            "bluetooth" -> Settings.ACTION_BLUETOOTH_SETTINGS
            "airplane mode", "airplane" -> Settings.ACTION_AIRPLANE_MODE_SETTINGS
            "location" -> Settings.ACTION_LOCATION_SOURCE_SETTINGS
            "battery" -> Intent.ACTION_POWER_USAGE_SUMMARY
            else -> Settings.ACTION_SETTINGS
        }
        // Android 14 won't let apps flip these themselves, so he taps the toggle.
        return start(Intent(action), "Here's $which. Your paw, not mine.")
    }

    private fun media(command: String): Reply {
        val key = when (command) { "next" -> KeyEvent.KEYCODE_MEDIA_NEXT; "pause" -> KeyEvent.KEYCODE_MEDIA_PAUSE; else -> KeyEvent.KEYCODE_MEDIA_PLAY }
        val audio = ctx.getSystemService(AudioManager::class.java)
        audio.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, key))
        audio.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_UP, key))
        return Reply(when (command) { "next" -> "Skipped."; "pause" -> "Paused."; else -> "Playing." })
    }

    // --- helpers ---

    private fun policyAccess(): Reply {
        start(Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS), "")
        return Reply("Give me Do Not Disturb access, then ask again.")
    }

    private fun granted(permission: String) = ctx.checkSelfPermission(permission) == PackageManager.PERMISSION_GRANTED

    private fun start(i: Intent, ok: String): Reply = try {
        ctx.startActivity(i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        Reply(ok, Mood.Happy)
    } catch (e: ActivityNotFoundException) {
        Reply("No app on this phone can do that.")
    }
}
