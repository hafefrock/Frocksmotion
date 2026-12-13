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
import androidx.compose.ui.graphics.asImageBitmap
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
import com.example.studio.ActiveTransitionState
import com.example.studio.AnimatedPreviewText
import com.example.studio.AspectRatioPreset
import com.example.studio.ClipMotionHelper
import com.example.studio.ClipTransitionType
import com.example.studio.CompositionClip
import com.example.studio.CompositionMediaType
import com.example.studio.EffectClip
import com.example.studio.EffectOverlayCanvas
import com.example.studio.EffectTarget
import com.example.studio.ExportFps
import com.example.studio.ExportResolution
import com.example.studio.OverlayKind
import com.example.studio.OverlayLayer
import com.example.studio.OverlayShapeRenderer
import com.example.studio.StudioBitmapCache
import com.example.studio.TextLayer
import com.example.studio.TimelineSelectionType
import com.example.studio.applyActiveCameraEffects
import com.example.studio.applyActiveColorGrade
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.MotionCoral
import com.example.ui.theme.StudioBorder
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
    overlayLayers: List<OverlayLayer>,
    effectClips: List<EffectClip>,
    selectedLayerId: String,
    selectedOverlayId: String?,
    selectionType: TimelineSelectionType,
    isTextEditing: Boolean,
    isOverlayEditing: Boolean,
    currentTimeMs: Long,
    totalDurationMs: Long,
    isPlaying: Boolean,
    selectedResolution: ExportResolution,
    selectedFps: ExportFps,
    onSelectLayer: (String) -> Unit,
    onDoubleTapLayer: (String) -> Unit,
    onLayerTransformLive: (layerId: String, offsetXNorm: Float, offsetYNorm: Float, scale: Float, rotationDeg: Float) -> Unit,
    onLayerTransformCommit: (layerId: String) -> Unit,
    onSelectOverlay: (String) -> Unit,
    onOverlayTransformLive: (overlayId: String, offsetXNorm: Float, offsetYNorm: Float, scale: Float, rotationDeg: Float) -> Unit,
    onOverlayTransformCommit: (overlayId: String) -> Unit,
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
    val latestOverlays by rememberUpdatedState(overlayLayers)
    val latestSelectedLayerId by rememberUpdatedState(selectedLayerId)
    val latestSelectedOverlayId by rememberUpdatedState(selectedOverlayId)
    val latestSelectionType by rememberUpdatedState(selectionType)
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
                                val useOverlayTarget = latestSelectionType == TimelineSelectionType.OVERLAY &&
                                    latestSelectedOverlayId != null
                                val activeOverlay = if (useOverlayTarget) {
                                    latestOverlays.find { it.id == latestSelectedOverlayId }
                                } else null
                                val activeLayer = latestLayers.find { it.id == latestSelectedLayerId }

                                val initialResolved = activeOverlay?.resolveTransformAt(latestTimeMs)
                                    ?: activeLayer?.resolveTransformAt(latestTimeMs)
                                    ?: return@awaitEachGesture
                                val targetId = activeOverlay?.id ?: activeLayer?.id ?: return@awaitEachGesture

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
                                            curScale = (curScale * zoomChange).coerceIn(0.35f, 3.5f)
                                            curRot += rotChange
                                            curX = (curX + panChange.x / frameWidthPx).coerceIn(-0.46f, 0.46f)
                                            curY = (curY + panChange.y / frameHeightPx).coerceIn(-0.46f, 0.46f)

                                            val snappedX = if (abs(curX) < 0.022f) 0f else curX
                                            val snappedY = if (abs(curY) < 0.022f) 0f else curY
                                            snapGuideX = snappedX == 0f
                                            snapGuideY = snappedY == 0f

                                            if (activeOverlay != null) {
                                                onOverlayTransformLive(targetId, snappedX, snappedY, curScale, curRot)
                                            } else {
                                                onLayerTransformLive(targetId, snappedX, snappedY, curScale, curRot)
                                            }

                                            event.changes.forEach {
                                                if (it.positionChanged()) it.consume()
                                            }
                                        }
                                    }
                                } while (!canceled && event.changes.any { it.pressed })

                                snapGuideX = false
                                snapGuideY = false
                                if (pastTouchSlop) {
                                    if (activeOverlay != null) {
                                        onOverlayTransformCommit(targetId)
                                    } else {
                                        onLayerTransformCommit(targetId)
                                    }
                                }
                            }
                        }
                ) {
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
                            val activeTransition = ClipMotionHelper.resolveActiveTransition(
                                clips = compositionClips,
                                timeMs = currentTimeMs
                            )
                            if (activeTransition != null) {
                                TransitionStage(
                                    transition = activeTransition,
                                    currentTimeMs = currentTimeMs,
                                    progress = progress,
                                    isPlaying = isPlaying,
                                    frameWidthPx = frameWidthPx,
                                    frameHeightPx = frameHeightPx
                                )
                            } else {
                                val activeClip = compositionClips.find { currentTimeMs in it.startMs..it.endMs }
                                if (activeClip != null) {
                                    CompositionClipSurface(
                                        clip = activeClip,
                                        currentTimeMs = currentTimeMs,
                                        progress = progress,
                                        isPlaying = isPlaying,
                                        frameWidthPx = frameWidthPx,
                                        frameHeightPx = frameHeightPx
                                    )
                                }
                            }

                            // Crop brackets & snap center guides overlay
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val w = size.width
                                val h = size.height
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

                        // Foreground container (Overlays + Text, applies EffectTarget.TEXT)
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .applyActiveColorGrade(textEffects)
                                .applyActiveCameraEffects(textEffects)
                        ) {
                            // Stickers & Photo Overlays
                            overlayLayers.forEach { ov ->
                                if (currentTimeMs in ov.startMs..ov.endMs) {
                                    val isOvSelected = ov.id == selectedOverlayId &&
                                        (selectionType == TimelineSelectionType.OVERLAY || isOverlayEditing)
                                    val motion = ClipMotionHelper.resolveClipMotion(
                                        timeMs = currentTimeMs,
                                        startMs = ov.startMs,
                                        endMs = ov.endMs,
                                        inAnim = ov.inAnim,
                                        outAnim = ov.outAnim,
                                        inDurationMs = ov.inAnimDurationMs,
                                        outDurationMs = ov.outAnimDurationMs,
                                        isRestPreview = !isPlaying
                                    )
                                    val resolvedTransform = ov.resolveTransformAt(currentTimeMs)
                                    val ovSizeDp = minOf(frameWidth, frameHeight) * 0.28f

                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.Center)
                                            .graphicsLayer {
                                                translationX = (resolvedTransform.offsetXNorm + motion.txNorm) * frameWidthPx
                                                translationY = (resolvedTransform.offsetYNorm + motion.tyNorm) * frameHeightPx
                                                scaleX = resolvedTransform.scale * motion.scale
                                                scaleY = resolvedTransform.scale * motion.scale
                                                rotationZ = resolvedTransform.rotationDeg + motion.rotationDeg
                                                alpha = (ov.opacity * motion.alpha).coerceIn(0f, 1f)
                                            }
                                            .size(ovSizeDp)
                                            .then(
                                                if (isOvSelected && !isPlaying) {
                                                    Modifier.border(
                                                        width = 1.3.dp,
                                                        color = ElectricCyan.copy(alpha = 0.85f),
                                                        shape = RoundedCornerShape(8.dp)
                                                    )
                                                } else Modifier
                                            )
                                            .pointerInput(ov.id) {
                                                detectTapGestures(
                                                    onTap = { onSelectOverlay(ov.id) }
                                                )
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (ov.kind == OverlayKind.IMAGE && ov.imagePath != null) {
                                            val bmp = remember(ov.imagePath) {
                                                StudioBitmapCache.getImageBitmap(ov.imagePath, maxDim = 900)
                                            }
                                            if (bmp != null) {
                                                Image(
                                                    bitmap = bmp.asImageBitmap(),
                                                    contentDescription = ov.name,
                                                    contentScale = ContentScale.Fit,
                                                    modifier = Modifier
                                                        .fillMaxSize()
                                                        .padding(4.dp)
                                                )
                                            }
                                        } else {
                                            Canvas(modifier = Modifier.fillMaxSize().padding(6.dp)) {
                                                OverlayShapeRenderer.drawComposeShape(
                                                    scope = this,
                                                    shape = ov.shape,
                                                    color = Color(ov.tintColorArgb),
                                                    alpha = 1f
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            // Multi-Layer Kinetic Text Overlays
                            val baseSize = when (aspectRatio) {
                                AspectRatioPreset.CINEMATIC -> 18f
                                AspectRatioPreset.PORTRAIT_9_16 -> 20f
                                else -> 22f
                            }

                            textLayers.forEach { layer ->
                                val isVisibleAtTime = currentTimeMs in layer.startMs..layer.endMs
                                if (isVisibleAtTime) {
                                    val isSelected = layer.id == selectedLayerId &&
                                        selectionType != TimelineSelectionType.OVERLAY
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

@Composable
private fun TransitionStage(
    transition: ActiveTransitionState,
    currentTimeMs: Long,
    progress: Float,
    isPlaying: Boolean,
    frameWidthPx: Float,
    frameHeightPx: Float
) {
    val p = transition.progress.coerceIn(0f, 1f)
    Box(modifier = Modifier.fillMaxSize()) {
        when (transition.type) {
            ClipTransitionType.NONE -> {
                val clip = if (p < 0.5f) transition.outgoingClip else transition.incomingClip
                CompositionClipSurface(clip, currentTimeMs, progress, isPlaying, frameWidthPx, frameHeightPx)
            }
            ClipTransitionType.CROSS_DISSOLVE -> {
                Box(modifier = Modifier.fillMaxSize().alpha(1f - p)) {
                    CompositionClipSurface(transition.outgoingClip, currentTimeMs, progress, isPlaying, frameWidthPx, frameHeightPx)
                }
                Box(modifier = Modifier.fillMaxSize().alpha(p)) {
                    CompositionClipSurface(transition.incomingClip, currentTimeMs, progress, isPlaying, frameWidthPx, frameHeightPx)
                }
            }
            ClipTransitionType.SLIDE_LEFT -> {
                Box(modifier = Modifier.fillMaxSize().graphicsLayer { translationX = -frameWidthPx * p }) {
                    CompositionClipSurface(transition.outgoingClip, currentTimeMs, progress, isPlaying, frameWidthPx, frameHeightPx)
                }
                Box(modifier = Modifier.fillMaxSize().graphicsLayer { translationX = frameWidthPx * (1f - p) }) {
                    CompositionClipSurface(transition.incomingClip, currentTimeMs, progress, isPlaying, frameWidthPx, frameHeightPx)
                }
            }
            ClipTransitionType.SLIDE_RIGHT -> {
                Box(modifier = Modifier.fillMaxSize().graphicsLayer { translationX = frameWidthPx * p }) {
                    CompositionClipSurface(transition.outgoingClip, currentTimeMs, progress, isPlaying, frameWidthPx, frameHeightPx)
                }
                Box(modifier = Modifier.fillMaxSize().graphicsLayer { translationX = -frameWidthPx * (1f - p) }) {
                    CompositionClipSurface(transition.incomingClip, currentTimeMs, progress, isPlaying, frameWidthPx, frameHeightPx)
                }
            }
            ClipTransitionType.WIPE_CENTER -> {
                CompositionClipSurface(transition.outgoingClip, currentTimeMs, progress, isPlaying, frameWidthPx, frameHeightPx)
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            clip = true
                            shape = androidx.compose.foundation.shape.GenericShape { size, _ ->
                                val hw = size.width * 0.5f * p
                                val cx = size.width * 0.5f
                                moveTo(cx - hw, 0f)
                                lineTo(cx + hw, 0f)
                                lineTo(cx + hw, size.height)
                                lineTo(cx - hw, size.height)
                                close()
                            }
                        }
                ) {
                    CompositionClipSurface(transition.incomingClip, currentTimeMs, progress, isPlaying, frameWidthPx, frameHeightPx)
                }
            }
            ClipTransitionType.ZOOM_BURST -> {
                if (p < 0.5f) {
                    val s = 1f + p * 0.8f
                    Box(
                        modifier = Modifier.fillMaxSize().graphicsLayer {
                            scaleX = s
                            scaleY = s
                            alpha = (1f - p * 1.6f).coerceIn(0f, 1f)
                        }
                    ) {
                        CompositionClipSurface(transition.outgoingClip, currentTimeMs, progress, isPlaying, frameWidthPx, frameHeightPx)
                    }
                } else {
                    val s = 1.4f - (p - 0.5f) * 0.8f
                    Box(
                        modifier = Modifier.fillMaxSize().graphicsLayer {
                            scaleX = s
                            scaleY = s
                            alpha = ((p - 0.5f) * 2f).coerceIn(0f, 1f)
                        }
                    ) {
                        CompositionClipSurface(transition.incomingClip, currentTimeMs, progress, isPlaying, frameWidthPx, frameHeightPx)
                    }
                }
            }
            ClipTransitionType.FLASH_WHITE -> {
                val clip = if (p < 0.5f) transition.outgoingClip else transition.incomingClip
                CompositionClipSurface(clip, currentTimeMs, progress, isPlaying, frameWidthPx, frameHeightPx)
                val flashAlpha = (1f - abs(p - 0.5f) * 2f).coerceIn(0f, 1f) * 0.92f
                Box(modifier = Modifier.fillMaxSize().background(Color.White.copy(alpha = flashAlpha)))
            }
            ClipTransitionType.GLITCH_CUT -> {
                val clip = if (p < 0.5f) transition.outgoingClip else transition.incomingClip
                val jitterX = sin(p * 42f) * frameWidthPx * 0.04f * (1f - abs(p - 0.5f) * 2f)
                Box(modifier = Modifier.fillMaxSize().graphicsLayer { translationX = jitterX }) {
                    CompositionClipSurface(clip, currentTimeMs, progress, isPlaying, frameWidthPx, frameHeightPx)
                }
            }
        }
    }
}

@Composable
private fun CompositionClipSurface(
    clip: CompositionClip,
    currentTimeMs: Long,
    progress: Float,
    isPlaying: Boolean,
    frameWidthPx: Float,
    frameHeightPx: Float
) {
    val motion = ClipMotionHelper.resolveClipMotion(
        timeMs = currentTimeMs,
        startMs = clip.startMs,
        endMs = clip.endMs,
        inAnim = clip.inAnim,
        outAnim = clip.outAnim,
        inDurationMs = clip.inAnimDurationMs,
        outDurationMs = clip.outAnimDurationMs,
        isRestPreview = !isPlaying
    )
    val compAccentColor = Color(clip.accentArgb)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer {
                translationX = motion.txNorm * frameWidthPx
                translationY = motion.tyNorm * frameHeightPx
                scaleX = motion.scale
                scaleY = motion.scale
                rotationZ = motion.rotationDeg
                alpha = motion.alpha
                if (motion.wipeFraction < 0.999f) {
                    this.clip = true
                    shape = androidx.compose.foundation.shape.GenericShape { size, _ ->
                        moveTo(0f, 0f)
                        lineTo(size.width * motion.wipeFraction, 0f)
                        lineTo(size.width * motion.wipeFraction, size.height)
                        lineTo(0f, size.height)
                        close()
                    }
                }
            }
    ) {
        when (clip.mediaType) {
            CompositionMediaType.IMAGE -> {
                val bmp = remember(clip.mediaPath) {
                    clip.mediaPath?.let { StudioBitmapCache.getImageBitmap(it, maxDim = 1080) }
                }
                if (bmp != null) {
                    Image(
                        bitmap = bmp.asImageBitmap(),
                        contentDescription = clip.label,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Brush.linearGradient(listOf(Color(clip.bgColorArgb), Color(clip.bgEndColorArgb))))
                    )
                }
            }

            CompositionMediaType.VIDEO -> {
                val localMs = (currentTimeMs - clip.startMs).coerceAtLeast(0L)
                val frame = remember(clip.mediaPath, localMs / 120L) {
                    clip.mediaPath?.let { StudioBitmapCache.getVideoFrame(it, localMs, maxDim = 720) }
                }
                if (frame != null) {
                    Image(
                        bitmap = frame.asImageBitmap(),
                        contentDescription = clip.label,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Brush.linearGradient(listOf(Color(clip.bgColorArgb), Color(clip.bgEndColorArgb))))
                    )
                }
            }

            CompositionMediaType.COLOR -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(Color(clip.bgColorArgb), Color(clip.bgEndColorArgb))
                            )
                        )
                )
            }

            CompositionMediaType.PROCEDURAL -> {
                Image(
                    painter = painterResource(id = R.drawable.img_studio_hero_1797148789322),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .alpha(0.32f)
                )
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
            }
        }
    }
}
