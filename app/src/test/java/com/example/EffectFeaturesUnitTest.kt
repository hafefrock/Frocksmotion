package com.example

import com.example.studio.EffectCategory
import com.example.studio.EffectClip
import com.example.studio.EffectKeyframe
import com.example.studio.EffectTarget
import com.example.studio.StudioEffectCatalog
import com.example.studio.StudioViewModel
import com.example.studio.TimelineSelectionType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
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
}
