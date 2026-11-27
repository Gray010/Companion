package com.gray010.companion

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** Renders screens as PNGs under build/screens (synthetic data) so the design can be checked without a phone. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w384dp-h832dp-xxhdpi") // S23 Ultra at its default FHD+ resolution
class ScreenshotTest {
    @get:Rule val compose = createComposeRule()

    private fun icon(color: Int): ImageBitmap {
        val b = Bitmap.createBitmap(96, 96, Bitmap.Config.ARGB_8888)
        Canvas(b).drawRoundRect(0f, 0f, 96f, 96f, 24f, 24f, Paint().apply { this.color = color; isAntiAlias = true })
        return b.asImageBitmap()
    }

    private val wa = icon(0xFF25D366.toInt())
    private val kite = icon(0xFFFF5722.toInt())
    private val amazon = icon(0xFFFF9900.toInt())
    private val tg = icon(0xFF2AABEE.toInt())

    private fun items(vararg t: Pair<String, String>) = t.map { HaloItem(it.first, it.second, "12 min ago") }

    private val busy = GlanceState(
        line = "Since 2:10 pm: WhatsApp and 3 others, 9 things. Plus 2 tasks you forgot. Kite's green.",
        halos = listOf(
            Halo("wa", "WhatsApp", wa, androidx.compose.ui.graphics.Color(0xFF3DF08A), items("Mom" to "Call me after clinic", "Tutors group" to "Rahul: batch timing?", "Mom" to "Bring dahi", "Priya" to "Sent the fees list", "Tutors group" to "Neha: ok")),
            Halo("kite", "Kite", kite, androidx.compose.ui.graphics.Color(0xFF4BE08F), items("Order executed" to "Bought 5 HDFCBANK @ 1,642.10"), hasWidget = true, note = "Today +₹1,240.50"),
            Halo("amz", "Amazon", amazon, androidx.compose.ui.graphics.Color(0xFFFFB13D), items("Arriving today" to "Probe covers, by 8 pm")),
            Halo("tg", "Telegram", tg, androidx.compose.ui.graphics.Color(0xFF5CC8FF), items("Screener" to "3 new breakouts: TATAPOWER, IRCTC, LT", "Screener" to "RSI alert: INFY")),
            Halo("tasks", "Tasks", null, BooBlue, items("Renew clinic license" to "", "Reply to tutor applications" to ""), HaloKind.Tasks),
        ),
        upNext = listOf(UpNextApp("kite", "Kite", kite), UpNextApp("wa", "WhatsApp", wa), UpNextApp("amz", "Amazon", amazon), UpNextApp("tg", "Telegram", tg)),
        usageAccess = true,
    )

    @Test fun glanceBusy() {
        compose.setContent { GlanceScreen(busy, Mood.Happy, "Boo", GlanceActions(), reduceMotion = true) } // static frame = the settled layout
        compose.onRoot().captureRoboImage("build/screens/glance-busy.png")
    }

    @Test fun glanceOverflow() {
        val extra = listOf(
            Halo("gm", "Gmail", icon(0xFFEA4335.toInt()), androidx.compose.ui.graphics.Color(0xFFFF6B5E), items("ADA" to "Standards of Care 2027 published")),
            Halo("cal", "Calendar", icon(0xFF4285F4.toInt()), androidx.compose.ui.graphics.Color(0xFF7FB0FF), items("Lecture" to "Saturday 10:00")),
        )
        compose.setContent { GlanceScreen(GlanceState(busy.line, busy.halos + extra, busy.upNext, true), Mood.Happy, "Boo", GlanceActions(), reduceMotion = true) }
        compose.onRoot().captureRoboImage("build/screens/glance-overflow.png")
    }

    @Test fun brief() {
        val state = BriefState(
            greeting = "Good evening!",
            booLine = "Since 2:10 pm: 9 things. Kite's green, Mom's waiting.",
            updates = listOf(
                BriefUpdate("WhatsApp", wa, androidx.compose.ui.graphics.Color(0xFF3DF08A), "Mom", "Call me after clinic", 3),
                BriefUpdate("Telegram", tg, androidx.compose.ui.graphics.Color(0xFF5CC8FF), "Screener", "3 breakouts: TATAPOWER, IRCTC, LT", 2),
                BriefUpdate("Amazon", amazon, androidx.compose.ui.graphics.Color(0xFFFFB13D), "Arriving today", "Probe covers, by 8 pm", 1),
            ),
            pnl = com.gray010.companion.brain.Glance.Money("+₹1,240.50", up = true),
            reminders = listOf(BriefReminder("Call the lab", "5:00 pm"), BriefReminder("Renew clinic license", null)),
            tip = "Clinic's done. Reply to Mom before Kite eats your evening.",
        )
        compose.setContent { BriefScreen(state, "Boo", BriefActions(), reduceMotion = true) }
        compose.onRoot().captureRoboImage("build/screens/brief.png")
    }

    @Test fun glanceQuiet() {
        compose.setContent { GlanceScreen(GlanceState("All quiet. Go touch grass.", emptyList(), emptyList(), usageAccess = false), Mood.Chill, "Boo", GlanceActions()) }
        compose.onRoot().captureRoboImage("build/screens/glance-quiet.png")
    }
}
