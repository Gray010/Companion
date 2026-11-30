package com.gray010.companion.brain

/** Decisions for the camera HUD's top rows. Pure, so they're unit tested. */
object Status {

    /**
     * Warnings show only when something's off; nothing at all when the phone is fine.
     * shortcut: fixed thresholds (battery 15%, 43°C, storage under 5% or 3 GB), let the brain learn his own later.
     */
    fun warnings(battery: Int, charging: Boolean, tempC: Float, freeBytes: Long, totalBytes: Long): List<String> {
        val out = mutableListOf<String>()
        if (battery in 0..15 && !charging) out += "Battery $battery%. Charge soon, or I'll go quiet."
        if (tempC >= 43f) out += "Phone's hot (${tempC.toInt()}°C). Give it a break."
        val gb = freeBytes / 1e9
        if (totalBytes > 0 && (freeBytes * 100 / totalBytes < 5 || gb < 3)) out += "Storage almost full (${"%.1f".format(gb)} GB left)."
        return out
    }

    /** Where an order is, from its notification's words. Null = not an order update (deals, ads). */
    enum class Step(val label: String) { Ordered("Ordered"), Shipped("Shipped"), Out("Out for delivery"), Delivered("Delivered") }

    // Idea from LiveBridge (GPL-3.0; idea only, no code copied): a small word list per status, checked latest step first.
    private val words = listOf(
        Step.Delivered to listOf("delivered", "was handed", "has been dropped"),
        Step.Out to listOf("out for delivery", "arriving today", "arriving in", "delivery today", "will be delivered today"),
        Step.Shipped to listOf("shipped", "dispatched", "on the way", "on its way", "in transit", "arriving tomorrow", "arriving on", "arriving monday", "arriving tuesday", "arriving wednesday", "arriving thursday", "arriving friday", "arriving saturday", "arriving sunday"),
        Step.Ordered to listOf("order placed", "ordered", "order confirmed", "order is confirmed", "thanks for your order", "thank you for your order"),
    )

    fun orderStep(text: String): Step? {
        val t = text.lowercase()
        if ("not delivered" in t || "undelivered" in t) return Step.Shipped // a failed attempt is still on its way
        return words.firstOrNull { (_, ws) -> ws.any { it in t } }?.first
    }

    /** "in 48 min", "in 4 hr", "now", "12 min ago". */
    fun inWords(atMs: Long, nowMs: Long): String {
        val min = (atMs - nowMs) / 60_000L
        return when {
            min in -1..1 -> "now"
            min > 0 && min < 60 -> "in $min min"
            min >= 60 -> "in ${(min + 30) / 60} hr"
            min > -60 -> "${-min} min ago"
            else -> "${(-min + 30) / 60} hr ago"
        }
    }

    /** Snoozing pushes it 10 min past whichever is later, now or when it was due. */
    fun snoozed(dueMs: Long, nowMs: Long) = maxOf(dueMs, nowMs) + 10 * 60_000L
}
