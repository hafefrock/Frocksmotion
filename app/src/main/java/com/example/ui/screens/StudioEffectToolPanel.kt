package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AddCircleOutline
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.FilterCenterFocus
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.studio.ActiveEffectInstance
import com.example.studio.CameraFxFamily
import com.example.studio.ColorFxFamily
import com.example.studio.EffectCategory
import com.example.studio.EffectClip
import com.example.studio.EffectOverlayCanvas
import com.example.studio.StudioEffect
import com.example.studio.StudioEffectCatalog
import com.example.studio.VideoFxFamily
import com.example.studio.applyActiveCameraEffects
import com.example.studio.applyActiveColorGrade
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.MotionCoral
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
 * CapCut-style Effect sub-toolbar:
 * [Back] [VIDEO FX] [KAMERA] [WARNA] [ATUR] [OBJEK] [DUPLIKAT] [TAMBAH] [HAPUS]
 */
@Composable
fun EffectSubBottomBar(
    hasSelectedEffect: Boolean,
    onBackClick: () -> Unit,
    onOpenVideoEffects: () -> Unit,
    onOpenCameraEffects: () -> Unit,
    onOpenColorEffects: () -> Unit,
    onOpenAdjustPanel: () -> Unit,
    onOpenObjectPanel: () -> Unit,
    onDuplicateSelectedEffect: () -> Unit,
    onAddNewEffectLayer: () -> Unit,
    onDeleteSelectedEffect: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("effect_sub_bottom_bar"),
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
                    .testTag("close_effect_foldout_button"),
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
                EffectSubBarItem(
                    icon = Icons.Rounded.AutoAwesome,
                    label = stringResource(R.string.effect_tool_video),
                    onClick = onOpenVideoEffects,
                    modifier = Modifier.testTag("effect_tool_video_button")
                )

                EffectSubBarItem(
                    icon = Icons.Rounded.Videocam,
                    label = stringResource(R.string.effect_tool_camera),
                    onClick = onOpenCameraEffects,
                    modifier = Modifier.testTag("effect_tool_camera_button")
                )

                EffectSubBarItem(
                    icon = Icons.Rounded.Palette,
                    label = stringResource(R.string.effect_tool_color),
                    onClick = onOpenColorEffects,
                    modifier = Modifier.testTag("effect_tool_color_button")
                )

                EffectSubBarItem(
                    icon = Icons.Rounded.Tune,
                    label = stringResource(R.string.effect_tool_adjust),
                    enabled = hasSelectedEffect,
                    onClick = onOpenAdjustPanel,
                    modifier = Modifier.testTag("effect_tool_adjust_button")
                )

                EffectSubBarItem(
                    icon = Icons.Rounded.FilterCenterFocus,
                    label = stringResource(R.string.effect_tool_object),
                    enabled = hasSelectedEffect,
                    onClick = onOpenObjectPanel,
                    modifier = Modifier.testTag("effect_tool_object_button")
                )

                EffectSubBarItem(
                    icon = Icons.Rounded.ContentCopy,
                    label = stringResource(R.string.effect_tool_duplicate),
                    enabled = hasSelectedEffect,
                    onClick = onDuplicateSelectedEffect,
                    modifier = Modifier.testTag("effect_tool_duplicate_button")
                )

                EffectSubBarItem(
                    icon = Icons.Rounded.AddCircleOutline,
                    label = stringResource(R.string.effect_tool_add_layer),
                    onClick = onAddNewEffectLayer,
                    modifier = Modifier.testTag("effect_tool_add_button")
                )

                EffectSubBarItem(
                    icon = Icons.Rounded.DeleteOutline,
                    label = stringResource(R.string.effect_tool_delete),
                    enabled = hasSelectedEffect,
                    tint = if (hasSelectedEffect) MotionCoral else TextMuted.copy(alpha = 0.4f),
                    onClick = onDeleteSelectedEffect,
                    modifier = Modifier.testTag("effect_tool_delete_button")
                )
            }
        }
    }
}

@Composable
private fun EffectSubBarItem(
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

/**
 * Single-level CapCut-style Effect Picker panel for VIDEO / CAMERA / COLOR categories.
 * Includes instant search, Favorite (★) filter & pinning, family chips, and lightweight previews.
 */
@Composable
fun EffectPickerBottomPanel(
    category: EffectCategory,
    selectedEffectClip: EffectClip?,
    effectCount: Int,
    addNewMode: Boolean,
    favoriteEffectIds: Set<String>,
    onToggleFavoriteEffect: (String) -> Unit,
    onToggleAddNewMode: () -> Unit,
    onSelectEffect: (StudioEffect) -> Unit,
    onDone: () -> Unit,
    modifier: Modifier = Modifier
) {
    var searchQuery by remember(category) { mutableStateOf("") }
    var showFavoritesOnly by remember(category) { mutableStateOf(false) }
    var selectedVideoFamily by remember(category) { mutableStateOf(VideoFxFamily.ALL) }
    var selectedCameraFamily by remember(category) { mutableStateOf(CameraFxFamily.ALL) }
    var selectedColorFamily by remember(category) { mutableStateOf(ColorFxFamily.ALL) }

    val categoryEffects = remember(category) { StudioEffectCatalog.byCategory(category) }
    val favCountInCategory = remember(categoryEffects, favoriteEffectIds) {
        categoryEffects.count { it.id in favoriteEffectIds }
    }

    val effects = remember(
        category,
        showFavoritesOnly,
        favoriteEffectIds,
        selectedVideoFamily,
        selectedCameraFamily,
        selectedColorFamily,
        searchQuery
    ) {
        val base = when {
            showFavoritesOnly -> categoryEffects.filter { it.id in favoriteEffectIds }
            category == EffectCategory.VIDEO -> StudioEffectCatalog.byVideoFamily(selectedVideoFamily)
            category == EffectCategory.CAMERA -> StudioEffectCatalog.byCameraFamily(selectedCameraFamily)
            else -> StudioEffectCatalog.byColorFamily(selectedColorFamily)
        }
        val q = searchQuery.trim()
        if (q.isEmpty()) {
            base
        } else {
            base.filter { fx ->
                fx.displayName.contains(q, ignoreCase = true) ||
                    fx.id.contains(q, ignoreCase = true) ||
                    fx.videoFamily.label.contains(q, ignoreCase = true) ||
                    fx.cameraFamily.label.contains(q, ignoreCase = true) ||
                    fx.colorFamily.label.contains(q, ignoreCase = true)
            }
        }
    }

    val title = when (category) {
        EffectCategory.VIDEO -> stringResource(R.string.effect_tool_video)
        EffectCategory.CAMERA -> stringResource(R.string.effect_tool_camera)
        EffectCategory.COLOR -> stringResource(R.string.effect_tool_color)
    }
    val selectedEffectId = if (!addNewMode) selectedEffectClip?.effect?.id else null
    val totalInCategory = categoryEffects.size
    val activeBadgeText = if (selectedEffectClip != null && !addNewMode) {
        "${selectedEffectClip.effect.displayName} • $totalInCategory"
    } else {
        "$totalInCategory Efek"
    }

    var previewingId by remember(category) { mutableStateOf<String?>(null) }
    var previewTrigger by remember(category) { mutableStateOf(0) }
    val previewAnimatable = remember { Animatable(0.45f) }

    LaunchedEffect(previewingId, previewTrigger) {
        val id = previewingId
        if (id != null) {
            repeat(2) {
                previewAnimatable.snapTo(0f)
                previewAnimatable.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 1200, easing = LinearEasing)
                )
            }
            previewingId = null
        }
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("effect_picker_panel_${category.name.lowercase()}"),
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
                title = title,
                activeBadge = activeBadgeText,
                onDone = onDone,
                doneTestTag = "confirm_effect_panel_button"
            )

            // Search input bar
            EffectSearchBar(
                query = searchQuery,
                onQueryChange = { searchQuery = it }
            )

            // Favorite Chip + Category Family Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .testTag("${category.name.lowercase()}_fx_family_chips"),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val favGold = Color(0xFFFFD166)
                Surface(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .height(32.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { showFavoritesOnly = !showFavoritesOnly }
                        .testTag("effect_chip_favorites"),
                    shape = RoundedCornerShape(10.dp),
                    color = if (showFavoritesOnly) favGold.copy(alpha = 0.18f) else StudioSurfaceElevated,
                    border = BorderStroke(
                        1.dp,
                        if (showFavoritesOnly) favGold else StudioBorder
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = null,
                            tint = if (showFavoritesOnly || favCountInCategory > 0) favGold else TextSecondary,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = "${stringResource(R.string.effect_favorites_chip)} ($favCountInCategory)",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (showFavoritesOnly) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = if (showFavoritesOnly) favGold else TextSecondary
                        )
                    }
                }

                when (category) {
                    EffectCategory.VIDEO -> {
                        VideoFxFamily.entries.forEach { family ->
                            val isSelected = !showFavoritesOnly && selectedVideoFamily == family
                            val chipLabel = if (family == VideoFxFamily.ALL) {
                                "${family.label} ($totalInCategory)"
                            } else {
                                family.label
                            }
                            FamilyFilterChip(
                                label = chipLabel,
                                selected = isSelected,
                                onClick = {
                                    showFavoritesOnly = false
                                    selectedVideoFamily = family
                                },
                                testTag = "video_fx_chip_${family.name.lowercase()}"
                            )
                        }
                    }

                    EffectCategory.CAMERA -> {
                        CameraFxFamily.entries.forEach { family ->
                            val isSelected = !showFavoritesOnly && selectedCameraFamily == family
                            val chipLabel = if (family == CameraFxFamily.ALL) {
                                "${family.label} ($totalInCategory)"
                            } else {
                                family.label
                            }
                            FamilyFilterChip(
                                label = chipLabel,
                                selected = isSelected,
                                onClick = {
                                    showFavoritesOnly = false
                                    selectedCameraFamily = family
                                },
                                testTag = "camera_fx_chip_${family.name.lowercase()}"
                            )
                        }
                    }

                    EffectCategory.COLOR -> {
                        ColorFxFamily.entries.forEach { family ->
                            val isSelected = !showFavoritesOnly && selectedColorFamily == family
                            val chipLabel = if (family == ColorFxFamily.ALL) {
                                "${family.label} ($totalInCategory)"
                            } else {
                                family.label
                            }
                            FamilyFilterChip(
                                label = chipLabel,
                                selected = isSelected,
                                onClick = {
                                    showFavoritesOnly = false
                                    selectedColorFamily = family
                                },
                                testTag = "color_fx_chip_${family.name.lowercase()}"
                            )
                        }
                    }
                }
            }

            if (effectCount > 0) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (addNewMode) {
                            "Ketuk efek untuk menambah lapis baru ($effectCount aktif)"
                        } else {
                            "Ketuk efek untuk mengganti klip terpilih"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Surface(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .height(32.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(onClick = onToggleAddNewMode)
                            .testTag("effect_stack_mode_toggle"),
                        shape = RoundedCornerShape(10.dp),
                        color = if (addNewMode) ElectricCyan.copy(alpha = 0.16f) else StudioSurfaceElevated,
                        border = BorderStroke(
                            1.dp,
                            if (addNewMode) ElectricCyan else StudioBorder
                        )
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = stringResource(R.string.effect_add_new_mode),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold
                                ),
                                color = if (addNewMode) ElectricCyan else TextPrimary
                            )
                        }
                    }
                }
            }

            if (effects.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(190.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (showFavoritesOnly && searchQuery.isBlank()) {
                            stringResource(R.string.effect_favorites_empty)
                        } else {
                            stringResource(R.string.effect_search_empty)
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 94.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(198.dp)
                        .testTag("effect_thumbnail_grid"),
                    contentPadding = PaddingValues(bottom = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(
                        items = effects,
                        key = { it.id }
                    ) { effect ->
                        val isPreviewing = previewingId == effect.id
                        EffectMiniThumbnail(
                            effect = effect,
                            progress = if (isPreviewing) previewAnimatable.value else effect.restingPoseProgress,
                            selected = effect.id == selectedEffectId,
                            isFavorite = effect.id in favoriteEffectIds,
                            onToggleFavorite = { onToggleFavoriteEffect(effect.id) },
                            onClick = {
                                previewingId = effect.id
                                previewTrigger++
                                onSelectEffect(effect)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EffectSearchBar(
    query: String,
    onQueryChange: (String) -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(38.dp),
        shape = RoundedCornerShape(12.dp),
        color = StudioSurfaceElevated,
        border = BorderStroke(
            1.dp,
            if (query.isNotEmpty()) ElectricCyan.copy(alpha = 0.65f) else StudioBorder
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = null,
                tint = if (query.isNotEmpty()) ElectricCyan else TextMuted,
                modifier = Modifier.size(18.dp)
            )
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.CenterStart
            ) {
                if (query.isEmpty()) {
                    Text(
                        text = stringResource(R.string.effect_search_placeholder),
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodySmall.copy(color = TextPrimary),
                    cursorBrush = SolidColor(ElectricCyan),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("effect_search_input")
                )
            }
            if (query.isNotEmpty()) {
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(28.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onQueryChange("") }
                        .testTag("clear_effect_search_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.action_close),
                        tint = TextSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun FamilyFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .height(32.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(10.dp),
        color = if (selected) ElectricCyan.copy(alpha = 0.16f) else StudioSurfaceElevated,
        border = BorderStroke(
            1.dp,
            if (selected) ElectricCyan else StudioBorder
        )
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                ),
                color = if (selected) ElectricCyan else TextSecondary
            )
        }
    }
}

@Composable
private fun EffectMiniThumbnail(
    effect: StudioEffect,
    progress: Float,
    selected: Boolean,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onClick: () -> Unit
) {
    val activeInstances = listOf(
        ActiveEffectInstance(
            effect = effect,
            progress = progress,
            intensity = 0.9f
        )
    )

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(90.dp)
            .clip(RoundedCornerShape(13.dp))
            .clickable(onClick = onClick)
            .testTag("effect_thumb_${effect.id}"),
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
                    .height(56.dp)
                    .clipToBounds()
                    .background(StudioObsidian)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .applyActiveColorGrade(activeInstances)
                        .applyActiveCameraEffects(activeInstances),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_studio_hero_1797148789322),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .alpha(0.55f)
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(
                                        effect.accentStart.copy(alpha = 0.28f),
                                        Color.Transparent,
                                        effect.accentEnd.copy(alpha = 0.28f)
                                    )
                                )
                            )
                    )
                    Text(
                        text = "FX",
                        fontFamily = SyneFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp,
                        color = Color.White
                    )
                    EffectOverlayCanvas(activeEffects = activeInstances)
                }

                // Favorite pin toggle (top-start)
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(2.dp)
                        .size(24.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(StudioObsidian.copy(alpha = 0.55f))
                        .clickable(onClick = onToggleFavorite)
                        .testTag("fav_effect_${effect.id}"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                        contentDescription = stringResource(R.string.cd_favorite_effect),
                        tint = if (isFavorite) Color(0xFFFFD166) else Color.White.copy(alpha = 0.78f),
                        modifier = Modifier.size(14.dp)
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
                            .size(14.dp)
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
                    text = effect.displayName,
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
