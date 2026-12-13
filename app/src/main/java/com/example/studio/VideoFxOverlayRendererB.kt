package com.example.studio

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.MotionCoral
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

internal fun DrawScope.drawVideoFxPartB(
    type: EffectType,
    p: Float,
    k: Float
): Boolean {
    val w = size.width
    val h = size.height
    val m = minOf(w, h)

    when (type) {
        // ==================== 6. FRAME & CINEMA (10) ====================
        EffectType.VIGNETTE_PULSE -> {
            val pulse = 0.55f + 0.45f * sin(p * 2f * PI.toFloat())
            drawRect(
                Brush.radialGradient(
                    listOf(Color.Transparent, Color.Black.copy(alpha = (0.45f + 0.38f * pulse) * k)),
                    Offset(w * 0.5f, h * 0.5f),
                    maxOf(w, h) * (0.68f - 0.14f * pulse)
                )
            )
        }

        EffectType.CINEMA_LETTERBOX -> {
            val barH = h * (0.14f + 0.03f * sin(p * 2f * PI.toFloat())) * k
            drawRect(Color.Black, Offset.Zero, Size(w, barH))
            drawRect(Color.Black, Offset(0f, h - barH), Size(w, barH))
        }

        EffectType.PILLAR_FRAME -> {
            val barW = w * 0.12f * k
            drawRect(Color(0xFF0F172A), Offset.Zero, Size(barW, h))
            drawRect(Color(0xFF0F172A), Offset(w - barW, 0f), Size(barW, h))
            drawLine(Color(0xFFFBBF24).copy(alpha = 0.8f * k), Offset(barW, 0f), Offset(barW, h), 1.5.dp.toPx())
            drawLine(Color(0xFFFBBF24).copy(alpha = 0.8f * k), Offset(w - barW, 0f), Offset(w - barW, h), 1.5.dp.toPx())
        }

        EffectType.POLAROID_BORDER -> {
            val pad = 7.dp.toPx() * k
            val bot = 16.dp.toPx() * k
            drawRect(Color(0xFFF8FAFC).copy(alpha = 0.92f * k), Offset.Zero, Size(w, pad))
            drawRect(Color(0xFFF8FAFC).copy(alpha = 0.92f * k), Offset(0f, h - bot), Size(w, bot))
            drawRect(Color(0xFFF8FAFC).copy(alpha = 0.92f * k), Offset.Zero, Size(pad, h))
            drawRect(Color(0xFFF8FAFC).copy(alpha = 0.92f * k), Offset(w - pad, 0f), Size(pad, h))
        }

        EffectType.FILM_SPROCKETS -> {
            val stripW = (w * 0.08f).coerceAtLeast(8.dp.toPx())
            val holeStep = 13.dp.toPx()
            val shift = (p * holeStep * 3f) % holeStep
            drawRect(Color.Black.copy(alpha = 0.88f * k), Offset.Zero, Size(stripW, h))
            drawRect(Color.Black.copy(alpha = 0.88f * k), Offset(w - stripW, 0f), Size(stripW, h))
            var y = -holeStep + shift
            while (y < h) {
                drawRect(Color(0xFFF59E0B).copy(alpha = 0.7f * k), Offset(stripW * 0.25f, y), Size(stripW * 0.5f, 6.dp.toPx()))
                drawRect(Color(0xFFF59E0B).copy(alpha = 0.7f * k), Offset(w - stripW * 0.75f, y), Size(stripW * 0.5f, 6.dp.toPx()))
                y += holeStep
            }
        }

        EffectType.CYBER_BRACKETS -> {
            val pad = 8.dp.toPx()
            val len = m * 0.16f
            val pulse = 0.65f + 0.35f * sin(p * 2f * PI.toFloat())
            val col = ElectricCyan.copy(alpha = pulse * k)
            val sw = 2.6.dp.toPx()
            drawLine(col, Offset(pad, pad), Offset(pad + len, pad), sw)
            drawLine(col, Offset(pad, pad), Offset(pad, pad + len), sw)
            drawLine(col, Offset(w - pad - len, pad), Offset(w - pad, pad), sw)
            drawLine(col, Offset(w - pad, pad), Offset(w - pad, pad + len), sw)
            drawLine(col, Offset(pad, h - pad), Offset(pad + len, h - pad), sw)
            drawLine(col, Offset(pad, h - pad - len), Offset(pad, h - pad), sw)
            drawLine(col, Offset(w - pad - len, h - pad), Offset(w - pad, h - pad), sw)
            drawLine(col, Offset(w - pad, h - pad - len), Offset(w - pad, h - pad), sw)
        }

        EffectType.SHATTERED_GLASS -> {
            val impact = Offset(w * 0.34f, h * 0.38f)
            for (i in 0 until 10) {
                val ang = (i * 36f + 12f) * PI.toFloat() / 180f
                val r = maxOf(w, h) * 0.75f
                val midX = impact.x + cos(ang + 0.08f) * r * 0.35f
                val midY = impact.y + sin(ang + 0.08f) * r * 0.35f
                val endX = impact.x + cos(ang) * r
                val endY = impact.y + sin(ang) * r
                drawLine(Color.White.copy(alpha = 0.62f * k), impact, Offset(midX, midY), 1.4.dp.toPx())
                drawLine(Color(0xFF38BDF8).copy(alpha = 0.45f * k), Offset(midX, midY), Offset(endX, endY), 1.1.dp.toPx())
            }
            drawCircle(Color.White.copy(alpha = 0.45f * k), m * 0.12f, impact, style = Stroke(1.3.dp.toPx()))
        }

        EffectType.KEYHOLE_IRIS -> {
            val pulse = 0.38f + 0.14f * sin(p * 2f * PI.toFloat())
            drawRect(
                Brush.radialGradient(
                    0.0f to Color.Transparent,
                    pulse to Color.Transparent,
                    (pulse + 0.08f).coerceAtMost(1f) to Color.Black.copy(alpha = 0.92f * k),
                    1.0f to Color.Black.copy(alpha = 0.95f * k),
                    center = Offset(w * 0.5f, h * 0.5f),
                    radius = m * 0.65f
                )
            )
        }

        EffectType.BURNING_EDGE -> {
            drawRect(
                Brush.radialGradient(
                    listOf(Color.Transparent, Color(0xFFFF5400).copy(alpha = 0.42f * k), Color(0xFF2B0900).copy(alpha = 0.85f * k)),
                    Offset(w * 0.5f, h * 0.5f),
                    maxOf(w, h) * (0.58f + 0.06f * sin(p * 12f))
                )
            )
        }

        EffectType.COMIC_INK_FRAME -> {
            drawRect(Color.Black.copy(alpha = 0.9f * k), Offset.Zero, Size(w, h), style = Stroke(6.dp.toPx()))
            drawRect(Color(0xFFFACC15).copy(alpha = 0.85f * k), Offset(3.dp.toPx(), 3.dp.toPx()), Size(w - 6.dp.toPx(), h - 6.dp.toPx()), style = Stroke(2.dp.toPx()))
        }

        // ==================== 7. ENERGY & LIGHTNING (10) ====================
        EffectType.BLUE_LIGHTNING -> {
            val flash = abs(sin(p * 6f * PI.toFloat()))
            if (flash > 0.25f) {
                val bolt = Path()
                var bx = w * (0.25f + 0.5f * ((p * 5f) % 1f))
                bolt.moveTo(bx, 0f)
                for (step in 1..6) {
                    bx += sin(p * 40f + step * 3.1f) * 18.dp.toPx()
                    bolt.lineTo(bx, h * (step / 6f))
                }
                drawPath(bolt, ElectricCyan.copy(alpha = 0.9f * flash * k), style = Stroke(2.4.dp.toPx(), cap = StrokeCap.Round))
            }
        }

        EffectType.PLASMA_ARCS -> {
            for (arc in 0..1) {
                val path = Path()
                val startY = if (arc == 0) h * 0.25f else h * 0.75f
                path.moveTo(0f, startY)
                for (s in 1..10) {
                    val t = s / 10f
                    val py = startY + sin(t * 8f + p * 18f + arc * 2f) * 14.dp.toPx() * k
                    path.lineTo(t * w, py)
                }
                drawPath(path, Color(0xFFC084FC).copy(alpha = 0.8f * k), style = Stroke(2.dp.toPx()))
            }
        }

        EffectType.SHOCKWAVE_RINGS -> {
            val c = Offset(w * 0.5f, h * 0.5f)
            for (i in 0..2) {
                val t = (p * 1.4f + i * 0.33f) % 1f
                drawCircle(
                    color = Color(0xFF38BDF8).copy(alpha = (1f - t) * 0.75f * k),
                    radius = t * maxOf(w, h) * 0.65f,
                    center = c,
                    style = Stroke(width = (3.5f * (1f - t) + 1f).dp.toPx())
                )
            }
        }

        EffectType.FIRE_AURA_BOTTOM -> {
            drawRect(
                Brush.verticalGradient(
                    listOf(Color.Transparent, Color(0xFFFF5400).copy(alpha = 0.45f * k), Color(0xFFFACC15).copy(alpha = 0.55f * k)),
                    startY = h * 0.48f,
                    endY = h
                ),
                blendMode = BlendMode.Screen
            )
            for (i in 0 until 9) {
                val fx = (i + 0.5f) / 9f * w
                val fh = (12 + 12 * abs(sin(p * 8f + i))).dp.toPx() * k
                drawCircle(Color(0xFFFF5400).copy(alpha = 0.5f * k), fh * 0.45f, Offset(fx, h - fh * 0.3f), blendMode = BlendMode.Plus)
            }
        }

        EffectType.SPINNING_PLASMA_RING -> {
            val c = Offset(w * 0.5f, h * 0.5f)
            val r = m * 0.30f
            for (i in 0 until 3) {
                drawArc(
                    color = if (i % 2 == 0) ElectricCyan.copy(alpha = 0.85f * k) else MotionCoral.copy(alpha = 0.85f * k),
                    startAngle = p * 360f + i * 120f,
                    sweepAngle = 72f,
                    useCenter = false,
                    topLeft = Offset(c.x - r, c.y - r),
                    size = Size(r * 2f, r * 2f),
                    style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                )
            }
        }

        EffectType.SONAR_PULSE -> {
            val c = Offset(w * 0.5f, h * 0.5f)
            val t = (p * 1.5f) % 1f
            drawCircle(Color(0xFF39FF88).copy(alpha = (1f - t) * 0.8f * k), t * m * 0.48f, c, style = Stroke(2.dp.toPx()))
            drawCircle(Color(0xFF39FF88).copy(alpha = 0.9f * k), 3.5.dp.toPx(), c)
        }

        EffectType.CROSS_LASERS -> {
            val sweep = sin(p * 2f * PI.toFloat())
            drawLine(MotionCoral.copy(alpha = 0.72f * k), Offset(0f, h * 0.2f), Offset(w, h * (0.5f + 0.35f * sweep)), 2.2.dp.toPx())
            drawLine(ElectricCyan.copy(alpha = 0.72f * k), Offset(w, h * 0.2f), Offset(0f, h * (0.5f - 0.35f * sweep)), 2.2.dp.toPx())
        }

        EffectType.VORTEX_SWIRL -> {
            val c = Offset(w * 0.5f, h * 0.5f)
            for (i in 0 until 6) {
                val r = m * (0.12f + i * 0.06f)
                drawArc(
                    color = Color(0xFFA855F7).copy(alpha = (0.75f - i * 0.09f) * k),
                    startAngle = p * 360f * (if (i % 2 == 0) 1 else -1) + i * 45f,
                    sweepAngle = 150f,
                    useCenter = false,
                    topLeft = Offset(c.x - r, c.y - r),
                    size = Size(r * 2f, r * 2f),
                    style = Stroke(width = 2.dp.toPx())
                )
            }
        }

        EffectType.HEX_SHIELD_PULSE -> {
            val pulse = 0.45f + 0.55f * abs(sin(p * 3f * PI.toFloat()))
            val c = Offset(w * 0.5f, h * 0.5f)
            for (ring in 1..2) {
                val r = m * 0.20f * ring
                val hex = Path()
                for (v in 0..5) {
                    val ang = (v * 60f + 30f) * PI.toFloat() / 180f
                    val px = c.x + cos(ang) * r
                    val py = c.y + sin(ang) * r
                    if (v == 0) hex.moveTo(px, py) else hex.lineTo(px, py)
                }
                hex.close()
                drawPath(hex, ElectricCyan.copy(alpha = 0.55f * pulse * k), style = Stroke(1.8.dp.toPx()))
            }
        }

        EffectType.NOVA_BURST -> {
            val c = Offset(w * 0.5f, h * 0.5f)
            val t = (p * 1.6f) % 1f
            for (i in 0 until 14) {
                val ang = i * (360f / 14f) * PI.toFloat() / 180f
                val r1 = t * m * 0.2f
                val r2 = t * m * 0.58f
                drawLine(
                    color = if (i % 2 == 0) Color(0xFFFDE047).copy(alpha = (1f - t) * k) else MotionCoral.copy(alpha = (1f - t) * k),
                    start = Offset(c.x + cos(ang) * r1, c.y + sin(ang) * r1),
                    end = Offset(c.x + cos(ang) * r2, c.y + sin(ang) * r2),
                    strokeWidth = 2.2.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
        }

        // ==================== 8. GEOMETRY & SYNTHWAVE (10) ====================
        EffectType.LASER_GRID -> {
            val horizon = h * 0.52f
            for (i in 0..8) {
                val frac = i / 8f
                drawLine(ElectricCyan.copy(alpha = 0.35f * k), Offset(w * 0.5f + (frac - 0.5f) * w * 0.35f, horizon), Offset(w * 0.5f + (frac - 0.5f) * w * 1.35f, h), 1.2.dp.toPx())
            }
            for (r in 0..5) {
                val t = ((r / 6f + p * 2f) % 1f)
                val ry = horizon + (t * t) * (h - horizon)
                drawLine(Color(0xFFA855F7).copy(alpha = 0.45f * k), Offset(0f, ry), Offset(w, ry), 1.3.dp.toPx())
            }
        }

        EffectType.NEON_TUNNEL_BOX -> {
            for (i in 0 until 5) {
                val t = ((i / 5f + p * 1.2f) % 1f)
                val bw = w * t
                val bh = h * t
                drawRect(
                    color = if (i % 2 == 0) Color(0xFFFF007F).copy(alpha = t * 0.7f * k) else ElectricCyan.copy(alpha = t * 0.7f * k),
                    topLeft = Offset((w - bw) * 0.5f, (h - bh) * 0.5f),
                    size = Size(bw, bh),
                    style = Stroke(1.8.dp.toPx())
                )
            }
        }

        EffectType.CIRCLE_TUNNEL -> {
            val c = Offset(w * 0.5f, h * 0.5f)
            for (i in 0 until 6) {
                val t = ((i / 6f + p * 1.4f) % 1f)
                drawCircle(
                    color = Color(0xFF38BDF8).copy(alpha = t * 0.68f * k),
                    radius = t * maxOf(w, h) * 0.58f,
                    center = c,
                    style = Stroke(2.dp.toPx())
                )
            }
        }

        EffectType.DOT_WAVE_MATRIX -> {
            val cols = 9
            val rows = 6
            for (r in 0 until rows) {
                for (c in 0 until cols) {
                    val x = (c + 0.5f) / cols * w
                    val y = (r + 0.5f) / rows * h
                    val wave = 0.4f + 0.6f * abs(sin(p * 2f * PI.toFloat() + c * 0.5f + r * 0.5f))
                    drawCircle(Color(0xFF39FF88).copy(alpha = 0.52f * wave * k), 2.5.dp.toPx() * wave, Offset(x, y))
                }
            }
        }

        EffectType.ANIME_SPEED_LINES -> {
            val c = Offset(w * 0.5f, h * 0.5f)
            val lines = 22
            for (i in 0 until lines) {
                val ang = (i * (360f / lines) + sin(p * 18f) * 3f) * PI.toFloat() / 180f
                val rIn = m * (0.30f + 0.08f * ((i * 3 + (p * 12f).toInt()) % 3))
                val rOut = maxOf(w, h) * 0.8f
                drawLine(Color.White.copy(alpha = 0.55f * k), Offset(c.x + cos(ang) * rIn, c.y + sin(ang) * rIn), Offset(c.x + cos(ang) * rOut, c.y + sin(ang) * rOut), 1.5.dp.toPx())
            }
        }

        EffectType.AUDIO_EQ_BARS -> {
            val bars = 14
            val bw = w / (bars * 1.5f)
            for (i in 0 until bars) {
                val x = (i + 0.25f) * (w / bars)
                val amp = (0.25f + 0.75f * abs(sin(p * 4f * PI.toFloat() + i * 0.7f)))
                val bh = h * 0.30f * amp * k
                drawRoundRect(
                    brush = Brush.verticalGradient(listOf(MotionCoral, ElectricCyan)),
                    topLeft = Offset(x, h - bh - 4.dp.toPx()),
                    size = Size(bw, bh),
                    cornerRadius = CornerRadius(2.dp.toPx())
                )
            }
        }

        EffectType.SYNTH_MOUNTAINS -> {
            val baseY = h * 0.72f
            for (layer in 0..2) {
                val path = Path()
                path.moveTo(0f, h)
                for (i in 0..10) {
                    val x = (i / 10f) * w
                    val peak = sin(i * 1.4f + layer + p * 2f * PI.toFloat()) * h * 0.09f
                    path.lineTo(x, baseY - layer * 10.dp.toPx() - abs(peak))
                }
                path.lineTo(w, h)
                path.close()
                drawPath(path, Color(0xFFFF4D6D).copy(alpha = (0.36f - layer * 0.08f) * k), style = Stroke(1.8.dp.toPx()))
            }
        }

        EffectType.TRIANGLE_MESH -> {
            val pulse = 0.45f + 0.55f * sin(p * 2f * PI.toFloat())
            val c = Offset(w * 0.5f, h * 0.5f)
            for (i in 0..2) {
                val r = m * (0.18f + i * 0.12f)
                val tri = Path()
                for (v in 0..2) {
                    val a = (v * 120f - 90f + p * 60f * (if (i % 2 == 0) 1 else -1)) * PI.toFloat() / 180f
                    val px = c.x + cos(a) * r
                    val py = c.y + sin(a) * r
                    if (v == 0) tri.moveTo(px, py) else tri.lineTo(px, py)
                }
                tri.close()
                drawPath(tri, Color(0xFF818CF8).copy(alpha = 0.65f * pulse * k), style = Stroke(1.6.dp.toPx()))
            }
        }

        EffectType.HYPNO_SPIRAL -> {
            val c = Offset(w * 0.5f, h * 0.5f)
            val spiral = Path()
            val pts = 64
            for (i in 0..pts) {
                val t = i / pts.toFloat()
                val ang = t * 6f * PI.toFloat() - p * 4f * PI.toFloat()
                val rad = t * m * 0.48f
                val px = c.x + cos(ang) * rad
                val py = c.y + sin(ang) * rad
                if (i == 0) spiral.moveTo(px, py) else spiral.lineTo(px, py)
            }
            drawPath(spiral, Color(0xFFF472B6).copy(alpha = 0.62f * k), style = Stroke(2.dp.toPx()))
        }

        EffectType.HUD_TELEMETRY -> {
            val c = Offset(w * 0.5f, h * 0.5f)
            val r = m * 0.34f
            drawArc(ElectricCyan.copy(alpha = 0.72f * k), p * 360f, 110f, false, Offset(c.x - r, c.y - r), Size(r * 2f, r * 2f), style = Stroke(2.dp.toPx()))
            drawArc(Color(0xFF39FF88).copy(alpha = 0.65f * k), -p * 240f, 90f, false, Offset(c.x - r * 0.72f, c.y - r * 0.72f), Size(r * 1.44f, r * 1.44f), style = Stroke(1.6.dp.toPx()))
            drawLine(ElectricCyan.copy(alpha = 0.55f * k), Offset(w * 0.1f, h * 0.5f), Offset(w * 0.24f, h * 0.5f), 1.4.dp.toPx())
            drawLine(ElectricCyan.copy(alpha = 0.55f * k), Offset(w * 0.76f, h * 0.5f), Offset(w * 0.9f, h * 0.5f), 1.4.dp.toPx())
        }

        // ==================== 9. TEXTURE & PRINT (10) ====================
        EffectType.FILM_GRAIN -> {
            val seed = (p * 24f).toInt()
            for (i in 0 until 75) {
                val gx = ((i * 73 + seed * 37) % 100) / 100f * w
                val gy = ((i * 131 + seed * 53) % 100) / 100f * h
                val bright = if (i % 2 == 0) Color.White else Color.Black
                drawCircle(bright.copy(alpha = 0.28f * k), (1.1f + (i % 3) * 0.4f), Offset(gx, gy))
            }
            val sx = ((seed * 19) % 100) / 100f * w
            drawLine(Color.White.copy(alpha = 0.22f * k), Offset(sx, 0f), Offset(sx + 2.dp.toPx(), h), 1.dp.toPx())
        }

        EffectType.PIXEL_MOSAIC -> {
            val cell = 18.dp.toPx()
            var y = 0f
            var row = 0
            while (y < h) {
                var x = 0f
                var col = 0
                while (x < w) {
                    if (abs(sin(p * 6f + row * 0.6f + col * 0.8f)) > 0.72f) {
                        drawRect(ElectricCyan.copy(alpha = 0.18f * k), Offset(x, y), Size(cell - 1f, cell - 1f))
                    }
                    x += cell
                    col++
                }
                y += cell
                row++
            }
        }

        EffectType.HALFTONE_DOTS -> {
            val gap = 14.dp.toPx()
            val pulse = 0.7f + 0.3f * sin(p * 2f * PI.toFloat())
            var y = gap * 0.5f
            while (y < h) {
                var x = gap * 0.5f
                while (x < w) {
                    drawCircle(MotionCoral.copy(alpha = 0.24f * k), 2.4.dp.toPx() * pulse * k, Offset(x, y))
                    x += gap
                }
                y += gap
            }
        }

        EffectType.PENCIL_HATCH -> {
            val step = 12.dp.toPx()
            val shift = sin(p * 6f) * 3.dp.toPx()
            var d = -h
            while (d < w + h) {
                drawLine(Color(0xFFE2E8F0).copy(alpha = 0.22f * k), Offset(d + shift, 0f), Offset(d - h * 0.7f + shift, h), 1.dp.toPx())
                d += step
            }
        }

        EffectType.CANVAS_WEAVE -> {
            val step = 9.dp.toPx()
            var x = 0f
            while (x < w) {
                drawLine(Color(0xFFFDE68A).copy(alpha = 0.14f * k), Offset(x, 0f), Offset(x, h), 1.dp.toPx())
                x += step
            }
            var y = 0f
            while (y < h) {
                drawLine(Color(0xFFD97706).copy(alpha = 0.14f * k), Offset(0f, y), Offset(w, y), 1.dp.toPx())
                y += step
            }
        }

        EffectType.CRUMPLED_FOLDS -> {
            for (i in 0 until 7) {
                val x1 = ((i * 37) % 100) / 100f * w
                val x2 = ((i * 73 + 20) % 100) / 100f * w
                drawLine(Color.White.copy(alpha = 0.24f * k), Offset(x1, 0f), Offset(x2, h), 1.3.dp.toPx())
                drawLine(Color.Black.copy(alpha = 0.28f * k), Offset(x1 + 2.dp.toPx(), 0f), Offset(x2 + 2.dp.toPx(), h), 1.dp.toPx())
            }
        }

        EffectType.PAINT_DRIPS -> {
            val cols = listOf(MotionCoral, ElectricCyan, Color(0xFFFACC15), Color(0xFFA855F7))
            for (i in 0 until 8) {
                val dx = (i + 0.5f) / 8f * w
                val dripLen = (14f + 22f * ((p + i * 0.23f) % 1f)).dp.toPx() * k
                val col = cols[i % cols.size].copy(alpha = 0.75f * k)
                drawLine(col, Offset(dx, 0f), Offset(dx, dripLen), 4.dp.toPx(), cap = StrokeCap.Round)
            }
        }

        EffectType.CRAYON_DOODLE -> {
            val col1 = Color(0xFFFACC15).copy(alpha = 0.75f * k)
            val col2 = Color(0xFFEC4899).copy(alpha = 0.75f * k)
            val wave = Path().apply {
                moveTo(w * 0.1f, h * 0.16f)
                quadraticTo(w * 0.25f, h * (0.06f + 0.05f * sin(p * 6f)), w * 0.4f, h * 0.16f)
            }
            drawPath(wave, col1, style = Stroke(2.2.dp.toPx(), cap = StrokeCap.Round))
            drawCircle(col2, 6.dp.toPx(), Offset(w * 0.82f, h * 0.78f), style = Stroke(2.dp.toPx()))
        }

        EffectType.FROST_CRYSTALS -> {
            val reach = 0.44f + 0.08f * sin(p * 2f * PI.toFloat())
            drawRect(
                Brush.radialGradient(
                    listOf(Color.Transparent, Color(0xFFBAE6FD).copy(alpha = 0.48f * k)),
                    Offset(w * 0.5f, h * 0.5f),
                    maxOf(w, h) * reach
                )
            )
            // Corner ice facets
            drawLine(Color.White.copy(alpha = 0.6f * k), Offset(0f, 0f), Offset(m * 0.24f, m * 0.18f), 1.4.dp.toPx())
            drawLine(Color.White.copy(alpha = 0.6f * k), Offset(w, h), Offset(w - m * 0.24f, h - m * 0.18f), 1.4.dp.toPx())
        }

        EffectType.INK_BLOT_FRAME -> {
            val r = m * (0.14f + 0.05f * sin(p * 2f * PI.toFloat())) * k
            drawCircle(Color.Black.copy(alpha = 0.85f * k), r, Offset(0f, 0f))
            drawCircle(Color.Black.copy(alpha = 0.85f * k), r * 1.1f, Offset(w, 0f))
            drawCircle(Color.Black.copy(alpha = 0.85f * k), r * 1.2f, Offset(0f, h))
            drawCircle(Color.Black.copy(alpha = 0.85f * k), r, Offset(w, h))
        }

        // ==================== 10. ATMOSPHERE & BEAT (10) ====================
        EffectType.MORNING_FOG -> {
            val shift = sin(p * 2f * PI.toFloat()) * w * 0.12f
            drawRect(
                Brush.verticalGradient(
                    listOf(Color.Transparent, Color(0xFFE2E8F0).copy(alpha = 0.36f * k)),
                    startY = h * (0.42f + 0.04f * sin(p * 2f * PI.toFloat())),
                    endY = h
                )
            )
            drawCircle(Color.White.copy(alpha = 0.16f * k), w * 0.38f, Offset(w * 0.4f + shift, h * 0.88f))
        }

        EffectType.STAGE_SMOKE -> {
            for (i in 0 until 5) {
                val px = w * (0.15f + i * 0.18f) + sin(p * 2f * PI.toFloat() + i) * 14.dp.toPx()
                val py = h * (0.76f - 0.18f * ((p + i * 0.2f) % 1f))
                val c = if (i % 2 == 0) Color(0xFFA855F7) else ElectricCyan
                drawCircle(c.copy(alpha = 0.22f * k), m * 0.24f, Offset(px, py), blendMode = BlendMode.Screen)
            }
        }

        EffectType.AURORA_CURTAIN -> {
            drawRect(
                Brush.linearGradient(
                    listOf(Color(0xFF39FF88).copy(alpha = 0.32f * k), ElectricCyan.copy(alpha = 0.28f * k), Color(0xFFA855F7).copy(alpha = 0.34f * k), Color.Transparent),
                    start = Offset(w * (0.1f + 0.3f * sin(p * 2f * PI.toFloat())), 0f),
                    end = Offset(w * 0.8f, h * 0.65f)
                ),
                blendMode = BlendMode.Screen
            )
        }

        EffectType.BEAT_FLASH_FX -> {
            val beat = abs(sin(p * 4f * PI.toFloat()))
            if (beat > 0.72f) {
                drawRect(Color(0xFFFFD166).copy(alpha = ((beat - 0.72f) / 0.28f) * 0.55f * k), blendMode = BlendMode.Screen)
            }
        }

        EffectType.SHUTTER_BLINK -> {
            val blink = abs(sin(p * 5f * PI.toFloat()))
            if (blink > 0.78f) {
                drawRect(Color.Black.copy(alpha = ((blink - 0.78f) / 0.22f) * 0.88f * k))
            }
        }

        EffectType.LIGHT_CURTAINS -> {
            val open = (0.5f + 0.5f * sin(p * 2f * PI.toFloat())) * w * 0.45f * k
            drawRect(
                Brush.horizontalGradient(listOf(Color(0xFF38BDF8).copy(alpha = 0.48f * k), Color.Transparent)),
                topLeft = Offset.Zero,
                size = Size(open, h),
                blendMode = BlendMode.Screen
            )
            drawRect(
                Brush.horizontalGradient(listOf(Color.Transparent, Color(0xFFFDE047).copy(alpha = 0.48f * k))),
                topLeft = Offset(w - open, 0f),
                size = Size(open, h),
                blendMode = BlendMode.Screen
            )
        }

        EffectType.SCANNER_BEAM -> {
            val sy = abs(sin(p * PI.toFloat())) * h
            drawLine(ElectricCyan.copy(alpha = 0.9f * k), Offset(0f, sy), Offset(w, sy), 2.5.dp.toPx())
            drawRect(
                Brush.verticalGradient(listOf(Color.Transparent, Color(0xFF39FF88).copy(alpha = 0.24f * k), Color.Transparent), startY = sy - 16.dp.toPx(), endY = sy + 16.dp.toPx()),
                topLeft = Offset(0f, sy - 16.dp.toPx()),
                size = Size(w, 32.dp.toPx())
            )
        }

        EffectType.HEAT_SHIMMER -> {
            for (i in 0 until 7) {
                val y = (i + 0.5f) / 7f * h
                val xOff = sin(p * 12f + i) * 14.dp.toPx()
                drawRect(
                    color = Color(0xFFFB923C).copy(alpha = 0.18f * k),
                    topLeft = Offset(xOff, y),
                    size = Size(w, 4.dp.toPx()),
                    blendMode = BlendMode.Screen
                )
            }
        }

        EffectType.LENS_WATER_DROPS -> {
            for (i in 0 until 12) {
                val dx = ((i * 59 + 11) % 88 + 6) / 100f * w
                val dy = (((i * 47) % 100) / 100f * h + p * h * 0.25f) % h
                val dr = (3 + (i % 3) * 2.5f).dp.toPx()
                drawCircle(Color(0xFFBAE6FD).copy(alpha = 0.45f * k), dr, Offset(dx, dy), style = Stroke(1.2.dp.toPx()))
                drawCircle(Color.White.copy(alpha = 0.65f * k), dr * 0.25f, Offset(dx - dr * 0.3f, dy - dr * 0.3f))
            }
        }

        EffectType.DOUBLE_RAINBOW -> {
            val cx = w * 0.5f
            val cy = h * 0.95f
            val colors = listOf(Color(0xFFFF4D6D), Color(0xFFFACC15), Color(0xFF39FF88), Color(0xFF38BDF8))
            colors.forEachIndexed { idx, col ->
                val r = maxOf(w, h) * (0.62f - idx * 0.055f)
                drawArc(
                    color = col.copy(alpha = (0.34f + 0.1f * sin(p * 2f * PI.toFloat())) * k),
                    startAngle = 195f,
                    sweepAngle = 150f,
                    useCenter = false,
                    topLeft = Offset(cx - r, cy - r),
                    size = Size(r * 2f, r * 2f),
                    style = Stroke(width = 4.dp.toPx()),
                    blendMode = BlendMode.Screen
                )
            }
        }

        else -> return false
    }
    return true
}
