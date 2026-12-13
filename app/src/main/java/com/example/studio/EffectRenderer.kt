package com.example.studio

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp

data class ActiveEffectInstance(
    val effect: StudioEffect,
    val progress: Float,
    val intensity: Float
)

fun Modifier.applyActiveCameraEffects(
    activeEffects: List<ActiveEffectInstance>
): Modifier = this.graphicsLayer {
    val acc = CameraRigAccumulator()
    val w = size.width.coerceAtLeast(1f)
    val h = size.height.coerceAtLeast(1f)

    activeEffects.forEach { inst ->
        if (inst.effect.category != EffectCategory.CAMERA) return@forEach
        val p = inst.progress
        val k = inst.intensity.coerceIn(0f, 1f)
        if (!applyCameraFxPartA(inst.effect.type, p, k, w, h, acc)) {
            applyCameraFxPartB(inst.effect.type, p, k, w, h, acc)
        }
    }

    scaleX = acc.scaleXMul
    scaleY = acc.scaleYMul
    translationX = acc.tx
    translationY = acc.ty
    rotationZ = acc.rotZ
    rotationX = acc.rotX
    rotationY = acc.rotY
    transformOrigin = TransformOrigin(acc.pivotX, acc.pivotY)
    cameraDistance = 14f * density
}

fun Modifier.applyActiveColorGrade(
    activeEffects: List<ActiveEffectInstance>
): Modifier {
    val colorEffect = activeEffects.lastOrNull { it.effect.category == EffectCategory.COLOR }
        ?: return this

    val matrix = buildColorGradeMatrix(colorEffect.effect.type, colorEffect.intensity)
    return this.drawWithContent {
        drawIntoCanvas { canvas ->
            val paint = Paint().apply {
                colorFilter = ColorFilter.colorMatrix(matrix)
            }
            canvas.saveLayer(Rect(0f, 0f, size.width, size.height), paint)
            this@drawWithContent.drawContent()
            canvas.restore()
        }
    }
}

@Composable
fun EffectOverlayCanvas(
    activeEffects: List<ActiveEffectInstance>,
    modifier: Modifier = Modifier
) {
    if (activeEffects.isEmpty()) return

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        activeEffects.forEach { inst ->
            val p = inst.progress
            val k = inst.intensity.coerceIn(0f, 1f)
            if (drawVideoFxPartA(inst.effect.type, p, k)) return@forEach
            if (drawVideoFxPartB(inst.effect.type, p, k)) return@forEach
            if (drawCameraOpticalOverlay(inst.effect.type, p, k)) return@forEach

            when (inst.effect.type) {
                EffectType.NIGHT_VISION -> {
                    val step = 5.dp.toPx()
                    var y = 0f
                    while (y < h) {
                        drawLine(
                            color = Color(0xFF39FF88).copy(alpha = 0.12f * k),
                            start = Offset(0f, y),
                            end = Offset(w, y),
                            strokeWidth = 1.dp.toPx()
                        )
                        y += step
                    }
                }

                else -> Unit
            }
        }
    }
}
