package com.example.studio

import com.example.studio.data.StudioJson
import com.example.studio.data.StudioSnapshotCodec

data class DecodedAiBlueprint(
    val title: String?,
    val snapshot: StudioSnapshot
)

data class BlueprintSummary(
    val title: String?,
    val aspectRatio: AspectRatioPreset,
    val durationMs: Long,
    val clipCount: Int,
    val textCount: Int,
    val effectCount: Int,
    val overlayCount: Int,
    val audioCount: Int
)

object StudioAiBlueprintKit {

    const val SCHEMA_VERSION = 1

    fun summarize(decoded: DecodedAiBlueprint): BlueprintSummary {
        val snap = decoded.snapshot
        val maxComp = snap.compositionClips.maxOfOrNull { it.endMs } ?: 0L
        val maxText = snap.textLayers.maxOfOrNull { it.endMs } ?: 0L
        val maxOv = snap.overlayLayers.maxOfOrNull { it.endMs } ?: 0L
        val maxAud = snap.audioClips.maxOfOrNull { it.endMs } ?: 0L
        val maxFx = snap.effectClips.maxOfOrNull { it.endMs } ?: 0L
        val duration = maxOf(10_000L, maxComp, maxText, maxOv, maxAud, maxFx)
        return BlueprintSummary(
            title = decoded.title,
            aspectRatio = snap.aspectRatio,
            durationMs = duration,
            clipCount = snap.compositionClips.size,
            textCount = snap.textLayers.size,
            effectCount = snap.effectClips.size,
            overlayCount = snap.overlayLayers.size,
            audioCount = snap.audioClips.size
        )
    }

    fun encodeBlueprint(
        title: String,
        snapshot: StudioSnapshot,
        pretty: Boolean = true
    ): String {
        val root = StudioJson.JsonObj().apply {
            put("schemaVersion", SCHEMA_VERSION)
            put("engine", "FROCKSMOTION")
            put("title", title)
            put("snapshot", StudioSnapshotCodec.encodeToJsonObject(snapshot))
        }
        return if (pretty) root.toJsonString(indentSpaces = 2) else root.toJsonString()
    }

    fun decodeBlueprint(rawInput: String): Result<DecodedAiBlueprint> {
        val cleaned = extractJsonObjectText(rawInput)
            ?: return Result.failure(IllegalArgumentException("Tidak ditemukan objek JSON ({ ... }) di teks."))

        val root = runCatching { StudioJson.parseObject(cleaned) }.getOrElse { err ->
            return Result.failure(IllegalArgumentException("JSON tidak valid: ${err.message ?: "kesalahan sintaks"}"))
        }

        return decodeFromJsonObject(root)
    }

    fun decodeFromJsonObject(root: StudioJson.JsonObj): Result<DecodedAiBlueprint> {
        val explicitTitle = root.optString("title")
            .takeIf { it.isNotBlank() && it != "null" }
            ?: root.optString("projectTitle").takeIf { it.isNotBlank() && it != "null" }

        val snapshotObj = root.optJsonObj("snapshot") ?: root
        val hasRecognizedTrack = snapshotObj.has("compositionClips") ||
            snapshotObj.has("textLayers") ||
            snapshotObj.has("effectClips") ||
            snapshotObj.has("overlayLayers") ||
            snapshotObj.has("audioClips") ||
            snapshotObj.has("aspectRatio")

        if (!hasRecognizedTrack) {
            return Result.failure(
                IllegalArgumentException("JSON valid tetapi bukan blueprint FROCKSMOTION (field snapshot/track tidak ditemukan).")
            )
        }

        val snapshot = StudioSnapshotCodec.decodeFromJsonObject(snapshotObj)
            ?: return Result.failure(IllegalArgumentException("Gagal memetakan struktur blueprint ke Studio."))

        return Result.success(DecodedAiBlueprint(title = explicitTitle, snapshot = snapshot))
    }

    internal fun extractJsonObjectText(rawInput: String): String? {
        var text = rawInput.trim().removePrefix("\uFEFF")
        if (text.isEmpty()) return null

        // Prefer content inside markdown ```json ... ``` or ``` ... ``` block if present
        val fenceRegex = Regex("```(?:json|JSON)?\\s*\\R([\\s\\S]*?)```")
        val fenceMatch = fenceRegex.find(text)
        if (fenceMatch != null) {
            text = fenceMatch.groupValues[1].trim()
        }

        val firstBrace = text.indexOf('{')
        val lastBrace = text.lastIndexOf('}')
        if (firstBrace < 0 || lastBrace <= firstBrace) return null
        return text.substring(firstBrace, lastBrace + 1).trim()
    }

    fun createStarterExampleBlueprintJson(): String {
        val sampleSnap = StudioSnapshot(
            aspectRatio = AspectRatioPreset.PORTRAIT_9_16,
            compositionClips = listOf(
                CompositionClip(
                    id = "comp_1",
                    label = "Scene Intro",
                    startMs = 0L,
                    endMs = 4_000L,
                    accentArgb = 0xFF00E5FF,
                    mediaType = CompositionMediaType.COLOR,
                    bgColorArgb = 0xFF070B19,
                    bgEndColorArgb = 0xFF1A103D,
                    inAnim = ClipAnimType.ZOOM_IN,
                    outAnim = ClipAnimType.NONE,
                    inAnimDurationMs = 700L,
                    transitionOut = ClipTransitionType.GLITCH_CUT,
                    transitionDurationMs = 500L
                ),
                CompositionClip(
                    id = "comp_2",
                    label = "Scene Drop",
                    startMs = 4_000L,
                    endMs = 10_000L,
                    accentArgb = 0xFFFF3D6B,
                    mediaType = CompositionMediaType.PROCEDURAL,
                    bgColorArgb = 0xFF090A0F,
                    bgEndColorArgb = 0xFF230B2E,
                    inAnim = ClipAnimType.SLIDE_UP,
                    outAnim = ClipAnimType.FADE,
                    inAnimDurationMs = 500L,
                    outAnimDurationMs = 700L
                )
            ),
            selectedCompositionClipId = "comp_1",
            textLayers = listOf(
                TextLayer(
                    id = "layer_1",
                    text = "NEON VELOCITY",
                    fontStyle = StudioFontCatalog.allFonts.find { it.id == "orbitron" } ?: StudioFontCatalog.defaultFont,
                    inAnimation = StudioAnimationCatalog.allAnimations.find { it.id == "cyber_glitch" } ?: StudioAnimationCatalog.defaultAnimation,
                    outAnimation = StudioAnimationCatalog.allAnimations.find { it.id == "zoom_out" } ?: StudioAnimationCatalog.defaultAnimation,
                    loopAnimationEffect = StudioAnimationCatalog.allAnimations.find { it.id == "float" } ?: StudioAnimationCatalog.defaultAnimation,
                    inDurationMs = 800L,
                    outDurationMs = 600L,
                    styleConfig = TextStyleConfig(
                        fillColorArgb = 0xFF00E5FF,
                        fillBrushId = "cyan_coral",
                        strokeColorArgb = 0xFF090A0F,
                        strokeWidthDp = 2.0f,
                        glowColorArgb = 0xFF00E5FF,
                        glowRadiusDp = 14f,
                        textCase = TextCaseOption.UPPERCASE
                    ),
                    offsetXNorm = 0f,
                    offsetYNorm = -0.05f,
                    scale = 1.15f,
                    startMs = 0L,
                    endMs = 4_000L,
                    keyframes = listOf(
                        TextKeyframe("kf_1", 0L, 0f, 0.08f, 0.85f, -3f),
                        TextKeyframe("kf_2", 2_000L, 0f, -0.04f, 1.18f, 0f)
                    )
                ),
                TextLayer(
                    id = "layer_2",
                    text = "FULL CONTROL",
                    fontStyle = StudioFontCatalog.allFonts.find { it.id == "syne" } ?: StudioFontCatalog.defaultFont,
                    inAnimation = StudioAnimationCatalog.allAnimations.find { it.id == "slam_recoil" } ?: StudioAnimationCatalog.defaultAnimation,
                    outAnimation = StudioAnimationCatalog.allAnimations.find { it.id == "fade_smooth" } ?: StudioAnimationCatalog.defaultAnimation,
                    startMs = 4_000L,
                    endMs = 10_000L,
                    scale = 1.2f,
                    styleConfig = TextStyleConfig(
                        fillColorArgb = 0xFFF4F6FB,
                        fillBrushId = "sunset_gold",
                        glowColorArgb = 0xFFFFD166,
                        glowRadiusDp = 10f
                    )
                )
            ),
            selectedLayerId = "layer_1",
            overlayLayers = listOf(
                OverlayLayer(
                    id = "ov_1",
                    name = "Bolt Accent",
                    kind = OverlayKind.STICKER,
                    shape = OverlayShape.BOLT,
                    tintColorArgb = 0xFF00E5FF,
                    opacity = 0.9f,
                    offsetXNorm = 0.28f,
                    offsetYNorm = -0.25f,
                    scale = 0.9f,
                    rotationDeg = 12f,
                    startMs = 4_000L,
                    endMs = 10_000L,
                    inAnim = ClipAnimType.BOUNCE_IN
                )
            ),
            selectedOverlayId = "ov_1",
            audioClips = listOf(
                AudioClip(
                    id = "aud_1",
                    title = "Trap Beat",
                    sourceKind = AudioSourceKind.BUILT_IN_BEAT,
                    presetBeatId = "trap_drop",
                    startMs = 0L,
                    endMs = 10_000L,
                    volume = 0.85f,
                    fadeInMs = 300L,
                    fadeOutMs = 600L,
                    accentArgb = 0xFFFF3D6B
                )
            ),
            selectedAudioClipId = "aud_1",
            effectClips = listOf(
                EffectClip(
                    id = "fx_1",
                    effect = StudioEffectCatalog.allEffects.first { it.id == "rgb_shift" },
                    startMs = 0L,
                    endMs = 10_000L,
                    intensity = 0.65f,
                    speed = 1.2f,
                    target = EffectTarget.ALL
                ),
                EffectClip(
                    id = "fx_2",
                    effect = StudioEffectCatalog.allEffects.first { it.id == "beat_zoom" },
                    startMs = 4_000L,
                    endMs = 10_000L,
                    intensity = 0.78f,
                    speed = 1.4f,
                    target = EffectTarget.ALL,
                    keyframes = listOf(
                        EffectKeyframe("fxkf_1", 4_000L, 0.95f),
                        EffectKeyframe("fxkf_2", 7_000L, 0.55f),
                        EffectKeyframe("fxkf_3", 10_000L, 0.85f)
                    )
                ),
                EffectClip(
                    id = "fx_3",
                    effect = StudioEffectCatalog.allEffects.first { it.id == "cyberpunk" },
                    startMs = 0L,
                    endMs = 10_000L,
                    intensity = 0.60f,
                    target = EffectTarget.BACKGROUND
                )
            ),
            selectedEffectClipId = "fx_1",
            timelineSelectionType = TimelineSelectionType.TEXT
        )
        return encodeBlueprint("Neon Velocity Intro", sampleSnap, pretty = true)
    }

    fun buildFullsetAiSpec(
        snapshot: StudioSnapshot? = null,
        projectTitle: String? = null
    ): String {
        val sb = StringBuilder(16_384)
        sb.appendLine("# FROCKSMOTION — EXTERNAL AI DIRECTOR FULLSET SPEC (v$SCHEMA_VERSION)")
        sb.appendLine()
        sb.appendLine("Kamu adalah **Motion Graphics & Video Director** untuk aplikasi Android **FROCKSMOTION** (engine bergaya Remotion berbasis timeline JSON).")
        sb.appendLine("Tugasmu adalah merancang komposisi baru dari 0 ATAU mengedit komposisi aktif menggunakan parameter & ID katalog resmi di bawah ini.")
        sb.appendLine()
        sb.appendLine("## ATURAN WAJIB OUTPUT")
        sb.appendLine("1. Jawab **HANYA dengan 1 blok JSON valid** (boleh di dalam ```json ... ```) yang mengikuti format `schemaVersion: $SCHEMA_VERSION`.")
        sb.appendLine("2. Gunakan **exact `id`** yang terdaftar di katalog (jangan mengarang ID efek/font/animasi yang tidak ada).")
        sb.appendLine("3. Semua waktu dalam milidetik (`Long`, >= 0, `endMs > startMs`).")
        sb.appendLine("4. Semua warna menerima format ARGB integer (`4278248959`) **ATAU** string hex `#RRGGBB` / `#AARRGGBB` (misal `\"#00E5FF\"` atau `\"#FF090A0F\"`). Disarankan pakai `#RRGGBB` / `#AARRGGBB` agar rapi.")
        sb.appendLine("5. Koordinat kanvas ternormalisasi: `offsetXNorm` dan `offsetYNorm` dalam rentang `-0.48 .. 0.48` (`0.0, 0.0` = tengah layar; `-Y` ke atas, `+Y` ke bawah).")
        sb.appendLine("6. `scale` dalam rentang `0.2 .. 4.0` (default `1.0`). `rotationDeg` dalam derajat (searah jarum jam positif).")
        sb.appendLine("7. Jika memakai `audioClips` dengan `sourceKind: \"BUILT_IN_BEAT\"`, isi `presetBeatId` dari katalog beat dan biarkan `filePath: null` (WAV di-generate otomatis oleh aplikasi saat impor).")
        sb.appendLine()

        sb.appendLine("## STRUKTUR SCHEMA JSON TOP-LEVEL")
        sb.appendLine("```json")
        sb.appendLine("{")
        sb.appendLine("  \"schemaVersion\": $SCHEMA_VERSION,")
        sb.appendLine("  \"engine\": \"FROCKSMOTION\",")
        sb.appendLine("  \"title\": \"Judul Proyek\",")
        sb.appendLine("  \"snapshot\": {")
        sb.appendLine("    \"aspectRatio\": \"LANDSCAPE_16_9 | PORTRAIT_9_16 | SQUARE_1_1 | CINEMATIC\",")
        sb.appendLine("    \"selectedCompositionClipId\": \"comp_1\",")
        sb.appendLine("    \"selectedLayerId\": \"layer_1\",")
        sb.appendLine("    \"selectedOverlayId\": null,")
        sb.appendLine("    \"selectedAudioClipId\": null,")
        sb.appendLine("    \"selectedEffectClipId\": null,")
        sb.appendLine("    \"timelineSelectionType\": \"TEXT | COMPOSITION | EFFECT | OVERLAY | AUDIO\",")
        sb.appendLine("    \"compositionClips\": [ ... ],")
        sb.appendLine("    \"textLayers\": [ ... ],")
        sb.appendLine("    \"overlayLayers\": [ ... ],")
        sb.appendLine("    \"audioClips\": [ ... ],")
        sb.appendLine("    \"effectClips\": [ ... ]")
        sb.appendLine("  }")
        sb.appendLine("}")
        sb.appendLine("```")
        sb.appendLine()

        sb.appendLine("## DETAIL SKEMA PER TRACK")
        sb.appendLine("### 1. `compositionClips[]` (Track Utama / Latar)")
        sb.appendLine("- `id` (String unik), `label` (String), `startMs` (Long), `endMs` (Long)")
        sb.appendLine("- `mediaType`: `PROCEDURAL` (grid+wave+orbit otomatis) | `COLOR` (gradien 2 warna dari `bgColorArgb` ke `bgEndColorArgb`) | `IMAGE` | `VIDEO` (membutuhkan `mediaPath` lokal yg sudah ada)")
        sb.appendLine("- `accentArgb`, `bgColorArgb`, `bgEndColorArgb` (Color hex/ARGB)")
        sb.appendLine("- `inAnim`, `outAnim` (ID `ClipAnimType`), `inAnimDurationMs` (0..5000), `outAnimDurationMs` (0..5000)")
        sb.appendLine("- `transitionOut` (ID `ClipTransitionType` ke klip berikutnya), `transitionDurationMs` (100..3000)")
        sb.appendLine()

        sb.appendLine("### 2. `textLayers[]` (Track Teks & Tipografi Kinetik)")
        sb.appendLine("- `id`, `text`, `fontId` (dari Katalog Font), `inAnimId`, `outAnimId`, `loopAnimId` (dari Katalog Animasi Teks)")
        sb.appendLine("- `inDurationMs` (100..5000), `outDurationMs` (100..5000), `animSpeed` (0.25..3.0), `loopAnimation` (Boolean), `presetId` (opsional / null)")
        sb.appendLine("- `offsetXNorm` (-0.48..0.48), `offsetYNorm` (-0.48..0.48), `scale` (0.2..4.0), `rotationDeg` (Float), `startMs`, `endMs`")
        sb.appendLine("- `style`: `{ fillColorArgb, fillBrushId, strokeColorArgb, strokeWidthDp (0..16), glowColorArgb, glowRadiusDp (0..36), bgColorArgb, bgAlpha (0..1), bgCornerDp (0..40), opacity (0..1), textAlign (LEFT|CENTER|RIGHT), textCase (NORMAL|UPPERCASE|LOWERCASE|TITLE), extraLetterSpacingSp (-4..24), lineHeightMultiplier (0.8..2.5), curveDegrees (-180..180) }`")
        sb.appendLine("- `keyframes`: `[ { id, timeMs, offsetXNorm, offsetYNorm, scale, rotationDeg } ]` (interpolasi smoothstep antar keyframe)")
        sb.appendLine()

        sb.appendLine("### 3. `effectClips[]` (Track Video FX, Kamera Motion, & Color Grading)")
        sb.appendLine("- `id`, `effectId` (wajib exact ID dari 300 Efek di bawah!), `startMs`, `endMs`")
        sb.appendLine("- `intensity` (0.0..1.0), `speed` (0.25..3.0), `fadeInMs` (>=0), `fadeOutMs` (>=0)")
        sb.appendLine("- `target`: `ALL` (latar+teks+overlay) | `BACKGROUND` (hanya latar klip) | `TEXT` (hanya lapisan teks)")
        sb.appendLine("- `keyframes`: `[ { id, timeMs, intensity (0.0..1.0) } ]`")
        sb.appendLine()

        sb.appendLine("### 4. `overlayLayers[]` (Track Stiker Vektor & Gambar Overlay)")
        sb.appendLine("- `id`, `name`, `kind`: `STICKER | IMAGE`, `shape` (ID `OverlayShape`), `imagePath` (null untuk sticker)")
        sb.appendLine("- `tintColorArgb`, `opacity` (0..1), `offsetXNorm`, `offsetYNorm`, `scale`, `rotationDeg`, `startMs`, `endMs`")
        sb.appendLine("- `inAnim`, `outAnim` (ID `ClipAnimType`), `inAnimDurationMs`, `outAnimDurationMs`, `keyframes`")
        sb.appendLine()

        sb.appendLine("### 5. `audioClips[]` (Track Audio & Beat)")
        sb.appendLine("- `id`, `title`, `sourceKind`: `BUILT_IN_BEAT | FILE`, `presetBeatId` (ID beat bawaan), `filePath` (null jika built-in)")
        sb.appendLine("- `startMs`, `endMs`, `sourceOffsetMs`, `volume` (0..1), `fadeInMs`, `fadeOutMs`, `muted` (Boolean), `accentArgb`")
        sb.appendLine()

        sb.appendLine("## KATALOG RESMI FROCKSMOTION")
        sb.appendLine()
        sb.appendLine("### Aspect Ratio (`aspectRatio`)")
        AspectRatioPreset.entries.forEach { r ->
            sb.appendLine("- `${r.name}` (${r.shortLabel} • ${r.width1080}x${r.height1080} / ${r.width720}x${r.height720})")
        }
        sb.appendLine()

        sb.appendLine("### Clip & Overlay In/Out Animation (`inAnim` / `outAnim` -> `id`)")
        sb.appendLine(ClipAnimType.entries.joinToString(", ") { "`${it.id}` (${it.label})" })
        sb.appendLine()

        sb.appendLine("### Clip Transitions (`transitionOut` -> `id`)")
        sb.appendLine(ClipTransitionType.entries.joinToString(", ") { "`${it.id}` (${it.label})" })
        sb.appendLine()

        sb.appendLine("### Overlay Sticker Shapes (`shape` -> `id`)")
        sb.appendLine(OverlayShape.entries.joinToString(", ") { "`${it.id}` (${it.label})" })
        sb.appendLine()

        sb.appendLine("### Built-in Audio Beats (`presetBeatId` -> `id`)")
        BuiltInBeatCatalog.allBeats.forEach { b ->
            sb.appendLine("- `${b.id}`: ${b.title} (${b.bpm} BPM)")
        }
        sb.appendLine()

        sb.appendLine("### Text Gradient Brushes (`style.fillBrushId`)")
        sb.append("- `solid` (warna solid `fillColorArgb`), ")
        sb.appendLine(TextStylePalette.gradientOptions.joinToString(", ") { "`${it.id}` (${it.name})" })
        sb.appendLine()

        sb.appendLine("### Text Presets (`presetId`, opsional) — Total ${TextPresetCatalog.allPresets.size}")
        sb.appendLine(TextPresetCatalog.allPresets.joinToString(", ") { "`${it.id}` (font=`${it.fontId}`, anim=`${it.animationId}`)" })
        sb.appendLine()

        sb.appendLine("### Katalog Font (`fontId`) — Total ${StudioFontCatalog.allFonts.size}")
        sb.appendLine(StudioFontCatalog.allFonts.joinToString(", ") { "`${it.id}`" })
        sb.appendLine()

        sb.appendLine("### Katalog Animasi Teks (`inAnimId`, `outAnimId`, `loopAnimId`) — Total ${StudioAnimationCatalog.allAnimations.size}")
        sb.appendLine(StudioAnimationCatalog.allAnimations.joinToString(", ") { "`${it.id}` (${it.displayName})" })
        sb.appendLine()

        val videoEffects = StudioEffectCatalog.byCategory(EffectCategory.VIDEO)
        sb.appendLine("### Katalog VIDEO FX (`effectId`) — Total ${videoEffects.size}")
        VideoFxFamily.entries.filter { it != VideoFxFamily.ALL }.forEach { fam ->
            val items = videoEffects.filter { it.videoFamily == fam }
            if (items.isNotEmpty()) {
                sb.append("- **${fam.label}**: ")
                sb.appendLine(items.joinToString(", ") { "`${it.id}` (${it.displayName})" })
            }
        }
        sb.appendLine()

        val cameraEffects = StudioEffectCatalog.byCategory(EffectCategory.CAMERA)
        sb.appendLine("### Katalog KAMERA MOTION FX (`effectId`) — Total ${cameraEffects.size}")
        CameraFxFamily.entries.filter { it != CameraFxFamily.ALL }.forEach { fam ->
            val items = cameraEffects.filter { it.cameraFamily == fam }
            if (items.isNotEmpty()) {
                sb.append("- **${fam.label}**: ")
                sb.appendLine(items.joinToString(", ") { "`${it.id}` (${it.displayName})" })
            }
        }
        sb.appendLine()

        val colorEffects = StudioEffectCatalog.byCategory(EffectCategory.COLOR)
        sb.appendLine("### Katalog COLOR GRADING / FILTER (`effectId`) — Total ${colorEffects.size}")
        ColorFxFamily.entries.filter { it != ColorFxFamily.ALL }.forEach { fam ->
            val items = colorEffects.filter { it.colorFamily == fam }
            if (items.isNotEmpty()) {
                sb.append("- **${fam.label}**: ")
                sb.appendLine(items.joinToString(", ") { "`${it.id}` (${it.displayName})" })
            }
        }
        sb.appendLine()

        if (snapshot != null) {
            val activeTitle = projectTitle?.takeIf { it.isNotBlank() } ?: "Komposisi Aktif"
            sb.appendLine("## PROYEK AKTIF SAAT INI (UNTUK DIEDIT / DILANJUTKAN): \"$activeTitle\"")
            sb.appendLine("Modifikasi JSON proyek di bawah ini sesuai instruksi user dan kembalikan versi lengkap JSON hasil edit:")
            sb.appendLine("```json")
            sb.appendLine(encodeBlueprint(activeTitle, snapshot, pretty = true))
            sb.appendLine("```")
        } else {
            sb.appendLine("## CONTOH BLUEPRINT SIAP JALAN (DARI 0)")
            sb.appendLine("```json")
            sb.appendLine(createStarterExampleBlueprintJson())
            sb.appendLine("```")
        }

        return sb.toString()
    }
}
