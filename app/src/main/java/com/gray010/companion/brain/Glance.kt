package com.gray010.companion.brain

/** Decisions for the unlock catch-up. Pure, so they're unit tested. */
object Glance {

    enum class OnUnlock { Pop, Notify, Nothing }

    const val AWAY_MINUTES = 30L

    /**
     * His rule: pop up full screen only when something new arrived since he last looked
     * AND the phone was locked for [AWAY_MINUTES]+. Anything else waiting = a quiet notification.
     */
    fun onUnlock(lockedMinutes: Long, newSinceLastLook: Boolean, waiting: Int): OnUnlock = when {
        waiting == 0 -> OnUnlock.Nothing
        newSinceLastLook && lockedMinutes >= AWAY_MINUTES -> OnUnlock.Pop
        else -> OnUnlock.Notify
    }

    /** Boo's one-liner. [news] = app label to how many updates, biggest first. Chill with a little sass. */
    fun line(news: List<Pair<String, Int>>, tasks: Int): String {
        val total = news.sumOf { it.second }
        val taskBit = when (tasks) { 0 -> ""; 1 -> " Plus 1 task you forgot."; else -> " Plus $tasks tasks you forgot." }
        return when (news.size) {
            0 -> if (tasks == 0) "All quiet. Go touch grass." else "Nothing new. ${tasks.taskWord()} waiting though."
            1 -> "${news[0].first} has ${total.things()}.$taskBit"
            2 -> "${news[0].first} and ${news[1].first}: ${total.things()}.$taskBit"
            else -> "${news[0].first} and ${news.size - 1} others: ${total.things()}.$taskBit"
        }
    }

    private fun Int.things() = if (this == 1) "1 thing" else "$this things"
    private fun Int.taskWord() = if (this == 1) "1 task" else "$this tasks"
}
