package com.example

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.studio.AppScreen
import com.example.studio.StudioViewModel
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.StudioScreen
import com.example.ui.theme.FrocksmotionTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            FrocksmotionTheme {
                val context = LocalContext.current
                val prefs = remember(context) {
                    context.getSharedPreferences("frocksmotion_prefs", Context.MODE_PRIVATE)
                }
                val studioViewModel: StudioViewModel = viewModel()
                val uiState by studioViewModel.uiState.collectAsStateWithLifecycle()

                LaunchedEffect(Unit) {
                    val savedFavs = prefs.getStringSet("favorite_effects", emptySet())?.toSet().orEmpty()
                    if (savedFavs.isNotEmpty()) {
                        studioViewModel.setFavoriteEffects(savedFavs)
                    }
                }

                LaunchedEffect(uiState.favoriteEffectIds) {
                    prefs.edit().putStringSet("favorite_effects", uiState.favoriteEffectIds).apply()
                }

                AnimatedContent(
                    targetState = uiState.currentScreen,
                    modifier = Modifier.fillMaxSize(),
                    transitionSpec = {
                        fadeIn(animationSpec = tween(220)) togetherWith
                            fadeOut(animationSpec = tween(180))
                    },
                    label = "screen_transition"
                ) { screen ->
                    when (screen) {
                        AppScreen.DASHBOARD -> {
                            DashboardScreen(
                                onOpenStudio = studioViewModel::openStudio
                            )
                        }

                        AppScreen.STUDIO -> {
                            StudioScreen(
                                uiState = uiState,
                                onBackClick = studioViewModel::navigateBackToDashboard,
                                onOpenRatioSheet = studioViewModel::openRatioSheet,
                                onDismissRatioSheet = studioViewModel::dismissRatioSheet,
                                onSelectRatio = studioViewModel::selectAspectRatio,
                                onUndo = studioViewModel::undo,
                                onRedo = studioViewModel::redo,
                                onOpenExportSheet = studioViewModel::openExportSheet,
                                onDismissExportSheet = studioViewModel::dismissExportSheet,
                                onSelectResolution = studioViewModel::selectResolution,
                                onSelectFps = studioViewModel::selectFps,
                                onConfirmExport = studioViewModel::startExport,
                                onTogglePlayPause = studioViewModel::togglePlayPause,
                                onSeekTo = studioViewModel::seekTo,
                                onSelectTool = studioViewModel::selectTool,
                                onCloseTextFoldout = studioViewModel::closeTextFoldout,
                                onOpenEditTextDialog = studioViewModel::openEditTextDialog,
                                onDismissEditTextDialog = studioViewModel::dismissEditTextDialog,
                                onUpdateOverlayText = studioViewModel::updateOverlayText,
                                onOpenFontPicker = studioViewModel::openFontPicker,
                                onOpenStylePicker = studioViewModel::openStylePicker,
                                onOpenFormatPicker = studioViewModel::openFormatPicker,
                                onOpenAnimationPicker = studioViewModel::openAnimationPicker,
                                onSelectAnimSlot = studioViewModel::selectAnimSlot,
                                onUpdateAnimSlotDuration = studioViewModel::updateAnimSlotDuration,
                                onOpenPresetPicker = studioViewModel::openPresetPicker,
                                onOpenTimingPicker = studioViewModel::openTimingPicker,
                                onOpenLayersPicker = studioViewModel::openLayersPicker,
                                onCloseTextSubPanel = studioViewModel::closeTextSubPanel,
                                onSelectFontStyle = studioViewModel::selectFontStyle,
                                onSelectTextAnimation = studioViewModel::selectTextAnimation,
                                onUpdateStyleConfig = studioViewModel::updateStyleConfig,
                                onApplyTextPreset = studioViewModel::applyTextPreset,
                                onSelectLayer = studioViewModel::selectTextLayer,
                                onDoubleTapLayer = { layerId ->
                                    studioViewModel.selectTextLayer(layerId)
                                    studioViewModel.openEditTextDialog()
                                },
                                onLayerTransformLive = studioViewModel::updateLayerTransformLive,
                                onLayerTransformCommit = studioViewModel::commitLayerTransform,
                                onAddTextLayer = studioViewModel::addTextLayer,
                                onDuplicateTextLayer = studioViewModel::duplicateTextLayer,
                                onDeleteTextLayer = studioViewModel::deleteTextLayer,
                                onMoveTextLayer = studioViewModel::moveTextLayer,
                                onUpdateLayerTiming = studioViewModel::updateLayerTiming,
                                onUpdateLayerSpeed = studioViewModel::updateLayerAnimSpeed,
                                onToggleLayerLoop = studioViewModel::toggleLayerLoop,
                                onScrubTo = studioViewModel::scrubTo,
                                onTimelineZoomChange = studioViewModel::setTimelineZoom,
                                onSelectCompositionClip = studioViewModel::selectCompositionClip,
                                onUpdateTimelineClipLive = studioViewModel::updateTimelineClipLive,
                                onCommitTimelineClipChange = studioViewModel::commitTimelineClipChange,
                                onSplitAtPlayhead = studioViewModel::splitSelectedAtPlayhead,
                                onToggleKeyframe = studioViewModel::toggleKeyframeAtPlayhead,
                                onCloseEffectFoldout = studioViewModel::closeEffectFoldout,
                                onOpenEffectSubPanel = studioViewModel::openEffectSubPanel,
                                onToggleAddNewEffectMode = studioViewModel::toggleAddNewEffectMode,
                                onCloseEffectSubPanel = studioViewModel::closeEffectSubPanel,
                                onSelectEffect = { effect -> studioViewModel.applyOrAddEffect(effect) },
                                onSelectEffectClip = { clipId -> studioViewModel.selectEffectClip(clipId, false) },
                                onDuplicateSelectedEffectClip = studioViewModel::duplicateSelectedEffectClip,
                                onDeleteSelectedEffectClip = studioViewModel::deleteSelectedEffectClip,
                                onUpdateEffectAdjustments = studioViewModel::updateEffectAdjustments,
                                onUpdateEffectTarget = studioViewModel::updateEffectTarget,
                                onToggleFavoriteEffect = studioViewModel::toggleFavoriteEffect,
                                onToggleSelectedEffectKeyframe = studioViewModel::toggleSelectedEffectKeyframeAtPlayhead
                            )
                        }
                    }
                }
            }
        }
    }
}
