package com.gray010.companion

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.github.takahirom.roborazzi.captureRoboImage
import com.gray010.companion.brain.Glance.Section
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Renders the catch-up as PNGs under build/screens with the mockup's own sample data, in the mockup's frame
 * (412x915 at 2x), so the build can be laid next to docs/mockups/C-bottom-sheet.png without a phone.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w412dp-h915dp-xhdpi")
class ScreenshotTest {
    @get:Rule val compose = createComposeRule()

    /** The comp's placeholder tiles: a coloured square with the app's letter. */
    private fun tile(color: Int, letter: String): ImageBitmap {
        val b = Bitmap.createBitmap(64, 64, Bitmap.Config.ARGB_8888)
        val c = Canvas(b)
        c.drawColor(color)
        c.drawText(letter, 32f, 42f, Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = 0xFFFFFFFF.toInt(); textSize = 28f; textAlign = Paint.Align.CENTER; typeface = Typeface.DEFAULT_BOLD })
        return b.asImageBitmap()
    }

    private val wa = tile(0xFF25D366.toInt(), "W")
    private val tg = tile(0xFF2AABEE.toInt(), "T")
    private val kiteIcon = tile(0xFFFF5722.toInt(), "K")

    private val comp = CatchUpState(
        since = "2:10 pm",
        kite = Kite("+₹1,240.50", up = true, updated = "4:05 pm"),
        groups = listOf(
            Group(Section.Messages, listOf(
                Line("mom", wa, "Mom", "Call me after clinic", 3, "4:02 pm"),
                Line("scr", tg, "Screener", "3 breakouts: TATAPOWER, IRCTC, LT", 2, "3:41 pm"),
                Line("tut", wa, "Tutors group", "Rahul: batch timing tomorrow?", 4, "3:10 pm"),
            )),
            Group(Section.Money, emptyList()),
            Group(Section.Updates, emptyList()),
        ),
        tasks = listOf(TaskLine("a", "Call the lab", "5:00 pm"), TaskLine("b", "Renew clinic licence", null)),
        tasksFirst = false,
    )

    /** The comp's frame: a blurred light app behind a 62% scrim, the sheet 640dp tall, the floater at y=180. */
    @Composable
    private fun Frame(state: CatchUpState, tab: Tab = Tab.All, reply: Reply? = null, count: Int = 9) {
        Box(Modifier.fillMaxSize().background(Color(0xFFEEF1F5))) {
            Column(Modifier.fillMaxSize().blur(1.5.dp)) {
                Box(Modifier.fillMaxWidth().height(56.dp).background(Color.White))
                repeat(3) { Box(Modifier.padding(horizontal = 14.dp, vertical = 5.dp).fillMaxWidth().height(72.dp).background(Color.White, RoundedCornerShape(12.dp))) }
            }
            Box(Modifier.fillMaxSize().background(Scrim))
            Box(
                Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(640.dp)
                    .border(1.dp, SheetEdge, SheetShape).background(SheetBg, SheetShape),
            ) { CatchUp(state, tab, {}, reply, "Boo", CatchUpActions()) }
            AndroidView(
                factory = { Floater(it).apply { this.count = count } },
                modifier = Modifier.offset(x = (412 - 54 - 12).dp, y = (180 - 12).dp).size(84.dp),
            )
        }
    }

    private fun shot(name: String, content: @Composable () -> Unit) {
        compose.setContent(content)
        compose.onRoot().captureRoboImage("build/screens/$name.png")
    }

    @Test fun sheetLikeComp() = shot("c-sheet") { Frame(comp) }

    @Test fun sheetMessagesTab() = shot("c-messages") { Frame(comp, Tab.Messages) }

    @Test fun firstOpenIsSetup() = shot("c-setup") {
        Frame(
            CatchUpState(null, null, emptyList(), emptyList(), false, setup = listOf(
                Setup("Let me read notifications", "WhatsApp, Kite, Amazon and co. Nothing leaves the phone. Blocked? App info › ⋮ › Allow restricted settings.", false) {},
                Setup("Let me float on your screen", "So you can tap me from any app.", true) {},
            )),
            count = 0,
        )
    }

    @Test fun reminderDueJumpsUp() = shot("c-due") { Frame(CatchUpState(comp.since, comp.kite, comp.groups, comp.tasks, tasksFirst = true)) }

    @Test fun confirmCard() = shot("c-confirm") {
        Frame(comp, reply = Reply("Call who?", confirm = listOf(Option("Call Mom", "+91 98xxx xxx10") { "" }, Option("Call Mom (work)", "+91 11xxx xxx42") { "" })))
    }

    @Test fun moneyTabWithoutWidget() = shot("c-money-setup") { Frame(CatchUpState(null, null, comp.groups, emptyList(), false, addKite = {}, kiteIcon = kiteIcon), Tab.Money) }

    /** The HUD over an app: the small card beside Boo, with Mom's row tapped open (every message + Open). */
    @Test fun hudWithExpandedRow() {
        val mom = Line("mom", wa, "Mom", "Call me after clinic", 3, "4:02 pm", open = {}, full = "Mom: Are you free tonight?\nMom: Papa wants to talk\nMom: Call me after clinic", dismiss = {})
        val state = CatchUpState(comp.since, comp.kite, listOf(Group(Section.Messages, listOf(mom) + comp.groups[0].lines.drop(1).map { Line(it.key, it.icon, it.title, it.text, it.count, it.time, dismiss = {}) })), comp.tasks, false)
        compose.setContent {
            Box(Modifier.fillMaxSize().background(Color(0xFFEEF1F5))) {
                Box(Modifier.fillMaxSize().background(Color(0x4D000000)))
                Box(
                    Modifier.offset(x = (412 - 54 - 6 - 340).dp, y = 140.dp).size(340.dp, 549.dp).clip(RoundedCornerShape(22.dp))
                        .border(1.dp, SheetEdge, RoundedCornerShape(22.dp)).background(SheetBg, RoundedCornerShape(22.dp)),
                ) { CatchUp(state, Tab.All, {}, null, "Boo", CatchUpActions(), handle = false, expand = {}) }
                AndroidView(
                    factory = { Floater(it).apply { this.count = 9 } },
                    modifier = Modifier.offset(x = (412 - 54 - 12).dp, y = (180 - 12).dp).size(84.dp),
                )
            }
        }
        compose.onNodeWithText("Mom").performClick()
        compose.onRoot().captureRoboImage("build/screens/hud.png")
    }

    /** The camera HUD with his setup (docs/mockups/G-setup.json), to lay next to the G mockup. */
    private fun cameraState(busy: Boolean): HudState {
        val am = tile(0xFFE08600.toInt(), "a")
        val apps = listOf(kiteIcon to "Kite", wa to "WhatsApp", tile(0xFFD32F2F.toInt(), "▶") to "YouTube", am to "Amazon", tg to "Telegram").map { (i, l) -> NextApp(l, i) {} }
        val msgs = if (busy) comp.groups[0].lines.map { Line(it.key, it.icon, it.title, it.text, it.count, it.time, dismiss = {}) } else emptyList()
        return HudState(
            warnings = if (busy) listOf("Battery 14%. Charge soon, or I'll go quiet.") else emptyList(),
            line = if (busy) "Since 2:10 pm: Tutors group and 2 others, 9 things. Kite's green." else "All quiet. Go touch grass. Kite's green.",
            messages = msgs,
            coming = Coming("Call the lab", "5:00 pm", "Reminder · in 48 min", 0, {}, {}),
            kite = comp.kite,
            orders = if (busy) listOf(Order("Ultrasound gel, 5 L", com.gray010.companion.brain.Status.Step.Out, "3:20 pm", am, {})) else emptyList(),
            next = apps,
        )
    }

    private fun cameraShot(name: String, busy: Boolean) = shot(name) {
        Box(Modifier.fillMaxSize().background(Color(0xFFECEFF3))) {
            Box(Modifier.fillMaxSize().background(Color(0x33000000)))
            Box(Modifier.padding(start = 8.dp, end = 8.dp, top = 6.dp).fillMaxWidth().height(640.dp)) {
                Column { CameraHud(cameraState(busy), "Boo", null, CatchUpActions(), {}, {}) }
            }
        }
    }

    @Test fun cameraHudBusy() = cameraShot("g-hud-busy", busy = true)

    @Test fun cameraHudQuiet() = cameraShot("g-hud-quiet", busy = false)

    @Test fun allQuiet() = shot("c-quiet") { Frame(CatchUpState(null, null, emptyList(), emptyList(), false), count = 0) }
}
