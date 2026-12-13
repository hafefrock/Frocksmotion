package com.example.mcp

import com.example.studio.AspectRatioPreset
import com.example.studio.AudioClip
import com.example.studio.AudioSourceKind
import com.example.studio.BuiltInBeatCatalog
import com.example.studio.ClipAnimType
import com.example.studio.ClipTransitionType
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
import com.example.studio.TextPresetCatalog
import com.example.studio.TextStyleConfig
import com.example.studio.TimelineSelectionType
import com.example.studio.data.StudioJson

internal object FrocksmotionMcpPatchHelper {

    fun applyPatch(
        snapshot: StudioSnapshot,
        action: String,
        payload: StudioJson.JsonObj
    ): Pair<StudioSnapshot, String> {
        return when (action) {
            "set_aspect_ratio" -> {
                val raw = payload.optString("aspectRatio")
                val ratio = runCatching { AspectRatioPreset.valueOf(raw) }.getOrNull()
                    ?: throw IllegalArgumentException("aspectRatio tidak valid: $raw")
                snapshot.copy(aspectRatio = ratio) to "Rasio kanvas diubah ke ${ratio.shortLabel}."
            }

            "upsert_text" -> upsertText(snapshot, payload)
            "delete_text" -> deleteText(snapshot, payload)
            "upsert_effect" -> upsertEffect(snapshot, payload)
            "delete_effect" -> deleteEffect(snapshot, payload)
            "upsert_overlay" -> upsertOverlay(snapshot, payload)
            "delete_overlay" -> deleteOverlay(snapshot, payload)
            "update_clip" -> updateClip(snapshot, payload)
            "add_beat" -> addBeat(snapshot, payload)
            "delete_audio" -> deleteAudio(snapshot, payload)
            else -> throw IllegalArgumentException("Action patch_timeline tidak dikenal: $action")
        }
    }

    private fun upsertText(snapshot: StudioSnapshot, p: StudioJson.JsonObj): Pair<StudioSnapshot, String> {
        val id = p.optNullableString("id") ?: "layer_ai_${System.currentTimeMillis() % 100_000}"
        val existing = snapshot.textLayers.find { it.id == id }
        val base = existing ?: TextLayer(id = id)

        val fontId = p.optNullableString("fontId")
        val resolvedFont = if (fontId != null) {
            StudioFontCatalog.allFonts.find { it.id == fontId }
                ?: throw IllegalArgumentException("fontId tidak ditemukan: $fontId")
        } else base.fontStyle

        val inAnim = p.optNullableString("inAnimId")?.let { aid ->
            StudioAnimationCatalog.allAnimations.find { it.id == aid }
                ?: throw IllegalArgumentException("inAnimId tidak ditemukan: $aid")
        } ?: base.inAnimation

        val outAnim = p.optNullableString("outAnimId")?.let { aid ->
            StudioAnimationCatalog.allAnimations.find { it.id == aid }
                ?: throw IllegalArgumentException("outAnimId tidak ditemukan: $aid")
        } ?: base.outAnimation

        val loopAnim = p.optNullableString("loopAnimId")?.let { aid ->
            StudioAnimationCatalog.allAnimations.find { it.id == aid }
                ?: throw IllegalArgumentException("loopAnimId tidak ditemukan: $aid")
        } ?: base.loopAnimationEffect

        val presetId = if (p.has("presetId")) p.optNullableString("presetId") else base.presetId
        val styleBase = if (presetId != null && existing == null) {
            TextPresetCatalog.allPresets.find { it.id == presetId }?.styleConfig ?: base.styleConfig
        } else base.styleConfig

        val mergedStyle = mergeStyle(styleBase, p.optJsonObj("style"))
        val startMs = if (p.has("startMs")) p.optLong("startMs", base.startMs).coerceAtLeast(0L) else base.startMs
        val endMs = if (p.has("endMs")) p.optLong("endMs", base.endMs).coerceAtLeast(startMs + 200L) else maxOf(startMs + 200L, base.endMs)

        val updated = base.copy(
            text = if (p.has("text")) p.optString("text", base.text) else base.text,
            fontStyle = resolvedFont,
            inAnimation = inAnim,
            outAnimation = outAnim,
            loopAnimationEffect = loopAnim,
            inDurationMs = if (p.has("inDurationMs")) p.optLong("inDurationMs", base.inDurationMs).coerceIn(100L, 5_000L) else base.inDurationMs,
            outDurationMs = if (p.has("outDurationMs")) p.optLong("outDurationMs", base.outDurationMs).coerceIn(100L, 5_000L) else base.outDurationMs,
            offsetXNorm = if (p.has("offsetXNorm")) p.optDouble("offsetXNorm", base.offsetXNorm.toDouble()).toFloat().coerceIn(-0.48f, 0.48f) else base.offsetXNorm,
            offsetYNorm = if (p.has("offsetYNorm")) p.optDouble("offsetYNorm", base.offsetYNorm.toDouble()).toFloat().coerceIn(-0.48f, 0.48f) else base.offsetYNorm,
            scale = if (p.has("scale")) p.optDouble("scale", base.scale.toDouble()).toFloat().coerceIn(0.2f, 4.0f) else base.scale,
            rotationDeg = if (p.has("rotationDeg")) p.optDouble("rotationDeg", base.rotationDeg.toDouble()).toFloat() else base.rotationDeg,
            startMs = startMs,
            endMs = endMs,
            animSpeed = if (p.has("animSpeed")) p.optDouble("animSpeed", base.animSpeed.toDouble()).toFloat().coerceIn(0.25f, 3.0f) else base.animSpeed,
            loopAnimation = if (p.has("loopAnimation")) p.optBoolean("loopAnimation", base.loopAnimation) else base.loopAnimation,
            presetId = presetId,
            styleConfig = mergedStyle,
            keyframes = if (p.has("keyframes")) decodeTransformKeyframes(p.optJsonArr("keyframes")) else base.keyframes
        )

        val newList = if (existing != null) {
            snapshot.textLayers.map { if (it.id == id) updated else it }
        } else {
            snapshot.textLayers + updated
        }
        val msg = if (existing != null) "Lapisan teks '$id' diperbarui." else "Lapisan teks '$id' ditambahkan."
        return snapshot.copy(
            textLayers = newList,
            selectedLayerId = id,
            timelineSelectionType = TimelineSelectionType.TEXT
        ) to msg
    }

    private fun deleteText(snapshot: StudioSnapshot, p: StudioJson.JsonObj): Pair<StudioSnapshot, String> {
        val targetId = p.optNullableString("layerId") ?: p.optNullableString("id")
            ?: throw IllegalArgumentException("layerId wajib diisi untuk delete_text.")
        if (snapshot.textLayers.size <= 1) {
            throw IllegalArgumentException("Minimal harus tersisa 1 lapisan teks di komposisi.")
        }
        val filtered = snapshot.textLayers.filterNot { it.id == targetId }
        if (filtered.size == snapshot.textLayers.size) {
            throw IllegalArgumentException("Lapisan teks '$targetId' tidak ditemukan.")
        }
        val nextSel = if (snapshot.selectedLayerId == targetId) filtered.first().id else snapshot.selectedLayerId
        return snapshot.copy(textLayers = filtered, selectedLayerId = nextSel) to "Lapisan teks '$targetId' dihapus."
    }

    private fun upsertEffect(snapshot: StudioSnapshot, p: StudioJson.JsonObj): Pair<StudioSnapshot, String> {
        val id = p.optNullableString("id") ?: "fx_ai_${System.currentTimeMillis() % 100_000}"
        val existing = snapshot.effectClips.find { it.id == id }
        val effectId = p.optNullableString("effectId") ?: existing?.effect?.id
            ?: throw IllegalArgumentException("effectId wajib diisi saat menambah efek baru.")
        val effect = StudioEffectCatalog.allEffects.find { it.id == effectId }
            ?: throw IllegalArgumentException("effectId '$effectId' tidak ditemukan di katalog.")

        val startMs = if (p.has("startMs")) p.optLong("startMs", 0L).coerceAtLeast(0L) else (existing?.startMs ?: 0L)
        val endMs = if (p.has("endMs")) p.optLong("endMs", startMs + 4_000L).coerceAtLeast(startMs + 200L) else (existing?.endMs ?: maxOf(startMs + 4_000L, 10_000L))
        val target = if (p.has("target")) {
            runCatching { EffectTarget.valueOf(p.optString("target")) }.getOrNull()
                ?: throw IllegalArgumentException("target efek harus ALL, BACKGROUND, atau TEXT.")
        } else (existing?.target ?: EffectTarget.ALL)

        val kfs = if (p.has("keyframes")) {
            val arr = p.optJsonArr("keyframes")
            buildList {
                if (arr != null) {
                    for (i in 0 until arr.length) {
                        val ko = arr.optJsonObj(i) ?: continue
                        add(
                            EffectKeyframe(
                                id = ko.optString("id", "fxkf_${i + 1}").ifBlank { "fxkf_${i + 1}" },
                                timeMs = ko.optLong("timeMs", startMs).coerceAtLeast(0L),
                                intensity = ko.optDouble("intensity", 0.85).toFloat().coerceIn(0f, 1f)
                            )
                        )
                    }
                }
            }
        } else (existing?.keyframes ?: emptyList())

        val clip = EffectClip(
            id = id,
            effect = effect,
            startMs = startMs,
            endMs = endMs,
            intensity = if (p.has("intensity")) p.optDouble("intensity", 0.85).toFloat().coerceIn(0f, 1f) else (existing?.intensity ?: 0.85f),
            speed = if (p.has("speed")) p.optDouble("speed", 1.0).toFloat().coerceIn(0.25f, 3.0f) else (existing?.speed ?: 1.0f),
            fadeInMs = if (p.has("fadeInMs")) p.optLong("fadeInMs", 0L).coerceAtLeast(0L) else (existing?.fadeInMs ?: 0L),
            fadeOutMs = if (p.has("fadeOutMs")) p.optLong("fadeOutMs", 0L).coerceAtLeast(0L) else (existing?.fadeOutMs ?: 0L),
            target = target,
            keyframes = kfs
        )

        val newList = if (existing != null) {
            snapshot.effectClips.map { if (it.id == id) clip else it }
        } else {
            snapshot.effectClips + clip
        }
        val msg = if (existing != null) "Efek '$effectId' ($id) diperbarui." else "Efek '$effectId' ($id) ditambahkan."
        return snapshot.copy(
            effectClips = newList,
            selectedEffectClipId = id,
            timelineSelectionType = TimelineSelectionType.EFFECT
        ) to msg
    }

    private fun deleteEffect(snapshot: StudioSnapshot, p: StudioJson.JsonObj): Pair<StudioSnapshot, String> {
        val targetId = p.optNullableString("effectClipId") ?: p.optNullableString("id")
            ?: throw IllegalArgumentException("effectClipId wajib diisi.")
        val filtered = snapshot.effectClips.filterNot { it.id == targetId }
        if (filtered.size == snapshot.effectClips.size) {
            throw IllegalArgumentException("Efek '$targetId' tidak ditemukan.")
        }
        val nextSel = if (snapshot.selectedEffectClipId == targetId) filtered.lastOrNull()?.id else snapshot.selectedEffectClipId
        return snapshot.copy(effectClips = filtered, selectedEffectClipId = nextSel) to "Efek '$targetId' dihapus."
    }

    private fun upsertOverlay(snapshot: StudioSnapshot, p: StudioJson.JsonObj): Pair<StudioSnapshot, String> {
        val id = p.optNullableString("id") ?: "ov_ai_${System.currentTimeMillis() % 100_000}"
        val existing = snapshot.overlayLayers.find { it.id == id }
        val base = existing ?: OverlayLayer(id = id)

        val startMs = if (p.has("startMs")) p.optLong("startMs", base.startMs).coerceAtLeast(0L) else base.startMs
        val endMs = if (p.has("endMs")) p.optLong("endMs", base.endMs).coerceAtLeast(startMs + 200L) else maxOf(startMs + 200L, base.endMs)
        val shape = p.optNullableString("shape")?.let { OverlayShape.fromId(it) } ?: base.shape
        val tint = p.optColorOrNull("tintColor") ?: p.optColorOrNull("tintColorArgb") ?: base.tintColorArgb

        val updated = base.copy(
            name = if (p.has("name")) p.optString("name", shape.label) else if (existing == null) shape.label else base.name,
            kind = base.kind,
            shape = shape,
            tintColorArgb = tint,
            opacity = if (p.has("opacity")) p.optDouble("opacity", base.opacity.toDouble()).toFloat().coerceIn(0f, 1f) else base.opacity,
            offsetXNorm = if (p.has("offsetXNorm")) p.optDouble("offsetXNorm", base.offsetXNorm.toDouble()).toFloat().coerceIn(-0.48f, 0.48f) else base.offsetXNorm,
            offsetYNorm = if (p.has("offsetYNorm")) p.optDouble("offsetYNorm", base.offsetYNorm.toDouble()).toFloat().coerceIn(-0.48f, 0.48f) else base.offsetYNorm,
            scale = if (p.has("scale")) p.optDouble("scale", base.scale.toDouble()).toFloat().coerceIn(0.2f, 4.0f) else base.scale,
            rotationDeg = if (p.has("rotationDeg")) p.optDouble("rotationDeg", base.rotationDeg.toDouble()).toFloat() else base.rotationDeg,
            startMs = startMs,
            endMs = endMs,
            inAnim = p.optNullableString("inAnim")?.let { ClipAnimType.fromId(it) } ?: base.inAnim,
            outAnim = p.optNullableString("outAnim")?.let { ClipAnimType.fromId(it) } ?: base.outAnim,
            inAnimDurationMs = if (p.has("inAnimDurationMs")) p.optLong("inAnimDurationMs", base.inAnimDurationMs).coerceIn(0L, 5_000L) else base.inAnimDurationMs,
            outAnimDurationMs = if (p.has("outAnimDurationMs")) p.optLong("outAnimDurationMs", base.outAnimDurationMs).coerceIn(0L, 5_000L) else base.outAnimDurationMs,
            keyframes = if (p.has("keyframes")) decodeTransformKeyframes(p.optJsonArr("keyframes")) else base.keyframes
        )

        val newList = if (existing != null) {
            snapshot.overlayLayers.map { if (it.id == id) updated else it }
        } else {
            snapshot.overlayLayers + updated
        }
        return snapshot.copy(
            overlayLayers = newList,
            selectedOverlayId = id,
            timelineSelectionType = TimelineSelectionType.OVERLAY
        ) to "Overlay '$id' diperbarui."
    }

    private fun deleteOverlay(snapshot: StudioSnapshot, p: StudioJson.JsonObj): Pair<StudioSnapshot, String> {
        val targetId = p.optNullableString("overlayId") ?: p.optNullableString("id")
            ?: throw IllegalArgumentException("overlayId wajib diisi.")
        val filtered = snapshot.overlayLayers.filterNot { it.id == targetId }
        if (filtered.size == snapshot.overlayLayers.size) {
            throw IllegalArgumentException("Overlay '$targetId' tidak ditemukan.")
        }
        val nextSel = if (snapshot.selectedOverlayId == targetId) filtered.lastOrNull()?.id else snapshot.selectedOverlayId
        return snapshot.copy(overlayLayers = filtered, selectedOverlayId = nextSel) to "Overlay '$targetId' dihapus."
    }

    private fun updateClip(snapshot: StudioSnapshot, p: StudioJson.JsonObj): Pair<StudioSnapshot, String> {
        val targetId = p.optNullableString("clipId") ?: p.optNullableString("id") ?: snapshot.selectedCompositionClip.id
        val existing = snapshot.compositionClips.find { it.id == targetId }
            ?: throw IllegalArgumentException("Klip komposisi '$targetId' tidak ditemukan.")

        val startMs = if (p.has("startMs")) p.optLong("startMs", existing.startMs).coerceAtLeast(0L) else existing.startMs
        val endMs = if (p.has("endMs")) p.optLong("endMs", existing.endMs).coerceAtLeast(startMs + 200L) else maxOf(startMs + 200L, existing.endMs)

        val updated = existing.copy(
            label = if (p.has("label")) p.optString("label", existing.label) else existing.label,
            startMs = startMs,
            endMs = endMs,
            bgColorArgb = p.optColorOrNull("bgColor") ?: p.optColorOrNull("bgColorArgb") ?: existing.bgColorArgb,
            bgEndColorArgb = p.optColorOrNull("bgEndColor") ?: p.optColorOrNull("bgEndColorArgb") ?: existing.bgEndColorArgb,
            accentArgb = p.optColorOrNull("accentColor") ?: p.optColorOrNull("accentArgb") ?: existing.accentArgb,
            inAnim = p.optNullableString("inAnim")?.let { ClipAnimType.fromId(it) } ?: existing.inAnim,
            outAnim = p.optNullableString("outAnim")?.let { ClipAnimType.fromId(it) } ?: existing.outAnim,
            inAnimDurationMs = if (p.has("inAnimDurationMs")) p.optLong("inAnimDurationMs", existing.inAnimDurationMs).coerceIn(0L, 5_000L) else existing.inAnimDurationMs,
            outAnimDurationMs = if (p.has("outAnimDurationMs")) p.optLong("outAnimDurationMs", existing.outAnimDurationMs).coerceIn(0L, 5_000L) else existing.outAnimDurationMs,
            transitionOut = p.optNullableString("transitionOut")?.let { ClipTransitionType.fromId(it) } ?: existing.transitionOut,
            transitionDurationMs = if (p.has("transitionDurationMs")) p.optLong("transitionDurationMs", existing.transitionDurationMs).coerceIn(100L, 3_000L) else existing.transitionDurationMs
        )
        val newList = snapshot.compositionClips.map { if (it.id == targetId) updated else it }
        return snapshot.copy(
            compositionClips = newList,
            selectedCompositionClipId = targetId,
            timelineSelectionType = TimelineSelectionType.COMPOSITION
        ) to "Klip '$targetId' diperbarui (media galeri tetap utuh)."
    }

    private fun addBeat(snapshot: StudioSnapshot, p: StudioJson.JsonObj): Pair<StudioSnapshot, String> {
        val beatId = p.optNullableString("presetBeatId")
            ?: throw IllegalArgumentException("presetBeatId wajib diisi.")
        val beat = BuiltInBeatCatalog.allBeats.find { it.id == beatId }
            ?: throw IllegalArgumentException("presetBeatId '$beatId' tidak ditemukan.")
        val id = p.optNullableString("id") ?: "aud_ai_${System.currentTimeMillis() % 100_000}"
        val startMs = p.optLong("startMs", 0L).coerceAtLeast(0L)
        val defaultEnd = maxOf(startMs + 4_000L, snapshot.compositionClips.maxOfOrNull { it.endMs } ?: 10_000L)
        val endMs = p.optLong("endMs", defaultEnd).coerceAtLeast(startMs + 200L)
        val clip = AudioClip(
            id = id,
            title = beat.title,
            sourceKind = AudioSourceKind.BUILT_IN_BEAT,
            presetBeatId = beat.id,
            startMs = startMs,
            endMs = endMs,
            volume = p.optDouble("volume", 0.85).toFloat().coerceIn(0f, 1f),
            fadeInMs = p.optLong("fadeInMs", 200L).coerceAtLeast(0L),
            fadeOutMs = p.optLong("fadeOutMs", 300L).coerceAtLeast(0L),
            accentArgb = beat.accentArgb
        )
        return snapshot.copy(
            audioClips = snapshot.audioClips + clip,
            selectedAudioClipId = id,
            timelineSelectionType = TimelineSelectionType.AUDIO
        ) to "Beat '${beat.title}' ($id) ditambahkan."
    }

    private fun deleteAudio(snapshot: StudioSnapshot, p: StudioJson.JsonObj): Pair<StudioSnapshot, String> {
        val targetId = p.optNullableString("audioClipId") ?: p.optNullableString("id")
            ?: throw IllegalArgumentException("audioClipId wajib diisi.")
        val filtered = snapshot.audioClips.filterNot { it.id == targetId }
        if (filtered.size == snapshot.audioClips.size) {
            throw IllegalArgumentException("Track audio '$targetId' tidak ditemukan.")
        }
        val nextSel = if (snapshot.selectedAudioClipId == targetId) filtered.lastOrNull()?.id else snapshot.selectedAudioClipId
        return snapshot.copy(audioClips = filtered, selectedAudioClipId = nextSel) to "Audio '$targetId' dihapus."
    }

    private fun mergeStyle(base: TextStyleConfig, o: StudioJson.JsonObj?): TextStyleConfig {
        if (o == null) return base
        return base.copy(
            fillColorArgb = o.optColorOrNull("fillColorArgb") ?: base.fillColorArgb,
            fillBrushId = if (o.has("fillBrushId")) o.optString("fillBrushId", base.fillBrushId) else base.fillBrushId,
            strokeColorArgb = o.optColorOrNull("strokeColorArgb") ?: base.strokeColorArgb,
            strokeWidthDp = if (o.has("strokeWidthDp")) o.optDouble("strokeWidthDp", base.strokeWidthDp.toDouble()).toFloat().coerceIn(0f, 16f) else base.strokeWidthDp,
            glowColorArgb = o.optColorOrNull("glowColorArgb") ?: base.glowColorArgb,
            glowRadiusDp = if (o.has("glowRadiusDp")) o.optDouble("glowRadiusDp", base.glowRadiusDp.toDouble()).toFloat().coerceIn(0f, 36f) else base.glowRadiusDp,
            bgColorArgb = o.optColorOrNull("bgColorArgb") ?: base.bgColorArgb,
            bgAlpha = if (o.has("bgAlpha")) o.optDouble("bgAlpha", base.bgAlpha.toDouble()).toFloat().coerceIn(0f, 1f) else base.bgAlpha,
            bgCornerDp = if (o.has("bgCornerDp")) o.optDouble("bgCornerDp", base.bgCornerDp.toDouble()).toFloat().coerceIn(0f, 40f) else base.bgCornerDp,
            opacity = if (o.has("opacity")) o.optDouble("opacity", base.opacity.toDouble()).toFloat().coerceIn(0f, 1f) else base.opacity,
            textAlign = if (o.has("textAlign")) runCatching { TextAlignOption.valueOf(o.optString("textAlign")) }.getOrDefault(base.textAlign) else base.textAlign,
            textCase = if (o.has("textCase")) runCatching { TextCaseOption.valueOf(o.optString("textCase")) }.getOrDefault(base.textCase) else base.textCase,
            extraLetterSpacingSp = if (o.has("extraLetterSpacingSp")) o.optDouble("extraLetterSpacingSp", base.extraLetterSpacingSp.toDouble()).toFloat().coerceIn(-4f, 24f) else base.extraLetterSpacingSp,
            lineHeightMultiplier = if (o.has("lineHeightMultiplier")) o.optDouble("lineHeightMultiplier", base.lineHeightMultiplier.toDouble()).toFloat().coerceIn(0.8f, 2.5f) else base.lineHeightMultiplier,
            curveDegrees = if (o.has("curveDegrees")) o.optDouble("curveDegrees", base.curveDegrees.toDouble()).toFloat().coerceIn(-180f, 180f) else base.curveDegrees
        )
    }

    private fun decodeTransformKeyframes(arr: StudioJson.JsonArr?): List<TextKeyframe> {
        if (arr == null) return emptyList()
        return buildList {
            for (i in 0 until arr.length) {
                val ko = arr.optJsonObj(i) ?: continue
                add(
                    TextKeyframe(
                        id = ko.optString("id", "kf_${i + 1}").ifBlank { "kf_${i + 1}" },
                        timeMs = ko.optLong("timeMs", 0L).coerceAtLeast(0L),
                        offsetXNorm = ko.optDouble("offsetXNorm", 0.0).toFloat().coerceIn(-0.48f, 0.48f),
                        offsetYNorm = ko.optDouble("offsetYNorm", 0.0).toFloat().coerceIn(-0.48f, 0.48f),
                        scale = ko.optDouble("scale", 1.0).toFloat().coerceIn(0.2f, 4.0f),
                        rotationDeg = ko.optDouble("rotationDeg", 0.0).toFloat()
                    )
                )
            }
        }
    }

    private fun StudioJson.JsonObj.optColorOrNull(key: String): Long? {
        if (!has(key) || isNull(key)) return null
        val raw = opt(key)
        if (raw is Number) return raw.toLong()
        val text = raw?.toString()?.trim()?.uppercase().orEmpty()
        if (text.isEmpty()) return null
        val hex = when {
            text.startsWith("#") -> text.substring(1)
            text.startsWith("0X") -> text.substring(2)
            else -> return null
        }
        return runCatching {
            when (hex.length) {
                6 -> 0xFF000000L or hex.toLong(16)
                8 -> hex.toLong(16)
                else -> null
            }
        }.getOrNull()
    }
}
