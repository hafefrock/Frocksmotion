package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Animation
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.FontDownload
import androidx.compose.material.icons.rounded.FormatSize
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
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
import com.example.studio.AnimSlotMode
import com.example.studio.AnimatedPreviewText
import com.example.studio.StudioAnimationCatalog
import com.example.studio.StudioFontCatalog
import com.example.studio.StudioFontStyle
import com.example.studio.StudioTextAnimation
import java.util.Locale
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioObsidian
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceElevated
import com.example.ui.theme.StudioSurfaceHighlight
import com.example.ui.theme.SyneFontFamily
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

/**
 * CapCut-style Text sub-toolbar: [Back] [TEXT] [FONT] [GAYA] [FORMAT] [ANIMASI] [PRESET] [TIMING] [LAPISAN]
 */
@Composable
fun TextSubBottomBar(
    layersCount: Int,
    onBackClick: () -> Unit,
    onEditTextClick: () -> Unit,
    onOpenFontPicker: () -> Unit,
    onOpenStylePicker: () -> Unit,
    onOpenFormatPicker: () -> Unit,
    onOpenAnimationPicker: () -> Unit,
    onOpenPresetPicker: () -> Unit,
    onOpenTimingPicker: () -> Unit,
    onOpenLayersPicker: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("text_sub_bottom_bar"),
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
            // Back to main bottom bar
            Surface(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .clickable(onClick = onBackClick)
                    .testTag("close_text_foldout_button"),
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
                TextSubBarItem(
                    icon = Icons.Rounded.EditNote,
                    label = stringResource(R.string.text_tool_edit),
                    onClick = onEditTextClick,
                    modifier = Modifier.testTag("text_tool_edit_button")
                )

                TextSubBarItem(
                    icon = Icons.Rounded.FontDownload,
                    label = stringResource(R.string.text_tool_font),
                    onClick = onOpenFontPicker,
                    modifier = Modifier.testTag("text_tool_font_button")
                )

                TextSubBarItem(
                    icon = Icons.Rounded.Palette,
                    label = stringResource(R.string.text_tool_style),
                    onClick = onOpenStylePicker,
                    modifier = Modifier.testTag("text_tool_style_button")
                )

                TextSubBarItem(
                    icon = Icons.Rounded.FormatSize,
                    label = stringResource(R.string.text_tool_format),
                    onClick = onOpenFormatPicker,
                    modifier = Modifier.testTag("text_tool_format_button")
                )

                TextSubBarItem(
                    icon = Icons.Rounded.Animation,
                    label = stringResource(R.string.text_tool_animation),
                    onClick = onOpenAnimationPicker,
                    modifier = Modifier.testTag("text_tool_animation_button")
                )

                TextSubBarItem(
                    icon = Icons.Rounded.AutoFixHigh,
                    label = stringResource(R.string.text_tool_preset),
                    onClick = onOpenPresetPicker,
                    modifier = Modifier.testTag("text_tool_preset_button")
                )

                TextSubBarItem(
                    icon = Icons.Rounded.Tune,
                    label = stringResource(R.string.text_tool_timing),
                    onClick = onOpenTimingPicker,
                    modifier = Modifier.testTag("text_tool_timing_button")
                )

                TextSubBarItem(
                    icon = Icons.Rounded.Layers,
                    label = if (layersCount > 1) {
                        "${stringResource(R.string.text_tool_layers)} ($layersCount)"
                    } else {
                        stringResource(R.string.text_tool_layers)
                    },
                    onClick = onOpenLayersPicker,
                    modifier = Modifier.testTag("text_tool_layers_button")
                )
            }
        }
    }
}

@Composable
private fun TextSubBarItem(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .width(66.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(Color.Transparent)
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = TextPrimary,
            modifier = Modifier.size(22.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold
            ),
            color = TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Single-level CapCut-style Font Picker panel (no nested fold-out inside a fold-out).
 */
@Composable
fun FontPickerBottomPanel(
    selectedFontStyle: StudioFontStyle,
    onSelectFontStyle: (StudioFontStyle) -> Unit,
    onDone: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("font_picker_panel"),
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
                title = stringResource(R.string.text_tool_font),
                activeBadge = selectedFontStyle.displayName,
                onDone = onDone,
                doneTestTag = "confirm_font_panel_button"
            )

            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 94.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(240.dp)
                    .testTag("font_style_thumbnail_grid"),
                contentPadding = PaddingValues(bottom = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(
                    items = StudioFontCatalog.allFonts,
                    key = { it.id }
                ) { fontStyle ->
                    FontStyleMiniThumbnail(
                        fontStyle = fontStyle,
                        selected = fontStyle == selectedFontStyle,
                        onClick = { onSelectFontStyle(fontStyle) }
                    )
                }
            }
        }
    }
}

/**
 * Single-level CapCut-style Animation Picker panel with Masuk / Keluar / Loop tabs.
 * Lightweight by design: idle cards render at a static resting pose; only the tapped card runs
 * a short 2-cycle preview burst via graphicsLayer without constant background rendering.
 */
@Composable
fun AnimationPickerBottomPanel(
    activeSlot: AnimSlotMode,
    inAnimation: StudioTextAnimation,
    outAnimation: StudioTextAnimation,
    loopAnimationEffect: StudioTextAnimation,
    inDurationMs: Long,
    outDurationMs: Long,
    selectedFontStyle: StudioFontStyle,
    onSelectSlot: (AnimSlotMode) -> Unit,
    onSelectAnimation: (StudioTextAnimation) -> Unit,
    onUpdateSlotDuration: (Long, Boolean) -> Unit,
    onDone: () -> Unit,
    modifier: Modifier = Modifier
) {
    val selectedAnimation = when (activeSlot) {
        AnimSlotMode.IN -> inAnimation
        AnimSlotMode.OUT -> outAnimation
        AnimSlotMode.LOOP -> loopAnimationEffect
    }
    var previewingId by remember { mutableStateOf<String?>(null) }
    var previewTrigger by remember { mutableStateOf(0) }
    val previewAnimatable = remember { Animatable(1f) }

    LaunchedEffect(previewingId, previewTrigger, activeSlot) {
        val id = previewingId
        if (id != null && id != "none") {
            repeat(2) {
                if (activeSlot == AnimSlotMode.OUT) {
                    previewAnimatable.snapTo(1f)
                    previewAnimatable.animateTo(
                        targetValue = 0f,
                        animationSpec = tween(durationMillis = 1100, easing = LinearEasing)
                    )
                } else {
                    previewAnimatable.snapTo(0f)
                    previewAnimatable.animateTo(
                        targetValue = 1f,
                        animationSpec = tween(durationMillis = 1200, easing = LinearEasing)
                    )
                }
            }
            previewingId = null
        }
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("animation_picker_panel"),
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
                title = stringResource(R.string.text_tool_animation),
                activeBadge = "${selectedAnimation.displayName} • ${StudioAnimationCatalog.allAnimations.size}",
                onDone = onDone,
                doneTestTag = "confirm_animation_panel_button"
            )

            // Masuk / Keluar / Loop mode tabs
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val slots = listOf(
                    AnimSlotMode.IN to stringResource(R.string.anim_mode_in),
                    AnimSlotMode.OUT to stringResource(R.string.anim_mode_out),
                    AnimSlotMode.LOOP to stringResource(R.string.anim_mode_loop)
                )
                slots.forEach { (slot, label) ->
                    val isTabSelected = activeSlot == slot
                    val hasAssigned = when (slot) {
                        AnimSlotMode.IN -> inAnimation.id != "none"
                        AnimSlotMode.OUT -> outAnimation.id != "none"
                        AnimSlotMode.LOOP -> loopAnimationEffect.id != "none"
                    }
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .height(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onSelectSlot(slot) }
                            .testTag("anim_slot_${slot.name.lowercase()}"),
                        shape = RoundedCornerShape(10.dp),
                        color = if (isTabSelected) StudioSurfaceHighlight else StudioSurfaceElevated,
                        border = BorderStroke(
                            width = if (isTabSelected) 1.5.dp else 1.dp,
                            color = if (isTabSelected) ElectricCyan else StudioBorder
                        )
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = if (hasAssigned) "$label •" else label,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = if (isTabSelected) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = if (isTabSelected) ElectricCyan else TextSecondary
                            )
                        }
                    }
                }
            }

            if (activeSlot != AnimSlotMode.LOOP) {
                val currentDurMs = if (activeSlot == AnimSlotMode.IN) inDurationMs else outDurationMs
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = stringResource(R.string.anim_duration_label),
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                    Slider(
                        value = currentDurMs.toFloat(),
                        onValueChange = { onUpdateSlotDuration(it.toLong(), false) },
                        onValueChangeFinished = { onUpdateSlotDuration(currentDurMs, true) },
                        valueRange = 300f..2500f,
                        colors = SliderDefaults.colors(
                            thumbColor = ElectricCyan,
                            activeTrackColor = ElectricCyan,
                            inactiveTrackColor = StudioSurfaceElevated
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(28.dp)
                    )
                    Text(
                        text = String.format(Locale.US, "%.1fs", currentDurMs / 1000f),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = ElectricCyan
                    )
                }
            }

            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 94.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(206.dp)
                    .testTag("animation_thumbnail_grid"),
                contentPadding = PaddingValues(bottom = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(
                    items = StudioAnimationCatalog.allAnimations,
                    key = { it.id }
                ) { animation ->
                    val isPreviewing = previewingId == animation.id
                    AnimationMiniThumbnail(
                        animation = animation,
                        fontStyle = selectedFontStyle,
                        progressProvider = if (isPreviewing) {
                            { previewAnimatable.value }
                        } else {
                            { animation.restingPoseProgress }
                        },
                        selected = animation == selectedAnimation,
                        onClick = {
                            previewingId = animation.id
                            previewTrigger++
                            onSelectAnimation(animation)
                        }
                    )
                }
            }
        }
    }
}

@Composable
internal fun PickerPanelHeader(
    title: String,
    activeBadge: String,
    onDone: () -> Unit,
    doneTestTag: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold
                ),
                color = TextPrimary
            )
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = StudioSurfaceElevated,
                border = BorderStroke(1.dp, StudioBorder)
            ) {
                Text(
                    text = activeBadge,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    style = MaterialTheme.typography.labelSmall,
                    color = ElectricCyan
                )
            }
        }

        IconButton(
            onClick = onDone,
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .size(40.dp)
                .clip(CircleShape)
                .background(ElectricCyan)
                .testTag(doneTestTag)
        ) {
            Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = stringResource(R.string.action_apply),
                tint = StudioObsidian,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun FontStyleMiniThumbnail(
    fontStyle: StudioFontStyle,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(88.dp)
            .clip(RoundedCornerShape(13.dp))
            .clickable(onClick = onClick)
            .testTag("font_thumb_${fontStyle.id}"),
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
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                fontStyle.accentStart.copy(alpha = 0.24f),
                                StudioObsidian,
                                fontStyle.accentEnd.copy(alpha = 0.22f)
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = fontStyle.sampleGlyph,
                    fontFamily = fontStyle.fontFamily,
                    fontSize = (20f * fontStyle.sizeScale.coerceIn(0.68f, 1.15f)).sp,
                    letterSpacing = (fontStyle.letterSpacingSp * 0.5f).sp,
                    color = if (selected) ElectricCyan else TextPrimary,
                    maxLines = 1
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
                    text = fontStyle.displayName,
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
private fun AnimationMiniThumbnail(
    animation: StudioTextAnimation,
    fontStyle: StudioFontStyle,
    progressProvider: () -> Float,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(88.dp)
            .clip(RoundedCornerShape(13.dp))
            .clickable(onClick = onClick)
            .testTag("anim_thumb_${animation.id}"),
        shape = RoundedCornerShape(13.dp),
        color = if (selected) StudioSurfaceHighlight else StudioSurfaceElevated,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) ElectricCyan else StudioBorder
        )
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Lightweight mini preview box
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .clipToBounds()
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                animation.accentStart.copy(alpha = 0.24f),
                                StudioObsidian,
                                animation.accentEnd.copy(alpha = 0.22f)
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                AnimatedPreviewText(
                    text = "Text",
                    animation = animation,
                    progressProvider = progressProvider,
                    fontFamily = fontStyle.fontFamily.takeIf { it != FontFamilyDefaultFallback }
                        ?: SyneFontFamily,
                    fontSize = (18f * fontStyle.sizeScale.coerceIn(0.7f, 1.1f)).sp,
                    letterSpacing = (fontStyle.letterSpacingSp * 0.4f).sp,
                    color = if (selected) ElectricCyan else TextPrimary,
                    useExplicitColor = true,
                    maxLines = 1,
                    travelPx = 28f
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

            // Animation Name only
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = animation.displayName,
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

private val FontFamilyDefaultFallback = androidx.compose.ui.text.font.FontFamily.Default

@Composable
fun EditCanvasTextDialog(
    initialText: String,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var textValue by remember(initialText) { mutableStateOf(initialText) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = StudioSurface,
        titleContentColor = TextPrimary,
        textContentColor = TextSecondary,
        title = {
            Text(
                text = stringResource(R.string.edit_text_dialog_title),
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            OutlinedTextField(
                value = textValue,
                onValueChange = { textValue = it },
                placeholder = {
                    Text(
                        text = stringResource(R.string.edit_text_placeholder),
                        color = TextMuted
                    )
                },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("edit_text_input"),
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ElectricCyan,
                    unfocusedBorderColor = StudioBorder,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    cursorColor = ElectricCyan,
                    focusedContainerColor = StudioObsidian,
                    unfocusedContainerColor = StudioObsidian
                )
            )
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(textValue) },
                enabled = textValue.isNotBlank(),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ElectricCyan,
                    contentColor = StudioObsidian
                ),
                modifier = Modifier.testTag("confirm_edit_text_button")
            ) {
                Text(
                    text = stringResource(R.string.action_apply),
                    fontWeight = FontWeight.Bold
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = stringResource(R.string.action_cancel),
                    color = TextSecondary
                )
            }
        }
    )
}
