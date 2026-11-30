package com.gray010.companion.brain

import com.gray010.companion.brain.Status.Step
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class StatusTest {
    private val gb = 1_000_000_000L

    @Test fun fineMeansNoWarnings() = assertTrue(Status.warnings(80, false, 33f, 100 * gb, 256 * gb).isEmpty())

    @Test fun lowBatteryOnlyWhenNotCharging() {
        assertEquals(listOf("Battery 14%. Charge soon, or I'll go quiet."), Status.warnings(14, false, 30f, 100 * gb, 256 * gb))
        assertTrue(Status.warnings(14, true, 30f, 100 * gb, 256 * gb).isEmpty())
    }

    @Test fun hotAndFull() {
        val w = Status.warnings(50, false, 44.5f, 2 * gb, 256 * gb)
        assertEquals(2, w.size)
        assertTrue(w[0].startsWith("Phone's hot (44°C)"))
        assertTrue(w[1].startsWith("Storage almost full (2.0 GB"))
    }

    @Test fun orderSteps() {
        assertEquals(Step.Out, Status.orderStep("Your package is out for delivery. Arriving by 7 PM"))
        assertEquals(Step.Delivered, Status.orderStep("Delivered: Ultrasound gel 5L"))
        assertEquals(Step.Shipped, Status.orderStep("Shipped: Harrison's Principles. Arriving Thursday"))
        assertEquals(Step.Ordered, Status.orderStep("Order placed: Harrison's Principles"))
        assertEquals(Step.Shipped, Status.orderStep("Your package was not delivered today. We'll try again tomorrow"))
        assertNull(Status.orderStep("Great Indian Festival: up to 70% off"))
    }

    @Test fun words() {
        val now = 1_000_000_000_000L
        assertEquals("in 48 min", Status.inWords(now + 48 * 60_000, now))
        assertEquals("in 4 hr", Status.inWords(now + 238 * 60_000, now))
        assertEquals("now", Status.inWords(now + 30_000, now))
        assertEquals("12 min ago", Status.inWords(now - 12 * 60_000, now))
    }

    @Test fun snoozeFromLaterOfNowOrDue() {
        val now = 1_000_000_000_000L
        assertEquals(now + 58 * 60_000, Status.snoozed(now + 48 * 60_000, now))
        assertEquals(now + 10 * 60_000, Status.snoozed(now - 5 * 60_000, now))
    }
}
