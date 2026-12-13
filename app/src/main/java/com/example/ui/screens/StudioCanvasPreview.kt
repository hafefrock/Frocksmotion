package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateCentroidSize
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateRotation
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.studio.ActiveEffectInstance
import com.example.studio.AnimatedPreviewText
import com.example.studio.AspectRatioPreset
import com.example.studio.CompositionClip
import com.example.studio.EffectClip
import com.example.studio.EffectOverlayCanvas
import com.example.studio.EffectTarget
import com.example.studio.ExportFps
import com.example.studio.ExportResolution
import com.example.studio.TextLayer
import com.example.studio.applyActiveCameraEffects
import com.example.studio.applyActiveColorGrade
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.MotionCoral
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioIndigo
import com.example.ui.theme.StudioObsidian
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun StudioCanvasPreview(
    aspectRatio: AspectRatioPreset,
    compositionClips: List<CompositionClip>,
    textLayers: List<TextLayer>,
    effectClips: List<EffectClip>,
    selectedLayerId: String,
    isTextEditing: Boolean,
    currentTimeMs: Long,
    totalDurationMs: Long,
    isPlaying: Boolean,
    selectedResolution: ExportResolution,
    selectedFps: ExportFps,
    onSelectLayer: (String) -> Unit,
    onDoubleTapLayer: (String) -> Unit,
    onLayerTransformLive: (layerId: String, offsetXNorm: Float, offsetYNorm: Float, scale: Float, rotationDeg: Float) -> Unit,
    onLayerTransformCommit: (layerId: String) -> Unit,
    modifier: Modifier = Modifier,
    transportContent: @Composable () -> Unit = {}
) {
    val animatedRatio by animateFloatAsState(
        targetValue = aspectRatio.ratio,
        animationSpec = spring(stiffness = 380f, dampingRatio = 0.85f),
        label = "preview_aspect_ratio"
    )

    val progress = if (totalDurationMs > 0L) {
        (currentTimeMs.toFloat() / totalDurationMs.toFloat()).coerceIn(0f, 1f)
    } else 0f

    val currentFrame = ((currentTimeMs / 1000f) * selectedFps.fps).toInt()

    var snapGuideX by remember { mutableStateOf(false) }
    var snapGuideY by remember { mutableStateOf(false) }

    val latestLayers by rememberUpdatedState(textLayers)
    val latestSelectedId by rememberUpdatedState(selectedLayerId)
    val latestTimeMs by rememberUpdatedState(currentTimeMs)

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        val transportReserveHeight = 86.dp
        val availablePreviewHeight = (maxHeight - transportReserveHeight).coerceAtLeast(120.dp)
        val containerAspect = if (availablePreviewHeight > 0.dp) {
            maxWidth / availablePreviewHeight
        } else 1f
        val frameWidth = if (animatedRatio >= containerAspect) {
            maxWidth
        } else {
            availablePreviewHeight * animatedRatio
        }
        val frameHeight = frameWidth / animatedRatio

        val density = LocalDensity.current
        val frameWidthPx = with(density) { frameWidth.toPx() }.coerceAtLeast(1f)
        val frameHeightPx = with(density) { frameHeight.toPx() }.coerceAtLeast(1f)

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Surface(
                modifier = Modifier
                    .width(frameWidth)
                    .height(frameHeight)
                    .testTag("studio_preview_canvas"),
                shape = RoundedCornerShape(14.dp),
                color = StudioObsidian,
                border = BorderStroke(1.5.dp, StudioBorder),
                shadowElevation = 16.dp
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clipToBounds()
                        .pointerInput(frameWidthPx, frameHeightPx) {
                            awaitEachGesture {
                                awaitFirstDown(requireUnconsumed = false)
                                val activeLayer = latestLayers.find { it.id == latestSelectedId }
                                    ?: return@awaitEachGesture
                                val initialResolved = activeLayer.resolveTransformAt(latestTimeMs)

                                var curX = initialResolved.offsetXNorm
                                var curY = initialResolved.offsetYNorm
                                var curScale = initialResolved.scale
                                var curRot = initialResolved.rotationDeg
                                var pastTouchSlop = false
                                var totalPan = 0f
                                var totalZoom = 1f
                                var totalRot = 0f
                                val touchSlop = viewConfiguration.touchSlop

                                do {
                                    val event = awaitPointerEvent()
                                    val canceled = event.changes.any { it.isConsumed }
                                    if (!canceled) {
                                        val zoomChange = event.calculateZoom()
                                        val rotChange = event.calculateRotation()
                                        val panChange = event.calculatePan()

                                        if (!pastTouchSlop) {
                                            totalZoom *= zoomChange
                                            totalRot += rotChange
                                            totalPan += panChange.getDistance()
                                            val centroidSize = event.calculateCentroidSize(useCurrent = false)
                                            val zoomMotion = abs(1f - totalZoom) * centroidSize
                                            val rotMotion = abs(totalRot) * PI.toFloat() * centroidSize / 180f

                                            if (totalPan > touchSlop || zoomMotion > touchSlop || rotMotion > touchSlop) {
                                                pastTouchSlop = true
                                            }
                                        }

                                        if (pastTouchSlop) {
                                            curScale = (curScale * zoomChange).coerceIn(0.45f, 3.0f)
                                            curRot += rotChange
                                            curX = (curX + panChange.x / frameWidthPx).coerceIn(-0.46f, 0.46f)
                                            curY = (curY + panChange.y / frameHeightPx).coerceIn(-0.46f, 0.46f)

                                            val snappedX = if (abs(curX) < 0.022f) 0f else curX
                                            val snappedY = if (abs(curY) < 0.022f) 0f else curY
                                            snapGuideX = snappedX == 0f
                                            snapGuideY = snappedY == 0f

                                            onLayerTransformLive(
                                                activeLayer.id,
                                                snappedX,
                                                snappedY,
                                                curScale,
                                                curRot
                                            )

                                            event.changes.forEach {
                                                if (it.positionChanged()) it.consume()
                                            }
                                        }
                                    }
                                } while (!canceled && event.changes.any { it.pressed })

                                snapGuideX = false
                                snapGuideY = false
                                if (pastTouchSlop) {
                                    onLayerTransformCommit(activeLayer.id)
                                }
                            }
                        }
                ) {
                    val activeCompClip = compositionClips.find { currentTimeMs in it.startMs..it.endMs }
                    val compAccentColor = activeCompClip?.let { Color(it.accentArgb) } ?: StudioIndigo

                    val activeByTarget = remember(effectClips, currentTimeMs, isPlaying) {
                        val allList = mutableListOf<ActiveEffectInstance>()
                        val bgList = mutableListOf<ActiveEffectInstance>()
                        val textList = mutableListOf<ActiveEffectInstance>()
                        effectClips.forEach { clip ->
                            if (currentTimeMs in clip.startMs..clip.endMs) {
                                val cycleMs = (2200f / clip.speed).toLong().coerceAtLeast(500L)
                                val elapsed = (currentTimeMs - clip.startMs).coerceAtLeast(0L)
                                val fxProgress = if (!isPlaying && currentTimeMs == clip.startMs) {
                                    clip.effect.restingPoseProgress
                                } else {
                                    (elapsed % cycleMs).toFloat() / cycleMs.toFloat()
                                }
                                val instance = ActiveEffectInstance(
                                    effect = clip.effect,
                                    progress = fxProgress,
                                    intensity = clip.resolveIntensityAt(currentTimeMs)
                                )
                                when (clip.target) {
                                    EffectTarget.ALL -> allList.add(instance)
                                    EffectTarget.BACKGROUND -> bgList.add(instance)
                                    EffectTarget.TEXT -> textList.add(instance)
                                }
                            }
                        }
                        Triple(allList, bgList, textList)
                    }
                    val allEffects = activeByTarget.first
                    val bgEffects = activeByTarget.second
                    val textEffects = activeByTarget.third

                    // Full-composition post-processing container (applies EffectTarget.ALL)
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .applyActiveColorGrade(allEffects)
                            .applyActiveCameraEffects(allEffects)
                    ) {
                        // Background layer container (applies EffectTarget.BACKGROUND)
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .applyActiveColorGrade(bgEffects)
                                .applyActiveCameraEffects(bgEffects)
                        ) {
                            if (activeCompClip != null) {
                                // Softly blended studio backdrop image
                                Image(
                                    painter = painterResource(id = R.drawable.img_studio_hero_1797148789322),
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .alpha(0.32f)
                                )

                                // Dark vignette + color grade
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            Brush.radialGradient(
                                                colors = listOf(
                                                    compAccentColor.copy(alpha = 0.24f),
                                                    StudioObsidian.copy(alpha = 0.78f)
                                                )
                                            )
                                        )
                                )
                            }

                    // Remotion-style live procedural motion graphics driven by progress
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val w = size.width
                        val h = size.height
                        val phase = progress * 2f * PI.toFloat()

                        val gridColor = Color.White.copy(alpha = 0.055f)
                        for (i in 1..3) {
                            val x = w * i / 4f
                            drawLine(gridColor, Offset(x, 0f), Offset(x, h), strokeWidth = 1f)
                            val y = h * i / 4f
                            drawLine(gridColor, Offset(0f, y), Offset(w, y), strokeWidth = 1f)
                        }

                        if (activeCompClip != null) {
                            // Dynamic kinetic sine wave ribbon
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
                            drawPath(
                                path = wavePath,
                                brush = Brush.horizontalGradient(
                                    colors = listOf(ElectricCyan, compAccentColor, MotionCoral)
                                ),
                                style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
                            )

                            // Orbiting keyframe geometry
                            val center = Offset(w * 0.5f, h * 0.44f)
                            val orbitRadius = minOf(w, h) * 0.19f
                            drawCircle(
                                color = compAccentColor.copy(alpha = 0.28f),
                                radius = orbitRadius,
                                center = center,
                                style = Stroke(width = 1.5.dp.toPx())
                            )

                            val dotX = center.x + cos(phase) * orbitRadius
                            val dotY = center.y + sin(phase) * orbitRadius
                            drawCircle(
                                color = MotionCoral,
                                radius = 5.dp.toPx(),
                                center = Offset(dotX, dotY)
                            )

                            // Rotating keyframe diamond at center
                            rotate(degrees = progress * 180f, pivot = center) {
                                val r = minOf(w, h) * 0.07f
                                val diamond = Path().apply {
                                    moveTo(center.x, center.y - r)
                                    lineTo(center.x + r, center.y)
                                    lineTo(center.x, center.y + r)
                                    lineTo(center.x - r, center.y)
                                    close()
                                }
                                drawPath(
                                    path = diamond,
                                    color = ElectricCyan.copy(alpha = 0.85f),
                                    style = Stroke(width = 2.dp.toPx())
                                )
                            }
                        }

                        // Corner crop brackets
                        val bracketLen = 14.dp.toPx()
                        val pad = 10.dp.toPx()
                        val bracketColor = ElectricCyan.copy(alpha = 0.55f)
                        val strokeW = 1.5.dp.toPx()
                        drawLine(bracketColor, Offset(pad, pad), Offset(pad + bracketLen, pad), strokeW)
                        drawLine(bracketColor, Offset(pad, pad), Offset(pad, pad + bracketLen), strokeW)
                        drawLine(bracketColor, Offset(w - pad - bracketLen, pad), Offset(w - pad, pad), strokeW)
                        drawLine(bracketColor, Offset(w - pad, pad), Offset(w - pad, pad + bracketLen), strokeW)
                        drawLine(bracketColor, Offset(pad, h - pad - bracketLen), Offset(pad, h - pad), strokeW)
                        drawLine(bracketColor, Offset(pad, h - pad), Offset(pad + bracketLen, h - pad), strokeW)
                        drawLine(bracketColor, Offset(w - pad - bracketLen, h - pad), Offset(w - pad, h - pad), strokeW)
                        drawLine(bracketColor, Offset(w - pad, h - pad - bracketLen), Offset(w - pad, h - pad), strokeW)

                        // Active snap-to-center guides during drag
                        val dashEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                        if (snapGuideX) {
                            drawLine(
                                color = ElectricCyan.copy(alpha = 0.85f),
                                start = Offset(w * 0.5f, 0f),
                                end = Offset(w * 0.5f, h),
                                strokeWidth = 1.5.dp.toPx(),
                                pathEffect = dashEffect
                            )
                        }
                        if (snapGuideY) {
                            drawLine(
                                color = ElectricCyan.copy(alpha = 0.85f),
                                start = Offset(0f, h * 0.5f),
                                end = Offset(w, h * 0.5f),
                                strokeWidth = 1.5.dp.toPx(),
                                pathEffect = dashEffect
                            )
                        }
                    }
                    EffectOverlayCanvas(
                        activeEffects = bgEffects,
                        modifier = Modifier.fillMaxSize()
                    )
                    } // end background-target container

                        // Text layer container (applies EffectTarget.TEXT)
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .applyActiveColorGrade(textEffects)
                                .applyActiveCameraEffects(textEffects)
                        ) {
                            // Multi-Layer Kinetic Text Overlays
                            val baseSize = when (aspectRatio) {
                                AspectRatioPreset.CINEMATIC -> 18f
                                AspectRatioPreset.PORTRAIT_9_16 -> 20f
                                else -> 22f
                            }

                    textLayers.forEach { layer ->
                        val isVisibleAtTime = currentTimeMs in layer.startMs..layer.endMs
                        if (isVisibleAtTime) {
                            val isSelected = layer.id == selectedLayerId
                            val elapsed = (currentTimeMs - layer.startMs).coerceAtLeast(0L)
                            val remaining = (layer.endMs - currentTimeMs).coerceAtLeast(0L)
                            val clipLen = (layer.endMs - layer.startMs).coerceAtLeast(1L)
                            val hasIn = layer.inAnimation.id != "none"
                            val hasOut = layer.outAnimation.id != "none"
                            val hasLoop = layer.loopAnimationEffect.id != "none"
                            val effectiveInMs = if (hasIn) layer.inDurationMs.coerceAtMost(clipLen / 2L) else 0L
                            val effectiveOutMs = if (hasOut) layer.outDurationMs.coerceAtMost(clipLen / 2L) else 0L

                            val (activeAnim, animProgress) = when {
                                !isPlaying && (currentTimeMs == layer.startMs || currentTimeMs == 0L) -> {
                                    (if (hasIn) layer.inAnimation else layer.loopAnimationEffect) to 1f
                                }
                                hasIn && elapsed < effectiveInMs -> {
                                    layer.inAnimation to (elapsed.toFloat() / effectiveInMs.coerceAtLeast(1L).toFloat()).coerceIn(0f, 1f)
                                }
                                hasOut && remaining < effectiveOutMs -> {
                                    layer.outAnimation to (remaining.toFloat() / effectiveOutMs.coerceAtLeast(1L).toFloat()).coerceIn(0f, 1f)
                                }
                                hasLoop -> {
                                    val cycleMs = (2500f / layer.animSpeed).toLong().coerceAtLeast(600L)
                                    val loopElapsed = (elapsed - effectiveInMs).coerceAtLeast(0L)
                                    val p = if (layer.loopAnimation) {
                                        (loopElapsed % cycleMs).toFloat() / cycleMs.toFloat()
                                    } else {
                                        (loopElapsed.toFloat() / cycleMs.toFloat()).coerceIn(0f, 1f)
                                    }
                                    layer.loopAnimationEffect to p
                                }
                                else -> layer.inAnimation to 1f
                            }

                            val resolvedTransform = layer.resolveTransformAt(currentTimeMs)

                            Box(
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .graphicsLayer {
                                        translationX = resolvedTransform.offsetXNorm * frameWidthPx
                                        translationY = resolvedTransform.offsetYNorm * frameHeightPx
                                        scaleX = resolvedTransform.scale
                                        scaleY = resolvedTransform.scale
                                        rotationZ = resolvedTransform.rotationDeg
                                    }
                                    .then(
                                        if (isSelected && isTextEditing && !isPlaying) {
                                            Modifier
                                                .border(
                                                    width = 1.2.dp,
                                                    color = ElectricCyan.copy(alpha = 0.8f),
                                                    shape = RoundedCornerShape(8.dp)
                                                )
                                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                        } else {
                                            Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        }
                                    )
                                    .pointerInput(layer.id) {
                                        detectTapGestures(
                                            onTap = { onSelectLayer(layer.id) },
                                            onDoubleTap = {
                                                onSelectLayer(layer.id)
                                                onDoubleTapLayer(layer.id)
                                            }
                                        )
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                AnimatedPreviewText(
                                    text = layer.text,
                                    animation = activeAnim,
                                    progressProvider = { animProgress },
                                    fontFamily = layer.fontStyle.fontFamily,
                                    fontSize = (baseSize * layer.fontStyle.sizeScale).sp,
                                    letterSpacing = layer.fontStyle.letterSpacingSp.sp,
                                    color = Color(layer.styleConfig.fillColorArgb),
                                    styleConfig = layer.styleConfig,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 2,
                                    travelPx = 64f
                                )
                            }
                        }
                    }
                    EffectOverlayCanvas(
                        activeEffects = textEffects,
                        modifier = Modifier.fillMaxSize()
                    )
                    } // end text-target container

                        // Video FX & Strobe overlay rendered cleanly over the entire composition (EffectTarget.ALL)
                        EffectOverlayCanvas(
                            activeEffects = allEffects,
                            modifier = Modifier.fillMaxSize()
                        )
                    } // end composition post-processing container

                    // Top HUD inside preview: Frame counter & Ratio/Dimensions pill
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.TopCenter)
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = StudioSurface.copy(alpha = 0.78f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(if (isPlaying) MotionCoral else ElectricCyan)
                                )
                                Text(
                                    text = "FRM ${currentFrame.toString().padStart(3, '0')}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextPrimary
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = StudioSurface.copy(alpha = 0.78f)
                        ) {
                            Text(
                                text = "${aspectRatio.shortLabel} • ${aspectRatio.dimensionsLabel(selectedResolution)}",
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            transportContent()
        }
    }
}
