package com.deploydulupulangnanti.batterycutness

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.vector.PathParser
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

internal val Ink = Color(0xFF392331)
internal val Muted = Color(0xFF745662)
internal val Paper = Color(0xFFFFF8F2)
internal val Accent = Color(0xFF9D315A)
internal val Line = Color(0xFFEEDCD9)
internal val RosePaper = Color(0xFFF9DCE5)
private val outline = Color(0xFF592D43)
private val cream = Color(0xFFFFF3E2)
private val cheek = Color(0xFFEA7D9F)
private val center = Offset(100f, 105f)
private val crisp = Stroke(2.7f, cap = StrokeCap.Round, join = StrokeJoin.Round)

@Composable
internal fun MascotArt(
    mascot: Mascot,
    plugged: Boolean,
    moving: Boolean,
    modifier: Modifier = Modifier,
    scenic: Boolean = false
) {
    val shape = remember(mascot) { mascotShape(mascot) }
    val clock = if (moving) {
        val transition = rememberInfiniteTransition(label = "Mascot loop")
        transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(mascotLoopMillis(plugged), easing = LinearEasing)),
            label = "Movement phase"
        )
    } else null
    Canvas(modifier) {
        drawCompanion(mascot, shape, plugged, clock?.value, scenic)
    }
}

internal fun mascotShape(mascot: Mascot): Path = path(mascot.shape).apply { fillType = PathFillType.EvenOdd }

internal fun mascotLoopMillis(plugged: Boolean): Int = if (plugged) 2400 else 4800

internal fun DrawScope.drawCompanion(
    mascot: Mascot,
    shape: Path,
    plugged: Boolean,
    phase: Float?,
    scenic: Boolean = false
) {
    val fit = min(size.width / 200f, size.height / 200f)
    translate((size.width - 200f * fit) / 2f, (size.height - 200f * fit) / 2f) {
        scale(fit, pivot = Offset.Zero) {
            val seconds = (phase ?: 0.15f) * 2f * PI.toFloat()
            val wave = sin(seconds)
            val quick = sin(seconds * 2f)
            val bounce = max(0f, quick)
            val drift = if (plugged && mascot.motion == Motion.Dash) wave * 13f else wave * 1.5f
            val lift = if (plugged) when (mascot.motion) {
                Motion.Hop -> -20f * bounce
                Motion.Float -> -7f - wave * 10f
                Motion.Dash -> -10f - quick * 5f
                Motion.Twirl -> -8f * bounce
                Motion.Squish -> -6f * bounce
                Motion.Tilt -> -5f * abs(wave)
            } else when (mascot.motion) {
                Motion.Float -> wave * 4.2f
                Motion.Hop -> -max(0f, wave) * 3.5f
                else -> wave * 1.8f
            }
            val angle = if (plugged) when (mascot.motion) {
                Motion.Twirl -> 19f * wave
                Motion.Tilt -> 15f * quick
                Motion.Dash -> 9f * wave
                else -> 3f * wave
            } else if (mascot.motion == Motion.Tilt || mascot.motion == Motion.Twirl) 4f * wave else 1.7f * wave
            val squash = if (plugged && mascot.motion == Motion.Squish) 0.95f + 0.10f * quick else 1f + 0.018f * wave

            if (scenic) drawStage(plugged, seconds)
            drawOval(outline.copy(alpha = 0.11f), Offset(53f + drift / 3f, 171f),
                Size(94f + lift * 0.9f, 10f + lift * -0.1f))
            translate(drift, lift) {
                rotate(angle, center) {
                    scale(2f - squash, squash, center) {
                        drawMascot(shape, mascot, plugged, phase != null && seconds > 5.63f && seconds < 6.05f)
                    }
                }
            }
        }
    }
}

private fun DrawScope.drawStage(plugged: Boolean, phase: Float) {
    drawCircle(cream.copy(alpha = 0.68f), 72f, Offset(100f, 100f))
    drawCircle(outline.copy(alpha = 0.19f), 77f, Offset(100f, 100f), style = Stroke(0.6f))
    val sparks = listOf(Offset(32f, 83f), Offset(167f, 63f), Offset(170f, 143f), Offset(44f, 146f))
    sparks.forEachIndexed { index, position ->
        val height = if (plugged) 5.4f + 3.7f * sin(phase * 2f + index) else 3.2f + index / 3f
        sparkle(position.copy(y = position.y + 4f * cos(phase + index)), height, if (plugged) Accent else cheek)
    }
    if (plugged) {
        repeat(3) { index ->
            val p = ((phase / (2f * PI.toFloat())) + index / 3f) % 1f
            val x = if (index % 2 == 0) 35f - 8f * p else 165f + 9f * p
            drawPath(heart(x, 145f - 94f * p, 4f + p * 2f), cheek.copy(alpha = sin(p * PI.toFloat()).coerceIn(0f, 1f)))
        }
    } else {
        drawCircle(outline.copy(alpha = 0.38f), 1.4f, Offset(39f, 57f))
        drawCircle(outline.copy(alpha = 0.38f), 1.4f, Offset(157f, 157f))
    }
}

private fun DrawScope.drawMascot(shape: Path, mascot: Mascot, plugged: Boolean, blink: Boolean) {
    drawPath(shape, cream, style = Stroke(9f, join = StrokeJoin.Round))
    drawPath(shape, mascot.tint)
    clipPath(shape) {
        drawPath(path("M24 118 Q61 96 102 113 Q143 129 179 92 V184 H24 Z"), cream.copy(alpha = 0.36f))
        drawPath(path("M26 81 Q40 49 82 43 L140 38 Q104 49 92 60 Q59 68 45 86Z"), Color.White.copy(alpha = 0.29f))
        drawDecoration(mascot)
    }
    drawPath(shape, outline, style = crisp)
    val face = when (mascot.id) {
        "moon" -> Offset(81f, 111f)
        "snail" -> Offset(153f, 134f)
        "rocket" -> Offset(100f, 109f)
        "berry" -> Offset(100f, 126f)
        else -> Offset(100f, 120f)
    }
    drawFace(face, plugged, blink, mascot.id == "snail")
}

private fun DrawScope.drawDecoration(mascot: Mascot) {
    val low = outline.copy(alpha = 0.45f)
    when (mascot.detail) {
        Detail.Ears -> {
            when (mascot.id) {
                "mochi" -> {
                    drawPath(path("M61 70 Q49 49 53 34 Q59 27 72 66Z"), cheek)
                    drawPath(path("M127 70 Q137 37 150 33 Q156 39 140 73Z"), cheek)
                }
                "sprinkle" -> drawPath(path("M52 62 L79 80 L57 92Z M148 62 L124 80 L148 93Z M38 125 Q65 106 102 146 Q139 106 166 125 L166 175 H36Z"), cream)
                else -> drawPath(path("M39 104 Q43 84 59 84 Q68 100 50 131 H29Z M146 85 Q159 91 169 106 V137 L149 124Z"), cheek)
            }
        }
        Detail.Stripes -> {
            if (mascot.id == "rainbow") {
                listOf(cream, cheek, Color(0xFFD18CB3)).forEachIndexed { index, color ->
                    val inset = index * 10f
                    drawArc(color, 180f, 180f, false, Offset(49f + inset, 59f + inset),
                        Size(102f - 2f * inset, 100f - 2f * inset), style = Stroke(6f))
                }
            } else {
                drawPath(path("M74 58 Q79 93 84 99 M99 59 V92 M123 59 Q118 89 114 97"), low, style = crisp)
            }
        }
        Detail.Speckles -> {
            listOf(Offset(64f, 90f), Offset(82f, 77f), Offset(123f, 77f), Offset(139f, 94f)).forEachIndexed { index, spot ->
                drawCircle(cream, 3.4f + (index % 2) * 1.6f, spot)
            }
        }
        Detail.Leaf -> {
            drawPath(path("M99 104 Q91 81 80 75 M100 105 Q114 83 128 74"), low, style = crisp)
            drawPath(path("M46 101 Q69 95 83 104 Q63 119 46 101Z M154 100 Q130 96 118 107 Q141 120 154 100Z"), cream.copy(alpha = 0.9f))
        }
        Detail.Frosting -> {
            drawPath(path("M32 83 Q61 73 86 88 Q108 104 129 90 Q153 75 173 86 V42 H34Z"), cream)
            drawPath(path("M61 84 L68 79 M81 62 L87 67 M123 75 L130 69 M144 91 L150 86"), cheek, style = crisp)
        }
        Detail.Petals -> {
            drawCircle(cream.copy(alpha = 0.63f), 32f, Offset(100f, 110f))
            sparkle(Offset(101f, 86f), 5f, low)
        }
        Detail.Crater -> {
            drawCircle(cream.copy(alpha = 0.80f), 13f, Offset(if (mascot.id == "snail") 95f else 99f, 81f))
            drawCircle(low, 2.2f, Offset(95f, 80f))
            drawCircle(cream.copy(alpha = 0.75f), 5f, Offset(65f, 95f))
        }
        Detail.Ribbon -> {
            if (mascot.id == "letter") {
                drawPath(path("M42 77 L100 113 L157 77 M44 153 L78 125 M155 153 L125 125"), low, style = crisp)
            }
            drawPath(heart(100f, if (mascot.id == "letter") 98f else 87f, 10f), cream)
        }
        Detail.Glass -> {
            drawPath(path("M69 94 Q70 76 86 66"), cream, style = Stroke(6f, cap = StrokeCap.Round))
            sparkle(Offset(124f, 92f), 6f, cream)
        }
        Detail.Tag -> {
            drawRoundRect(cream.copy(alpha = 0.84f), Offset(76f, 83f), Size(48f, 24f), CornerRadius(6f))
            drawPath(heart(100f, 95f, 7f), cheek)
            if (mascot.id == "berry") drawLine(low, Offset(58f, 75f), Offset(142f, 75f), 2f)
        }
    }
}

private fun DrawScope.drawFace(at: Offset, plugged: Boolean, blink: Boolean, small: Boolean) {
    translate(at.x, at.y) {
        scale(if (small) .65f else 1f, pivot = Offset.Zero) {
            drawOval(cheek, Offset(-29f, 4f), Size(15f, 7.5f))
            drawOval(cheek, Offset(14f, 4f), Size(15f, 7.5f))
            if (blink || plugged) {
                drawPath(path("M-17 0 Q-13 -7 -9 0 M9 0 Q13 -7 17 0"), outline, style = crisp)
            } else {
                drawOval(outline, Offset(-15f, -5f), Size(5.7f, 8f))
                drawOval(outline, Offset(10f, -5f), Size(5.7f, 8f))
            }
            if (plugged) {
                drawPath(path("M-6 5 Q0 7 6 5 Q5 14 0 14 Q-5 14 -6 5Z"), outline)
                drawOval(cheek, Offset(-2.7f, 9f), Size(5.4f, 3.8f))
            } else {
                drawPath(path("M-4 6 Q0 10 4 6"), outline, style = Stroke(2f, cap = StrokeCap.Round))
            }
        }
    }
}

internal fun path(data: String): Path = PathParser().parsePathString(data).toPath()

internal fun heart(x: Float, y: Float, r: Float) = Path().apply {
    moveTo(x, y + r)
    cubicTo(x - r * 1.9f, y - r * .1f, x - r, y - r * 1.6f, x, y - r * .6f)
    cubicTo(x + r, y - r * 1.6f, x + r * 1.9f, y - r * .1f, x, y + r)
    close()
}

private fun DrawScope.sparkle(at: Offset, radius: Float, tint: Color) {
    val (x, y) = at
    drawPath(Path().apply {
        moveTo(x, y - radius)
        quadraticTo(x + radius * .2f, y - radius * .2f, x + radius, y)
        quadraticTo(x + radius * .2f, y + radius * .2f, x, y + radius)
        quadraticTo(x - radius * .2f, y + radius * .2f, x - radius, y)
        quadraticTo(x - radius * .2f, y - radius * .2f, x, y - radius)
    }, tint)
}
