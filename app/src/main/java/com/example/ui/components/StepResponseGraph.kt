package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.model.MovementType
import com.example.physics.HorologyEngine
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.VermilionBright

/**
 * Compact oscilloscope-style curve plotting the live second-order step response
 * of the selected watch movement so users can visually tune backlash & damping.
 */
@Composable
fun StepResponseGraph(
    movementType: MovementType,
    overshootFactor: Float,
    dampingFactor: Float,
    modifier: Modifier = Modifier,
) {
    val points = remember(movementType, overshootFactor, dampingFactor) {
        HorologyEngine.sampleStepCurve(movementType, overshootFactor, dampingFactor, samples = 56)
    }

    val accentColor = if (movementType == MovementType.SWISS_RAILWAY) VermilionBright else ChampagneGold

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(64.dp),
    ) {
        val topPad = 14.dp.toPx()
        val bottomPad = 10.dp.toPx()
        val usableH = (size.height - topPad - bottomPad).coerceAtLeast(1f)
        val targetY = topPad + usableH * 0.28f // Y coordinate representing 1.0 settled target
        val baselineY = size.height - bottomPad

        // Dashed settled target line (1.0)
        drawLine(
            color = Color.White.copy(alpha = 0.22f),
            start = Offset(0f, targetY),
            end = Offset(size.width, targetY),
            strokeWidth = 1.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f),
        )

        // Baseline (0.0)
        drawLine(
            color = Color.White.copy(alpha = 0.10f),
            start = Offset(0f, baselineY),
            end = Offset(size.width, baselineY),
            strokeWidth = 1.dp.toPx(),
        )

        if (points.size < 2) return@Canvas

        val linePath = Path()
        val fillPath = Path()

        val scaleY = baselineY - targetY
        points.forEachIndexed { idx, v ->
            val x = (idx.toFloat() / (points.size - 1)) * size.width
            val y = (baselineY - v * scaleY).coerceIn(4f, size.height - 2f)
            if (idx == 0) {
                linePath.moveTo(x, y)
                fillPath.moveTo(x, baselineY)
                fillPath.lineTo(x, y)
            } else {
                linePath.lineTo(x, y)
                fillPath.lineTo(x, y)
            }
        }
        fillPath.lineTo(size.width, baselineY)
        fillPath.close()

        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(
                colors = listOf(accentColor.copy(alpha = 0.28f), Color.Transparent),
                startY = topPad,
                endY = baselineY,
            ),
        )

        drawPath(
            path = linePath,
            color = accentColor,
            style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round),
        )
    }
}
