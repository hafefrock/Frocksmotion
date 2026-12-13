package com.example.studio

import android.graphics.Canvas as AndroidCanvas
import android.graphics.Paint as AndroidPaint
import android.graphics.Path as AndroidPath
import android.graphics.RectF as AndroidRectF
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

object OverlayShapeRenderer {

    fun drawComposeShape(
        scope: DrawScope,
        shape: OverlayShape,
        color: Color,
        alpha: Float
    ) = with(scope) {
        val w = size.width
        val h = size.height
        val cx = w * 0.5f
        val cy = h * 0.5f
        val r = minOf(w, h) * 0.42f
        val c = color.copy(alpha = alpha.coerceIn(0f, 1f))
        val stroke = Stroke(width = (r * 0.14f).coerceAtLeast(2.5f), cap = StrokeCap.Round, join = StrokeJoin.Round)

        when (shape) {
            OverlayShape.STAR -> {
                val path = Path()
                for (i in 0 until 10) {
                    val rad = if (i % 2 == 0) r else r * 0.44f
                    val angle = -PI / 2.0 + i * PI / 5.0
                    val x = cx + (cos(angle) * rad).toFloat()
                    val y = cy + (sin(angle) * rad).toFloat()
                    if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                }
                path.close()
                drawPath(path, color = c)
            }

            OverlayShape.HEART -> {
                val path = Path().apply {
                    moveTo(cx, cy + r * 0.78f)
                    cubicTo(cx - r * 1.15f, cy + r * 0.15f, cx - r * 0.95f, cy - r * 0.85f, cx, cy - r * 0.28f)
                    cubicTo(cx + r * 0.95f, cy - r * 0.85f, cx + r * 1.15f, cy + r * 0.15f, cx, cy + r * 0.78f)
                    close()
                }
                drawPath(path, color = c)
            }

            OverlayShape.BOLT -> {
                val path = Path().apply {
                    moveTo(cx + r * 0.14f, cy - r)
                    lineTo(cx - r * 0.52f, cy + r * 0.06f)
                    lineTo(cx - r * 0.02f, cy + r * 0.06f)
                    lineTo(cx - r * 0.22f, cy + r)
                    lineTo(cx + r * 0.56f, cy - r * 0.10f)
                    lineTo(cx + r * 0.05f, cy - r * 0.10f)
                    close()
                }
                drawPath(path, color = c)
            }

            OverlayShape.CROWN -> {
                val path = Path().apply {
                    moveTo(cx - r * 0.85f, cy + r * 0.55f)
                    lineTo(cx - r * 0.92f, cy - r * 0.40f)
                    lineTo(cx - r * 0.36f, cy + r * 0.08f)
                    lineTo(cx, cy - r * 0.62f)
                    lineTo(cx + r * 0.36f, cy + r * 0.08f)
                    lineTo(cx + r * 0.92f, cy - r * 0.40f)
                    lineTo(cx + r * 0.85f, cy + r * 0.55f)
                    close()
                }
                drawPath(path, color = c)
            }

            OverlayShape.ARROW_RIGHT -> {
                val path = Path().apply {
                    moveTo(cx - r * 0.9f, cy - r * 0.26f)
                    lineTo(cx + r * 0.12f, cy - r * 0.26f)
                    lineTo(cx + r * 0.12f, cy - r * 0.68f)
                    lineTo(cx + r * 0.94f, cy)
                    lineTo(cx + r * 0.12f, cy + r * 0.68f)
                    lineTo(cx + r * 0.12f, cy + r * 0.26f)
                    lineTo(cx - r * 0.9f, cy + r * 0.26f)
                    close()
                }
                drawPath(path, color = c)
            }

            OverlayShape.CIRCLE_RING -> {
                drawCircle(color = c, radius = r * 0.86f, center = Offset(cx, cy), style = stroke)
                drawCircle(color = c.copy(alpha = alpha * 0.3f), radius = r * 0.55f, center = Offset(cx, cy), style = Stroke(width = stroke.width * 0.5f))
            }

            OverlayShape.NEON_FRAME -> {
                drawRoundRect(
                    color = c,
                    topLeft = Offset(cx - r * 0.95f, cy - r * 0.68f),
                    size = Size(r * 1.9f, r * 1.36f),
                    cornerRadius = CornerRadius(r * 0.2f, r * 0.2f),
                    style = stroke
                )
            }

            OverlayShape.LIVE_BADGE -> {
                drawRoundRect(
                    color = Color(0xFFFF3D6B).copy(alpha = alpha),
                    topLeft = Offset(cx - r * 0.95f, cy - r * 0.45f),
                    size = Size(r * 1.9f, r * 0.9f),
                    cornerRadius = CornerRadius(r * 0.45f, r * 0.45f)
                )
                drawCircle(
                    color = Color.White.copy(alpha = alpha),
                    radius = r * 0.22f,
                    center = Offset(cx - r * 0.46f, cy)
                )
                drawRoundRect(
                    color = Color.White.copy(alpha = alpha),
                    topLeft = Offset(cx - r * 0.08f, cy - r * 0.16f),
                    size = Size(r * 0.68f, r * 0.32f),
                    cornerRadius = CornerRadius(r * 0.1f, r * 0.1f)
                )
            }

            OverlayShape.SPARKLE -> {
                val path = Path().apply {
                    moveTo(cx, cy - r)
                    quadraticTo(cx, cy, cx + r, cy)
                    quadraticTo(cx, cy, cx, cy + r)
                    quadraticTo(cx, cy, cx - r, cy)
                    quadraticTo(cx, cy, cx, cy - r)
                    close()
                }
                drawPath(path, color = c)
            }

            OverlayShape.PLAY_BADGE -> {
                drawCircle(color = c.copy(alpha = alpha * 0.24f), radius = r * 0.92f, center = Offset(cx, cy))
                drawCircle(color = c, radius = r * 0.92f, center = Offset(cx, cy), style = stroke)
                val tri = Path().apply {
                    moveTo(cx - r * 0.28f, cy - r * 0.42f)
                    lineTo(cx + r * 0.48f, cy)
                    lineTo(cx - r * 0.28f, cy + r * 0.42f)
                    close()
                }
                drawPath(tri, color = c)
            }
        }
    }

    fun drawAndroidShape(
        canvas: AndroidCanvas,
        shape: OverlayShape,
        cx: Float,
        cy: Float,
        halfSize: Float,
        colorArgb: Int,
        alpha: Float
    ) {
        val r = halfSize * 0.84f
        val paint = AndroidPaint(AndroidPaint.ANTI_ALIAS_FLAG).apply {
            color = colorArgb
            this.alpha = (alpha.coerceIn(0f, 1f) * 255).toInt()
            style = AndroidPaint.Style.FILL
            strokeCap = AndroidPaint.Cap.ROUND
            strokeJoin = AndroidPaint.Join.ROUND
        }
        val strokeW = (r * 0.14f).coerceAtLeast(3f)

        when (shape) {
            OverlayShape.STAR -> {
                val path = AndroidPath()
                for (i in 0 until 10) {
                    val rad = if (i % 2 == 0) r else r * 0.44f
                    val angle = -PI / 2.0 + i * PI / 5.0
                    val x = cx + (cos(angle) * rad).toFloat()
                    val y = cy + (sin(angle) * rad).toFloat()
                    if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                }
                path.close()
                canvas.drawPath(path, paint)
            }

            OverlayShape.HEART -> {
                val path = AndroidPath().apply {
                    moveTo(cx, cy + r * 0.78f)
                    cubicTo(cx - r * 1.15f, cy + r * 0.15f, cx - r * 0.95f, cy - r * 0.85f, cx, cy - r * 0.28f)
                    cubicTo(cx + r * 0.95f, cy - r * 0.85f, cx + r * 1.15f, cy + r * 0.15f, cx, cy + r * 0.78f)
                    close()
                }
                canvas.drawPath(path, paint)
            }

            OverlayShape.BOLT -> {
                val path = AndroidPath().apply {
                    moveTo(cx + r * 0.14f, cy - r)
                    lineTo(cx - r * 0.52f, cy + r * 0.06f)
                    lineTo(cx - r * 0.02f, cy + r * 0.06f)
                    lineTo(cx - r * 0.22f, cy + r)
                    lineTo(cx + r * 0.56f, cy - r * 0.10f)
                    lineTo(cx + r * 0.05f, cy - r * 0.10f)
                    close()
                }
                canvas.drawPath(path, paint)
            }

            OverlayShape.CROWN -> {
                val path = AndroidPath().apply {
                    moveTo(cx - r * 0.85f, cy + r * 0.55f)
                    lineTo(cx - r * 0.92f, cy - r * 0.40f)
                    lineTo(cx - r * 0.36f, cy + r * 0.08f)
                    lineTo(cx, cy - r * 0.62f)
                    lineTo(cx + r * 0.36f, cy + r * 0.08f)
                    lineTo(cx + r * 0.92f, cy - r * 0.40f)
                    lineTo(cx + r * 0.85f, cy + r * 0.55f)
                    close()
                }
                canvas.drawPath(path, paint)
            }

            OverlayShape.ARROW_RIGHT -> {
                val path = AndroidPath().apply {
                    moveTo(cx - r * 0.9f, cy - r * 0.26f)
                    lineTo(cx + r * 0.12f, cy - r * 0.26f)
                    lineTo(cx + r * 0.12f, cy - r * 0.68f)
                    lineTo(cx + r * 0.94f, cy)
                    lineTo(cx + r * 0.12f, cy + r * 0.68f)
                    lineTo(cx + r * 0.12f, cy + r * 0.26f)
                    lineTo(cx - r * 0.9f, cy + r * 0.26f)
                    close()
                }
                canvas.drawPath(path, paint)
            }

            OverlayShape.CIRCLE_RING -> {
                paint.style = AndroidPaint.Style.STROKE
                paint.strokeWidth = strokeW
                canvas.drawCircle(cx, cy, r * 0.86f, paint)
            }

            OverlayShape.NEON_FRAME -> {
                paint.style = AndroidPaint.Style.STROKE
                paint.strokeWidth = strokeW
                val rect = AndroidRectF(cx - r * 0.95f, cy - r * 0.68f, cx + r * 0.95f, cy + r * 0.68f)
                canvas.drawRoundRect(rect, r * 0.2f, r * 0.2f, paint)
            }

            OverlayShape.LIVE_BADGE -> {
                paint.color = android.graphics.Color.argb((alpha * 255).toInt(), 255, 61, 107)
                val rect = AndroidRectF(cx - r * 0.95f, cy - r * 0.45f, cx + r * 0.95f, cy + r * 0.45f)
                canvas.drawRoundRect(rect, r * 0.45f, r * 0.45f, paint)
                paint.color = android.graphics.Color.argb((alpha * 255).toInt(), 255, 255, 255)
                canvas.drawCircle(cx - r * 0.46f, cy, r * 0.22f, paint)
                val bar = AndroidRectF(cx - r * 0.08f, cy - r * 0.16f, cx + r * 0.60f, cy + r * 0.16f)
                canvas.drawRoundRect(bar, r * 0.1f, r * 0.1f, paint)
            }

            OverlayShape.SPARKLE -> {
                val path = AndroidPath().apply {
                    moveTo(cx, cy - r)
                    quadTo(cx, cy, cx + r, cy)
                    quadTo(cx, cy, cx, cy + r)
                    quadTo(cx, cy, cx - r, cy)
                    quadTo(cx, cy, cx, cy - r)
                    close()
                }
                canvas.drawPath(path, paint)
            }

            OverlayShape.PLAY_BADGE -> {
                paint.style = AndroidPaint.Style.STROKE
                paint.strokeWidth = strokeW
                canvas.drawCircle(cx, cy, r * 0.92f, paint)
                paint.style = AndroidPaint.Style.FILL
                val tri = AndroidPath().apply {
                    moveTo(cx - r * 0.28f, cy - r * 0.42f)
                    lineTo(cx + r * 0.48f, cy)
                    lineTo(cx - r * 0.28f, cy + r * 0.42f)
                    close()
                }
                canvas.drawPath(tri, paint)
            }
        }
    }
}
