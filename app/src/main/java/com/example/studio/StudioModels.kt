package com.example.studio

import androidx.annotation.StringRes
import com.example.R

enum class AppScreen {
    DASHBOARD,
    STUDIO
}

enum class AspectRatioPreset(
    val shortLabel: String,
    val ratio: Float,
    @StringRes val titleRes: Int,
    @StringRes val descRes: Int,
    val width1080: Int,
    val height1080: Int,
    val width720: Int,
    val height720: Int
) {
    LANDSCAPE_16_9(
        shortLabel = "16:9",
        ratio = 16f / 9f,
        titleRes = R.string.ratio_16_9_title,
        descRes = R.string.ratio_16_9_desc,
        width1080 = 1920,
        height1080 = 1080,
        width720 = 1280,
        height720 = 720
    ),
    PORTRAIT_9_16(
        shortLabel = "9:16",
        ratio = 9f / 16f,
        titleRes = R.string.ratio_9_16_title,
        descRes = R.string.ratio_9_16_desc,
        width1080 = 1080,
        height1080 = 1920,
        width720 = 720,
        height720 = 1280
    ),
    SQUARE_1_1(
        shortLabel = "1:1",
        ratio = 1f,
        titleRes = R.string.ratio_1_1_title,
        descRes = R.string.ratio_1_1_desc,
        width1080 = 1080,
        height1080 = 1080,
        width720 = 720,
        height720 = 720
    ),
    CINEMATIC(
        shortLabel = "21:9",
        ratio = 21f / 9f,
        titleRes = R.string.ratio_cinematic_title,
        descRes = R.string.ratio_cinematic_desc,
        width1080 = 2520,
        height1080 = 1080,
        width720 = 1680,
        height720 = 720
    );

    fun dimensions(resolution: ExportResolution): Pair<Int, Int> {
        return when (resolution) {
            ExportResolution.RES_1080 -> width1080 to height1080
            ExportResolution.RES_720 -> width720 to height720
        }
    }

    fun dimensionsLabel(resolution: ExportResolution): String {
        val (w, h) = dimensions(resolution)
        return "$w × $h"
    }
}

enum class ExportResolution(val label: String, val heightPx: Int) {
    RES_1080("1080p", 1080),
    RES_720("720p", 720)
}

enum class ExportFps(val fps: Int, val label: String) {
    FPS_30(30, "30 FPS"),
    FPS_60(60, "60 FPS")
}

sealed interface ExportState {
    data object Idle : ExportState
    data class Rendering(val currentFrame: Int, val totalFrames: Int) : ExportState
    data class Completed(
        val resolution: ExportResolution,
        val fps: ExportFps,
        val aspectRatio: AspectRatioPreset,
        val displayName: String = "FROCKSMOTION.mp4",
        val outputFilePath: String? = null,
        val mediaUriString: String? = null
    ) : ExportState

    data class Failed(val message: String) : ExportState
}

enum class StudioTool {
    ADD,
    TEXT,
    AUDIO,
    EFFECT,
    OVERLAY,
    ANIMATION
}

enum class TextSubPanel {
    NONE,
    FONT,
    STYLE,
    FORMAT,
    ANIMATION,
    PRESET,
    TIMING,
    LAYERS
}

enum class TextAlignOption {
    LEFT,
    CENTER,
    RIGHT
}

enum class TextCaseOption(val badge: String) {
    NORMAL("Aa"),
    UPPERCASE("AA"),
    LOWERCASE("aa"),
    TITLE("Ab")
}

enum class AnimSlotMode {
    IN,
    OUT,
    LOOP
}

enum class ClipAnimSlotMode {
    IN,
    OUT
}

enum class EffectSubPanel {
    NONE,
    VIDEO,
    CAMERA,
    COLOR,
    ADJUST,
    OBJECT
}

enum class AddSubPanel {
    NONE,
    BACKDROP
}

enum class OverlaySubPanel {
    NONE,
    STICKER,
    STYLE,
    ANIMATION
}

enum class AudioSubPanel {
    NONE,
    BEAT,
    ADJUST
}

enum class EffectTarget(val label: String, val desc: String) {
    ALL("Semua", "Terapkan ke latar & seluruh teks"),
    BACKGROUND("Latar", "Hanya berlaku pada latar & motion grafis"),
    TEXT("Teks", "Hanya berlaku pada lapisan teks")
}

enum class TimelineSelectionType {
    TEXT,
    COMPOSITION,
    EFFECT,
    OVERLAY,
    AUDIO
}

enum class CompositionMediaType {
    PROCEDURAL,
    COLOR,
    IMAGE,
    VIDEO
}

enum class ClipAnimType(val id: String, val label: String) {
    NONE("none", "Tanpa"),
    FADE("fade", "Fade"),
    SLIDE_LEFT("slide_left", "Geser Kiri"),
    SLIDE_RIGHT("slide_right", "Geser Kanan"),
    SLIDE_UP("slide_up", "Geser Naik"),
    SLIDE_DOWN("slide_down", "Geser Turun"),
    ZOOM_IN("zoom_in", "Zoom Masuk"),
    ZOOM_OUT("zoom_out", "Zoom Keluar"),
    SPIN_IN("spin_in", "Putar"),
    BOUNCE_IN("bounce_in", "Mantul"),
    WIPE_HORIZ("wipe_horiz", "Tirai");

    companion object {
        fun fromId(id: String): ClipAnimType = entries.find { it.id == id } ?: NONE
    }
}

enum class ClipTransitionType(val id: String, val label: String) {
    NONE("none", "Tanpa"),
    CROSS_DISSOLVE("dissolve", "Larut"),
    SLIDE_LEFT("slide_left", "Geser Kiri"),
    SLIDE_RIGHT("slide_right", "Geser Kanan"),
    WIPE_CENTER("wipe_center", "Buka Tengah"),
    ZOOM_BURST("zoom_burst", "Zoom Cepat"),
    FLASH_WHITE("flash_white", "Kilat Putih"),
    GLITCH_CUT("glitch_cut", "Glitch Potong");

    companion object {
        fun fromId(id: String): ClipTransitionType = entries.find { it.id == id } ?: NONE
    }
}

enum class OverlayKind {
    STICKER,
    IMAGE
}

enum class OverlayShape(val id: String, val label: String) {
    STAR("star", "Bintang"),
    HEART("heart", "Hati"),
    BOLT("bolt", "Petir"),
    CROWN("crown", "Mahkota"),
    ARROW_RIGHT("arrow", "Panah"),
    CIRCLE_RING("ring", "Cincin"),
    NEON_FRAME("frame", "Bingkai"),
    LIVE_BADGE("live", "REC"),
    SPARKLE("sparkle", "Kilau"),
    PLAY_BADGE("play", "Play");

    companion object {
        fun fromId(id: String): OverlayShape = entries.find { it.id == id } ?: STAR
    }
}

enum class AudioSourceKind {
    BUILT_IN_BEAT,
    FILE
}

data class BuiltInBeatPreset(
    val id: String,
    val title: String,
    val subtitle: String,
    val bpm: Int,
    val accentArgb: Long
)

object BuiltInBeatCatalog {
    val allBeats: List<BuiltInBeatPreset> = listOf(
        BuiltInBeatPreset("cyber_pulse", "Cyber Pulse", "124 BPM • Synth Drive", 124, 0xFF00E5FF),
        BuiltInBeatPreset("lofi_chill", "Lo-Fi Santai", "86 BPM • Warm Keys", 86, 0xFFA855F7),
        BuiltInBeatPreset("trap_drop", "Trap Beat", "140 BPM • Heavy Sub", 140, 0xFFFF3D6B),
        BuiltInBeatPreset("cinema_boom", "Sinema Epik", "95 BPM • Ambient Hit", 95, 0xFFFFD166)
    )
}

data class TextKeyframe(
    val id: String,
    val timeMs: Long,
    val offsetXNorm: Float,
    val offsetYNorm: Float,
    val scale: Float,
    val rotationDeg: Float
)

data class ResolvedTransform(
    val offsetXNorm: Float,
    val offsetYNorm: Float,
    val scale: Float,
    val rotationDeg: Float
)

data class CompositionClip(
    val id: String,
    val label: String = "Komposisi 01",
    val startMs: Long = 0L,
    val endMs: Long = 10_000L,
    val accentArgb: Long = 0xFF5B6CFF,
    val mediaType: CompositionMediaType = CompositionMediaType.PROCEDURAL,
    val mediaPath: String? = null,
    val bgColorArgb: Long = 0xFF0E1324,
    val bgEndColorArgb: Long = 0xFF1A1F38,
    val inAnim: ClipAnimType = ClipAnimType.NONE,
    val outAnim: ClipAnimType = ClipAnimType.NONE,
    val inAnimDurationMs: Long = 600L,
    val outAnimDurationMs: Long = 600L,
    val transitionOut: ClipTransitionType = ClipTransitionType.NONE,
    val transitionDurationMs: Long = 500L
)

data class OverlayLayer(
    val id: String,
    val name: String = "Stiker",
    val kind: OverlayKind = OverlayKind.STICKER,
    val shape: OverlayShape = OverlayShape.STAR,
    val imagePath: String? = null,
    val tintColorArgb: Long = 0xFF00E5FF,
    val opacity: Float = 1f,
    val offsetXNorm: Float = 0f,
    val offsetYNorm: Float = -0.2f,
    val scale: Float = 1f,
    val rotationDeg: Float = 0f,
    val startMs: Long = 0L,
    val endMs: Long = 10_000L,
    val inAnim: ClipAnimType = ClipAnimType.NONE,
    val outAnim: ClipAnimType = ClipAnimType.NONE,
    val inAnimDurationMs: Long = 500L,
    val outAnimDurationMs: Long = 500L,
    val keyframes: List<TextKeyframe> = emptyList()
) {
    fun resolveTransformAt(timeMs: Long): ResolvedTransform {
        if (keyframes.isEmpty()) {
            return ResolvedTransform(offsetXNorm, offsetYNorm, scale, rotationDeg)
        }
        val sorted = keyframes.sortedBy { it.timeMs }
        if (sorted.size == 1 || timeMs <= sorted.first().timeMs) {
            val k = sorted.first()
            return ResolvedTransform(k.offsetXNorm, k.offsetYNorm, k.scale, k.rotationDeg)
        }
        if (timeMs >= sorted.last().timeMs) {
            val k = sorted.last()
            return ResolvedTransform(k.offsetXNorm, k.offsetYNorm, k.scale, k.rotationDeg)
        }
        val nextIdx = sorted.indexOfFirst { it.timeMs >= timeMs }.coerceAtLeast(1)
        val prev = sorted[nextIdx - 1]
        val next = sorted[nextIdx]
        val span = (next.timeMs - prev.timeMs).coerceAtLeast(1L).toFloat()
        val rawT = ((timeMs - prev.timeMs).toFloat() / span).coerceIn(0f, 1f)
        val t = rawT * rawT * (3f - 2f * rawT)
        return ResolvedTransform(
            offsetXNorm = prev.offsetXNorm + (next.offsetXNorm - prev.offsetXNorm) * t,
            offsetYNorm = prev.offsetYNorm + (next.offsetYNorm - prev.offsetYNorm) * t,
            scale = prev.scale + (next.scale - prev.scale) * t,
            rotationDeg = prev.rotationDeg + (next.rotationDeg - prev.rotationDeg) * t
        )
    }
}

data class AudioClip(
    val id: String,
    val title: String,
    val sourceKind: AudioSourceKind = AudioSourceKind.BUILT_IN_BEAT,
    val filePath: String? = null,
    val presetBeatId: String? = null,
    val startMs: Long = 0L,
    val endMs: Long = 10_000L,
    val sourceOffsetMs: Long = 0L,
    val volume: Float = 0.85f,
    val fadeInMs: Long = 200L,
    val fadeOutMs: Long = 300L,
    val muted: Boolean = false,
    val accentArgb: Long = 0xFF39FF88
) {
    fun resolveGainAt(timeMs: Long): Float {
        if (muted || timeMs !in startMs..endMs) return 0f
        val clipLen = (endMs - startMs).coerceAtLeast(1L)
        val fadeSum = (fadeInMs + fadeOutMs).coerceAtLeast(0L)
        val scale = if (fadeSum > clipLen && fadeSum > 0L) {
            clipLen.toFloat() / fadeSum.toFloat()
        } else 1f
        val effIn = (fadeInMs * scale).toLong().coerceAtLeast(0L)
        val effOut = (fadeOutMs * scale).toLong().coerceAtLeast(0L)

        val inFactor = if (effIn > 0L) {
            ((timeMs - startMs).toFloat() / effIn.toFloat()).coerceIn(0f, 1f)
        } else 1f
        val outFactor = if (effOut > 0L) {
            ((endMs - timeMs).toFloat() / effOut.toFloat()).coerceIn(0f, 1f)
        } else 1f
        return (volume * inFactor * outFactor).coerceIn(0f, 1f)
    }
}

data class EffectKeyframe(
    val id: String,
    val timeMs: Long,
    val intensity: Float
)

data class EffectClip(
    val id: String,
    val effect: StudioEffect,
    val startMs: Long = 0L,
    val endMs: Long = 10_000L,
    val intensity: Float = 0.85f,
    val speed: Float = 1.0f,
    val fadeInMs: Long = 0L,
    val fadeOutMs: Long = 0L,
    val target: EffectTarget = EffectTarget.ALL,
    val keyframes: List<EffectKeyframe> = emptyList()
) {
    fun resolveBaseIntensityAt(timeMs: Long): Float {
        if (keyframes.isEmpty()) return intensity.coerceIn(0f, 1f)
        val sorted = keyframes.sortedBy { it.timeMs }
        if (sorted.size == 1 || timeMs <= sorted.first().timeMs) {
            return sorted.first().intensity.coerceIn(0f, 1f)
        }
        if (timeMs >= sorted.last().timeMs) {
            return sorted.last().intensity.coerceIn(0f, 1f)
        }
        val nextIdx = sorted.indexOfFirst { it.timeMs >= timeMs }.coerceAtLeast(1)
        val prev = sorted[nextIdx - 1]
        val next = sorted[nextIdx]
        val span = (next.timeMs - prev.timeMs).coerceAtLeast(1L).toFloat()
        val rawT = ((timeMs - prev.timeMs).toFloat() / span).coerceIn(0f, 1f)
        val t = rawT * rawT * (3f - 2f * rawT)
        return (prev.intensity + (next.intensity - prev.intensity) * t).coerceIn(0f, 1f)
    }

    fun resolveIntensityAt(timeMs: Long): Float {
        val base = resolveBaseIntensityAt(timeMs)
        val clipLen = (endMs - startMs).coerceAtLeast(1L)
        val fadeSum = (fadeInMs + fadeOutMs).coerceAtLeast(0L)
        val scale = if (fadeSum > clipLen && fadeSum > 0L) {
            clipLen.toFloat() / fadeSum.toFloat()
        } else 1f
        val effIn = (fadeInMs * scale).toLong().coerceAtLeast(0L)
        val effOut = (fadeOutMs * scale).toLong().coerceAtLeast(0L)

        val inFactor = if (effIn > 0L) {
            ((timeMs - startMs).toFloat() / effIn.toFloat()).coerceIn(0f, 1f)
        } else 1f
        val outFactor = if (effOut > 0L) {
            ((endMs - timeMs).toFloat() / effOut.toFloat()).coerceIn(0f, 1f)
        } else 1f

        return (base * inFactor * outFactor).coerceIn(0f, 1f)
    }
}

data class TextStyleConfig(
    val fillColorArgb: Long = 0xFFF4F6FB,
    val fillBrushId: String = "solid",
    val strokeColorArgb: Long = 0xFF000000,
    val strokeWidthDp: Float = 0f,
    val glowColorArgb: Long = 0xFF00E5FF,
    val glowRadiusDp: Float = 0f,
    val bgColorArgb: Long = 0xFF0F1322,
    val bgAlpha: Float = 0f,
    val bgCornerDp: Float = 10f,
    val opacity: Float = 1f,
    val textAlign: TextAlignOption = TextAlignOption.CENTER,
    val textCase: TextCaseOption = TextCaseOption.NORMAL,
    val extraLetterSpacingSp: Float = 0f,
    val lineHeightMultiplier: Float = 1.15f,
    val curveDegrees: Float = 0f
)

data class TextLayer(
    val id: String,
    val text: String = "FROCKSMOTION",
    val fontStyle: StudioFontStyle = StudioFontCatalog.defaultFont,
    val inAnimation: StudioTextAnimation = StudioAnimationCatalog.defaultAnimation,
    val outAnimation: StudioTextAnimation = StudioAnimationCatalog.defaultAnimation,
    val loopAnimationEffect: StudioTextAnimation = StudioAnimationCatalog.defaultAnimation,
    val inDurationMs: Long = 800L,
    val outDurationMs: Long = 800L,
    val styleConfig: TextStyleConfig = TextStyleConfig(),
    val offsetXNorm: Float = 0f,
    val offsetYNorm: Float = 0f,
    val scale: Float = 1f,
    val rotationDeg: Float = 0f,
    val startMs: Long = 0L,
    val endMs: Long = 10_000L,
    val animSpeed: Float = 1f,
    val loopAnimation: Boolean = true,
    val presetId: String? = null,
    val keyframes: List<TextKeyframe> = emptyList()
) {
    fun resolveTransformAt(timeMs: Long): ResolvedTransform {
        if (keyframes.isEmpty()) {
            return ResolvedTransform(offsetXNorm, offsetYNorm, scale, rotationDeg)
        }
        val sorted = keyframes.sortedBy { it.timeMs }
        if (sorted.size == 1 || timeMs <= sorted.first().timeMs) {
            val k = sorted.first()
            return ResolvedTransform(k.offsetXNorm, k.offsetYNorm, k.scale, k.rotationDeg)
        }
        if (timeMs >= sorted.last().timeMs) {
            val k = sorted.last()
            return ResolvedTransform(k.offsetXNorm, k.offsetYNorm, k.scale, k.rotationDeg)
        }
        val nextIdx = sorted.indexOfFirst { it.timeMs >= timeMs }.coerceAtLeast(1)
        val prev = sorted[nextIdx - 1]
        val next = sorted[nextIdx]
        val span = (next.timeMs - prev.timeMs).coerceAtLeast(1L).toFloat()
        val rawT = ((timeMs - prev.timeMs).toFloat() / span).coerceIn(0f, 1f)
        val t = rawT * rawT * (3f - 2f * rawT)
        return ResolvedTransform(
            offsetXNorm = prev.offsetXNorm + (next.offsetXNorm - prev.offsetXNorm) * t,
            offsetYNorm = prev.offsetYNorm + (next.offsetYNorm - prev.offsetYNorm) * t,
            scale = prev.scale + (next.scale - prev.scale) * t,
            rotationDeg = prev.rotationDeg + (next.rotationDeg - prev.rotationDeg) * t
        )
    }
}

data class DraftProjectSummary(
    val id: String,
    val title: String,
    val aspectRatio: AspectRatioPreset,
    val updatedAtMs: Long,
    val durationMs: Long,
    val layerSummary: String,
    val previewText: String
)

data class StudioSnapshot(
    val aspectRatio: AspectRatioPreset = AspectRatioPreset.LANDSCAPE_16_9,
    val compositionClips: List<CompositionClip> = listOf(CompositionClip(id = "comp_1")),
    val selectedCompositionClipId: String = "comp_1",
    val textLayers: List<TextLayer> = listOf(TextLayer(id = "layer_1")),
    val selectedLayerId: String = "layer_1",
    val overlayLayers: List<OverlayLayer> = emptyList(),
    val selectedOverlayId: String? = null,
    val audioClips: List<AudioClip> = emptyList(),
    val selectedAudioClipId: String? = null,
    val effectClips: List<EffectClip> = emptyList(),
    val selectedEffectClipId: String? = null,
    val timelineSelectionType: TimelineSelectionType = TimelineSelectionType.TEXT
) {
    val selectedLayer: TextLayer
        get() = textLayers.find { it.id == selectedLayerId } ?: textLayers.first()

    val selectedCompositionClip: CompositionClip
        get() = compositionClips.find { it.id == selectedCompositionClipId } ?: compositionClips.first()

    val selectedOverlayLayer: OverlayLayer?
        get() = overlayLayers.find { it.id == selectedOverlayId } ?: overlayLayers.lastOrNull()

    val selectedAudioClip: AudioClip?
        get() = audioClips.find { it.id == selectedAudioClipId } ?: audioClips.lastOrNull()

    val selectedEffectClip: EffectClip?
        get() = effectClips.find { it.id == selectedEffectClipId } ?: effectClips.lastOrNull()
}

data class StudioUiState(
    val currentScreen: AppScreen = AppScreen.DASHBOARD,
    val currentProjectId: String = "draft_default",
    val currentProjectTitle: String = "Komposisi 01",
    val draftProjects: List<DraftProjectSummary> = emptyList(),
    val snapshot: StudioSnapshot = StudioSnapshot(),
    val canUndo: Boolean = false,
    val canRedo: Boolean = false,
    val isPlaying: Boolean = false,
    val currentTimeMs: Long = 0L,
    val totalDurationMs: Long = 10_000L,
    val timelineZoom: Float = 1.0f,
    val selectedTool: StudioTool? = null,
    val activeTextSubPanel: TextSubPanel = TextSubPanel.NONE,
    val activeEffectSubPanel: EffectSubPanel = EffectSubPanel.NONE,
    val activeAddSubPanel: AddSubPanel = AddSubPanel.NONE,
    val activeOverlaySubPanel: OverlaySubPanel = OverlaySubPanel.NONE,
    val activeAudioSubPanel: AudioSubPanel = AudioSubPanel.NONE,
    val addNewEffectOnPick: Boolean = false,
    val favoriteEffectIds: Set<String> = emptySet(),
    val activeAnimSlot: AnimSlotMode = AnimSlotMode.IN,
    val clipAnimSlot: ClipAnimSlotMode = ClipAnimSlotMode.IN,
    val editingTransitionClipId: String? = null,
    val showEditTextDialog: Boolean = false,
    val showRatioSheet: Boolean = false,
    val showExportSheet: Boolean = false,
    val showAiBridgeSheet: Boolean = false,
    val selectedResolution: ExportResolution = ExportResolution.RES_1080,
    val selectedFps: ExportFps = ExportFps.FPS_30,
    val exportState: ExportState = ExportState.Idle
)
