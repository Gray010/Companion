package com.gray010.companion.brain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ScreenTest {

    @Test fun moneyAppsStartOff() {
        assertFalse(Screen.allowed("com.phonepe.app", emptySet(), emptySet()))
        assertFalse(Screen.allowed("com.csam.icici.bank.imobile", emptySet(), emptySet()))
        assertFalse(Screen.allowed("com.example.mybank", emptySet(), emptySet())) // keyword
        assertTrue(Screen.allowed("com.zerodha.kite3", emptySet(), emptySet()))
        assertTrue(Screen.allowed("com.whatsapp", emptySet(), emptySet()))
        assertTrue(Screen.allowed("com.android.vending", emptySet(), emptySet())) // "play" store isn't "pay"
    }

    @Test fun hisSwitchWins() {
        assertTrue(Screen.allowed("com.phonepe.app", on = setOf("com.phonepe.app"), off = emptySet()))
        assertFalse(Screen.allowed("com.whatsapp", on = emptySet(), off = setOf("com.whatsapp")))
    }

    @Test fun tidy() {
        assertEquals(listOf("Holdings", "a b"), Screen.tidy(listOf(" Holdings ", "", "Holdings", "a\nb")))
        assertEquals(2, Screen.tidy(List(5) { "x$it" }, max = 2).size)
    }

    @Test fun rowsPairSideBySide() {
        val items = listOf(
            Screen.Item("+1,240.50", left = 700, top = 410, bottom = 450),
            Screen.Item("Holdings", left = 40, top = 100, bottom = 160, heading = true),
            Screen.Item("Day's P&L", left = 40, top = 400, bottom = 440),
            Screen.Item("Invested", left = 40, top = 500, bottom = 540),
        )
        val rows = Screen.rows(items)
        assertEquals(listOf("# Holdings", "Day's P&L · +1,240.50", "Invested"), rows)
        assertEquals(Glance.Money("+1,240.50", true), Glance.todayPnl(rows, labelOnly = true))
    }

    @Test fun hidesText() {
        assertTrue(Screen.hides(listOf("", "OK")))
        assertFalse(Screen.hides(listOf("Holdings", "Day's P&L · +1,240.50")))
    }
}
