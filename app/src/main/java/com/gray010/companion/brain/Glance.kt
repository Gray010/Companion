package com.gray010.companion.brain

import java.time.ZoneId
import java.time.ZonedDateTime

/** Decisions for the unlock catch-up. Pure, so they're unit tested. */
object Glance {

    /** Groups in the catch-up sheet. The Kite card always sits on top; these follow it. */
    enum class Section { Messages, Money, Updates, Tasks }

    /**
     * "Update based on my activities": reminders due within the hour (or overdue) jump to the top,
     * Kite's group leads while NSE is open (Mon-Fri 9:15-15:30 IST), else messages lead.
     */
    fun order(now: ZonedDateTime, taskDueSoon: Boolean): List<Section> {
        val ist = now.withZoneSameInstant(ZoneId.of("Asia/Kolkata"))
        val minute = ist.hour * 60 + ist.minute
        val market = ist.dayOfWeek.value <= 5 && minute in (9 * 60 + 15)..(15 * 60 + 30)
        val base = if (market) listOf(Section.Money, Section.Messages, Section.Updates) else listOf(Section.Messages, Section.Money, Section.Updates)
        return if (taskDueSoon) listOf(Section.Tasks) + base else base + Section.Tasks
    }

    /** A stored task line: "text", or for reminders "text<TAB>due epoch millis" (newer ones add "<TAB>alarm id"). */
    fun task(line: String): Pair<String, Long?> = line.split('\t').let { it[0] to it.getOrNull(1)?.toLongOrNull() }

    /** The reminder's alarm id, so a snooze or Done can cancel the alarm already set. */
    fun taskId(line: String): Int? = line.split('\t').getOrNull(2)?.toIntOrNull()

    fun dueSoon(due: Long?, nowMillis: Long) = due != null && due - nowMillis <= 60 * 60_000L

    /** A money figure read off a widget, e.g. "+₹1,240.50". [up] = gain. */
    data class Money(val text: String, val up: Boolean)

    private val amount = Regex("""^([+\-−])?\s?(₹|rs\.?|inr)?\s?([+\-−])?\s?\d[\d,]*(\.\d+)?$""", RegexOption.IGNORE_CASE)

    /**
     * Today's P&L from a widget's or Kite's screen texts (in reading order). Prefers the figure right after a
     * "today"/"day's" label (or on the same line); else, unless [labelOnly], the first signed figure.
     * A trailing "(+0.52%)" is dropped. Null if nothing looks like money.
     */
    fun todayPnl(texts: List<String>, labelOnly: Boolean = false): Money? {
        val clean = texts.map { it.trim().replace('\u00a0', ' ') }.filter { it.isNotEmpty() }
        fun money(raw: String): Money? {
            val s = raw.replace(Regex("""\s*\(.*\)$"""), "").trim()
            if (!amount.matches(s)) return null
            val neg = s.contains('-') || s.contains('−')
            return Money(s.replace('−', '-'), up = !neg)
        }
        val today = Regex("""today'?s?(?: p&l)?|day'?s(?: p&l)?""", RegexOption.IGNORE_CASE)
        clean.forEachIndexed { i, s ->
            val hit = today.find(s) ?: return@forEachIndexed
            money(s.substring(hit.range.last + 1).trim(' ', ':', '·').substringBefore(" · "))?.let { return it }
            clean.drop(i + 1).take(3).firstNotNullOfOrNull(::money)?.let { return it }
        }
        if (labelOnly) return null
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
