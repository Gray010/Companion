package com.gray010.companion

import android.accessibilityservice.AccessibilityService
import android.content.ComponentName
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityManager
import android.view.accessibility.AccessibilityNodeInfo
import com.gray010.companion.brain.Glance
import com.gray010.companion.brain.Screen

/**
 * Boo's eyes: reads the text on screen, only for apps he hasn't switched off (money apps start off).
 * Event-driven: wakes on an app switch or a screen change, waits for the screen to settle, reads once.
 * Password fields are never read. What it reads stays in this app's private storage; nothing leaves the phone.
 */
class BooEyes : AccessibilityService() {

    private val main = Handler(Looper.getMainLooper())
    private var pending: String? = null
    private val read = Runnable { snapshot() }

    override fun onAccessibilityEvent(e: AccessibilityEvent) {
        val pkg = e.packageName?.toString() ?: return
        if (pkg == packageName || pkg in IGNORE || !Seen.allowed(this, pkg)) return
        pending = pkg
        main.removeCallbacks(read)
        main.postDelayed(read, SETTLE_MS) // one read after the screen stops changing, not one per event
    }

    override fun onInterrupt() {}

    override fun onDestroy() { main.removeCallbacks(read); super.onDestroy() }

    private fun snapshot() {
        val root = rootInActiveWindow ?: return
        val pkg = root.packageName?.toString() ?: return
        if (pkg != pending || !Seen.allowed(this, pkg)) return
        val texts = ArrayList<String>()
        walk(root, texts, 0)
        Seen.save(this, pkg, Screen.tidy(texts))
    }

    /** Depth-first, so texts come in reading order. */
    private fun walk(n: AccessibilityNodeInfo, out: MutableList<String>, depth: Int) {
        if (depth > 40 || out.size >= 400) return
        if (n.isPassword) return
        n.text?.let { out += it.toString() }
        for (i in 0 until n.childCount) n.getChild(i)?.let { walk(it, out, depth + 1) }
    }

    companion object {
        private const val SETTLE_MS = 1500L
        // The shade, keyboards and the home screen: nothing he'd want remembered, and they change constantly.
        private val IGNORE = setOf(
            "com.android.systemui", "com.sec.android.app.launcher", "com.samsung.android.honeyboard",
            "com.google.android.inputmethod.latin", "android",
        )

        fun on(ctx: Context): Boolean {
            val me = ComponentName(ctx, BooEyes::class.java)
            return ctx.getSystemService(AccessibilityManager::class.java)
                .getEnabledAccessibilityServiceList(android.accessibilityservice.AccessibilityServiceInfo.FEEDBACK_ALL_MASK)
                .any { it.resolveInfo.serviceInfo.let { s -> s.packageName == me.packageName && s.name == me.className } }
        }
    }
}

/** What Boo last read in each app, plus his per-app switches. Private app storage only. */
object Seen {
    const val KITE = "com.zerodha.kite3"

    private fun boo(ctx: Context) = ctx.getSharedPreferences("boo", Context.MODE_PRIVATE)
    private fun store(ctx: Context) = ctx.getSharedPreferences("seen", Context.MODE_PRIVATE)

    fun allowed(ctx: Context, pkg: String): Boolean {
        val p = boo(ctx)
        return Screen.allowed(pkg, p.getStringSet("readOn", emptySet())!!, p.getStringSet("readOff", emptySet())!!)
    }

    fun set(ctx: Context, pkg: String, allow: Boolean) {
        val p = boo(ctx)
        val on = p.getStringSet("readOn", emptySet())!!.toMutableSet()
        val off = p.getStringSet("readOff", emptySet())!!.toMutableSet()
        if (allow) { on += pkg; off -= pkg } else { off += pkg; on -= pkg }
        p.edit().putStringSet("readOn", on).putStringSet("readOff", off).apply()
        if (!allow) store(ctx).edit().remove(pkg).apply() // switching an app off forgets what was read there
    }

    /** Keeps the newest read per app; writes only when the text changed. Kite's screen also updates the P&L card. */
    fun save(ctx: Context, pkg: String, texts: List<String>) {
        if (texts.isEmpty()) return
        val body = texts.joinToString("\n")
        val s = store(ctx)
        if (s.getString(pkg, null)?.substringAfter('\n') == body) return
        s.edit().putString(pkg, "${System.currentTimeMillis()}\n$body").apply()
        if (pkg == KITE) Glance.todayPnl(texts, labelOnly = true)?.let { kite(ctx, it) }
    }

    /** Last read per app: package to (epoch millis, text). */
    fun all(ctx: Context): Map<String, Pair<Long, String>> = store(ctx).all.mapNotNull { (k, v) ->
        val raw = v as? String ?: return@mapNotNull null
        raw.substringBefore('\n').toLongOrNull()?.let { k to (it to raw.substringAfter('\n')) }
    }.toMap()

    fun wipe(ctx: Context) = store(ctx).edit().clear().apply()

    /** The Kite card's figure, from his widget or his Kite screen; "updated" is when the figure last changed. */
    fun kite(ctx: Context, pnl: Glance.Money) {
        val p = boo(ctx)
        if (pnl.text == p.getString("kiteText", null)) return
        p.edit().putString("kiteText", pnl.text).putBoolean("kiteUp", pnl.up).putLong("kiteAt", System.currentTimeMillis()).apply()
    }
}
