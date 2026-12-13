package com.example.studio.data

import com.example.studio.AspectRatioPreset
import com.example.studio.AudioClip
import com.example.studio.AudioSourceKind
import com.example.studio.ClipAnimType
import com.example.studio.ClipTransitionType
import com.example.studio.CompositionClip
import com.example.studio.CompositionMediaType
import com.example.studio.EffectClip
import com.example.studio.EffectKeyframe
import com.example.studio.EffectTarget
import com.example.studio.OverlayKind
import com.example.studio.OverlayLayer
import com.example.studio.OverlayShape
import com.example.studio.StudioAnimationCatalog
import com.example.studio.StudioEffectCatalog
import com.example.studio.StudioFontCatalog
import com.example.studio.StudioSnapshot
import com.example.studio.TextAlignOption
import com.example.studio.TextCaseOption
import com.example.studio.TextKeyframe
import com.example.studio.TextLayer
import com.example.studio.TextStyleConfig
import com.example.studio.TimelineSelectionType

object StudioSnapshotCodec {

    fun encode(snapshot: StudioSnapshot): String = encodeToJsonObject(snapshot).toJsonString()

    fun encodePretty(snapshot: StudioSnapshot): String = encodeToJsonObject(snapshot).toJsonString(indentSpaces = 2)

    fun encodeToJsonObject(snapshot: StudioSnapshot): StudioJson.JsonObj {
        val root = StudioJson.JsonObj()
        root.put("aspectRatio", snapshot.aspectRatio.name)
        root.put("selectedCompositionClipId", snapshot.selectedCompositionClipId)
        root.put("selectedLayerId", snapshot.selectedLayerId)
        root.put("selectedOverlayId", snapshot.selectedOverlayId)
        root.put("selectedAudioClipId", snapshot.selectedAudioClipId)
        root.put("selectedEffectClipId", snapshot.selectedEffectClipId)
        root.put("timelineSelectionType", snapshot.timelineSelectionType.name)

        root.put("compositionClips", StudioJson.JsonArr().apply {
            snapshot.compositionClips.forEach { clip ->
                put(StudioJson.JsonObj().apply {
                    put("id", clip.id)
                    put("label", clip.label)
                    put("startMs", clip.startMs)
                    put("endMs", clip.endMs)
                    put("accentArgb", clip.accentArgb)
                    put("mediaType", clip.mediaType.name)
                    put("mediaPath", clip.mediaPath)
                    put("bgColorArgb", clip.bgColorArgb)
                    put("bgEndColorArgb", clip.bgEndColorArgb)
                    put("inAnim", clip.inAnim.id)
                    put("outAnim", clip.outAnim.id)
                    put("inAnimDurationMs", clip.inAnimDurationMs)
                    put("outAnimDurationMs", clip.outAnimDurationMs)
                    put("transitionOut", clip.transitionOut.id)
                    put("transitionDurationMs", clip.transitionDurationMs)
                })
            }
        })

        root.put("textLayers", StudioJson.JsonArr().apply {
            snapshot.textLayers.forEach { layer ->
                put(StudioJson.JsonObj().apply {
                    put("id", layer.id)
                    put("text", layer.text)
                    put("fontId", layer.fontStyle.id)
                    put("inAnimId", layer.inAnimation.id)
                    put("outAnimId", layer.outAnimation.id)
                    put("loopAnimId", layer.loopAnimationEffect.id)
                    put("inDurationMs", layer.inDurationMs)
                    put("outDurationMs", layer.outDurationMs)
                    put("offsetXNorm", layer.offsetXNorm.toDouble())
                    put("offsetYNorm", layer.offsetYNorm.toDouble())
                    put("scale", layer.scale.toDouble())
                    put("rotationDeg", layer.rotationDeg.toDouble())
                    put("startMs", layer.startMs)
                    put("endMs", layer.endMs)
                    put("animSpeed", layer.animSpeed.toDouble())
                    put("loopAnimation", layer.loopAnimation)
                    put("presetId", layer.presetId)
                    put("style", encodeStyle(layer.styleConfig))
                    put("keyframes", encodeKeyframes(layer.keyframes))
                })
            }
        })

        root.put("overlayLayers", StudioJson.JsonArr().apply {
            snapshot.overlayLayers.forEach { ov ->
                put(StudioJson.JsonObj().apply {
                    put("id", ov.id)
                    put("name", ov.name)
                    put("kind", ov.kind.name)
                    put("shape", ov.shape.id)
                    put("imagePath", ov.imagePath)
                    put("tintColorArgb", ov.tintColorArgb)
                    put("opacity", ov.opacity.toDouble())
                    put("offsetXNorm", ov.offsetXNorm.toDouble())
                    put("offsetYNorm", ov.offsetYNorm.toDouble())
                    put("scale", ov.scale.toDouble())
                    put("rotationDeg", ov.rotationDeg.toDouble())
                    put("startMs", ov.startMs)
                    put("endMs", ov.endMs)
                    put("inAnim", ov.inAnim.id)
                    put("outAnim", ov.outAnim.id)
                    put("inAnimDurationMs", ov.inAnimDurationMs)
                    put("outAnimDurationMs", ov.outAnimDurationMs)
                    put("keyframes", encodeKeyframes(ov.keyframes))
                })
            }
        })

        root.put("audioClips", StudioJson.JsonArr().apply {
            snapshot.audioClips.forEach { audio ->
                put(StudioJson.JsonObj().apply {
                    put("id", audio.id)
                    put("title", audio.title)
                    put("sourceKind", audio.sourceKind.name)
                    put("filePath", audio.filePath)
                    put("presetBeatId", audio.presetBeatId)
                    put("startMs", audio.startMs)
                    put("endMs", audio.endMs)
                    put("sourceOffsetMs", audio.sourceOffsetMs)
                    put("volume", audio.volume.toDouble())
                    put("fadeInMs", audio.fadeInMs)
                    put("fadeOutMs", audio.fadeOutMs)
                    put("muted", audio.muted)
                    put("accentArgb", audio.accentArgb)
                })
            }
        })

        root.put("effectClips", StudioJson.JsonArr().apply {
            snapshot.effectClips.forEach { fx ->
                put(StudioJson.JsonObj().apply {
                    put("id", fx.id)
                    put("effectId", fx.effect.id)
                    put("startMs", fx.startMs)
                    put("endMs", fx.endMs)
                    put("intensity", fx.intensity.toDouble())
                    put("speed", fx.speed.toDouble())
                    put("fadeInMs", fx.fadeInMs)
                    put("fadeOutMs", fx.fadeOutMs)
                    put("target", fx.target.name)
                    put("keyframes", StudioJson.JsonArr().apply {
                        fx.keyframes.forEach { kf ->
                            put(StudioJson.JsonObj().apply {
                                put("id", kf.id)
                                put("timeMs", kf.timeMs)
                                put("intensity", kf.intensity.toDouble())
                            })
                        }
                    })
                })
            }
        })

        return root
    }

    fun decode(json: String): StudioSnapshot? = runCatching {
        decodeFromJsonObject(StudioJson.parseObject(json))
    }.getOrNull()

    fun decodeFromJsonObject(root: StudioJson.JsonObj): StudioSnapshot? = runCatching {
        val aspectRatio = enumOrDefault(root.optString("aspectRatio"), AspectRatioPreset.LANDSCAPE_16_9)

        val compClips = mutableListOf<CompositionClip>()
        val compArr = root.optJsonArr("compositionClips")
        if (compArr != null) {
            for (i in 0 until compArr.length) {
                val o = compArr.optJsonObj(i) ?: continue
                val startMs = o.optLong("startMs", 0L).coerceAtLeast(0L)
                val endMs = o.optLong("endMs", startMs + 10_000L).coerceAtLeast(startMs + 200L)
                compClips.add(
                    CompositionClip(
                        id = o.optString("id", "comp_${i + 1}").ifBlank { "comp_${i + 1}" },
                        label = o.optString("label", "Komposisi 01"),
                        startMs = startMs,
                        endMs = endMs,
                        accentArgb = o.optColorArgb("accentArgb", 0xFF5B6CFF),
                        mediaType = enumOrDefault(o.optString("mediaType"), CompositionMediaType.PROCEDURAL),
                        mediaPath = o.optNullableString("mediaPath"),
                        bgColorArgb = o.optColorArgb("bgColorArgb", 0xFF0E1324),
                        bgEndColorArgb = o.optColorArgb("bgEndColorArgb", 0xFF1A1F38),
                        inAnim = ClipAnimType.fromId(o.optString("inAnim")),
                        outAnim = ClipAnimType.fromId(o.optString("outAnim")),
                        inAnimDurationMs = o.optLong("inAnimDurationMs", 600L).coerceIn(0L, 5_000L),
                        outAnimDurationMs = o.optLong("outAnimDurationMs", 600L).coerceIn(0L, 5_000L),
                        transitionOut = ClipTransitionType.fromId(o.optString("transitionOut")),
                        transitionDurationMs = o.optLong("transitionDurationMs", 500L).coerceIn(100L, 3_000L)
                    )
                )
            }
        }
        if (compClips.isEmpty()) compClips.add(CompositionClip(id = "comp_1"))

        val textLayers = mutableListOf<TextLayer>()
        val textArr = root.optJsonArr("textLayers")
        if (textArr != null) {
            for (i in 0 until textArr.length) {
                val o = textArr.optJsonObj(i) ?: continue
                val fontId = o.optString("fontId", StudioFontCatalog.defaultFont.id)
                val inId = o.optString("inAnimId", "none")
                val outId = o.optString("outAnimId", "none")
                val loopId = o.optString("loopAnimId", "none")
                val startMs = o.optLong("startMs", 0L).coerceAtLeast(0L)
                val endMs = o.optLong("endMs", startMs + 10_000L).coerceAtLeast(startMs + 200L)
                textLayers.add(
                    TextLayer(
                        id = o.optString("id", "layer_${i + 1}").ifBlank { "layer_${i + 1}" },
                        text = o.optString("text", "FROCKSMOTION"),
                        fontStyle = StudioFontCatalog.allFonts.find { it.id == fontId } ?: StudioFontCatalog.defaultFont,
                        inAnimation = StudioAnimationCatalog.allAnimations.find { it.id == inId } ?: StudioAnimationCatalog.defaultAnimation,
                        outAnimation = StudioAnimationCatalog.allAnimations.find { it.id == outId } ?: StudioAnimationCatalog.defaultAnimation,
                        loopAnimationEffect = StudioAnimationCatalog.allAnimations.find { it.id == loopId } ?: StudioAnimationCatalog.defaultAnimation,
                        inDurationMs = o.optLong("inDurationMs", 800L).coerceIn(100L, 5_000L),
                        outDurationMs = o.optLong("outDurationMs", 800L).coerceIn(100L, 5_000L),
                        styleConfig = o.optJsonObj("style")?.let(::decodeStyle) ?: TextStyleConfig(),
                        offsetXNorm = o.optDouble("offsetXNorm", 0.0).toFloat().coerceIn(-0.48f, 0.48f),
                        offsetYNorm = o.optDouble("offsetYNorm", 0.0).toFloat().coerceIn(-0.48f, 0.48f),
                        scale = o.optDouble("scale", 1.0).toFloat().coerceIn(0.2f, 4.0f),
                        rotationDeg = o.optDouble("rotationDeg", 0.0).toFloat(),
                        startMs = startMs,
                        endMs = endMs,
                        animSpeed = o.optDouble("animSpeed", 1.0).toFloat().coerceIn(0.25f, 3.0f),
                        loopAnimation = o.optBoolean("loopAnimation", true),
                        presetId = o.optNullableString("presetId"),
                        keyframes = decodeKeyframes(o.optJsonArr("keyframes"))
                    )
                )
            }
        }
        if (textLayers.isEmpty()) textLayers.add(TextLayer(id = "layer_1"))

        val overlayLayers = mutableListOf<OverlayLayer>()
        val ovArr = root.optJsonArr("overlayLayers")
        if (ovArr != null) {
            for (i in 0 until ovArr.length) {
                val o = ovArr.optJsonObj(i) ?: continue
                val startMs = o.optLong("startMs", 0L).coerceAtLeast(0L)
                val endMs = o.optLong("endMs", startMs + 10_000L).coerceAtLeast(startMs + 200L)
                overlayLayers.add(
                    OverlayLayer(
                        id = o.optString("id", "ov_${i + 1}").ifBlank { "ov_${i + 1}" },
                        name = o.optString("name", "Overlay"),
                        kind = enumOrDefault(o.optString("kind"), OverlayKind.STICKER),
                        shape = OverlayShape.fromId(o.optString("shape")),
                        imagePath = o.optNullableString("imagePath"),
                        tintColorArgb = o.optColorArgb("tintColorArgb", 0xFF00E5FF),
                        opacity = o.optDouble("opacity", 1.0).toFloat().coerceIn(0f, 1f),
                        offsetXNorm = o.optDouble("offsetXNorm", 0.0).toFloat().coerceIn(-0.48f, 0.48f),
                        offsetYNorm = o.optDouble("offsetYNorm", -0.2).toFloat().coerceIn(-0.48f, 0.48f),
                        scale = o.optDouble("scale", 1.0).toFloat().coerceIn(0.2f, 4.0f),
                        rotationDeg = o.optDouble("rotationDeg", 0.0).toFloat(),
                        startMs = startMs,
                        endMs = endMs,
                        inAnim = ClipAnimType.fromId(o.optString("inAnim")),
                        outAnim = ClipAnimType.fromId(o.optString("outAnim")),
                        inAnimDurationMs = o.optLong("inAnimDurationMs", 500L).coerceIn(0L, 5_000L),
                        outAnimDurationMs = o.optLong("outAnimDurationMs", 500L).coerceIn(0L, 5_000L),
                        keyframes = decodeKeyframes(o.optJsonArr("keyframes"))
                    )
                )
            }
        }

        val audioClips = mutableListOf<AudioClip>()
        val audArr = root.optJsonArr("audioClips")
        if (audArr != null) {
            for (i in 0 until audArr.length) {
                val o = audArr.optJsonObj(i) ?: continue
                val startMs = o.optLong("startMs", 0L).coerceAtLeast(0L)
                val endMs = o.optLong("endMs", startMs + 10_000L).coerceAtLeast(startMs + 200L)
                audioClips.add(
                    AudioClip(
                        id = o.optString("id", "aud_${i + 1}").ifBlank { "aud_${i + 1}" },
                        title = o.optString("title", "Audio"),
                        sourceKind = enumOrDefault(o.optString("sourceKind"), AudioSourceKind.BUILT_IN_BEAT),
                        filePath = o.optNullableString("filePath"),
                        presetBeatId = o.optNullableString("presetBeatId"),
                        startMs = startMs,
                        endMs = endMs,
                        sourceOffsetMs = o.optLong("sourceOffsetMs", 0L).coerceAtLeast(0L),
                        volume = o.optDouble("volume", 0.85).toFloat().coerceIn(0f, 1f),
                        fadeInMs = o.optLong("fadeInMs", 200L).coerceAtLeast(0L),
                        fadeOutMs = o.optLong("fadeOutMs", 300L).coerceAtLeast(0L),
                        muted = o.optBoolean("muted", false),
                        accentArgb = o.optColorArgb("accentArgb", 0xFF39FF88)
                    )
                )
            }
        }

        val effectClips = mutableListOf<EffectClip>()
        val fxArr = root.optJsonArr("effectClips")
        if (fxArr != null) {
            for (i in 0 until fxArr.length) {
                val o = fxArr.optJsonObj(i) ?: continue
                val effectId = o.optString("effectId")
                val effect = StudioEffectCatalog.allEffects.find { it.id == effectId } ?: continue
                val startMs = o.optLong("startMs", 0L).coerceAtLeast(0L)
                val endMs = o.optLong("endMs", startMs + 10_000L).coerceAtLeast(startMs + 200L)
                val kfArr = o.optJsonArr("keyframes")
                val kfs = mutableListOf<EffectKeyframe>()
                if (kfArr != null) {
                    for (j in 0 until kfArr.length) {
                        val ko = kfArr.optJsonObj(j) ?: continue
                        kfs.add(
                            EffectKeyframe(
                                id = ko.optString("id", "fxkf_${j + 1}").ifBlank { "fxkf_${j + 1}" },
                                timeMs = ko.optLong("timeMs", 0L).coerceAtLeast(0L),
                                intensity = ko.optDouble("intensity", 0.85).toFloat().coerceIn(0f, 1f)
                            )
                        )
                    }
                }
                effectClips.add(
                    EffectClip(
                        id = o.optString("id", "fx_${i + 1}").ifBlank { "fx_${i + 1}" },
                        effect = effect,
                        startMs = startMs,
                        endMs = endMs,
                        intensity = o.optDouble("intensity", 0.85).toFloat().coerceIn(0f, 1f),
                        speed = o.optDouble("speed", 1.0).toFloat().coerceIn(0.25f, 3.0f),
                        fadeInMs = o.optLong("fadeInMs", 0L).coerceAtLeast(0L),
                        fadeOutMs = o.optLong("fadeOutMs", 0L).coerceAtLeast(0L),
                        target = enumOrDefault(o.optString("target"), EffectTarget.ALL),
                        keyframes = kfs
                    )
                )
            }
        }

        val rawSelComp = root.optString("selectedCompositionClipId", compClips.first().id)
        val selComp = compClips.find { it.id == rawSelComp }?.id ?: compClips.first().id
        val rawSelLayer = root.optString("selectedLayerId", textLayers.first().id)
        val selLayer = textLayers.find { it.id == rawSelLayer }?.id ?: textLayers.first().id
        val rawSelOv = root.optNullableString("selectedOverlayId")
        val selOv = overlayLayers.find { it.id == rawSelOv }?.id ?: overlayLayers.lastOrNull()?.id
        val rawSelAud = root.optNullableString("selectedAudioClipId")
        val selAud = audioClips.find { it.id == rawSelAud }?.id ?: audioClips.lastOrNull()?.id
        val rawSelFx = root.optNullableString("selectedEffectClipId")
        val selFx = effectClips.find { it.id == rawSelFx }?.id ?: effectClips.lastOrNull()?.id

        StudioSnapshot(
            aspectRatio = aspectRatio,
            compositionClips = compClips,
            selectedCompositionClipId = selComp,
            textLayers = textLayers,
            selectedLayerId = selLayer,
            overlayLayers = overlayLayers,
            selectedOverlayId = selOv,
            audioClips = audioClips,
            selectedAudioClipId = selAud,
            effectClips = effectClips,
            selectedEffectClipId = selFx,
            timelineSelectionType = enumOrDefault(
                root.optString("timelineSelectionType"),
                TimelineSelectionType.TEXT
            )
        )
    }.getOrNull()

    private fun encodeStyle(s: TextStyleConfig): StudioJson.JsonObj = StudioJson.JsonObj().apply {
        put("fillColorArgb", s.fillColorArgb)
        put("fillBrushId", s.fillBrushId)
        put("strokeColorArgb", s.strokeColorArgb)
        put("strokeWidthDp", s.strokeWidthDp.toDouble())
        put("glowColorArgb", s.glowColorArgb)
        put("glowRadiusDp", s.glowRadiusDp.toDouble())
        put("bgColorArgb", s.bgColorArgb)
        put("bgAlpha", s.bgAlpha.toDouble())
        put("bgCornerDp", s.bgCornerDp.toDouble())
        put("opacity", s.opacity.toDouble())
        put("textAlign", s.textAlign.name)
        put("textCase", s.textCase.name)
        put("extraLetterSpacingSp", s.extraLetterSpacingSp.toDouble())
        put("lineHeightMultiplier", s.lineHeightMultiplier.toDouble())
        put("curveDegrees", s.curveDegrees.toDouble())
    }

    private fun decodeStyle(o: StudioJson.JsonObj): TextStyleConfig = TextStyleConfig(
        fillColorArgb = o.optColorArgb("fillColorArgb", 0xFFF4F6FB),
        fillBrushId = o.optString("fillBrushId", "solid"),
        strokeColorArgb = o.optColorArgb("strokeColorArgb", 0xFF000000),
        strokeWidthDp = o.optDouble("strokeWidthDp", 0.0).toFloat().coerceIn(0f, 16f),
        glowColorArgb = o.optColorArgb("glowColorArgb", 0xFF00E5FF),
        glowRadiusDp = o.optDouble("glowRadiusDp", 0.0).toFloat().coerceIn(0f, 36f),
        bgColorArgb = o.optColorArgb("bgColorArgb", 0xFF0F1322),
        bgAlpha = o.optDouble("bgAlpha", 0.0).toFloat().coerceIn(0f, 1f),
        bgCornerDp = o.optDouble("bgCornerDp", 10.0).toFloat().coerceIn(0f, 40f),
        opacity = o.optDouble("opacity", 1.0).toFloat().coerceIn(0f, 1f),
        textAlign = enumOrDefault(o.optString("textAlign"), TextAlignOption.CENTER),
        textCase = enumOrDefault(o.optString("textCase"), TextCaseOption.NORMAL),
        extraLetterSpacingSp = o.optDouble("extraLetterSpacingSp", 0.0).toFloat().coerceIn(-4f, 24f),
        lineHeightMultiplier = o.optDouble("lineHeightMultiplier", 1.15).toFloat().coerceIn(0.8f, 2.5f),
        curveDegrees = o.optDouble("curveDegrees", 0.0).toFloat().coerceIn(-180f, 180f)
    )

    private fun encodeKeyframes(kfs: List<TextKeyframe>): StudioJson.JsonArr = StudioJson.JsonArr().apply {
        kfs.forEach { kf ->
            put(StudioJson.JsonObj().apply {
                put("id", kf.id)
                put("timeMs", kf.timeMs)
                put("offsetXNorm", kf.offsetXNorm.toDouble())
                put("offsetYNorm", kf.offsetYNorm.toDouble())
                put("scale", kf.scale.toDouble())
                put("rotationDeg", kf.rotationDeg.toDouble())
            })
        }
    }

    private fun decodeKeyframes(arr: StudioJson.JsonArr?): List<TextKeyframe> {
        if (arr == null) return emptyList()
        return buildList {
            for (i in 0 until arr.length) {
                val o = arr.optJsonObj(i) ?: continue
                add(
                    TextKeyframe(
                        id = o.optString("id", "kf_${i + 1}").ifBlank { "kf_${i + 1}" },
                        timeMs = o.optLong("timeMs", 0L).coerceAtLeast(0L),
                        offsetXNorm = o.optDouble("offsetXNorm", 0.0).toFloat().coerceIn(-0.48f, 0.48f),
                        offsetYNorm = o.optDouble("offsetYNorm", 0.0).toFloat().coerceIn(-0.48f, 0.48f),
                        scale = o.optDouble("scale", 1.0).toFloat().coerceIn(0.2f, 4.0f),
                        rotationDeg = o.optDouble("rotationDeg", 0.0).toFloat()
                    )
                )
            }
        }
    }

    private fun StudioJson.JsonObj.optColorArgb(key: String, default: Long): Long {
        if (!has(key) || isNull(key)) return default
        val raw = opt(key)
        if (raw is Number) return raw.toLong()
        val text = raw?.toString()?.trim()?.uppercase().orEmpty()
        if (text.isEmpty()) return default
        return parseHexColorOrNull(text) ?: default
    }

    private fun parseHexColorOrNull(raw: String): Long? = runCatching {
        val cleaned = when {
            raw.startsWith("#") -> raw.substring(1)
            raw.startsWith("0X") -> raw.substring(2)
            else -> return null
        }
        when (cleaned.length) {
            6 -> 0xFF000000L or cleaned.toLong(16)
            8 -> cleaned.toLong(16)
            else -> null
        }
    }.getOrNull()

    private inline fun <reified T : Enum<T>> enumOrDefault(raw: String, fallback: T): T =
        runCatching { enumValueOf<T>(raw) }.getOrDefault(fallback)
}
