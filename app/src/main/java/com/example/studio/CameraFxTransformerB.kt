package com.example.studio

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.MotionCoral
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.pow
import kotlin.math.sin

internal fun applyCameraFxPartB(
    type: EffectType,
    p: Float,
    k: Float,
    w: Float,
    h: Float,
    acc: CameraRigAccumulator
): Boolean {
    val twoPi = 2f * PI.toFloat()
    when (type) {
        // ==================== 6. ORBIT & CURVE (10) ====================
        EffectType.CIRCLE_ORBIT_CW -> {
            acc.tx += cos(p * twoPi) * w * 0.08f * k
            acc.ty += sin(p * twoPi) * h * 0.08f * k
            acc.mulUniform(1f + 0.16f * k)
        }

        EffectType.CIRCLE_ORBIT_CCW -> {
            acc.tx += cos(-p * twoPi) * w * 0.08f * k
            acc.ty += sin(-p * twoPi) * h * 0.08f * k
            acc.mulUniform(1f + 0.16f * k)
        }

        EffectType.FIGURE_EIGHT -> {
            acc.tx += sin(p * twoPi) * w * 0.10f * k
            acc.ty += sin(p * 2f * twoPi) * h * 0.06f * k
            acc.mulUniform(1f + 0.16f * k)
        }

        EffectType.LISSAJOUS_3_2 -> {
            acc.tx += sin(p * 3f * twoPi) * w * 0.07f * k
            acc.ty += cos(p * 2f * twoPi) * h * 0.07f * k
            acc.rotZ += sin(p * twoPi) * 3f * k
            acc.mulUniform(1f + 0.16f * k)
        }

        EffectType.SPIRAL_IN_ORBIT -> {
            val r = 1f - p
            acc.tx += cos(p * 2f * twoPi) * w * 0.09f * r * k
            acc.ty += sin(p * 2f * twoPi) * h * 0.09f * r * k
            acc.mulUniform(1f + (0.08f + p * 0.30f) * k)
        }

        EffectType.SPIRAL_OUT_ORBIT -> {
            val r = p
            acc.tx += cos(p * 2f * twoPi) * w * 0.09f * r * k
            acc.ty += sin(p * 2f * twoPi) * h * 0.09f * r * k
            acc.mulUniform(1f + (0.36f - p * 0.28f) * k)
        }

        EffectType.ELLIPSE_WIDE -> {
            acc.tx += cos(p * twoPi) * w * 0.14f * k
            acc.ty += sin(p * twoPi) * h * 0.03f * k
            acc.mulUniform(1f + 0.18f * k)
        }

        EffectType.ELLIPSE_TALL -> {
            acc.tx += cos(p * twoPi) * w * 0.03f * k
            acc.ty += sin(p * twoPi) * h * 0.14f * k
            acc.mulUniform(1f + 0.18f * k)
        }

        EffectType.SQUARE_PATROL -> {
            val seg = (p * 4f)
            val idx = floor(seg).toInt() % 4
            val f = seg - floor(seg)
            val (px, py) = when (idx) {
                0 -> (-1f + 2f * f) to -1f
                1 -> 1f to (-1f + 2f * f)
                2 -> (1f - 2f * f) to 1f
                else -> -1f to (1f - 2f * f)
            }
            acc.tx += px * w * 0.07f * k
            acc.ty += py * h * 0.07f * k
            acc.mulUniform(1f + 0.16f * k)
        }

        EffectType.DIAMOND_LOOP -> {
            val seg = (p * 4f)
            val idx = floor(seg).toInt() % 4
            val f = seg - floor(seg)
            val (px, py) = when (idx) {
                0 -> f to (-1f + f)
                1 -> (1f - f) to f
                2 -> -f to (1f - f)
                else -> (-1f + f) to -f
            }
            acc.tx += px * w * 0.09f * k
            acc.ty += py * h * 0.09f * k
            acc.mulUniform(1f + 0.16f * k)
        }

        // ==================== 7. CINEMA & KEN BURNS (10) ====================
        EffectType.KEN_BURNS_IN_R -> {
            acc.mulUniform(1f + (0.04f + p * 0.24f) * k)
            acc.tx += (p - 0.5f) * w * 0.10f * k
        }

        EffectType.KEN_BURNS_OUT_L -> {
            acc.mulUniform(1f + (0.28f - p * 0.24f) * k)
            acc.tx -= (p - 0.5f) * w * 0.10f * k
        }

        EffectType.DRIFT_FLOAT_UP -> {
            acc.ty -= (p - 0.5f) * h * 0.14f * k
            acc.mulUniform(1f + 0.18f * k)
        }

        EffectType.CRANE_DESCEND -> {
            acc.ty += (p - 0.5f) * h * 0.14f * k
            acc.rotX += (1f - p) * 8f * k
            acc.mulUniform(1f + 0.18f * k)
        }

        EffectType.CINE_BREATHE_PAN -> {
            acc.tx += sin(p * PI.toFloat() - PI.toFloat() * 0.5f) * w * 0.09f * k
            acc.mulUniform(1f + (0.10f + 0.08f * sin(p * PI.toFloat())) * k)
        }

        EffectType.PARALLAX_SHIFT -> {
            val s = sin(p * twoPi)
            acc.tx += s * w * 0.10f * k
            acc.rotY -= s * 12f * k
            acc.mulUniform(1f + 0.16f * k)
        }

        EffectType.DOLLY_VERTIGO_REV -> {
            acc.mulUniform(1f + (0.30f * (1f - p)) * k)
            acc.rotX -= 8f * (1f - p) * k
        }

        EffectType.SLOW_TILT_REVEAL -> {
            val inv = 1f - p
            acc.rotZ -= inv * 10f * k
            acc.mulUniform(1f + inv * 0.22f * k)
        }

        EffectType.SMOOTH_CREEP_Z -> {
            acc.mulUniform(1f + p * p * 0.36f * k)
        }

        EffectType.HORIZON_GLIDE -> {
            acc.tx += sin(p * twoPi) * w * 0.08f * k
            acc.rotZ += cos(p * twoPi) * 2.5f * k
            acc.mulUniform(1f + 0.12f * k)
        }

        // ==================== 8. OPTIC & FOCUS (10) ====================
        EffectType.STROBE_FLASH -> {
            val beat = abs(sin(p * 8f * PI.toFloat()))
            if (beat > 0.78f) {
                acc.mulUniform(1f + 0.06f * k)
            }
        }

        EffectType.PAPARAZZI_BURST -> {
            val flash = abs(sin(p * 7f * PI.toFloat()))
            if (flash > 0.80f) {
                acc.tx += sin(p * 40f) * w * 0.025f * k
                acc.mulUniform(1f + 0.08f * k)
            }
        }

        EffectType.SHUTTER_SLAM -> {
            val slam = abs(sin(p * 3f * PI.toFloat()))
            if (slam > 0.85f) {
                acc.mulUniform(1f + 0.12f * k)
            }
        }

        EffectType.RACK_FOCUS_PULSE -> {
            val s = 0.5f - 0.5f * cos(p * 2f * twoPi)
            acc.mulUniform(1f + s * 0.14f * k)
        }

        EffectType.ANAMORPHIC_SQUISH -> {
            val s = sin(p * twoPi)
            acc.scaleXMul *= 1f + (0.14f * abs(s)) * k
            acc.scaleYMul *= 1f - (0.08f * abs(s)) * k
        }

        EffectType.SQUASH_STRETCH_V -> {
            val wv = sin(p * 2f * twoPi)
            acc.scaleYMul *= 1f + wv * 0.18f * k
            acc.scaleXMul *= 1f - wv * 0.12f * k
        }

        EffectType.SQUASH_STRETCH_H -> {
            val wv = sin(p * 2f * twoPi)
            acc.scaleXMul *= 1f + wv * 0.18f * k
            acc.scaleYMul *= 1f - wv * 0.12f * k
        }

        EffectType.FISHEYE_BULGE -> {
            val pulse = 0.5f + 0.5f * sin(p * twoPi)
            acc.mulUniform(1f + (0.16f + 0.18f * pulse) * k)
        }

        EffectType.VIGNETTE_BREATHE_CAM -> {
            val breath = 0.5f - 0.5f * cos(p * twoPi)
            acc.mulUniform(1f + breath * 0.22f * k)
        }

        EffectType.CHROMATIC_JOLT -> {
            val hit = (1f - ((p * 2f) % 1f)).pow(3f)
            acc.tx += sin(p * 36f) * w * 0.05f * hit * k
            acc.mulUniform(1f + hit * 0.16f * k)
        }

        // ==================== 9. STOP-MOTION & STEP (10) ====================
        EffectType.STOPMOTION_6FPS -> {
            val idx = floor(p * 6f).toInt()
            acc.tx += sin(idx * 2.1f) * w * 0.06f * k
            acc.ty += cos(idx * 1.7f) * h * 0.06f * k
            acc.rotZ += sin(idx * 3.1f) * 6f * k
            acc.mulUniform(1f + 0.12f * k)
        }

        EffectType.CHOPPY_WALK -> {
            val idx = floor(p * 8f).toInt()
            acc.ty -= (if (idx % 2 == 0) 0f else h * 0.07f) * k
            acc.rotZ += (if (idx % 2 == 0) -3f else 3f) * k
            acc.mulUniform(1f + 0.10f * k)
        }

        EffectType.GLITCH_SNAP_CAM -> {
            val idx = floor(p * 10f).toInt()
            if (idx % 3 == 1) {
                acc.tx += sin(idx * 4.7f) * w * 0.11f * k
                acc.rotZ += 5f * k
            }
            acc.mulUniform(1f + 0.10f * k)
        }

        EffectType.STEP_ZOOM_4 -> {
            val step = (floor(p * 4f) / 3f).coerceIn(0f, 1f)
            acc.mulUniform(1f + step * 0.36f * k)
        }

        EffectType.TYPEWRITER_JERK -> {
            val step = floor(p * 5f).toInt() % 5
            acc.tx += ((step - 2) * w * 0.035f) * k
            acc.mulUniform(1f + 0.14f * k)
        }

        EffectType.TICK_TOCK_SNAP -> {
            val tick = floor(p * 4f).toInt() % 4
            val ang = when (tick) {
                0 -> 0f
                1 -> 12f
                2 -> 0f
                else -> -12f
            }
            acc.rotZ += ang * k
            acc.mulUniform(1f + 0.16f * k)
        }

        EffectType.BLINK_CUT_JUMP -> {
            val cut = floor(p * 3f).toInt() % 3
            val z = when (cut) {
                0 -> 1f
                1 -> 1f + 0.25f * k
                else -> 1f + 0.45f * k
            }
            acc.mulUniform(z)
            if (cut == 1) acc.tx -= w * 0.05f * k
            if (cut == 2) acc.tx += w * 0.05f * k
        }

        EffectType.STUTTER_REWIND -> {
            val seg = (p * 4f)
            val idx = floor(seg).toInt()
            val offset = if (idx == 2) -0.18f else idx * 0.12f
            acc.mulUniform(1f + (offset * 0.55f).coerceAtLeast(0f) * k)
            acc.tx += offset * w * 0.14f * k
        }

        EffectType.PIXEL_STEP_PAN -> {
            val step = floor(p * 6f).toInt()
            acc.tx += ((step % 3) - 1) * w * 0.06f * k
            acc.ty += ((step / 3) - 0.5f) * h * 0.06f * k
            acc.mulUniform(1f + 0.14f * k)
        }

        EffectType.FRAME_FREEZE_POP -> {
            val pop = if (p > 0.65f) ((p - 0.65f) / 0.35f) else 0f
            acc.mulUniform(1f + sin(pop * PI.toFloat()) * 0.34f * k)
        }

        // ==================== 10. ACTION & EXTREME (10) ====================
        EffectType.PARKOUR_ROLL -> {
            val roll = (p * p * (3f - 2f * p)) * 360f * k
            val dive = sin(p * PI.toFloat())
            acc.rotZ += roll
            acc.ty += dive * h * 0.10f * k
            acc.mulUniform(1f + dive * 0.28f * k)
        }

        EffectType.DRIFT_CORNER -> {
            val drift = sin(p * PI.toFloat())
            acc.tx += drift * w * 0.15f * k
            acc.rotZ -= drift * 12f * k
            acc.rotY += drift * 16f * k
            acc.mulUniform(1f + 0.18f * k)
        }

        EffectType.IMPACT_SLAM_DOWN -> {
            val slam = abs(sin(p * 2.5f * PI.toFloat())) * (1f - p * 0.7f)
            acc.ty += slam * h * 0.16f * k
            acc.rotX -= slam * 12f * k
            acc.mulUniform(1f + (0.14f + slam * 0.10f) * k)
        }

        EffectType.LAUNCH_ROCKET -> {
            val thrust = p * p
            acc.ty -= thrust * h * 0.18f * k
            acc.tx += sin(p * 65f) * w * 0.02f * k
            acc.mulUniform(1f + (0.12f + thrust * 0.20f) * k)
        }

        EffectType.VORTEX_SUCTION -> {
            acc.rotZ += p * 270f * k
            acc.mulUniform((1f - p * 0.45f * k).coerceAtLeast(0.4f))
        }

        EffectType.REBOUND_SPRING -> {
            val spr = sin(p * 5f * PI.toFloat()) * (1f - p)
            acc.tx += spr * w * 0.18f * k
            acc.rotZ += spr * 9f * k
            acc.mulUniform(1f + 0.16f * k)
        }

        EffectType.WAVE_SURF -> {
            acc.ty += sin(p * twoPi) * h * 0.09f * k
            acc.rotZ += cos(p * twoPi) * 9f * k
            acc.rotX += sin(p * twoPi) * 12f * k
            acc.mulUniform(1f + 0.18f * k)
        }

        EffectType.PENDULUM_DROP -> {
            val theta = sin(p * twoPi)
            acc.tx += theta * w * 0.14f * k
            acc.ty += (1f - cos(theta * 1.2f)) * h * 0.10f * k
            acc.rotZ += theta * 18f * k
            acc.mulUniform(1f + 0.22f * k)
        }

        EffectType.DRONE_DIVE_FPV -> {
            acc.rotZ += sin(p * twoPi) * 22f * k
            acc.rotX -= sin(p * PI.toFloat()) * 16f * k
            acc.mulUniform(1f + p * 0.32f * k)
        }

        EffectType.CHAOS_BOUNCE -> {
            acc.tx += sin(p * 4f * PI.toFloat()) * w * 0.12f * k
            acc.ty += cos(p * 6f * PI.toFloat()) * h * 0.12f * k
            acc.rotZ += sin(p * 3f * PI.toFloat()) * 12f * k
            acc.mulUniform(1f + 0.20f * k)
        }

        else -> return false
    }
    return true
}

internal fun DrawScope.drawCameraOpticalOverlay(
    type: EffectType,
    p: Float,
    k: Float
): Boolean {
    val w = size.width
    val h = size.height
    when (type) {
        EffectType.STROBE_FLASH -> {
            val flash = abs(sin(p * 8f * PI.toFloat()))
            if (flash > 0.78f) {
                drawRect(Color.White.copy(alpha = ((flash - 0.78f) / 0.22f) * 0.65f * k))
            }
        }

        EffectType.PAPARAZZI_BURST -> {
            val flash = abs(sin(p * 7f * PI.toFloat()))
            if (flash > 0.80f) {
                drawRect(Color(0xFFFEF08A).copy(alpha = ((flash - 0.80f) / 0.20f) * 0.72f * k))
            }
        }

        EffectType.SHUTTER_SLAM -> {
            val slam = abs(sin(p * 3f * PI.toFloat()))
            if (slam > 0.85f) {
                drawRect(Color.Black.copy(alpha = 0.88f * k))
            }
        }

        EffectType.SPEED_WHIP -> {
            for (i in 0 until 10) {
                val y = (i + 0.5f) / 10f * h
                val startX = ((p * 3f + i * 0.23f) % 1f) * w
                drawLine(Color.White.copy(alpha = 0.35f * k), Offset(startX, y), Offset(startX + 42.dp.toPx(), y), 1.6.dp.toPx())
            }
        }

        EffectType.WHIP_UP_DOWN -> {
            for (i in 0 until 10) {
                val x = (i + 0.5f) / 10f * w
                val startY = ((p * 3f + i * 0.23f) % 1f) * h
                drawLine(ElectricCyan.copy(alpha = 0.35f * k), Offset(x, startY), Offset(x, startY + 36.dp.toPx()), 1.6.dp.toPx())
            }
        }

        EffectType.WHIP_DIAGONAL -> {
            for (i in 0 until 8) {
                val t = ((p * 3f + i * 0.25f) % 1f)
                val sx = t * w
                val sy = (i / 8f) * h
                drawLine(MotionCoral.copy(alpha = 0.35f * k), Offset(sx, sy), Offset(sx + 24.dp.toPx(), sy + 24.dp.toPx()), 1.6.dp.toPx())
            }
        }

        EffectType.FISHEYE_BULGE -> {
            drawRect(
                Brush.radialGradient(
                    listOf(Color.Transparent, Color.Black.copy(alpha = 0.58f * k)),
                    Offset(w * 0.5f, h * 0.5f),
                    maxOf(w, h) * 0.56f
                )
            )
        }

        EffectType.VIGNETTE_BREATHE_CAM -> {
            val pulse = 0.5f - 0.5f * cos(p * 2f * PI.toFloat())
            drawRect(
                Brush.radialGradient(
                    listOf(Color.Transparent, Color.Black.copy(alpha = (0.35f + 0.40f * pulse) * k)),
                    Offset(w * 0.5f, h * 0.5f),
                    maxOf(w, h) * 0.60f
                )
            )
        }

        EffectType.CHROMATIC_JOLT -> {
            val hit = (1f - ((p * 2f) % 1f)).pow(3f)
            if (hit > 0.1f) {
                drawRect(MotionCoral.copy(alpha = 0.40f * hit * k), Offset(3.dp.toPx(), 0f), Size(w - 6.dp.toPx(), h), style = Stroke(3.dp.toPx()))
                drawRect(ElectricCyan.copy(alpha = 0.40f * hit * k), Offset(0f, 3.dp.toPx()), Size(w, h - 6.dp.toPx()), style = Stroke(3.dp.toPx()))
            }
        }

        EffectType.RACK_FOCUS_PULSE -> {
            val blurPulse = abs(sin(p * 2f * PI.toFloat()))
            drawRect(Color(0xFFE0F2FE).copy(alpha = 0.16f * blurPulse * k))
        }

        else -> return false
    }
    return true
}
