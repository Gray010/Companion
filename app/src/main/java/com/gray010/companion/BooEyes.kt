package com.gray010.companion

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.AccessibilityServiceInfo
import android.content.ComponentName
import android.content.Context
import android.content.res.Configuration
import android.graphics.PixelFormat
import android.graphics.Rect
import android.hardware.display.DisplayManager
import android.os.Handler
import android.os.Looper
import android.os.PowerManager
import android.os.SystemClock
import android.view.Display
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityManager
import android.view.accessibility.AccessibilityNodeInfo
import android.view.accessibility.AccessibilityWindowInfo
import com.gray010.companion.brain.Glance
import com.gray010.companion.brain.Screen
import org.json.JSONObject

/**
 * Boo's eyes: reads what's on screen in every app he hasn't switched off (money apps start off).
 * Reads every text field Android exposes (text, description, state, tooltip, pane title) from every window
 * of the app (popups, dialogs, sheets; in split screen, whichever half is active), keeps the layout as rows, and knows which screen it is.
 * When: soon after an app or screen opens; while it keeps changing, at most every 15 s; while scrolling,
 * every 3 s, adding what scrolled into view. Never: password fields, anything he types, switched-off apps,
 * screen off. Kept in this app's private storage only; nothing leaves the phone.
 * Also hosts the camera HUD: an invisible tap spot over the camera hole opens it (accessibility overlays can sit over the status bar).
 */
class BooEyes : AccessibilityService() {

    private val main = Handler(Looper.getMainLooper())
    private val power by lazy { getSystemService(PowerManager::class.java) }

    private var app: String? = null // foreground app being read
    private var activity = "" // Android's screen class, e.g. "MainActivity" (one-screen apps like Flutter ones never change it)
    private var lastRead = 0L
    private var lastScreen = ""
    private var merge = false // the pending read came from a scroll: add to what we have
    private val gathered = LinkedHashSet<String>() // this screen's rows so far (scrolls add to it)
    private val read = Runnable { snapshot() }
    private var hud: Hud? = null
    private var zone: View? = null

    override fun onServiceConnected() {
        super.onServiceConnected()
        hud = Hud(this)
        placeZone()
    }

    override fun onConfigurationChanged(c: Configuration) {
        super.onConfigurationChanged(c)
        hud?.remove()
        placeZone() // the hole moves with rotation; the spot only exists in portrait
    }

    /** The invisible tap spot over the camera hole. Draws nothing and runs nothing; it only waits for a tap. */
    private fun placeZone() {
        dropZone()
        if (resources.configuration.orientation != Configuration.ORIENTATION_PORTRAIT) return
        val display = getSystemService(DisplayManager::class.java).getDisplay(Display.DEFAULT_DISPLAY) ?: return
        val hole = display.cutout?.boundingRectTop?.takeIf { !it.isEmpty } ?: return
        val d = resources.displayMetrics.density
        val w = maxOf(hole.width() + (40 * d).toInt(), (64 * d).toInt())
        val h = maxOf(hole.bottom + (10 * d).toInt(), (40 * d).toInt())
        val v = View(this).apply {
            contentDescription = "Open Boo"
            setOnClickListener { hud?.toggle(Hole(hole.centerX(), hole.centerY(), hole.width() / 2)) }
        }
        val p = WindowManager.LayoutParams(
            w, h, WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSPARENT,
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = hole.centerX() - w / 2
            y = 0
            layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS
        }
        runCatching { getSystemService(WindowManager::class.java).addView(v, p) }.onSuccess { zone = v }
    }

    private fun dropZone() {
        zone?.let { runCatching { getSystemService(WindowManager::class.java).removeView(it) } }
        zone = null
    }

    override fun onAccessibilityEvent(e: AccessibilityEvent) {
        val pkg = e.packageName?.toString() ?: return
        if (pkg == packageName || pkg in IGNORE) return
        if (!Seen.allowed(this, pkg)) { if (pkg == app) { app = null; main.removeCallbacks(read) }; return }
        when (e.eventType) {
            AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED -> {
                val name = e.className?.toString()?.substringAfterLast('.').orEmpty()
                val real = name.isNotEmpty() && !name.contains("Layout") && !name.contains("View") // popups report a layout class
                if (pkg != app || (real && name != activity)) {
                    app = pkg
                    if (real) activity = name
                    gathered.clear()
                    schedule(OPEN_MS, scroll = false)
                }
            }
            AccessibilityEvent.TYPE_VIEW_SCROLLED -> if (pkg == app) throttle(SCROLL_MS, scroll = true)
            else -> if (pkg == app) throttle(CHANGE_MS, scroll = false) // content or window changes
        }
    }

    private fun throttle(every: Long, scroll: Boolean) {
        if (main.hasCallbacks(read)) { merge = merge || scroll; return } // one read already queued
        schedule(maxOf(SETTLE_MS, lastRead + every - SystemClock.uptimeMillis()), scroll)
    }

    private fun schedule(delay: Long, scroll: Boolean) {
        main.removeCallbacks(read)
        merge = scroll
        main.postDelayed(read, delay)
    }

    override fun onInterrupt() {}

    override fun onDestroy() { main.removeCallbacks(read); dropZone(); hud?.remove(); hud = null; super.onDestroy() }

    private fun snapshot() {
        val pkg = app ?: return
        if (!power.isInteractive || !Seen.allowed(this, pkg)) return
        val started = SystemClock.elapsedRealtime()
        lastRead = SystemClock.uptimeMillis()
        val items = ArrayList<Screen.Item>()
        // Every window of this app: the main one plus its popups, dialogs, sheets (in split screen, the half that changed is read).
        val roots = windows.filter { it.type == AccessibilityWindowInfo.TYPE_APPLICATION }.mapNotNull { it.root }
            .filter { it.packageName?.toString() == pkg }.ifEmpty { listOfNotNull(rootInActiveWindow) }
        roots.forEach { walk(it, items, 0) }
        // Screen name: the page's own title if it has one, else its first heading, else Android's class name.
        val screen = roots.firstNotNullOfOrNull { it.paneTitle?.toString() } ?: items.firstOrNull { it.heading }?.text ?: activity
        val rows = Screen.tidy(Screen.rows(items), max = 300)
        if (!merge || screen != lastScreen) gathered.clear()
        lastScreen = screen
        gathered += rows
        val kept = gathered.toList().takeLast(300) // shortcut: scrolled-in rows keep their old values until the screen changes; fine for "last seen"
        Seen.save(this, pkg, screen, kept, SystemClock.elapsedRealtime() - started, hides = Screen.hides(rows))
    }

    /** Collects every exposed text with its position. Skips passwords, typing fields and anything off screen. */
    private fun walk(n: AccessibilityNodeInfo, out: MutableList<Screen.Item>, depth: Int) {
        if (depth > 50 || out.size >= 600) return
        if (n.isPassword || n.isEditable || !n.isVisibleToUser) return
        val texts = listOfNotNull(n.text, n.contentDescription, n.stateDescription, n.tooltipText)
            .map { it.toString().trim() }.filter { it.isNotEmpty() }.distinct()
        if (texts.isNotEmpty()) {
            val b = Rect().also(n::getBoundsInScreen)
            out += Screen.Item(texts.joinToString(" "), b.left, b.top, b.bottom, heading = n.isHeading)
        }
        for (i in 0 until n.childCount) n.getChild(i)?.let { walk(it, out, depth + 1) }
    }

    companion object {
        private const val OPEN_MS = 700L // let the new screen draw first
        private const val SETTLE_MS = 500L
        private const val SCROLL_MS = 3_000L
        private const val CHANGE_MS = 15_000L
        // The shade, keyboards and the home screen: nothing he'd want remembered, and they change constantly.
        private val IGNORE = setOf(
            "com.android.systemui", "com.sec.android.app.launcher", "com.samsung.android.honeyboard",
            "com.google.android.inputmethod.latin", "android",
        )

        fun on(ctx: Context): Boolean {
            val me = ComponentName(ctx, BooEyes::class.java)
            return ctx.getSystemService(AccessibilityManager::class.java)
                .getEnabledAccessibilityServiceList(AccessibilityServiceInfo.FEEDBACK_ALL_MASK)
                .any { it.resolveInfo.serviceInfo.let { s -> s.packageName == me.packageName && s.name == me.className } }
        }
    }
}

/** What Boo last read in each app, plus his per-app switches. Private app storage only. */
object Seen {
    const val KITE = "com.zerodha.kite3"

    /** One app's last read: when, which screen, how long the read took, whether the app hides its text, the rows. */
    class Read(val at: Long, val screen: String, val ms: Long, val hides: Boolean, val text: String)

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

    /** Keeps the newest read per app; writes only when something changed. Kite's screen also updates the P&L card. */
    fun save(ctx: Context, pkg: String, screen: String, rows: List<String>, ms: Long, hides: Boolean) {
        val body = rows.joinToString("\n")
        val s = store(ctx)
        val old = get(s.getString(pkg, null))
        if (old != null && old.text == body && old.screen == screen && old.hides == hides) return
        val json = JSONObject().put("at", System.currentTimeMillis()).put("screen", screen).put("ms", ms).put("hides", hides).put("text", body)
        s.edit().putString(pkg, json.toString()).apply()
        if (pkg == KITE) Glance.todayPnl(rows, labelOnly = true)?.let { kite(ctx, it) }
    }

    private fun get(raw: String?): Read? = raw?.let {
        runCatching { JSONObject(it).run { Read(getLong("at"), optString("screen"), optLong("ms"), optBoolean("hides"), optString("text")) } }.getOrNull()
    }

    /** Last read per app (older-format entries are skipped). */
    fun all(ctx: Context): Map<String, Read> = store(ctx).all.mapNotNull { (k, v) -> get(v as? String)?.let { k to it } }.toMap()

    fun wipe(ctx: Context) = store(ctx).edit().clear().apply()

    /** The Kite card's figure, from his widget or his Kite screen; "updated" is when the figure last changed. */
    fun kite(ctx: Context, pnl: Glance.Money) {
        val p = boo(ctx)
        if (pnl.text == p.getString("kiteText", null)) return
        p.edit().putString("kiteText", pnl.text).putBoolean("kiteUp", pnl.up).putLong("kiteAt", System.currentTimeMillis()).apply()
    }
}
