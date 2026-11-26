package com.gray010.companion

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics

val SkyDeep = Color(0xFF4FA3D6)
val Ink = Color(0xFF3A3F4B)
private val Visor = Color(0xFF60ACD6) // visor colour right around the eyes
private val Glow = Color(0xFFBFEFFF)

// Where things sit on boo.webp, as fractions of the image (measured from his art).
private class Spot(val x: Float, val y: Float, val w: Float, val h: Float)
private val EyeL = Spot(0.285f, 0.388f, 0.081f, 0.084f)
private val EyeR = Spot(0.550f, 0.373f, 0.079f, 0.094f)
private val Antenna = Offset(0.432f, 0.063f)
private val TailTip = Offset(0.852f, 0.643f)
private val Chest = Offset(0.460f, 0.697f)

/**
 * Boo, from his generated art (res/drawable-nodpi/boo.webp), with code animation on top:
 * breathing, a slight sway, blinking, sassy half-lids and glowing antenna/tail/chest lights.
 * Animations run on Compose's frame clock, which stops when the screen isn't visible, so no battery when hidden.
 */
@Composable
fun Boo(mood: Mood, name: String, modifier: Modifier = Modifier) {
    val t = rememberInfiniteTransition(label = "boo")
    val breathe by t.animateFloat(1f, 1.02f, infiniteRepeatable(tween(1800), RepeatMode.Reverse), label = "breathe")
    val sway by t.animateFloat(-1.2f, 1.2f, infiniteRepeatable(tween(2600), RepeatMode.Reverse), label = "sway")
    val glow by t.animateFloat(0.35f, 0.9f, infiniteRepeatable(tween(1400), RepeatMode.Reverse), label = "glow")
    val blink by t.animateFloat(
        0f, 0f,
        infiniteRepeatable(keyframes { durationMillis = 4200; 0f at 3900; 1f at 4000; 0f at 4150 }),
        label = "blink",
    )
    // Sassy = half-closed lids; eases in and out instead of snapping.
    val lid by animateFloatAsState(if (mood == Mood.Sassy) 0.45f else 0f, tween(300), label = "lid")
    val glowBoost = if (mood == Mood.Happy) 1.3f else 1f

    Box(
        modifier
            .semantics { contentDescription = "$name, your robot cat, looking ${mood.name.lowercase()}" }
            .graphicsLayer {
                scaleY = breathe
                rotationZ = sway
                transformOrigin = TransformOrigin(0.5f, 1f)
            },
    ) {
        Image(painterResource(R.drawable.boo), contentDescription = null, modifier = Modifier.matchParentSize())
        Canvas(Modifier.matchParentSize()) {
            for (p in listOf(Antenna, TailTip, Chest)) glowAt(p, glow * glowBoost)
            val closed = maxOf(blink, lid)
            if (closed > 0f) { lidOver(EyeL, closed); lidOver(EyeR, closed) }
        }
    }
}

private fun DrawScope.glowAt(p: Offset, strength: Float) {
    val c = Offset(p.x * size.width, p.y * size.height)
    val r = size.minDimension * 0.07f
    drawCircle(Brush.radialGradient(listOf(Glow.copy(alpha = (0.55f * strength).coerceAtMost(1f)), Color.Transparent), c, r), r, c)
}

/** Covers the top [closed] fraction of an eye with visor colour (1 = shut), and draws a glowing lash line at the lid's edge. */
private fun DrawScope.lidOver(e: Spot, closed: Float) {
    val pad = size.width * 0.012f
    val left = e.x * size.width - pad
    val top = e.y * size.height - pad
    val w = e.w * size.width + 2 * pad
    val full = e.h * size.height + 2 * pad
    val h = full * closed
    drawRoundRect(Visor, Offset(left, top), Size(w, h), CornerRadius(w / 2.5f))
    val edge = top + minOf(h - pad * 0.6f, full * 0.62f) // fully shut: lash sits mid-eye, not under it
    drawLine(Glow, Offset(left + pad, edge), Offset(left + w - pad, edge), strokeWidth = pad * 0.9f, cap = StrokeCap.Round)
}
