package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.studio.AnimatedPreviewText
import com.example.studio.StudioTextPreset
import com.example.studio.TextLayer
import com.example.studio.TextPresetCatalog
import com.example.studio.TextStylePalette
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.MotionCoral
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioObsidian
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceElevated
import com.example.ui.theme.StudioSurfaceHighlight
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.util.Locale

@Composable
fun PresetPickerBottomPanel(
    activePresetId: String?,
    onSelectPreset: (StudioTextPreset) -> Unit,
    onDone: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeName = TextPresetCatalog.allPresets
        .find { it.id == activePresetId }?.displayName ?: "Kustom"

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("preset_picker_panel"),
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
                title = stringResource(R.string.text_tool_preset),
                activeBadge = activeName,
                onDone = onDone,
                doneTestTag = "confirm_preset_panel_button"
            )

            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 104.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(240.dp)
                    .testTag("preset_thumbnail_grid"),
                contentPadding = PaddingValues(bottom = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(
                    items = TextPresetCatalog.allPresets,
                    key = { it.id }
                ) { preset ->
                    val selected = preset.id == activePresetId
                    val font = TextPresetCatalog.resolveFont(preset)
                    val anim = TextPresetCatalog.resolveAnimation(preset)
                    val accents = TextStylePalette.accentColorsFor(preset.styleConfig)

                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(88.dp)
                            .clip(RoundedCornerShape(13.dp))
                            .clickable { onSelectPreset(preset) }
                            .testTag("preset_thumb_${preset.id}"),
                        shape = RoundedCornerShape(13.dp),
                        color = if (selected) StudioSurfaceHighlight else StudioSurfaceElevated,
                        border = BorderStroke(
                            width = if (selected) 1.5.dp else 1.dp,
                            color = if (selected) ElectricCyan else StudioBorder
                        )
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp)
                                    .clipToBounds()
                                    .background(
                                        Brush.linearGradient(
                                            colors = listOf(
                                                accents.first().copy(alpha = 0.20f),
                                                StudioObsidian,
                                                accents.last().copy(alpha = 0.20f)
                                            )
                                        )
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                AnimatedPreviewText(
                                    text = "Text",
                                    animation = anim,
                                    progressProvider = { 1f },
                                    fontFamily = font.fontFamily,
                                    fontSize = (18f * font.sizeScale.coerceIn(0.7f, 1.1f)).sp,
                                    letterSpacing = (font.letterSpacingSp * 0.4f).sp,
                                    color = Color(preset.styleConfig.fillColorArgb),
                                    styleConfig = preset.styleConfig,
                                    maxLines = 1,
                                    travelPx = 24f
                                )
                                if (selected) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        tint = ElectricCyan,
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(4.dp)
                                            .size(13.dp)
                                    )
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f)
                                    .padding(horizontal = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = preset.displayName,
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    color = if (selected) ElectricCyan else TextPrimary,
                                    textAlign = TextAlign.Center,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TimingPickerBottomPanel(
    selectedLayer: TextLayer,
    allLayers: List<TextLayer>,
    currentTimeMs: Long,
    totalDurationMs: Long,
    onSeek: (Long) -> Unit,
    onUpdateTiming: (startMs: Long, endMs: Long, commitHistory: Boolean) -> Unit,
    onUpdateSpeed: (Float) -> Unit,
    onToggleLoop: () -> Unit,
    onDone: () -> Unit,
    modifier: Modifier = Modifier
) {
    val startSec = String.format(Locale.US, "%.1fs", selectedLayer.startMs / 1000f)
    val endSec = String.format(Locale.US, "%.1fs", selectedLayer.endMs / 1000f)

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("timing_picker_panel"),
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
                title = stringResource(R.string.text_tool_timing),
                activeBadge = "$startSec – $endSec",
                onDone = onDone,
                doneTestTag = "confirm_timing_panel_button"
            )

            // Mini visual timeline track + live playhead
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(42.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(StudioObsidian)
                    .padding(horizontal = 8.dp, vertical = 6.dp)
            ) {
                val trackW = maxWidth
                val totalF = totalDurationMs.coerceAtLeast(1L).toFloat()

                // All layers bars
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    allLayers.take(3).forEach { layer ->
                        val isCur = layer.id == selectedLayer.id
                        val leftFrac = (layer.startMs / totalF).coerceIn(0f, 1f)
                        val widthFrac = ((layer.endMs - layer.startMs) / totalF).coerceIn(0.05f, 1f - leftFrac)
                        Box(modifier = Modifier.fillMaxWidth()) {
                            Box(
                                modifier = Modifier
                                    .offset(x = trackW * leftFrac)
                                    .width(trackW * widthFrac)
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(if (isCur) ElectricCyan else TextMuted.copy(alpha = 0.45f))
                            )
                        }
                    }
                }

                // Live playhead cursor
                val playFrac = (currentTimeMs / totalF).coerceIn(0f, 1f)
                Box(
                    modifier = Modifier
                        .offset(x = (trackW * playFrac) - 1.dp)
                        .width(2.dp)
                        .height(30.dp)
                        .background(MotionCoral)
                )
            }

            // Trim range slider (startMs..endMs)
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = stringResource(R.string.timing_range_label),
                        style = MaterialTheme.typography.labelMedium,
                        color = TextSecondary
                    )
                    Text(
                        text = "$startSec  →  $endSec",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = ElectricCyan
                    )
                }
                RangeSlider(
                    value = selectedLayer.startMs.toFloat()..selectedLayer.endMs.toFloat(),
                    onValueChange = { range ->
                        val s = ((range.start / 100f).toLong() * 100L).coerceIn(0L, totalDurationMs - 500L)
                        val e = ((range.endInclusive / 100f).toLong() * 100L).coerceIn(s + 500L, totalDurationMs)
                        onUpdateTiming(s, e, false)
                    },
                    onValueChangeFinished = {
                        onUpdateTiming(selectedLayer.startMs, selectedLayer.endMs, true)
                    },
                    valueRange = 0f..totalDurationMs.toFloat(),
                    colors = SliderDefaults.colors(
                        thumbColor = ElectricCyan,
                        activeTrackColor = ElectricCyan,
                        inactiveTrackColor = StudioSurfaceElevated
                    ),
                    modifier = Modifier.height(34.dp)
                )
            }

            // Quick In/Out snap to Playhead
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .height(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable {
                            val newStart = currentTimeMs.coerceAtMost(selectedLayer.endMs - 500L)
                            onUpdateTiming(newStart, selectedLayer.endMs, true)
                        },
                    shape = RoundedCornerShape(10.dp),
                    color = StudioSurfaceElevated,
                    border = BorderStroke(1.dp, StudioBorder)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = stringResource(R.string.timing_set_in),
                            style = MaterialTheme.typography.labelSmall,
                            color = TextPrimary
                        )
                    }
                }
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .height(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable {
                            val newEnd = currentTimeMs.coerceAtLeast(selectedLayer.startMs + 500L)
                            onUpdateTiming(selectedLayer.startMs, newEnd, true)
                        },
                    shape = RoundedCornerShape(10.dp),
                    color = StudioSurfaceElevated,
                    border = BorderStroke(1.dp, StudioBorder)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = stringResource(R.string.timing_set_out),
                            style = MaterialTheme.typography.labelSmall,
                            color = TextPrimary
                        )
                    }
                }
            }

            // Speed pills + Loop toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = stringResource(R.string.timing_speed_label),
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                    listOf(0.5f, 1.0f, 1.5f, 2.0f).forEach { spd ->
                        val active = kotlin.math.abs(selectedLayer.animSpeed - spd) < 0.05f
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onUpdateSpeed(spd) },
                            shape = RoundedCornerShape(8.dp),
                            color = if (active) StudioSurfaceHighlight else StudioSurfaceElevated,
                            border = BorderStroke(1.dp, if (active) ElectricCyan else StudioBorder)
                        ) {
                            Text(
                                text = "${spd}x",
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (active) ElectricCyan else TextPrimary
                            )
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = stringResource(R.string.timing_loop_label),
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                    Switch(
                        checked = selectedLayer.loopAnimation,
                        onCheckedChange = { onToggleLoop() },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = StudioObsidian,
                            checkedTrackColor = ElectricCyan,
                            uncheckedThumbColor = TextSecondary,
                            uncheckedTrackColor = StudioSurfaceElevated
                        )
                    )
                }
            }
        }
    }
}

@Composable
fun LayersPickerBottomPanel(
    textLayers: List<TextLayer>,
    selectedLayerId: String,
    onSelectLayer: (String) -> Unit,
    onAddLayer: () -> Unit,
    onDuplicateLayer: (String) -> Unit,
    onDeleteLayer: (String) -> Unit,
    onMoveLayer: (String, Boolean) -> Unit,
    onDone: () -> Unit,
    modifier: Modifier = Modifier
) {
    val canDelete = textLayers.size > 1
    // Display top-most layer first
    val reversedLayers = textLayers.reversed()

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("layers_picker_panel"),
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
                title = stringResource(R.string.text_tool_layers),
                activeBadge = "${textLayers.size} Lapisan",
                onDone = onDone,
                doneTestTag = "confirm_layers_panel_button"
            )

            Button(
                onClick = onAddLayer,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(42.dp)
                    .testTag("add_text_layer_button"),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ElectricCyan,
                    contentColor = StudioObsidian
                )
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.layer_add_new),
                    fontWeight = FontWeight.Bold
                )
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(190.dp)
                    .testTag("layers_list"),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                itemsIndexed(
                    items = reversedLayers,
                    key = { _, layer -> layer.id }
                ) { revIdx, layer ->
                    val isSelected = layer.id == selectedLayerId
                    val actualIdx = textLayers.lastIndex - revIdx
                    val canMoveUp = actualIdx < textLayers.lastIndex
                    val canMoveDown = actualIdx > 0
                    val timeLabel = String.format(
                        Locale.US,
                        "%.1fs – %.1fs",
                        layer.startMs / 1000f,
                        layer.endMs / 1000f
                    )

                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(13.dp))
                            .clickable { onSelectLayer(layer.id) }
                            .testTag("layer_item_${layer.id}"),
                        shape = RoundedCornerShape(13.dp),
                        color = if (isSelected) StudioSurfaceHighlight else StudioSurfaceElevated,
                        border = BorderStroke(
                            width = if (isSelected) 1.5.dp else 1.dp,
                            color = if (isSelected) ElectricCyan else StudioBorder
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = layer.text,
                                    fontFamily = layer.fontStyle.fontFamily,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) ElectricCyan else TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${layer.fontStyle.displayName} • $timeLabel",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = { onMoveLayer(layer.id, true) },
                                    enabled = canMoveUp,
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.ArrowUpward,
                                        contentDescription = stringResource(R.string.cd_layer_move_up),
                                        tint = if (canMoveUp) TextPrimary else TextMuted.copy(alpha = 0.35f),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                IconButton(
                                    onClick = { onMoveLayer(layer.id, false) },
                                    enabled = canMoveDown,
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.ArrowDownward,
                                        contentDescription = stringResource(R.string.cd_layer_move_down),
                                        tint = if (canMoveDown) TextPrimary else TextMuted.copy(alpha = 0.35f),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                IconButton(
                                    onClick = { onDuplicateLayer(layer.id) },
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.ContentCopy,
                                        contentDescription = stringResource(R.string.cd_layer_duplicate),
                                        tint = TextPrimary,
                                        modifier = Modifier.size(17.dp)
                                    )
                                }
                                IconButton(
                                    onClick = { onDeleteLayer(layer.id) },
                                    enabled = canDelete,
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = stringResource(R.string.cd_layer_delete),
                                        tint = if (canDelete) MotionCoral else TextMuted.copy(alpha = 0.35f),
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
