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

    /** A money figure read off a widget, e.g. "+₹1,240.50". [up] = gain. */
    data class Money(val text: String, val up: Boolean)

    private val amount = Regex("""^([+\-−])?\s?(₹|rs\.?|inr)?\s?([+\-−])?\s?\d[\d,]*(\.\d+)?$""", RegexOption.IGNORE_CASE)

    /**
     * Today's P&L from a widget's visible texts (in reading order). Prefers the figure right after a
     * "today"/"day's" label; else the first signed figure. Null if nothing looks like money.
     */
    fun todayPnl(texts: List<String>): Money? {
        val clean = texts.map { it.trim().replace(' ', ' ') }.filter { it.isNotEmpty() }
        fun money(s: String): Money? {
            if (!amount.matches(s)) return null
            val neg = s.contains('-') || s.contains('−')
            return Money(s.replace('−', '-'), up = !neg)
        }
        clean.forEachIndexed { i, s ->
            if (Regex("""today|day'?s""", RegexOption.IGNORE_CASE).containsMatchIn(s)) {
                clean.drop(i + 1).take(3).firstNotNullOfOrNull(::money)?.let { return it }
            }
        }
        return clean.firstNotNullOfOrNull { s -> money(s)?.takeIf { s.startsWith("+") || s.startsWith("-") || s.startsWith("−") } }
    }

    /**
     * Boo's one-liner. [news] = app label to how many updates, biggest first; [since] like "2:10 pm" (null = first look).
     * Chill with a little sass.
     */
    fun line(news: List<Pair<String, Int>>, tasks: Int, pnl: Money? = null, since: String? = null): String {
        val total = news.sumOf { it.second }
        val lead = since?.let { "Since $it: " } ?: ""
        val body = when (news.size) {
            0 -> if (tasks == 0) "all quiet. Go touch grass." else "nothing new. ${tasks.taskWord()} waiting though."
            1 -> "${news[0].first} has ${total.things()}."
            2 -> "${news[0].first} and ${news[1].first}, ${total.things()}."
            else -> "${news[0].first} and ${news.size - 1} others, ${total.things()}."
        }
        val taskBit = if (news.isNotEmpty() && tasks > 0) " Plus ${tasks.taskWord()} you forgot." else ""
        val money = when {
            pnl == null -> ""
            pnl.up -> " Kite's green."
            else -> " Kite's red. Don't look."
        }
        val sentence = lead + body + taskBit + money
        return sentence.replaceFirstChar { it.uppercase() }
    }

    private fun Int.things() = if (this == 1) "1 thing" else "$this things"
    private fun Int.taskWord() = if (this == 1) "1 task" else "$this tasks"
}
