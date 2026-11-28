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

    @Test fun keywordFirstShortForms() {
        fun c(a: String, vararg p: Pair<String, String>) = Command(a, mapOf(*p))
        mapOf(
            "remind lab 5" to c("set_reminder", "text" to "lab", "time" to "17:00"),
            "remind meds 10pm" to c("set_reminder", "text" to "meds", "time" to "22:00"),
            "remind oven 20m" to c("set_reminder", "text" to "oven", "time" to "+20m"),
            "remind water 2h" to c("set_reminder", "text" to "water", "time" to "+2h"),
            "reminder 10" to c("set_reminder", "text" to "Reminder", "time" to "10:00"),
            "reminder 10m" to c("set_reminder", "text" to "Reminder", "time" to "+10m"),
            "reminder lab 5" to c("set_reminder", "text" to "lab", "time" to "17:00"),
            "timer 10" to c("set_timer", "duration" to "10m"),
            "t 15" to c("set_timer", "duration" to "15m"),
            "timer 8 eggs" to c("set_timer", "duration" to "8m", "label" to "eggs"),
            "alarm 6" to c("set_alarm", "time" to "06:00"),
            "alarm 2pm" to c("set_alarm", "time" to "14:00"),
            "msg mom late" to c("send_message", "contact" to "mom", "app" to "WhatsApp", "text" to "late"),
            "wa mummy" to c("send_message", "contact" to "mom", "app" to "WhatsApp"),
            "sms lab reports ready" to c("send_message", "contact" to "lab", "app" to "SMS", "text" to "reports ready"),
            "task printer ink" to c("add_task", "text" to "printer ink"),
            "agenda" to c("read_agenda", "day" to "today"),
            "tmrw" to c("read_agenda", "day" to "tomorrow"),
            "torch" to c("flashlight", "state" to "toggle"),
            "dnd" to c("do_not_disturb", "state" to "toggle"),
            "dnd on" to c("do_not_disturb", "state" to "on"),
            "dnd 1h" to c("do_not_disturb", "state" to "on", "until" to "+1h"),
            "vol up" to c("volume", "stream" to "media", "level" to "up"),
            "dim" to c("brightness", "level" to "down"),
            "bt" to c("open_setting", "setting" to "bluetooth"),
            "data" to c("open_setting", "setting" to "mobile data"),
            "kite" to c("open_or_chat", "name" to "kite"),
            "yt" to c("open_or_chat", "name" to "youtube"),
            "mom" to c("open_or_chat", "name" to "mom"),
            "mummy" to c("open_or_chat", "name" to "mom"),
            "kite kholo" to c("open_app", "app" to "kite"),
        ).forEach { (input, want) -> assertEquals(input, want, Rules.parse(input)) }
        // dates go to the model rather than being half-parsed
        listOf("remind bank tmrw 11", "task gst mon", "remind fees mon 9").forEach { assertNull(it, Rules.parse(it)) }
    }
}
