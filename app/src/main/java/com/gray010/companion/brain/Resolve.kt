package com.gray010.companion.brain

import java.time.ZonedDateTime

/** Pure helpers the action runner needs; kept Android-free so they're unit tested. */
object Resolve {

    /** "+20m" / "+2h" / "+30s" -> now + that; "17:00" -> next 17:00 (today, else tomorrow). Null if unknown. */
    fun triggerAt(spec: String, now: ZonedDateTime): ZonedDateTime? {
        Regex("""\+(\d+)([smh])""").matchEntire(spec)?.let { m ->
            val n = m.groupValues[1].toLong()
            return when (m.groupValues[2]) { "s" -> now.plusSeconds(n); "m" -> now.plusMinutes(n); else -> now.plusHours(n) }
        }
        Regex("""(\d{2}):(\d{2})""").matchEntire(spec)?.let { m ->
            val t = now.withHour(m.groupValues[1].toInt()).withMinute(m.groupValues[2].toInt()).withSecond(0).withNano(0)
            return if (t.isAfter(now)) t else t.plusDays(1)
        }
        return null
    }

    /** "10m" -> 600 seconds. */
    fun seconds(duration: String): Int? {
        val m = Regex("""(\d+)([smh])""").matchEntire(duration) ?: return null
        val n = m.groupValues[1].toInt()
        return when (m.groupValues[2]) { "s" -> n; "m" -> n * 60; else -> n * 3600 }
    }

    /** Picks the app label he meant: exact, then starts-with, then contains (case-insensitive). Null if none or ambiguous. */
    fun bestMatch(query: String, labels: Collection<String>): String? {
        val q = query.trim().lowercase()
        for (test in listOf<(String) -> Boolean>({ it == q }, { it.startsWith(q) }, { it.contains(q) })) {
            val hits = labels.filter { test(it.lowercase()) }.distinct()
            if (hits.size == 1) return hits[0]
            if (hits.size > 1) return null
        }
        return null
    }
}
