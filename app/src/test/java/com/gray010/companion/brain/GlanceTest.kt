package com.gray010.companion.brain

import com.gray010.companion.brain.Glance.OnUnlock
import org.junit.Assert.assertEquals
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
        assertEquals("WhatsApp and Kite: 5 things. Plus 1 task you forgot.", Glance.line(listOf("WhatsApp" to 4, "Kite" to 1), 1))
        assertEquals("WhatsApp and 2 others: 7 things.", Glance.line(listOf("WhatsApp" to 4, "Amazon" to 2, "Telegram" to 1), 0))
    }
}
