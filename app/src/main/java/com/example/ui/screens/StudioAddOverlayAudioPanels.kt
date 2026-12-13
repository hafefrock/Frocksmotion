package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Animation
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.VideoLibrary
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
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.studio.AudioClip
import com.example.studio.BuiltInBeatCatalog
import com.example.studio.BuiltInBeatPreset
import com.example.studio.CompositionClip
import com.example.studio.CompositionMediaType
import com.example.studio.OverlayLayer
import com.example.studio.OverlayShape
import com.example.studio.OverlayShapeRenderer
import com.example.studio.TextStylePalette
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.MotionCoral
import com.example.ui.theme.RenderGreen
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioObsidian
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceElevated
import com.example.ui.theme.StudioSurfaceHighlight
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.util.Locale
import kotlin.math.roundToInt

private data class BackdropPreset(
    val id: String,
    val name: String,
    val startArgb: Long,
    val endArgb: Long,
    val accentArgb: Long
)

private val backdropPresets = listOf(
    BackdropPreset("cyber", "Cyber", 0xFF0A1128, 0xFF1A1F38, 0xFF00E5FF),
    BackdropPreset("coral", "Coral", 0xFF280B1C, 0xFF120C1F, 0xFFFF3D6B),
    BackdropPreset("indigo", "Indigo", 0xFF130F2E, 0xFF090A14, 0xFF6C5CE7),
    BackdropPreset("emerald", "Emerald", 0xFF06241B, 0xFF0B141A, 0xFF39FF88),
    BackdropPreset("solar", "Solar", 0xFF2B1406, 0xFF140B0A, 0xFFFF9F1C),
    BackdropPreset("minimal", "Minimal", 0xFF181B26, 0xFF090A0F, 0xFFE2E8F0),
    BackdropPreset("magenta", "Neon Pink", 0xFF2B0726, 0xFF0D0818, 0xFFFF4DCE),
    BackdropPreset("aurora", "Aurora", 0xFF08222B, 0xFF0F1526, 0xFF38BDF8)
)

// =====================================================================
// TIER 1: COMPACT SUB-TOOLBARS (Matching TextSubBottomBar / EffectSubBottomBar)
// =====================================================================

@Composable
fun AddSubBottomBar(
    clipCount: Int,
    onBackClick: () -> Unit,
    onPickMediaReplace: () -> Unit,
    onPickMediaAppend: () -> Unit,
    onOpenBackdropPicker: () -> Unit,
    onDuplicateClip: () -> Unit,
    onDeleteClip: () -> Unit,
    modifier: Modifier = Modifier
) {
    val canDelete = clipCount > 1
    StudioSubBottomBarScaffold(
        testTag = "add_sub_bottom_bar",
        backTestTag = "close_add_foldout_button",
        onBackClick = onBackClick
    ) {
        StudioSubBarItem(
            icon = Icons.Rounded.VideoLibrary,
            label = stringResource(R.string.add_tool_replace),
            onClick = onPickMediaReplace,
            modifier = Modifier.testTag("add_replace_media_button")
        )
        StudioSubBarItem(
            icon = Icons.Rounded.AddPhotoAlternate,
            label = stringResource(R.string.add_tool_append),
            onClick = onPickMediaAppend,
            modifier = Modifier.testTag("add_append_media_button")
        )
        StudioSubBarItem(
            icon = Icons.Rounded.Wallpaper,
            label = stringResource(R.string.add_tool_backdrop),
            onClick = onOpenBackdropPicker,
            modifier = Modifier.testTag("add_backdrop_picker_button")
        )
        StudioSubBarItem(
            icon = Icons.Rounded.ContentCopy,
            label = stringResource(R.string.effect_tool_duplicate),
            onClick = onDuplicateClip,
            modifier = Modifier.testTag("add_duplicate_clip_button")
        )
        StudioSubBarItem(
            icon = Icons.Rounded.DeleteOutline,
            label = stringResource(R.string.effect_tool_delete),
            enabled = canDelete,
            tint = if (canDelete) MotionCoral else TextMuted.copy(alpha = 0.4f),
            onClick = onDeleteClip,
            modifier = Modifier.testTag("add_delete_clip_button")
        )
    }
}

@Composable
fun OverlaySubBottomBar(
    hasSelectedOverlay: Boolean,
    onBackClick: () -> Unit,
    onImportImageOverlay: () -> Unit,
    onOpenStickerPicker: () -> Unit,
    onOpenStylePanel: () -> Unit,
    onOpenAnimPanel: () -> Unit,
    onResetOverlayTransform: () -> Unit,
    onDuplicateOverlay: () -> Unit,
    onDeleteOverlay: () -> Unit,
    modifier: Modifier = Modifier
) {
    StudioSubBottomBarScaffold(
        testTag = "overlay_sub_bottom_bar",
        backTestTag = "close_overlay_foldout_button",
        onBackClick = onBackClick
    ) {
        StudioSubBarItem(
            icon = Icons.Rounded.AddPhotoAlternate,
            label = stringResource(R.string.overlay_tool_import),
            onClick = onImportImageOverlay,
            modifier = Modifier.testTag("overlay_import_image_button")
        )
        StudioSubBarItem(
            icon = Icons.Rounded.Star,
            label = stringResource(R.string.overlay_tool_sticker),
            onClick = onOpenStickerPicker,
            modifier = Modifier.testTag("overlay_tool_sticker_button")
        )
        StudioSubBarItem(
            icon = Icons.Rounded.Palette,
            label = stringResource(R.string.overlay_tool_style),
            enabled = hasSelectedOverlay,
            onClick = onOpenStylePanel,
            modifier = Modifier.testTag("overlay_tool_style_button")
        )
        StudioSubBarItem(
            icon = Icons.Rounded.Animation,
            label = stringResource(R.string.overlay_tool_anim),
            enabled = hasSelectedOverlay,
            onClick = onOpenAnimPanel,
            modifier = Modifier.testTag("overlay_tool_anim_button")
        )
        StudioSubBarItem(
            icon = Icons.Rounded.RestartAlt,
            label = stringResource(R.string.overlay_tool_reset),
            enabled = hasSelectedOverlay,
            onClick = onResetOverlayTransform,
            modifier = Modifier.testTag("overlay_tool_reset_button")
        )
        StudioSubBarItem(
            icon = Icons.Rounded.ContentCopy,
            label = stringResource(R.string.effect_tool_duplicate),
            enabled = hasSelectedOverlay,
            onClick = onDuplicateOverlay,
            modifier = Modifier.testTag("overlay_tool_duplicate_button")
        )
        StudioSubBarItem(
            icon = Icons.Rounded.DeleteOutline,
            label = stringResource(R.string.effect_tool_delete),
            enabled = hasSelectedOverlay,
            tint = if (hasSelectedOverlay) MotionCoral else TextMuted.copy(alpha = 0.4f),
            onClick = onDeleteOverlay,
            modifier = Modifier.testTag("overlay_tool_delete_button")
        )
    }
}

@Composable
fun AudioSubBottomBar(
    selectedAudio: AudioClip?,
    onBackClick: () -> Unit,
    onImportAudioFile: () -> Unit,
    onOpenBeatPicker: () -> Unit,
    onOpenAdjustPanel: () -> Unit,
    onToggleMute: () -> Unit,
    onDuplicateAudio: () -> Unit,
    onDeleteAudio: () -> Unit,
    modifier: Modifier = Modifier
) {
    val hasSelectedAudio = selectedAudio != null
    val isMuted = selectedAudio?.muted == true
    StudioSubBottomBarScaffold(
        testTag = "audio_sub_bottom_bar",
        backTestTag = "close_audio_foldout_button",
        onBackClick = onBackClick
    ) {
        StudioSubBarItem(
            icon = Icons.Rounded.LibraryMusic,
            label = stringResource(R.string.audio_tool_import),
            onClick = onImportAudioFile,
            modifier = Modifier.testTag("audio_import_button")
        )
        StudioSubBarItem(
            icon = Icons.Rounded.GraphicEq,
            label = stringResource(R.string.audio_tool_beat),
            onClick = onOpenBeatPicker,
            modifier = Modifier.testTag("audio_tool_beat_button")
        )
        StudioSubBarItem(
            icon = Icons.Rounded.Tune,
            label = stringResource(R.string.audio_tool_adjust),
            enabled = hasSelectedAudio,
            onClick = onOpenAdjustPanel,
            modifier = Modifier.testTag("audio_tool_adjust_button")
        )
        StudioSubBarItem(
            icon = if (isMuted) Icons.AutoMirrored.Rounded.VolumeOff else Icons.AutoMirrored.Rounded.VolumeUp,
            label = stringResource(if (isMuted) R.string.audio_tool_unmute else R.string.audio_tool_mute),
            enabled = hasSelectedAudio,
            tint = when {
                !hasSelectedAudio -> TextMuted.copy(alpha = 0.4f)
                isMuted -> MotionCoral
                else -> RenderGreen
            },
            onClick = onToggleMute,
            modifier = Modifier.testTag("audio_tool_mute_button")
        )
        StudioSubBarItem(
            icon = Icons.Rounded.ContentCopy,
            label = stringResource(R.string.effect_tool_duplicate),
            enabled = hasSelectedAudio,
            onClick = onDuplicateAudio,
            modifier = Modifier.testTag("audio_tool_duplicate_button")
        )
        StudioSubBarItem(
            icon = Icons.Rounded.DeleteOutline,
            label = stringResource(R.string.effect_tool_delete),
            enabled = hasSelectedAudio,
            tint = if (hasSelectedAudio) MotionCoral else TextMuted.copy(alpha = 0.4f),
            onClick = onDeleteAudio,
            modifier = Modifier.testTag("audio_tool_delete_button")
        )
    }
}

@Composable
private fun StudioSubBottomBarScaffold(
    testTag: String,
    backTestTag: String,
    onBackClick: () -> Unit,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag),
        color = StudioSurface,
        border = BorderStroke(1.dp, StudioBorder.copy(alpha = 0.65f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .clickable(onClick = onBackClick)
                    .testTag(backTestTag),
                shape = RoundedCornerShape(14.dp),
                color = StudioSurfaceElevated,
                border = BorderStroke(1.dp, StudioBorder)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.action_close),
                        tint = TextPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Row(
                modifier = Modifier
                    .weight(1f)
                    .horizontalScroll(rememberScrollState()),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                content()
            }
        }
    }
}

@Composable
private fun StudioSubBarItem(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    tint: Color = if (enabled) TextPrimary else TextMuted.copy(alpha = 0.4f)
) {
    Column(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .width(66.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(Color.Transparent)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(vertical = 8.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = tint,
            modifier = Modifier.size(22.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold
            ),
            color = tint,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

// =====================================================================
// TIER 2: DEDICATED PICKER & ADJUST PANELS (Matching PickerPanelHeader + Grids)
// =====================================================================

@Composable
fun BackdropPickerBottomPanel(
    selectedClip: CompositionClip,
    onSetProceduralMode: () -> Unit,
    onApplyBackdropGradient: (Long, Long, Long) -> Unit,
    onDone: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeBadge = when (selectedClip.mediaType) {
        CompositionMediaType.PROCEDURAL -> stringResource(R.string.add_mode_motion)
        CompositionMediaType.COLOR -> backdropPresets.find { it.startArgb == selectedClip.bgColorArgb }?.name ?: "Gradien"
        CompositionMediaType.IMAGE -> "Foto"
        CompositionMediaType.VIDEO -> "Video"
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("backdrop_picker_panel"),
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
                title = stringResource(R.string.add_backdrop_title),
                activeBadge = activeBadge,
                onDone = onDone,
                doneTestTag = "confirm_backdrop_panel_button"
            )

            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 94.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(216.dp)
                    .testTag("backdrop_thumbnail_grid"),
                contentPadding = PaddingValues(bottom = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item(key = "motion_procedural") {
                    val isSelected = selectedClip.mediaType == CompositionMediaType.PROCEDURAL
                    BackdropMiniThumbnail(
                        label = stringResource(R.string.add_mode_motion),
                        startColor = Color(0xFF0E1324),
                        endColor = Color(0xFF1A1F38),
                        accentColor = ElectricCyan,
                        selected = isSelected,
                        isProcedural = true,
                        onClick = onSetProceduralMode,
                        testTag = "backdrop_thumb_motion"
                    )
                }

                items(items = backdropPresets, key = { it.id }) { preset ->
                    val isSelected = selectedClip.mediaType == CompositionMediaType.COLOR &&
                        selectedClip.bgColorArgb == preset.startArgb
                    BackdropMiniThumbnail(
                        label = preset.name,
                        startColor = Color(preset.startArgb),
                        endColor = Color(preset.endArgb),
                        accentColor = Color(preset.accentArgb),
                        selected = isSelected,
                        isProcedural = false,
                        onClick = {
                            onApplyBackdropGradient(preset.startArgb, preset.endArgb, preset.accentArgb)
                        },
                        testTag = "backdrop_thumb_${preset.id}"
                    )
                }
            }
        }
    }
}

@Composable
private fun BackdropMiniThumbnail(
    label: String,
    startColor: Color,
    endColor: Color,
    accentColor: Color,
    selected: Boolean,
    isProcedural: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(88.dp)
            .clip(RoundedCornerShape(13.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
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
                    .background(Brush.linearGradient(listOf(startColor, endColor, accentColor.copy(alpha = 0.25f)))),
                contentAlignment = Alignment.Center
            ) {
                if (isProcedural) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = ElectricCyan,
                        modifier = Modifier.size(22.dp)
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(Brush.radialGradient(listOf(accentColor, accentColor.copy(alpha = 0.1f))))
                    )
                }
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
                    text = label,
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

@Composable
fun OverlayStickerPickerBottomPanel(
    selectedOverlay: OverlayLayer?,
    overlayCount: Int,
    onAddSticker: (OverlayShape) -> Unit,
    onDone: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeBadge = selectedOverlay?.name ?: "${OverlayShape.entries.size} Stiker"

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("overlay_sticker_picker_panel"),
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
                title = stringResource(R.string.overlay_tool_sticker),
                activeBadge = if (overlayCount > 0) "$activeBadge ($overlayCount)" else activeBadge,
                onDone = onDone,
                doneTestTag = "confirm_overlay_sticker_button"
            )

            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 94.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(230.dp)
                    .testTag("overlay_sticker_grid"),
                contentPadding = PaddingValues(bottom = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(items = OverlayShape.entries, key = { it.id }) { shape ->
                    val isSelected = selectedOverlay != null && selectedOverlay.shape == shape
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(88.dp)
                            .clip(RoundedCornerShape(13.dp))
                            .clickable { onAddSticker(shape) }
                            .testTag("overlay_sticker_${shape.id}"),
                        shape = RoundedCornerShape(13.dp),
                        color = if (isSelected) StudioSurfaceHighlight else StudioSurfaceElevated,
                        border = BorderStroke(
                            width = if (isSelected) 1.5.dp else 1.dp,
                            color = if (isSelected) ElectricCyan else StudioBorder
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
                                                ElectricCyan.copy(alpha = 0.14f),
                                                StudioObsidian,
                                                Color(0xFF6C5CE7).copy(alpha = 0.18f)
                                            )
                                        )
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Canvas(modifier = Modifier.size(28.dp)) {
                                    OverlayShapeRenderer.drawComposeShape(
                                        scope = this,
                                        shape = shape,
                                        color = if (isSelected) ElectricCyan else TextPrimary,
                                        alpha = 1f
                                    )
                                }
                                if (isSelected) {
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
                                    text = shape.label,
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    color = if (isSelected) ElectricCyan else TextPrimary,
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
fun OverlayStyleBottomPanel(
    selectedOverlay: OverlayLayer,
    onUpdateOverlayTint: (Long) -> Unit,
    onUpdateOverlayOpacity: (Float, Boolean) -> Unit,
    onResetOverlayTransform: () -> Unit,
    onDuplicateOverlay: () -> Unit,
    onDeleteOverlay: () -> Unit,
    onDone: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("overlay_style_panel"),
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
                title = stringResource(R.string.overlay_tool_style),
                activeBadge = selectedOverlay.name,
                onDone = onDone,
                doneTestTag = "confirm_overlay_style_button"
            )

            // Action strip matching EffectAdjustBottomPanel
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = StudioSurfaceElevated,
                    border = BorderStroke(1.dp, StudioBorder)
                ) {
                    Text(
                        text = "${formatPanelTime(selectedOverlay.startMs)}–${formatPanelTime(selectedOverlay.endMs)}",
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    PanelIconButton(
                        icon = Icons.Rounded.RestartAlt,
                        contentDescription = stringResource(R.string.overlay_tool_reset),
                        onClick = onResetOverlayTransform,
                        testTag = "overlay_style_reset_button"
                    )
                    PanelIconButton(
                        icon = Icons.Rounded.ContentCopy,
                        contentDescription = stringResource(R.string.effect_tool_duplicate),
                        onClick = onDuplicateOverlay,
                        testTag = "overlay_style_duplicate_button"
                    )
                    PanelIconButton(
                        icon = Icons.Rounded.DeleteOutline,
                        contentDescription = stringResource(R.string.effect_tool_delete),
                        tint = MotionCoral,
                        bgColor = MotionCoral.copy(alpha = 0.14f),
                        borderColor = MotionCoral.copy(alpha = 0.65f),
                        onClick = onDeleteOverlay,
                        testTag = "overlay_style_delete_button"
                    )
                }
            }

            // Color swatches (34dp circles like TextStylePickerPanel)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextStylePalette.solidColors.forEach { argb ->
                    val selected = selectedOverlay.tintColorArgb == argb
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(Color(argb))
                            .border(
                                width = if (selected) 2.5.dp else 1.dp,
                                color = if (selected) ElectricCyan else Color.White.copy(alpha = 0.25f),
                                shape = CircleShape
                            )
                            .clickable { onUpdateOverlayTint(argb) }
                    )
                }
            }

            StudioPanelSliderRow(
                label = stringResource(R.string.style_opacity_label),
                valueText = "${(selectedOverlay.opacity * 100).roundToInt()}%",
                value = selectedOverlay.opacity,
                valueRange = 0.1f..1f,
                accentColor = ElectricCyan,
                onValueChange = { onUpdateOverlayOpacity(it, false) },
                onValueChangeFinished = { onUpdateOverlayOpacity(selectedOverlay.opacity, true) },
                testTag = "overlay_opacity_slider"
            )
        }
    }
}

@Composable
fun AudioBeatPickerBottomPanel(
    selectedAudio: AudioClip?,
    audioCount: Int,
    onAddBuiltInBeat: (BuiltInBeatPreset) -> Unit,
    onDone: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeBadge = selectedAudio?.title ?: "${BuiltInBeatCatalog.allBeats.size} Beat"

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("audio_beat_picker_panel"),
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
                title = stringResource(R.string.audio_tool_beat),
                activeBadge = if (audioCount > 0) "$activeBadge ($audioCount)" else activeBadge,
                onDone = onDone,
                doneTestTag = "confirm_audio_beat_button"
            )

            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 104.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(216.dp)
                    .testTag("audio_beat_grid"),
                contentPadding = PaddingValues(bottom = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(items = BuiltInBeatCatalog.allBeats, key = { it.id }) { beat ->
                    val isSelected = selectedAudio?.presetBeatId == beat.id
                    val accent = Color(beat.accentArgb)
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(92.dp)
                            .clip(RoundedCornerShape(13.dp))
                            .clickable { onAddBuiltInBeat(beat) }
                            .testTag("audio_beat_${beat.id}"),
                        shape = RoundedCornerShape(13.dp),
                        color = if (isSelected) StudioSurfaceHighlight else StudioSurfaceElevated,
                        border = BorderStroke(
                            width = if (isSelected) 1.5.dp else 1.dp,
                            color = if (isSelected) accent else StudioBorder
                        )
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(56.dp)
                                    .clipToBounds()
                                    .background(
                                        Brush.linearGradient(
                                            listOf(
                                                accent.copy(alpha = 0.24f),
                                                StudioObsidian,
                                                accent.copy(alpha = 0.14f)
                                            )
                                        )
                                    )
                            ) {
                                // Mini waveform preview
                                Canvas(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(horizontal = 12.dp, vertical = 12.dp)
                                ) {
                                    val bars = 12
                                    val slotW = size.width / bars
                                    val barW = slotW * 0.55f
                                    for (i in 0 until bars) {
                                        val waveH = size.height * (0.28f + 0.72f * kotlin.math.abs(
                                            kotlin.math.sin((i + 1) * 0.85f + beat.bpm * 0.05f)
                                        ))
                                        drawRoundRect(
                                            color = accent.copy(alpha = if (isSelected) 0.95f else 0.72f),
                                            topLeft = Offset(i * slotW, (size.height - waveH) * 0.5f),
                                            size = Size(barW, waveH),
                                            cornerRadius = CornerRadius(3f, 3f)
                                        )
                                    }
                                }

                                Surface(
                                    modifier = Modifier
                                        .align(Alignment.TopStart)
                                        .padding(4.dp),
                                    shape = RoundedCornerShape(6.dp),
                                    color = StudioObsidian.copy(alpha = 0.7f)
                                ) {
                                    Text(
                                        text = "${beat.bpm} BPM",
                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                        color = accent
                                    )
                                }

                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        tint = accent,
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
                                    text = beat.title,
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    color = if (isSelected) accent else TextPrimary,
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
fun AudioAdjustBottomPanel(
    selectedAudio: AudioClip,
    onUpdateAudioSettings: (volume: Float, fadeInMs: Long, fadeOutMs: Long, muted: Boolean, commit: Boolean) -> Unit,
    onDuplicateAudio: () -> Unit,
    onDeleteAudio: () -> Unit,
    onDone: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("audio_adjust_panel"),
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
                title = stringResource(R.string.audio_tool_adjust),
                activeBadge = selectedAudio.title,
                onDone = onDone,
                doneTestTag = "confirm_audio_adjust_button"
            )

            // Action strip matching EffectAdjustBottomPanel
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
                            text = "${formatPanelTime(selectedAudio.startMs)}–${formatPanelTime(selectedAudio.endMs)}",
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
                            .clickable {
                                onUpdateAudioSettings(
                                    selectedAudio.volume,
                                    selectedAudio.fadeInMs,
                                    selectedAudio.fadeOutMs,
                                    !selectedAudio.muted,
                                    true
                                )
                            }
                            .testTag("audio_adjust_mute_toggle"),
                        shape = RoundedCornerShape(8.dp),
                        color = if (selectedAudio.muted) MotionCoral.copy(alpha = 0.15f) else StudioSurfaceElevated,
                        border = BorderStroke(
                            1.dp,
                            if (selectedAudio.muted) MotionCoral else RenderGreen.copy(alpha = 0.55f)
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = if (selectedAudio.muted) Icons.AutoMirrored.Rounded.VolumeOff else Icons.AutoMirrored.Rounded.VolumeUp,
                                contentDescription = null,
                                tint = if (selectedAudio.muted) MotionCoral else RenderGreen,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = stringResource(if (selectedAudio.muted) R.string.audio_tool_mute else R.string.audio_tool_unmute),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (selectedAudio.muted) MotionCoral else RenderGreen
                            )
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    PanelIconButton(
                        icon = Icons.Rounded.ContentCopy,
                        contentDescription = stringResource(R.string.effect_tool_duplicate),
                        onClick = onDuplicateAudio,
                        testTag = "audio_adjust_duplicate_button"
                    )
                    PanelIconButton(
                        icon = Icons.Rounded.DeleteOutline,
                        contentDescription = stringResource(R.string.effect_tool_delete),
                        tint = MotionCoral,
                        bgColor = MotionCoral.copy(alpha = 0.14f),
                        borderColor = MotionCoral.copy(alpha = 0.65f),
                        onClick = onDeleteAudio,
                        testTag = "audio_adjust_delete_button"
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 220.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                StudioPanelSliderRow(
                    label = stringResource(R.string.audio_volume_label),
                    valueText = "${(selectedAudio.volume * 100).roundToInt()}%",
                    value = selectedAudio.volume,
                    valueRange = 0f..1f,
                    accentColor = RenderGreen,
                    onValueChange = {
                        onUpdateAudioSettings(it, selectedAudio.fadeInMs, selectedAudio.fadeOutMs, selectedAudio.muted, false)
                    },
                    onValueChangeFinished = {
                        onUpdateAudioSettings(selectedAudio.volume, selectedAudio.fadeInMs, selectedAudio.fadeOutMs, selectedAudio.muted, true)
                    },
                    testTag = "audio_volume_slider"
                )

                StudioPanelSliderRow(
                    label = stringResource(R.string.effect_fade_in_label),
                    valueText = String.format(Locale.US, "%.1fs", selectedAudio.fadeInMs / 1000f),
                    value = selectedAudio.fadeInMs.toFloat(),
                    valueRange = 0f..2000f,
                    accentColor = ElectricCyan,
                    onValueChange = {
                        onUpdateAudioSettings(selectedAudio.volume, it.roundToInt().toLong(), selectedAudio.fadeOutMs, selectedAudio.muted, false)
                    },
                    onValueChangeFinished = {
                        onUpdateAudioSettings(selectedAudio.volume, selectedAudio.fadeInMs, selectedAudio.fadeOutMs, selectedAudio.muted, true)
                    },
                    testTag = "audio_fade_in_slider"
                )

                StudioPanelSliderRow(
                    label = stringResource(R.string.effect_fade_out_label),
                    valueText = String.format(Locale.US, "%.1fs", selectedAudio.fadeOutMs / 1000f),
                    value = selectedAudio.fadeOutMs.toFloat(),
                    valueRange = 0f..2000f,
                    accentColor = ElectricCyan,
                    onValueChange = {
                        onUpdateAudioSettings(selectedAudio.volume, selectedAudio.fadeInMs, it.roundToInt().toLong(), selectedAudio.muted, false)
                    },
                    onValueChangeFinished = {
                        onUpdateAudioSettings(selectedAudio.volume, selectedAudio.fadeInMs, selectedAudio.fadeOutMs, selectedAudio.muted, true)
                    },
                    testTag = "audio_fade_out_slider"
                )
            }
        }
    }
}

@Composable
private fun PanelIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    testTag: String,
    tint: Color = TextPrimary,
    bgColor: Color = StudioSurfaceElevated,
    borderColor: Color = StudioBorder
) {
    Surface(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .size(32.dp)
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(8.dp),
        color = bgColor,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = tint,
                modifier = Modifier.size(15.dp)
            )
        }
    }
}

@Composable
private fun StudioPanelSliderRow(
    label: String,
    valueText: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    accentColor: Color,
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
                color = accentColor
            )
        }
        Slider(
            value = value.coerceIn(valueRange.start, valueRange.endInclusive),
            onValueChange = onValueChange,
            onValueChangeFinished = onValueChangeFinished,
            valueRange = valueRange,
            colors = SliderDefaults.colors(
                thumbColor = accentColor,
                activeTrackColor = accentColor,
                inactiveTrackColor = StudioSurfaceElevated
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag(testTag)
        )
    }
}

private fun formatPanelTime(ms: Long): String {
    val sec = (ms / 1000L).coerceAtLeast(0L)
    return String.format(Locale.US, "%02d:%02d", sec / 60L, sec % 60L)
}
