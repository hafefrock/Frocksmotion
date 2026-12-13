package com.example.studio

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.abs

class StudioViewModel : ViewModel() {

    private val history = mutableListOf(StudioSnapshot())
    private var historyIndex = 0
    private var nextLayerSeq = 2
    private var nextClipSeq = 2
    private var nextKeyframeSeq = 1
    private var nextEffectSeq = 1
    private var nextEffectKfSeq = 1

    private val _uiState = MutableStateFlow(StudioUiState())
    val uiState: StateFlow<StudioUiState> = _uiState.asStateFlow()

    private var playbackJob: Job? = null
    private var exportJob: Job? = null

    fun openStudio(initialRatio: AspectRatioPreset? = null) {
        if (initialRatio != null && initialRatio != history[historyIndex].aspectRatio) {
            pushSnapshot(history[historyIndex].copy(aspectRatio = initialRatio))
        }
        syncStateFromHistory()
        _uiState.update {
            it.copy(currentScreen = AppScreen.STUDIO)
        }
    }

    fun navigateBackToDashboard() {
        pausePlayback()
        _uiState.update {
            it.copy(
                currentScreen = AppScreen.DASHBOARD,
                showRatioSheet = false,
                showExportSheet = false
            )
        }
    }

    fun openRatioSheet() {
        _uiState.update { it.copy(showRatioSheet = true) }
    }

    fun dismissRatioSheet() {
        _uiState.update { it.copy(showRatioSheet = false) }
    }

    fun selectAspectRatio(ratio: AspectRatioPreset) {
        val current = history[historyIndex]
        if (current.aspectRatio != ratio) {
            pushSnapshot(current.copy(aspectRatio = ratio))
        }
        syncStateFromHistory()
        _uiState.update { it.copy(showRatioSheet = false) }
    }

    fun undo() {
        if (historyIndex > 0) {
            historyIndex--
            syncStateFromHistory()
        }
    }

    fun redo() {
        if (historyIndex < history.lastIndex) {
            historyIndex++
            syncStateFromHistory()
        }
    }

    fun togglePlayPause() {
        if (_uiState.value.isPlaying) {
            pausePlayback()
        } else {
            startPlayback()
        }
    }

    fun seekTo(timeMs: Long) {
        val clamped = timeMs.coerceIn(0L, _uiState.value.totalDurationMs)
        _uiState.update { it.copy(currentTimeMs = clamped) }
    }

    fun scrubTo(timeMs: Long) {
        if (_uiState.value.isPlaying) {
            pausePlayback()
        }
        seekTo(timeMs)
    }

    fun setTimelineZoom(zoom: Float) {
        _uiState.update { it.copy(timelineZoom = zoom.coerceIn(0.7f, 4.0f)) }
    }

    fun selectTool(tool: StudioTool) {
        _uiState.update { state ->
            val nextTool = if (state.selectedTool == tool) null else tool
            state.copy(
                selectedTool = nextTool,
                activeTextSubPanel = TextSubPanel.NONE,
                activeEffectSubPanel = EffectSubPanel.NONE,
                addNewEffectOnPick = false
            )
        }
    }

    fun closeTextFoldout() {
        _uiState.update {
            it.copy(
                selectedTool = null,
                activeTextSubPanel = TextSubPanel.NONE
            )
        }
    }

    fun closeEffectFoldout() {
        _uiState.update {
            it.copy(
                selectedTool = null,
                activeEffectSubPanel = EffectSubPanel.NONE,
                addNewEffectOnPick = false
            )
        }
    }

    fun openEffectSubPanel(panel: EffectSubPanel, addNewMode: Boolean = false) {
        _uiState.update {
            it.copy(
                activeEffectSubPanel = panel,
                addNewEffectOnPick = addNewMode
            )
        }
    }

    fun toggleAddNewEffectMode() {
        _uiState.update { it.copy(addNewEffectOnPick = !it.addNewEffectOnPick) }
    }

    fun closeEffectSubPanel() {
        _uiState.update {
            it.copy(
                activeEffectSubPanel = EffectSubPanel.NONE,
                addNewEffectOnPick = false
            )
        }
    }

    fun applyOrAddEffect(effect: StudioEffect, forceNewClip: Boolean = false) {
        val state = _uiState.value
        val current = history[historyIndex]
        val shouldCreateNew = forceNewClip || state.addNewEffectOnPick || current.selectedEffectClip == null
        val total = state.totalDurationMs

        val (updatedClips, targetId, targetStart, targetEnd) = if (shouldCreateNew) {
            val newId = "fx_${nextEffectSeq++}"
            val start = if (current.effectClips.isEmpty()) {
                0L
            } else {
                state.currentTimeMs.coerceIn(0L, (total - 800L).coerceAtLeast(0L))
            }
            val end = if (current.effectClips.isEmpty()) {
                total
            } else {
                (start + 4_000L).coerceAtMost(total)
            }
            val newClip = EffectClip(
                id = newId,
                effect = effect,
                startMs = start,
                endMs = end.coerceAtLeast(start + 400L)
            )
            Quadruple(current.effectClips + newClip, newId, newClip.startMs, newClip.endMs)
        } else {
            val existing = current.selectedEffectClip!!
            val updated = current.effectClips.map { clip ->
                if (clip.id == existing.id) clip.copy(effect = effect) else clip
            }
            Quadruple(updated, existing.id, existing.startMs, existing.endMs)
        }

        pushSnapshot(
            current.copy(
                effectClips = updatedClips,
                selectedEffectClipId = targetId,
                timelineSelectionType = TimelineSelectionType.EFFECT
            )
        )
        syncStateFromHistory()
        _uiState.update { it.copy(addNewEffectOnPick = false) }

        val t = _uiState.value.currentTimeMs
        if (t < targetStart || t > targetEnd) {
            seekTo(targetStart)
        }
        if (!_uiState.value.isPlaying) {
            startPlayback()
        }
    }

    fun selectEffectClip(clipId: String, ensureVisible: Boolean = false) {
        val current = _uiState.value.snapshot
        val target = current.effectClips.find { it.id == clipId } ?: return
        if (history[historyIndex].selectedEffectClipId != clipId ||
            history[historyIndex].timelineSelectionType != TimelineSelectionType.EFFECT
        ) {
            history[historyIndex] = history[historyIndex].copy(
                selectedEffectClipId = clipId,
                timelineSelectionType = TimelineSelectionType.EFFECT
            )
        }
        _uiState.update { state ->
            val t = state.currentTimeMs
            val nextTime = if (ensureVisible && (t < target.startMs || t > target.endMs)) {
                target.startMs
            } else {
                t
            }
            state.copy(
                snapshot = state.snapshot.copy(
                    selectedEffectClipId = clipId,
                    timelineSelectionType = TimelineSelectionType.EFFECT
                ),
                currentTimeMs = nextTime
            )
        }
    }

    fun setFavoriteEffects(ids: Set<String>) {
        _uiState.update { it.copy(favoriteEffectIds = ids) }
    }

    fun toggleFavoriteEffect(effectId: String) {
        _uiState.update { state ->
            val updated = if (effectId in state.favoriteEffectIds) {
                state.favoriteEffectIds - effectId
            } else {
                state.favoriteEffectIds + effectId
            }
            state.copy(favoriteEffectIds = updated)
        }
    }

    fun duplicateSelectedEffectClip() {
        val state = _uiState.value
        val current = history[historyIndex]
        val source = current.selectedEffectClip ?: return
        val total = state.totalDurationMs
        val dur = (source.endMs - source.startMs).coerceAtLeast(400L)

        val newStart = when {
            source.endMs + 400L <= total -> source.endMs
            abs(state.currentTimeMs - source.startMs) > 200L && state.currentTimeMs + 400L <= total ->
                state.currentTimeMs
            else -> source.startMs
        }.coerceIn(0L, (total - 400L).coerceAtLeast(0L))
        val newEnd = (newStart + dur).coerceAtMost(total).coerceAtLeast(newStart + 400L)
        val delta = newStart - source.startMs
        val shiftedKeyframes = source.keyframes.map { kf ->
            kf.copy(
                id = "fxkf_${nextEffectKfSeq++}",
                timeMs = (kf.timeMs + delta).coerceIn(newStart, newEnd)
            )
        }

        val newId = "fx_${nextEffectSeq++}"
        val duplicate = source.copy(
            id = newId,
            startMs = newStart,
            endMs = newEnd,
            keyframes = shiftedKeyframes
        )

        pushSnapshot(
            current.copy(
                effectClips = current.effectClips + duplicate,
                selectedEffectClipId = newId,
                timelineSelectionType = TimelineSelectionType.EFFECT
            )
        )
        syncStateFromHistory()
        val t = _uiState.value.currentTimeMs
        if (t < newStart || t > newEnd) {
            seekTo(newStart)
        }
    }

    fun updateEffectTarget(target: EffectTarget) {
        val current = history[historyIndex]
        val targetId = current.selectedEffectClip?.id ?: return
        val updated = current.effectClips.map { clip ->
            if (clip.id == targetId && clip.target != target) {
                clip.copy(target = target)
            } else clip
        }
        val nextSnapshot = current.copy(effectClips = updated)
        if (nextSnapshot != current) {
            pushSnapshot(nextSnapshot)
        }
        syncStateFromHistory()
    }

    fun deleteSelectedEffectClip() {
        val current = history[historyIndex]
        val target = current.selectedEffectClip ?: return
        val remaining = current.effectClips.filterNot { it.id == target.id }
        val nextSelectedId = remaining.lastOrNull()?.id
        val nextType = if (remaining.isEmpty()) {
            TimelineSelectionType.TEXT
        } else {
            TimelineSelectionType.EFFECT
        }
        pushSnapshot(
            current.copy(
                effectClips = remaining,
                selectedEffectClipId = nextSelectedId,
                timelineSelectionType = nextType
            )
        )
        syncStateFromHistory()
        if (remaining.isEmpty() &&
            (_uiState.value.activeEffectSubPanel == EffectSubPanel.ADJUST ||
                _uiState.value.activeEffectSubPanel == EffectSubPanel.OBJECT)
        ) {
            closeEffectSubPanel()
        }
    }

    fun updateEffectAdjustments(
        intensity: Float,
        speed: Float,
        fadeInMs: Long,
        fadeOutMs: Long,
        commitHistory: Boolean
    ) {
        val clampedIntensity = intensity.coerceIn(0f, 1f)
        val clampedSpeed = speed.coerceIn(0.5f, 2.5f)
        val clampedFadeIn = fadeInMs.coerceIn(0L, 2500L)
        val clampedFadeOut = fadeOutMs.coerceIn(0L, 2500L)
        val currentT = _uiState.value.currentTimeMs

        fun applyClipAdjust(clip: EffectClip): EffectClip {
            return if (clip.keyframes.isEmpty()) {
                clip.copy(
                    intensity = clampedIntensity,
                    speed = clampedSpeed,
                    fadeInMs = clampedFadeIn,
                    fadeOutMs = clampedFadeOut
                )
            } else {
                val tClamped = currentT.coerceIn(clip.startMs, clip.endMs)
                val existingIdx = clip.keyframes.indexOfFirst { abs(it.timeMs - tClamped) <= 160L }
                val updatedKfs = if (existingIdx >= 0) {
                    clip.keyframes.mapIndexed { idx, kf ->
                        if (idx == existingIdx) kf.copy(intensity = clampedIntensity) else kf
                    }
                } else {
                    (clip.keyframes + EffectKeyframe(
                        id = "fxkf_${nextEffectKfSeq++}",
                        timeMs = tClamped,
                        intensity = clampedIntensity
                    )).sortedBy { it.timeMs }
                }
                clip.copy(
                    intensity = clampedIntensity,
                    speed = clampedSpeed,
                    fadeInMs = clampedFadeIn,
                    fadeOutMs = clampedFadeOut,
                    keyframes = updatedKfs
                )
            }
        }

        if (commitHistory) {
            val current = history[historyIndex]
            val targetId = current.selectedEffectClip?.id ?: return
            val updated = current.effectClips.map { clip ->
                if (clip.id == targetId) applyClipAdjust(clip) else clip
            }
            val nextSnapshot = current.copy(effectClips = updated)
            if (nextSnapshot != current) {
                pushSnapshot(nextSnapshot)
            }
            syncStateFromHistory()
        } else {
            _uiState.update { state ->
                val targetId = state.snapshot.selectedEffectClip?.id ?: return@update state
                val updated = state.snapshot.effectClips.map { clip ->
                    if (clip.id == targetId) applyClipAdjust(clip) else clip
                }
                state.copy(snapshot = state.snapshot.copy(effectClips = updated))
            }
        }
    }

    fun openFontPicker() {
        _uiState.update { it.copy(activeTextSubPanel = TextSubPanel.FONT) }
    }

    fun openStylePicker() {
        _uiState.update { it.copy(activeTextSubPanel = TextSubPanel.STYLE) }
    }

    fun openFormatPicker() {
        _uiState.update { it.copy(activeTextSubPanel = TextSubPanel.FORMAT) }
    }

    fun openAnimationPicker() {
        _uiState.update { it.copy(activeTextSubPanel = TextSubPanel.ANIMATION) }
    }

    fun selectAnimSlot(slot: AnimSlotMode) {
        _uiState.update { it.copy(activeAnimSlot = slot) }
    }

    fun openPresetPicker() {
        _uiState.update { it.copy(activeTextSubPanel = TextSubPanel.PRESET) }
    }

    fun openTimingPicker() {
        _uiState.update { it.copy(activeTextSubPanel = TextSubPanel.TIMING) }
    }

    fun openLayersPicker() {
        _uiState.update { it.copy(activeTextSubPanel = TextSubPanel.LAYERS) }
    }

    fun closeTextSubPanel() {
        _uiState.update { it.copy(activeTextSubPanel = TextSubPanel.NONE) }
    }

    fun openEditTextDialog() {
        _uiState.update { it.copy(showEditTextDialog = true) }
    }

    fun dismissEditTextDialog() {
        _uiState.update { it.copy(showEditTextDialog = false) }
    }

    fun updateOverlayText(newText: String) {
        val cleaned = newText.trim()
        if (cleaned.isNotEmpty()) {
            mutateSelectedLayer(commitHistory = true) { layer ->
                if (layer.text != cleaned) layer.copy(text = cleaned) else layer
            }
        }
        _uiState.update { it.copy(showEditTextDialog = false) }
    }

    fun selectFontStyle(fontStyle: StudioFontStyle) {
        mutateSelectedLayer(commitHistory = true) { layer ->
            layer.copy(fontStyle = fontStyle, presetId = null)
        }
    }

    fun selectTextAnimation(animation: StudioTextAnimation) {
        val slot = _uiState.value.activeAnimSlot
        mutateSelectedLayer(commitHistory = true) { layer ->
            when (slot) {
                AnimSlotMode.IN -> layer.copy(inAnimation = animation, presetId = null)
                AnimSlotMode.OUT -> layer.copy(outAnimation = animation, presetId = null)
                AnimSlotMode.LOOP -> layer.copy(loopAnimationEffect = animation, presetId = null)
            }
        }
        if (animation.id != "none") {
            val layer = _uiState.value.snapshot.selectedLayer
            val previewStart = when (slot) {
                AnimSlotMode.IN -> layer.startMs
                AnimSlotMode.OUT -> (layer.endMs - layer.outDurationMs - 250L).coerceAtLeast(layer.startMs)
                AnimSlotMode.LOOP -> (layer.startMs + layer.inDurationMs).coerceAtMost(layer.endMs)
            }
            seekTo(previewStart)
            startPlayback()
        }
    }

    fun updateAnimSlotDuration(durationMs: Long, commitHistory: Boolean) {
        val clamped = durationMs.coerceIn(300L, 2500L)
        val slot = _uiState.value.activeAnimSlot
        mutateSelectedLayer(commitHistory = commitHistory) { layer ->
            when (slot) {
                AnimSlotMode.IN -> layer.copy(inDurationMs = clamped)
                AnimSlotMode.OUT -> layer.copy(outDurationMs = clamped)
                AnimSlotMode.LOOP -> layer
            }
        }
    }

    fun updateStyleConfig(styleConfig: TextStyleConfig, commitHistory: Boolean) {
        mutateSelectedLayer(commitHistory = commitHistory) { layer ->
            layer.copy(styleConfig = styleConfig, presetId = null)
        }
    }

    fun applyTextPreset(preset: StudioTextPreset) {
        val resolvedFont = TextPresetCatalog.resolveFont(preset)
        val resolvedAnim = TextPresetCatalog.resolveAnimation(preset)
        val isLoopPreset = preset.animationId in setOf(
            "char_wave", "neon_flicker", "cyber_glitch", "seismic_quake", "float_levitate", "heartbeat"
        )
        mutateSelectedLayer(commitHistory = true) { layer ->
            layer.copy(
                fontStyle = resolvedFont,
                inAnimation = if (isLoopPreset) StudioAnimationCatalog.defaultAnimation else resolvedAnim,
                loopAnimationEffect = if (isLoopPreset) resolvedAnim else StudioAnimationCatalog.defaultAnimation,
                outAnimation = StudioAnimationCatalog.defaultAnimation,
                styleConfig = preset.styleConfig,
                presetId = preset.id
            )
        }
        if (resolvedAnim.id != "none") {
            val layerStart = _uiState.value.snapshot.selectedLayer.startMs
            seekTo(layerStart)
            startPlayback()
        }
    }

    fun updateLayerTransformLive(
        layerId: String,
        offsetXNorm: Float,
        offsetYNorm: Float,
        scale: Float,
        rotationDeg: Float
    ) {
        val clampedX = offsetXNorm.coerceIn(-0.48f, 0.48f)
        val clampedY = offsetYNorm.coerceIn(-0.48f, 0.48f)
        val clampedScale = scale.coerceIn(0.45f, 3.0f)
        val currentT = _uiState.value.currentTimeMs

        _uiState.update { state ->
            val updatedLayers = state.snapshot.textLayers.map { layer ->
                if (layer.id == layerId) {
                    if (layer.keyframes.isEmpty()) {
                        layer.copy(
                            offsetXNorm = clampedX,
                            offsetYNorm = clampedY,
                            scale = clampedScale,
                            rotationDeg = rotationDeg
                        )
                    } else {
                        val tClamped = currentT.coerceIn(layer.startMs, layer.endMs)
                        val existingIdx = layer.keyframes.indexOfFirst { abs(it.timeMs - tClamped) <= 160L }
                        val updatedKeyframes = if (existingIdx >= 0) {
                            layer.keyframes.mapIndexed { idx, kf ->
                                if (idx == existingIdx) {
                                    kf.copy(
                                        offsetXNorm = clampedX,
                                        offsetYNorm = clampedY,
                                        scale = clampedScale,
                                        rotationDeg = rotationDeg
                                    )
                                } else kf
                            }
                        } else {
                            (layer.keyframes + TextKeyframe(
                                id = "kf_${nextKeyframeSeq++}",
                                timeMs = tClamped,
                                offsetXNorm = clampedX,
                                offsetYNorm = clampedY,
                                scale = clampedScale,
                                rotationDeg = rotationDeg
                            )).sortedBy { it.timeMs }
                        }
                        layer.copy(keyframes = updatedKeyframes)
                    }
                } else {
                    layer
                }
            }
            state.copy(
                snapshot = state.snapshot.copy(
                    textLayers = updatedLayers,
                    selectedLayerId = layerId,
                    timelineSelectionType = TimelineSelectionType.TEXT
                )
            )
        }
    }

    fun commitLayerTransform(layerId: String) {
        val liveLayer = _uiState.value.snapshot.textLayers.find { it.id == layerId } ?: return
        val current = history[historyIndex]
        val committedLayer = current.textLayers.find { it.id == layerId }
        if (committedLayer != liveLayer) {
            val updatedLayers = current.textLayers.map {
                if (it.id == layerId) liveLayer else it
            }
            pushSnapshot(
                current.copy(
                    textLayers = updatedLayers,
                    selectedLayerId = layerId,
                    timelineSelectionType = TimelineSelectionType.TEXT
                )
            )
        }
        syncStateFromHistory()
    }

    fun selectTextLayer(layerId: String, ensureVisible: Boolean = true) {
        val current = _uiState.value.snapshot
        val target = current.textLayers.find { it.id == layerId } ?: return
        if (history[historyIndex].selectedLayerId != layerId ||
            history[historyIndex].timelineSelectionType != TimelineSelectionType.TEXT
        ) {
            history[historyIndex] = history[historyIndex].copy(
                selectedLayerId = layerId,
                timelineSelectionType = TimelineSelectionType.TEXT
            )
        }
        _uiState.update { state ->
            val t = state.currentTimeMs
            val nextTime = if (ensureVisible && (t < target.startMs || t > target.endMs)) {
                target.startMs
            } else {
                t
            }
            state.copy(
                snapshot = state.snapshot.copy(
                    selectedLayerId = layerId,
                    timelineSelectionType = TimelineSelectionType.TEXT
                ),
                currentTimeMs = nextTime
            )
        }
    }

    fun selectCompositionClip(clipId: String) {
        val current = _uiState.value.snapshot
        if (current.compositionClips.none { it.id == clipId }) return
        history[historyIndex] = history[historyIndex].copy(
            selectedCompositionClipId = clipId,
            timelineSelectionType = TimelineSelectionType.COMPOSITION
        )
        _uiState.update { state ->
            state.copy(
                snapshot = state.snapshot.copy(
                    selectedCompositionClipId = clipId,
                    timelineSelectionType = TimelineSelectionType.COMPOSITION
                )
            )
        }
    }

    fun updateTimelineClipLive(
        type: TimelineSelectionType,
        id: String,
        startMs: Long,
        endMs: Long
    ) {
        val total = _uiState.value.totalDurationMs
        val safeStart = startMs.coerceIn(0L, total - 400L)
        val safeEnd = endMs.coerceIn(safeStart + 400L, total)

        _uiState.update { state ->
            val nextSnapshot = when (type) {
                TimelineSelectionType.TEXT -> {
                    val updated = state.snapshot.textLayers.map { layer ->
                        if (layer.id == id) {
                            val clampedKfs = layer.keyframes.map { kf ->
                                kf.copy(timeMs = kf.timeMs.coerceIn(safeStart, safeEnd))
                            }
                            layer.copy(startMs = safeStart, endMs = safeEnd, keyframes = clampedKfs)
                        } else layer
                    }
                    state.snapshot.copy(
                        textLayers = updated,
                        selectedLayerId = id,
                        timelineSelectionType = TimelineSelectionType.TEXT
                    )
                }
                TimelineSelectionType.COMPOSITION -> {
                    val updated = state.snapshot.compositionClips.map { clip ->
                        if (clip.id == id) {
                            clip.copy(startMs = safeStart, endMs = safeEnd)
                        } else clip
                    }
                    state.snapshot.copy(
                        compositionClips = updated,
                        selectedCompositionClipId = id,
                        timelineSelectionType = TimelineSelectionType.COMPOSITION
                    )
                }
                TimelineSelectionType.EFFECT -> {
                    val updated = state.snapshot.effectClips.map { clip ->
                        if (clip.id == id) {
                            val clampedKfs = clip.keyframes.map { kf ->
                                kf.copy(timeMs = kf.timeMs.coerceIn(safeStart, safeEnd))
                            }
                            clip.copy(startMs = safeStart, endMs = safeEnd, keyframes = clampedKfs)
                        } else clip
                    }
                    state.snapshot.copy(
                        effectClips = updated,
                        selectedEffectClipId = id,
                        timelineSelectionType = TimelineSelectionType.EFFECT
                    )
                }
            }
            state.copy(snapshot = nextSnapshot)
        }
    }

    fun commitTimelineClipChange() {
        val live = _uiState.value.snapshot
        val committed = history[historyIndex]
        if (live != committed) {
            pushSnapshot(live)
        }
        syncStateFromHistory()
    }

    fun splitSelectedAtPlayhead() {
        val state = _uiState.value
        val splitT = state.currentTimeMs
        val current = history[historyIndex]

        when (current.timelineSelectionType) {
            TimelineSelectionType.TEXT -> {
                val target = current.selectedLayer
                if (splitT <= target.startMs + 250L || splitT >= target.endMs - 250L) return
                val newId = "layer_${nextLayerSeq++}"
                val leftKfs = target.keyframes.filter { it.timeMs <= splitT }
                val rightKfs = target.keyframes.filter { it.timeMs >= splitT }
                val left = target.copy(endMs = splitT, keyframes = leftKfs)
                val right = target.copy(id = newId, startMs = splitT, keyframes = rightKfs)
                val idx = current.textLayers.indexOfFirst { it.id == target.id }
                if (idx == -1) return
                val updated = current.textLayers.toMutableList().apply {
                    removeAt(idx)
                    add(idx, right)
                    add(idx, left)
                }
                pushSnapshot(
                    current.copy(
                        textLayers = updated,
                        selectedLayerId = newId,
                        timelineSelectionType = TimelineSelectionType.TEXT
                    )
                )
                syncStateFromHistory()
            }

            TimelineSelectionType.COMPOSITION -> {
                val target = current.selectedCompositionClip
                if (splitT <= target.startMs + 250L || splitT >= target.endMs - 250L) return
                val newId = "comp_${nextClipSeq++}"
                val palette = listOf(0xFF5B6CFFL, 0xFF00E5FFL, 0xFFFF4D6DL, 0xFF39FF88L)
                val nextColor = palette[current.compositionClips.size % palette.size]
                val left = target.copy(endMs = splitT)
                val right = target.copy(
                    id = newId,
                    label = "Klip ${current.compositionClips.size + 1}",
                    startMs = splitT,
                    accentArgb = nextColor
                )
                val idx = current.compositionClips.indexOfFirst { it.id == target.id }
                if (idx == -1) return
                val updated = current.compositionClips.toMutableList().apply {
                    removeAt(idx)
                    add(idx, right)
                    add(idx, left)
                }
                pushSnapshot(
                    current.copy(
                        compositionClips = updated,
                        selectedCompositionClipId = newId,
                        timelineSelectionType = TimelineSelectionType.COMPOSITION
                    )
                )
                syncStateFromHistory()
            }

            TimelineSelectionType.EFFECT -> {
                val target = current.selectedEffectClip ?: return
                if (splitT <= target.startMs + 250L || splitT >= target.endMs - 250L) return
                val newId = "fx_${nextEffectSeq++}"
                val leftKfs = target.keyframes.filter { it.timeMs <= splitT }
                val rightKfs = target.keyframes.filter { it.timeMs >= splitT }
                val left = target.copy(endMs = splitT, keyframes = leftKfs)
                val right = target.copy(id = newId, startMs = splitT, keyframes = rightKfs)
                val idx = current.effectClips.indexOfFirst { it.id == target.id }
                if (idx == -1) return
                val updated = current.effectClips.toMutableList().apply {
                    removeAt(idx)
                    add(idx, right)
                    add(idx, left)
                }
                pushSnapshot(
                    current.copy(
                        effectClips = updated,
                        selectedEffectClipId = newId,
                        timelineSelectionType = TimelineSelectionType.EFFECT
                    )
                )
                syncStateFromHistory()
            }
        }
    }

    fun toggleKeyframeAtPlayhead() {
        val current = history[historyIndex]
        when (current.timelineSelectionType) {
            TimelineSelectionType.TEXT -> {
                val layer = current.selectedLayer
                val t = _uiState.value.currentTimeMs
                if (t < layer.startMs || t > layer.endMs) return

                val existing = layer.keyframes.find { abs(it.timeMs - t) <= 160L }
                val updatedKfs = if (existing != null) {
                    layer.keyframes.filterNot { it.id == existing.id }
                } else {
                    val resolved = layer.resolveTransformAt(t)
                    (layer.keyframes + TextKeyframe(
                        id = "kf_${nextKeyframeSeq++}",
                        timeMs = t,
                        offsetXNorm = resolved.offsetXNorm,
                        offsetYNorm = resolved.offsetYNorm,
                        scale = resolved.scale,
                        rotationDeg = resolved.rotationDeg
                    )).sortedBy { it.timeMs }
                }
                val updatedLayers = current.textLayers.map {
                    if (it.id == layer.id) it.copy(keyframes = updatedKfs) else it
                }
                pushSnapshot(
                    current.copy(
                        textLayers = updatedLayers,
                        timelineSelectionType = TimelineSelectionType.TEXT
                    )
                )
                syncStateFromHistory()
            }

            TimelineSelectionType.EFFECT -> toggleSelectedEffectKeyframeAtPlayhead()

            TimelineSelectionType.COMPOSITION -> Unit
        }
    }

    fun toggleSelectedEffectKeyframeAtPlayhead() {
        val current = history[historyIndex]
        val clip = current.selectedEffectClip ?: return
        val t = _uiState.value.currentTimeMs.coerceIn(clip.startMs, clip.endMs)
        val existing = clip.keyframes.find { abs(it.timeMs - t) <= 160L }
        val updatedKfs = if (existing != null) {
            clip.keyframes.filterNot { it.id == existing.id }
        } else {
            val resolvedIntensity = clip.resolveBaseIntensityAt(t)
            (clip.keyframes + EffectKeyframe(
                id = "fxkf_${nextEffectKfSeq++}",
                timeMs = t,
                intensity = resolvedIntensity
            )).sortedBy { it.timeMs }
        }
        val updatedClips = current.effectClips.map {
            if (it.id == clip.id) it.copy(keyframes = updatedKfs) else it
        }
        pushSnapshot(
            current.copy(
                effectClips = updatedClips,
                timelineSelectionType = TimelineSelectionType.EFFECT
            )
        )
        syncStateFromHistory()
    }

    fun addTextLayer(defaultText: String) {
        val current = history[historyIndex]
        val newId = "layer_${nextLayerSeq++}"
        val slot = (current.textLayers.size % 4)
        val yOffset = when (slot) {
            1 -> -0.22f
            2 -> 0.22f
            3 -> -0.10f
            else -> 0.10f
        }
        val newLayer = TextLayer(
            id = newId,
            text = defaultText,
            offsetYNorm = yOffset,
            startMs = 0L,
            endMs = _uiState.value.totalDurationMs
        )
        pushSnapshot(
            current.copy(
                textLayers = current.textLayers + newLayer,
                selectedLayerId = newId,
                timelineSelectionType = TimelineSelectionType.TEXT
            )
        )
        syncStateFromHistory()
    }

    fun duplicateTextLayer(layerId: String) {
        val current = history[historyIndex]
        val source = current.textLayers.find { it.id == layerId } ?: return
        val newId = "layer_${nextLayerSeq++}"
        val copyLayer = source.copy(
            id = newId,
            offsetXNorm = (source.offsetXNorm + 0.05f).coerceIn(-0.42f, 0.42f),
            offsetYNorm = (source.offsetYNorm + 0.12f).coerceIn(-0.42f, 0.42f)
        )
        pushSnapshot(
            current.copy(
                textLayers = current.textLayers + copyLayer,
                selectedLayerId = newId,
                timelineSelectionType = TimelineSelectionType.TEXT
            )
        )
        syncStateFromHistory()
    }

    fun deleteTextLayer(layerId: String) {
        val current = history[historyIndex]
        if (current.textLayers.size <= 1) return
        val remaining = current.textLayers.filterNot { it.id == layerId }
        val nextSelected = if (current.selectedLayerId == layerId) {
            remaining.last().id
        } else {
            current.selectedLayerId
        }
        pushSnapshot(
            current.copy(
                textLayers = remaining,
                selectedLayerId = nextSelected,
                timelineSelectionType = TimelineSelectionType.TEXT
            )
        )
        syncStateFromHistory()
    }

    fun moveTextLayer(layerId: String, moveForward: Boolean) {
        val current = history[historyIndex]
        val list = current.textLayers.toMutableList()
        val idx = list.indexOfFirst { it.id == layerId }
        if (idx == -1) return
        val targetIdx = if (moveForward) idx + 1 else idx - 1
        if (targetIdx !in list.indices) return
        val item = list.removeAt(idx)
        list.add(targetIdx, item)
        pushSnapshot(current.copy(textLayers = list))
        syncStateFromHistory()
    }

    fun updateLayerTiming(startMs: Long, endMs: Long, commitHistory: Boolean) {
        val total = _uiState.value.totalDurationMs
        val safeStart = startMs.coerceIn(0L, total - 500L)
        val safeEnd = endMs.coerceIn(safeStart + 500L, total)
        mutateSelectedLayer(commitHistory = commitHistory) { layer ->
            val clampedKfs = layer.keyframes.map { kf ->
                kf.copy(timeMs = kf.timeMs.coerceIn(safeStart, safeEnd))
            }
            layer.copy(startMs = safeStart, endMs = safeEnd, keyframes = clampedKfs)
        }
        val currentT = _uiState.value.currentTimeMs
        if (currentT < safeStart || currentT > safeEnd) {
            seekTo(safeStart)
        }
    }

    fun updateLayerAnimSpeed(speed: Float) {
        mutateSelectedLayer(commitHistory = true) { layer ->
            layer.copy(animSpeed = speed.coerceIn(0.5f, 2.5f))
        }
    }

    fun toggleLayerLoop() {
        mutateSelectedLayer(commitHistory = true) { layer ->
            layer.copy(loopAnimation = !layer.loopAnimation)
        }
    }

    fun openExportSheet() {
        pausePlayback()
        _uiState.update {
            it.copy(
                showExportSheet = true,
                exportState = ExportState.Idle
            )
        }
    }

    fun dismissExportSheet() {
        exportJob?.cancel()
        _uiState.update {
            it.copy(
                showExportSheet = false,
                exportState = ExportState.Idle
            )
        }
    }

    fun selectResolution(resolution: ExportResolution) {
        if (_uiState.value.exportState is ExportState.Rendering) return
        _uiState.update { it.copy(selectedResolution = resolution) }
    }

    fun selectFps(fps: ExportFps) {
        if (_uiState.value.exportState is ExportState.Rendering) return
        _uiState.update { it.copy(selectedFps = fps) }
    }

    fun startExport() {
        if (_uiState.value.exportState is ExportState.Rendering) return
        exportJob?.cancel()
        val state = _uiState.value
        val durationSeconds = (state.totalDurationMs / 1000).toInt().coerceAtLeast(1)
        val totalFrames = durationSeconds * state.selectedFps.fps
        val resolution = state.selectedResolution
        val fps = state.selectedFps
        val ratio = state.snapshot.aspectRatio

        exportJob = viewModelScope.launch {
            val steps = 30
            for (step in 1..steps) {
                val frame = (totalFrames * step) / steps
                _uiState.update {
                    it.copy(exportState = ExportState.Rendering(frame, totalFrames))
                }
                delay(45L)
            }
            _uiState.update {
                it.copy(
                    exportState = ExportState.Completed(
                        resolution = resolution,
                        fps = fps,
                        aspectRatio = ratio
                    )
                )
            }
        }
    }

    private fun mutateSelectedLayer(
        commitHistory: Boolean,
        transform: (TextLayer) -> TextLayer
    ) {
        if (commitHistory) {
            val current = history[historyIndex]
            val targetId = current.selectedLayer.id
            val updatedLayers = current.textLayers.map { layer ->
                if (layer.id == targetId) transform(layer) else layer
            }
            val nextSnapshot = current.copy(textLayers = updatedLayers)
            if (nextSnapshot != current) {
                pushSnapshot(nextSnapshot)
            }
            syncStateFromHistory()
        } else {
            _uiState.update { state ->
                val targetId = state.snapshot.selectedLayer.id
                val updatedLayers = state.snapshot.textLayers.map { layer ->
                    if (layer.id == targetId) transform(layer) else layer
                }
                state.copy(snapshot = state.snapshot.copy(textLayers = updatedLayers))
            }
        }
    }

    private fun syncStateFromHistory() {
        _uiState.update {
            it.copy(
                snapshot = history[historyIndex],
                canUndo = historyIndex > 0,
                canRedo = historyIndex < history.lastIndex
            )
        }
    }

    private fun startPlayback() {
        playbackJob?.cancel()
        if (_uiState.value.currentTimeMs >= _uiState.value.totalDurationMs) {
            _uiState.update { it.copy(currentTimeMs = 0L) }
        }
        _uiState.update { it.copy(isPlaying = true) }
        playbackJob = viewModelScope.launch {
            var lastTick = System.currentTimeMillis()
            while (isActive && _uiState.value.isPlaying) {
                delay(16L)
                val now = System.currentTimeMillis()
                val delta = (now - lastTick).coerceAtLeast(0L)
                lastTick = now
                val current = _uiState.value
                val nextTime = current.currentTimeMs + delta
                if (nextTime >= current.totalDurationMs) {
                    _uiState.update { it.copy(currentTimeMs = 0L) }
                } else {
                    _uiState.update { it.copy(currentTimeMs = nextTime) }
                }
            }
        }
    }

    private fun pausePlayback() {
        playbackJob?.cancel()
        _uiState.update { it.copy(isPlaying = false) }
    }

    private fun pushSnapshot(newSnapshot: StudioSnapshot) {
        if (historyIndex < history.lastIndex) {
            history.subList(historyIndex + 1, history.size).clear()
        }
        history.add(newSnapshot)
        historyIndex = history.lastIndex
    }

    override fun onCleared() {
        super.onCleared()
        playbackJob?.cancel()
        exportJob?.cancel()
    }

    private data class Quadruple<A, B, C, D>(
        val first: A,
        val second: B,
        val third: C,
        val fourth: D
    )
}
