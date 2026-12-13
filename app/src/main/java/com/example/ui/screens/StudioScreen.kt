package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Redo
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AspectRatio
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Title
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.studio.AnimSlotMode
import com.example.studio.AspectRatioPreset
import com.example.studio.EffectCategory
import com.example.studio.EffectSubPanel
import com.example.studio.EffectTarget
import com.example.studio.ExportFps
import com.example.studio.ExportResolution
import com.example.studio.StudioEffect
import com.example.studio.StudioFontStyle
import com.example.studio.StudioTextAnimation
import com.example.studio.StudioTextPreset
import com.example.studio.StudioTool
import com.example.studio.StudioUiState
import com.example.studio.TextStyleConfig
import com.example.studio.TextSubPanel
import com.example.studio.TimelineSelectionType
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioObsidian
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceElevated
import com.example.ui.theme.StudioSurfaceHighlight
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.util.Locale

@Composable
fun StudioScreen(
    uiState: StudioUiState,
    onBackClick: () -> Unit,
    onOpenRatioSheet: () -> Unit,
    onDismissRatioSheet: () -> Unit,
    onSelectRatio: (AspectRatioPreset) -> Unit,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
    onOpenExportSheet: () -> Unit,
    onDismissExportSheet: () -> Unit,
    onSelectResolution: (ExportResolution) -> Unit,
    onSelectFps: (ExportFps) -> Unit,
    onConfirmExport: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onSeekTo: (Long) -> Unit,
    onSelectTool: (StudioTool) -> Unit,
    onCloseTextFoldout: () -> Unit,
    onOpenEditTextDialog: () -> Unit,
    onDismissEditTextDialog: () -> Unit,
    onUpdateOverlayText: (String) -> Unit,
    onOpenFontPicker: () -> Unit,
    onOpenStylePicker: () -> Unit,
    onOpenFormatPicker: () -> Unit,
    onOpenAnimationPicker: () -> Unit,
    onSelectAnimSlot: (AnimSlotMode) -> Unit,
    onUpdateAnimSlotDuration: (Long, Boolean) -> Unit,
    onOpenPresetPicker: () -> Unit,
    onOpenTimingPicker: () -> Unit,
    onOpenLayersPicker: () -> Unit,
    onCloseTextSubPanel: () -> Unit,
    onSelectFontStyle: (StudioFontStyle) -> Unit,
    onSelectTextAnimation: (StudioTextAnimation) -> Unit,
    onUpdateStyleConfig: (TextStyleConfig, Boolean) -> Unit,
    onApplyTextPreset: (StudioTextPreset) -> Unit,
    onSelectLayer: (String, Boolean) -> Unit,
    onDoubleTapLayer: (String) -> Unit,
    onLayerTransformLive: (String, Float, Float, Float, Float) -> Unit,
    onLayerTransformCommit: (String) -> Unit,
    onAddTextLayer: (String) -> Unit,
    onDuplicateTextLayer: (String) -> Unit,
    onDeleteTextLayer: (String) -> Unit,
    onMoveTextLayer: (String, Boolean) -> Unit,
    onUpdateLayerTiming: (Long, Long, Boolean) -> Unit,
    onUpdateLayerSpeed: (Float) -> Unit,
    onToggleLayerLoop: () -> Unit,
    onScrubTo: (Long) -> Unit,
    onTimelineZoomChange: (Float) -> Unit,
    onSelectCompositionClip: (String) -> Unit,
    onUpdateTimelineClipLive: (TimelineSelectionType, String, Long, Long) -> Unit,
    onCommitTimelineClipChange: () -> Unit,
    onSplitAtPlayhead: () -> Unit,
    onToggleKeyframe: () -> Unit,
    onCloseEffectFoldout: () -> Unit,
    onOpenEffectSubPanel: (EffectSubPanel, Boolean) -> Unit,
    onToggleAddNewEffectMode: () -> Unit,
    onCloseEffectSubPanel: () -> Unit,
    onSelectEffect: (StudioEffect) -> Unit,
    onSelectEffectClip: (String) -> Unit,
    onDuplicateSelectedEffectClip: () -> Unit,
    onDeleteSelectedEffectClip: () -> Unit,
    onUpdateEffectAdjustments: (Float, Float, Long, Long, Boolean) -> Unit,
    onUpdateEffectTarget: (EffectTarget) -> Unit,
    onToggleFavoriteEffect: (String) -> Unit,
    onToggleSelectedEffectKeyframe: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler {
        when {
            uiState.selectedTool == StudioTool.TEXT && uiState.activeTextSubPanel != TextSubPanel.NONE -> {
                onCloseTextSubPanel()
            }
            uiState.selectedTool == StudioTool.TEXT -> {
                onCloseTextFoldout()
            }
            uiState.selectedTool == StudioTool.EFFECT && uiState.activeEffectSubPanel != EffectSubPanel.NONE -> {
                onCloseEffectSubPanel()
            }
            uiState.selectedTool == StudioTool.EFFECT -> {
                onCloseEffectFoldout()
            }
            else -> {
                onBackClick()
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(StudioObsidian)
            .statusBarsPadding()
    ) {
        // Top Studio Header Bar
        StudioTopHeader(
            aspectRatio = uiState.snapshot.aspectRatio,
            canUndo = uiState.canUndo,
            canRedo = uiState.canRedo,
            onBackClick = onBackClick,
            onRatioClick = onOpenRatioSheet,
            onUndoClick = onUndo,
            onRedoClick = onRedo,
            onExportClick = onOpenExportSheet
        )

        // Central Preview Stage with Centered Play/Pause + Duration always right below the preview
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentAlignment = Alignment.Center
        ) {
            StudioCanvasPreview(
                aspectRatio = uiState.snapshot.aspectRatio,
                compositionClips = uiState.snapshot.compositionClips,
                textLayers = uiState.snapshot.textLayers,
                effectClips = uiState.snapshot.effectClips,
                selectedLayerId = uiState.snapshot.selectedLayer.id,
                isTextEditing = uiState.selectedTool == StudioTool.TEXT,
                currentTimeMs = uiState.currentTimeMs,
                totalDurationMs = uiState.totalDurationMs,
                isPlaying = uiState.isPlaying,
                selectedResolution = uiState.selectedResolution,
                selectedFps = uiState.selectedFps,
                onSelectLayer = { layerId -> onSelectLayer(layerId, true) },
                onDoubleTapLayer = onDoubleTapLayer,
                onLayerTransformLive = onLayerTransformLive,
                onLayerTransformCommit = onLayerTransformCommit,
                modifier = Modifier.fillMaxSize(),
                transportContent = {
                    CenteredPreviewTransport(
                        isPlaying = uiState.isPlaying,
                        currentTimeMs = uiState.currentTimeMs,
                        totalDurationMs = uiState.totalDurationMs,
                        onTogglePlayPause = onTogglePlayPause
                    )
                }
            )
        }

        // Multi-Track & Precision Timeline right below Preview+Transport
        AnimatedVisibility(
            visible = uiState.activeTextSubPanel == TextSubPanel.NONE &&
                uiState.activeEffectSubPanel == EffectSubPanel.NONE,
            enter = fadeIn(tween(180)) + expandVertically(tween(180)),
            exit = fadeOut(tween(140)) + shrinkVertically(tween(140))
        ) {
            StudioTimelineSection(
                compositionClips = uiState.snapshot.compositionClips,
                selectedCompositionClipId = uiState.snapshot.selectedCompositionClip.id,
                textLayers = uiState.snapshot.textLayers,
                selectedLayerId = uiState.snapshot.selectedLayer.id,
                effectClips = uiState.snapshot.effectClips,
                selectedEffectClipId = uiState.snapshot.selectedEffectClip?.id,
                selectionType = uiState.snapshot.timelineSelectionType,
                currentTimeMs = uiState.currentTimeMs,
                totalDurationMs = uiState.totalDurationMs,
                timelineZoom = uiState.timelineZoom,
                onScrubTo = onScrubTo,
                onTimelineZoomChange = onTimelineZoomChange,
                onSelectCompositionClip = onSelectCompositionClip,
                onSelectTextLayer = { layerId -> onSelectLayer(layerId, false) },
                onSelectEffectClip = onSelectEffectClip,
                onUpdateClipLive = onUpdateTimelineClipLive,
                onCommitClipChange = onCommitTimelineClipChange,
                onSplitAtPlayhead = onSplitAtPlayhead,
                onToggleKeyframe = onToggleKeyframe
            )
        }

        // Single-level CapCut-style bottom dock switching cleanly (no nested fold-outs)
        val bottomDockMode = when {
            uiState.selectedTool == StudioTool.EFFECT && uiState.activeEffectSubPanel == EffectSubPanel.OBJECT -> 14
            uiState.selectedTool == StudioTool.EFFECT && uiState.activeEffectSubPanel == EffectSubPanel.ADJUST -> 13
            uiState.selectedTool == StudioTool.EFFECT && uiState.activeEffectSubPanel == EffectSubPanel.COLOR -> 12
            uiState.selectedTool == StudioTool.EFFECT && uiState.activeEffectSubPanel == EffectSubPanel.CAMERA -> 11
            uiState.selectedTool == StudioTool.EFFECT && uiState.activeEffectSubPanel == EffectSubPanel.VIDEO -> 10
            uiState.selectedTool == StudioTool.EFFECT -> 9
            uiState.selectedTool == StudioTool.TEXT && uiState.activeTextSubPanel == TextSubPanel.FORMAT -> 8
            uiState.selectedTool == StudioTool.TEXT && uiState.activeTextSubPanel == TextSubPanel.LAYERS -> 7
            uiState.selectedTool == StudioTool.TEXT && uiState.activeTextSubPanel == TextSubPanel.TIMING -> 6
            uiState.selectedTool == StudioTool.TEXT && uiState.activeTextSubPanel == TextSubPanel.PRESET -> 5
            uiState.selectedTool == StudioTool.TEXT && uiState.activeTextSubPanel == TextSubPanel.STYLE -> 4
            uiState.selectedTool == StudioTool.TEXT && uiState.activeTextSubPanel == TextSubPanel.ANIMATION -> 3
            uiState.selectedTool == StudioTool.TEXT && uiState.activeTextSubPanel == TextSubPanel.FONT -> 2
            uiState.selectedTool == StudioTool.TEXT -> 1
            else -> 0
        }

        val activeLayer = uiState.snapshot.selectedLayer
        val activeEffectClip = uiState.snapshot.selectedEffectClip
        val defaultNewLayerText = stringResource(R.string.layer_default_new_text)

        AnimatedContent(
            targetState = bottomDockMode,
            transitionSpec = {
                fadeIn(animationSpec = tween(180)) togetherWith fadeOut(animationSpec = tween(140))
            },
            label = "studio_bottom_dock"
        ) { mode ->
            when (mode) {
                14 -> if (activeEffectClip != null) {
                    EffectObjectBottomPanel(
                        effectClip = activeEffectClip,
                        onSelectTarget = onUpdateEffectTarget,
                        onDone = onCloseEffectSubPanel
                    )
                } else {
                    EffectSubBottomBar(
                        hasSelectedEffect = false,
                        onBackClick = onCloseEffectFoldout,
                        onOpenVideoEffects = { onOpenEffectSubPanel(EffectSubPanel.VIDEO, false) },
                        onOpenCameraEffects = { onOpenEffectSubPanel(EffectSubPanel.CAMERA, false) },
                        onOpenColorEffects = { onOpenEffectSubPanel(EffectSubPanel.COLOR, false) },
                        onOpenAdjustPanel = { onOpenEffectSubPanel(EffectSubPanel.ADJUST, false) },
                        onOpenObjectPanel = { onOpenEffectSubPanel(EffectSubPanel.OBJECT, false) },
                        onDuplicateSelectedEffect = onDuplicateSelectedEffectClip,
                        onAddNewEffectLayer = { onOpenEffectSubPanel(EffectSubPanel.VIDEO, true) },
                        onDeleteSelectedEffect = onDeleteSelectedEffectClip
                    )
                }
                13 -> if (activeEffectClip != null) {
                    EffectAdjustBottomPanel(
                        effectClip = activeEffectClip,
                        currentTimeMs = uiState.currentTimeMs,
                        onUpdateAdjustments = onUpdateEffectAdjustments,
                        onToggleKeyframe = onToggleSelectedEffectKeyframe,
                        onDuplicateClip = onDuplicateSelectedEffectClip,
                        onOpenObjectPanel = { onOpenEffectSubPanel(EffectSubPanel.OBJECT, false) },
                        onDeleteClip = onDeleteSelectedEffectClip,
                        onDone = onCloseEffectSubPanel
                    )
                } else {
                    EffectSubBottomBar(
                        hasSelectedEffect = false,
                        onBackClick = onCloseEffectFoldout,
                        onOpenVideoEffects = { onOpenEffectSubPanel(EffectSubPanel.VIDEO, false) },
                        onOpenCameraEffects = { onOpenEffectSubPanel(EffectSubPanel.CAMERA, false) },
                        onOpenColorEffects = { onOpenEffectSubPanel(EffectSubPanel.COLOR, false) },
                        onOpenAdjustPanel = { onOpenEffectSubPanel(EffectSubPanel.ADJUST, false) },
                        onOpenObjectPanel = { onOpenEffectSubPanel(EffectSubPanel.OBJECT, false) },
                        onDuplicateSelectedEffect = onDuplicateSelectedEffectClip,
                        onAddNewEffectLayer = { onOpenEffectSubPanel(EffectSubPanel.VIDEO, true) },
                        onDeleteSelectedEffect = onDeleteSelectedEffectClip
                    )
                }
                12 -> EffectPickerBottomPanel(
                    category = EffectCategory.COLOR,
                    selectedEffectClip = activeEffectClip,
                    effectCount = uiState.snapshot.effectClips.size,
                    addNewMode = uiState.addNewEffectOnPick,
                    favoriteEffectIds = uiState.favoriteEffectIds,
                    onToggleFavoriteEffect = onToggleFavoriteEffect,
                    onToggleAddNewMode = onToggleAddNewEffectMode,
                    onSelectEffect = onSelectEffect,
                    onDone = onCloseEffectSubPanel
                )
                11 -> EffectPickerBottomPanel(
                    category = EffectCategory.CAMERA,
                    selectedEffectClip = activeEffectClip,
                    effectCount = uiState.snapshot.effectClips.size,
                    addNewMode = uiState.addNewEffectOnPick,
                    favoriteEffectIds = uiState.favoriteEffectIds,
                    onToggleFavoriteEffect = onToggleFavoriteEffect,
                    onToggleAddNewMode = onToggleAddNewEffectMode,
                    onSelectEffect = onSelectEffect,
                    onDone = onCloseEffectSubPanel
                )
                10 -> EffectPickerBottomPanel(
                    category = EffectCategory.VIDEO,
                    selectedEffectClip = activeEffectClip,
                    effectCount = uiState.snapshot.effectClips.size,
                    addNewMode = uiState.addNewEffectOnPick,
                    favoriteEffectIds = uiState.favoriteEffectIds,
                    onToggleFavoriteEffect = onToggleFavoriteEffect,
                    onToggleAddNewMode = onToggleAddNewEffectMode,
                    onSelectEffect = onSelectEffect,
                    onDone = onCloseEffectSubPanel
                )
                9 -> EffectSubBottomBar(
                    hasSelectedEffect = activeEffectClip != null,
                    onBackClick = onCloseEffectFoldout,
                    onOpenVideoEffects = { onOpenEffectSubPanel(EffectSubPanel.VIDEO, false) },
                    onOpenCameraEffects = { onOpenEffectSubPanel(EffectSubPanel.CAMERA, false) },
                    onOpenColorEffects = { onOpenEffectSubPanel(EffectSubPanel.COLOR, false) },
                    onOpenAdjustPanel = { onOpenEffectSubPanel(EffectSubPanel.ADJUST, false) },
                    onOpenObjectPanel = { onOpenEffectSubPanel(EffectSubPanel.OBJECT, false) },
                    onDuplicateSelectedEffect = onDuplicateSelectedEffectClip,
                    onAddNewEffectLayer = { onOpenEffectSubPanel(EffectSubPanel.VIDEO, true) },
                    onDeleteSelectedEffect = onDeleteSelectedEffectClip
                )
                8 -> FormatPickerBottomPanel(
                    styleConfig = activeLayer.styleConfig,
                    onUpdateStyle = onUpdateStyleConfig,
                    onDone = onCloseTextSubPanel
                )
                7 -> LayersPickerBottomPanel(
                    textLayers = uiState.snapshot.textLayers,
                    selectedLayerId = activeLayer.id,
                    onSelectLayer = { layerId -> onSelectLayer(layerId, true) },
                    onAddLayer = { onAddTextLayer(defaultNewLayerText) },
                    onDuplicateLayer = onDuplicateTextLayer,
                    onDeleteLayer = onDeleteTextLayer,
                    onMoveLayer = onMoveTextLayer,
                    onDone = onCloseTextSubPanel
                )
                6 -> TimingPickerBottomPanel(
                    selectedLayer = activeLayer,
                    allLayers = uiState.snapshot.textLayers,
                    currentTimeMs = uiState.currentTimeMs,
                    totalDurationMs = uiState.totalDurationMs,
                    onSeek = onSeekTo,
                    onUpdateTiming = onUpdateLayerTiming,
                    onUpdateSpeed = onUpdateLayerSpeed,
                    onToggleLoop = onToggleLayerLoop,
                    onDone = onCloseTextSubPanel
                )
                5 -> PresetPickerBottomPanel(
                    activePresetId = activeLayer.presetId,
                    onSelectPreset = onApplyTextPreset,
                    onDone = onCloseTextSubPanel
                )
                4 -> StylePickerBottomPanel(
                    styleConfig = activeLayer.styleConfig,
                    onUpdateStyle = onUpdateStyleConfig,
                    onDone = onCloseTextSubPanel
                )
                3 -> AnimationPickerBottomPanel(
                    activeSlot = uiState.activeAnimSlot,
                    inAnimation = activeLayer.inAnimation,
                    outAnimation = activeLayer.outAnimation,
                    loopAnimationEffect = activeLayer.loopAnimationEffect,
                    inDurationMs = activeLayer.inDurationMs,
                    outDurationMs = activeLayer.outDurationMs,
                    selectedFontStyle = activeLayer.fontStyle,
                    onSelectSlot = onSelectAnimSlot,
                    onSelectAnimation = onSelectTextAnimation,
                    onUpdateSlotDuration = onUpdateAnimSlotDuration,
                    onDone = onCloseTextSubPanel
                )
                2 -> FontPickerBottomPanel(
                    selectedFontStyle = activeLayer.fontStyle,
                    onSelectFontStyle = onSelectFontStyle,
                    onDone = onCloseTextSubPanel
                )
                1 -> TextSubBottomBar(
                    layersCount = uiState.snapshot.textLayers.size,
                    onBackClick = onCloseTextFoldout,
                    onEditTextClick = onOpenEditTextDialog,
                    onOpenFontPicker = onOpenFontPicker,
                    onOpenStylePicker = onOpenStylePicker,
                    onOpenFormatPicker = onOpenFormatPicker,
                    onOpenAnimationPicker = onOpenAnimationPicker,
                    onOpenPresetPicker = onOpenPresetPicker,
                    onOpenTimingPicker = onOpenTimingPicker,
                    onOpenLayersPicker = onOpenLayersPicker
                )
                else -> StudioBottomBar(
                    selectedTool = uiState.selectedTool,
                    onSelectTool = onSelectTool
                )
            }
        }
    }

    if (uiState.showEditTextDialog) {
        EditCanvasTextDialog(
            initialText = uiState.snapshot.selectedLayer.text,
            onConfirm = onUpdateOverlayText,
            onDismiss = onDismissEditTextDialog
        )
    }

    if (uiState.showRatioSheet) {
        AspectRatioPickerSheet(
            selectedRatio = uiState.snapshot.aspectRatio,
            onSelectRatio = onSelectRatio,
            onDismiss = onDismissRatioSheet
        )
    }

    if (uiState.showExportSheet) {
        ExportBottomSheet(
            aspectRatio = uiState.snapshot.aspectRatio,
            selectedResolution = uiState.selectedResolution,
            selectedFps = uiState.selectedFps,
            exportState = uiState.exportState,
            onSelectResolution = onSelectResolution,
            onSelectFps = onSelectFps,
            onConfirmExport = onConfirmExport,
            onDismiss = onDismissExportSheet
        )
    }
}

@Composable
private fun StudioTopHeader(
    aspectRatio: AspectRatioPreset,
    canUndo: Boolean,
    canRedo: Boolean,
    onBackClick: () -> Unit,
    onRatioClick: () -> Unit,
    onUndoClick: () -> Unit,
    onRedoClick: () -> Unit,
    onExportClick: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = StudioSurface,
        border = BorderStroke(1.dp, StudioBorder.copy(alpha = 0.65f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Left: Back to Dashboard Icon
            IconButton(
                onClick = onBackClick,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("back_to_dashboard_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = stringResource(R.string.cd_back_to_dashboard),
                    tint = TextPrimary
                )
            }

            // Right Studio Action Cluster: Ratio, Undo, Redo, Export
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                // Aspect Ratio Selector Button (icon + active ratio badge)
                Surface(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .height(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onRatioClick)
                        .testTag("aspect_ratio_button"),
                    shape = RoundedCornerShape(12.dp),
                    color = StudioSurfaceElevated,
                    border = BorderStroke(1.dp, StudioBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AspectRatio,
                            contentDescription = stringResource(R.string.cd_aspect_ratio),
                            tint = ElectricCyan,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = aspectRatio.shortLabel,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold
                            ),
                            color = TextPrimary
                        )
                    }
                }

                // Undo Icon Button
                IconButton(
                    onClick = onUndoClick,
                    enabled = canUndo,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("undo_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Undo,
                        contentDescription = stringResource(R.string.cd_undo),
                        tint = if (canUndo) TextPrimary else TextMuted.copy(alpha = 0.45f)
                    )
                }

                // Redo Icon Button
                IconButton(
                    onClick = onRedoClick,
                    enabled = canRedo,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("redo_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Redo,
                        contentDescription = stringResource(R.string.cd_redo),
                        tint = if (canRedo) TextPrimary else TextMuted.copy(alpha = 0.45f)
                    )
                }

                Spacer(modifier = Modifier.width(2.dp))

                // Export Icon Button
                Surface(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .height(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onExportClick)
                        .testTag("export_button"),
                    shape = RoundedCornerShape(12.dp),
                    color = ElectricCyan
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.FileUpload,
                            contentDescription = stringResource(R.string.cd_export),
                            tint = StudioObsidian,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = stringResource(R.string.action_export_confirm),
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.Bold
                            ),
                            color = StudioObsidian
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CenteredPreviewTransport(
    isPlaying: Boolean,
    currentTimeMs: Long,
    totalDurationMs: Long,
    onTogglePlayPause: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Surface(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .clickable(onClick = onTogglePlayPause)
                .testTag("play_pause_button"),
            shape = CircleShape,
            color = ElectricCyan,
            shadowElevation = 6.dp
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = if (isPlaying) {
                        Icons.Rounded.Pause
                    } else {
                        Icons.Rounded.PlayArrow
                    },
                    contentDescription = if (isPlaying) {
                        stringResource(R.string.cd_pause)
                    } else {
                        stringResource(R.string.cd_play)
                    },
                    tint = StudioObsidian,
                    modifier = Modifier.size(28.dp)
                )
            }
        }

        Text(
            text = buildAnnotatedString {
                withStyle(
                    SpanStyle(
                        color = ElectricCyan,
                        fontWeight = FontWeight.Bold
                    )
                ) {
                    append(formatDuration(currentTimeMs))
                }
                withStyle(SpanStyle(color = TextMuted)) {
                    append(" / ")
                }
                withStyle(SpanStyle(color = TextSecondary)) {
                    append(formatDuration(totalDurationMs))
                }
            },
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.testTag("duration_text")
        )
    }
}

@Composable
private fun StudioBottomBar(
    selectedTool: StudioTool?,
    onSelectTool: (StudioTool) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = StudioSurface,
        border = BorderStroke(1.dp, StudioBorder.copy(alpha = 0.65f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            StudioBottomBarItem(
                icon = Icons.Rounded.Add,
                label = stringResource(R.string.tool_add),
                selected = selectedTool == StudioTool.ADD,
                isPrimaryPlus = true,
                onClick = { onSelectTool(StudioTool.ADD) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("bottom_tool_add")
            )
            StudioBottomBarItem(
                icon = Icons.Rounded.Title,
                label = stringResource(R.string.tool_text),
                selected = selectedTool == StudioTool.TEXT,
                onClick = { onSelectTool(StudioTool.TEXT) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("bottom_tool_text")
            )
            StudioBottomBarItem(
                icon = Icons.Rounded.MusicNote,
                label = stringResource(R.string.tool_audio),
                selected = selectedTool == StudioTool.AUDIO,
                onClick = { onSelectTool(StudioTool.AUDIO) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("bottom_tool_audio")
            )
            StudioBottomBarItem(
                icon = Icons.Rounded.AutoAwesome,
                label = stringResource(R.string.tool_effect),
                selected = selectedTool == StudioTool.EFFECT,
                onClick = { onSelectTool(StudioTool.EFFECT) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("bottom_tool_effect")
            )
            StudioBottomBarItem(
                icon = Icons.Rounded.Layers,
                label = stringResource(R.string.tool_overlay),
                selected = selectedTool == StudioTool.OVERLAY,
                onClick = { onSelectTool(StudioTool.OVERLAY) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("bottom_tool_overlay")
            )
        }
    }
}

@Composable
private fun StudioBottomBarItem(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isPrimaryPlus: Boolean = false
) {
    val containerColor = when {
        selected -> StudioSurfaceHighlight
        else -> Color.Transparent
    }
    val contentTint = when {
        selected -> ElectricCyan
        isPrimaryPlus -> TextPrimary
        else -> TextSecondary
    }

    Column(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(14.dp))
            .background(containerColor)
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        if (isPrimaryPlus) {
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (selected) ElectricCyan else StudioSurfaceElevated),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = if (selected) StudioObsidian else ElectricCyan,
                    modifier = Modifier.size(18.dp)
                )
            }
        } else {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = contentTint,
                modifier = Modifier.size(24.dp)
            )
        }

        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 11.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
            ),
            color = if (selected) ElectricCyan else TextSecondary,
            maxLines = 1
        )
    }
}

private fun formatDuration(durationMs: Long): String {
    val totalSeconds = (durationMs / 1000L).coerceAtLeast(0L)
    val minutes = totalSeconds / 60L
    val seconds = totalSeconds % 60L
    return String.format(Locale.US, "%02d:%02d", minutes, seconds)
}
