package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.FilterCenterFocus
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Title
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.studio.EffectClip
import com.example.studio.EffectTarget
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.MotionCoral
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceElevated
import com.example.ui.theme.StudioSurfaceHighlight
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Single-level CapCut-style Adjust panel for Intensity (with Keyframe sync), Speed,
 * Fade In / Fade Out, Object Target shortcut, and Duplicate/Delete actions.
 */
@Composable
fun EffectAdjustBottomPanel(
    effectClip: EffectClip,
    currentTimeMs: Long,
    onUpdateAdjustments: (
        intensity: Float,
        speed: Float,
        fadeInMs: Long,
        fadeOutMs: Long,
        commitHistory: Boolean
    ) -> Unit,
    onToggleKeyframe: () -> Unit,
    onDuplicateClip: () -> Unit,
    onOpenObjectPanel: () -> Unit,
    onDeleteClip: () -> Unit,
    onDone: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeIntensity = if (effectClip.keyframes.isNotEmpty()) {
        effectClip.resolveBaseIntensityAt(currentTimeMs)
    } else {
        effectClip.intensity
    }
    val hasKeyframeHere = effectClip.keyframes.any {
        abs(it.timeMs - currentTimeMs.coerceIn(effectClip.startMs, effectClip.endMs)) <= 160L
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("effect_adjust_panel"),
        shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp),
        color = StudioSurface,
        border = BorderStroke(1.dp, StudioBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            PickerPanelHeader(
                title = stringResource(R.string.effect_tool_adjust),
                activeBadge = effectClip.effect.displayName,
                onDone = onDone,
                doneTestTag = "confirm_effect_adjust_button"
            )

            // Action strip: Time + Target Badge | Keyframe | Duplicate | Delete
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = StudioSurfaceElevated,
                        border = BorderStroke(1.dp, StudioBorder)
                    ) {
                        Text(
                            text = "${formatEffectTime(effectClip.startMs)}–${formatEffectTime(effectClip.endMs)}",
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    }

                    Surface(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .height(32.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onOpenObjectPanel)
                            .testTag("adjust_effect_object_badge"),
                        shape = RoundedCornerShape(8.dp),
                        color = StudioSurfaceElevated,
                        border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.45f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.FilterCenterFocus,
                                contentDescription = stringResource(R.string.effect_tool_object),
                                tint = ElectricCyan,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = effectClip.target.label,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = ElectricCyan
                            )
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // Keyframe toggle at playhead
                    Surface(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .height(32.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onToggleKeyframe)
                            .testTag("adjust_effect_keyframe_button"),
                        shape = RoundedCornerShape(8.dp),
                        color = if (hasKeyframeHere) StudioSurfaceHighlight else StudioSurfaceElevated,
                        border = BorderStroke(
                            1.dp,
                            if (hasKeyframeHere) ElectricCyan else StudioBorder
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Canvas(modifier = Modifier.size(10.dp)) {
                                val c = Offset(size.width * 0.5f, size.height * 0.5f)
                                val r = size.minDimension * 0.45f
                                val p = Path().apply {
                                    moveTo(c.x, c.y - r)
                                    lineTo(c.x + r, c.y)
                                    lineTo(c.x, c.y + r)
                                    lineTo(c.x - r, c.y)
                                    close()
                                }
                                val tint = if (hasKeyframeHere) ElectricCyan else Color(0xFFFFD166)
                                if (hasKeyframeHere) {
                                    drawPath(p, color = tint)
                                } else {
                                    drawPath(p, color = tint, style = Stroke(width = 1.5.dp.toPx()))
                                }
                            }
                            Text(
                                text = stringResource(R.string.timeline_keyframe),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (hasKeyframeHere) ElectricCyan else TextPrimary
                            )
                        }
                    }

                    // Duplicate clip button
                    Surface(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(32.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onDuplicateClip)
                            .testTag("adjust_effect_duplicate_button"),
                        shape = RoundedCornerShape(8.dp),
                        color = StudioSurfaceElevated,
                        border = BorderStroke(1.dp, StudioBorder)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.ContentCopy,
                                contentDescription = stringResource(R.string.effect_tool_duplicate),
                                tint = TextPrimary,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }

                    // Delete clip button
                    Surface(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(32.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onDeleteClip)
                            .testTag("delete_effect_clip_button"),
                        shape = RoundedCornerShape(8.dp),
                        color = MotionCoral.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, MotionCoral.copy(alpha = 0.65f))
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = stringResource(R.string.effect_tool_delete),
                                tint = MotionCoral,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 228.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                // 1. Intensity slider (supports keyframes)
                EffectSliderRow(
                    label = if (effectClip.keyframes.isNotEmpty()) {
                        "${stringResource(R.string.effect_intensity_label)} (${effectClip.keyframes.size} KF)"
                    } else {
                        stringResource(R.string.effect_intensity_label)
                    },
                    valueText = "${(activeIntensity * 100).roundToInt()}%",
                    value = activeIntensity,
                    valueRange = 0f..1f,
                    onValueChange = {
                        onUpdateAdjustments(
                            it,
                            effectClip.speed,
                            effectClip.fadeInMs,
                            effectClip.fadeOutMs,
                            false
                        )
                    },
                    onValueChangeFinished = {
                        onUpdateAdjustments(
                            activeIntensity,
                            effectClip.speed,
                            effectClip.fadeInMs,
                            effectClip.fadeOutMs,
                            true
                        )
                    },
                    testTag = "effect_intensity_slider"
                )

                // 2. Speed slider (0.5x .. 2.5x)
                EffectSliderRow(
                    label = stringResource(R.string.effect_speed_label),
                    valueText = String.format(Locale.US, "%.1fx", effectClip.speed),
                    value = effectClip.speed,
                    valueRange = 0.5f..2.5f,
                    onValueChange = {
                        onUpdateAdjustments(
                            activeIntensity,
                            it,
                            effectClip.fadeInMs,
                            effectClip.fadeOutMs,
                            false
                        )
                    },
                    onValueChangeFinished = {
                        onUpdateAdjustments(
                            activeIntensity,
                            effectClip.speed,
                            effectClip.fadeInMs,
                            effectClip.fadeOutMs,
                            true
                        )
                    },
                    testTag = "effect_speed_slider"
                )

                // 3. Fade In slider (0.0s .. 2.5s)
                EffectSliderRow(
                    label = stringResource(R.string.effect_fade_in_label),
                    valueText = String.format(Locale.US, "%.1fs", effectClip.fadeInMs / 1000f),
                    value = effectClip.fadeInMs.toFloat(),
                    valueRange = 0f..2500f,
                    onValueChange = {
                        onUpdateAdjustments(
                            activeIntensity,
                            effectClip.speed,
                            it.roundToInt().toLong(),
                            effectClip.fadeOutMs,
                            false
                        )
                    },
                    onValueChangeFinished = {
                        onUpdateAdjustments(
                            activeIntensity,
                            effectClip.speed,
                            effectClip.fadeInMs,
                            effectClip.fadeOutMs,
                            true
                        )
                    },
                    testTag = "effect_fade_in_slider"
                )

                // 4. Fade Out slider (0.0s .. 2.5s)
                EffectSliderRow(
                    label = stringResource(R.string.effect_fade_out_label),
                    valueText = String.format(Locale.US, "%.1fs", effectClip.fadeOutMs / 1000f),
                    value = effectClip.fadeOutMs.toFloat(),
                    valueRange = 0f..2500f,
                    onValueChange = {
                        onUpdateAdjustments(
                            activeIntensity,
                            effectClip.speed,
                            effectClip.fadeInMs,
                            it.roundToInt().toLong(),
                            false
                        )
                    },
                    onValueChangeFinished = {
                        onUpdateAdjustments(
                            activeIntensity,
                            effectClip.speed,
                            effectClip.fadeInMs,
                            effectClip.fadeOutMs,
                            true
                        )
                    },
                    testTag = "effect_fade_out_slider"
                )
            }
        }
    }
}

@Composable
private fun EffectSliderRow(
    label: String,
    valueText: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
    onValueChangeFinished: () -> Unit,
    testTag: String
) {
    Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = TextSecondary
            )
            Text(
                text = valueText,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = ElectricCyan
            )
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            onValueChangeFinished = onValueChangeFinished,
            valueRange = valueRange,
            colors = SliderDefaults.colors(
                thumbColor = ElectricCyan,
                activeTrackColor = ElectricCyan,
                inactiveTrackColor = StudioSurfaceElevated
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag(testTag)
        )
    }
}

/**
 * Single-level CapCut-style Object Target panel: choose whether the active EffectClip applies
 * to ALL layers, BACKGROUND only, or TEXT layers only.
 */
@Composable
fun EffectObjectBottomPanel(
    effectClip: EffectClip,
    onSelectTarget: (EffectTarget) -> Unit,
    onDone: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("effect_object_panel"),
        shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp),
        color = StudioSurface,
        border = BorderStroke(1.dp, StudioBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            PickerPanelHeader(
                title = stringResource(R.string.effect_target_title),
                activeBadge = effectClip.effect.displayName,
                onDone = onDone,
                doneTestTag = "confirm_effect_object_button"
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                EffectTarget.entries.forEach { target ->
                    val isSelected = effectClip.target == target
                    val icon = when (target) {
                        EffectTarget.ALL -> Icons.Rounded.Layers
                        EffectTarget.BACKGROUND -> Icons.Rounded.Wallpaper
                        EffectTarget.TEXT -> Icons.Rounded.Title
                    }
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onSelectTarget(target) }
                            .testTag("effect_target_option_${target.name.lowercase()}"),
                        shape = RoundedCornerShape(14.dp),
                        color = if (isSelected) StudioSurfaceHighlight else StudioSurfaceElevated,
                        border = BorderStroke(
                            width = if (isSelected) 1.5.dp else 1.dp,
                            color = if (isSelected) ElectricCyan else StudioBorder
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = null,
                                    tint = if (isSelected) ElectricCyan else TextSecondary,
                                    modifier = Modifier.size(22.dp)
                                )
                                Column {
                                    Text(
                                        text = target.label,
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = if (isSelected) ElectricCyan else TextPrimary
                                    )
                                    Text(
                                        text = target.desc,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextSecondary
                                    )
                                }
                            }
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = ElectricCyan,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun formatEffectTime(ms: Long): String {
    val sec = (ms / 1000L).coerceAtLeast(0L)
    return String.format(Locale.US, "%02d:%02d", sec / 60L, sec % 60L)
}
