package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.studio.TextStyleConfig
import com.example.studio.TextStylePalette
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioObsidian
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceElevated
import com.example.ui.theme.StudioSurfaceHighlight
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlin.math.roundToInt

/**
 * Single-level CapCut-style GAYA (Style) bottom panel:
 * Warna / Gradien, Outline (Garis Tepi), Glow, and Latar Belakang (Pill).
 */
@Composable
fun StylePickerBottomPanel(
    styleConfig: TextStyleConfig,
    onUpdateStyle: (TextStyleConfig, Boolean) -> Unit,
    onDone: () -> Unit,
    modifier: Modifier = Modifier
) {
    var activeTab by remember { mutableIntStateOf(0) }
    val tabs = listOf(
        stringResource(R.string.style_tab_color),
        stringResource(R.string.style_tab_stroke),
        stringResource(R.string.style_tab_glow),
        stringResource(R.string.style_tab_background)
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("style_picker_panel"),
        shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp),
        color = StudioSurface,
        border = BorderStroke(1.dp, StudioBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            PickerPanelHeader(
                title = stringResource(R.string.text_tool_style),
                activeBadge = tabs[activeTab],
                onDone = onDone,
                doneTestTag = "confirm_style_panel_button"
            )

            // Style sub-tabs
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                tabs.forEachIndexed { index, label ->
                    val selected = activeTab == index
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .height(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { activeTab = index }
                            .testTag("style_tab_$index"),
                        shape = RoundedCornerShape(10.dp),
                        color = if (selected) StudioSurfaceHighlight else StudioSurfaceElevated,
                        border = BorderStroke(
                            width = if (selected) 1.5.dp else 1.dp,
                            color = if (selected) ElectricCyan else StudioBorder
                        )
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = if (selected) ElectricCyan else TextSecondary,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            when (activeTab) {
                0 -> {
                    // Solid Color Swatches
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextStylePalette.solidColors.forEach { argb ->
                            val isSelected = styleConfig.fillBrushId == "solid" && styleConfig.fillColorArgb == argb
                            ColorSwatchCircle(
                                color = Color(argb),
                                selected = isSelected,
                                onClick = {
                                    onUpdateStyle(
                                        styleConfig.copy(fillColorArgb = argb, fillBrushId = "solid"),
                                        true
                                    )
                                }
                            )
                        }
                    }

                    // Gradient Swatches
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextStylePalette.gradientOptions.forEach { grad ->
                            val isSelected = styleConfig.fillBrushId == grad.id
                            Surface(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .height(34.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable {
                                        onUpdateStyle(styleConfig.copy(fillBrushId = grad.id), true)
                                    }
                                    .testTag("gradient_swatch_${grad.id}"),
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(
                                    width = if (isSelected) 2.dp else 1.dp,
                                    color = if (isSelected) ElectricCyan else StudioBorder
                                ),
                                color = StudioObsidian
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(16.dp)
                                            .clip(CircleShape)
                                            .background(Brush.linearGradient(grad.colors))
                                    )
                                    Text(
                                        text = grad.name,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isSelected) ElectricCyan else TextPrimary
                                    )
                                }
                            }
                        }
                    }

                    StyleSliderRow(
                        label = stringResource(R.string.style_opacity_label),
                        valueText = "${(styleConfig.opacity * 100).roundToInt()}%",
                        value = styleConfig.opacity,
                        valueRange = 0.2f..1f,
                        onValueChange = { onUpdateStyle(styleConfig.copy(opacity = it), false) },
                        onValueChangeFinished = { onUpdateStyle(styleConfig, true) }
                    )
                }

                1 -> {
                    // Stroke Colors
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        TextStylePalette.strokeColors.forEach { argb ->
                            val isSelected = styleConfig.strokeColorArgb == argb
                            ColorSwatchCircle(
                                color = Color(argb),
                                selected = isSelected,
                                onClick = {
                                    val nextWidth = if (styleConfig.strokeWidthDp < 0.5f) 2.5f else styleConfig.strokeWidthDp
                                    onUpdateStyle(
                                        styleConfig.copy(strokeColorArgb = argb, strokeWidthDp = nextWidth),
                                        true
                                    )
                                }
                            )
                        }
                    }

                    StyleSliderRow(
                        label = stringResource(R.string.style_stroke_width_label),
                        valueText = "${String.format(java.util.Locale.US, "%.1f", styleConfig.strokeWidthDp)} dp",
                        value = styleConfig.strokeWidthDp,
                        valueRange = 0f..6f,
                        onValueChange = { onUpdateStyle(styleConfig.copy(strokeWidthDp = it), false) },
                        onValueChangeFinished = { onUpdateStyle(styleConfig, true) }
                    )
                }

                2 -> {
                    // Glow Colors
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        TextStylePalette.solidColors.forEach { argb ->
                            val isSelected = styleConfig.glowColorArgb == argb
                            ColorSwatchCircle(
                                color = Color(argb),
                                selected = isSelected,
                                onClick = {
                                    val nextGlow = if (styleConfig.glowRadiusDp < 1f) 10f else styleConfig.glowRadiusDp
                                    onUpdateStyle(
                                        styleConfig.copy(glowColorArgb = argb, glowRadiusDp = nextGlow),
                                        true
                                    )
                                }
                            )
                        }
                    }

                    StyleSliderRow(
                        label = stringResource(R.string.style_glow_radius_label),
                        valueText = "${styleConfig.glowRadiusDp.roundToInt()}",
                        value = styleConfig.glowRadiusDp,
                        valueRange = 0f..20f,
                        onValueChange = { onUpdateStyle(styleConfig.copy(glowRadiusDp = it), false) },
                        onValueChangeFinished = { onUpdateStyle(styleConfig, true) }
                    )
                }

                3 -> {
                    // Background Pill Colors
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        TextStylePalette.bgColors.forEach { argb ->
                            val isSelected = styleConfig.bgColorArgb == argb
                            ColorSwatchCircle(
                                color = Color(argb),
                                selected = isSelected,
                                onClick = {
                                    val nextAlpha = if (styleConfig.bgAlpha < 0.1f) 0.85f else styleConfig.bgAlpha
                                    onUpdateStyle(
                                        styleConfig.copy(bgColorArgb = argb, bgAlpha = nextAlpha),
                                        true
                                    )
                                }
                            )
                        }
                    }

                    StyleSliderRow(
                        label = stringResource(R.string.style_bg_alpha_label),
                        valueText = "${(styleConfig.bgAlpha * 100).roundToInt()}%",
                        value = styleConfig.bgAlpha,
                        valueRange = 0f..1f,
                        onValueChange = { onUpdateStyle(styleConfig.copy(bgAlpha = it), false) },
                        onValueChangeFinished = { onUpdateStyle(styleConfig, true) }
                    )

                    StyleSliderRow(
                        label = stringResource(R.string.style_bg_corner_label),
                        valueText = "${styleConfig.bgCornerDp.roundToInt()} dp",
                        value = styleConfig.bgCornerDp,
                        valueRange = 0f..24f,
                        onValueChange = { onUpdateStyle(styleConfig.copy(bgCornerDp = it), false) },
                        onValueChangeFinished = { onUpdateStyle(styleConfig, true) }
                    )
                }
            }
        }
    }
}

@Composable
private fun ColorSwatchCircle(
    color: Color,
    selected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .size(34.dp)
            .clip(CircleShape)
            .background(color)
            .border(
                width = if (selected) 2.5.dp else 1.dp,
                color = if (selected) ElectricCyan else Color.White.copy(alpha = 0.25f),
                shape = CircleShape
            )
            .clickable(onClick = onClick)
    )
}

@Composable
private fun StyleSliderRow(
    label: String,
    valueText: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
    onValueChangeFinished: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = TextSecondary
            )
            Text(
                text = valueText,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                ),
                color = ElectricCyan
            )
        }
        Slider(
            value = value.coerceIn(valueRange.start, valueRange.endInclusive),
            onValueChange = onValueChange,
            onValueChangeFinished = onValueChangeFinished,
            valueRange = valueRange,
            colors = SliderDefaults.colors(
                thumbColor = ElectricCyan,
                activeTrackColor = ElectricCyan,
                inactiveTrackColor = StudioSurfaceElevated
            ),
            modifier = Modifier.height(32.dp)
        )
    }
}
