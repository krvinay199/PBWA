package com.pbwa.app.theme

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Symmetric Bengali Alpana hairline divider with central lotus-diamond motif.
 */
@Composable
fun AlpanaDivider(
    modifier: Modifier = Modifier,
    color: Color = PbwaColors.TempleGold,
    lineAlpha: Float = 0.45f
) {
    Canvas(modifier = modifier.fillMaxWidth().height(16.dp)) {
        val cy = size.height / 2f
        val cx = size.width / 2f
        val gap = 22.dp.toPx()

        drawLine(
            color = color.copy(alpha = lineAlpha),
            start = Offset(0f, cy),
            end = Offset((cx - gap).coerceAtLeast(0f), cy),
            strokeWidth = 1.dp.toPx()
        )
        drawLine(
            color = color.copy(alpha = lineAlpha),
            start = Offset((cx + gap).coerceAtMost(size.width), cy),
            end = Offset(size.width, cy),
            strokeWidth = 1.dp.toPx()
        )

        // Central diamond
        val d = 5.5.dp.toPx()
        val diamond = Path().apply {
            moveTo(cx, cy - d)
            lineTo(cx + d, cy)
            lineTo(cx, cy + d)
            lineTo(cx - d, cy)
            close()
        }
        drawPath(diamond, color = color.copy(alpha = 0.9f))

        // Flanking bindi dots
        val dotOffset = 13.dp.toPx()
        drawCircle(color = color.copy(alpha = 0.75f), radius = 2.dp.toPx(), center = Offset(cx - dotOffset, cy))
        drawCircle(color = color.copy(alpha = 0.75f), radius = 2.dp.toPx(), center = Offset(cx + dotOffset, cy))
    }
}

/**
 * Inspired by traditional Bengali laal-paar (red & gold woven border) sari trim.
 */
@Composable
fun KoraParTrim(
    modifier: Modifier = Modifier,
    primaryColor: Color = PbwaColors.SindoorCrimson,
    accentColor: Color = PbwaColors.TempleGold,
    height: Dp = 8.dp
) {
    Canvas(modifier = modifier.fillMaxWidth().height(height)) {
        val h = size.height
        val w = size.width
        drawRect(color = primaryColor, size = size)
        drawLine(
            color = accentColor.copy(alpha = 0.85f),
            start = Offset(0f, h * 0.22f),
            end = Offset(w, h * 0.22f),
            strokeWidth = 1.dp.toPx()
        )
        drawLine(
            color = accentColor.copy(alpha = 0.85f),
            start = Offset(0f, h * 0.78f),
            end = Offset(w, h * 0.78f),
            strokeWidth = 1.dp.toPx()
        )
        val step = 18.dp.toPx()
        var x = step / 2f
        val d = (h * 0.2f).coerceAtLeast(1.5.dp.toPx())
        while (x < w) {
            val cy = h / 2f
            val path = Path().apply {
                moveTo(x, cy - d)
                lineTo(x + d, cy)
                lineTo(x, cy + d)
                lineTo(x - d, cy)
                close()
            }
            drawPath(path, color = accentColor.copy(alpha = 0.9f))
            x += step
        }
    }
}

/**
 * Delicate radial Alpana mandala watermark for hero banners, auth header, and membership card.
 */
@Composable
fun AlpanaMandalaWatermark(
    modifier: Modifier = Modifier,
    color: Color = PbwaColors.TempleGold,
    alpha: Float = 0.16f,
    petals: Int = 12
) {
    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val radius = size.minDimension / 2f
        val stroke = Stroke(width = 1.2.dp.toPx())
        val drawColor = color.copy(alpha = alpha)

        drawCircle(color = drawColor, radius = radius * 0.96f, center = Offset(cx, cy), style = stroke)
        drawCircle(color = drawColor, radius = radius * 0.74f, center = Offset(cx, cy), style = stroke)
        drawCircle(color = drawColor, radius = radius * 0.42f, center = Offset(cx, cy), style = stroke)
        drawCircle(color = drawColor, radius = radius * 0.12f, center = Offset(cx, cy))

        for (i in 0 until petals) {
            val angleDeg = i * (360f / petals)
            rotate(degrees = angleDeg, pivot = Offset(cx, cy)) {
                val petal = Path().apply {
                    moveTo(cx, cy - radius * 0.42f)
                    quadraticTo(cx + radius * 0.14f, cy - radius * 0.68f, cx, cy - radius * 0.90f)
                    quadraticTo(cx - radius * 0.14f, cy - radius * 0.68f, cx, cy - radius * 0.42f)
                    close()
                }
                drawPath(petal, color = drawColor, style = stroke)
            }
            val rad = (angleDeg + 180f / petals) * PI / 180.0
            val dx = cx + (radius * 0.84f * sin(rad)).toFloat()
            val dy = cy - (radius * 0.84f * cos(rad)).toFloat()
            drawCircle(color = drawColor, radius = radius * 0.028f, center = Offset(dx, dy))
        }
    }
}

/**
 * Compact stylized lotus mark used inside pills, empty states, and cards.
 */
@Composable
fun LotusGlyph(
    modifier: Modifier = Modifier.size(20.dp),
    petalColor: Color = PbwaColors.TempleGold,
    bindiColor: Color = PbwaColors.SindoorCrimson
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val center = Path().apply {
            moveTo(w * 0.5f, h * 0.28f)
            quadraticTo(w * 0.68f, h * 0.55f, w * 0.5f, h * 0.82f)
            quadraticTo(w * 0.32f, h * 0.55f, w * 0.5f, h * 0.28f)
            close()
        }
        drawPath(center, petalColor)

        val right = Path().apply {
            moveTo(w * 0.52f, h * 0.80f)
            quadraticTo(w * 0.65f, h * 0.50f, w * 0.90f, h * 0.52f)
            quadraticTo(w * 0.82f, h * 0.78f, w * 0.52f, h * 0.80f)
            close()
        }
        drawPath(right, petalColor.copy(alpha = 0.82f))

        val left = Path().apply {
            moveTo(w * 0.48f, h * 0.80f)
            quadraticTo(w * 0.35f, h * 0.50f, w * 0.10f, h * 0.52f)
            quadraticTo(w * 0.18f, h * 0.78f, w * 0.48f, h * 0.80f)
            close()
        }
        drawPath(left, petalColor.copy(alpha = 0.82f))

        drawCircle(color = bindiColor, radius = w * 0.08f, center = Offset(w * 0.5f, h * 0.17f))
    }
}
