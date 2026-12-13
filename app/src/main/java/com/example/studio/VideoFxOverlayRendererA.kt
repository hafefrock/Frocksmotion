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
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.MotionCoral
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

internal fun DrawScope.drawVideoFxPartA(
    type: EffectType,
    p: Float,
    k: Float
): Boolean {
    val w = size.width
    val h = size.height
    val m = minOf(w, h)

    when (type) {
        // ==================== 1. RETRO (10) ====================
        EffectType.VHS_SCANLINE -> {
            val lineStep = 6.dp.toPx()
            var y = (p * 40f) % lineStep
            while (y < h) {
                drawLine(Color.Black.copy(alpha = 0.30f * k), Offset(0f, y), Offset(w, y), 1.5.dp.toPx())
                y += lineStep
            }
            val tearY = ((p * 1.4f) % 1f) * h
            drawRect(ElectricCyan.copy(alpha = 0.24f * k), Offset(0f, tearY), Size(w, 5.dp.toPx()))
            drawRect(MotionCoral.copy(alpha = 0.24f * k), Offset(0f, (tearY + 9.dp.toPx()) % h), Size(w, 3.dp.toPx()))
        }

        EffectType.CRT_MONITOR -> {
            val step = 5.dp.toPx()
            var y = 0f
            while (y < h) {
                drawLine(Color.Black.copy(alpha = 0.32f * k), Offset(0f, y), Offset(w, y), 1.2.dp.toPx())
                y += step
            }
            val sweepY = (p % 1f) * h
            drawRect(
                brush = Brush.verticalGradient(
                    listOf(Color.Transparent, ElectricCyan.copy(alpha = 0.24f * k), Color.Transparent),
                    startY = sweepY - 20.dp.toPx(),
                    endY = sweepY + 20.dp.toPx()
                ),
                topLeft = Offset(0f, sweepY - 20.dp.toPx()),
                size = Size(w, 40.dp.toPx())
            )
            drawRect(
                Brush.radialGradient(
                    listOf(Color.Transparent, Color.Black.copy(alpha = 0.65f * k)),
                    Offset(w * 0.5f, h * 0.5f),
                    maxOf(w, h) * 0.65f
                )
            )
        }

        EffectType.TV_STATIC_ROLL -> {
            val seed = (p * 30f).toInt()
            val bandY = ((p * 1.8f) % 1f) * h
            drawRect(Color.White.copy(alpha = 0.22f * k), Offset(0f, bandY), Size(w, h * 0.14f))
            for (i in 0 until 45) {
                val sx = ((i * 83 + seed * 41) % 100) / 100f * w
                val sy = ((i * 59 + seed * 29) % 100) / 100f * h
                drawRect(
                    Color.White.copy(alpha = 0.42f * k),
                    Offset(sx, sy),
                    Size((8 + (i % 4) * 6).dp.toPx(), 1.8.dp.toPx())
                )
            }
        }

        EffectType.SUPER8_FILM -> {
            val frameShift = ((p * 24f) % 1f) * 14.dp.toPx()
            val barW = (w * 0.085f).coerceAtLeast(8.dp.toPx())
            drawRect(Color(0xFF1A1208).copy(alpha = 0.85f * k), Offset.Zero, Size(barW, h))
            var y = -14.dp.toPx() + frameShift
            while (y < h) {
                drawRoundRect(
                    color = Color(0xFFFDE68A).copy(alpha = 0.55f * k),
                    topLeft = Offset(barW * 0.22f, y),
                    size = Size(barW * 0.56f, 8.dp.toPx()),
                    cornerRadius = CornerRadius(2.dp.toPx())
                )
                y += 14.dp.toPx()
            }
            val scratchX = w * (0.25f + 0.5f * ((p * 3.7f) % 1f))
            drawLine(Color(0xFFF59E0B).copy(alpha = 0.45f * k), Offset(scratchX, 0f), Offset(scratchX, h), 1.2.dp.toPx())
        }

        EffectType.CCTV_CAM -> {
            val c = Color(0xFFE2E8F0).copy(alpha = 0.42f * k)
            val pad = 12.dp.toPx()
            val len = 14.dp.toPx()
            val sw = 1.6.dp.toPx()
            drawLine(c, Offset(pad, pad), Offset(pad + len, pad), sw)
            drawLine(c, Offset(pad, pad), Offset(pad, pad + len), sw)
            drawLine(c, Offset(w - pad - len, pad), Offset(w - pad, pad), sw)
            drawLine(c, Offset(w - pad, pad), Offset(w - pad, pad + len), sw)
            drawLine(c, Offset(pad, h - pad), Offset(pad + len, h - pad), sw)
            drawLine(c, Offset(pad, h - pad - len), Offset(pad, h - pad), sw)
            drawLine(c, Offset(w - pad - len, h - pad), Offset(w - pad, h - pad), sw)
            drawLine(c, Offset(w - pad, h - pad - len), Offset(w - pad, h - pad), sw)
            // Blinking REC dot
            if (sin(p * 6f * PI.toFloat()) > -0.2f) {
                drawCircle(Color(0xFFEF4444).copy(alpha = 0.9f * k), 4.dp.toPx(), Offset(pad + 8.dp.toPx(), pad + 8.dp.toPx()))
            }
            // Center crosshair
            drawLine(c, Offset(w * 0.5f - 8.dp.toPx(), h * 0.5f), Offset(w * 0.5f + 8.dp.toPx(), h * 0.5f), 1.2.dp.toPx())
            drawLine(c, Offset(w * 0.5f, h * 0.5f - 8.dp.toPx()), Offset(w * 0.5f, h * 0.5f + 8.dp.toPx()), 1.2.dp.toPx())
        }

        EffectType.VIEWFINDER_REC -> {
            val red = Color(0xFFFF3D6B).copy(alpha = 0.85f * k)
            val white = Color.White.copy(alpha = 0.55f * k)
            drawCircle(red, 5.dp.toPx(), Offset(w * 0.14f, h * 0.16f))
            drawRect(white, Offset(w * 0.20f, h * 0.15f), Size(w * 0.12f, 3.dp.toPx()))
            // Exposure ruler ticks along bottom
            val tickCount = 11
            for (i in 0 until tickCount) {
                val tx = w * (0.25f + (i / (tickCount - 1f)) * 0.5f)
                val th = if (i % 2 == 0) 8.dp.toPx() else 4.dp.toPx()
                drawLine(white, Offset(tx, h * 0.88f), Offset(tx, h * 0.88f - th), 1.3.dp.toPx())
            }
            val needleX = w * (0.3f + 0.4f * (0.5f + 0.5f * sin(p * 2f * PI.toFloat())))
            drawCircle(ElectricCyan.copy(alpha = k), 3.dp.toPx(), Offset(needleX, h * 0.90f))
        }

        EffectType.BETAMAX_TAPE -> {
            val wriggleY = h * 0.78f + sin(p * 18f) * 6.dp.toPx()
            for (i in 0 until 6) {
                val y = wriggleY + i * 3.5.dp.toPx()
                val off = sin(p * 28f + i) * 18.dp.toPx() * k
                drawRect(
                    color = if (i % 2 == 0) Color(0xFFA855F7).copy(alpha = 0.34f * k) else ElectricCyan.copy(alpha = 0.28f * k),
                    topLeft = Offset(off, y),
                    size = Size(w, 2.2.dp.toPx())
                )
            }
        }

        EffectType.GAMEBOY_LCD -> {
            val cell = (m * 0.085f).coerceAtLeast(6.dp.toPx())
            drawRect(Color(0xFF84CC16).copy(alpha = 0.18f * k))
            var x = 0f
            while (x < w) {
                drawLine(Color(0xFF1A2E05).copy(alpha = 0.35f * k), Offset(x, 0f), Offset(x, h), 1.dp.toPx())
                x += cell
            }
            var y = 0f
            while (y < h) {
                drawLine(Color(0xFF1A2E05).copy(alpha = 0.35f * k), Offset(0f, y), Offset(w, y), 1.dp.toPx())
                y += cell
            }
        }

        EffectType.OLD_PROJECTOR -> {
            val flicker = 0.08f + 0.14f * abs(sin(p * 22f))
            drawRect(Color(0xFFFDE68A).copy(alpha = flicker * k), blendMode = BlendMode.Screen)
            drawRect(
                Brush.radialGradient(
                    listOf(Color.Transparent, Color(0xFF291704).copy(alpha = 0.68f * k)),
                    Offset(w * 0.5f, h * 0.5f),
                    maxOf(w, h) * 0.62f
                )
            )
            val hairX = w * (0.18f + 0.6f * ((p * 2.1f) % 1f))
            val hairY = h * (0.2f + 0.5f * ((p * 3.3f) % 1f))
            drawArc(
                color = Color.Black.copy(alpha = 0.45f * k),
                startAngle = p * 360f,
                sweepAngle = 140f,
                useCenter = false,
                topLeft = Offset(hairX, hairY),
                size = Size(16.dp.toPx(), 16.dp.toPx()),
                style = Stroke(width = 1.2.dp.toPx())
            )
        }

        EffectType.THERMAL_RADAR -> {
            val c = Offset(w * 0.5f, h * 0.5f)
            val rMax = m * 0.44f
            for (ring in 1..3) {
                drawCircle(Color(0xFF39FF88).copy(alpha = 0.35f * k), rMax * (ring / 3f), c, style = Stroke(1.3.dp.toPx()))
            }
            val angle = p * 360f
            drawArc(
                brush = Brush.sweepGradient(
                    listOf(Color.Transparent, Color(0xFF39FF88).copy(alpha = 0.48f * k), Color.Transparent),
                    center = c
                ),
                startAngle = angle,
                sweepAngle = 65f,
                useCenter = true,
                topLeft = Offset(c.x - rMax, c.y - rMax),
                size = Size(rMax * 2f, rMax * 2f)
            )
        }

        // ==================== 2. GLITCH (10) ====================
        EffectType.RGB_SHIFT -> {
            val shift = sin(p * 16f) * 14.dp.toPx() * k
            for (i in 0 until 6) {
                val y = ((i + p * 3f) % 6f) / 6f * h
                val bh = h / 14f
                drawRect(ElectricCyan.copy(alpha = 0.22f * k), Offset(-abs(shift), y), Size(w, bh), blendMode = BlendMode.Plus)
                drawRect(MotionCoral.copy(alpha = 0.22f * k), Offset(abs(shift), y + 4.dp.toPx()), Size(w, bh), blendMode = BlendMode.Plus)
            }
        }

        EffectType.SLICE_GLITCH -> {
            val slices = 7
            val sh = h / slices
            for (i in 0 until slices) {
                val jitter = sin(p * 24f + i * 2.1f)
                if (abs(jitter) > 0.45f) {
                    val offX = jitter * 22.dp.toPx() * k
                    drawRect(
                        color = if (i % 2 == 0) ElectricCyan.copy(alpha = 0.28f * k) else Color(0xFFFF007F).copy(alpha = 0.26f * k),
                        topLeft = Offset(offX, i * sh),
                        size = Size(w * 0.72f, sh * 0.45f)
                    )
                }
            }
        }

        EffectType.DATAMOSH_BLOCKS -> {
            val seed = (p * 14f).toInt()
            for (i in 0 until 12) {
                val bx = ((i * 53 + seed * 31) % 85) / 100f * w
                val by = ((i * 79 + seed * 19) % 85) / 100f * h
                val bw = (18 + (i % 3) * 14).dp.toPx()
                val bh = (10 + (i % 2) * 8).dp.toPx()
                drawRect(
                    color = if (i % 3 == 0) Color(0xFF39FF88).copy(alpha = 0.28f * k)
                    else if (i % 3 == 1) Color(0xFFA855F7).copy(alpha = 0.28f * k)
                    else ElectricCyan.copy(alpha = 0.22f * k),
                    topLeft = Offset(bx, by),
                    size = Size(bw, bh)
                )
            }
        }

        EffectType.MATRIX_CODE -> {
            val cols = 14
            for (cIdx in 0 until cols) {
                val cx = (cIdx + 0.5f) / cols * w
                val headY = ((p * (1.2f + (cIdx % 3) * 0.4f) + cIdx * 0.19f) % 1.3f) * h
                val dropLen = (24 + (cIdx % 4) * 12).dp.toPx()
                drawLine(
                    brush = Brush.verticalGradient(
                        listOf(Color.Transparent, Color(0xFF22C55E).copy(alpha = 0.65f * k), Color(0xFFBBF7D0).copy(alpha = 0.9f * k)),
                        startY = headY - dropLen,
                        endY = headY
                    ),
                    start = Offset(cx, headY - dropLen),
                    end = Offset(cx, headY),
                    strokeWidth = 2.4.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
        }

        EffectType.SIGNAL_NOISE -> {
            val seed = (p * 36f).toInt()
            for (i in 0 until 90) {
                val nx = ((i * 67 + seed * 43) % 100) / 100f * w
                val ny = ((i * 97 + seed * 23) % 100) / 100f * h
                drawRect(
                    color = if (i % 2 == 0) Color.White.copy(alpha = 0.45f * k) else Color.Black.copy(alpha = 0.5f * k),
                    topLeft = Offset(nx, ny),
                    size = Size(3.dp.toPx(), 2.dp.toPx())
                )
            }
        }

        EffectType.CHROMATIC_EDGE -> {
            val off = (4f + 5f * abs(sin(p * 2f * PI.toFloat()))).dp.toPx() * k
            drawRect(
                color = Color(0xFFF43F5E).copy(alpha = 0.48f * k),
                topLeft = Offset(off, off),
                size = Size(w - off * 2f, h - off * 2f),
                style = Stroke(width = 3.dp.toPx())
            )
            drawRect(
                color = Color(0xFF06B6D4).copy(alpha = 0.48f * k),
                topLeft = Offset(2f, 2f),
                size = Size(w - off * 2f, h - off * 2f),
                style = Stroke(width = 3.dp.toPx())
            )
        }

        EffectType.SPLIT_MIRROR_2 -> {
            drawRect(ElectricCyan.copy(alpha = 0.10f * k), Offset(w * 0.5f, 0f), Size(w * 0.5f, h))
            drawLine(
                brush = Brush.verticalGradient(listOf(ElectricCyan, Color(0xFF6366F1), ElectricCyan)),
                start = Offset(w * 0.5f, 0f),
                end = Offset(w * 0.5f, h),
                strokeWidth = 2.5.dp.toPx(),
                alpha = 0.85f * k
            )
        }

        EffectType.QUAD_GRID_4 -> {
            val pulse = 0.55f + 0.45f * sin(p * 2f * PI.toFloat())
            val lineC = Color(0xFFA855F7).copy(alpha = 0.72f * pulse * k)
            drawLine(lineC, Offset(w * 0.5f, 0f), Offset(w * 0.5f, h), 2.dp.toPx())
            drawLine(lineC, Offset(0f, h * 0.5f), Offset(w, h * 0.5f), 2.dp.toPx())
            drawCircle(ElectricCyan.copy(alpha = 0.9f * k), 5.dp.toPx() * pulse, Offset(w * 0.5f, h * 0.5f))
        }

        EffectType.KALEIDO_PRISM -> {
            val c = Offset(w * 0.5f, h * 0.5f)
            val r = maxOf(w, h) * 0.65f
            for (i in 0 until 6) {
                val ang = (i * 60f + p * 90f) * PI.toFloat() / 180f
                drawLine(
                    color = if (i % 2 == 0) Color(0xFF38BDF8).copy(alpha = 0.45f * k) else Color(0xFFF472B6).copy(alpha = 0.45f * k),
                    start = c,
                    end = Offset(c.x + cos(ang) * r, c.y + sin(ang) * r),
                    strokeWidth = 1.8.dp.toPx()
                )
            }
            drawCircle(Color.White.copy(alpha = 0.25f * k), m * 0.16f, c, style = Stroke(2.dp.toPx()))
        }

        EffectType.BITCRUSH_CHECKER -> {
            val step = (m * 0.14f).coerceAtLeast(10.dp.toPx())
            var row = 0
            var y = 0f
            while (y < h) {
                var col = 0
                var x = 0f
                while (x < w) {
                    val on = ((row + col + (p * 8f).toInt()) % 3 == 0)
                    if (on) {
                        drawRect(Color(0xFF10B981).copy(alpha = 0.22f * k), Offset(x, y), Size(step - 1f, step - 1f))
                    }
                    x += step
                    col++
                }
                y += step
                row++
            }
        }

        // ==================== 3. LIGHT & OPTICS (10) ====================
        EffectType.LIGHT_LEAK -> {
            val lx = w * (0.2f + 0.65f * sin(p * PI.toFloat()))
            val ly = h * (0.25f + 0.35f * cos(p * 2f * PI.toFloat()))
            drawRect(
                brush = Brush.radialGradient(
                    listOf(Color(0xFFFFB703).copy(alpha = 0.52f * k), MotionCoral.copy(alpha = 0.28f * k), Color.Transparent),
                    Offset(lx, ly),
                    maxOf(w, h) * 0.60f
                ),
                blendMode = BlendMode.Screen
            )
        }

        EffectType.ANAMORPHIC_FLARE -> {
            val fy = h * (0.35f + 0.3f * sin(p * 2f * PI.toFloat()))
            drawRect(
                brush = Brush.horizontalGradient(
                    listOf(Color.Transparent, ElectricCyan.copy(alpha = 0.65f * k), Color.White.copy(alpha = 0.8f * k), Color(0xFF3B82F6).copy(alpha = 0.65f * k), Color.Transparent)
                ),
                topLeft = Offset(0f, fy - 4.dp.toPx()),
                size = Size(w, 8.dp.toPx()),
                blendMode = BlendMode.Screen
            )
            drawCircle(ElectricCyan.copy(alpha = 0.35f * k), m * 0.18f, Offset(w * 0.5f, fy), blendMode = BlendMode.Screen)
        }

        EffectType.SUNBURST_RAYS -> {
            val origin = Offset(w * 0.85f, h * 0.15f)
            val rays = 10
            for (i in 0 until rays) {
                val a = (i * 36f + p * 45f) * PI.toFloat() / 180f
                val len = maxOf(w, h) * 1.1f
                drawLine(
                    color = Color(0xFFFBBF24).copy(alpha = 0.28f * k),
                    start = origin,
                    end = Offset(origin.x + cos(a) * len, origin.y + sin(a) * len),
                    strokeWidth = 6.dp.toPx(),
                    blendMode = BlendMode.Screen
                )
            }
        }

        EffectType.PRISM_RAINBOW -> {
            val shift = (p * 2f - 0.5f) * w
            drawRect(
                brush = Brush.linearGradient(
                    listOf(
                        Color.Transparent,
                        Color(0xFFFF3D6B).copy(alpha = 0.32f * k),
                        Color(0xFFFACC15).copy(alpha = 0.28f * k),
                        Color(0xFF39FF88).copy(alpha = 0.26f * k),
                        ElectricCyan.copy(alpha = 0.32f * k),
                        Color.Transparent
                    ),
                    start = Offset(shift, 0f),
                    end = Offset(shift + w * 0.65f, h)
                ),
                blendMode = BlendMode.Screen
            )
        }

        EffectType.ANGEL_HALO -> {
            val c = Offset(w * 0.5f, h * 0.42f)
            val pulse = 0.85f + 0.15f * sin(p * 2f * PI.toFloat())
            drawCircle(
                color = Color(0xFFFEF08A).copy(alpha = 0.58f * k),
                radius = m * 0.28f * pulse,
                center = c,
                style = Stroke(width = 4.dp.toPx()),
                blendMode = BlendMode.Screen
            )
            drawCircle(
                color = Color(0xFFF59E0B).copy(alpha = 0.28f * k),
                radius = m * 0.34f * pulse,
                center = c,
                style = Stroke(width = 2.dp.toPx())
            )
        }

        EffectType.STAGE_SPOTLIGHT -> {
            val sx = w * (0.25f + 0.5f * (0.5f + 0.5f * sin(p * 2f * PI.toFloat())))
            val cone = Path().apply {
                moveTo(w * 0.5f, 0f)
                lineTo(sx - w * 0.24f, h)
                lineTo(sx + w * 0.24f, h)
                close()
            }
            drawPath(
                path = cone,
                brush = Brush.verticalGradient(
                    listOf(Color.White.copy(alpha = 0.45f * k), Color(0xFF6366F1).copy(alpha = 0.14f * k))
                ),
                blendMode = BlendMode.Screen
            )
        }

        EffectType.FROSTED_MIST_LENS -> {
            val reach = 0.38f + 0.12f * sin(p * 2f * PI.toFloat())
            drawRect(
                Brush.radialGradient(
                    listOf(Color.Transparent, Color(0xFFF1F5F9).copy(alpha = 0.55f * k)),
                    Offset(w * 0.5f, h * 0.5f),
                    maxOf(w, h) * reach
                )
            )
        }

        EffectType.STARBURST_GLINT -> {
            val stars = 6
            for (i in 0 until stars) {
                val cx = ((i * 43 + 17) % 85 + 8) / 100f * w
                val cy = ((i * 61 + 19) % 80 + 10) / 100f * h
                val twinkle = abs(sin(p * 3f * PI.toFloat() + i * 1.1f))
                val arm = (8 + (i % 3) * 5).dp.toPx() * twinkle * k
                val col = Color.White.copy(alpha = 0.85f * twinkle * k)
                drawLine(col, Offset(cx - arm, cy), Offset(cx + arm, cy), 1.6.dp.toPx())
                drawLine(col, Offset(cx, cy - arm), Offset(cx, cy + arm), 1.6.dp.toPx())
            }
        }

        EffectType.GOD_RAYS -> {
            for (i in 0 until 5) {
                val xTop = w * (0.12f + i * 0.18f + 0.06f * sin(p * 2f * PI.toFloat() + i))
                val shaft = Path().apply {
                    moveTo(xTop, 0f)
                    lineTo(xTop + w * 0.08f, 0f)
                    lineTo(xTop + w * 0.26f, h)
                    lineTo(xTop + w * 0.10f, h)
                    close()
                }
                drawPath(
                    shaft,
                    Brush.verticalGradient(listOf(Color(0xFFFDE047).copy(alpha = 0.34f * k), Color.Transparent)),
                    blendMode = BlendMode.Screen
                )
            }
        }

        EffectType.NEON_RIM_BORDER -> {
            val glow = 0.6f + 0.4f * sin(p * 2f * PI.toFloat())
            drawRect(
                brush = Brush.linearGradient(listOf(ElectricCyan, Color(0xFFFF007F), ElectricCyan)),
                topLeft = Offset(3.dp.toPx(), 3.dp.toPx()),
                size = Size(w - 6.dp.toPx(), h - 6.dp.toPx()),
                alpha = glow * k,
                style = Stroke(width = 4.dp.toPx())
            )
        }

        // ==================== 4. PARTICLES & NATURE (10) ====================
        EffectType.RAIN_STREAKS -> {
            for (i in 0 until 32) {
                val rx = ((i * 61) % 100) / 100f * w
                val ry = ((p * 2.5f + ((i * 29) % 100) / 100f) % 1f) * (h + 40.dp.toPx()) - 20.dp.toPx()
                val len = (18 + (i % 4) * 6).dp.toPx()
                drawLine(ElectricCyan.copy(alpha = 0.55f * k), Offset(rx, ry), Offset(rx - len * 0.25f, ry + len), 1.4.dp.toPx())
            }
        }

        EffectType.SNOW_PARTICLES -> {
            for (i in 0 until 36) {
                val baseX = ((i * 47) % 100) / 100f * w
                val sway = sin(p * 2f * PI.toFloat() + i) * 10.dp.toPx()
                val sy = ((p * 1.2f + (i * 19 % 100) / 100f) % 1f) * h
                drawCircle(Color.White.copy(alpha = (0.48f + (i % 3) * 0.15f) * k), (1.6f + (i % 3) * 1.1f).dp.toPx(), Offset(baseX + sway, sy))
            }
        }

        EffectType.HEAVY_STORM -> {
            for (i in 0 until 44) {
                val rx = ((i * 41) % 100) / 100f * w
                val ry = ((p * 3.8f + ((i * 17) % 100) / 100f) % 1f) * h
                val len = 26.dp.toPx()
                drawLine(Color(0xFFCBD5E1).copy(alpha = 0.45f * k), Offset(rx, ry), Offset(rx - len * 0.4f, ry + len), 1.6.dp.toPx())
            }
            if (abs(sin(p * 9f)) > 0.92f) {
                drawRect(Color(0xFFE0F2FE).copy(alpha = 0.28f * k))
            }
        }

        EffectType.VOLCANIC_EMBERS -> {
            for (i in 0 until 28) {
                val ex = ((i * 53) % 100) / 100f * w + sin(p * 4f + i) * 8.dp.toPx()
                val ey = h - ((p * 1.6f + (i * 23 % 100) / 100f) % 1f) * h
                val col = if (i % 2 == 0) Color(0xFFFF5400) else Color(0xFFFFD166)
                drawCircle(col.copy(alpha = 0.8f * k), (1.5f + (i % 3) * 0.9f).dp.toPx(), Offset(ex, ey), blendMode = BlendMode.Plus)
            }
        }

        EffectType.FIREFLIES_GLOW -> {
            for (i in 0 until 16) {
                val fx = ((i * 67) % 100) / 100f * w + sin(p * 2f * PI.toFloat() + i * 1.3f) * 18.dp.toPx()
                val fy = ((i * 43) % 100) / 100f * h + cos(p * 2f * PI.toFloat() + i * 0.9f) * 14.dp.toPx()
                val glow = 0.4f + 0.6f * abs(sin(p * 3f * PI.toFloat() + i))
                drawCircle(Color(0xFFBEF264).copy(alpha = 0.25f * glow * k), 8.dp.toPx(), Offset(fx, fy), blendMode = BlendMode.Screen)
                drawCircle(Color(0xFFFACC15).copy(alpha = 0.9f * glow * k), 2.3.dp.toPx(), Offset(fx, fy))
            }
        }

        EffectType.AUTUMN_LEAVES -> {
            for (i in 0 until 14) {
                val lx = ((i * 71) % 100) / 100f * w + sin(p * 2f * PI.toFloat() + i) * 14.dp.toPx()
                val ly = ((p * 1.1f + (i * 29 % 100) / 100f) % 1f) * h
                val c = if (i % 2 == 0) Color(0xFFF97316) else Color(0xFFDC2626)
                rotate(degrees = p * 180f + i * 35f, pivot = Offset(lx, ly)) {
                    drawOval(c.copy(alpha = 0.78f * k), Offset(lx - 4.dp.toPx(), ly - 2.dp.toPx()), Size(8.dp.toPx(), 4.dp.toPx()))
                }
            }
        }

        EffectType.SAKURA_PETALS -> {
            for (i in 0 until 18) {
                val px = (((i * 59) % 100) / 100f * w + p * w * 0.45f) % w
                val py = ((p * 1.15f + (i * 23 % 100) / 100f) % 1f) * h
                rotate(degrees = p * 220f + i * 40f, pivot = Offset(px, py)) {
                    drawOval(Color(0xFFF9A8D4).copy(alpha = 0.82f * k), Offset(px - 3.5.dp.toPx(), py - 2.dp.toPx()), Size(7.dp.toPx(), 4.dp.toPx()))
                }
            }
        }

        EffectType.SOAP_BUBBLES -> {
            for (i in 0 until 12) {
                val bx = ((i * 53) % 100) / 100f * w + sin(p * 2f * PI.toFloat() + i) * 10.dp.toPx()
                val by = h - ((p * 1.2f + (i * 31 % 100) / 100f) % 1f) * h
                val br = (5 + (i % 4) * 3).dp.toPx()
                drawCircle(Color(0xFF67E8F9).copy(alpha = 0.55f * k), br, Offset(bx, by), style = Stroke(1.3.dp.toPx()))
                drawCircle(Color.White.copy(alpha = 0.65f * k), br * 0.22f, Offset(bx - br * 0.35f, by - br * 0.35f))
            }
        }

        EffectType.COSMIC_DUST -> {
            val c = Offset(w * 0.5f, h * 0.5f)
            for (i in 0 until 32) {
                val a = i * 0.65f
                val d = ((p + i * 0.08f) % 1f) * (maxOf(w, h) * 0.62f)
                val sx = c.x + cos(a) * d
                val sy = c.y + sin(a) * d
                drawCircle(Color(0xFFE0E7FF).copy(alpha = 0.72f * k), (1.2f + (d / maxOf(w, h)) * 2.5f).dp.toPx(), Offset(sx, sy))
            }
        }

        EffectType.FOUNTAIN_SPARKS -> {
            val origin = Offset(w * 0.5f, h * 0.92f)
            for (i in 0 until 22) {
                val spread = ((i / 21f) - 0.5f) * 1.6f
                val t = (p * 1.8f + (i % 5) * 0.2f) % 1f
                val sx = origin.x + spread * w * 0.45f * t
                val sy = origin.y - (t * (1.2f - 0.4f * t)) * h * 0.85f
                drawCircle(Color(0xFFFDE047).copy(alpha = (1f - t) * k), 2.dp.toPx(), Offset(sx, sy), blendMode = BlendMode.Plus)
            }
        }

        // ==================== 5. BOKEH & SPARKLE (10) ====================
        EffectType.BOKEH_FLOAT -> {
            for (i in 0 until 11) {
                val bx = ((i * 37) % 100) / 100f * w + sin(p * 2f * PI.toFloat() + i) * 16.dp.toPx()
                val by = ((i * 67) % 100) / 100f * h + cos(p * 2f * PI.toFloat() + i * 0.7f) * 14.dp.toPx()
                val r = (10 + (i % 4) * 6).dp.toPx()
                val c = if (i % 2 == 0) Color(0xFFFFD166) else Color(0xFFA855F7)
                drawCircle(c.copy(alpha = 0.26f * k), r, Offset(bx, by), blendMode = BlendMode.Screen)
            }
        }

        EffectType.BOKEH_HEARTS -> {
            for (i in 0 until 10) {
                val hx = ((i * 47 + 10) % 90) / 100f * w + sin(p * 2f * PI.toFloat() + i) * 8.dp.toPx()
                val hy = h - ((p * 0.9f + i * 0.14f) % 1f) * h
                val s = (6 + (i % 3) * 3).dp.toPx()
                val col = if (i % 2 == 0) MotionCoral else Color(0xFFF472B6)
                val heart = Path().apply {
                    moveTo(hx, hy + s * 0.4f)
                    cubicTo(hx - s, hy - s * 0.2f, hx - s * 0.5f, hy - s, hx, hy - s * 0.35f)
                    cubicTo(hx + s * 0.5f, hy - s, hx + s, hy - s * 0.2f, hx, hy + s * 0.4f)
                    close()
                }
                drawPath(heart, col.copy(alpha = 0.52f * k), blendMode = BlendMode.Screen)
            }
        }

        EffectType.BOKEH_HEXAGONS -> {
            for (i in 0 until 9) {
                val cx = ((i * 57 + 12) % 85) / 100f * w + cos(p * 2f * PI.toFloat() + i) * 10.dp.toPx()
                val cy = ((i * 41 + 15) % 85) / 100f * h
                val r = (9 + (i % 3) * 4).dp.toPx()
                val hex = Path()
                for (v in 0..5) {
                    val ang = v * 60f * PI.toFloat() / 180f
                    val px = cx + cos(ang) * r
                    val py = cy + sin(ang) * r
                    if (v == 0) hex.moveTo(px, py) else hex.lineTo(px, py)
                }
                hex.close()
                drawPath(hex, Color(0xFF38BDF8).copy(alpha = 0.32f * k), style = Stroke(1.6.dp.toPx()))
            }
        }

        EffectType.DIAMOND_SPARKLES -> {
            for (i in 0 until 14) {
                val dx = ((i * 67 + 9) % 92 + 4) / 100f * w
                val dy = ((i * 43 + 11) % 88 + 6) / 100f * h
                val tw = abs(sin(p * 4f * PI.toFloat() + i))
                val s = (4 + (i % 3) * 3).dp.toPx() * tw
                val path = Path().apply {
                    moveTo(dx, dy - s)
                    lineTo(dx + s * 0.35f, dy)
                    lineTo(dx, dy + s)
                    lineTo(dx - s * 0.35f, dy)
                    close()
                }
                drawPath(path, Color.White.copy(alpha = 0.85f * tw * k))
            }
        }

        EffectType.PARTY_CONFETTI -> {
            val cols = listOf(MotionCoral, ElectricCyan, Color(0xFFFACC15), Color(0xFF39FF88))
            for (i in 0 until 24) {
                val cx = ((i * 43) % 100) / 100f * w + sin(p * 4f + i) * 8.dp.toPx()
                val cy = ((p * 1.4f + (i * 19 % 100) / 100f) % 1f) * h
                rotate(p * 360f + i * 30f, Offset(cx, cy)) {
                    drawRect(cols[i % cols.size].copy(alpha = 0.85f * k), Offset(cx - 3.dp.toPx(), cy - 1.5.dp.toPx()), Size(6.dp.toPx(), 3.dp.toPx()))
                }
            }
        }

        EffectType.GOLD_STREAMERS -> {
            for (i in 0 until 5) {
                val ribbon = Path()
                val baseX = w * (0.15f + i * 0.18f)
                for (s in 0..16) {
                    val t = s / 16f
                    val ry = ((t + p * 0.8f) % 1f) * h
                    val rx = baseX + sin(t * 6f + p * 2f * PI.toFloat() + i) * 14.dp.toPx()
                    if (s == 0) ribbon.moveTo(rx, ry) else ribbon.lineTo(rx, ry)
                }
                drawPath(ribbon, Color(0xFFFACC15).copy(alpha = 0.6f * k), style = Stroke(2.2.dp.toPx()))
            }
        }

        EffectType.SHOOTING_STARS -> {
            for (i in 0 until 5) {
                val t = (p * 1.6f + i * 0.22f) % 1f
                val sx = w * (0.2f + i * 0.15f) + t * w * 0.5f
                val sy = h * 0.08f + t * h * 0.7f
                val tx = sx - 28.dp.toPx()
                val ty = sy - 20.dp.toPx()
                drawLine(
                    brush = Brush.linearGradient(listOf(Color.Transparent, Color.White.copy(alpha = 0.9f * k)), Offset(tx, ty), Offset(sx, sy)),
                    start = Offset(tx, ty),
                    end = Offset(sx, sy),
                    strokeWidth = 2.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
        }

        EffectType.FAIRY_SPIRAL -> {
            val c = Offset(w * 0.5f, h * 0.5f)
            for (i in 0 until 24) {
                val ang = i * 0.35f + p * 2f * PI.toFloat()
                val rad = (i / 24f) * m * 0.45f
                val fx = c.x + cos(ang) * rad
                val fy = c.y + sin(ang) * rad
                val col = if (i % 2 == 0) Color(0xFFF0ABFC) else Color(0xFF67E8F9)
                drawCircle(col.copy(alpha = 0.85f * k), (1.4f + (i % 3) * 0.7f).dp.toPx(), Offset(fx, fy), blendMode = BlendMode.Plus)
            }
        }

        EffectType.NIGHT_LANTERNS -> {
            for (i in 0 until 9) {
                val lx = ((i * 51 + 10) % 85) / 100f * w + sin(p * 2f * PI.toFloat() + i) * 6.dp.toPx()
                val ly = h - ((p * 0.85f + i * 0.16f) % 1f) * h
                drawRoundRect(
                    color = Color(0xFFFB923C).copy(alpha = 0.78f * k),
                    topLeft = Offset(lx - 5.dp.toPx(), ly - 7.dp.toPx()),
                    size = Size(10.dp.toPx(), 14.dp.toPx()),
                    cornerRadius = CornerRadius(4.dp.toPx())
                )
                drawCircle(Color(0xFFFDE047).copy(alpha = 0.3f * k), 12.dp.toPx(), Offset(lx, ly), blendMode = BlendMode.Screen)
            }
        }

        EffectType.GLASS_SHEEN -> {
            val sx = ((p * 1.4f) % 1f) * (w * 1.6f) - w * 0.3f
            drawRect(
                brush = Brush.linearGradient(
                    listOf(Color.Transparent, Color.White.copy(alpha = 0.45f * k), Color.Transparent),
                    start = Offset(sx, 0f),
                    end = Offset(sx + w * 0.25f, h)
                ),
                blendMode = BlendMode.Screen
            )
        }

        else -> return false
    }
    return true
}
