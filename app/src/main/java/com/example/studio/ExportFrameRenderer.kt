package com.example.studio

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.BlurMaskFilter
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.media.MediaMetadataRetriever
import androidx.core.content.res.ResourcesCompat
import com.example.R
import java.io.File
import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * Renders an exact frame of a StudioSnapshot at timeMs onto an Android Canvas for MP4 export.
 */
class ExportFrameRenderer(
    private val context: Context,
    private val snapshot: StudioSnapshot,
    private val totalDurationMs: Long,
    private val width: Int,
    private val height: Int
) {
    private val heroBackdrop: Bitmap? by lazy {
        BitmapFactory.decodeResource(context.resources, R.drawable.img_studio_hero_1797148789322)
    }
    private val typefaceCache = mutableMapOf<Int, Typeface?>()
    private val imageCache = mutableMapOf<String, Bitmap?>()
    private val videoRetrievers = mutableMapOf<String, MediaMetadataRetriever>()

    fun renderFrame(canvas: Canvas, timeMs: Long) {
        canvas.drawColor(Color.rgb(9, 10, 15))

        val progress = if (totalDurationMs > 0L) {
            (timeMs.toFloat() / totalDurationMs.toFloat()).coerceIn(0f, 1f)
        } else 0f

        val activeEffects = collectActiveEffects(timeMs)
        val allFx = activeEffects.filter { it.first == EffectTarget.ALL }.map { it.second }
        val bgFx = activeEffects.filter { it.first == EffectTarget.BACKGROUND }.map { it.second }
        val textFx = activeEffects.filter { it.first == EffectTarget.TEXT }.map { it.second }

        val allColorPaint = buildColorLayerPaint(allFx)
        val savedAll = if (allColorPaint != null) {
            canvas.saveLayer(0f, 0f, width.toFloat(), height.toFloat(), allColorPaint)
        } else {
            canvas.save()
        }
        applyCameraMatrix(canvas, allFx)

        // Background + Composition Clips (supports transitions + Clip In/Out animations)
        val bgPaint = buildColorLayerPaint(bgFx)
        val savedBg = if (bgPaint != null) {
            canvas.saveLayer(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)
        } else {
            canvas.save()
        }
        applyCameraMatrix(canvas, bgFx)

        val activeTransition = ClipMotionHelper.resolveActiveTransition(snapshot.compositionClips, timeMs)
        if (activeTransition != null) {
            renderTransition(canvas, activeTransition, timeMs, progress)
        } else {
            val activeClip = snapshot.compositionClips.find { timeMs in it.startMs..it.endMs }
            if (activeClip != null) {
                renderSingleCompositionClip(canvas, activeClip, timeMs, progress)
            }
        }
        drawExportVideoOverlays(canvas, bgFx)
        canvas.restoreToCount(savedBg)

        // Overlay & Text layers
        val textPaintLayer = buildColorLayerPaint(textFx)
        val savedText = if (textPaintLayer != null) {
            canvas.saveLayer(0f, 0f, width.toFloat(), height.toFloat(), textPaintLayer)
        } else {
            canvas.save()
        }
        applyCameraMatrix(canvas, textFx)

        snapshot.overlayLayers.forEach { ov ->
            if (timeMs in ov.startMs..ov.endMs) {
                renderOverlayLayer(canvas, ov, timeMs)
            }
        }
        snapshot.textLayers.forEach { layer ->
            if (timeMs in layer.startMs..layer.endMs) {
                renderTextLayer(canvas, layer, timeMs)
            }
        }
        drawExportVideoOverlays(canvas, textFx)
        canvas.restoreToCount(savedText)

        drawExportVideoOverlays(canvas, allFx)
        canvas.restoreToCount(savedAll)
    }

    private fun renderTransition(
        canvas: Canvas,
        tr: ActiveTransitionState,
        timeMs: Long,
        progress: Float
    ) {
        val p = tr.progress.coerceIn(0f, 1f)
        when (tr.type) {
            ClipTransitionType.NONE -> {
                val active = if (p < 0.5f) tr.outgoingClip else tr.incomingClip
                renderSingleCompositionClip(canvas, active, timeMs, progress)
            }
            ClipTransitionType.CROSS_DISSOLVE -> {
                renderSingleCompositionClip(canvas, tr.outgoingClip, timeMs, progress, extraAlpha = 1f - p)
                renderSingleCompositionClip(canvas, tr.incomingClip, timeMs, progress, extraAlpha = p)
            }
            ClipTransitionType.SLIDE_LEFT -> {
                canvas.save()
                canvas.translate(-width * p, 0f)
                renderSingleCompositionClip(canvas, tr.outgoingClip, timeMs, progress)
                canvas.restore()
                canvas.save()
                canvas.translate(width * (1f - p), 0f)
                renderSingleCompositionClip(canvas, tr.incomingClip, timeMs, progress)
                canvas.restore()
            }
            ClipTransitionType.SLIDE_RIGHT -> {
                canvas.save()
                canvas.translate(width * p, 0f)
                renderSingleCompositionClip(canvas, tr.outgoingClip, timeMs, progress)
                canvas.restore()
                canvas.save()
                canvas.translate(-width * (1f - p), 0f)
                renderSingleCompositionClip(canvas, tr.incomingClip, timeMs, progress)
                canvas.restore()
            }
            ClipTransitionType.WIPE_CENTER -> {
                renderSingleCompositionClip(canvas, tr.outgoingClip, timeMs, progress)
                canvas.save()
                val halfW = (width * 0.5f) * p
                canvas.clipRect(width * 0.5f - halfW, 0f, width * 0.5f + halfW, height.toFloat())
                renderSingleCompositionClip(canvas, tr.incomingClip, timeMs, progress)
                canvas.restore()
            }
            ClipTransitionType.ZOOM_BURST -> {
                if (p < 0.5f) {
                    val s = 1f + p * 0.8f
                    canvas.save()
                    canvas.scale(s, s, width * 0.5f, height * 0.5f)
                    renderSingleCompositionClip(canvas, tr.outgoingClip, timeMs, progress, extraAlpha = 1f - p * 1.6f)
                    canvas.restore()
                } else {
                    val s = 1.4f - (p - 0.5f) * 0.8f
                    canvas.save()
                    canvas.scale(s, s, width * 0.5f, height * 0.5f)
                    renderSingleCompositionClip(canvas, tr.incomingClip, timeMs, progress, extraAlpha = (p - 0.5f) * 2f)
                    canvas.restore()
                }
            }
            ClipTransitionType.FLASH_WHITE -> {
                val active = if (p < 0.5f) tr.outgoingClip else tr.incomingClip
                renderSingleCompositionClip(canvas, active, timeMs, progress)
                val flashAlpha = (1f - abs(p - 0.5f) * 2f).coerceIn(0f, 1f)
                val flashPaint = Paint().apply {
                    color = Color.argb((flashAlpha * 235).toInt(), 255, 255, 255)
                }
                canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), flashPaint)
            }
            ClipTransitionType.GLITCH_CUT -> {
                val active = if (p < 0.5f) tr.outgoingClip else tr.incomingClip
                val jitterX = sin(p * 42f) * width * 0.04f * (1f - abs(p - 0.5f) * 2f)
                canvas.save()
                canvas.translate(jitterX, 0f)
                renderSingleCompositionClip(canvas, active, timeMs, progress)
                canvas.restore()
            }
        }
    }

    private fun renderSingleCompositionClip(
        canvas: Canvas,
        clip: CompositionClip,
        timeMs: Long,
        progress: Float,
        extraAlpha: Float = 1f
    ) {
        val motion = ClipMotionHelper.resolveClipMotion(
            timeMs = timeMs,
            startMs = clip.startMs,
            endMs = clip.endMs,
            inAnim = clip.inAnim,
            outAnim = clip.outAnim,
            inDurationMs = clip.inAnimDurationMs,
            outDurationMs = clip.outAnimDurationMs
        )
        val finalAlpha = (motion.alpha * extraAlpha).coerceIn(0f, 1f)
        if (finalAlpha <= 0.01f) return

        val layerAlphaPaint = if (finalAlpha < 0.99f) {
            Paint().apply { alpha = (finalAlpha * 255).toInt() }
        } else null
        val saved = if (layerAlphaPaint != null) {
            canvas.saveLayer(0f, 0f, width.toFloat(), height.toFloat(), layerAlphaPaint)
        } else {
            canvas.save()
        }

        if (motion.wipeFraction < 0.999f) {
            canvas.clipRect(0f, 0f, width * motion.wipeFraction, height.toFloat())
        }
        canvas.translate(motion.txNorm * width, motion.tyNorm * height)
        canvas.scale(motion.scale, motion.scale, width * 0.5f, height * 0.5f)
        canvas.rotate(motion.rotationDeg, width * 0.5f, height * 0.5f)

        val w = width.toFloat()
        val h = height.toFloat()

        when (clip.mediaType) {
            CompositionMediaType.IMAGE -> {
                val bmp = clip.mediaPath?.let { loadCachedImage(it) }
                if (bmp != null) {
                    drawCenterCropBitmap(canvas, bmp, w, h)
                } else {
                    drawGradientBackdrop(canvas, clip.bgColorArgb.toInt(), clip.bgEndColorArgb.toInt(), w, h)
                }
            }
            CompositionMediaType.VIDEO -> {
                val localMs = (timeMs - clip.startMs).coerceAtLeast(0L)
                val frame = clip.mediaPath?.let { getVideoFrameAt(it, localMs) }
                if (frame != null) {
                    drawCenterCropBitmap(canvas, frame, w, h)
                } else {
                    drawGradientBackdrop(canvas, clip.bgColorArgb.toInt(), clip.bgEndColorArgb.toInt(), w, h)
                }
            }
            CompositionMediaType.COLOR -> {
                drawGradientBackdrop(canvas, clip.bgColorArgb.toInt(), clip.bgEndColorArgb.toInt(), w, h)
            }
            CompositionMediaType.PROCEDURAL -> {
                heroBackdrop?.let { bmp ->
                    val p = Paint(Paint.FILTER_BITMAP_FLAG).apply { alpha = 82 }
                    drawCenterCropBitmap(canvas, bmp, w, h, p)
                }
                val accent = clip.accentArgb.toInt()
                val gradPaint = Paint().apply {
                    shader = RadialGradient(
                        w * 0.5f, h * 0.5f, maxOf(w, h) * 0.7f,
                        Color.argb(68, Color.red(accent), Color.green(accent), Color.blue(accent)),
                        Color.argb(200, 9, 10, 15),
                        Shader.TileMode.CLAMP
                    )
                }
                canvas.drawRect(0f, 0f, w, h, gradPaint)
                drawProceduralMotion(canvas, w, h, progress, accent)
            }
        }

        canvas.restoreToCount(saved)
    }

    private fun drawGradientBackdrop(canvas: Canvas, startColor: Int, endColor: Int, w: Float, h: Float) {
        val paint = Paint().apply {
            shader = LinearGradient(0f, 0f, w, h, startColor, endColor, Shader.TileMode.CLAMP)
        }
        canvas.drawRect(0f, 0f, w, h, paint)
    }

    private fun drawProceduralMotion(canvas: Canvas, w: Float, h: Float, progress: Float, accent: Int) {
        val phase = progress * 2f * PI.toFloat()
        val gridPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(14, 255, 255, 255)
            strokeWidth = maxOf(1f, w * 0.001f)
        }
        for (i in 1..3) {
            val gx = w * i / 4f
            canvas.drawLine(gx, 0f, gx, h, gridPaint)
            val gy = h * i / 4f
            canvas.drawLine(0f, gy, w, gy, gridPaint)
        }

        val wavePath = Path()
        val centerY = h * 0.56f
        val amp = h * 0.09f
        val steps = 60
        for (s in 0..steps) {
            val t = s.toFloat() / steps
            val x = t * w
            val y = centerY + sin(t * 3.5f * PI.toFloat() + phase) * amp
            if (s == 0) wavePath.moveTo(x, y) else wavePath.lineTo(x, y)
        }
        val wavePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = (minOf(w, h) * 0.011f).coerceAtLeast(3f)
            strokeCap = Paint.Cap.ROUND
            shader = LinearGradient(
                0f, centerY, w, centerY,
                intArrayOf(Color.rgb(0, 229, 255), accent, Color.rgb(255, 61, 107)),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawPath(wavePath, wavePaint)

        val cx = w * 0.5f
        val cy = h * 0.44f
        val orbitR = minOf(w, h) * 0.19f
        val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = (minOf(w, h) * 0.004f).coerceAtLeast(2f)
            color = Color.argb(72, Color.red(accent), Color.green(accent), Color.blue(accent))
        }
        canvas.drawCircle(cx, cy, orbitR, ringPaint)

        val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(255, 61, 107) }
        canvas.drawCircle(
            cx + cos(phase) * orbitR,
            cy + sin(phase) * orbitR,
            (minOf(w, h) * 0.014f).coerceAtLeast(5f),
            dotPaint
        )

        canvas.save()
        canvas.rotate(progress * 180f, cx, cy)
        val r = minOf(w, h) * 0.07f
        val diamond = Path().apply {
            moveTo(cx, cy - r)
            lineTo(cx + r, cy)
            lineTo(cx, cy + r)
            lineTo(cx - r, cy)
            close()
        }
        val dPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = (minOf(w, h) * 0.005f).coerceAtLeast(2f)
            color = Color.argb(215, 0, 229, 255)
        }
        canvas.drawPath(diamond, dPaint)
        canvas.restore()
    }

    private fun renderOverlayLayer(canvas: Canvas, ov: OverlayLayer, timeMs: Long) {
        val tr = ov.resolveTransformAt(timeMs)
        val motion = ClipMotionHelper.resolveClipMotion(
            timeMs = timeMs,
            startMs = ov.startMs,
            endMs = ov.endMs,
            inAnim = ov.inAnim,
            outAnim = ov.outAnim,
            inDurationMs = ov.inAnimDurationMs,
            outDurationMs = ov.outAnimDurationMs
        )
        val alpha = (ov.opacity * motion.alpha).coerceIn(0f, 1f)
        if (alpha <= 0.01f) return

        val cx = width * 0.5f + (tr.offsetXNorm + motion.txNorm) * width
        val cy = height * 0.5f + (tr.offsetYNorm + motion.tyNorm) * height
        val scale = tr.scale * motion.scale
        val rot = tr.rotationDeg + motion.rotationDeg
        val baseHalf = minOf(width, height) * 0.14f

        canvas.save()
        canvas.translate(cx, cy)
        canvas.scale(scale, scale)
        canvas.rotate(rot)

        if (ov.kind == OverlayKind.IMAGE && ov.imagePath != null) {
            val bmp = loadCachedImage(ov.imagePath)
            if (bmp != null) {
                val aspect = bmp.width.toFloat() / bmp.height.coerceAtLeast(1).toFloat()
                val drawW = if (aspect >= 1f) baseHalf * 2f else baseHalf * 2f * aspect
                val drawH = if (aspect >= 1f) baseHalf * 2f / aspect else baseHalf * 2f
                val p = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
                    this.alpha = (alpha * 255).toInt()
                }
                canvas.drawBitmap(bmp, null, RectF(-drawW * 0.5f, -drawH * 0.5f, drawW * 0.5f, drawH * 0.5f), p)
            }
        } else {
            OverlayShapeRenderer.drawAndroidShape(
                canvas = canvas,
                shape = ov.shape,
                cx = 0f,
                cy = 0f,
                halfSize = baseHalf,
                colorArgb = ov.tintColorArgb.toInt(),
                alpha = alpha
            )
        }
        canvas.restore()
    }

    private fun renderTextLayer(canvas: Canvas, layer: TextLayer, timeMs: Long) {
        val tr = layer.resolveTransformAt(timeMs)
        val style = layer.styleConfig
        val baseFactor = when (snapshot.aspectRatio) {
            AspectRatioPreset.CINEMATIC -> 0.052f
            AspectRatioPreset.PORTRAIT_9_16 -> 0.058f
            else -> 0.064f
        }
        val textSizePx = minOf(width, height) * baseFactor * layer.fontStyle.sizeScale

        val displayText = when (style.textCase) {
            TextCaseOption.NORMAL -> layer.text
            TextCaseOption.UPPERCASE -> layer.text.uppercase(Locale.getDefault())
            TextCaseOption.LOWERCASE -> layer.text.lowercase(Locale.getDefault())
            TextCaseOption.TITLE -> layer.text.lowercase(Locale.getDefault()).split(" ").joinToString(" ") { w ->
                w.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() }
            }
        }
        if (displayText.isBlank()) return

        val tf = loadTypeface(layer.fontStyle.fontResId) ?: Typeface.DEFAULT_BOLD
        val cx = width * 0.5f + tr.offsetXNorm * width
        val cy = height * 0.5f + tr.offsetYNorm * height

        canvas.save()
        canvas.translate(cx, cy)
        canvas.scale(tr.scale, tr.scale)
        canvas.rotate(tr.rotationDeg)

        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = tf
            textSize = textSizePx
            letterSpacing = (layer.fontStyle.letterSpacingSp + style.extraLetterSpacingSp) * 0.03f
            textAlign = Paint.Align.CENTER
        }

        val lines = displayText.split("\n")
        val lineHeight = textSizePx * style.lineHeightMultiplier
        val totalTextH = lineHeight * lines.size
        val maxLineW = lines.maxOfOrNull { paint.measureText(it) } ?: 0f

        if (style.bgAlpha > 0.02f) {
            val padX = textSizePx * 0.45f
            val padY = textSizePx * 0.25f
            val bgColor = style.bgColorArgb.toInt()
            val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.argb(
                    (style.bgAlpha * style.opacity * 255).toInt().coerceIn(0, 255),
                    Color.red(bgColor),
                    Color.green(bgColor),
                    Color.blue(bgColor)
                )
            }
            val rect = RectF(
                -maxLineW * 0.5f - padX,
                -totalTextH * 0.5f - padY,
                maxLineW * 0.5f + padX,
                totalTextH * 0.5f + padY
            )
            val corner = style.bgCornerDp * (minOf(width, height) / 360f)
            canvas.drawRoundRect(rect, corner, corner, bgPaint)
        }

        val startY = -totalTextH * 0.5f + textSizePx * 0.82f
        lines.forEachIndexed { idx, line ->
            val y = startY + idx * lineHeight
            if (style.glowRadiusDp > 0.5f) {
                val gc = style.glowColorArgb.toInt()
                val glowPaint = Paint(paint).apply {
                    color = Color.argb((style.opacity * 220).toInt().coerceIn(0, 255), Color.red(gc), Color.green(gc), Color.blue(gc))
                    maskFilter = BlurMaskFilter(style.glowRadiusDp * (minOf(width, height) / 320f), BlurMaskFilter.Blur.NORMAL)
                }
                canvas.drawText(line, 0f, y, glowPaint)
            }
            if (style.strokeWidthDp > 0.2f) {
                val sc = style.strokeColorArgb.toInt()
                val strokePaint = Paint(paint).apply {
                    this.style = Paint.Style.STROKE
                    strokeWidth = style.strokeWidthDp * (minOf(width, height) / 220f)
                    strokeJoin = Paint.Join.ROUND
                    color = Color.argb((style.opacity * 255).toInt().coerceIn(0, 255), Color.red(sc), Color.green(sc), Color.blue(sc))
                }
                canvas.drawText(line, 0f, y, strokePaint)
            }
            val fc = style.fillColorArgb.toInt()
            val fillPaint = Paint(paint).apply {
                color = Color.argb((style.opacity * 255).toInt().coerceIn(0, 255), Color.red(fc), Color.green(fc), Color.blue(fc))
            }
            val gradColors = TextStylePalette.gradientOptions.find { it.id == style.fillBrushId }?.colors
            if (gradColors != null && gradColors.size >= 2) {
                fillPaint.shader = LinearGradient(
                    -maxLineW * 0.5f, 0f, maxLineW * 0.5f, 0f,
                    gradColors.map { c ->
                        Color.argb(
                            (style.opacity * 255).toInt().coerceIn(0, 255),
                            (c.red * 255).toInt(),
                            (c.green * 255).toInt(),
                            (c.blue * 255).toInt()
                        )
                    }.toIntArray(),
                    null,
                    Shader.TileMode.CLAMP
                )
            }
            canvas.drawText(line, 0f, y, fillPaint)
        }

        canvas.restore()
    }

    private fun collectActiveEffects(timeMs: Long): List<Pair<EffectTarget, ActiveEffectInstance>> {
        return snapshot.effectClips.mapNotNull { clip ->
            if (timeMs !in clip.startMs..clip.endMs) return@mapNotNull null
            val cycleMs = (2200f / clip.speed).toLong().coerceAtLeast(500L)
            val elapsed = (timeMs - clip.startMs).coerceAtLeast(0L)
            val fxP = (elapsed % cycleMs).toFloat() / cycleMs.toFloat()
            clip.target to ActiveEffectInstance(
                effect = clip.effect,
                progress = fxP,
                intensity = clip.resolveIntensityAt(timeMs)
            )
        }
    }

    private fun buildColorLayerPaint(effects: List<ActiveEffectInstance>): Paint? {
        val colorFx = effects.lastOrNull { it.effect.category == EffectCategory.COLOR } ?: return null
        val raw = buildColorGradeMatrix(colorFx.effect.type, colorFx.intensity)
        return Paint().apply {
            colorFilter = ColorMatrixColorFilter(ColorMatrix(raw.values))
        }
    }

    private fun applyCameraMatrix(canvas: Canvas, effects: List<ActiveEffectInstance>) {
        val camFx = effects.filter { it.effect.category == EffectCategory.CAMERA }
        if (camFx.isEmpty()) return
        val acc = CameraRigAccumulator()
        val w = width.toFloat().coerceAtLeast(1f)
        val h = height.toFloat().coerceAtLeast(1f)
        camFx.forEach { inst ->
            val p = inst.progress
            val k = inst.intensity.coerceIn(0f, 1f)
            if (!applyCameraFxPartA(inst.effect.type, p, k, w, h, acc)) {
                applyCameraFxPartB(inst.effect.type, p, k, w, h, acc)
            }
        }
        canvas.translate(w * acc.pivotX + acc.tx, h * acc.pivotY + acc.ty)
        canvas.scale(acc.scaleXMul, acc.scaleYMul)
        canvas.rotate(acc.rotZ)
        canvas.translate(-w * acc.pivotX, -h * acc.pivotY)
    }

    private fun drawExportVideoOverlays(canvas: Canvas, effects: List<ActiveEffectInstance>) {
        val videoFx = effects.filter { it.effect.category == EffectCategory.VIDEO }
        if (videoFx.isEmpty()) return
        val w = width.toFloat()
        val h = height.toFloat()
        videoFx.forEach { inst ->
            val inten = inst.intensity.coerceIn(0f, 1f)
            val p = inst.progress
            when (inst.effect.type) {
                EffectType.VIGNETTE_PULSE, EffectType.CINEMA_LETTERBOX -> {
                    val barH = h * 0.11f * inten
                    val paint = Paint().apply { color = Color.BLACK }
                    canvas.drawRect(0f, 0f, w, barH, paint)
                    canvas.drawRect(0f, h - barH, w, h, paint)
                }
                EffectType.VHS_SCANLINE, EffectType.CRT_MONITOR, EffectType.TV_STATIC_ROLL -> {
                    val scanPaint = Paint().apply {
                        color = Color.argb((45 * inten).toInt(), 0, 229, 255)
                        strokeWidth = 2f
                    }
                    var y = (p * 24f) % 24f
                    while (y < h) {
                        canvas.drawLine(0f, y, w, y, scanPaint)
                        y += 12f
                    }
                }
                EffectType.BEAT_FLASH_FX, EffectType.SHUTTER_BLINK -> {
                    val flash = abs(sin(p * 2f * PI.toFloat()))
                    val paint = Paint().apply {
                        color = Color.argb((flash * 140 * inten).toInt().coerceIn(0, 255), 255, 255, 255)
                    }
                    canvas.drawRect(0f, 0f, w, h, paint)
                }
                else -> {
                    // Subtle animated particle/glow accents matching effect palette
                    val c = inst.effect.accentStart
                    val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = Color.argb(
                            (95 * inten).toInt().coerceIn(0, 255),
                            (c.red * 255).toInt(),
                            (c.green * 255).toInt(),
                            (c.blue * 255).toInt()
                        )
                    }
                    for (i in 0 until 12) {
                        val px = ((i * 97 + p * w) % w)
                        val py = ((i * 53 + p * h * 0.7f) % h)
                        canvas.drawCircle(px, py, (minOf(w, h) * 0.012f), paint)
                    }
                }
            }
        }
    }

    private fun drawCenterCropBitmap(canvas: Canvas, bmp: Bitmap, w: Float, h: Float, paint: Paint? = null) {
        val bw = bmp.width.toFloat().coerceAtLeast(1f)
        val bh = bmp.height.toFloat().coerceAtLeast(1f)
        val scale = maxOf(w / bw, h / bh)
        val dw = bw * scale
        val dh = bh * scale
        val left = (w - dw) * 0.5f
        val top = (h - dh) * 0.5f
        canvas.drawBitmap(bmp, null, RectF(left, top, left + dw, top + dh), paint)
    }

    private fun loadTypeface(resId: Int): Typeface? {
        if (typefaceCache.containsKey(resId)) return typefaceCache[resId]
        val tf = runCatching { ResourcesCompat.getFont(context, resId) }.getOrNull()
        typefaceCache[resId] = tf
        return tf
    }

    private fun loadCachedImage(path: String): Bitmap? {
        if (imageCache.containsKey(path)) return imageCache[path]
        val bmp = StudioMediaHelper.decodeSampledBitmap(path, maxOf(width, height))
        imageCache[path] = bmp
        return bmp
    }

    private fun getVideoFrameAt(path: String, localMs: Long): Bitmap? {
        val file = File(path)
        if (!file.exists()) return null
        val retriever = videoRetrievers.getOrPut(path) {
            MediaMetadataRetriever().apply { setDataSource(path) }
        }
        return runCatching {
            retriever.getFrameAtTime(localMs * 1000L, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
                ?: retriever.frameAtTime
        }.getOrNull()
    }

    fun release() {
        videoRetrievers.values.forEach { runCatching { it.release() } }
        videoRetrievers.clear()
        imageCache.values.forEach { runCatching { it?.recycle() } }
        imageCache.clear()
    }
}
