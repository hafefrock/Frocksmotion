package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.FormatAlignLeft
import androidx.compose.material.icons.automirrored.rounded.FormatAlignRight
import androidx.compose.material.icons.rounded.FormatAlignCenter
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.studio.TextAlignOption
import com.example.studio.TextCaseOption
import com.example.studio.TextStyleConfig
import com.example.ui.theme.ElectricCyan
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
 * Single-level CapCut-style FORMAT panel:
 * Alignment, Text Casing, Letter Spacing, Line Height, and Curved Text arc degrees.
 */
@Composable
fun FormatPickerBottomPanel(
    styleConfig: TextStyleConfig,
    onUpdateStyle: (TextStyleConfig, Boolean) -> Unit,
    onDone: () -> Unit,
    modifier: Modifier = Modifier
) {
    val curveLabel = if (abs(styleConfig.curveDegrees) < 2f) {
        stringResource(R.string.format_curve_reset)
    } else {
        "${styleConfig.curveDegrees.roundToInt()}°"
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("format_picker_panel"),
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
                title = stringResource(R.string.text_tool_format),
                activeBadge = "${styleConfig.textCase.badge} • $curveLabel",
                onDone = onDone,
                doneTestTag = "confirm_format_panel_button"
            )

            // Alignment + Casing Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Alignment buttons
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    val alignItems = listOf(
                        TextAlignOption.LEFT to Icons.AutoMirrored.Rounded.FormatAlignLeft,
                        TextAlignOption.CENTER to Icons.Rounded.FormatAlignCenter,
                        TextAlignOption.RIGHT to Icons.AutoMirrored.Rounded.FormatAlignRight
                    )
                    alignItems.forEach { (alignOpt, icon) ->
                        val active = styleConfig.textAlign == alignOpt
                        Surface(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    onUpdateStyle(styleConfig.copy(textAlign = alignOpt), true)
                                }
                                .testTag("format_align_${alignOpt.name.lowercase()}"),
                            shape = RoundedCornerShape(10.dp),
                            color = if (active) StudioSurfaceHighlight else StudioSurfaceElevated,
                            border = BorderStroke(1.dp, if (active) ElectricCyan else StudioBorder)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = alignOpt.name,
                                    tint = if (active) ElectricCyan else TextPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                // Case buttons (Aa, AA, aa, Ab)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    TextCaseOption.entries.forEach { caseOpt ->
                        val active = styleConfig.textCase == caseOpt
                        Surface(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    onUpdateStyle(styleConfig.copy(textCase = caseOpt), true)
                                }
                                .testTag("format_case_${caseOpt.name.lowercase()}"),
                            shape = RoundedCornerShape(10.dp),
                            color = if (active) StudioSurfaceHighlight else StudioSurfaceElevated,
                            border = BorderStroke(1.dp, if (active) ElectricCyan else StudioBorder)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = caseOpt.badge,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = if (active) ElectricCyan else TextPrimary
                                )
                            }
                        }
                    }
                }
            }

            // Letter Spacing Slider
            FormatSliderRow(
                label = stringResource(R.string.format_letter_spacing_label),
                valueText = "${String.format(Locale.US, "%.1f", styleConfig.extraLetterSpacingSp)} sp",
                value = styleConfig.extraLetterSpacingSp,
                valueRange = -2f..14f,
                onValueChange = {
                    onUpdateStyle(styleConfig.copy(extraLetterSpacingSp = it), false)
                },
                onValueChangeFinished = { onUpdateStyle(styleConfig, true) }
            )

            // Line Height Slider
            FormatSliderRow(
                label = stringResource(R.string.format_line_height_label),
                valueText = "${String.format(Locale.US, "%.2f", styleConfig.lineHeightMultiplier)}x",
                value = styleConfig.lineHeightMultiplier,
                valueRange = 0.9f..2.2f,
                onValueChange = {
                    onUpdateStyle(styleConfig.copy(lineHeightMultiplier = it), false)
                },
                onValueChangeFinished = { onUpdateStyle(styleConfig, true) }
            )

            // Curved Text Slider (-180° to +180°) + quick Reset pill
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.format_curve_label),
                        style = MaterialTheme.typography.labelMedium,
                        color = TextSecondary
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (abs(styleConfig.curveDegrees) >= 2f) {
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .clickable {
                                        onUpdateStyle(styleConfig.copy(curveDegrees = 0f), true)
                                    },
                                shape = RoundedCornerShape(6.dp),
                                color = StudioSurfaceElevated,
                                border = BorderStroke(1.dp, StudioBorder)
                            ) {
                                Text(
                                    text = stringResource(R.string.format_curve_reset),
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ElectricCyan
                                )
                            }
                        }
                        Text(
                            text = curveLabel,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            ),
                            color = ElectricCyan
                        )
                    }
                }
                Slider(
                    value = styleConfig.curveDegrees.coerceIn(-180f, 180f),
                    onValueChange = { raw ->
                        val snapped = if (abs(raw) < 6f) 0f else raw
                        onUpdateStyle(styleConfig.copy(curveDegrees = snapped), false)
                    },
                    onValueChangeFinished = { onUpdateStyle(styleConfig, true) },
                    valueRange = -180f..180f,
                    colors = SliderDefaults.colors(
                        thumbColor = ElectricCyan,
                        activeTrackColor = ElectricCyan,
                        inactiveTrackColor = StudioSurfaceElevated
                    ),
                    modifier = Modifier
                        .height(32.dp)
                        .testTag("format_curve_slider")
                )
            }
        }
    }
}

@Composable
private fun FormatSliderRow(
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
