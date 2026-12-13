package com.example

import com.example.mcp.FrocksmotionMcpSchemas
import com.example.mcp.FrocksmotionMcpToolEngine
import com.example.mcp.McpBoundService
import com.example.studio.AspectRatioPreset
import com.example.studio.AudioClip
import com.example.studio.BuiltInBeatCatalog
import com.example.studio.ClipAnimSlotMode
import com.example.studio.ClipAnimType
import com.example.studio.ClipMotionHelper
import com.example.studio.ClipTransitionType
import com.example.studio.CompositionClip
import com.example.studio.CompositionMediaType
import com.example.studio.EffectCategory
import com.example.studio.EffectClip
import com.example.studio.EffectKeyframe
import com.example.studio.EffectTarget
import com.example.studio.ImportedMediaResult
import com.example.studio.OverlayShape
import com.example.studio.StudioAiBlueprintKit
import com.example.studio.StudioAnimationCatalog
import com.example.studio.StudioEffectCatalog
import com.example.studio.StudioFontCatalog
import com.example.studio.StudioViewModel
import com.example.studio.TextPresetCatalog
import com.example.studio.TimelineSelectionType
import com.example.studio.data.StudioJson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class EffectFeaturesUnitTest {

    @Test
    fun `effect clip fade in and fade out modulates intensity smoothly`() {
        val fx = StudioEffectCatalog.byCategory(EffectCategory.COLOR).first()
        val clip = EffectClip(
            id = "fx_1",
            effect = fx,
            startMs = 1_000L,
            endMs = 5_000L,
            intensity = 0.8f,
            fadeInMs = 1_000L,
            fadeOutMs = 1_000L
        )
        assertEquals(0f, clip.resolveIntensityAt(1_000L), 0.001f)
        assertEquals(0.4f, clip.resolveIntensityAt(1_500L), 0.001f)
        assertEquals(0.8f, clip.resolveIntensityAt(3_000L), 0.001f)
        assertEquals(0.4f, clip.resolveIntensityAt(4_500L), 0.001f)
        assertEquals(0f, clip.resolveIntensityAt(5_000L), 0.001f)
    }

    @Test
    fun `effect clip keyframe interpolation combines with fade envelope`() {
        val fx = StudioEffectCatalog.byCategory(EffectCategory.VIDEO).first()
        val clip = EffectClip(
            id = "fx_2",
            effect = fx,
            startMs = 0L,
            endMs = 4_000L,
            intensity = 0.5f,
            keyframes = listOf(
                EffectKeyframe("kf1", 0L, 0.2f),
                EffectKeyframe("kf2", 2_000L, 1.0f),
                EffectKeyframe("kf3", 4_000L, 0.0f)
            )
        )
        assertEquals(0.2f, clip.resolveIntensityAt(0L), 0.001f)
        assertEquals(0.6f, clip.resolveIntensityAt(1_000L), 0.001f)
        assertEquals(1.0f, clip.resolveIntensityAt(2_000L), 0.001f)
        assertEquals(0.5f, clip.resolveIntensityAt(3_000L), 0.001f)
    }

    @Test
    fun `viewmodel handles favorites target duplicate fade and effect keyframes`() {
        val vm = StudioViewModel()
        val fx = StudioEffectCatalog.byCategory(EffectCategory.CAMERA).first()

        vm.toggleFavoriteEffect(fx.id)
        assertTrue(fx.id in vm.uiState.value.favoriteEffectIds)
        vm.toggleFavoriteEffect(fx.id)
        assertFalse(fx.id in vm.uiState.value.favoriteEffectIds)

        vm.applyOrAddEffect(fx)
        val added = vm.uiState.value.snapshot.selectedEffectClip!!
        vm.updateTimelineClipLive(TimelineSelectionType.EFFECT, added.id, 0L, 4_000L)
        vm.commitTimelineClipChange()

        vm.updateEffectTarget(EffectTarget.TEXT)
        assertEquals(EffectTarget.TEXT, vm.uiState.value.snapshot.selectedEffectClip?.target)

        vm.seekTo(1_000L)
        vm.toggleSelectedEffectKeyframeAtPlayhead()
        vm.updateEffectAdjustments(0.95f, 1.5f, 500L, 700L, commitHistory = true)

        val adjusted = vm.uiState.value.snapshot.selectedEffectClip!!
        assertEquals(1, adjusted.keyframes.size)
        assertEquals(0.95f, adjusted.keyframes.first().intensity, 0.001f)
        assertEquals(500L, adjusted.fadeInMs)
        assertEquals(700L, adjusted.fadeOutMs)

        vm.duplicateSelectedEffectClip()
        assertEquals(2, vm.uiState.value.snapshot.effectClips.size)
        val duplicated = vm.uiState.value.snapshot.selectedEffectClip!!
        assertEquals(4_000L, duplicated.startMs)
        assertEquals(8_000L, duplicated.endMs)
        assertEquals(EffectTarget.TEXT, duplicated.target)
        assertEquals(5_000L, duplicated.keyframes.first().timeMs)
    }

    @Test
    fun `all text presets resolve to exact matching font and animation catalog entries`() {
        val fontIds = StudioFontCatalog.allFonts.map { it.id }.toSet()
        val animIds = StudioAnimationCatalog.allAnimations.map { it.id }.toSet()

        TextPresetCatalog.allPresets.forEach { preset ->
            assertTrue("Missing fontId '${preset.fontId}' for preset '${preset.id}'", preset.fontId in fontIds)
            assertTrue("Missing animationId '${preset.animationId}' for preset '${preset.id}'", preset.animationId in animIds)
            assertEquals(preset.fontId, TextPresetCatalog.resolveFont(preset).id)
            assertEquals(preset.animationId, TextPresetCatalog.resolveAnimation(preset).id)
        }
    }

    @Test
    fun `audio clip resolves fade envelope and mute correctly`() {
        val clip = AudioClip(
            id = "aud_1",
            title = "Beat",
            startMs = 0L,
            endMs = 4_000L,
            volume = 0.8f,
            fadeInMs = 1_000L,
            fadeOutMs = 1_000L,
            muted = false
        )
        assertEquals(0f, clip.resolveGainAt(0L), 0.001f)
        assertEquals(0.4f, clip.resolveGainAt(500L), 0.001f)
        assertEquals(0.8f, clip.resolveGainAt(2_000L), 0.001f)
        assertEquals(0.4f, clip.resolveGainAt(3_500L), 0.001f)
        assertEquals(0f, clip.resolveGainAt(4_000L), 0.001f)
        assertEquals(0f, clip.copy(muted = true).resolveGainAt(2_000L), 0.001f)
    }

    @Test
    fun `clip motion helper resolves in out animations and split transition window`() {
        val inMotion = ClipMotionHelper.resolveClipMotion(
            timeMs = 0L,
            startMs = 0L,
            endMs = 5_000L,
            inAnim = ClipAnimType.FADE,
            outAnim = ClipAnimType.ZOOM_OUT,
            inDurationMs = 1_000L,
            outDurationMs = 1_000L
        )
        assertEquals(0f, inMotion.alpha, 0.001f)

        val midMotion = ClipMotionHelper.resolveClipMotion(
            timeMs = 2_500L,
            startMs = 0L,
            endMs = 5_000L,
            inAnim = ClipAnimType.FADE,
            outAnim = ClipAnimType.ZOOM_OUT,
            inDurationMs = 1_000L,
            outDurationMs = 1_000L
        )
        assertEquals(1f, midMotion.alpha, 0.001f)
        assertEquals(1f, midMotion.scale, 0.001f)

        val clips = listOf(
            CompositionClip(
                id = "c1",
                startMs = 0L,
                endMs = 5_000L,
                transitionOut = ClipTransitionType.CROSS_DISSOLVE,
                transitionDurationMs = 1_000L
            ),
            CompositionClip(id = "c2", startMs = 5_000L, endMs = 10_000L)
        )
        val activeTr = ClipMotionHelper.resolveActiveTransition(clips, 5_000L)
        assertNotNull(activeTr)
        assertEquals(ClipTransitionType.CROSS_DISSOLVE, activeTr!!.type)
        assertEquals(0.5f, activeTr.progress, 0.01f)
        assertNull(ClipMotionHelper.resolveActiveTransition(clips, 1_000L))
    }

    @Test
    fun `viewmodel supports overlay stickers audio tracks backdrop gradient clip anims and split transition`() {
        val vm = StudioViewModel()

        // Composition backdrop + split + transition + clip anim
        vm.applyClipBackdropGradient(0xFF112233, 0xFF223344, 0xFF00E5FF)
        assertEquals(CompositionMediaType.COLOR, vm.uiState.value.snapshot.selectedCompositionClip.mediaType)
        vm.selectCompositionClip("comp_1")
        vm.seekTo(4_000L)
        vm.splitSelectedAtPlayhead()
        assertEquals(2, vm.uiState.value.snapshot.compositionClips.size)

        vm.applyClipTransition("comp_1", ClipTransitionType.FLASH_WHITE)
        assertEquals(ClipTransitionType.FLASH_WHITE, vm.uiState.value.snapshot.compositionClips.first().transitionOut)

        vm.selectClipAnimSlot(ClipAnimSlotMode.IN)
        vm.applyClipAnimation(ClipAnimType.BOUNCE_IN)
        assertEquals(ClipAnimType.BOUNCE_IN, vm.uiState.value.snapshot.selectedCompositionClip.inAnim)

        // Overlay sticker + opacity + keyframe
        vm.addStickerOverlay(OverlayShape.STAR)
        assertEquals(1, vm.uiState.value.snapshot.overlayLayers.size)
        vm.updateOverlayOpacity(0.6f, commitHistory = true)
        assertEquals(0.6f, vm.uiState.value.snapshot.selectedOverlayLayer!!.opacity, 0.001f)
        vm.seekTo(5_000L)
        vm.toggleKeyframeAtPlayhead()
        assertEquals(1, vm.uiState.value.snapshot.selectedOverlayLayer!!.keyframes.size)

        // Built-in audio beat track + duplicate + delete
        val beat = BuiltInBeatCatalog.allBeats.first()
        vm.addBuiltInAudioClip(beat, "/tmp/test_beat.wav")
        assertEquals(1, vm.uiState.value.snapshot.audioClips.size)
        vm.duplicateSelectedAudioClip()
        assertEquals(2, vm.uiState.value.snapshot.audioClips.size)
        vm.deleteSelectedAudioClip()
        assertEquals(1, vm.uiState.value.snapshot.audioClips.size)
        assertTrue(vm.uiState.value.canUndo)
    }

    @Test
    fun `fullset AI spec enumerates every effect font animation preset shape and beat`() {
        val spec = StudioAiBlueprintKit.buildFullsetAiSpec(snapshot = null, projectTitle = null)

        StudioEffectCatalog.allEffects.forEach { fx ->
            assertTrue("Missing effect id '${fx.id}' in spec", "`${fx.id}`" in spec)
        }
        StudioFontCatalog.allFonts.forEach { font ->
            assertTrue("Missing font id '${font.id}' in spec", "`${font.id}`" in spec)
        }
        StudioAnimationCatalog.allAnimations.forEach { anim ->
            assertTrue("Missing animation id '${anim.id}' in spec", "`${anim.id}`" in spec)
        }
        TextPresetCatalog.allPresets.forEach { preset ->
            assertTrue("Missing preset id '${preset.id}' in spec", "`${preset.id}`" in spec)
        }
        OverlayShape.entries.forEach { shape ->
            assertTrue("Missing overlay shape '${shape.id}' in spec", "`${shape.id}`" in spec)
        }
        ClipAnimType.entries.forEach { anim ->
            assertTrue("Missing clip anim '${anim.id}' in spec", "`${anim.id}`" in spec)
        }
        ClipTransitionType.entries.forEach { tr ->
            assertTrue("Missing clip transition '${tr.id}' in spec", "`${tr.id}`" in spec)
        }
        BuiltInBeatCatalog.allBeats.forEach { beat ->
            assertTrue("Missing built-in beat '${beat.id}' in spec", "`${beat.id}`" in spec)
        }

        val starterJson = StudioAiBlueprintKit.createStarterExampleBlueprintJson()
        val decodedStarter = StudioAiBlueprintKit.decodeBlueprint(starterJson)
        assertTrue(decodedStarter.isSuccess)
        val starter = decodedStarter.getOrThrow()
        assertEquals(AspectRatioPreset.PORTRAIT_9_16, starter.snapshot.aspectRatio)
        assertEquals(2, starter.snapshot.compositionClips.size)
        assertEquals(3, starter.snapshot.effectClips.size)
    }

    @Test
    fun `blueprint decoder strips markdown fences parses hex colors and imports into viewmodel with undo`() = runTest {
        val fencedInput = """
            Berikut JSON hasil edit untuk FROCKSMOTION:
            ```json
            {
              "schemaVersion": 1,
              "engine": "FROCKSMOTION",
              "title": "Cyber Intro",
              "snapshot": {
                "aspectRatio": "CINEMATIC",
                "compositionClips": [
                  {
                    "id": "c_ai_1",
                    "label": "Intro Scene",
                    "startMs": 0,
                    "endMs": 6000,
                    "mediaType": "COLOR",
                    "bgColorArgb": "#090A0F",
                    "bgEndColorArgb": "#1D1042",
                    "accentArgb": "#00E5FF",
                    "inAnim": "zoom_in",
                    "transitionOut": "glitch_cut"
                  }
                ],
                "textLayers": [
                  {
                    "id": "t_ai_1",
                    "text": "REMOTION STYLE",
                    "fontId": "orbitron",
                    "inAnimId": "cyber_glitch",
                    "startMs": 0,
                    "endMs": 6000,
                    "style": {
                      "fillColorArgb": "#00E5FF",
                      "glowColorArgb": "#80FF3D6B",
                      "glowRadiusDp": 12
                    }
                  }
                ],
                "effectClips": [
                  {
                    "id": "fx_ai_1",
                    "effectId": "dolly_zoom",
                    "startMs": 0,
                    "endMs": 6000,
                    "intensity": 0.75,
                    "target": "ALL"
                  }
                ]
              }
            }
            ```
        """.trimIndent()

        val vm = StudioViewModel()
        vm.openStudio()
        val originalText = vm.uiState.value.snapshot.textLayers.first().text

        val importResult = vm.importAiBlueprint(fencedInput, asNewProject = false, context = null)
        assertTrue(importResult.isSuccess)
        val summary = importResult.getOrThrow()
        assertEquals(AspectRatioPreset.CINEMATIC, summary.aspectRatio)
        assertEquals("Cyber Intro", vm.uiState.value.currentProjectTitle)
        assertEquals("REMOTION STYLE", vm.uiState.value.snapshot.textLayers.first().text)
        assertEquals("dolly_zoom", vm.uiState.value.snapshot.effectClips.first().effect.id)
        assertEquals(0xFF00E5FFL, vm.uiState.value.snapshot.textLayers.first().styleConfig.fillColorArgb)
        assertEquals(0x80FF3D6BL, vm.uiState.value.snapshot.textLayers.first().styleConfig.glowColorArgb)

        assertTrue(vm.uiState.value.canUndo)
        vm.undo()
        assertEquals(originalText, vm.uiState.value.snapshot.textLayers.first().text)
    }

    @Test
    fun `mcp tool descriptors obey contract v1 naming size and schema rules`() = runTest {
        val descriptors = FrocksmotionMcpSchemas.buildToolDescriptors().apply {
            put("contractVersion", McpBoundService.CONTRACT_VERSION)
        }
        val encoded = descriptors.toJsonString()
        val utf8Bytes = encoded.toByteArray(Charsets.UTF_8).size
        assertTrue("listTools() exceeded 64 KiB: $utf8Bytes", utf8Bytes <= McpBoundService.MAX_LIST_TOOLS_BYTES)
        assertFalse("Schema must not contain JSON \$ref", encoded.contains("\"\$ref\""))

        val tools = descriptors.optJsonArr("tools")
        assertNotNull(tools)
        val regex = Regex("^[a-z][a-z0-9_-]{0,63}$")
        val seenNames = mutableSetOf<String>()
        for (i in 0 until tools!!.length) {
            val tool = tools.optJsonObj(i)!!
            val name = tool.optString("name")
            assertTrue("Invalid tool name '$name'", regex.matches(name))
            assertFalse("Tool name must not include connector prefix: $name", name.startsWith("frocksmotion_"))
            assertTrue("Duplicate tool name: $name", seenNames.add(name))
            val schema = tool.optJsonObj("inputSchema")
            assertNotNull("Missing inputSchema on $name", schema)
            assertEquals("object", schema!!.optString("type"))
        }
        assertTrue(seenNames.containsAll(listOf("ping", "get_schema_overview", "get_catalog", "get_project_state", "patch_timeline", "export_video")))
    }

    @Test
    fun `mcp catalogs fit under binder result limit and return expected ids`() = runTest {
        val categories = listOf(
            "video_fx", "camera_fx", "color_fx", "fonts", "text_animations",
            "text_presets", "clip_animations", "transitions", "overlay_shapes", "beats", "gradients"
        )
        categories.forEach { cat ->
            val args = StudioJson.JsonObj().apply {
                put("category", cat)
                put("limit", 120)
            }
            val result = FrocksmotionMcpToolEngine.executeTool(
                context = null,
                callerPackages = emptyList(),
                toolName = "get_catalog",
                arguments = args
            )
            assertFalse(result.optBoolean("isError", true))
            val bytes = result.toJsonString().toByteArray(Charsets.UTF_8).size
            assertTrue("Catalog '$cat' exceeded Binder limit ($bytes)", bytes < 64 * 1024)
            val items = result.optJsonObj("structuredContent")?.optJsonArr("items")
            assertNotNull(items)
            assertTrue("Catalog '$cat' should not be empty", items!!.length > 0)
        }

        val dollySearch = FrocksmotionMcpToolEngine.executeTool(
            context = null,
            callerPackages = emptyList(),
            toolName = "get_catalog",
            arguments = StudioJson.JsonObj().apply {
                put("category", "camera_fx")
                put("query", "dolly_zoom")
            }
        )
        val matchedItems = dollySearch.optJsonObj("structuredContent")!!.optJsonArr("items")!!
        assertEquals(1, matchedItems.length)
        assertEquals("dolly_zoom", matchedItems.optJsonObj(0)!!.optString("id"))
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `mcp engine sees live gallery clips mutates timeline with undo and rejects unknown tool`() = runTest {
        val mainDispatcher = UnconfinedTestDispatcher(testScheduler)
        Dispatchers.setMain(mainDispatcher)
        try {
            val vm = StudioViewModel()
            vm.openStudio()
            vm.importCompositionMedia(
                result = ImportedMediaResult(
                    filePath = "/storage/emulated/0/Movies/gallery_clip.mp4",
                    displayName = "Klip Galeri",
                    isVideo = true,
                    durationMs = 5_000L
                ),
                append = true
            )

            // 1. ping detects attached UI + gallery clip count
            val ping = FrocksmotionMcpToolEngine.executeTool(
                context = null,
                callerPackages = emptyList(),
                toolName = "ping",
                arguments = StudioJson.JsonObj()
            )
            assertFalse(ping.optBoolean("isError", true))
            val pingActive = ping.optJsonObj("structuredContent")!!.optJsonObj("activeProject")!!
            assertEquals(1, pingActive.optLong("galleryClipsCount"))

            // 2. get_project_state reports exact gallery mediaPath to external AI
            val stateRes = FrocksmotionMcpToolEngine.executeTool(
                context = null,
                callerPackages = emptyList(),
                toolName = "get_project_state",
                arguments = StudioJson.JsonObj()
            )
            val gallerySummary = stateRes.optJsonObj("structuredContent")!!.optJsonArr("galleryClipsSummary")!!
            assertEquals(1, gallerySummary.length)
            val galleryClipObj = gallerySummary.optJsonObj(0)!!
            val galleryClipId = galleryClipObj.optString("clipId")
            assertEquals("VIDEO", galleryClipObj.optString("mediaType"))
            assertEquals("/storage/emulated/0/Movies/gallery_clip.mp4", galleryClipObj.optString("mediaPath"))

            // 3. patch_timeline update_clip preserves gallery mediaPath while changing animation & transition
            val updateClipRes = FrocksmotionMcpToolEngine.executeTool(
                context = null,
                callerPackages = emptyList(),
                toolName = "patch_timeline",
                arguments = StudioJson.JsonObj().apply {
                    put("action", "update_clip")
                    put("payload", StudioJson.JsonObj().apply {
                        put("clipId", galleryClipId)
                        put("inAnim", "zoom_in")
                        put("transitionOut", "glitch_cut")
                    })
                }
            )
            assertFalse(updateClipRes.optBoolean("isError", true))
            val updatedGalleryClip = vm.uiState.value.snapshot.compositionClips.first { it.id == galleryClipId }
            assertEquals("/storage/emulated/0/Movies/gallery_clip.mp4", updatedGalleryClip.mediaPath)
            assertEquals(CompositionMediaType.VIDEO, updatedGalleryClip.mediaType)
            assertEquals(ClipAnimType.ZOOM_IN, updatedGalleryClip.inAnim)
            assertEquals(ClipTransitionType.GLITCH_CUT, updatedGalleryClip.transitionOut)

            // 4. patch_timeline upsert_effect + upsert_text updates StudioViewModel live with Undo support
            val fxRes = FrocksmotionMcpToolEngine.executeTool(
                context = null,
                callerPackages = emptyList(),
                toolName = "patch_timeline",
                arguments = StudioJson.JsonObj().apply {
                    put("action", "upsert_effect")
                    put("payload", StudioJson.JsonObj().apply {
                        put("id", "fx_mcp_1")
                        put("effectId", "dolly_zoom")
                        put("startMs", 0)
                        put("endMs", 5000)
                        put("intensity", 0.8)
                        put("target", "ALL")
                    })
                }
            )
            assertFalse(fxRes.optBoolean("isError", true))
            assertEquals("dolly_zoom", vm.uiState.value.snapshot.effectClips.first().effect.id)

            assertTrue(vm.uiState.value.canUndo)
            vm.undo()
            assertTrue(vm.uiState.value.snapshot.effectClips.isEmpty())

            // 5. Unknown tool returns contract-compliant TOOL_NOT_FOUND error
            val errRes = FrocksmotionMcpToolEngine.executeTool(
                context = null,
                callerPackages = emptyList(),
                toolName = "non_existent_tool",
                arguments = StudioJson.JsonObj()
            )
            assertTrue(errRes.optBoolean("isError", false))
            assertEquals("TOOL_NOT_FOUND", errRes.optJsonObj("error")!!.optString("code"))
        } finally {
            Dispatchers.resetMain()
        }
    }
}

