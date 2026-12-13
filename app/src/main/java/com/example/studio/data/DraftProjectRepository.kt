package com.example.studio.data

import com.example.studio.AspectRatioPreset
import com.example.studio.DraftProjectSummary
import com.example.studio.StudioSnapshot
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class DraftProjectRepository(private val dao: DraftProjectDao) {

    val allDrafts: Flow<List<DraftProjectSummary>> = dao.observeAllDrafts().map { list ->
        list.map { entity ->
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

    suspend fun loadSnapshot(projectId: String): Pair<DraftProjectEntity, StudioSnapshot>? {
        val entity = dao.getDraftById(projectId) ?: return null
        val snapshot = StudioSnapshotCodec.decode(entity.snapshotJson) ?: return null
        return entity to snapshot
    }

    suspend fun saveDraft(
        projectId: String,
        title: String,
        durationMs: Long,
        snapshot: StudioSnapshot
    ) {
        val summaryParts = buildList {
            add("${snapshot.compositionClips.size} Klip")
            add("${snapshot.textLayers.size} Teks")
            if (snapshot.overlayLayers.isNotEmpty()) add("${snapshot.overlayLayers.size} Overlay")
            if (snapshot.effectClips.isNotEmpty()) add("${snapshot.effectClips.size} Efek")
            if (snapshot.audioClips.isNotEmpty()) add("${snapshot.audioClips.size} Audio")
        }
        val preview = snapshot.textLayers.firstOrNull()?.text?.ifBlank { title } ?: title
        val entity = DraftProjectEntity(
            id = projectId,
            title = title,
            aspectRatioName = snapshot.aspectRatio.name,
            updatedAtMs = System.currentTimeMillis(),
            durationMs = durationMs,
            layerSummary = summaryParts.joinToString(" • "),
            previewText = preview,
            snapshotJson = StudioSnapshotCodec.encode(snapshot)
        )
        dao.upsertDraft(entity)
    }

    suspend fun deleteDraft(projectId: String) {
        dao.deleteDraftById(projectId)
    }
}
