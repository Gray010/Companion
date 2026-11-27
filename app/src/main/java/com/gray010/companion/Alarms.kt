package com.gray010.companion

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/** Fires our scheduled things: reminder notifications and "DND off". Only wakes when an alarm is due. */
class Alarms : BroadcastReceiver() {

    override fun onReceive(ctx: Context, intent: Intent) {
        val nm = ctx.getSystemService(NotificationManager::class.java)
        when (intent.action) {
            DND_OFF -> if (nm.isNotificationPolicyAccessGranted) nm.setInterruptionFilter(NotificationManager.INTERRUPTION_FILTER_ALL)
            REMIND -> {
                nm.createNotificationChannel(NotificationChannel(CHANNEL, "Reminders", NotificationManager.IMPORTANCE_HIGH))
                val open = PendingIntent.getActivity(ctx, 0, Intent(ctx, GlanceActivity::class.java).putExtra("tab", "tasks"), PendingIntent.FLAG_IMMUTABLE)
                val n = Notification.Builder(ctx, CHANNEL)
                    .setSmallIcon(android.R.drawable.ic_popup_reminder)
                    .setContentTitle(ctx.getSharedPreferences("boo", Context.MODE_PRIVATE).getString("name", "Boo"))
                    .setContentText(intent.getStringExtra("text"))
                    .setContentIntent(open)
                    .setAutoCancel(true)
                    .build()
                nm.notify(intent.getIntExtra("id", 0), n)
            }
        }
    }

    companion object {
        private const val CHANNEL = "reminders"
        private const val REMIND = "com.gray010.companion.REMIND"
        private const val DND_OFF = "com.gray010.companion.DND_OFF"

        fun reminder(ctx: Context, id: Int, text: String): PendingIntent = PendingIntent.getBroadcast(
            ctx, id,
            Intent(ctx, Alarms::class.java).setAction(REMIND).putExtra("id", id).putExtra("text", text),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )

        fun dndOff(ctx: Context): PendingIntent = PendingIntent.getBroadcast(
            ctx, 0, Intent(ctx, Alarms::class.java).setAction(DND_OFF),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
    }
}
