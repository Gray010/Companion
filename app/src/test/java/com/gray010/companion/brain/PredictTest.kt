package com.gray010.companion.brain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.ZoneId
import java.time.ZonedDateTime

class PredictTest {
    private val zone = ZoneId.of("Asia/Kolkata")
    private val now = ZonedDateTime.of(2026, 11, 26, 16, 10, 0, 0, zone) // just after clinic

    private fun at(daysAgo: Long, h: Int, m: Int) = now.minusDays(daysAgo).withHour(h).withMinute(m).toInstant()

    @Test fun picksAppsUsedAroundThisTimeOfDay() {
        val opens = (1L..10L).flatMap { d ->
            listOf("kite" to at(d, 16, 5), "whatsapp" to at(d, 16, 20), "gym" to at(d, 7, 40))
        }
        val got = Predict.apps(opens, now, skip = emptySet())
        assertEquals(setOf("kite", "whatsapp"), got.toSet()) // gym app is morning-only
    }

    @Test fun burstsCountOnceAndSkipListIsRespected() {
        val spam = (0..30).map { "launcher" to at(1, 16, 0).plusSeconds(it * 5L) } + (0..30).map { "tiktok" to at(1, 16, 0).plusSeconds(it * 5L) }
        val steady = (1L..5L).map { "amazon" to at(it, 16, 15) }
        val got = Predict.apps(spam + steady, now, skip = setOf("launcher"))
        assertEquals("amazon", got.first()) // 5 real opens beat one 2-minute burst
        assertTrue("launcher" !in got)
    }

    @Test fun wrapsAroundMidnight() {
        val late = ZonedDateTime.of(2026, 11, 26, 23, 50, 0, 0, zone)
        val opens = (1L..3L).map { "kindle" to late.minusDays(it).plusMinutes(20).toInstant() } // 00:10 each night
        assertEquals(listOf("kindle"), Predict.apps(opens, late, skip = emptySet()))
    }
}
