package com.example.studio

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.studio.data.DraftProjectRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.abs

class StudioViewModel(
    private val draftRepository: DraftProjectRepository? = null
) : ViewModel() {

    private val history = mutableListOf(StudioSnapshot())
    private var historyIndex = 0
    private var nextLayerSeq = 2
    private var nextClipSeq = 2
    private var nextKeyframeSeq = 1
    private var nextEffectSeq = 1
    private var nextEffectKfSeq = 1
    private var nextOverlaySeq = 1
    private var nextOverlayKfSeq = 1
    private var nextAudioSeq = 1

    private val _uiState = MutableStateFlow(StudioUiState())
    val uiState: StateFlow<StudioUiState> = _uiState.asStateFlow()

    private var playbackJob: Job? = null
    private var exportJob: Job? = null
    private var autoSaveJob: Job? = null

    private val bridgeController = object : StudioBridgeController {
        override fun readState(): LiveStudioProjectState {
            val state = _uiState.value
            val snap = history[historyIndex]
            return LiveStudioProjectState(
                projectId = state.currentProjectId,
                title = state.currentProjectTitle,
                screen = state.currentScreen,
                currentTimeMs = state.currentTimeMs,
                totalDurationMs = computeTotalDurationMs(snap),
                snapshot = snap,
                isLiveUiAttached = true
            )
        }

        override suspend fun applySnapshot(
            snapshot: StudioSnapshot,
            title: String?,
            asNewProject: Boolean,
            context: Context?
        ): BlueprintSummary {
            val hydrated = StudioLiveBridge.hydrateBuiltInBeats(snapshot, context)
            val decoded = DecodedAiBlueprint(title = title, snapshot = hydrated)
            val summary = StudioAiBlueprintKit.summarize(decoded)
            withContext(Dispatchers.Main.immediate) {
                applyDecodedSnapshotInternal(
                    hydratedSnapshot = hydrated,
                    title = title,
                    asNewProject = asNewProject
                )
            }
            return summary.copy(title = title ?: _uiState.value.currentProjectTitle)
        }

        override suspend fun mutateCurrentSnapshot(
            newTitle: String?,
            context: Context?,
            transform: (StudioSnapshot) -> StudioSnapshot
        ): LiveStudioProjectState {
            val baseSnapshot = withContext(Dispatchers.Main.immediate) { history[historyIndex] }
            val transformed = StudioLiveBridge.hydrateBuiltInBeats(transform(baseSnapshot), context)
            return withContext(Dispatchers.Main.immediate) {
                pausePlayback()
                pushSnapshot(transformed)
                syncStateFromHistory()
                val updatedTitle = newTitle?.takeIf { it.isNotBlank() } ?: _uiState.value.currentProjectTitle
                _uiState.update {
                    it.copy(
                        currentScreen = AppScreen.STUDIO,
                        currentProjectTitle = updatedTitle
                    )
                }
                scheduleAutoSave(immediate = true)
                readState()
            }
        }

        override suspend fun openDraft(projectId: String): LiveStudioProjectState? {
            val repo = draftRepository ?: return null
            val loaded = repo.loadSnapshot(projectId) ?: return null
            val (entity, snap) = loaded
            return withContext(Dispatchers.Main.immediate) {
                pausePlayback()
                resetHistory(snap)
                _uiState.update {
                    it.copy(
                        currentScreen = AppScreen.STUDIO,
                        currentProjectId = entity.id,
                        currentProjectTitle = entity.title,
                        currentTimeMs = 0L,
                        selectedTool = null,
                        activeTextSubPanel = TextSubPanel.NONE,
                        activeEffectSubPanel = EffectSubPanel.NONE,
                        activeAddSubPanel = AddSubPanel.NONE,
                        activeOverlaySubPanel = OverlaySubPanel.NONE,
                        activeAudioSubPanel = AudioSubPanel.NONE,
                        editingTransitionClipId = null,
                        showRatioSheet = false,
                        showExportSheet = false,
                        showAiBridgeSheet = false,
                        exportState = ExportState.Idle
                    )
                }
                StudioLiveBridge.rememberActiveProjectId(entity.id)
                readState()
            }
        }

        override suspend fun seekTo(timeMs: Long): LiveStudioProjectState {
            return withContext(Dispatchers.Main.immediate) {
                scrubTo(timeMs)
                readState()
            }
        }
    }

    init {
        StudioLiveBridge.attachController(bridgeController)
        if (draftRepository != null) {
            viewModelScope.launch {
                draftRepository.allDrafts.collect { drafts ->
                    _uiState.update { it.copy(draftProjects = drafts) }
                }
            }
        }
    }

    fun openStudio(initialRatio: AspectRatioPreset? = null) {
        if (initialRatio != null) {
            createNewDraft(initialRatio)
            return
        }
        syncStateFromHistory()
        _uiState.update {
            it.copy(currentScreen = AppScreen.STUDIO)
        }
    }

    fun createNewDraft(initialRatio: AspectRatioPreset? = null) {
        pausePlayback()
        val draftNum = (_uiState.value.draftProjects.size + 1).coerceAtLeast(1)
        val projectId = "draft_${System.currentTimeMillis()}"
        val title = "Komposisi ${draftNum.toString().padStart(2, '0')}"
        val fresh = StudioSnapshot(
            aspectRatio = initialRatio ?: AspectRatioPreset.LANDSCAPE_16_9
        )
        resetHistory(fresh)
        _uiState.update {
            it.copy(
                currentScreen = AppScreen.STUDIO,
                currentProjectId = projectId,
                currentProjectTitle = title,
                currentTimeMs = 0L,
                selectedTool = null,
                activeTextSubPanel = TextSubPanel.NONE,
                activeEffectSubPanel = EffectSubPanel.NONE,
                activeAddSubPanel = AddSubPanel.NONE,
                activeOverlaySubPanel = OverlaySubPanel.NONE,
                activeAudioSubPanel = AudioSubPanel.NONE,
                editingTransitionClipId = null,
                showRatioSheet = false,
                showExportSheet = false,
                showAiBridgeSheet = false,
                exportState = ExportState.Idle
            )
        }
        scheduleAutoSave(immediate = true)
    }

    fun openDraft(projectId: String) {
        val repo = draftRepository ?: return
        pausePlayback()
        viewModelScope.launch {
            val loaded = repo.loadSnapshot(projectId) ?: return@launch
            val (entity, snapshot) = loaded
            resetHistory(snapshot)
            _uiState.update {
                it.copy(
                    currentScreen = AppScreen.STUDIO,
                    currentProjectId = entity.id,
                    currentProjectTitle = entity.title,
                    currentTimeMs = 0L,
                    selectedTool = null,
                    activeTextSubPanel = TextSubPanel.NONE,
                    activeEffectSubPanel = EffectSubPanel.NONE,
                    activeAddSubPanel = AddSubPanel.NONE,
                    activeOverlaySubPanel = OverlaySubPanel.NONE,
                    activeAudioSubPanel = AudioSubPanel.NONE,
                    editingTransitionClipId = null,
                    showRatioSheet = false,
                    showExportSheet = false,
                    showAiBridgeSheet = false,
                    exportState = ExportState.Idle
                )
            }
        }
    }

    fun deleteDraft(projectId: String) {
        val repo = draftRepository ?: return
        viewModelScope.launch {
            repo.deleteDraft(projectId)
        }
    }

    fun renameProject(newTitle: String) {
        val cleaned = newTitle.trim()
        if (cleaned.isEmpty()) return
        _uiState.update { it.copy(currentProjectTitle = cleaned) }
        scheduleAutoSave(immediate = true)
    }

    fun navigateBackToDashboard() {
        pausePlayback()
        scheduleAutoSave(immediate = true)
        _uiState.update {
            it.copy(
                currentScreen = AppScreen.DASHBOARD,
                editingTransitionClipId = null,
                showRatioSheet = false,
                showExportSheet = false,
                showAiBridgeSheet = false
            )
        }
    }

    fun openAiBridgeSheet() {
        pausePlayback()
        _uiState.update { it.copy(showAiBridgeSheet = true) }
    }

    fun dismissAiBridgeSheet() {
        _uiState.update { it.copy(showAiBridgeSheet = false) }
    }

    fun buildAiFullsetSpec(includeCurrentProject: Boolean): String {
        val state = _uiState.value
        return if (includeCurrentProject) {
            StudioAiBlueprintKit.buildFullsetAiSpec(
                snapshot = state.snapshot,
                projectTitle = state.currentProjectTitle
            )
        } else {
            StudioAiBlueprintKit.buildFullsetAiSpec(snapshot = null, projectTitle = null)
        }
    }

    fun exportCurrentBlueprintJson(): String {
        val state = _uiState.value
        return StudioAiBlueprintKit.encodeBlueprint(
            title = state.currentProjectTitle,
            snapshot = state.snapshot,
            pretty = true
        )
    }

    suspend fun importAiBlueprint(
        rawInput: String,
        asNewProject: Boolean,
        context: Context? = null
    ): Result<BlueprintSummary> {
        val decoded = StudioAiBlueprintKit.decodeBlueprint(rawInput)
            .getOrElse { return Result.failure(it) }

        val summary = StudioAiBlueprintKit.summarize(decoded)
        val hydratedAudio = if (context != null && decoded.snapshot.audioClips.isNotEmpty()) {
            decoded.snapshot.audioClips.map { clip ->
                if (clip.sourceKind == AudioSourceKind.BUILT_IN_BEAT && clip.filePath.isNullOrBlank()) {
                    val preset = BuiltInBeatCatalog.allBeats.find { it.id == clip.presetBeatId }
                    if (preset != null) {
                        val wavPath = withContext(Dispatchers.IO) {
                            StudioMediaHelper.ensureBuiltInBeatWav(
                                context = context,
                                preset = preset,
                                durationMs = maxOf(summary.durationMs, 16_000L)
                            )
                        }
                        clip.copy(filePath = wavPath)
                    } else {
                        clip
                    }
                } else {
                    clip
                }
            }
        } else {
            decoded.snapshot.audioClips
        }

        val hydratedSnapshot = decoded.snapshot.copy(audioClips = hydratedAudio)
        val createDraftFlow = asNewProject || _uiState.value.currentScreen != AppScreen.STUDIO
        applyDecodedSnapshotInternal(
            hydratedSnapshot = hydratedSnapshot,
            title = decoded.title,
            asNewProject = createDraftFlow
        )
        return Result.success(summary)
    }

    private fun applyDecodedSnapshotInternal(
        hydratedSnapshot: StudioSnapshot,
        title: String?,
        asNewProject: Boolean
    ) {
        pausePlayback()
        if (asNewProject) {
            val draftNum = (_uiState.value.draftProjects.size + 1).coerceAtLeast(1)
            val projectId = "draft_${System.currentTimeMillis()}"
            val resolvedTitle = title?.takeIf { it.isNotBlank() }
                ?: "AI Komposisi ${draftNum.toString().padStart(2, '0')}"
            resetHistory(hydratedSnapshot)
            _uiState.update {
                it.copy(
                    currentScreen = AppScreen.STUDIO,
                    currentProjectId = projectId,
                    currentProjectTitle = resolvedTitle,
                    currentTimeMs = 0L,
                    selectedTool = null,
                    activeTextSubPanel = TextSubPanel.NONE,
                    activeEffectSubPanel = EffectSubPanel.NONE,
                    activeAddSubPanel = AddSubPanel.NONE,
                    activeOverlaySubPanel = OverlaySubPanel.NONE,
                    activeAudioSubPanel = AudioSubPanel.NONE,
                    editingTransitionClipId = null,
                    showRatioSheet = false,
                    showExportSheet = false,
                    showAiBridgeSheet = false,
                    exportState = ExportState.Idle
                )
            }
            StudioLiveBridge.rememberActiveProjectId(projectId)
            scheduleAutoSave(immediate = true)
        } else {
            val updatedTitle = title?.takeIf { it.isNotBlank() }
                ?: _uiState.value.currentProjectTitle
            pushSnapshot(hydratedSnapshot)
            syncStateFromHistory()
            _uiState.update {
                it.copy(
                    currentProjectTitle = updatedTitle,
                    currentTimeMs = 0L,
                    selectedTool = null,
                    activeTextSubPanel = TextSubPanel.NONE,
                    activeEffectSubPanel = EffectSubPanel.NONE,
                    activeAddSubPanel = AddSubPanel.NONE,
                    activeOverlaySubPanel = OverlaySubPanel.NONE,
                    activeAudioSubPanel = AudioSubPanel.NONE,
                    editingTransitionClipId = null,
                    showAiBridgeSheet = false
                )
            }
            StudioLiveBridge.rememberActiveProjectId(_uiState.value.currentProjectId)
            scheduleAutoSave(immediate = true)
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
            scheduleAutoSave()
        }
    }

    fun redo() {
        if (historyIndex < history.lastIndex) {
            historyIndex++
            syncStateFromHistory()
            scheduleAutoSave()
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
                activeAddSubPanel = AddSubPanel.NONE,
                activeOverlaySubPanel = OverlaySubPanel.NONE,
                activeAudioSubPanel = AudioSubPanel.NONE,
                editingTransitionClipId = null,
                addNewEffectOnPick = false
            )
        }
    }

    fun closeActiveToolPanel() {
        _uiState.update {
            it.copy(
                selectedTool = null,
                activeTextSubPanel = TextSubPanel.NONE,
                activeEffectSubPanel = EffectSubPanel.NONE,
                activeAddSubPanel = AddSubPanel.NONE,
                activeOverlaySubPanel = OverlaySubPanel.NONE,
                activeAudioSubPanel = AudioSubPanel.NONE,
                editingTransitionClipId = null,
                addNewEffectOnPick = false
            )
        }
    }

    fun openAddSubPanel(panel: AddSubPanel) {
        _uiState.update { it.copy(activeAddSubPanel = panel) }
    }

    fun closeAddSubPanel() {
        _uiState.update { it.copy(activeAddSubPanel = AddSubPanel.NONE) }
    }

    fun openOverlaySubPanel(panel: OverlaySubPanel) {
        _uiState.update { it.copy(activeOverlaySubPanel = panel) }
    }

    fun closeOverlaySubPanel() {
        _uiState.update { it.copy(activeOverlaySubPanel = OverlaySubPanel.NONE) }
    }

    fun openAudioSubPanel(panel: AudioSubPanel) {
        _uiState.update { it.copy(activeAudioSubPanel = panel) }
    }

    fun closeAudioSubPanel() {
        _uiState.update { it.copy(activeAudioSubPanel = AudioSubPanel.NONE) }
    }

    // --- TAMBAH: Composition Media & Backdrop Actions ---

    fun importCompositionMedia(result: ImportedMediaResult, append: Boolean) {
        val current = history[historyIndex]
        val mediaType = if (result.isVideo) CompositionMediaType.VIDEO else CompositionMediaType.IMAGE
        val cleanLabel = result.displayName.take(24)

        if (!append) {
            val targetId = current.selectedCompositionClip.id
            val updated = current.compositionClips.map { clip ->
                if (clip.id == targetId) {
                    val clipDuration = if (result.isVideo) result.durationMs.coerceAtLeast(1_500L) else (clip.endMs - clip.startMs)
                    val newEnd = if (result.isVideo) clip.startMs + clipDuration else clip.endMs
                    clip.copy(
                        label = cleanLabel,
                        mediaType = mediaType,
                        mediaPath = result.filePath,
                        endMs = newEnd.coerceAtLeast(clip.startMs + 800L)
                    )
                } else clip
            }
            val normalized = relayoutContiguousOrKeep(updated, replacedId = targetId)
            pushSnapshot(
                current.copy(
                    compositionClips = normalized,
                    selectedCompositionClipId = targetId,
                    timelineSelectionType = TimelineSelectionType.COMPOSITION
                )
            )
            syncStateFromHistory()
        } else {
            val newId = "comp_${nextClipSeq++}"
            val lastEnd = current.compositionClips.maxOfOrNull { it.endMs } ?: 0L
            val dur = if (result.isVideo) result.durationMs.coerceIn(1_500L, 30_000L) else 4_000L
            val palette = listOf(0xFF5B6CFFL, 0xFF00E5FFL, 0xFFFF4D6DL, 0xFF39FF88L)
            val newClip = CompositionClip(
                id = newId,
                label = cleanLabel,
                startMs = lastEnd,
                endMs = lastEnd + dur,
                accentArgb = palette[current.compositionClips.size % palette.size],
                mediaType = mediaType,
                mediaPath = result.filePath
            )
            pushSnapshot(
                current.copy(
                    compositionClips = current.compositionClips + newClip,
                    selectedCompositionClipId = newId,
                    timelineSelectionType = TimelineSelectionType.COMPOSITION
                )
            )
            syncStateFromHistory()
            seekTo(newClip.startMs)
        }
    }

    private fun relayoutContiguousOrKeep(clips: List<CompositionClip>, replacedId: String): List<CompositionClip> {
        val idx = clips.indexOfFirst { it.id == replacedId }
        if (idx == -1 || idx == clips.lastIndex) return clips
        val currentClip = clips[idx]
        val nextClip = clips[idx + 1]
        if (currentClip.endMs <= nextClip.startMs) return clips
        // Shift following clips forward if video became longer
        val shift = currentClip.endMs - nextClip.startMs
        return clips.mapIndexed { i, c ->
            if (i > idx) c.copy(startMs = c.startMs + shift, endMs = c.endMs + shift) else c
        }
    }

    fun setSelectedClipProcedural() {
        val current = history[historyIndex]
        val targetId = current.selectedCompositionClip.id
        val updated = current.compositionClips.map { clip ->
            if (clip.id == targetId) {
                clip.copy(mediaType = CompositionMediaType.PROCEDURAL, mediaPath = null)
            } else clip
        }
        pushSnapshot(
            current.copy(
                compositionClips = updated,
                timelineSelectionType = TimelineSelectionType.COMPOSITION
            )
        )
        syncStateFromHistory()
    }

    fun applyClipBackdropGradient(startArgb: Long, endArgb: Long, accentArgb: Long) {
        val current = history[historyIndex]
        val targetId = current.selectedCompositionClip.id
        val updated = current.compositionClips.map { clip ->
            if (clip.id == targetId) {
                clip.copy(
                    mediaType = CompositionMediaType.COLOR,
                    mediaPath = null,
                    bgColorArgb = startArgb,
                    bgEndColorArgb = endArgb,
                    accentArgb = accentArgb
                )
            } else clip
        }
        pushSnapshot(
            current.copy(
                compositionClips = updated,
                timelineSelectionType = TimelineSelectionType.COMPOSITION
            )
        )
        syncStateFromHistory()
    }

    fun duplicateSelectedCompositionClip() {
        val current = history[historyIndex]
        val source = current.selectedCompositionClip
        val dur = (source.endMs - source.startMs).coerceAtLeast(800L)
        val lastEnd = current.compositionClips.maxOfOrNull { it.endMs } ?: source.endMs
        val newId = "comp_${nextClipSeq++}"
        val duplicate = source.copy(
            id = newId,
            label = "${source.label} (Salin)",
            startMs = lastEnd,
            endMs = lastEnd + dur,
            transitionOut = ClipTransitionType.NONE
        )
        pushSnapshot(
            current.copy(
                compositionClips = current.compositionClips + duplicate,
                selectedCompositionClipId = newId,
                timelineSelectionType = TimelineSelectionType.COMPOSITION
            )
        )
        syncStateFromHistory()
        seekTo(duplicate.startMs)
    }

    fun deleteSelectedCompositionClip() {
        val current = history[historyIndex]
        if (current.compositionClips.size <= 1) return
        val target = current.selectedCompositionClip
        val remaining = current.compositionClips.filterNot { it.id == target.id }
        pushSnapshot(
            current.copy(
                compositionClips = remaining,
                selectedCompositionClipId = remaining.last().id,
                timelineSelectionType = TimelineSelectionType.COMPOSITION
            )
        )
        syncStateFromHistory()
    }

    // --- OVERLAY ACTIONS ---

    fun addStickerOverlay(shape: OverlayShape) {
        val current = history[historyIndex]
        val newId = "ov_${nextOverlaySeq++}"
        val start = _uiState.value.currentTimeMs.coerceIn(0L, (_uiState.value.totalDurationMs - 800L).coerceAtLeast(0L))
        val end = (start + 5_000L).coerceAtMost(_uiState.value.totalDurationMs).coerceAtLeast(start + 800L)
        val newOv = OverlayLayer(
            id = newId,
            name = shape.label,
            kind = OverlayKind.STICKER,
            shape = shape,
            startMs = start,
            endMs = end
        )
        pushSnapshot(
            current.copy(
                overlayLayers = current.overlayLayers + newOv,
                selectedOverlayId = newId,
                timelineSelectionType = TimelineSelectionType.OVERLAY
            )
        )
        syncStateFromHistory()
    }

    fun addImageOverlay(filePath: String, title: String) {
        val current = history[historyIndex]
        val newId = "ov_${nextOverlaySeq++}"
        val start = _uiState.value.currentTimeMs.coerceIn(0L, (_uiState.value.totalDurationMs - 800L).coerceAtLeast(0L))
        val end = (start + 5_000L).coerceAtMost(_uiState.value.totalDurationMs).coerceAtLeast(start + 800L)
        val newOv = OverlayLayer(
            id = newId,
            name = title.take(20).ifBlank { "Gambar" },
            kind = OverlayKind.IMAGE,
            imagePath = filePath,
            startMs = start,
            endMs = end
        )
        pushSnapshot(
            current.copy(
                overlayLayers = current.overlayLayers + newOv,
                selectedOverlayId = newId,
                timelineSelectionType = TimelineSelectionType.OVERLAY
            )
        )
        syncStateFromHistory()
    }

    fun selectOverlayLayer(overlayId: String, ensureVisible: Boolean = true) {
        val current = _uiState.value.snapshot
        val target = current.overlayLayers.find { it.id == overlayId } ?: return
        if (history[historyIndex].selectedOverlayId != overlayId ||
            history[historyIndex].timelineSelectionType != TimelineSelectionType.OVERLAY
        ) {
            history[historyIndex] = history[historyIndex].copy(
                selectedOverlayId = overlayId,
                timelineSelectionType = TimelineSelectionType.OVERLAY
            )
        }
        _uiState.update { state ->
            val t = state.currentTimeMs
            val nextTime = if (ensureVisible && (t < target.startMs || t > target.endMs)) {
                target.startMs
            } else t
            state.copy(
                snapshot = state.snapshot.copy(
                    selectedOverlayId = overlayId,
                    timelineSelectionType = TimelineSelectionType.OVERLAY
                ),
                currentTimeMs = nextTime
            )
        }
    }

    fun updateOverlayTransformLive(
        overlayId: String,
        offsetXNorm: Float,
        offsetYNorm: Float,
        scale: Float,
        rotationDeg: Float
    ) {
        val clampedX = offsetXNorm.coerceIn(-0.48f, 0.48f)
        val clampedY = offsetYNorm.coerceIn(-0.48f, 0.48f)
        val clampedScale = scale.coerceIn(0.35f, 3.5f)
        val currentT = _uiState.value.currentTimeMs

        _uiState.update { state ->
            val updated = state.snapshot.overlayLayers.map { ov ->
                if (ov.id == overlayId) {
                    if (ov.keyframes.isEmpty()) {
                        ov.copy(
                            offsetXNorm = clampedX,
                            offsetYNorm = clampedY,
                            scale = clampedScale,
                            rotationDeg = rotationDeg
                        )
                    } else {
                        val tClamped = currentT.coerceIn(ov.startMs, ov.endMs)
                        val existingIdx = ov.keyframes.indexOfFirst { abs(it.timeMs - tClamped) <= 160L }
                        val updatedKfs = if (existingIdx >= 0) {
                            ov.keyframes.mapIndexed { idx, kf ->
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
                            (ov.keyframes + TextKeyframe(
                                id = "ovkf_${nextOverlayKfSeq++}",
                                timeMs = tClamped,
                                offsetXNorm = clampedX,
                                offsetYNorm = clampedY,
                                scale = clampedScale,
                                rotationDeg = rotationDeg
                            )).sortedBy { it.timeMs }
                        }
                        ov.copy(keyframes = updatedKfs)
                    }
                } else ov
            }
            state.copy(
                snapshot = state.snapshot.copy(
                    overlayLayers = updated,
                    selectedOverlayId = overlayId,
                    timelineSelectionType = TimelineSelectionType.OVERLAY
                )
            )
        }
    }

    fun commitOverlayTransform(overlayId: String) {
        val liveOv = _uiState.value.snapshot.overlayLayers.find { it.id == overlayId } ?: return
        val current = history[historyIndex]
        val committed = current.overlayLayers.find { it.id == overlayId }
        if (committed != liveOv) {
            val updated = current.overlayLayers.map { if (it.id == overlayId) liveOv else it }
            pushSnapshot(
                current.copy(
                    overlayLayers = updated,
                    selectedOverlayId = overlayId,
                    timelineSelectionType = TimelineSelectionType.OVERLAY
                )
            )
        }
        syncStateFromHistory()
    }

    fun updateOverlayTint(colorArgb: Long) {
        val current = history[historyIndex]
        val targetId = current.selectedOverlayLayer?.id ?: return
        val updated = current.overlayLayers.map {
            if (it.id == targetId) it.copy(tintColorArgb = colorArgb) else it
        }
        pushSnapshot(current.copy(overlayLayers = updated))
        syncStateFromHistory()
    }

    fun updateOverlayOpacity(opacity: Float, commitHistory: Boolean) {
        val clamped = opacity.coerceIn(0.1f, 1f)
        if (commitHistory) {
            val current = history[historyIndex]
            val targetId = current.selectedOverlayLayer?.id ?: return
            val updated = current.overlayLayers.map {
                if (it.id == targetId) it.copy(opacity = clamped) else it
            }
            pushSnapshot(current.copy(overlayLayers = updated))
            syncStateFromHistory()
        } else {
            _uiState.update { state ->
                val targetId = state.snapshot.selectedOverlayLayer?.id ?: return@update state
                val updated = state.snapshot.overlayLayers.map {
                    if (it.id == targetId) it.copy(opacity = clamped) else it
                }
                state.copy(snapshot = state.snapshot.copy(overlayLayers = updated))
            }
        }
    }

    fun resetSelectedOverlayTransform() {
        val current = history[historyIndex]
        val targetId = current.selectedOverlayLayer?.id ?: return
        val updated = current.overlayLayers.map {
            if (it.id == targetId) {
                it.copy(offsetXNorm = 0f, offsetYNorm = 0f, scale = 1f, rotationDeg = 0f, keyframes = emptyList())
            } else it
        }
        pushSnapshot(current.copy(overlayLayers = updated))
        syncStateFromHistory()
    }

    fun duplicateSelectedOverlay() {
        val current = history[historyIndex]
        val src = current.selectedOverlayLayer ?: return
        val newId = "ov_${nextOverlaySeq++}"
        val copy = src.copy(
            id = newId,
            offsetXNorm = (src.offsetXNorm + 0.06f).coerceIn(-0.42f, 0.42f),
            offsetYNorm = (src.offsetYNorm + 0.08f).coerceIn(-0.42f, 0.42f)
        )
        pushSnapshot(
            current.copy(
                overlayLayers = current.overlayLayers + copy,
                selectedOverlayId = newId,
                timelineSelectionType = TimelineSelectionType.OVERLAY
            )
        )
        syncStateFromHistory()
    }

    fun deleteSelectedOverlay() {
        val current = history[historyIndex]
        val target = current.selectedOverlayLayer ?: return
        val remaining = current.overlayLayers.filterNot { it.id == target.id }
        val nextId = remaining.lastOrNull()?.id
        val nextType = if (remaining.isEmpty()) TimelineSelectionType.TEXT else TimelineSelectionType.OVERLAY
        pushSnapshot(
            current.copy(
                overlayLayers = remaining,
                selectedOverlayId = nextId,
                timelineSelectionType = nextType
            )
        )
        syncStateFromHistory()
        if (remaining.isEmpty() && _uiState.value.activeOverlaySubPanel != OverlaySubPanel.STICKER) {
            closeOverlaySubPanel()
        }
    }

    // --- AUDIO ACTIONS ---

    fun addBuiltInAudioClip(preset: BuiltInBeatPreset, wavPath: String) {
        val current = history[historyIndex]
        val newId = "aud_${nextAudioSeq++}"
        val total = _uiState.value.totalDurationMs
        val newClip = AudioClip(
            id = newId,
            title = preset.title,
            sourceKind = AudioSourceKind.BUILT_IN_BEAT,
            filePath = wavPath,
            presetBeatId = preset.id,
            startMs = 0L,
            endMs = total,
            accentArgb = preset.accentArgb
        )
        pushSnapshot(
            current.copy(
                audioClips = current.audioClips + newClip,
                selectedAudioClipId = newId,
                timelineSelectionType = TimelineSelectionType.AUDIO
            )
        )
        syncStateFromHistory()
        if (!_uiState.value.isPlaying) startPlayback()
    }

    fun addImportedAudioClip(result: ImportedMediaResult) {
        val current = history[historyIndex]
        val newId = "aud_${nextAudioSeq++}"
        val start = _uiState.value.currentTimeMs.coerceIn(0L, (_uiState.value.totalDurationMs - 800L).coerceAtLeast(0L))
        val end = (start + result.durationMs).coerceAtLeast(start + 1_000L)
        val newClip = AudioClip(
            id = newId,
            title = result.displayName.take(22),
            sourceKind = AudioSourceKind.FILE,
            filePath = result.filePath,
            startMs = start,
            endMs = end,
            accentArgb = 0xFF39FF88
        )
        pushSnapshot(
            current.copy(
                audioClips = current.audioClips + newClip,
                selectedAudioClipId = newId,
                timelineSelectionType = TimelineSelectionType.AUDIO
            )
        )
        syncStateFromHistory()
        if (!_uiState.value.isPlaying) startPlayback()
    }

    fun selectAudioClip(clipId: String, ensureVisible: Boolean = true) {
        val current = _uiState.value.snapshot
        val target = current.audioClips.find { it.id == clipId } ?: return
        if (history[historyIndex].selectedAudioClipId != clipId ||
            history[historyIndex].timelineSelectionType != TimelineSelectionType.AUDIO
        ) {
            history[historyIndex] = history[historyIndex].copy(
                selectedAudioClipId = clipId,
                timelineSelectionType = TimelineSelectionType.AUDIO
            )
        }
        _uiState.update { state ->
            val t = state.currentTimeMs
            val nextTime = if (ensureVisible && (t < target.startMs || t > target.endMs)) {
                target.startMs
            } else t
            state.copy(
                snapshot = state.snapshot.copy(
                    selectedAudioClipId = clipId,
                    timelineSelectionType = TimelineSelectionType.AUDIO
                ),
                currentTimeMs = nextTime
            )
        }
    }

    fun updateAudioSettings(
        volume: Float,
        fadeInMs: Long,
        fadeOutMs: Long,
        muted: Boolean,
        commitHistory: Boolean
    ) {
        val v = volume.coerceIn(0f, 1f)
        val fi = fadeInMs.coerceIn(0L, 2500L)
        val fo = fadeOutMs.coerceIn(0L, 2500L)
        if (commitHistory) {
            val current = history[historyIndex]
            val targetId = current.selectedAudioClip?.id ?: return
            val updated = current.audioClips.map {
                if (it.id == targetId) it.copy(volume = v, fadeInMs = fi, fadeOutMs = fo, muted = muted) else it
            }
            pushSnapshot(current.copy(audioClips = updated))
            syncStateFromHistory()
        } else {
            _uiState.update { state ->
                val targetId = state.snapshot.selectedAudioClip?.id ?: return@update state
                val updated = state.snapshot.audioClips.map {
                    if (it.id == targetId) it.copy(volume = v, fadeInMs = fi, fadeOutMs = fo, muted = muted) else it
                }
                state.copy(snapshot = state.snapshot.copy(audioClips = updated))
            }
        }
    }

    fun duplicateSelectedAudioClip() {
        val current = history[historyIndex]
        val src = current.selectedAudioClip ?: return
        val dur = (src.endMs - src.startMs).coerceAtLeast(800L)
        val newStart = src.endMs
        val newId = "aud_${nextAudioSeq++}"
        val copy = src.copy(
            id = newId,
            startMs = newStart,
            endMs = newStart + dur
        )
        pushSnapshot(
            current.copy(
                audioClips = current.audioClips + copy,
                selectedAudioClipId = newId,
                timelineSelectionType = TimelineSelectionType.AUDIO
            )
        )
        syncStateFromHistory()
    }

    fun deleteSelectedAudioClip() {
        val current = history[historyIndex]
        val target = current.selectedAudioClip ?: return
        val remaining = current.audioClips.filterNot { it.id == target.id }
        val nextId = remaining.lastOrNull()?.id
        val nextType = if (remaining.isEmpty()) TimelineSelectionType.TEXT else TimelineSelectionType.AUDIO
        pushSnapshot(
            current.copy(
                audioClips = remaining,
                selectedAudioClipId = nextId,
                timelineSelectionType = nextType
            )
        )
        syncStateFromHistory()
        if (remaining.isEmpty() && _uiState.value.activeAudioSubPanel == AudioSubPanel.ADJUST) {
            closeAudioSubPanel()
        }
    }

    // --- CLIP ANIMATION & SPLIT TRANSITIONS ---

    fun selectClipAnimSlot(slot: ClipAnimSlotMode) {
        _uiState.update { it.copy(clipAnimSlot = slot) }
    }

    fun applyClipAnimation(animType: ClipAnimType) {
        val current = history[historyIndex]
        val slot = _uiState.value.clipAnimSlot
        val isOverlay = current.timelineSelectionType == TimelineSelectionType.OVERLAY &&
            current.selectedOverlayLayer != null

        if (isOverlay) {
            val target = current.selectedOverlayLayer!!
            val updated = current.overlayLayers.map { ov ->
                if (ov.id == target.id) {
                    if (slot == ClipAnimSlotMode.IN) ov.copy(inAnim = animType) else ov.copy(outAnim = animType)
                } else ov
            }
            pushSnapshot(current.copy(overlayLayers = updated))
            syncStateFromHistory()
            if (animType != ClipAnimType.NONE) {
                val previewT = if (slot == ClipAnimSlotMode.IN) target.startMs else (target.endMs - target.outAnimDurationMs - 150L).coerceAtLeast(target.startMs)
                seekTo(previewT)
                startPlayback()
            }
        } else {
            val target = current.selectedCompositionClip
            val updated = current.compositionClips.map { clip ->
                if (clip.id == target.id) {
                    if (slot == ClipAnimSlotMode.IN) clip.copy(inAnim = animType) else clip.copy(outAnim = animType)
                } else clip
            }
            pushSnapshot(current.copy(compositionClips = updated))
            syncStateFromHistory()
            if (animType != ClipAnimType.NONE) {
                val previewT = if (slot == ClipAnimSlotMode.IN) target.startMs else (target.endMs - target.outAnimDurationMs - 150L).coerceAtLeast(target.startMs)
                seekTo(previewT)
                startPlayback()
            }
        }
    }

    fun updateClipAnimDuration(durationMs: Long, commitHistory: Boolean) {
        val clamped = durationMs.coerceIn(250L, 2000L)
        val slot = _uiState.value.clipAnimSlot
        val current = history[historyIndex]
        val isOverlay = current.timelineSelectionType == TimelineSelectionType.OVERLAY &&
            current.selectedOverlayLayer != null

        if (commitHistory) {
            if (isOverlay) {
                val targetId = current.selectedOverlayLayer!!.id
                val updated = current.overlayLayers.map { ov ->
                    if (ov.id == targetId) {
                        if (slot == ClipAnimSlotMode.IN) ov.copy(inAnimDurationMs = clamped) else ov.copy(outAnimDurationMs = clamped)
                    } else ov
                }
                pushSnapshot(current.copy(overlayLayers = updated))
            } else {
                val targetId = current.selectedCompositionClip.id
                val updated = current.compositionClips.map { clip ->
                    if (clip.id == targetId) {
                        if (slot == ClipAnimSlotMode.IN) clip.copy(inAnimDurationMs = clamped) else clip.copy(outAnimDurationMs = clamped)
                    } else clip
                }
                pushSnapshot(current.copy(compositionClips = updated))
            }
            syncStateFromHistory()
        } else {
            _uiState.update { state ->
                val snap = state.snapshot
                val nextSnap = if (isOverlay && snap.selectedOverlayLayer != null) {
                    val targetId = snap.selectedOverlayLayer!!.id
                    snap.copy(
                        overlayLayers = snap.overlayLayers.map { ov ->
                            if (ov.id == targetId) {
                                if (slot == ClipAnimSlotMode.IN) ov.copy(inAnimDurationMs = clamped) else ov.copy(outAnimDurationMs = clamped)
                            } else ov
                        }
                    )
                } else {
                    val targetId = snap.selectedCompositionClip.id
                    snap.copy(
                        compositionClips = snap.compositionClips.map { clip ->
                            if (clip.id == targetId) {
                                if (slot == ClipAnimSlotMode.IN) clip.copy(inAnimDurationMs = clamped) else clip.copy(outAnimDurationMs = clamped)
                            } else clip
                        }
                    )
                }
                state.copy(snapshot = nextSnap)
            }
        }
    }

    fun openTransitionPicker(clipId: String) {
        _uiState.update {
            it.copy(
                editingTransitionClipId = clipId,
                selectedTool = null,
                activeTextSubPanel = TextSubPanel.NONE,
                activeEffectSubPanel = EffectSubPanel.NONE,
                activeAddSubPanel = AddSubPanel.NONE,
                activeOverlaySubPanel = OverlaySubPanel.NONE,
                activeAudioSubPanel = AudioSubPanel.NONE
            )
        }
    }

    fun closeTransitionPicker() {
        _uiState.update { it.copy(editingTransitionClipId = null) }
    }

    fun applyClipTransition(clipId: String, transitionType: ClipTransitionType) {
        val current = history[historyIndex]
        val target = current.compositionClips.find { it.id == clipId } ?: return
        val updated = current.compositionClips.map { clip ->
            if (clip.id == clipId) clip.copy(transitionOut = transitionType) else clip
        }
        pushSnapshot(current.copy(compositionClips = updated))
        syncStateFromHistory()
        if (transitionType != ClipTransitionType.NONE) {
            val previewStart = (target.endMs - target.transitionDurationMs).coerceAtLeast(0L)
            seekTo(previewStart)
            startPlayback()
        }
    }

    fun updateClipTransitionDuration(clipId: String, durationMs: Long, commitHistory: Boolean) {
        val clamped = durationMs.coerceIn(250L, 1500L)
        if (commitHistory) {
            val current = history[historyIndex]
            val updated = current.compositionClips.map { clip ->
                if (clip.id == clipId) clip.copy(transitionDurationMs = clamped) else clip
            }
            pushSnapshot(current.copy(compositionClips = updated))
            syncStateFromHistory()
        } else {
            _uiState.update { state ->
                val updated = state.snapshot.compositionClips.map { clip ->
                    if (clip.id == clipId) clip.copy(transitionDurationMs = clamped) else clip
                }
                state.copy(snapshot = state.snapshot.copy(compositionClips = updated))
            }
        }
    }

    // --- EFFECT & TEXT TOOL METHODS ---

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
            "char_wave", "neon_flicker", "cyber_glitch", "quake", "float", "heartbeat"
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
        val maxSpan = maxOf(_uiState.value.totalDurationMs, endMs, 10_000L)
        val safeStart = startMs.coerceIn(0L, maxSpan - 400L)
        val safeEnd = endMs.coerceIn(safeStart + 400L, maxSpan)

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
                TimelineSelectionType.OVERLAY -> {
                    val updated = state.snapshot.overlayLayers.map { ov ->
                        if (ov.id == id) {
                            val clampedKfs = ov.keyframes.map { kf ->
                                kf.copy(timeMs = kf.timeMs.coerceIn(safeStart, safeEnd))
                            }
                            ov.copy(startMs = safeStart, endMs = safeEnd, keyframes = clampedKfs)
                        } else ov
                    }
                    state.snapshot.copy(
                        overlayLayers = updated,
                        selectedOverlayId = id,
                        timelineSelectionType = TimelineSelectionType.OVERLAY
                    )
                }
                TimelineSelectionType.AUDIO -> {
                    val updated = state.snapshot.audioClips.map { aud ->
                        if (aud.id == id) {
                            aud.copy(startMs = safeStart, endMs = safeEnd)
                        } else aud
                    }
                    state.snapshot.copy(
                        audioClips = updated,
                        selectedAudioClipId = id,
                        timelineSelectionType = TimelineSelectionType.AUDIO
                    )
                }
            }
            state.copy(
                snapshot = nextSnapshot,
                totalDurationMs = computeTotalDurationMs(nextSnapshot)
            )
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
                    accentArgb = nextColor,
                    transitionOut = target.transitionOut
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

            TimelineSelectionType.OVERLAY -> {
                val target = current.selectedOverlayLayer ?: return
                if (splitT <= target.startMs + 250L || splitT >= target.endMs - 250L) return
                val newId = "ov_${nextOverlaySeq++}"
                val leftKfs = target.keyframes.filter { it.timeMs <= splitT }
                val rightKfs = target.keyframes.filter { it.timeMs >= splitT }
                val left = target.copy(endMs = splitT, keyframes = leftKfs)
                val right = target.copy(id = newId, startMs = splitT, keyframes = rightKfs)
                val idx = current.overlayLayers.indexOfFirst { it.id == target.id }
                if (idx == -1) return
                val updated = current.overlayLayers.toMutableList().apply {
                    removeAt(idx)
                    add(idx, right)
                    add(idx, left)
                }
                pushSnapshot(
                    current.copy(
                        overlayLayers = updated,
                        selectedOverlayId = newId,
                        timelineSelectionType = TimelineSelectionType.OVERLAY
                    )
                )
                syncStateFromHistory()
            }

            TimelineSelectionType.AUDIO -> {
                val target = current.selectedAudioClip ?: return
                if (splitT <= target.startMs + 250L || splitT >= target.endMs - 250L) return
                val newId = "aud_${nextAudioSeq++}"
                val left = target.copy(endMs = splitT)
                val rightOffset = target.sourceOffsetMs + (splitT - target.startMs)
                val right = target.copy(id = newId, startMs = splitT, sourceOffsetMs = rightOffset)
                val idx = current.audioClips.indexOfFirst { it.id == target.id }
                if (idx == -1) return
                val updated = current.audioClips.toMutableList().apply {
                    removeAt(idx)
                    add(idx, right)
                    add(idx, left)
                }
                pushSnapshot(
                    current.copy(
                        audioClips = updated,
                        selectedAudioClipId = newId,
                        timelineSelectionType = TimelineSelectionType.AUDIO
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

            TimelineSelectionType.OVERLAY -> {
                val ov = current.selectedOverlayLayer ?: return
                val t = _uiState.value.currentTimeMs
                if (t < ov.startMs || t > ov.endMs) return

                val existing = ov.keyframes.find { abs(it.timeMs - t) <= 160L }
                val updatedKfs = if (existing != null) {
                    ov.keyframes.filterNot { it.id == existing.id }
                } else {
                    val resolved = ov.resolveTransformAt(t)
                    (ov.keyframes + TextKeyframe(
                        id = "ovkf_${nextOverlayKfSeq++}",
                        timeMs = t,
                        offsetXNorm = resolved.offsetXNorm,
                        offsetYNorm = resolved.offsetYNorm,
                        scale = resolved.scale,
                        rotationDeg = resolved.rotationDeg
                    )).sortedBy { it.timeMs }
                }
                val updated = current.overlayLayers.map {
                    if (it.id == ov.id) it.copy(keyframes = updatedKfs) else it
                }
                pushSnapshot(
                    current.copy(
                        overlayLayers = updated,
                        timelineSelectionType = TimelineSelectionType.OVERLAY
                    )
                )
                syncStateFromHistory()
            }

            TimelineSelectionType.EFFECT -> toggleSelectedEffectKeyframeAtPlayhead()

            TimelineSelectionType.COMPOSITION,
            TimelineSelectionType.AUDIO -> Unit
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

    fun startExport(context: Context) {
        if (_uiState.value.exportState is ExportState.Rendering) return
        exportJob?.cancel()
        val state = _uiState.value
        val snapshot = state.snapshot
        val totalDuration = state.totalDurationMs
        val resolution = state.selectedResolution
        val fps = state.selectedFps
        val ratio = snapshot.aspectRatio
        val totalFrames = (((totalDuration / 1000.0) * fps.fps).toInt()).coerceAtLeast(1)

        _uiState.update { it.copy(exportState = ExportState.Rendering(0, totalFrames)) }

        exportJob = viewModelScope.launch {
            try {
                val outcome = StudioVideoExporter.exportToMp4(
                    context = context.applicationContext,
                    snapshot = snapshot,
                    totalDurationMs = totalDuration,
                    resolution = resolution,
                    fps = fps,
                    onFrameProgress = { frame, total ->
                        _uiState.update {
                            it.copy(exportState = ExportState.Rendering(frame, total))
                        }
                    }
                )
                _uiState.update {
                    it.copy(
                        exportState = ExportState.Completed(
                            resolution = resolution,
                            fps = fps,
                            aspectRatio = ratio,
                            displayName = outcome.displayName,
                            outputFilePath = outcome.outputFilePath,
                            mediaUriString = outcome.mediaUriString
                        )
                    )
                }
            } catch (c: CancellationException) {
                throw c
            } catch (t: Throwable) {
                _uiState.update {
                    it.copy(
                        exportState = ExportState.Failed(
                            t.localizedMessage ?: "Gagal merender video MP4."
                        )
                    )
                }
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

    private fun computeTotalDurationMs(snapshot: StudioSnapshot): Long {
        val maxComp = snapshot.compositionClips.maxOfOrNull { it.endMs } ?: 0L
        val maxText = snapshot.textLayers.maxOfOrNull { it.endMs } ?: 0L
        val maxOv = snapshot.overlayLayers.maxOfOrNull { it.endMs } ?: 0L
        val maxAud = snapshot.audioClips.maxOfOrNull { it.endMs } ?: 0L
        return maxOf(10_000L, maxComp, maxText, maxOv, maxAud)
    }

    private fun resetHistory(snapshot: StudioSnapshot) {
        history.clear()
        history.add(snapshot)
        historyIndex = 0
        nextClipSeq = (snapshot.compositionClips.size + 2)
        nextLayerSeq = (snapshot.textLayers.size + 2)
        nextOverlaySeq = (snapshot.overlayLayers.size + 2)
        nextAudioSeq = (snapshot.audioClips.size + 2)
        nextEffectSeq = (snapshot.effectClips.size + 2)
        syncStateFromHistory()
    }

    private fun syncStateFromHistory() {
        val current = history[historyIndex]
        val total = computeTotalDurationMs(current)
        _uiState.update {
            it.copy(
                snapshot = current,
                totalDurationMs = total,
                currentTimeMs = it.currentTimeMs.coerceIn(0L, total),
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
        scheduleAutoSave()
    }

    private fun scheduleAutoSave(immediate: Boolean = false) {
        val stateProjectId = _uiState.value.currentProjectId
        StudioLiveBridge.rememberActiveProjectId(stateProjectId)
        val repo = draftRepository ?: return
        autoSaveJob?.cancel()
        autoSaveJob = viewModelScope.launch {
            if (!immediate) delay(600L)
            val state = _uiState.value
            val snap = history[historyIndex]
            repo.saveDraft(
                projectId = state.currentProjectId,
                title = state.currentProjectTitle,
                durationMs = computeTotalDurationMs(snap),
                snapshot = snap
            )
        }
    }

    override fun onCleared() {
        StudioLiveBridge.detachController(bridgeController)
        super.onCleared()
        playbackJob?.cancel()
        exportJob?.cancel()
        autoSaveJob?.cancel()
    }

    private data class Quadruple<A, B, C, D>(
        val first: A,
        val second: B,
        val third: C,
        val fourth: D
    )

    companion object {
        fun factory(repository: DraftProjectRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return StudioViewModel(draftRepository = repository) as T
                }
            }
    }
}
