package com.gray010.companion.brain

import java.time.Duration
import java.time.Instant
import java.time.ZoneId
import java.time.ZonedDateTime

/** Guesses the apps he's about to open from when he opened them before. Pure, so it's unit tested. */
object Predict {

    /**
     * [opens] = (package, time it came to the foreground) over the last couple of weeks.
     * Scores each open by how close its time-of-day is to now (within 90 min) and how recent it was;
     * a burst of opens within 2 min counts once, so flicking in and out doesn't dominate.
     */
    fun apps(opens: List<Pair<String, Instant>>, now: ZonedDateTime, skip: Set<String>, top: Int = 4): List<String> {
        val zone: ZoneId = now.zone
        val nowMin = now.hour * 60 + now.minute
        val lastCounted = HashMap<String, Instant>()
        val score = HashMap<String, Double>()
        for ((pkg, at) in opens.sortedBy { it.second }) {
            if (pkg in skip) continue
            val prev = lastCounted[pkg]
            if (prev != null && Duration.between(prev, at).toMinutes() < 2) continue
            lastCounted[pkg] = at
            val t = at.atZone(zone)
            val diff = Math.floorMod(t.hour * 60 + t.minute - nowMin + 720, 1440) - 720 // minutes, -720..720
            if (kotlin.math.abs(diff) > 90) continue
            val daysAgo = Duration.between(at, now.toInstant()).toHours() / 24.0
            score[pkg] = (score[pkg] ?: 0.0) + (1 - kotlin.math.abs(diff) / 90.0) * (1 / (1 + daysAgo / 7))
        }
        return score.entries.sortedByDescending { it.value }.take(top).map { it.key }
    }
}
