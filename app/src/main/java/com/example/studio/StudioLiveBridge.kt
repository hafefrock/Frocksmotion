package com.example.studio

import android.content.Context
import com.example.studio.data.DraftProjectRepository
import com.example.studio.data.StudioDatabase
import com.example.studio.data.StudioSnapshotCodec
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class LiveStudioProjectState(
    val projectId: String,
    val title: String,
    val screen: AppScreen,
    val currentTimeMs: Long,
    val totalDurationMs: Long,
    val snapshot: StudioSnapshot,
    val isLiveUiAttached: Boolean
)

interface StudioBridgeController {
    fun readState(): LiveStudioProjectState
    suspend fun applySnapshot(
        snapshot: StudioSnapshot,
        title: String?,
        asNewProject: Boolean,
        context: Context?
    ): BlueprintSummary

    suspend fun mutateCurrentSnapshot(
        newTitle: String? = null,
        context: Context? = null,
        transform: (StudioSnapshot) -> StudioSnapshot
    ): LiveStudioProjectState

    suspend fun openDraft(projectId: String): LiveStudioProjectState?
    suspend fun seekTo(timeMs: Long): LiveStudioProjectState
}

object StudioLiveBridge {

    private const val PREFS_NAME = "frocksmotion_mcp_prefs"
    private const val KEY_LAST_PROJECT_ID = "last_active_project_id"

    @Volatile
    private var appContext: Context? = null

    @Volatile
    private var controller: StudioBridgeController? = null

    fun bindAppContext(context: Context) {
        appContext = context.applicationContext
    }

    fun attachController(newController: StudioBridgeController) {
        controller = newController
    }

    fun detachController(target: StudioBridgeController) {
        if (controller === target) {
            controller = null
        }
    }

    fun hasLiveController(): Boolean = controller != null

    fun rememberActiveProjectId(projectId: String, context: Context? = appContext) {
        val ctx = context ?: return
        ctx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_LAST_PROJECT_ID, projectId)
            .apply()
    }

    private fun readLastActiveProjectId(context: Context): String? {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_LAST_PROJECT_ID, null)
    }

    private fun draftRepo(context: Context): DraftProjectRepository {
        return DraftProjectRepository(StudioDatabase.getInstance(context).draftProjectDao())
    }

    suspend fun getActiveState(context: Context? = appContext): LiveStudioProjectState {
        val live = controller
        if (live != null) {
            return withContext(Dispatchers.Main.immediate) { live.readState() }
        }
        val ctx = context ?: return defaultOfflineState()
        val dao = StudioDatabase.getInstance(ctx).draftProjectDao()
        val lastId = readLastActiveProjectId(ctx)
        val entity = (lastId?.let { dao.getDraftById(it) })
            ?: dao.getAllDraftsSnapshot().firstOrNull()
        if (entity != null) {
            val snap = StudioSnapshotCodec.decode(entity.snapshotJson) ?: StudioSnapshot()
            return LiveStudioProjectState(
                projectId = entity.id,
                title = entity.title,
                screen = AppScreen.DASHBOARD,
                currentTimeMs = 0L,
                totalDurationMs = maxOf(10_000L, entity.durationMs),
                snapshot = snap,
                isLiveUiAttached = false
            )
        }
        return defaultOfflineState()
    }

    suspend fun listDraftSummaries(context: Context? = appContext): List<DraftProjectSummary> {
        val ctx = context ?: return emptyList()
        val dao = StudioDatabase.getInstance(ctx).draftProjectDao()
        return dao.getAllDraftsSnapshot().map { entity ->
            val ratio = runCatching { AspectRatioPreset.valueOf(entity.aspectRatioName) }
                .getOrDefault(AspectRatioPreset.LANDSCAPE_16_9)
            DraftProjectSummary(
                id = entity.id,
                title = entity.title,
                aspectRatio = ratio,
                updatedAtMs = entity.updatedAtMs,
                durationMs = entity.durationMs,
                layerSummary = entity.layerSummary,
                previewText = entity.previewText
            )
        }
    }

    suspend fun loadDraftById(
        projectId: String,
        context: Context? = appContext
    ): LiveStudioProjectState? {
        val live = controller
        if (live != null) {
            val liveState = withContext(Dispatchers.Main.immediate) { live.readState() }
            if (liveState.projectId == projectId) return liveState
        }
        val ctx = context ?: return null
        val loaded = draftRepo(ctx).loadSnapshot(projectId) ?: return null
        val (entity, snap) = loaded
        return LiveStudioProjectState(
            projectId = entity.id,
            title = entity.title,
            screen = AppScreen.DASHBOARD,
            currentTimeMs = 0L,
            totalDurationMs = maxOf(10_000L, entity.durationMs),
            snapshot = snap,
            isLiveUiAttached = false
        )
    }

    suspend fun openProject(
        projectId: String,
        context: Context? = appContext
    ): LiveStudioProjectState? {
        val live = controller
        if (live != null) {
            return live.openDraft(projectId)
        }
        val loaded = loadDraftById(projectId, context) ?: return null
        rememberActiveProjectId(loaded.projectId, context)
        return loaded
    }

    suspend fun applyBlueprint(
        snapshot: StudioSnapshot,
        title: String?,
        asNewProject: Boolean,
        context: Context? = appContext
    ): BlueprintSummary {
        val live = controller
        if (live != null) {
            return live.applySnapshot(snapshot, title, asNewProject, context)
        }
        val hydrated = hydrateBuiltInBeats(snapshot, context)
        val decoded = DecodedAiBlueprint(title = title, snapshot = hydrated)
        val summary = StudioAiBlueprintKit.summarize(decoded)
        val ctx = context ?: return summary
        val repo = draftRepo(ctx)
        val current = getActiveState(ctx)
        val targetId = if (asNewProject || current.projectId == "draft_default") {
            "draft_${System.currentTimeMillis()}"
        } else {
            current.projectId
        }
        val targetTitle = title?.takeIf { it.isNotBlank() }
            ?: if (asNewProject) "AI Komposisi" else current.title
        repo.saveDraft(
            projectId = targetId,
            title = targetTitle,
            durationMs = summary.durationMs,
            snapshot = hydrated
        )
        rememberActiveProjectId(targetId, ctx)
        return summary.copy(title = targetTitle)
    }

    suspend fun mutateCurrentProject(
        newTitle: String? = null,
        context: Context? = appContext,
        transform: (StudioSnapshot) -> StudioSnapshot
    ): LiveStudioProjectState {
        val live = controller
        if (live != null) {
            return live.mutateCurrentSnapshot(newTitle, context, transform)
        }
        val current = getActiveState(context)
        val mutated = hydrateBuiltInBeats(transform(current.snapshot), context)
        val summary = StudioAiBlueprintKit.summarize(DecodedAiBlueprint(newTitle ?: current.title, mutated))
        val updatedTitle = newTitle?.takeIf { it.isNotBlank() } ?: current.title
        val ctx = context
        val targetId = if (current.projectId == "draft_default" && ctx != null) {
            "draft_${System.currentTimeMillis()}"
        } else {
            current.projectId
        }
        if (ctx != null) {
            draftRepo(ctx).saveDraft(
                projectId = targetId,
                title = updatedTitle,
                durationMs = summary.durationMs,
                snapshot = mutated
            )
            rememberActiveProjectId(targetId, ctx)
        }
        return LiveStudioProjectState(
            projectId = targetId,
            title = updatedTitle,
            screen = current.screen,
            currentTimeMs = 0L,
            totalDurationMs = summary.durationMs,
            snapshot = mutated,
            isLiveUiAttached = false
        )
    }

    suspend fun seekTo(timeMs: Long, context: Context? = appContext): LiveStudioProjectState {
        val live = controller
        if (live != null) {
            return live.seekTo(timeMs)
        }
        return getActiveState(context)
    }

    suspend fun hydrateBuiltInBeats(
        snapshot: StudioSnapshot,
        context: Context?
    ): StudioSnapshot {
        if (context == null || snapshot.audioClips.isEmpty()) return snapshot
        val maxEnd = maxOf(
            16_000L,
            snapshot.compositionClips.maxOfOrNull { it.endMs } ?: 0L,
            snapshot.textLayers.maxOfOrNull { it.endMs } ?: 0L,
            snapshot.overlayLayers.maxOfOrNull { it.endMs } ?: 0L,
            snapshot.audioClips.maxOfOrNull { it.endMs } ?: 0L,
            snapshot.effectClips.maxOfOrNull { it.endMs } ?: 0L
        )
        var changed = false
        val hydrated = snapshot.audioClips.map { clip ->
            if (clip.sourceKind == AudioSourceKind.BUILT_IN_BEAT && clip.filePath.isNullOrBlank()) {
                val preset = BuiltInBeatCatalog.allBeats.find { it.id == clip.presetBeatId }
                if (preset != null) {
                    changed = true
                    val wavPath = withContext(Dispatchers.IO) {
                        StudioMediaHelper.ensureBuiltInBeatWav(
                            context = context,
                            preset = preset,
                            durationMs = maxEnd
                        )
                    }
                    clip.copy(filePath = wavPath)
                } else clip
            } else clip
        }
        return if (changed) snapshot.copy(audioClips = hydrated) else snapshot
    }

    private fun defaultOfflineState(): LiveStudioProjectState {
        val snap = StudioSnapshot()
        return LiveStudioProjectState(
            projectId = "draft_default",
            title = "Komposisi 01",
            screen = AppScreen.DASHBOARD,
            currentTimeMs = 0L,
            totalDurationMs = 10_000L,
            snapshot = snap,
            isLiveUiAttached = false
        )
    }
}
