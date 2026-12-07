package com.gray010.companion

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp

/** Basic settings: the floater switch, Boo's name, what he reads, and every permission with its state. */
class SettingsActivity : ComponentActivity() {

    private val prefs by lazy { getSharedPreferences("boo", Context.MODE_PRIVATE) }
    private var floater by mutableStateOf(false)
    private var name by mutableStateOf("")
    private var perms by mutableStateOf(emptyList<Pair<Setup, Boolean>>())

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(SystemBarStyle.dark(android.graphics.Color.TRANSPARENT), SystemBarStyle.dark(android.graphics.Color.TRANSPARENT))
        super.onCreate(savedInstanceState)
        name = prefs.getString("name", "Boo") ?: "Boo"
        setContent {
            val focus = LocalFocusManager.current
            Column(Modifier.fillMaxSize().background(SheetBg).safeDrawingPadding().verticalScroll(rememberScrollState())) {
                Text("Settings", style = Title, modifier = Modifier.padding(16.dp).semantics { heading() })

                Heading("BOO")
                Item(Modifier.toggleable(floater, role = Role.Switch, onValueChange = ::switchFloater)) {
                    Column(Modifier.weight(1f)) {
                        Text("Floater", style = RowTitle)
                        Text("$name on the screen edge. Off until he can roam and talk.", style = RowText)
                    }
                    Switch(floater, onCheckedChange = null, colors = SwitchDefaults.colors(checkedTrackColor = Accent, checkedThumbColor = OnAccent))
                }
                Item {
                    Column(Modifier.weight(1f)) {
                        Text("Name", style = RowTitle)
                        BasicTextField(
                            name, { name = it.take(MAX_NAME) }, singleLine = true,
                            textStyle = RowTitle.copy(color = Accent), cursorBrush = SolidColor(Accent),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions { focus.clearFocus(); saveName() },
                            modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
                                .border(1.dp, SegEdge, RoundedCornerShape(10.dp)).padding(horizontal = 12.dp, vertical = 10.dp),
                        )
                    }
                }

                Heading("SCREEN READING")
                Item(Modifier.clickable(onClickLabel = "Open") { startActivity(Intent(this@SettingsActivity, ReadingActivity::class.java)) }) {
                    Column(Modifier.weight(1f)) {
                        Text("What I read", style = RowTitle)
                        Text("Last screen per app, per-app switches, Wipe.", style = RowText)
                    }
                    Text("›", style = RowTitle.copy(color = Accent))
                }

                Heading("PERMISSIONS")
                perms.forEach { (p, on) ->
                    Item(Modifier.clickable(onClickLabel = "Change in Android settings") { p.fix() }) {
                        Column(Modifier.weight(1f)) {
                            Text(p.title, style = RowTitle)
                            Text(p.text, style = RowText)
                        }
                        Text(if (on) "On" else "Off", style = Meta.copy(color = if (on) Accent else Muted))
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        perms = Feed.permissions(this) { runCatching { startActivity(it) }.isSuccess } // he may be back from Android settings
        floater = prefs.getBoolean("floater", false)
        BooNotifications.instance?.refreshFloater()
    }

    override fun onPause() { super.onPause(); saveName() }

    private fun switchFloater(on: Boolean) {
        floater = on
        prefs.edit().putBoolean("floater", on).apply()
        if (on && !Settings.canDrawOverlays(this)) startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
        BooNotifications.instance?.refreshFloater()
    }

    private fun saveName() {
        name = name.trim().ifEmpty { "Boo" }
        prefs.edit().putString("name", name).apply()
    }

    @Composable
    private fun Heading(text: String) = Text(text, style = Label, modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 4.dp).semantics { heading() })

    @Composable
    private fun Item(modifier: Modifier = Modifier, content: @Composable RowScope.() -> Unit) = Column(Modifier.fillMaxWidth().then(modifier)) {
        Row(Modifier.heightIn(min = 60.dp).padding(horizontal = 16.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp), content = content)
        Box(Modifier.fillMaxWidth().height(1.dp).background(Divider))
    }

    private companion object { const val MAX_NAME = 20 }
}
