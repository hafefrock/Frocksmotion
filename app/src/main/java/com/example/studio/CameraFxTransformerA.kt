package com.example.studio

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.pow
import kotlin.math.sin

internal class CameraRigAccumulator {
    var scaleXMul: Float = 1f
    var scaleYMul: Float = 1f
    var tx: Float = 0f
    var ty: Float = 0f
    var rotZ: Float = 0f
    var rotX: Float = 0f
    var rotY: Float = 0f
    var pivotX: Float = 0.5f
    var pivotY: Float = 0.5f

    fun mulUniform(s: Float) {
        scaleXMul *= s
        scaleYMul *= s
    }
}

internal fun applyCameraFxPartA(
    type: EffectType,
    p: Float,
    k: Float,
    w: Float,
    h: Float,
    acc: CameraRigAccumulator
): Boolean {
    val twoPi = 2f * PI.toFloat()
    when (type) {
        // ==================== 1. ZOOM & DOLLY (10) ====================
        EffectType.BEAT_ZOOM -> {
            val beat = (p * 2f) % 1f
            val bump = (1f - beat) * (1f - beat)
            acc.mulUniform(1f + bump * 0.24f * k)
        }

        EffectType.DOLLY_ZOOM -> {
            acc.mulUniform(1f + 0.30f * p * k)
            acc.rotX += 7f * p * k
        }

        EffectType.CRASH_ZOOM_IN -> {
            val curve = p.pow(3f)
            acc.mulUniform(1f + curve * 0.52f * k)
            acc.rotZ += curve * 4f * k
        }

        EffectType.PULL_BACK_SNAP -> {
            val decay = (1f - p).pow(2.4f)
            acc.mulUniform(1f + decay * 0.48f * k)
        }

        EffectType.BREATHE_SLOW -> {
            val breath = 0.5f - 0.5f * cos(p * twoPi)
            acc.mulUniform(1f + breath * 0.14f * k)
        }

        EffectType.TRIPLE_PUMP -> {
            val sub = (p * 3f) % 1f
            val kick = (1f - sub).pow(2f)
            acc.mulUniform(1f + kick * 0.26f * k)
        }

        EffectType.ELASTIC_ZOOM -> {
            val spring = 1f - cos(p * 4.5f * PI.toFloat()) * (1f - p)
            acc.mulUniform(1f + spring * 0.24f * k)
        }

        EffectType.CORNER_ZOOM_TL -> {
            acc.pivotX = 0.15f
            acc.pivotY = 0.15f
            acc.mulUniform(1f + sin(p * PI.toFloat()) * 0.34f * k)
        }

        EffectType.CORNER_ZOOM_BR -> {
            acc.pivotX = 0.85f
            acc.pivotY = 0.85f
            acc.mulUniform(1f + sin(p * PI.toFloat()) * 0.34f * k)
        }

        EffectType.VERTIGO_Z -> {
            val s = sin(p * twoPi)
            acc.scaleXMul *= 1f + (0.14f + 0.10f * s) * k
            acc.scaleYMul *= 1f + (0.14f - 0.08f * s) * k
            acc.rotX += s * 10f * k
        }

        // ==================== 2. SHAKE & BEAT (10) ====================
        EffectType.HANDHELD_SHAKE -> {
            acc.tx += sin(p * 19f) * w * 0.045f * k
            acc.ty += cos(p * 23f) * h * 0.045f * k
            acc.rotZ += sin(p * 13f) * 2.6f * k
            acc.mulUniform(1f + 0.08f * k)
        }

        EffectType.QUAKE_IMPACT -> {
            val burst = abs(sin(p * 4f * PI.toFloat()))
            acc.tx += sin(p * 72f) * w * 0.065f * burst * k
            acc.ty += cos(p * 64f) * h * 0.065f * burst * k
            acc.rotZ += sin(p * 55f) * 4.5f * burst * k
            acc.mulUniform(1f + 0.11f * k)
        }

        EffectType.HEART_THROB -> {
            val phase = (p * 2f) % 1f
            val pulse = when {
                phase < 0.25f -> sin(phase / 0.25f * PI.toFloat())
                phase in 0.30f..0.55f -> sin((phase - 0.30f) / 0.25f * PI.toFloat()) * 0.65f
                else -> 0f
            }
            acc.mulUniform(1f + pulse * 0.22f * k)
        }

        EffectType.BASS_KICK_LOW -> {
            val hit = (1f - ((p * 2f) % 1f)).pow(3f)
            acc.ty += hit * h * 0.12f * k
            acc.mulUniform(1f + (0.08f + hit * 0.12f) * k)
        }

        EffectType.SNARE_POP -> {
            val sub = (p * 2f) % 1f
            val pop = if (sub < 0.35f) sin(sub / 0.35f * PI.toFloat()) else 0f
            acc.tx -= pop * w * 0.07f * k
            acc.ty -= pop * h * 0.07f * k
            acc.rotZ -= pop * 4.5f * k
            acc.mulUniform(1f + (0.06f + pop * 0.10f) * k)
        }

        EffectType.MICRO_JITTERS -> {
            acc.tx += sin(p * 90f) * w * 0.018f * k
            acc.ty += cos(p * 105f) * h * 0.018f * k
            acc.mulUniform(1f + 0.04f * k)
        }

        EffectType.EARTH_SHOCK_X -> {
            val wave = sin(p * 10f * PI.toFloat()) * (1f - p)
            acc.tx += wave * w * 0.12f * k
            acc.mulUniform(1f + 0.10f * k)
        }

        EffectType.TURBULENCE_JET -> {
            acc.tx += (sin(p * 27f) + cos(p * 11f)) * w * 0.035f * k
            acc.ty += (cos(p * 31f) - sin(p * 15f)) * h * 0.035f * k
            acc.rotZ += sin(p * 17f) * 6f * k
            acc.mulUniform(1f + 0.12f * k)
        }

        EffectType.DROP_BOUNCE_CAM -> {
            val bounce = abs(sin(p * 3f * PI.toFloat())) * (1f - p * 0.55f)
            acc.ty -= bounce * h * 0.14f * k
            acc.mulUniform(1f + 0.12f * k)
        }

        EffectType.PUNCH_IMPACT_CW -> {
            val t = (p * 2f) % 1f
            val punch = (1f - t).pow(2.5f)
            acc.rotZ += punch * 14f * k
            acc.mulUniform(1f + punch * 0.28f * k)
        }

        // ==================== 3. PAN & WHIP (10) ====================
        EffectType.SPEED_WHIP -> {
            val whip = sin(p * twoPi)
            acc.tx += whip * w * 0.14f * k
            acc.mulUniform(1f + (0.10f + abs(whip) * 0.10f) * k)
        }

        EffectType.WHIP_UP_DOWN -> {
            val whip = sin(p * twoPi)
            acc.ty += whip * h * 0.14f * k
            acc.mulUniform(1f + (0.10f + abs(whip) * 0.10f) * k)
        }

        EffectType.WHIP_DIAGONAL -> {
            val whip = sin(p * twoPi)
            acc.tx += whip * w * 0.11f * k
            acc.ty += whip * h * 0.11f * k
            acc.rotZ += whip * 5f * k
            acc.mulUniform(1f + 0.14f * k)
        }

        EffectType.SLIDE_LEFT_SNAP -> {
            val ease = (1f - p).pow(2.6f)
            acc.tx += ease * w * 0.24f * k
            acc.mulUniform(1f + 0.08f * k)
        }

        EffectType.SLIDE_RIGHT_SNAP -> {
            val ease = (1f - p).pow(2.6f)
            acc.tx -= ease * w * 0.24f * k
            acc.mulUniform(1f + 0.08f * k)
        }

        EffectType.PAN_PATROL_H -> {
            val pan = sin(p * twoPi)
            acc.tx += pan * w * 0.16f * k
            acc.mulUniform(1f + 0.22f * k)
        }

        EffectType.ELEVATOR_SCAN_V -> {
            val scan = cos(p * twoPi)
            acc.ty += scan * h * 0.16f * k
            acc.mulUniform(1f + 0.22f * k)
        }

        EffectType.L_SHAPE_GLIDE -> {
            val xPhase = (p * 2f).coerceAtMost(1f)
            val yPhase = ((p - 0.5f) * 2f).coerceIn(0f, 1f)
            acc.tx += (xPhase - 0.5f) * w * 0.16f * k
            acc.ty -= (yPhase - 0.5f) * h * 0.16f * k
            acc.mulUniform(1f + 0.18f * k)
        }

        EffectType.SNAP_PAN_RUSH -> {
            val rush = sin(p.pow(4f) * PI.toFloat())
            acc.tx += rush * w * 0.28f * k
            acc.mulUniform(1f + (0.08f + rush * 0.12f) * k)
        }

        EffectType.DRONE_STRAFE -> {
            val s = sin(p * twoPi)
            acc.tx += s * w * 0.14f * k
            acc.rotZ -= s * 6.5f * k
            acc.rotY += s * 8f * k
            acc.mulUniform(1f + 0.16f * k)
        }

        // ==================== 4. ROTATE & SWING (10) ====================
        EffectType.PENDULUM_SWAY -> {
            acc.rotZ += sin(p * twoPi) * 8f * k
            acc.tx += sin(p * twoPi) * w * 0.055f * k
            acc.mulUniform(1f + 0.16f * k)
        }

        EffectType.SPIN_360_CW -> {
            val ease = p * p * (3f - 2f * p)
            acc.rotZ += ease * 360f * k
        }

        EffectType.SPIN_360_CCW -> {
            val ease = p * p * (3f - 2f * p)
            acc.rotZ -= ease * 360f * k
        }

        EffectType.DUTCH_TILT_LOCK -> {
            acc.rotZ += sin(p * twoPi) * 16f * k
            acc.mulUniform(1f + 0.20f * k)
        }

        EffectType.METRONOME_TICK -> {
            val step = floor(p * 4f).toInt()
            val angle = if (step % 2 == 0) 9f else -9f
            acc.rotZ += angle * k
            acc.mulUniform(1f + 0.14f * k)
        }

        EffectType.BARREL_ROLL -> {
            val roll = sin(p * twoPi) * 26f * k
            acc.rotZ += roll
            acc.mulUniform(1f + (0.22f + 0.12f * abs(sin(p * twoPi))) * k)
        }

        EffectType.TORNADO_TWIST -> {
            acc.rotZ += p * 180f * k
            acc.mulUniform(1f + p * 0.35f * k)
        }

        EffectType.ANCHOR_SWING_TOP -> {
            acc.pivotX = 0.5f
            acc.pivotY = 0f
            acc.rotZ += sin(p * twoPi) * 11f * k
            acc.mulUniform(1f + 0.16f * k)
        }

        EffectType.ANCHOR_SWING_BOT -> {
            acc.pivotX = 0.5f
            acc.pivotY = 1f
            acc.rotZ += sin(p * twoPi) * 11f * k
            acc.mulUniform(1f + 0.16f * k)
        }

        EffectType.ZIGZAG_ROCK -> {
            val saw = 4f * abs((p * 2f) % 1f - 0.5f) - 1f
            acc.rotZ += saw * 13f * k
            acc.mulUniform(1f + 0.15f * k)
        }

        // ==================== 5. 3D PERSPECTIVE (10) ====================
        EffectType.TILT_3D -> {
            acc.rotY += sin(p * twoPi) * 16f * k
            acc.rotX += cos(p * twoPi) * 12f * k
            acc.mulUniform(1f + 0.08f * k)
        }

        EffectType.PITCH_NOD_3D -> {
            acc.rotX += sin(p * twoPi) * 22f * k
            acc.mulUniform(1f + 0.06f * k)
        }

        EffectType.YAW_TURN_3D -> {
            acc.rotY += sin(p * twoPi) * 24f * k
            acc.mulUniform(1f + 0.06f * k)
        }

        EffectType.CARD_FLIP_3D -> {
            acc.rotY += (p * p * (3f - 2f * p)) * 360f * k
        }

        EffectType.DOOR_SWING_L -> {
            acc.pivotX = 0f
            acc.pivotY = 0.5f
            acc.rotY += sin(p * PI.toFloat()) * 32f * k
        }

        EffectType.DOOR_SWING_R -> {
            acc.pivotX = 1f
            acc.pivotY = 0.5f
            acc.rotY -= sin(p * PI.toFloat()) * 32f * k
        }

        EffectType.HERO_LOW_ANGLE -> {
            val lift = 0.5f + 0.5f * sin(p * PI.toFloat())
            acc.rotX += 20f * lift * k
            acc.ty -= h * 0.04f * lift * k
            acc.mulUniform(1f + 0.14f * lift * k)
        }

        EffectType.TOP_DOWN_LOOK -> {
            val dip = 0.5f + 0.5f * sin(p * PI.toFloat())
            acc.rotX -= 22f * dip * k
            acc.ty += h * 0.04f * dip * k
            acc.mulUniform(1f + 0.12f * dip * k)
        }

        EffectType.ISOMETRIC_FLOAT -> {
            acc.rotX += 14f * k
            acc.rotY += -14f * k
            acc.rotZ += 6f * k
            acc.ty += sin(p * twoPi) * h * 0.05f * k
            acc.mulUniform(1f + 0.08f * k)
        }

        EffectType.GYRO_TUMBLE_3D -> {
            acc.rotX += sin(p * twoPi) * 20f * k
            acc.rotY += cos(p * twoPi) * 20f * k
            acc.rotZ += sin(p * 4f * PI.toFloat()) * 10f * k
            acc.mulUniform(1f + 0.10f * k)
        }

        else -> return false
    }
    return true
}
