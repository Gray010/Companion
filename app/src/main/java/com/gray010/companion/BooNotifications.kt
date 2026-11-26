package com.gray010.companion

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.provider.Settings
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.gray010.companion.brain.Glance

/**
 * Reads notifications passively (nothing is stored or sent anywhere) and watches unlocks.
 * The system keeps this service bound once he grants notification access, so the unlock receiver
 * lives here: no extra background service, no polling.
 */
class BooNotifications : NotificationListenerService() {

    private val prefs by lazy { getSharedPreferences("boo", Context.MODE_PRIVATE) }

    private val screen = object : BroadcastReceiver() {
        override fun onReceive(ctx: Context, intent: Intent) {
            when (intent.action) {
                Intent.ACTION_SCREEN_OFF -> prefs.edit().putLong("lockedAt", System.currentTimeMillis()).apply()
                Intent.ACTION_USER_PRESENT -> onUnlock()
            }
        }
    }

    override fun onListenerConnected() {
        instance = this
        registerReceiver(screen, IntentFilter().apply { addAction(Intent.ACTION_SCREEN_OFF); addAction(Intent.ACTION_USER_PRESENT) })
    }

    override fun onListenerDisconnected() {
        instance = null
        runCatching { unregisterReceiver(screen) }
    }

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        if (counts(sbn)) prefs.edit().putLong("lastNewAt", sbn.postTime).apply()
    }

    /** Notifications from the apps he cares about, still waiting (not dismissed). */
    fun updates(): List<StatusBarNotification> = runCatching { activeNotifications.filter(::counts) }.getOrDefault(emptyList())

    private fun counts(sbn: StatusBarNotification) =
        sbn.packageName != packageName &&
            sbn.packageName in WATCHED &&
            !sbn.isOngoing &&
            sbn.notification.flags and Notification.FLAG_GROUP_SUMMARY == 0

    private fun onUnlock() {
        val now = System.currentTimeMillis()
        val lockedMin = (now - prefs.getLong("lockedAt", now)) / 60_000
        val newSinceLook = prefs.getLong("lastNewAt", 0) > prefs.getLong("lastLookAt", 0)
        val waiting = updates()
        when (Glance.onUnlock(lockedMin, newSinceLook, waiting.size)) {
            Glance.OnUnlock.Pop ->
                // Android 14 only lets a background app open a screen if it may draw over other apps (6d asks for that).
                if (Settings.canDrawOverlays(this)) startActivity(Intent(this, GlanceActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                else quietNote(waiting)
            Glance.OnUnlock.Notify -> quietNote(waiting)
            Glance.OnUnlock.Nothing -> getSystemService(NotificationManager::class.java).cancel(NOTE_ID)
        }
    }

    private fun quietNote(waiting: List<StatusBarNotification>) {
        val nm = getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(NotificationChannel(CHANNEL, "Catch-up", NotificationManager.IMPORTANCE_LOW))
        val apps = waiting.map { it.packageName }.distinct().size
        val name = prefs.getString("name", "Boo")
        val n = Notification.Builder(this, CHANNEL)
            .setSmallIcon(android.R.drawable.ic_menu_view)
            .setContentTitle("$name: ${waiting.size} ${if (waiting.size == 1) "thing" else "things"}")
            .setContentText(if (apps == 1) "From 1 app. Tap to catch up." else "From $apps apps. Tap to catch up.")
            .setContentIntent(PendingIntent.getActivity(this, 0, Intent(this, GlanceActivity::class.java), PendingIntent.FLAG_IMMUTABLE))
            .setAutoCancel(true)
            .setOnlyAlertOnce(true)
            .build()
        nm.notify(NOTE_ID, n)
    }

    companion object {
        @Volatile var instance: BooNotifications? = null
        const val NOTE_ID = 7
        private const val CHANNEL = "glance"

        // shortcut: fixed list of apps that count, make it editable in settings once he asks for other apps.
        val WATCHED = setOf(
            "com.whatsapp", "com.whatsapp.w4b", "org.telegram.messenger",
            "com.zerodha.kite3", "in.amazon.mShop.android.shopping",
            "com.google.android.gm", "com.samsung.android.messaging", "com.google.android.apps.messaging",
            "com.samsung.android.dialer", "com.google.android.dialer", "com.android.server.telecom",
            "com.samsung.android.calendar", "com.google.android.calendar",
        )
    }
}
