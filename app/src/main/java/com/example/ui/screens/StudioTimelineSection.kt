package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateCentroidSize
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.ContentCut
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.ZoomIn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.studio.AudioClip
import com.example.studio.ClipTransitionType
import com.example.studio.CompositionClip
import com.example.studio.EffectClip
import com.example.studio.EffectTarget
import com.example.studio.OverlayLayer
import com.example.studio.TextLayer
import com.example.studio.TimelineSelectionType
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MotionCoral
import com.example.ui.theme.RenderGreen
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioObsidian
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceElevated
import com.example.ui.theme.StudioSurfaceHighlight
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.roundToLong
import kotlin.math.sin

@Composable
fun StudioTimelineSection(
    compositionClips: List<CompositionClip>,
    selectedCompositionClipId: String,
    textLayers: List<TextLayer>,
    selectedLayerId: String,
    overlayLayers: List<OverlayLayer>,
    selectedOverlayId: String?,
    audioClips: List<AudioClip>,
    selectedAudioClipId: String?,
    effectClips: List<EffectClip>,
    selectedEffectClipId: String?,
    selectionType: TimelineSelectionType,
    currentTimeMs: Long,
    totalDurationMs: Long,
    timelineZoom: Float,
    onScrubTo: (Long) -> Unit,
    onTimelineZoomChange: (Float) -> Unit,
    onSelectCompositionClip: (String) -> Unit,
    onSelectTextLayer: (String) -> Unit,
    onSelectOverlayLayer: (String) -> Unit,
    onSelectAudioClip: (String) -> Unit,
    onSelectEffectClip: (String) -> Unit,
    onOpenTransition: (String) -> Unit,
    onUpdateClipLive: (TimelineSelectionType, String, Long, Long) -> Unit,
    onCommitClipChange: () -> Unit,
    onSplitAtPlayhead: () -> Unit,
    onToggleKeyframe: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeTextLayer = textLayers.find { it.id == selectedLayerId } ?: textLayers.first()
    val activeCompClip = compositionClips.find { it.id == selectedCompositionClipId } ?: compositionClips.first()
    val activeOverlayLayer = overlayLayers.find { it.id == selectedOverlayId } ?: overlayLayers.lastOrNull()
    val activeAudioClip = audioClips.find { it.id == selectedAudioClipId } ?: audioClips.lastOrNull()
    val activeEffectClip = effectClips.find { it.id == selectedEffectClipId } ?: effectClips.lastOrNull()

    val canSplit = when (selectionType) {
        TimelineSelectionType.TEXT ->
            currentTimeMs > activeTextLayer.startMs + 250L && currentTimeMs < activeTextLayer.endMs - 250L
        TimelineSelectionType.COMPOSITION ->
            currentTimeMs > activeCompClip.startMs + 250L && currentTimeMs < activeCompClip.endMs - 250L
        TimelineSelectionType.EFFECT ->
            activeEffectClip != null &&
                currentTimeMs > activeEffectClip.startMs + 250L &&
                currentTimeMs < activeEffectClip.endMs - 250L
        TimelineSelectionType.OVERLAY ->
            activeOverlayLayer != null &&
                currentTimeMs > activeOverlayLayer.startMs + 250L &&
                currentTimeMs < activeOverlayLayer.endMs - 250L
        TimelineSelectionType.AUDIO ->
            activeAudioClip != null &&
                currentTimeMs > activeAudioClip.startMs + 250L &&
                currentTimeMs < activeAudioClip.endMs - 250L
    }

    val canKeyframe = when (selectionType) {
        TimelineSelectionType.TEXT ->
            currentTimeMs in activeTextLayer.startMs..activeTextLayer.endMs
        TimelineSelectionType.OVERLAY ->
            activeOverlayLayer != null &&
                currentTimeMs in activeOverlayLayer.startMs..activeOverlayLayer.endMs
        TimelineSelectionType.EFFECT ->
            activeEffectClip != null &&
                currentTimeMs in activeEffectClip.startMs..activeEffectClip.endMs
        TimelineSelectionType.COMPOSITION,
        TimelineSelectionType.AUDIO -> false
    }
    val hasKeyframeHere = when (selectionType) {
        TimelineSelectionType.TEXT ->
            activeTextLayer.keyframes.any { abs(it.timeMs - currentTimeMs) <= 160L }
        TimelineSelectionType.OVERLAY ->
            activeOverlayLayer != null &&
                activeOverlayLayer.keyframes.any { abs(it.timeMs - currentTimeMs) <= 160L }
        TimelineSelectionType.EFFECT ->
            activeEffectClip != null &&
                activeEffectClip.keyframes.any { abs(it.timeMs - currentTimeMs) <= 160L }
        TimelineSelectionType.COMPOSITION,
        TimelineSelectionType.AUDIO -> false
    }

    var activeSnapTimeMs by remember { mutableStateOf<Long?>(null) }

    val snapTargets = remember(
        compositionClips,
        textLayers,
        overlayLayers,
        audioClips,
        effectClips,
        currentTimeMs,
        totalDurationMs
    ) {
        buildList {
            add(0L)
            add(totalDurationMs)
            add(currentTimeMs)
            compositionClips.forEach { add(it.startMs); add(it.endMs) }
            textLayers.forEach { add(it.startMs); add(it.endMs) }
            overlayLayers.forEach { add(it.startMs); add(it.endMs) }
            audioClips.forEach { add(it.startMs); add(it.endMs) }
            effectClips.forEach { add(it.startMs); add(it.endMs) }
        }
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("studio_timeline_section"),
        color = StudioObsidian,
        border = BorderStroke(1.dp, StudioBorder.copy(alpha = 0.7f))
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Compact Track Action Strip: Split, Keyframe, Zoom
            TimelineActionToolbar(
                selectionLabel = when (selectionType) {
                    TimelineSelectionType.TEXT ->
                        "${stringResource(R.string.timeline_track_text)}: ${activeTextLayer.text}"
                    TimelineSelectionType.COMPOSITION ->
                        "${stringResource(R.string.timeline_track_main)}: ${activeCompClip.label}"
                    TimelineSelectionType.OVERLAY ->
                        "${stringResource(R.string.timeline_track_overlay)}: ${activeOverlayLayer?.name ?: "-"}"
                    TimelineSelectionType.AUDIO ->
                        "${stringResource(R.string.timeline_track_audio)}: ${activeAudioClip?.title ?: "-"}"
                    TimelineSelectionType.EFFECT ->
                        "${stringResource(R.string.timeline_track_effect)}: ${activeEffectClip?.effect?.displayName ?: "-"}"
                },
                canSplit = canSplit,
                canKeyframe = canKeyframe,
                hasKeyframeHere = hasKeyframeHere,
                timelineZoom = timelineZoom,
                onSplitClick = onSplitAtPlayhead,
                onKeyframeClick = onToggleKeyframe,
                onZoomCycleClick = {
                    val nextZoom = when {
                        timelineZoom < 1.35f -> 1.6f
                        timelineZoom < 2.2f -> 2.6f
                        else -> 1.0f
                    }
                    onTimelineZoomChange(nextZoom)
                }
            )

            // Playhead starts at left (originX) then scrolls following playback
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(142.dp)
                    .background(Color(0xFF07080D))
                    .clipToBounds()
            ) {
                val density = LocalDensity.current
                val viewportWidthPx = with(density) { maxWidth.toPx() }.coerceAtLeast(1f)
                val pxPerSecPx = with(density) { (56.dp * timelineZoom).toPx() }.coerceAtLeast(16f)
                val originX = with(density) { 52.dp.toPx() }
                val rightMarginPx = with(density) { 24.dp.toPx() }
                val followPivotX = maxOf(originX, viewportWidthPx * 0.5f)
                val totalDurationPx = (totalDurationMs / 1000f) * pxPerSecPx
                val maxScrollPx = (originX + totalDurationPx + rightMarginPx - viewportWidthPx)
                    .coerceAtLeast(0f)
                val currentXOffset = (currentTimeMs / 1000f) * pxPerSecPx
                val scrollPx = (originX + currentXOffset - followPivotX).coerceIn(0f, maxScrollPx)
                val timelineStartX = originX - scrollPx
                val playheadX = timelineStartX + currentXOffset
                val snapThresholdMs = ((10.dp.value * density.density / pxPerSecPx) * 1000f)
                    .toLong()
                    .coerceIn(70L, 260L)

                val latestTimeMs by rememberUpdatedState(currentTimeMs)
                val latestZoom by rememberUpdatedState(timelineZoom)
                val latestTimelineStartX by rememberUpdatedState(timelineStartX)
                val textMeasurer = rememberTextMeasurer()

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(pxPerSecPx, totalDurationMs) {
                            awaitEachGesture {
                                awaitFirstDown(requireUnconsumed = false)
                                var pastSlop = false
                                var accumPanX = 0f
                                var accumZoom = 1f
                                val touchSlop = viewConfiguration.touchSlop

                                do {
                                    val event = awaitPointerEvent()
                                    val canceled = event.changes.any { it.isConsumed }
                                    if (!canceled) {
                                        val zoomChange = event.calculateZoom()
                                        val pan = event.calculatePan()
                                        val pointerCount = event.changes.count { it.pressed }

                                        if (!pastSlop) {
                                            accumPanX += abs(pan.x)
                                            accumZoom *= zoomChange
                                            val centroid = event.calculateCentroidSize(useCurrent = false)
                                            if (accumPanX > touchSlop ||
                                                abs(1f - accumZoom) * centroid > touchSlop ||
                                                pointerCount > 1
                                            ) {
                                                pastSlop = true
                                            }
                                        }

                                        if (pastSlop) {
                                            if (pointerCount > 1 && abs(zoomChange - 1f) > 0.005f) {
                                                onTimelineZoomChange(latestZoom * zoomChange)
                                            }
                                            if (abs(pan.x) > 0.1f) {
                                                val deltaMs = -(pan.x / pxPerSecPx) * 1000f
                                                val nextMs = (latestTimeMs + deltaMs.roundToInt())
                                                    .coerceIn(0L, totalDurationMs)
                                                onScrubTo(nextMs)
                                            }
                                            event.changes.forEach {
                                                if (it.positionChanged()) it.consume()
                                            }
                                        }
                                    }
                                } while (!canceled && event.changes.any { it.pressed })
                            }
                        }
                ) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        TimelineRuler(
                            totalDurationMs = totalDurationMs,
                            timelineStartX = timelineStartX,
                            latestTimelineStartX = latestTimelineStartX,
                            pxPerSecPx = pxPerSecPx,
                            timelineZoom = timelineZoom,
                            textMeasurer = textMeasurer,
                            onScrubTo = onScrubTo
                        )

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .verticalScroll(rememberScrollState())
                                .padding(vertical = 6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            // Track 1: Main Composition Track + Split Transition Junction Buttons
                            val sortedComps = remember(compositionClips) {
                                compositionClips.sortedBy { it.startMs }
                            }
                            TimelineTrackLane(
                                label = stringResource(R.string.timeline_track_main),
                                laneHeightDp = 36f
                            ) {
                                sortedComps.forEach { clip ->
                                    val isSelected = selectionType == TimelineSelectionType.COMPOSITION &&
                                        clip.id == selectedCompositionClipId
                                    TimelineClipBar(
                                        id = clip.id,
                                        title = clip.label,
                                        startMs = clip.startMs,
                                        endMs = clip.endMs,
                                        totalDurationMs = totalDurationMs,
                                        currentTimeMs = currentTimeMs,
                                        timelineStartX = timelineStartX,
                                        pxPerSecPx = pxPerSecPx,
                                        selected = isSelected,
                                        barColor = Color(clip.accentArgb),
                                        keyframeTimesMs = emptyList(),
                                        isCompositionWaveform = true,
                                        snapTargets = snapTargets,
                                        snapThresholdMs = snapThresholdMs,
                                        onSnapIndicator = { activeSnapTimeMs = it },
                                        onSelect = { onSelectCompositionClip(clip.id) },
                                        onLiveRangeChange = { s, e ->
                                            onUpdateClipLive(
                                                TimelineSelectionType.COMPOSITION,
                                                clip.id,
                                                s,
                                                e
                                            )
                                        },
                                        onCommitChange = {
                                            activeSnapTimeMs = null
                                            onCommitClipChange()
                                        }
                                    )
                                }

                                // Transition badges on cut junctions between adjacent composition clips
                                for (i in 0 until sortedComps.lastIndex) {
                                    val left = sortedComps[i]
                                    val right = sortedComps[i + 1]
                                    if (abs(left.endMs - right.startMs) <= 120L) {
                                        val jxPx = timelineStartX + (left.endMs / 1000f) * pxPerSecPx
                                        val hasTrans = left.transitionOut != ClipTransitionType.NONE
                                        val halfButtonPx = with(density) { 12.dp.toPx() }
                                        Box(
                                            modifier = Modifier
                                                .offset { IntOffset((jxPx - halfButtonPx).roundToInt(), 0) }
                                                .size(24.dp)
                                                .align(Alignment.CenterStart)
                                                .clip(CircleShape)
                                                .background(if (hasTrans) MotionCoral else StudioSurfaceElevated)
                                                .border(
                                                    1.2.dp,
                                                    if (hasTrans) Color.White else ElectricCyan.copy(alpha = 0.7f),
                                                    CircleShape
                                                )
                                                .clickable { onOpenTransition(left.id) }
                                                .testTag("transition_badge_${left.id}"),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = if (hasTrans) Icons.Rounded.AutoFixHigh else Icons.Rounded.SwapHoriz,
                                                contentDescription = stringResource(R.string.cd_add_transition),
                                                tint = if (hasTrans) Color.White else ElectricCyan,
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            // Track 2+: Text Layer Tracks
                            textLayers.forEach { layer ->
                                val isSelected = selectionType == TimelineSelectionType.TEXT &&
                                    layer.id == selectedLayerId
                                TimelineTrackLane(
                                    label = stringResource(R.string.timeline_track_text),
                                    laneHeightDp = 34f
                                ) {
                                    TimelineClipBar(
                                        id = layer.id,
                                        title = layer.text,
                                        startMs = layer.startMs,
                                        endMs = layer.endMs,
                                        totalDurationMs = totalDurationMs,
                                        currentTimeMs = currentTimeMs,
                                        timelineStartX = timelineStartX,
                                        pxPerSecPx = pxPerSecPx,
                                        selected = isSelected,
                                        barColor = ElectricCyan,
                                        keyframeTimesMs = layer.keyframes.map { it.timeMs },
                                        isCompositionWaveform = false,
                                        snapTargets = snapTargets,
                                        snapThresholdMs = snapThresholdMs,
                                        onSnapIndicator = { activeSnapTimeMs = it },
                                        onSelect = { onSelectTextLayer(layer.id) },
                                        onLiveRangeChange = { s, e ->
                                            onUpdateClipLive(TimelineSelectionType.TEXT, layer.id, s, e)
                                        },
                                        onCommitChange = {
                                            activeSnapTimeMs = null
                                            onCommitClipChange()
                                        }
                                    )
                                }
                            }

                            // Track 3+: Overlay Tracks (stickers & imported photos)
                            overlayLayers.forEach { ov ->
                                val isSelected = selectionType == TimelineSelectionType.OVERLAY &&
                                    ov.id == activeOverlayLayer?.id
                                TimelineTrackLane(
                                    label = stringResource(R.string.timeline_track_overlay),
                                    laneHeightDp = 32f
                                ) {
                                    TimelineClipBar(
                                        id = ov.id,
                                        title = ov.name,
                                        startMs = ov.startMs,
                                        endMs = ov.endMs,
                                        totalDurationMs = totalDurationMs,
                                        currentTimeMs = currentTimeMs,
                                        timelineStartX = timelineStartX,
                                        pxPerSecPx = pxPerSecPx,
                                        selected = isSelected,
                                        barColor = Color(0xFFFF9F1C),
                                        keyframeTimesMs = ov.keyframes.map { it.timeMs },
                                        isCompositionWaveform = false,
                                        snapTargets = snapTargets,
                                        snapThresholdMs = snapThresholdMs,
                                        onSnapIndicator = { activeSnapTimeMs = it },
                                        onSelect = { onSelectOverlayLayer(ov.id) },
                                        onLiveRangeChange = { s, e ->
                                            onUpdateClipLive(TimelineSelectionType.OVERLAY, ov.id, s, e)
                                        },
                                        onCommitChange = {
                                            activeSnapTimeMs = null
                                            onCommitClipChange()
                                        }
                                    )
                                }
                            }

                            // Track 4+: Effect Track Lanes
                            effectClips.forEach { fxClip ->
                                val isSelected = selectionType == TimelineSelectionType.EFFECT &&
                                    fxClip.id == activeEffectClip?.id
                                val fxTitle = if (fxClip.target == EffectTarget.ALL) {
                                    fxClip.effect.displayName
                                } else {
                                    "${fxClip.effect.displayName} • ${fxClip.target.label}"
                                }
                                TimelineTrackLane(
                                    label = stringResource(R.string.timeline_track_effect),
                                    laneHeightDp = 32f
                                ) {
                                    TimelineClipBar(
                                        id = fxClip.id,
                                        title = fxTitle,
                                        startMs = fxClip.startMs,
                                        endMs = fxClip.endMs,
                                        totalDurationMs = totalDurationMs,
                                        currentTimeMs = currentTimeMs,
                                        timelineStartX = timelineStartX,
                                        pxPerSecPx = pxPerSecPx,
                                        selected = isSelected,
                                        barColor = Color(0xFFA855F7),
                                        keyframeTimesMs = fxClip.keyframes.map { it.timeMs },
                                        isCompositionWaveform = false,
                                        snapTargets = snapTargets,
                                        snapThresholdMs = snapThresholdMs,
                                        onSnapIndicator = { activeSnapTimeMs = it },
                                        onSelect = { onSelectEffectClip(fxClip.id) },
                                        onLiveRangeChange = { s, e ->
                                            onUpdateClipLive(TimelineSelectionType.EFFECT, fxClip.id, s, e)
                                        },
                                        onCommitChange = {
                                            activeSnapTimeMs = null
                                            onCommitClipChange()
                                        }
                                    )
                                }
                            }

                            // Track 5+: Audio Track Lanes
                            audioClips.forEach { aud ->
                                val isSelected = selectionType == TimelineSelectionType.AUDIO &&
                                    aud.id == activeAudioClip?.id
                                TimelineTrackLane(
                                    label = stringResource(R.string.timeline_track_audio),
                                    laneHeightDp = 32f
                                ) {
                                    TimelineClipBar(
                                        id = aud.id,
                                        title = if (aud.muted) "${aud.title} (Mute)" else aud.title,
                                        startMs = aud.startMs,
                                        endMs = aud.endMs,
                                        totalDurationMs = totalDurationMs,
                                        currentTimeMs = currentTimeMs,
                                        timelineStartX = timelineStartX,
                                        pxPerSecPx = pxPerSecPx,
                                        selected = isSelected,
                                        barColor = RenderGreen,
                                        keyframeTimesMs = emptyList(),
                                        isCompositionWaveform = true,
                                        snapTargets = snapTargets,
                                        snapThresholdMs = snapThresholdMs,
                                        onSnapIndicator = { activeSnapTimeMs = it },
                                        onSelect = { onSelectAudioClip(aud.id) },
                                        onLiveRangeChange = { s, e ->
                                            onUpdateClipLive(TimelineSelectionType.AUDIO, aud.id, s, e)
                                        },
                                        onCommitChange = {
                                            activeSnapTimeMs = null
                                            onCommitClipChange()
                                        }
                                    )
                                }
                            }
                        }
                    }

                    // Magnetic Snap Guide + Playhead Overlay
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val snapMs = activeSnapTimeMs
                        if (snapMs != null) {
                            val snapX = timelineStartX + (snapMs / 1000f) * pxPerSecPx
                            drawLine(
                                color = Color(0xFFFFD166),
                                start = Offset(snapX, 0f),
                                end = Offset(snapX, size.height),
                                strokeWidth = 1.6.dp.toPx(),
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f)
                            )
                        }

                        drawLine(
                            color = Color.White,
                            start = Offset(playheadX, 10.dp.toPx()),
                            end = Offset(playheadX, size.height),
                            strokeWidth = 2.dp.toPx()
                        )
                        val headHalf = 5.5.dp.toPx()
                        val headPath = Path().apply {
                            moveTo(playheadX - headHalf, 0f)
                            lineTo(playheadX + headHalf, 0f)
                            lineTo(playheadX + headHalf, 7.dp.toPx())
                            lineTo(playheadX, 13.dp.toPx())
                            lineTo(playheadX - headHalf, 7.dp.toPx())
                            close()
                        }
                        drawPath(path = headPath, color = ElectricCyan)
                    }
                }
            }
        }
    }
}

@Composable
private fun TimelineActionToolbar(
    selectionLabel: String,
    canSplit: Boolean,
    canKeyframe: Boolean,
    hasKeyframeHere: Boolean,
    timelineZoom: Float,
    onSplitClick: () -> Unit,
    onKeyframeClick: () -> Unit,
    onZoomCycleClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(StudioSurface)
            .padding(horizontal = 12.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = selectionLabel,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = TextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Surface(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .height(32.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(enabled = canSplit, onClick = onSplitClick)
                    .testTag("timeline_split_button"),
                shape = RoundedCornerShape(8.dp),
                color = if (canSplit) StudioSurfaceElevated else StudioObsidian,
                border = BorderStroke(
                    1.dp,
                    if (canSplit) StudioBorder else StudioBorder.copy(alpha = 0.4f)
                )
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ContentCut,
                        contentDescription = stringResource(R.string.timeline_split),
                        tint = if (canSplit) TextPrimary else TextMuted.copy(alpha = 0.4f),
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = stringResource(R.string.timeline_split),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (canSplit) TextPrimary else TextMuted.copy(alpha = 0.4f)
                    )
                }
            }

            Surface(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .height(32.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(enabled = canKeyframe, onClick = onKeyframeClick)
                    .testTag("timeline_keyframe_button"),
                shape = RoundedCornerShape(8.dp),
                color = if (hasKeyframeHere) StudioSurfaceHighlight else StudioSurfaceElevated,
                border = BorderStroke(
                    1.dp,
                    if (hasKeyframeHere) ElectricCyan else StudioBorder
                )
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Canvas(modifier = Modifier.size(11.dp)) {
                        val c = Offset(size.width * 0.5f, size.height * 0.5f)
                        val r = size.minDimension * 0.45f
                        val p = Path().apply {
                            moveTo(c.x, c.y - r)
                            lineTo(c.x + r, c.y)
                            lineTo(c.x, c.y + r)
                            lineTo(c.x - r, c.y)
                            close()
                        }
                        val tint = when {
                            !canKeyframe -> TextMuted.copy(alpha = 0.4f)
                            hasKeyframeHere -> ElectricCyan
                            else -> Color(0xFFFFD166)
                        }
                        if (hasKeyframeHere) {
                            drawPath(p, color = tint)
                        } else {
                            drawPath(p, color = tint, style = Stroke(width = 1.6.dp.toPx()))
                        }
                    }
                    Text(
                        text = stringResource(R.string.timeline_keyframe),
                        style = MaterialTheme.typography.labelSmall,
                        color = when {
                            !canKeyframe -> TextMuted.copy(alpha = 0.4f)
                            hasKeyframeHere -> ElectricCyan
                            else -> TextPrimary
                        }
                    )
                }
            }

            Surface(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .height(32.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onZoomCycleClick)
                    .testTag("timeline_zoom_button"),
                shape = RoundedCornerShape(8.dp),
                color = StudioSurfaceElevated,
                border = BorderStroke(1.dp, StudioBorder)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ZoomIn,
                        contentDescription = null,
                        tint = ElectricCyan,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = String.format(Locale.US, "%.1fx", timelineZoom),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold
                        ),
                        color = ElectricCyan
                    )
                }
            }
        }
    }
}

@Composable
private fun TimelineRuler(
    totalDurationMs: Long,
    timelineStartX: Float,
    latestTimelineStartX: Float,
    pxPerSecPx: Float,
    timelineZoom: Float,
    textMeasurer: TextMeasurer,
    onScrubTo: (Long) -> Unit
) {
    val labelStyle = TextStyle(
        fontFamily = JetBrainsMonoFontFamily,
        fontSize = 9.sp,
        color = TextMuted
    )

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(24.dp)
            .background(Color(0xFF0D0F18))
            .pointerInput(pxPerSecPx, totalDurationMs) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    down.consume()
                    var curMs = (((down.position.x - latestTimelineStartX) / pxPerSecPx) * 1000f)
                        .roundToLong()
                        .coerceIn(0L, totalDurationMs)
                    onScrubTo(curMs)
                    var prevX = down.position.x

                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == down.id } ?: break
                        if (!change.pressed) break
                        if (change.positionChanged()) {
                            val dx = change.position.x - prevX
                            prevX = change.position.x
                            change.consume()
                            curMs = (curMs + ((dx / pxPerSecPx) * 1000f).roundToLong())
                                .coerceIn(0L, totalDurationMs)
                            onScrubTo(curMs)
                        }
                    }
                }
            }
    ) {
        val majorStepMs = if (timelineZoom >= 2.0f) 500L else 1000L
        val minorStepMs = majorStepMs / 5L
        var t = 0L
        while (t <= totalDurationMs) {
            val x = timelineStartX + (t / 1000f) * pxPerSecPx
            if (x in -40f..(size.width + 40f)) {
                val isMajor = t % majorStepMs == 0L
                val tickH = if (isMajor) 8.dp.toPx() else 4.dp.toPx()
                drawLine(
                    color = if (isMajor) TextSecondary.copy(alpha = 0.7f) else TextMuted.copy(alpha = 0.45f),
                    start = Offset(x, size.height - tickH),
                    end = Offset(x, size.height),
                    strokeWidth = if (isMajor) 1.4.dp.toPx() else 1.dp.toPx()
                )
                if (isMajor) {
                    val label = if (majorStepMs == 500L && t % 1000L != 0L) {
                        String.format(Locale.US, "%.1fs", t / 1000f)
                    } else {
                        String.format(Locale.US, "%02d:%02d", (t / 1000L) / 60L, (t / 1000L) % 60L)
                    }
                    val result = textMeasurer.measure(label, style = labelStyle)
                    drawText(
                        textLayoutResult = result,
                        topLeft = Offset(x - result.size.width * 0.5f, 3.dp.toPx())
                    )
                }
            }
            t += minorStepMs
        }
        drawLine(
            color = StudioBorder.copy(alpha = 0.7f),
            start = Offset(0f, size.height),
            end = Offset(size.width, size.height),
            strokeWidth = 1.dp.toPx()
        )
    }
}

@Composable
private fun TimelineTrackLane(
    label: String,
    laneHeightDp: Float,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(laneHeightDp.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(StudioSurface.copy(alpha = 0.45f))
        )

        content()

        Surface(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(start = 6.dp),
            shape = RoundedCornerShape(5.dp),
            color = StudioObsidian.copy(alpha = 0.82f),
            border = BorderStroke(0.8.dp, StudioBorder)
        ) {
            Text(
                text = label,
                modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp),
                color = TextMuted
            )
        }
    }
}

@Composable
private fun TimelineClipBar(
    id: String,
    title: String,
    startMs: Long,
    endMs: Long,
    totalDurationMs: Long,
    currentTimeMs: Long,
    timelineStartX: Float,
    pxPerSecPx: Float,
    selected: Boolean,
    barColor: Color,
    keyframeTimesMs: List<Long>,
    isCompositionWaveform: Boolean,
    snapTargets: List<Long>,
    snapThresholdMs: Long,
    onSnapIndicator: (Long?) -> Unit,
    onSelect: () -> Unit,
    onLiveRangeChange: (Long, Long) -> Unit,
    onCommitChange: () -> Unit
) {
    val density = LocalDensity.current
    val xStartPx = timelineStartX + (startMs / 1000f) * pxPerSecPx
    val widthPx = (((endMs - startMs) / 1000f) * pxPerSecPx).coerceAtLeast(with(density) { 26.dp.toPx() })
    val widthDp = with(density) { widthPx.toDp() }

    val latestStartMs by rememberUpdatedState(startMs)
    val latestEndMs by rememberUpdatedState(endMs)
    val latestSnapTargets by rememberUpdatedState(snapTargets)

    fun applySnap(candidate: Long, excludeStart: Long, excludeEnd: Long): Pair<Long, Long?> {
        var bestTarget: Long? = null
        var bestDist = Long.MAX_VALUE
        for (target in latestSnapTargets) {
            if (target == excludeStart || target == excludeEnd) continue
            val d = abs(candidate - target)
            if (d <= snapThresholdMs && d < bestDist) {
                bestDist = d
                bestTarget = target
            }
        }
        return if (bestTarget != null) bestTarget to bestTarget else candidate to null
    }

    Box(
        modifier = Modifier
            .offset { IntOffset(xStartPx.roundToInt(), 0) }
            .width(widthDp)
            .fillMaxHeight()
            .clip(RoundedCornerShape(8.dp))
            .background(
                if (selected) barColor.copy(alpha = 0.28f) else barColor.copy(alpha = 0.16f)
            )
            .border(
                width = if (selected) 1.6.dp else 1.dp,
                color = if (selected) Color.White else barColor.copy(alpha = 0.65f),
                shape = RoundedCornerShape(8.dp)
            )
            .clickable(onClick = onSelect)
            .pointerInput(id, pxPerSecPx, selected) {
                if (!selected) return@pointerInput
                var dragStart = 0L
                var dragEnd = 0L
                detectHorizontalDragGestures(
                    onDragStart = {
                        dragStart = latestStartMs
                        dragEnd = latestEndMs
                    },
                    onDragEnd = { onCommitChange() },
                    onDragCancel = { onCommitChange() },
                    onHorizontalDrag = { change, dragAmount ->
                        change.consume()
                        val deltaMs = ((dragAmount / pxPerSecPx) * 1000f).roundToInt().toLong()
                        val duration = (dragEnd - dragStart).coerceAtLeast(400L)
                        val rawStart = (dragStart + deltaMs).coerceIn(0L, totalDurationMs - duration)
                        val (snappedS, snap1) = applySnap(rawStart, latestStartMs, latestEndMs)
                        val (snappedE, snap2) = applySnap(rawStart + duration, latestStartMs, latestEndMs)

                        val finalStart = when {
                            snap1 != null -> snappedS.coerceIn(0L, totalDurationMs - duration)
                            snap2 != null -> (snappedE - duration).coerceIn(0L, totalDurationMs - duration)
                            else -> rawStart
                        }
                        dragStart = finalStart
                        dragEnd = finalStart + duration
                        onSnapIndicator(snap1 ?: snap2)
                        onLiveRangeChange(dragStart, dragEnd)
                    }
                )
            }
            .testTag("timeline_clip_$id")
    ) {
        if (isCompositionWaveform) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val path = Path()
                val midY = size.height * 0.52f
                val steps = 28
                for (i in 0..steps) {
                    val t = i.toFloat() / steps
                    val x = t * size.width
                    val y = midY + sin(t * 6f * PI.toFloat()) * (size.height * 0.24f)
                    if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                }
                drawPath(
                    path = path,
                    brush = Brush.horizontalGradient(listOf(ElectricCyan, barColor, MotionCoral)),
                    style = Stroke(width = 2.dp.toPx())
                )
            }
        }

        Text(
            text = title,
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(horizontal = if (selected) 16.dp else 8.dp),
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp
            ),
            color = TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        if (keyframeTimesMs.isNotEmpty() && endMs > startMs) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val clipSpan = (endMs - startMs).toFloat()
                keyframeTimesMs.forEach { kfTimeMs ->
                    val frac = ((kfTimeMs - startMs) / clipSpan).coerceIn(0f, 1f)
                    val kx = frac * size.width
                    val ky = size.height * 0.5f
                    val r = 4.5.dp.toPx()
                    val diamond = Path().apply {
                        moveTo(kx, ky - r)
                        lineTo(kx + r, ky)
                        lineTo(kx, ky + r)
                        lineTo(kx - r, ky)
                        close()
                    }
                    val isNear = abs(kfTimeMs - currentTimeMs) <= 160L
                    drawPath(
                        path = diamond,
                        color = if (isNear) ElectricCyan else Color(0xFFFFD166)
                    )
                }
            }
        }

        if (selected) {
            TrimHandle(
                isLeft = true,
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .pointerInput("trim_left_$id", pxPerSecPx) {
                        var curS = 0L
                        detectHorizontalDragGestures(
                            onDragStart = { curS = latestStartMs },
                            onDragEnd = { onCommitChange() },
                            onDragCancel = { onCommitChange() },
                            onHorizontalDrag = { change, dragAmount ->
                                change.consume()
                                val deltaMs = ((dragAmount / pxPerSecPx) * 1000f).roundToInt().toLong()
                                val raw = (curS + deltaMs).coerceIn(0L, latestEndMs - 400L)
                                val (snapped, snapAt) = applySnap(raw, latestStartMs, latestEndMs)
                                curS = snapped.coerceIn(0L, latestEndMs - 400L)
                                onSnapIndicator(snapAt)
                                onLiveRangeChange(curS, latestEndMs)
                            }
                        )
                    }
                    .testTag("trim_left_$id")
            )

            TrimHandle(
                isLeft = false,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .pointerInput("trim_right_$id", pxPerSecPx) {
                        var curE = 0L
                        detectHorizontalDragGestures(
                            onDragStart = { curE = latestEndMs },
                            onDragEnd = { onCommitChange() },
                            onDragCancel = { onCommitChange() },
                            onHorizontalDrag = { change, dragAmount ->
                                change.consume()
                                val deltaMs = ((dragAmount / pxPerSecPx) * 1000f).roundToInt().toLong()
                                val raw = (curE + deltaMs).coerceIn(latestStartMs + 400L, totalDurationMs)
                                val (snapped, snapAt) = applySnap(raw, latestStartMs, latestEndMs)
                                curE = snapped.coerceIn(latestStartMs + 400L, totalDurationMs)
                                onSnapIndicator(snapAt)
                                onLiveRangeChange(latestStartMs, curE)
                            }
                        )
                    }
                    .testTag("trim_right_$id")
            )
        }
    }
}

@Composable
private fun TrimHandle(
    isLeft: Boolean,
    modifier: Modifier = Modifier
) {
    val shape = if (isLeft) {
        RoundedCornerShape(topStart = 8.dp, bottomStart = 8.dp)
    } else {
        RoundedCornerShape(topEnd = 8.dp, bottomEnd = 8.dp)
    }
    Box(
        modifier = modifier
            .width(14.dp)
            .fillMaxHeight()
            .background(Color.White, shape),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .width(2.5.dp)
                .height(14.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(StudioObsidian)
        )
    }
}
