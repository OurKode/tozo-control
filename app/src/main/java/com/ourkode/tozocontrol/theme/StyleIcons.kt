package com.ourkode.tozocontrol.theme

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

enum class UiIcon {
    CONTROLS,
    EQUALIZER,
    SETTINGS,
    BACK,
    CHEVRON_RIGHT,
    APPEARANCE,
    BEHAVIOR,
    UPDATES,
    DEBUG,
    ABOUT,
    ANC,
    TRANSPARENCY,
    WIND,
    LEISURE,
    NORMAL,
    GAME,
    BLUETOOTH
}

/**
 * Authored on one 20dp stroke grid so navigation, settings hubs, and mode
 * buttons share identical optical weight without extra icon libraries.
 */
@Composable
fun UiVectorIcon(
    icon: UiIcon,
    color: Color,
    modifier: Modifier = Modifier,
    squareCaps: Boolean = false
) {
    val cap = if (squareCaps) StrokeCap.Square else StrokeCap.Round
    val join = if (squareCaps) StrokeJoin.Miter else StrokeJoin.Round
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val s = 1.75.dp.toPx()
        val stroke = Stroke(width = s, cap = cap, join = join)

        when (icon) {
            UiIcon.CONTROLS -> {
                val ys = listOf(h * 0.24f, h * 0.50f, h * 0.76f)
                val knobs = listOf(w * 0.34f, w * 0.68f, w * 0.44f)
                val k = 5.4.dp.toPx()
                val g = k / 2f
                ys.forEachIndexed { i, y ->
                    val kx = knobs[i]
                    drawLine(color, Offset(w * 0.1f, y), Offset((kx - g).coerceAtLeast(w * 0.1f), y), s, cap)
                    drawLine(color, Offset((kx + g).coerceAtMost(w * 0.9f), y), Offset(w * 0.9f, y), s, cap)
                    if (squareCaps) {
                        drawRect(color, Offset(kx - g, y - g), Size(k, k), style = stroke)
                    } else {
                        drawCircle(color, g, Offset(kx, y), style = stroke)
                    }
                }
            }
            UiIcon.EQUALIZER -> {
                val xs = listOf(0.16f, 0.33f, 0.50f, 0.67f, 0.84f)
                val tops = listOf(0.42f, 0.18f, 0.52f, 0.30f, 0.46f)
                val bottom = h * 0.82f
                xs.forEachIndexed { i, x ->
                    drawLine(color, Offset(w * x, h * tops[i]), Offset(w * x, bottom), 2.1.dp.toPx(), cap)
                }
                drawLine(color, Offset(w * 0.1f, bottom), Offset(w * 0.9f, bottom), s, cap)
            }
            UiIcon.SETTINGS -> {
                val body = w * 0.56f
                val left = (w - body) / 2f
                val top = (h - body) / 2f
                val cx = w / 2f
                val cy = h / 2f
                if (squareCaps) {
                    drawRect(color, Offset(left, top), Size(body, body), style = stroke)
                    val t = 3.dp.toPx()
                    val to = t / 2f
                    drawRect(color, Offset(cx - to, top - to), Size(t, t))
                    drawRect(color, Offset(cx - to, top + body - to), Size(t, t))
                    drawRect(color, Offset(left - to, cy - to), Size(t, t))
                    drawRect(color, Offset(left + body - to, cy - to), Size(t, t))
                    val hub = 5.dp.toPx()
                    drawRect(color, Offset(cx - hub / 2f, cy - hub / 2f), Size(hub, hub), style = stroke)
                } else {
                    drawCircle(color, w * 0.28f, Offset(cx, cy), style = stroke)
                    drawCircle(color, w * 0.11f, Offset(cx, cy), style = stroke)
                    val r1 = w * 0.29f
                    val r2 = w * 0.42f
                    listOf(
                        Offset(cx, cy - r1) to Offset(cx, cy - r2),
                        Offset(cx, cy + r1) to Offset(cx, cy + r2),
                        Offset(cx - r1, cy) to Offset(cx - r2, cy),
                        Offset(cx + r1, cy) to Offset(cx + r2, cy)
                    ).forEach { (a, b) -> drawLine(color, a, b, 2.dp.toPx(), cap) }
                }
            }
            UiIcon.BACK -> {
                val path = Path().apply {
                    moveTo(w * 0.62f, h * 0.20f)
                    lineTo(w * 0.28f, h * 0.50f)
                    lineTo(w * 0.62f, h * 0.80f)
                }
                drawPath(path, color, style = stroke)
                drawLine(color, Offset(w * 0.30f, h * 0.50f), Offset(w * 0.82f, h * 0.50f), s, cap)
            }
            UiIcon.CHEVRON_RIGHT -> {
                val path = Path().apply {
                    moveTo(w * 0.36f, h * 0.22f)
                    lineTo(w * 0.66f, h * 0.50f)
                    lineTo(w * 0.36f, h * 0.78f)
                }
                drawPath(path, color, style = stroke)
            }
            UiIcon.APPEARANCE -> {
                val p = w * 0.14f
                val rw = w * 0.72f
                val rh = h * 0.72f
                if (squareCaps) {
                    drawRect(color, Offset(p, p), Size(rw, rh), style = stroke)
                } else {
                    drawRoundRect(color, Offset(p, p), Size(rw, rh), CornerRadius(3.dp.toPx()), style = stroke)
                }
                drawLine(color, Offset(w * 0.5f, p), Offset(w * 0.5f, p + rh), s, cap)
                drawRect(color, Offset(w * 0.5f, p), Size(rw / 2f, rh / 2f))
            }
            UiIcon.BEHAVIOR -> {
                drawLine(color, Offset(w * 0.16f, h * 0.30f), Offset(w * 0.84f, h * 0.30f), s, cap)
                drawLine(color, Offset(w * 0.16f, h * 0.70f), Offset(w * 0.84f, h * 0.70f), s, cap)
                val box = 4.6.dp.toPx()
                if (squareCaps) {
                    drawRect(color, Offset(w * 0.30f - box / 2f, h * 0.30f - box / 2f), Size(box, box))
                    drawRect(color, Offset(w * 0.68f - box / 2f, h * 0.70f - box / 2f), Size(box, box))
                } else {
                    drawCircle(color, box / 2f, Offset(w * 0.30f, h * 0.30f))
                    drawCircle(color, box / 2f, Offset(w * 0.68f, h * 0.70f))
                }
            }
            UiIcon.UPDATES -> {
                drawLine(color, Offset(w * 0.50f, h * 0.16f), Offset(w * 0.50f, h * 0.64f), s, cap)
                val arrow = Path().apply {
                    moveTo(w * 0.30f, h * 0.46f)
                    lineTo(w * 0.50f, h * 0.66f)
                    lineTo(w * 0.70f, h * 0.46f)
                }
                drawPath(arrow, color, style = stroke)
                val tray = Path().apply {
                    moveTo(w * 0.18f, h * 0.68f)
                    lineTo(w * 0.18f, h * 0.82f)
                    lineTo(w * 0.82f, h * 0.82f)
                    lineTo(w * 0.82f, h * 0.68f)
                }
                drawPath(tray, color, style = stroke)
            }
            UiIcon.DEBUG -> {
                val body = Size(w * 0.44f, h * 0.48f)
                val left = (w - body.width) / 2f
                val top = h * 0.30f
                if (squareCaps) {
                    drawRect(color, Offset(left, top), body, style = stroke)
                } else {
                    drawRoundRect(color, Offset(left, top), body, CornerRadius(4.dp.toPx()), style = stroke)
                }
                drawLine(color, Offset(w * 0.36f, h * 0.20f), Offset(w * 0.44f, top), s, cap)
                drawLine(color, Offset(w * 0.64f, h * 0.20f), Offset(w * 0.56f, top), s, cap)
                drawLine(color, Offset(w * 0.14f, h * 0.48f), Offset(left, h * 0.48f), s, cap)
                drawLine(color, Offset(left + body.width, h * 0.48f), Offset(w * 0.86f, h * 0.48f), s, cap)
                drawLine(color, Offset(w * 0.16f, h * 0.68f), Offset(left, h * 0.64f), s, cap)
                drawLine(color, Offset(left + body.width, h * 0.64f), Offset(w * 0.84f, h * 0.68f), s, cap)
            }
            UiIcon.ABOUT -> {
                val cx = w / 2f
                val cy = h / 2f
                if (squareCaps) {
                    drawRect(color, Offset(w * 0.14f, h * 0.14f), Size(w * 0.72f, h * 0.72f), style = stroke)
                } else {
                    drawCircle(color, w * 0.38f, Offset(cx, cy), style = stroke)
                }
                drawLine(color, Offset(cx, h * 0.46f), Offset(cx, h * 0.72f), s, cap)
                drawCircle(color, 1.3.dp.toPx(), Offset(cx, h * 0.32f))
            }
            UiIcon.ANC -> {
                // Shielded acoustic barrier with muted slash
                val path = Path().apply {
                    moveTo(w * 0.50f, h * 0.14f)
                    lineTo(w * 0.82f, h * 0.28f)
                    lineTo(w * 0.76f, h * 0.66f)
                    lineTo(w * 0.50f, h * 0.86f)
                    lineTo(w * 0.24f, h * 0.66f)
                    lineTo(w * 0.18f, h * 0.28f)
                    close()
                }
                drawPath(path, color, style = stroke)
                drawLine(color, Offset(w * 0.36f, h * 0.50f), Offset(w * 0.64f, h * 0.50f), s, cap)
            }
            UiIcon.TRANSPARENCY -> {
                // Open acoustic rings passing through
                drawCircle(color, w * 0.12f, Offset(w * 0.50f, h * 0.50f))
                drawArc(color, -60f, 120f, false, Offset(w * 0.20f, h * 0.20f), Size(w * 0.60f, h * 0.60f), style = stroke)
                drawArc(color, 120f, 120f, false, Offset(w * 0.20f, h * 0.20f), Size(w * 0.60f, h * 0.60f), style = stroke)
            }
            UiIcon.WIND -> {
                val p1 = Path().apply {
                    moveTo(w * 0.14f, h * 0.36f)
                    lineTo(w * 0.68f, h * 0.36f)
                    lineTo(w * 0.78f, h * 0.26f)
                }
                val p2 = Path().apply {
                    moveTo(w * 0.14f, h * 0.56f)
                    lineTo(w * 0.82f, h * 0.56f)
                }
                val p3 = Path().apply {
                    moveTo(w * 0.22f, h * 0.74f)
                    lineTo(w * 0.60f, h * 0.74f)
                    lineTo(w * 0.70f, h * 0.84f)
                }
                drawPath(p1, color, style = stroke)
                drawPath(p2, color, style = stroke)
                drawPath(p3, color, style = stroke)
            }
            UiIcon.LEISURE -> {
                // Calm level wave
                drawLine(color, Offset(w * 0.14f, h * 0.50f), Offset(w * 0.32f, h * 0.34f), s, cap)
                drawLine(color, Offset(w * 0.32f, h * 0.34f), Offset(w * 0.50f, h * 0.50f), s, cap)
                drawLine(color, Offset(w * 0.50f, h * 0.50f), Offset(w * 0.68f, h * 0.66f), s, cap)
                drawLine(color, Offset(w * 0.68f, h * 0.66f), Offset(w * 0.86f, h * 0.50f), s, cap)
            }
            UiIcon.NORMAL -> {
                // Neutral baseline
                drawLine(color, Offset(w * 0.18f, h * 0.50f), Offset(w * 0.82f, h * 0.50f), s, cap)
                drawCircle(color, w * 0.10f, Offset(w * 0.50f, h * 0.50f), style = stroke)
            }
            UiIcon.GAME -> {
                // Minimal controller D-pad + action dots
                val body = Size(w * 0.78f, h * 0.48f)
                val left = w * 0.11f
                val top = h * 0.26f
                if (squareCaps) {
                    drawRect(color, Offset(left, top), body, style = stroke)
                } else {
                    drawRoundRect(color, Offset(left, top), body, CornerRadius(6.dp.toPx()), style = stroke)
                }
                drawLine(color, Offset(w * 0.32f, h * 0.40f), Offset(w * 0.32f, h * 0.60f), s, cap)
                drawLine(color, Offset(w * 0.22f, h * 0.50f), Offset(w * 0.42f, h * 0.50f), s, cap)
                drawCircle(color, 1.4.dp.toPx(), Offset(w * 0.66f, h * 0.46f))
                drawCircle(color, 1.4.dp.toPx(), Offset(w * 0.75f, h * 0.54f))
            }
            UiIcon.BLUETOOTH -> {
                val path = Path().apply {
                    moveTo(w * 0.30f, h * 0.32f)
                    lineTo(w * 0.70f, h * 0.68f)
                    lineTo(w * 0.50f, h * 0.84f)
                    lineTo(w * 0.50f, h * 0.16f)
                    lineTo(w * 0.70f, h * 0.32f)
                    lineTo(w * 0.30f, h * 0.68f)
                }
                drawPath(path, color, style = stroke)
            }
        }
    }
}
