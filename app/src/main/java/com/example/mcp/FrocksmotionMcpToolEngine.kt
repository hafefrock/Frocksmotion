package com.example.mcp

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import com.example.studio.AspectRatioPreset
import com.example.studio.BuiltInBeatCatalog
import com.example.studio.CameraFxFamily
import com.example.studio.ClipAnimType
import com.example.studio.ClipTransitionType
import com.example.studio.ColorFxFamily
import com.example.studio.CompositionMediaType
import com.example.studio.EffectCategory
import com.example.studio.ExportFps
import com.example.studio.ExportResolution
import com.example.studio.OverlayShape
import com.example.studio.StudioAiBlueprintKit
import com.example.studio.StudioAnimationCatalog
import com.example.studio.StudioEffectCatalog
import com.example.studio.StudioFontCatalog
import com.example.studio.StudioLiveBridge
import com.example.studio.StudioSnapshot
import com.example.studio.StudioVideoExporter
import com.example.studio.TextPresetCatalog
import com.example.studio.TextStylePalette
import com.example.studio.VideoFxFamily
import com.example.studio.data.StudioJson
import com.example.studio.data.StudioSnapshotCodec
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import java.io.File

internal object FrocksmotionMcpToolEngine {

    suspend fun executeTool(
        context: Context?,
        callerPackages: List<String>,
        toolName: String,
        arguments: StudioJson.JsonObj
    ): StudioJson.JsonObj {
        return when (toolName.trim().lowercase()) {
            "ping" -> handlePing(context)
            "get_schema_overview" -> handleGetSchemaOverview()
            "get_catalog" -> handleGetCatalog(arguments)
            "list_projects" -> handleListProjects(context)
            "get_project_state" -> handleGetProjectState(context, arguments)
            "create_project" -> handleCreateProject(context, arguments)
            "open_project" -> handleOpenProject(context, arguments)
            "apply_blueprint" -> handleApplyBlueprint(context, arguments)
            "patch_timeline" -> handlePatchTimeline(context, arguments)
            "export_video" -> handleExportVideo(context, callerPackages, arguments)
            else -> McpBoundService.errorResult(
                "TOOL_NOT_FOUND",
                "Tool '$toolName' tidak tersedia di konektor FROCKSMOTION."
            )
        }
    }

    private suspend fun handlePing(context: Context?): StudioJson.JsonObj {
        val active = StudioLiveBridge.getActiveState(context)
        val drafts = StudioLiveBridge.listDraftSummaries(context)
        val galleryClipsCount = active.snapshot.compositionClips.count {
            it.mediaType == CompositionMediaType.IMAGE || it.mediaType == CompositionMediaType.VIDEO
        }
        val structured = StudioJson.JsonObj().apply {
            put("engine", "FROCKSMOTION")
            put("schemaVersion", StudioAiBlueprintKit.SCHEMA_VERSION)
            put("isLiveUiAttached", active.isLiveUiAttached)
            put("activeScreen", active.screen.name)
            put("activeProject", StudioJson.JsonObj().apply {
                put("projectId", active.projectId)
                put("title", active.title)
                put("aspectRatio", active.snapshot.aspectRatio.name)
                put("currentTimeMs", active.currentTimeMs)
                put("totalDurationMs", active.totalDurationMs)
                put("clipCount", active.snapshot.compositionClips.size)
                put("galleryClipsCount", galleryClipsCount)
                put("textCount", active.snapshot.textLayers.size)
                put("effectCount", active.snapshot.effectClips.size)
                put("overlayCount", active.snapshot.overlayLayers.size)
                put("audioCount", active.snapshot.audioClips.size)
            })
            put("savedDraftsCount", drafts.size)
            put("catalogCounts", StudioJson.JsonObj().apply {
                put("effectsTotal", StudioEffectCatalog.allEffects.size)
                put("videoFx", StudioEffectCatalog.byCategory(EffectCategory.VIDEO).size)
                put("cameraFx", StudioEffectCatalog.byCategory(EffectCategory.CAMERA).size)
                put("colorFx", StudioEffectCatalog.byCategory(EffectCategory.COLOR).size)
                put("fonts", StudioFontCatalog.allFonts.size)
                put("textAnimations", StudioAnimationCatalog.allAnimations.size)
                put("textPresets", TextPresetCatalog.allPresets.size)
                put("clipAnimations", ClipAnimType.entries.size)
                put("clipTransitions", ClipTransitionType.entries.size)
                put("overlayShapes", OverlayShape.entries.size)
                put("builtInBeats", BuiltInBeatCatalog.allBeats.size)
                put("textGradients", TextStylePalette.gradientOptions.size + 1)
            })
        }
        return McpBoundService.successResult(
            text = "FROCKSMOTION siap. Proyek aktif '${active.title}' (${active.projectId}), durasi ${active.totalDurationMs} ms, UI live=${active.isLiveUiAttached}, klip galeri=$galleryClipsCount.",
            structuredContent = structured
        )
    }

    private fun handleGetSchemaOverview(): StudioJson.JsonObj {
        val guide = buildString {
            appendLine("FROCKSMOTION AI Director Blueprint v1 (gaya Remotion berbasis timeline JSON).")
            appendLine("Aturan utama:")
            appendLine("- Waktu dalam milidetik Long (>= 0, endMs > startMs).")
            appendLine("- Warna mendukung ARGB Long atau hex #RRGGBB / #AARRGGBB.")
            appendLine("- Koordinat offsetXNorm & offsetYNorm berada pada -0.48..0.48 (0,0 = tengah layar).")
            appendLine("- scale berada pada 0.2..4.0; opacity 0..1; effect intensity 0..1; speed 0.25..3.0.")
            appendLine("- Untuk melihat klip/foto/video yang sudah dimasukkan user dari galeri, panggil get_project_state dan periksa compositionClips[] (mediaType IMAGE/VIDEO dan mediaPath).")
            appendLine("- Untuk mengubah properti klip galeri tanpa menghapus medianya, gunakan patch_timeline action='update_clip' dengan clipId.")
            appendLine("- Gunakan get_catalog(category=...) untuk mengambil ID exact effectId, fontId, inAnimId/outAnimId/loopAnimId, presetId, shape, beat.")
        }.trim()

        val structured = StudioJson.JsonObj().apply {
            put("schemaVersion", StudioAiBlueprintKit.SCHEMA_VERSION)
            put("engine", "FROCKSMOTION")
            put("guide", guide)
            put("aspectRatios", StudioJson.JsonArr().apply {
                AspectRatioPreset.entries.forEach { r ->
                    put(StudioJson.JsonObj().apply {
                        put("id", r.name)
                        put("label", r.shortLabel)
                        put("res720", "${r.width720}x${r.height720}")
                        put("res1080", "${r.width1080}x${r.height1080}")
                    })
                }
            })
            put("bounds", StudioJson.JsonObj().apply {
                put("offsetXNorm", StudioJson.JsonArr().apply { put(-0.48); put(0.48) })
                put("offsetYNorm", StudioJson.JsonArr().apply { put(-0.48); put(0.48) })
                put("scale", StudioJson.JsonArr().apply { put(0.2); put(4.0) })
                put("effectIntensity", StudioJson.JsonArr().apply { put(0.0); put(1.0) })
                put("effectSpeed", StudioJson.JsonArr().apply { put(0.25); put(3.0) })
                put("opacity", StudioJson.JsonArr().apply { put(0.0); put(1.0) })
                put("strokeWidthDp", StudioJson.JsonArr().apply { put(0.0); put(16.0) })
                put("glowRadiusDp", StudioJson.JsonArr().apply { put(0.0); put(36.0) })
            })
            put("tracks", StudioJson.JsonObj().apply {
                put(
                    "compositionClips",
                    listOfStrings("id", "label", "startMs", "endMs", "mediaType(PROCEDURAL|COLOR|IMAGE|VIDEO)", "mediaPath", "bgColorArgb", "bgEndColorArgb", "accentArgb", "inAnim", "outAnim", "inAnimDurationMs", "outAnimDurationMs", "transitionOut", "transitionDurationMs")
                )
                put(
                    "textLayers",
                    listOfStrings("id", "text", "fontId", "inAnimId", "outAnimId", "loopAnimId", "inDurationMs", "outDurationMs", "animSpeed", "loopAnimation", "presetId", "offsetXNorm", "offsetYNorm", "scale", "rotationDeg", "startMs", "endMs", "style{fillColorArgb,fillBrushId,strokeColorArgb,strokeWidthDp,glowColorArgb,glowRadiusDp,bgColorArgb,bgAlpha,bgCornerDp,opacity,textAlign,textCase,extraLetterSpacingSp,lineHeightMultiplier,curveDegrees}", "keyframes[{id,timeMs,offsetXNorm,offsetYNorm,scale,rotationDeg}]")
                )
                put(
                    "effectClips",
                    listOfStrings("id", "effectId", "startMs", "endMs", "intensity", "speed", "fadeInMs", "fadeOutMs", "target(ALL|BACKGROUND|TEXT)", "keyframes[{id,timeMs,intensity}]")
                )
                put(
                    "overlayLayers",
                    listOfStrings("id", "name", "kind(STICKER|IMAGE)", "shape", "imagePath", "tintColorArgb", "opacity", "offsetXNorm", "offsetYNorm", "scale", "rotationDeg", "startMs", "endMs", "inAnim", "outAnim", "inAnimDurationMs", "outAnimDurationMs", "keyframes")
                )
                put(
                    "audioClips",
                    listOfStrings("id", "title", "sourceKind(BUILT_IN_BEAT|FILE)", "presetBeatId", "filePath", "startMs", "endMs", "sourceOffsetMs", "volume", "fadeInMs", "fadeOutMs", "muted", "accentArgb")
                )
            })
            put("catalogCategories", listOfStrings(
                "video_fx", "camera_fx", "color_fx", "fonts", "text_animations",
                "text_presets", "clip_animations", "transitions", "overlay_shapes",
                "beats", "gradients"
            ))
            put("effectFamilies", StudioJson.JsonObj().apply {
                put("video_fx", listOfStrings(VideoFxFamily.entries.filter { it != VideoFxFamily.ALL }.map { it.name }))
                put("camera_fx", listOfStrings(CameraFxFamily.entries.filter { it != CameraFxFamily.ALL }.map { it.name }))
                put("color_fx", listOfStrings(ColorFxFamily.entries.filter { it != ColorFxFamily.ALL }.map { it.name }))
            })
        }
        return McpBoundService.successResult(guide, structured)
    }

    private fun handleGetCatalog(args: StudioJson.JsonObj): StudioJson.JsonObj {
        val category = args.optNullableString("category")?.trim()?.lowercase()
            ?: throw IllegalArgumentException("Parameter 'category' wajib diisi.")
        val family = args.optNullableString("family")?.trim()?.lowercase().orEmpty()
        val query = args.optNullableString("query")?.trim()?.lowercase().orEmpty()
        val offset = args.optLong("offset", 0L).toInt().coerceAtLeast(0)
        val limit = args.optLong("limit", 105L).toInt().coerceIn(1, 120)

        val allItems: List<StudioJson.JsonObj> = when (category) {
            "video_fx" -> StudioEffectCatalog.byCategory(EffectCategory.VIDEO)
                .filter { fx ->
                    (family.isEmpty() || fx.videoFamily.name.lowercase() == family || fx.videoFamily.label.lowercase().contains(family)) &&
                        matchesQuery(query, fx.id, fx.displayName, fx.videoFamily.label)
                }
                .map { fx ->
                    StudioJson.JsonObj().apply {
                        put("id", fx.id)
                        put("name", fx.displayName)
                        put("family", fx.videoFamily.name)
                        put("familyLabel", fx.videoFamily.label)
                    }
                }

            "camera_fx" -> StudioEffectCatalog.byCategory(EffectCategory.CAMERA)
                .filter { fx ->
                    (family.isEmpty() || fx.cameraFamily.name.lowercase() == family || fx.cameraFamily.label.lowercase().contains(family)) &&
                        matchesQuery(query, fx.id, fx.displayName, fx.cameraFamily.label)
                }
                .map { fx ->
                    StudioJson.JsonObj().apply {
                        put("id", fx.id)
                        put("name", fx.displayName)
                        put("family", fx.cameraFamily.name)
                        put("familyLabel", fx.cameraFamily.label)
                    }
                }

            "color_fx" -> StudioEffectCatalog.byCategory(EffectCategory.COLOR)
                .filter { fx ->
                    (family.isEmpty() || fx.colorFamily.name.lowercase() == family || fx.colorFamily.label.lowercase().contains(family)) &&
                        matchesQuery(query, fx.id, fx.displayName, fx.colorFamily.label)
                }
                .map { fx ->
                    StudioJson.JsonObj().apply {
                        put("id", fx.id)
                        put("name", fx.displayName)
                        put("family", fx.colorFamily.name)
                        put("familyLabel", fx.colorFamily.label)
                    }
                }

            "fonts" -> StudioFontCatalog.allFonts
                .filter { matchesQuery(query, it.id, it.displayName) }
                .map { f ->
                    StudioJson.JsonObj().apply {
                        put("id", f.id)
                        put("name", f.displayName)
                        put("letterSpacingSp", f.letterSpacingSp.toDouble())
                        put("sizeScale", f.sizeScale.toDouble())
                    }
                }

            "text_animations" -> StudioAnimationCatalog.allAnimations
                .filter { matchesQuery(query, it.id, it.displayName, it.effect.name) }
                .map { a ->
                    StudioJson.JsonObj().apply {
                        put("id", a.id)
                        put("name", a.displayName)
                    }
                }

            "text_presets" -> TextPresetCatalog.allPresets
                .filter { matchesQuery(query, it.id, it.displayName, it.fontId, it.animationId) }
                .map { p ->
                    StudioJson.JsonObj().apply {
                        put("id", p.id)
                        put("name", p.displayName)
                        put("fontId", p.fontId)
                        put("animationId", p.animationId)
                        put("fillBrushId", p.styleConfig.fillBrushId)
                    }
                }

            "clip_animations" -> ClipAnimType.entries
                .filter { matchesQuery(query, it.id, it.label) }
                .map { c ->
                    StudioJson.JsonObj().apply {
                        put("id", c.id)
                        put("name", c.label)
                    }
                }

            "transitions" -> ClipTransitionType.entries
                .filter { matchesQuery(query, it.id, it.label) }
                .map { t ->
                    StudioJson.JsonObj().apply {
                        put("id", t.id)
                        put("name", t.label)
                    }
                }

            "overlay_shapes" -> OverlayShape.entries
                .filter { matchesQuery(query, it.id, it.label) }
                .map { s ->
                    StudioJson.JsonObj().apply {
                        put("id", s.id)
                        put("name", s.label)
                    }
                }

            "beats" -> BuiltInBeatCatalog.allBeats
                .filter { matchesQuery(query, it.id, it.title, it.subtitle) }
                .map { b ->
                    StudioJson.JsonObj().apply {
                        put("id", b.id)
                        put("name", b.title)
                        put("bpm", b.bpm)
                        put("subtitle", b.subtitle)
                    }
                }

            "gradients" -> {
                val list = mutableListOf(
                    StudioJson.JsonObj().apply {
                        put("id", "solid")
                        put("name", "Warna Solid (fillColorArgb)")
                    }
                )
                TextStylePalette.gradientOptions.forEach { g ->
                    list += StudioJson.JsonObj().apply {
                        put("id", g.id)
                        put("name", g.name)
                    }
                }
                list.filter { matchesQuery(query, it.optString("id"), it.optString("name")) }
            }

            else -> throw IllegalArgumentException("Kategori katalog tidak dikenal: '$category'.")
        }

        val page = if (offset >= allItems.size) {
            emptyList()
        } else {
            allItems.subList(offset, minOf(allItems.size, offset + limit))
        }

        val itemsArr = StudioJson.JsonArr().apply { page.forEach { put(it) } }
        val structured = StudioJson.JsonObj().apply {
            put("category", category)
            put("totalMatched", allItems.size)
            put("offset", offset)
            put("returned", page.size)
            put("hasMore", offset + page.size < allItems.size)
            put("items", itemsArr)
        }
        return McpBoundService.successResult(
            text = "Katalog '$category': mengembalikan ${page.size} dari ${allItems.size} item (offset=$offset).",
            structuredContent = structured
        )
    }

    private suspend fun handleListProjects(context: Context?): StudioJson.JsonObj {
        val active = StudioLiveBridge.getActiveState(context)
        val drafts = StudioLiveBridge.listDraftSummaries(context)
        val arr = StudioJson.JsonArr()
        var includesActive = false
        drafts.forEach { d ->
            val isActive = d.id == active.projectId
            if (isActive) includesActive = true
            arr.put(StudioJson.JsonObj().apply {
                put("projectId", d.id)
                put("title", d.title)
                put("aspectRatio", d.aspectRatio.name)
                put("durationMs", d.durationMs)
                put("updatedAtMs", d.updatedAtMs)
                put("layerSummary", d.layerSummary)
                put("previewText", d.previewText)
                put("isActive", isActive)
            })
        }
        if (!includesActive) {
            arr.put(StudioJson.JsonObj().apply {
                put("projectId", active.projectId)
                put("title", active.title)
                put("aspectRatio", active.snapshot.aspectRatio.name)
                put("durationMs", active.totalDurationMs)
                put("layerSummary", "${active.snapshot.compositionClips.size} klip • ${active.snapshot.textLayers.size} teks • ${active.snapshot.effectClips.size} FX")
                put("previewText", active.snapshot.textLayers.firstOrNull()?.text.orEmpty())
                put("isActive", true)
            })
        }
        val structured = StudioJson.JsonObj().apply {
            put("activeProjectId", active.projectId)
            put("count", arr.length)
            put("projects", arr)
        }
        return McpBoundService.successResult(
            text = "Terdapat ${arr.length} proyek. Proyek aktif: '${active.title}' (${active.projectId}).",
            structuredContent = structured
        )
    }

    private suspend fun handleGetProjectState(
        context: Context?,
        args: StudioJson.JsonObj
    ): StudioJson.JsonObj {
        val requestedId = args.optNullableString("projectId")
        val compact = args.optBoolean("compact", false)
        val state = if (requestedId != null) {
            StudioLiveBridge.loadDraftById(requestedId, context)
                ?: throw IllegalArgumentException("Proyek '$requestedId' tidak ditemukan.")
        } else {
            StudioLiveBridge.getActiveState(context)
        }

        val snapshotToEncode = if (compact) {
            state.snapshot.copy(
                textLayers = state.snapshot.textLayers.map { it.copy(keyframes = emptyList()) },
                overlayLayers = state.snapshot.overlayLayers.map { it.copy(keyframes = emptyList()) },
                effectClips = state.snapshot.effectClips.map { it.copy(keyframes = emptyList()) }
            )
        } else {
            state.snapshot
        }

        val gallerySummary = StudioJson.JsonArr().apply {
            state.snapshot.compositionClips
                .filter { it.mediaType == CompositionMediaType.IMAGE || it.mediaType == CompositionMediaType.VIDEO }
                .forEach { clip ->
                    put(StudioJson.JsonObj().apply {
                        put("clipId", clip.id)
                        put("label", clip.label)
                        put("mediaType", clip.mediaType.name)
                        put("mediaPath", clip.mediaPath)
                        put("startMs", clip.startMs)
                        put("endMs", clip.endMs)
                    })
                }
        }

        val blueprintObj = StudioJson.JsonObj().apply {
            put("schemaVersion", StudioAiBlueprintKit.SCHEMA_VERSION)
            put("engine", "FROCKSMOTION")
            put("title", state.title)
            put("snapshot", StudioSnapshotCodec.encodeToJsonObject(snapshotToEncode))
        }

        val structured = StudioJson.JsonObj().apply {
            put("projectId", state.projectId)
            put("title", state.title)
            put("isLiveUiAttached", state.isLiveUiAttached)
            put("currentTimeMs", state.currentTimeMs)
            put("totalDurationMs", state.totalDurationMs)
            put("galleryClipsSummary", gallerySummary)
            put("blueprint", blueprintObj)
        }

        return McpBoundService.successResult(
            text = "Status proyek '${state.title}' (${state.projectId}): ${state.snapshot.compositionClips.size} klip (${gallerySummary.length} klip galeri), ${state.snapshot.textLayers.size} teks, ${state.snapshot.effectClips.size} efek, ${state.snapshot.overlayLayers.size} overlay, ${state.snapshot.audioClips.size} audio.",
            structuredContent = structured
        )
    }

    private suspend fun handleCreateProject(
        context: Context?,
        args: StudioJson.JsonObj
    ): StudioJson.JsonObj {
        val blueprintObj = args.optJsonObj("blueprint")
        val requestedTitle = args.optNullableString("title")
        val starterTemplate = args.optNullableString("starterTemplate")?.lowercase() ?: "empty"
        val requestedRatio = args.optNullableString("aspectRatio")?.let { raw ->
            runCatching { AspectRatioPreset.valueOf(raw) }.getOrNull()
                ?: throw IllegalArgumentException("aspectRatio tidak valid: $raw")
        }

        val targetSnapshot: StudioSnapshot
        val targetTitle: String

        if (blueprintObj != null) {
            val decoded = StudioAiBlueprintKit.decodeFromJsonObject(blueprintObj).getOrElse {
                throw IllegalArgumentException(it.message ?: "Blueprint tidak valid.")
            }
            targetSnapshot = if (requestedRatio != null) {
                decoded.snapshot.copy(aspectRatio = requestedRatio)
            } else {
                decoded.snapshot
            }
            targetTitle = requestedTitle ?: decoded.title ?: "AI Komposisi"
        } else if (starterTemplate == "neon_velocity") {
            val decoded = StudioAiBlueprintKit.decodeBlueprint(
                StudioAiBlueprintKit.createStarterExampleBlueprintJson()
            ).getOrThrow()
            targetSnapshot = if (requestedRatio != null) {
                decoded.snapshot.copy(aspectRatio = requestedRatio)
            } else {
                decoded.snapshot
            }
            targetTitle = requestedTitle ?: "Neon Velocity"
        } else {
            targetSnapshot = StudioSnapshot(aspectRatio = requestedRatio ?: AspectRatioPreset.LANDSCAPE_16_9)
            targetTitle = requestedTitle ?: "Komposisi Baru"
        }

        val summary = StudioLiveBridge.applyBlueprint(
            snapshot = targetSnapshot,
            title = targetTitle,
            asNewProject = true,
            context = context
        )
        val activeAfter = StudioLiveBridge.getActiveState(context)

        val structured = StudioJson.JsonObj().apply {
            put("projectId", activeAfter.projectId)
            put("title", activeAfter.title)
            put("aspectRatio", summary.aspectRatio.name)
            put("durationMs", summary.durationMs)
            put("clipCount", summary.clipCount)
            put("textCount", summary.textCount)
            put("effectCount", summary.effectCount)
        }
        return McpBoundService.successResult(
            text = "Proyek baru '${activeAfter.title}' (${activeAfter.projectId}) dibuat dan dibuka.",
            structuredContent = structured
        )
    }

    private suspend fun handleOpenProject(
        context: Context?,
        args: StudioJson.JsonObj
    ): StudioJson.JsonObj {
        val projectId = args.optNullableString("projectId")
            ?: throw IllegalArgumentException("projectId wajib diisi.")
        val opened = StudioLiveBridge.openProject(projectId, context)
            ?: throw IllegalArgumentException("Proyek '$projectId' tidak ditemukan.")

        val structured = StudioJson.JsonObj().apply {
            put("projectId", opened.projectId)
            put("title", opened.title)
            put("aspectRatio", opened.snapshot.aspectRatio.name)
            put("durationMs", opened.totalDurationMs)
            put("isLiveUiAttached", opened.isLiveUiAttached)
        }
        return McpBoundService.successResult(
            text = "Proyek '${opened.title}' (${opened.projectId}) dibuka.",
            structuredContent = structured
        )
    }

    private suspend fun handleApplyBlueprint(
        context: Context?,
        args: StudioJson.JsonObj
    ): StudioJson.JsonObj {
        val blueprintObj = args.optJsonObj("blueprint")
            ?: throw IllegalArgumentException("Objek 'blueprint' wajib diisi.")
        val asNewProject = args.optBoolean("asNewProject", false)

        val decoded = StudioAiBlueprintKit.decodeFromJsonObject(blueprintObj).getOrElse {
            throw IllegalArgumentException(it.message ?: "Blueprint tidak valid.")
        }
        val summary = StudioLiveBridge.applyBlueprint(
            snapshot = decoded.snapshot,
            title = decoded.title,
            asNewProject = asNewProject,
            context = context
        )
        val activeAfter = StudioLiveBridge.getActiveState(context)

        val structured = StudioJson.JsonObj().apply {
            put("projectId", activeAfter.projectId)
            put("title", activeAfter.title)
            put("asNewProject", asNewProject)
            put("aspectRatio", summary.aspectRatio.name)
            put("durationMs", summary.durationMs)
            put("clipCount", summary.clipCount)
            put("textCount", summary.textCount)
            put("effectCount", summary.effectCount)
            put("overlayCount", summary.overlayCount)
            put("audioCount", summary.audioCount)
        }
        return McpBoundService.successResult(
            text = "Blueprint diterapkan ke '${activeAfter.title}' (${summary.clipCount} klip, ${summary.textCount} teks, ${summary.effectCount} efek).",
            structuredContent = structured
        )
    }

    private suspend fun handlePatchTimeline(
        context: Context?,
        args: StudioJson.JsonObj
    ): StudioJson.JsonObj {
        val action = args.optNullableString("action")?.trim()
            ?: throw IllegalArgumentException("Parameter 'action' wajib diisi.")
        val payload = args.optJsonObj("payload")
            ?: throw IllegalArgumentException("Parameter 'payload' bertipe object wajib diisi.")

        if (action == "seek") {
            val timeMs = payload.optLong("timeMs", 0L).coerceAtLeast(0L)
            val state = StudioLiveBridge.seekTo(timeMs, context)
            val structured = StudioJson.JsonObj().apply {
                put("projectId", state.projectId)
                put("currentTimeMs", state.currentTimeMs)
                put("totalDurationMs", state.totalDurationMs)
            }
            return McpBoundService.successResult(
                text = "Playhead dipindahkan ke ${state.currentTimeMs} ms.",
                structuredContent = structured
            )
        }

        var patchMessage = "Timeline diperbarui."
        val updatedState = StudioLiveBridge.mutateCurrentProject(context = context) { snap ->
            val (nextSnap, msg) = FrocksmotionMcpPatchHelper.applyPatch(snap, action, payload)
            patchMessage = msg
            nextSnap
        }

        val structured = StudioJson.JsonObj().apply {
            put("projectId", updatedState.projectId)
            put("title", updatedState.title)
            put("action", action)
            put("totalDurationMs", updatedState.totalDurationMs)
            put("clipCount", updatedState.snapshot.compositionClips.size)
            put("textCount", updatedState.snapshot.textLayers.size)
            put("effectCount", updatedState.snapshot.effectClips.size)
            put("overlayCount", updatedState.snapshot.overlayLayers.size)
            put("audioCount", updatedState.snapshot.audioClips.size)
        }
        return McpBoundService.successResult(
            text = patchMessage,
            structuredContent = structured
        )
    }

    private suspend fun handleExportVideo(
        context: Context?,
        callerPackages: List<String>,
        args: StudioJson.JsonObj
    ): StudioJson.JsonObj {
        val appContext = context
            ?: return McpBoundService.errorResult("UNAVAILABLE", "Context aplikasi tidak tersedia untuk merender video.")

        val resolution = when (args.optNullableString("resolution")?.trim()?.lowercase()) {
            "720p" -> ExportResolution.RES_720
            "1080p", null -> ExportResolution.RES_1080
            else -> throw IllegalArgumentException("Resolusi harus '720p' atau '1080p'.")
        }
        val fps = when (args.optNullableString("fps")?.trim()) {
            "60" -> ExportFps.FPS_60
            "30", null -> ExportFps.FPS_30
            else -> throw IllegalArgumentException("FPS harus '30' atau '60'.")
        }

        val active = StudioLiveBridge.getActiveState(appContext)
        val coroutineCtx = currentCoroutineContext()
        val outcome = StudioVideoExporter.exportToMp4(
            context = appContext,
            snapshot = active.snapshot,
            totalDurationMs = active.totalDurationMs,
            resolution = resolution,
            fps = fps,
            onFrameProgress = { _, _ ->
                coroutineCtx.ensureActive()
            }
        )

        val outFile = File(outcome.outputFilePath)
        val contentUri = FileProvider.getUriForFile(
            appContext,
            "${appContext.packageName}.fileprovider",
            outFile
        )
        callerPackages.forEach { pkg ->
            runCatching {
                appContext.grantUriPermission(
                    pkg,
                    contentUri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
        }

        val resourceLink = StudioJson.JsonObj().apply {
            put("type", "resource_link")
            put("uri", contentUri.toString())
            put("name", outcome.displayName)
            put("mimeType", "video/mp4")
        }

        val (w, h) = active.snapshot.aspectRatio.dimensions(resolution)
        val structured = StudioJson.JsonObj().apply {
            put("projectId", active.projectId)
            put("title", active.title)
            put("displayName", outcome.displayName)
            put("contentUri", contentUri.toString())
            put("resolution", resolution.label)
            put("width", w)
            put("height", h)
            put("fps", fps.fps)
            put("durationMs", active.totalDurationMs)
        }
        return McpBoundService.successResult(
            text = "Ekspor MP4 selesai: ${outcome.displayName} (${w}x${h}, ${fps.fps} FPS).",
            structuredContent = structured,
            resourceLinks = listOf(resourceLink)
        )
    }

    private fun matchesQuery(query: String, vararg fields: String): Boolean {
        if (query.isEmpty()) return true
        return fields.any { it.lowercase().contains(query) }
    }

    private fun listOfStrings(vararg values: String): StudioJson.JsonArr =
        StudioJson.JsonArr().apply { values.forEach { put(it) } }

    private fun listOfStrings(values: List<String>): StudioJson.JsonArr =
        StudioJson.JsonArr().apply { values.forEach { put(it) } }
}
