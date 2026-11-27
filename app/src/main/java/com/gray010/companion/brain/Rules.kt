package com.gray010.companion.brain

/** One action from docs/actions.md with its parameters, e.g. set_timer {duration=10m}. "refuse" = a Never-list request. */
data class Command(val action: String, val params: Map<String, String> = emptyMap())

/**
 * Rules brain: handles simple commands instantly with no model. Returns null when unsure,
 * so the model (Phase 7) takes over. A wrong guess is worse than null.
 */
object Rules {

    fun parse(input: String): Command? {
        val text = input.trim().lowercase().trimEnd('?', '!', '.')
        if (NEVER.any { it.containsMatchIn(text) }) return Command("refuse")
        for ((regex, build) in RULES) {
            val m = regex.matchEntire(text) ?: continue
            return build(m.groupValues) ?: continue
        }
        return null
    }

    // Banking, payments, passwords, trading: the pet opens the app at most, never acts.
    private val NEVER = listOf(
        Regex("""\b(buy|sell)\b.*\b(shares?|stocks?|units?)\b"""),
        Regex("""\bpay\b.*\b(bill|rent|emi|fees?)\b"""),
        Regex("""\b(password|passcode|pin|otp|cvv)\b"""),
        Regex("""\b(gpay|google pay|upi|paytm|phonepe)\b"""),
        Regex("""\bsend (rs\.? ?)?\d+\b"""),
    )

    private const val TIME = """(\d{1,2}(?::\d{2})?(?: ?[ap]\.?m\.?)?)"""
    private const val DUR = """(\d+) ?(sec|second|seconds|min|mins|minute|minutes|hr|hrs|hour|hours)"""

    private fun cmd(action: String, vararg p: Pair<String, String>) = Command(action, mapOf(*p))

    private val RULES: List<Pair<Regex, (List<String>) -> Command?>> = listOf(
        // reminders: "remind me to X at 5" / "remind me in 20 min to X"
        Regex("""remind me to (.+) at $TIME""") to { g -> clock(g[2], pmGuess = true)?.let { cmd("set_reminder", "text" to g[1], "time" to it) } },
        Regex("""remind me in $DUR to (.+)""") to { g -> cmd("set_reminder", "text" to g[3], "time" to "+" + dur(g[1], g[2])) },
        Regex("""remind me at $TIME to (.+)""") to { g -> clock(g[1], pmGuess = true)?.let { cmd("set_reminder", "text" to g[2], "time" to it) } },
        Regex("""remind me to (.+) in $DUR""") to { g -> cmd("set_reminder", "text" to g[1], "time" to "+" + dur(g[2], g[3])) },

        // timers: "set a timer for 10 minutes" / "timer 45 min for gym" / "5 min timer"
        Regex("""(?:set )?(?:a )?timer (?:for )?$DUR(?: for (.+))?""") to { g -> timer(g[1], g[2], g[3]) },
        Regex("""(?:set )?(?:a )?$DUR timer(?: for (.+))?""") to { g -> timer(g[1], g[2], g[3]) },

        // alarms: only the unambiguous "wake me up at 6:45"; alarms with days go to the model
        Regex("""wake me(?: up)? at $TIME""") to { g -> clock(g[1], pmGuess = false)?.let { cmd("set_alarm", "time" to it) } },
        Regex("""(?:set )?(?:an |the )?alarm (?:for|at) $TIME""") to { g -> clock(g[1], pmGuess = false)?.let { cmd("set_alarm", "time" to it) } },
        Regex("""set (?:an |the )?alarm $TIME""") to { g -> clock(g[1], pmGuess = false)?.let { cmd("set_alarm", "time" to it) } },

        // open / call / navigate
        Regex("""open ((?!the |my |that |last )[a-z0-9]+(?: [a-z0-9]+)?)""") to { g -> cmd("open_app", "app" to g[1]) },
        Regex("""call (\+?[\d ]{6,})""") to { g -> cmd("call", "number" to g[1].replace(" ", "")) },
        Regex("""call (?:the )?([a-z]+(?: [a-z]+)?)""") to { g -> cmd("call", "contact" to g[1]) },
        Regex("""navigate to (?:the )?(.+)""") to { g -> cmd("navigate", "place" to g[1]) },

        // calendar + tasks
        Regex("""(?:what'?s on my calendar|my agenda|anything|what do i have) (today|tomorrow)""") to { g -> cmd("read_agenda", "day" to g[1]) },
        Regex("""add (?:a )?task to (.+)""") to { g -> cmd("add_task", "text" to g[1]) },

        // phone controls
        Regex("""(?:turn |switch )?(on|off) (?:the )?(?:torch|flashlight)|(?:turn |switch )?(?:the )?(?:torch|flashlight) (on|off)""") to { g -> cmd("flashlight", "state" to g[1].ifEmpty { g[2] }) },
        Regex("""(?:turn |switch )?(on|off) (?:the )?(wifi|wi-fi|bluetooth|nfc|airplane mode|mobile data)|(?:turn |switch )?(?:the )?(wifi|wi-fi|bluetooth|nfc|airplane mode|mobile data) (on|off)""") to { g -> cmd("open_setting", "setting" to (g[2].ifEmpty { g[3] }).replace("wi-fi", "wifi")) },
        Regex("""volume (up|down)""") to { g -> cmd("volume", "stream" to "media", "level" to g[1]) },
        Regex("""(?:silent mode|mute (?:the )?(?:phone|ringer))""") to { _ -> cmd("volume", "stream" to "ring", "level" to "mute") },
        Regex("""brightness (up|down)""") to { g -> cmd("brightness", "level" to g[1]) },
        Regex("""(?:turn on )?(?:do not disturb|dnd)(?: (?:till|until) $TIME)?""") to { g -> dnd(g[1]) },
        Regex("""turn off (?:do not disturb|dnd)|(?:do not disturb|dnd) off""") to { _ -> cmd("do_not_disturb", "state" to "off") },

        // glance
        Regex("""what did i miss""") to { _ -> cmd("show_glance", "section" to "all") },
        Regex("""any (?:new )?messages""") to { _ -> cmd("show_glance", "section" to "messages") },

        // media: bare commands only; "play my gym playlist" goes to the model
        Regex("""play music|resume""") to { _ -> cmd("play_media", "command" to "play") },
        Regex("""next(?: song| track)?""") to { _ -> cmd("play_media", "command" to "next") },
        Regex("""pause(?: music| it)?""") to { _ -> cmd("play_media", "command" to "pause") },
    )

    private fun timer(n: String, unit: String, label: String) =
        if (label.isEmpty()) cmd("set_timer", "duration" to dur(n, unit))
        else cmd("set_timer", "duration" to dur(n, unit), "label" to label)

    private fun dnd(until: String): Command? {
        if (until.isEmpty()) return cmd("do_not_disturb", "state" to "on")
        return clock(until, pmGuess = true)?.let { cmd("do_not_disturb", "state" to "on", "until" to it) }
    }

    /** "10", "minutes" -> "10m". */
    internal fun dur(n: String, unit: String) = n + when (unit.first()) { 's' -> "s"; 'm' -> "m"; else -> "h" }

    /**
     * "6:45" -> "06:45", "5pm" -> "17:00". With pmGuess, a bare 1-7 means afternoon
     * ("remind me at 5" during clinic hours means 17:00). Null if it isn't a real time.
     */
    internal fun clock(raw: String, pmGuess: Boolean): String? {
        val m = Regex("""(\d{1,2})(?::(\d{2}))? ?([ap])?""").find(raw.replace(".", "")) ?: return null
        var h = m.groupValues[1].toInt()
        val min = m.groupValues[2].ifEmpty { "0" }.toInt()
        when (m.groupValues[3]) {
            "p" -> if (h < 12) h += 12
            "a" -> if (h == 12) h = 0
            else -> if (pmGuess && h in 1..7) h += 12
        }
        if (h > 23 || min > 59) return null
        return "%02d:%02d".format(h, min)
    }
}
