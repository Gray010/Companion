package com.gray010.companion.brain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** Runs every row of docs/test-commands.md through the rules brain. */
class RulesTest {

    private data class Row(val id: String, val command: String, val action: String, val params: Map<String, String>, val rules: Boolean)

    private val doc = File("../docs/test-commands.md").readLines()

    private val rows = doc.filter { Regex("""^\| \d+ \|""").containsMatchIn(it) }.map { line ->
        val c = line.split("|").map { it.trim() }
        val params = c[4].split("; ").filter { it.contains("=") }
            .associate { it.substringBefore("=").lowercase() to it.substringAfter("=").lowercase() }
        Row(c[1], c[2], c[3], params, c[5] == "yes")
    }

    private val refusals = doc.filter { Regex("""^\| R\d+ \|""").containsMatchIn(it) }.map { it.split("|")[2].trim() }

    private fun Command.lower() = Command(action, params.mapValues { it.value.lowercase() })

    @Test fun tableWasRead() {
        assertTrue("expected ~50 rows, got ${rows.size}", rows.size >= 40)
        assertTrue(refusals.isNotEmpty())
    }

    @Test fun rulesRowsAreHandledExactly() {
        val failures = rows.filter { it.rules }.mapNotNull { r ->
            val got = Rules.parse(r.command)?.lower()
            if (got == Command(r.action, r.params)) null else "#${r.id} \"${r.command}\": expected ${r.action} ${r.params}, got $got"
        }
        assertTrue(failures.joinToString("\n"), failures.isEmpty())
    }

    @Test fun modelRowsAreNeverGuessedWrong() {
        // Rules may handle a "no" row if they get it exactly right; otherwise they must hand it to the model.
        val wrong = rows.filter { !it.rules }.mapNotNull { r ->
            val got = Rules.parse(r.command)?.lower() ?: return@mapNotNull null
            if (got == Command(r.action, r.params)) null else "#${r.id} \"${r.command}\": rules guessed $got"
        }
        assertTrue(wrong.joinToString("\n"), wrong.isEmpty())
    }

    @Test fun coverageReport() {
        val handled = rows.count { Rules.parse(it.command) != null }
        println("RULES COVERAGE: $handled of ${rows.size} commands handled without the model")
        assertTrue(handled > 0)
    }

    @Test fun neverListIsRefused() {
        refusals.forEach { assertEquals(it, "refuse", Rules.parse(it)?.action) }
    }

    @Test fun clockEdgeCases() {
        assertEquals("17:00", Rules.clock("5", pmGuess = true))
        assertEquals("05:00", Rules.clock("5", pmGuess = false))
        assertEquals("09:00", Rules.clock("9", pmGuess = true))
        assertEquals("00:30", Rules.clock("12:30am", pmGuess = true))
        assertEquals("12:15", Rules.clock("12:15 pm", pmGuess = true))
        assertNull(Rules.clock("25", pmGuess = true))
        assertNull(Rules.parse("remind me to sleep at 27"))
    }

    @Test fun messagesAboutScreenshotsAreNotPayments() {
        assertEquals(null, Rules.parse("send the last screenshot to my partner on whatsapp")?.action)
    }

    @Test fun everydayAlarmAndReminderPhrasings() {
        assertEquals(Command("set_alarm", mapOf("time" to "06:00")), Rules.parse("Set an alarm for 6"))
        assertEquals(Command("set_alarm", mapOf("time" to "06:30")), Rules.parse("alarm at 6:30"))
        assertEquals(Command("set_alarm", mapOf("time" to "07:15")), Rules.parse("set alarm 7:15 am"))
        assertEquals(Command("set_reminder", mapOf("text" to "call the lab", "time" to "17:00")), Rules.parse("remind me at 5 to call the lab"))
        assertEquals(Command("set_reminder", mapOf("text" to "drink water", "time" to "+20m")), Rules.parse("remind me to drink water in 20 minutes"))
    }
}
