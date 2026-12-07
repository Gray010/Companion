package com.gray010.companion

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.gray010.companion.brain.Rules
import kotlinx.coroutines.delay

/**
 * Boo's own app screen: opens full screen like any other app (app icon, "Open" in the HUD, reminders).
 * The quick look over other apps is the HUD (Hud.kt). Missing permissions show as rows at the top, so the first open doubles as setup.
 */
class GlanceActivity : ComponentActivity() {

    private val prefs by lazy { getSharedPreferences("boo", Context.MODE_PRIVATE) }
    private val feed by lazy { Feed(this, ::start) {} }
    private val actions by lazy { Actions(applicationContext) }

    private var state by mutableStateOf(CatchUpState(null, null, emptyList(), emptyList(), false))
    private var tab by mutableStateOf(Tab.All)
    private var name by mutableStateOf("Boo")
    private var reply by mutableStateOf<Reply?>(null)
    private var lastCommand = ""
    private var pendingWidget: Pair<String, Int>? = null // (package, widget id) while he approves/configures it

    private val bindWidget = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { r ->
        val (pkg, id) = pendingWidget ?: return@registerForActivityResult
        if (r.resultCode == RESULT_OK) configureOrKeep(pkg, id) else { feed.host.deleteAppWidgetId(id); pendingWidget = null }
    }

    // A command needed a runtime permission: ask, then retry the same command once.
    private val permission = registerForActivityResult(ActivityResultContracts.RequestPermission()) { ok ->
        reply = if (ok) actions.run(Rules.parse(lastCommand)) else Reply("Fine. Can't do it without that though.", Mood.Sassy)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(SystemBarStyle.dark(android.graphics.Color.TRANSPARENT), SystemBarStyle.dark(android.graphics.Color.TRANSPARENT))
        super.onCreate(savedInstanceState)
        fromIntent(intent)
        feed.attachWidgets()
        setContent {
            Box(Modifier.fillMaxSize().background(SheetBg)) {
                CatchUp(
                    state, tab, { tab = it }, reply, name,
                    CatchUpActions(
                        clear = { feed.clear(); state = load() },
                        taskDone = { feed.taskDone(it); state = load() },
                        send = ::send,
                        pick = { reply = Reply(it.run(), Mood.Happy) },
                        cancel = { reply = Reply("Cancelled. Nothing happened.") },
                    ),
                    Modifier.statusBarsPadding().navigationBarsPadding().imePadding().fillMaxSize(),
                    handle = false,
                    settings = { startActivity(Intent(this@GlanceActivity, SettingsActivity::class.java)) },
                )
            }
            LaunchedEffect(reply) {
                val r = reply ?: return@LaunchedEffect
                r.needs?.let { permission.launch(it) }
                if (r.confirm.isNotEmpty()) { delay(10_000); reply = Reply("Cancelled. Nothing happened.") }
            }
        }
    }

    override fun onNewIntent(intent: Intent) { super.onNewIntent(intent); fromIntent(intent) }

    /** "tab" picks a tab; "cmd" is a command the HUD couldn't finish (it needed a permission only an app screen can ask for). */
    private fun fromIntent(i: Intent) {
        i.getStringExtra("tab")?.let { t -> Tab.entries.firstOrNull { it.name.equals(t, ignoreCase = true) }?.let { tab = it } }
        i.getStringExtra("cmd")?.let { i.removeExtra("cmd"); send(it) }
    }

    override fun onStart() { super.onStart(); feed.host.startListening() }
    override fun onStop() { super.onStop(); feed.host.stopListening() } // widgets stop updating while hidden: battery

    override fun onResume() {
        super.onResume()
        BooNotifications.instance?.refreshFloater() // he may have just granted "Appear on top"
        feed.refreshNext()
        name = prefs.getString("name", "Boo") ?: "Boo" // he may have renamed him in Settings
        state = load()
        // Widgets may deliver their content a moment after the host starts listening; read again once.
        window.decorView.postDelayed({ if (!isFinishing) state = load() }, 1500)
    }

    private fun load() = feed.load(addKite = { addWidget(Feed.KITE) })

    private fun send(text: String) {
        lastCommand = text
        reply = actions.run(Rules.parse(text))
        state = load() // "add task …" lands in the list right away
    }

    private fun start(i: Intent) = runCatching { startActivity(i) }.isSuccess

    // ---- hosted widget (Kite's P&L, read off-screen, never shown) ----

    private fun addWidget(pkg: String) {
        val provider = feed.widgets.installedProviders.firstOrNull { it.provider.packageName == pkg }?.provider ?: return
        val id = feed.host.allocateAppWidgetId()
        pendingWidget = pkg to id
        if (feed.widgets.bindAppWidgetIdIfAllowed(id, provider)) configureOrKeep(pkg, id)
        else bindWidget.launch(
            Intent(android.appwidget.AppWidgetManager.ACTION_APPWIDGET_BIND)
                .putExtra(android.appwidget.AppWidgetManager.EXTRA_APPWIDGET_ID, id)
                .putExtra(android.appwidget.AppWidgetManager.EXTRA_APPWIDGET_PROVIDER, provider),
        )
    }

    private fun configureOrKeep(pkg: String, id: Int) {
        if (feed.widgets.getAppWidgetInfo(id)?.configure != null) {
            @Suppress("DEPRECATION") feed.host.startAppWidgetConfigureActivityForResult(this, id, 0, CONFIGURE, null)
        } else keepWidget(pkg, id)
    }

    @Deprecated("Widget configure screens only report back through onActivityResult.")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        @Suppress("DEPRECATION") super.onActivityResult(requestCode, resultCode, data)
        if (requestCode != CONFIGURE) return
        val (pkg, id) = pendingWidget ?: return
        if (resultCode == RESULT_OK) keepWidget(pkg, id) else { feed.host.deleteAppWidgetId(id); pendingWidget = null }
    }

    private fun keepWidget(pkg: String, id: Int) {
        prefs.getInt("widget:$pkg", 0).takeIf { it != 0 && it != id }?.let(feed.host::deleteAppWidgetId)
        prefs.edit().putInt("widget:$pkg", id).apply()
        feed.widgets.getAppWidgetInfo(id)?.let { feed.readers[pkg] = feed.host.createView(applicationContext, id, it) }
        pendingWidget = null
        state = load()
    }

    private companion object { const val CONFIGURE = 41 }
}
