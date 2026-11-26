package com.gray010.companion

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics

val Cream = Color(0xFFF4EAD8)
val CreamShade = Color(0xFFE3D3B8)
val Sky = Color(0xFF8FCBEF)
val SkyDeep = Color(0xFF4FA3D6)
val Glow = Color(0xFFE6F6FF)
val Ink = Color(0xFF3A3F4B)

/**
 * Boo: a little furry robot cat, drawn in code (no image files, tiny APK).
 * Animations run on Compose's frame clock, which stops when the screen isn't visible, so no battery when hidden.
 */
@Composable
fun Boo(mood: Mood, name: String, modifier: Modifier = Modifier) {
    val t = rememberInfiniteTransition(label = "boo")
    val breathe by t.animateFloat(1f, 1.03f, infiniteRepeatable(tween(1800), RepeatMode.Reverse), label = "breathe")
    val blink by t.animateFloat(
        1f, 1f,
        infiniteRepeatable(keyframes { durationMillis = 4200; 1f at 3900; 0.1f at 4000; 1f at 4150 }),
        label = "blink",
    )
    val sway by t.animateFloat(-1f, 1f, infiniteRepeatable(tween(2400, easing = LinearEasing), RepeatMode.Reverse), label = "sway")

    Canvas(modifier.semantics { contentDescription = "$name, your robot cat, looking ${mood.name.lowercase()}" }) {
        val u = size.minDimension / 100f // drawing units: Boo lives in a 100x100 box
        translate((size.width - 100 * u) / 2, (size.height - 100 * u) / 2) {
            scale(breathe, pivot = Offset(50 * u, 92 * u)) { drawBoo(u, mood, blink, sway) }
        }
    }
}

private fun DrawScope.drawBoo(u: Float, mood: Mood, blink: Float, sway: Float) {
    fun o(x: Float, y: Float) = Offset(x * u, y * u)
    fun s(w: Float, h: Float) = Size(w * u, h * u)

    // tail, swaying
    val tail = Path().apply { moveTo(70 * u, 84 * u); quadraticTo((90 + 4 * sway) * u, 80 * u, (86 + 6 * sway) * u, 60 * u) }
    drawPath(tail, CreamShade, style = Stroke(8 * u, cap = StrokeCap.Round))
    drawCircle(Sky, 3.5f * u, o(86 + 6 * sway, 60f))

    // body + chest panel with a little status light
    drawOval(Cream, o(28f, 58f), s(44f, 34f))
    drawRoundRect(Sky, o(42f, 66f), s(16f, 14f), CornerRadius(4 * u))
    drawCircle(if (mood == Mood.Happy) Glow else SkyDeep, 2.2f * u, o(50f, 73f))
    // paws
    drawOval(CreamShade, o(34f, 86f), s(12f, 7f))
    drawOval(CreamShade, o(54f, 86f), s(12f, 7f))

    // ears with sky-blue inner panels
    val leftEar = Path().apply { moveTo(26 * u, 32 * u); lineTo(30 * u, 8 * u); lineTo(46 * u, 22 * u); close() }
    val rightEar = Path().apply { moveTo(74 * u, 32 * u); lineTo(70 * u, 8 * u); lineTo(54 * u, 22 * u); close() }
    drawPath(leftEar, Cream); drawPath(rightEar, Cream)
    val leftIn = Path().apply { moveTo(31 * u, 26 * u); lineTo(32 * u, 14 * u); lineTo(41 * u, 22 * u); close() }
    val rightIn = Path().apply { moveTo(69 * u, 26 * u); lineTo(68 * u, 14 * u); lineTo(59 * u, 22 * u); close() }
    drawPath(leftIn, Sky); drawPath(rightIn, Sky)

    // antenna, bobbing
    drawLine(SkyDeep, o(50f, 18f), o(50 + 2 * sway, 9f), 1.6f * u, StrokeCap.Round)
    drawCircle(Sky, 3f * u, o(50 + 2 * sway, 8f))

    // fluffy head: a few overlapping circles read as fur
    drawCircle(Cream, 26 * u, o(50f, 40f))
    for ((x, y) in listOf(26f to 44f, 74f to 44f, 32f to 56f, 68f to 56f)) drawCircle(Cream, 7 * u, o(x, y))

    // visor + glowing eyes
    drawRoundRect(SkyDeep, o(31f, 31f), s(38f, 18f), CornerRadius(9 * u))
    val eyeH = 9f * blink * if (mood == Mood.Sassy) 0.45f else 1f // sassy = half-lidded side-eye
    for (x in listOf(38f, 56f)) drawOval(Glow, o(x, 40f - eyeH / 2), s(6f, eyeH.coerceAtLeast(0.8f)))
    if (mood == Mood.Sassy) for (x in listOf(38f, 56f)) drawLine(Ink, o(x - 1, 35f), o(x + 7, 36.5f), 1.4f * u, StrokeCap.Round)

    // cheeks, nose, mouth
    drawCircle(Color(0x66F2A7A7), 3f * u, o(33f, 53f)); drawCircle(Color(0x66F2A7A7), 3f * u, o(67f, 53f))
    drawCircle(Ink, 1.2f * u, o(50f, 52f))
    val mouth = Path().apply {
        moveTo(46 * u, 54 * u)
        if (mood == Mood.Happy) quadraticTo(50 * u, 59 * u, 54 * u, 54 * u)
        else { quadraticTo(48 * u, 56 * u, 50 * u, 54 * u); quadraticTo(52 * u, 56 * u, 54 * u, 54 * u) }
    }
    drawPath(mouth, Ink, style = Stroke(1.2f * u, cap = StrokeCap.Round))
    // whiskers
    for (dy in listOf(-1.5f, 1.5f)) {
        drawLine(CreamShade, o(30f, 52 + dy), o(18f, 50 + 2 * dy), 0.9f * u)
        drawLine(CreamShade, o(70f, 52 + dy), o(82f, 50 + 2 * dy), 0.9f * u)
    }
}
