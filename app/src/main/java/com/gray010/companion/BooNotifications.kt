package com.gray010.companion

import android.app.Notification
import android.content.Context
import android.content.res.Configuration
import android.hardware.display.DisplayManager
import android.provider.Settings
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.view.Display
import android.view.WindowManager

/**
 * Reads notifications passively (nothing is stored or sent anywhere) and hosts Boo's floater.
 * The system keeps this service bound once he grants notification access, so the floater lives here:
 * no extra foreground service, no persistent notification, no polling. Work happens only when a notification changes.
 */
class BooNotifications : NotificationListenerService() {

    private val prefs by lazy { getSharedPreferences("boo", Context.MODE_PRIVATE) }
    private var floater: Floater? = null
    private var hud: Hud? = null

    override fun onListenerConnected() {
        instance = this
        refreshFloater()
    }

    override fun onListenerDisconnected() {
        instance = null
        hud?.remove(); hud = null
        floater?.hide()
        floater = null
    }

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        if (!counts(sbn)) return
        floater?.count = waiting()
        // The island peeks with the sender; short summaries come from the model later (training round 2).
        val who = sbn.notification.extras.getCharSequence(Notification.EXTRA_TITLE)?.toString()
            ?: runCatching { packageManager.getApplicationLabel(packageManager.getApplicationInfo(sbn.packageName, 0)).toString() }.getOrDefault("")
        if (who.isNotBlank()) floater?.say(who)
    }
    override fun onNotificationRemoved(sbn: StatusBarNotification) { if (counts(sbn)) floater?.count = waiting() }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        floater?.redock()
    }

    /** Shows or hides the floater to match the "Appear on top" permission, and updates its badge. */
    fun refreshFloater() {
        if (!Settings.canDrawOverlays(this)) { hud?.remove(); hud = null; floater?.hide(); floater = null; return }
        val f = floater ?: run {
            // An overlay needs a window context; a plain service context isn't a visual one.
            val display = getSystemService(DisplayManager::class.java).getDisplay(Display.DEFAULT_DISPLAY)
            val wc = createWindowContext(display, WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY, null)
            val h = Hud(wc).also { hud = it }
            Floater(wc, h::toggle).also { floater = it; it.show() }
        }
        f.count = waiting()
    }

    /** Notifications from the apps he cares about, still waiting (not dismissed). */
    fun updates(): List<StatusBarNotification> = runCatching { activeNotifications.filter(::counts) }.getOrDefault(emptyList())

    /** The badge: messages since he last tapped Clear. */
    private fun waiting(): Int {
        val cleared = prefs.getLong("clearedAt", 0)
        return updates().filter { it.postTime > cleared }.sumOf(::messages)
    }

    private fun counts(sbn: StatusBarNotification) =
        sbn.packageName != packageName &&
            sbn.packageName in WATCHED &&
            !sbn.isOngoing &&
            sbn.notification.flags and Notification.FLAG_GROUP_SUMMARY == 0

    companion object {
        @Volatile var instance: BooNotifications? = null

        // shortcut: fixed list of apps that count, make it editable once the brain learns what he opens (step 7).
        val WATCHED = setOf(
            "com.whatsapp", "com.whatsapp.w4b", "org.telegram.messenger",
            "com.zerodha.kite3", "in.amazon.mShop.android.shopping",
            "com.google.android.gm", "com.samsung.android.messaging", "com.google.android.apps.messaging",
            "com.samsung.android.dialer", "com.google.android.dialer", "com.android.server.telecom",
            "com.samsung.android.calendar", "com.google.android.calendar",
        )

        /** Chat apps bundle a conversation's unread messages into one notification; count each message. */
        fun messages(sbn: StatusBarNotification): Int =
            sbn.notification.extras.getParcelableArray(Notification.EXTRA_MESSAGES, android.os.Parcelable::class.java)?.size?.takeIf { it > 0 } ?: 1
    }
}
