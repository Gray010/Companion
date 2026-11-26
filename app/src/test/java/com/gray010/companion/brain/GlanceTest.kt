package com.gray010.companion.brain

import com.gray010.companion.brain.Glance.Money
import com.gray010.companion.brain.Glance.OnUnlock
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class GlanceTest {

    @Test fun unlockRuleNeedsBothNewAndAway() {
        assertEquals(OnUnlock.Pop, Glance.onUnlock(lockedMinutes = 45, newSinceLastLook = true, waiting = 3))
        assertEquals(OnUnlock.Notify, Glance.onUnlock(lockedMinutes = 5, newSinceLastLook = true, waiting = 3))   // quick re-unlock
        assertEquals(OnUnlock.Notify, Glance.onUnlock(lockedMinutes = 90, newSinceLastLook = false, waiting = 3)) // already seen
        assertEquals(OnUnlock.Nothing, Glance.onUnlock(lockedMinutes = 90, newSinceLastLook = true, waiting = 0))
        assertEquals(OnUnlock.Pop, Glance.onUnlock(lockedMinutes = 30, newSinceLastLook = true, waiting = 1))     // boundary
    }

    @Test fun booLine() {
        assertEquals("All quiet. Go touch grass.", Glance.line(emptyList(), 0))
        assertEquals("Nothing new. 2 tasks waiting though.", Glance.line(emptyList(), 2))
        assertEquals("WhatsApp has 1 thing.", Glance.line(listOf("WhatsApp" to 1), 0))
        assertEquals("Since 2:10 pm: WhatsApp and Kite, 5 things. Plus 1 task you forgot.", Glance.line(listOf("WhatsApp" to 4, "Kite" to 1), 1, since = "2:10 pm"))
        assertEquals("WhatsApp and 2 others, 7 things. Kite's red. Don't look.", Glance.line(listOf("WhatsApp" to 4, "Amazon" to 2, "Telegram" to 1), 0, Money("-₹820", up = false)))
    }

    @Test fun pnlFromWidgetTexts() {
        // Kite-like widget: labels then values
        assertEquals(Money("+₹1,240.50", true), Glance.todayPnl(listOf("Holdings", "Total P&L", "+₹12,400", "Today's P&L", "+₹1,240.50", "Invested", "₹2,10,000")))
        assertEquals(Money("-820.25", false), Glance.todayPnl(listOf("Day's P&L", "−820.25")))
        assertEquals(Money("+3,100", true), Glance.todayPnl(listOf("Portfolio", "+3,100", "₹50,000"))) // no "today" label: first signed figure
        assertNull(Glance.todayPnl(listOf("Login to Kite", "Tap to refresh")))
        assertNull(Glance.todayPnl(listOf("Invested", "₹2,10,000"))) // unsigned totals aren't P&L
    }
}
