package com.gray010.companion.brain

import com.gray010.companion.brain.Glance.Money
import com.gray010.companion.brain.Glance.Section
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.ZoneId
import java.time.ZonedDateTime

class GlanceTest {

    private fun ist(day: Int, h: Int, m: Int) = ZonedDateTime.of(2026, 11, day, h, m, 0, 0, ZoneId.of("Asia/Kolkata"))

    @Test fun orderFollowsHisDay() {
        val (msgs, money, upd, tasks) = listOf(Section.Messages, Section.Money, Section.Updates, Section.Tasks)
        assertEquals(listOf(money, msgs, upd, tasks), Glance.order(ist(26, 10, 0), taskDueSoon = false))  // Thu, market open
        assertEquals(listOf(msgs, money, upd, tasks), Glance.order(ist(26, 16, 5), taskDueSoon = false))  // after close
        assertEquals(listOf(msgs, money, upd, tasks), Glance.order(ist(28, 11, 0), taskDueSoon = false))  // Saturday
        assertEquals(listOf(tasks, money, msgs, upd), Glance.order(ist(26, 9, 15), taskDueSoon = true))   // due reminder beats market
        assertEquals(listOf(msgs, money, upd, tasks), Glance.order(ist(26, 15, 31), taskDueSoon = false)) // boundary: closed
    }

    @Test fun taskLines() {
        assertEquals("Call the lab" to 1_700_000_000_000L, Glance.task("Call the lab\t1700000000000"))
        assertEquals("Renew licence" to null, Glance.task("Renew licence"))
        assertEquals("Call the lab" to 1_700_000_000_000L, Glance.task("Call the lab\t1700000000000\t42"))
        assertEquals(42, Glance.taskId("Call the lab\t1700000000000\t42"))
        assertEquals(null, Glance.taskId("Call the lab\t1700000000000"))
        assertTrue(Glance.dueSoon(now + 59 * 60_000L, now))
        assertTrue(Glance.dueSoon(now - 5 * 60_000L, now)) // overdue counts
        assertFalse(Glance.dueSoon(now + 61 * 60_000L, now))
        assertFalse(Glance.dueSoon(null, now))
    }

    private val now = 1_800_000_000_000L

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
        assertEquals(Money("+1,240.50", true), Glance.todayPnl(listOf("Day's P&L", "+1,240.50 (+0.52%)"))) // Kite adds the percent
        assertEquals(Money("-820", false), Glance.todayPnl(listOf("Today's P&L -820")))                  // label and figure on one line
        assertNull(Glance.todayPnl(listOf("NIFTY 50", "+120.30"), labelOnly = true))
        assertEquals(Money("-310.75", false), Glance.todayPnl(listOf("Total P&L · +12,400 · Day's P&L · -310.75 · -0.21%"), labelOnly = true)) // one screen row                      // a watchlist change isn't his P&L
    }
}
