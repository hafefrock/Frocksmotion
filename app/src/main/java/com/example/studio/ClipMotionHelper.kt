package com.example.studio

import kotlin.math.abs
import kotlin.math.pow

data class ClipMotionState(
    val alpha: Float = 1f,
    val txNorm: Float = 0f,
    val tyNorm: Float = 0f,
    val scale: Float = 1f,
    val rotationDeg: Float = 0f,
    val wipeFraction: Float = 1f
)

data class ActiveTransitionState(
    val outgoingClip: CompositionClip,
    val incomingClip: CompositionClip,
    val type: ClipTransitionType,
    val progress: Float
)

object ClipMotionHelper {

    private fun easeOutCubic(t: Float): Float {
        val inv = 1f - t.coerceIn(0f, 1f)
        return 1f - inv * inv * inv
    }

    private fun easeOutBack(t: Float): Float {
        val x = t.coerceIn(0f, 1f)
        val c1 = 1.70158f
        val c3 = c1 + 1f
        return 1f + c3 * (x - 1f).pow(3) + c1 * (x - 1f).pow(2)
    }

    fun resolveClipMotion(
        timeMs: Long,
        startMs: Long,
        endMs: Long,
        inAnim: ClipAnimType,
        outAnim: ClipAnimType,
        inDurationMs: Long,
        outDurationMs: Long,
        isRestPreview: Boolean = false
    ): ClipMotionState {
        if (isRestPreview && timeMs == startMs) {
            return ClipMotionState()
        }
        val clipLen = (endMs - startMs).coerceAtLeast(1L)
        val elapsed = (timeMs - startMs).coerceAtLeast(0L)
        val remaining = (endMs - timeMs).coerceAtLeast(0L)
        val effIn = if (inAnim != ClipAnimType.NONE) inDurationMs.coerceAtMost(clipLen / 2L) else 0L
        val effOut = if (outAnim != ClipAnimType.NONE) outDurationMs.coerceAtMost(clipLen / 2L) else 0L

        if (effIn > 0L && elapsed < effIn) {
            val raw = (elapsed.toFloat() / effIn.toFloat()).coerceIn(0f, 1f)
            return applyAnim(inAnim, raw)
        }
        if (effOut > 0L && remaining < effOut) {
            val raw = (remaining.toFloat() / effOut.toFloat()).coerceIn(0f, 1f)
            return applyAnim(outAnim, raw)
        }
        return ClipMotionState()
    }

    private fun applyAnim(type: ClipAnimType, rawP: Float): ClipMotionState {
        val e = easeOutCubic(rawP)
        val inv = 1f - e
        return when (type) {
            ClipAnimType.NONE -> ClipMotionState()
            ClipAnimType.FADE -> ClipMotionState(alpha = e)
            ClipAnimType.SLIDE_LEFT -> ClipMotionState(alpha = (e * 1.4f).coerceIn(0f, 1f), txNorm = inv)
            ClipAnimType.SLIDE_RIGHT -> ClipMotionState(alpha = (e * 1.4f).coerceIn(0f, 1f), txNorm = -inv)
            ClipAnimType.SLIDE_UP -> ClipMotionState(alpha = (e * 1.4f).coerceIn(0f, 1f), tyNorm = inv)
            ClipAnimType.SLIDE_DOWN -> ClipMotionState(alpha = (e * 1.4f).coerceIn(0f, 1f), tyNorm = -inv)
            ClipAnimType.ZOOM_IN -> ClipMotionState(alpha = (e * 1.3f).coerceIn(0f, 1f), scale = 0.35f + 0.65f * e)
            ClipAnimType.ZOOM_OUT -> ClipMotionState(alpha = (e * 1.3f).coerceIn(0f, 1f), scale = 1.65f - 0.65f * e)
            ClipAnimType.SPIN_IN -> ClipMotionState(
                alpha = (e * 1.3f).coerceIn(0f, 1f),
                scale = 0.45f + 0.55f * e,
                rotationDeg = -180f * inv
            )
            ClipAnimType.BOUNCE_IN -> {
                val b = easeOutBack(rawP)
                ClipMotionState(alpha = (rawP * 2f).coerceIn(0f, 1f), scale = b.coerceAtLeast(0.1f))
            }
            ClipAnimType.WIPE_HORIZ -> ClipMotionState(wipeFraction = e.coerceIn(0.01f, 1f))
        }
    }

    fun resolveActiveTransition(
        clips: List<CompositionClip>,
        timeMs: Long
    ): ActiveTransitionState? {
        if (clips.size < 2) return null
        val sorted = clips.sortedBy { it.startMs }
        for (i in 0 until sorted.lastIndex) {
            val left = sorted[i]
            val right = sorted[i + 1]
            if (left.transitionOut == ClipTransitionType.NONE) continue
            if (abs(left.endMs - right.startMs) > 120L) continue
            val junctionMs = left.endMs
            val dur = left.transitionDurationMs.coerceIn(200L, 2000L)
            val half = dur / 2L
            val startWin = junctionMs - half
            val endWin = junctionMs + half
            if (timeMs in startWin..endWin) {
                val progress = ((timeMs - startWin).toFloat() / dur.toFloat()).coerceIn(0f, 1f)
                return ActiveTransitionState(
                    outgoingClip = left,
                    incomingClip = right,
                    type = left.transitionOut,
                    progress = progress
                )
            }
        }
        return null
    }
}
