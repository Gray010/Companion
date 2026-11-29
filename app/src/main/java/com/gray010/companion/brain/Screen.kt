package com.gray010.companion.brain

/** Pure rules for screen reading. Kept Android-free so they're unit tested. */
object Screen {

    // shortcut: package names + keywords only, misses a bank whose package has neither; he can switch it off by hand.
    private val MONEY_APPS = setOf(
        "com.google.android.apps.nbu.paisa.user", // GPay
        "com.phonepe.app", "net.one97.paytm", "com.dreamplug.androidapp", // PhonePe, Paytm, CRED
        "in.org.npci.upiapp", "com.sbi.lotusintouch", "com.sbi.upi", // BHIM, YONO
        "com.snapwork.hdfc", "com.csam.icici.bank.imobile", "com.axis.mobile", "com.msf.kbank.mobile",
        "com.mobikwik_new", "com.samsung.android.spay",
    )
    private val MONEY_WORDS = listOf("bank", "upi", "wallet", "pay")

    /** Banking, UPI and payment apps start switched off (his call); he can turn any back on. */
    fun moneyApp(pkg: String) = pkg in MONEY_APPS || pkg.lowercase().let { p -> MONEY_WORDS.any { it in p } }

    /** Whether Boo may read [pkg]: his own switch wins, else money apps are off and the rest on. */
    fun allowed(pkg: String, on: Set<String>, off: Set<String>) = when (pkg) {
        in on -> true
        in off -> false
        else -> !moneyApp(pkg)
    }

    /** One piece of on-screen text with where it sits (px). [heading] marks titles. */
    data class Item(val text: String, val left: Int, val top: Int, val bottom: Int, val heading: Boolean = false)

    /**
     * Groups items into visual rows (vertical overlap), top to bottom, left to right, joined with " · ".
     * So "Day's P&L" and "+1,240.50" side by side become one line the P&L reader can pair.
     */
    fun rows(items: List<Item>): List<String> {
        val out = ArrayList<MutableList<Item>>()
        for (it in items.sortedBy { it.top }) {
            val row = out.lastOrNull()
            // Same row when either one's vertical middle sits inside the other's band.
            val same = row != null && run {
                val top = row.minOf { r -> r.top }
                val bottom = row.maxOf { r -> r.bottom }
                (it.top + it.bottom) / 2 in top..bottom || (top + bottom) / 2 in it.top..it.bottom
            }
            if (same) row!! += it else out += mutableListOf(it)
        }
        return out.map { r -> r.sortedBy { it.left }.joinToString(" · ") { (if (it.heading) "# " else "") + it.text } }
    }

    /** An app that gives back almost no text is hiding it (or draws everything as pictures). */
    fun hides(lines: List<String>) = lines.sumOf { it.length } < 20

    /** Screen texts worth keeping: trimmed, no blanks, no repeats in a row, capped so a long feed stays small. */
    fun tidy(texts: List<String>, max: Int = 120): List<String> {
        val out = ArrayList<String>()
        for (t in texts) {
            val s = t.trim().replace('\n', ' ')
            if (s.isEmpty() || s == out.lastOrNull()) continue
            out += s.take(300)
            if (out.size == max) break
        }
        return out
    }
}
