package com.gray010.companion.brain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.ZoneId
import java.time.ZonedDateTime

class ResolveTest {
    private val now = ZonedDateTime.of(2026, 11, 26, 14, 30, 0, 0, ZoneId.of("Asia/Kolkata"))

    @Test fun relativeTimes() {
        assertEquals(now.plusMinutes(20), Resolve.triggerAt("+20m", now))
        assertEquals(now.plusHours(2), Resolve.triggerAt("+2h", now))
    }

    @Test fun clockTimesRollToTomorrowWhenPast() {
        assertEquals(now.withHour(17).withMinute(0), Resolve.triggerAt("17:00", now))
        assertEquals(now.withHour(9).withMinute(0).plusDays(1), Resolve.triggerAt("09:00", now))
        assertNull(Resolve.triggerAt("tomorrow 08:00", now))
    }

    @Test fun durations() {
        assertEquals(600, Resolve.seconds("10m"))
        assertEquals(5400, Resolve.seconds("90m"))
        assertNull(Resolve.seconds("soon"))
    }

    @Test fun appMatching() {
        val labels = listOf("Kite", "WhatsApp", "WhatsApp Business", "Telegram", "Amazon Shopping", "Amazon Music")
        assertEquals("Kite", Resolve.bestMatch("kite", labels))
        assertEquals("WhatsApp", Resolve.bestMatch("whatsapp", labels)) // exact beats the Business prefix
        assertEquals("Telegram", Resolve.bestMatch("tele", labels))
        assertNull(Resolve.bestMatch("amazon", labels)) // two Amazons: ask, don't guess
        assertNull(Resolve.bestMatch("zomato", labels))
    }
}
