package com.jarvis.launcher.ui.jarvis

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun ArcReactor(
    size: Dp = 64.dp,
    glowAlpha: Float = 1f,
    primary: Color = Color(0xFF35D6FF),
    secondary: Color = Color(0xFFBFEFFF)
) {
    val transition = rememberInfiniteTransition(label = "reactor")
    val spin by transition.animateFloat(
        initialValue = 0f, targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(6000, easing = LinearEasing), RepeatMode.Restart),
        label = "spin"
    )
    val counterSpin by transition.animateFloat(
        initialValue = 360f, targetValue = 0f,
        animationSpec = infiniteRepeatable(tween(9000, easing = LinearEasing), RepeatMode.Restart),
        label = "counter"
    )
    val pulse by transition.animateFloat(
        initialValue = 0.9f, targetValue = 1.08f,
        animationSpec = infiniteRepeatable(tween(1400), RepeatMode.Reverse),
        label = "pulse"
    )

    Canvas(modifier = Modifier.size(size)) {
        val center = Offset(this.size.width / 2, this.size.height / 2)
        val r = this.size.width / 2 * 0.92f
        val coreR = r * 0.32f * pulse

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(secondary.copy(alpha = 0.9f * glowAlpha), primary.copy(alpha = 0.55f * glowAlpha), Color.Transparent),
                center = center, radius = coreR * 2.2f
            ),
            radius = coreR * 2.2f, center = center
        )
        drawCircle(color = secondary.copy(alpha = glowAlpha), radius = coreR, center = center)
        drawCircle(color = primary.copy(alpha = 0.95f * glowAlpha), radius = r * 0.78f, style = Stroke(width = r * 0.06f))
        rotate(spin, pivot = center) {
            for (i in 0 until 8) {
                val angle = Math.toRadians((i * 45).toDouble())
                val x1 = center.x + cos(angle) * r * 0.82f
                val y1 = center.y + sin(angle) * r * 0.82f
                val x2 = center.x + cos(angle) * r * 0.98f
                val y2 = center.y + sin(angle) * r * 0.98f
                drawLine(primary.copy(alpha = 0.95f * glowAlpha), Offset(x1.toFloat(), y1.toFloat()), Offset(x2.toFloat(), y2.toFloat()), strokeWidth = r * 0.07f, cap = StrokeCap.Round)
            }
        }
        rotate(counterSpin, pivot = center) {
            drawArc(primary.copy(alpha = 0.7f * glowAlpha), startAngle = 20f, sweepAngle = 100f, useCenter = false, style = Stroke(width = r * 0.05f, cap = StrokeCap.Round), size = androidx.compose.ui.geometry.Size(r * 1.56f, r * 1.56f), topLeft = Offset(center.x - r * 0.78f, center.y - r * 0.78f))
            drawArc(secondary.copy(alpha = 0.6f * glowAlpha), startAngle = 200f, sweepAngle = 100f, useCenter = false, style = Stroke(width = r * 0.05f, cap = StrokeCap.Round), size = androidx.compose.ui.geometry.Size(r * 1.56f, r * 1.56f), topLeft = Offset(center.x - r * 0.78f, center.y - r * 0.78f))
        }
    }
}
