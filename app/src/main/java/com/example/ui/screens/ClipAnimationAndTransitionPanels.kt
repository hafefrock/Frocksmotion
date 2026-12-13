package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.studio.ClipAnimSlotMode
import com.example.studio.ClipAnimType
import com.example.studio.ClipMotionHelper
import com.example.studio.ClipTransitionType
import com.example.studio.CompositionClip
import com.example.studio.OverlayLayer
import com.example.studio.TimelineSelectionType
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.MotionCoral
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioObsidian
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceElevated
import com.example.ui.theme.StudioSurfaceHighlight
import com.example.ui.theme.SyneFontFamily
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.util.Locale

@Composable
fun ClipAnimationBottomPanel(
    selectionType: TimelineSelectionType,
    selectedClip: CompositionClip,
    selectedOverlay: OverlayLayer?,
    activeSlot: ClipAnimSlotMode,
    onSelectSlot: (ClipAnimSlotMode) -> Unit,
    onSelectClipAnimation: (ClipAnimType) -> Unit,
    onUpdateClipAnimDuration: (Long, Boolean) -> Unit,
    onDone: () -> Unit,
    modifier: Modifier = Modifier
) {
    val animatingOverlay = selectionType == TimelineSelectionType.OVERLAY && selectedOverlay != null
    val inAnim = if (animatingOverlay) selectedOverlay!!.inAnim else selectedClip.inAnim
    val outAnim = if (animatingOverlay) selectedOverlay!!.outAnim else selectedClip.outAnim
    val activeType = if (activeSlot == ClipAnimSlotMode.IN) inAnim else outAnim
    val activeDurationMs = if (animatingOverlay) {
        if (activeSlot == ClipAnimSlotMode.IN) selectedOverlay!!.inAnimDurationMs else selectedOverlay!!.outAnimDurationMs
    } else {
        if (activeSlot == ClipAnimSlotMode.IN) selectedClip.inAnimDurationMs else selectedClip.outAnimDurationMs
    }
    val targetTitle = if (animatingOverlay) {
        stringResource(R.string.overlay_anim_title)
    } else {
        stringResource(R.string.clip_anim_title)
    }

    var previewingId by remember { mutableStateOf<String?>(null) }
    var previewTrigger by remember { mutableIntStateOf(0) }
    val previewAnimatable = remember { Animatable(1f) }

    LaunchedEffect(previewingId, previewTrigger, activeSlot) {
        val id = previewingId
        if (id != null && id != ClipAnimType.NONE.id) {
            repeat(2) {
                if (activeSlot == ClipAnimSlotMode.OUT) {
                    previewAnimatable.snapTo(1f)
                    previewAnimatable.animateTo(
                        targetValue = 0f,
                        animationSpec = tween(durationMillis = 850, easing = LinearEasing)
                    )
                } else {
                    previewAnimatable.snapTo(0f)
                    previewAnimatable.animateTo(
                        targetValue = 1f,
                        animationSpec = tween(durationMillis = 850, easing = LinearEasing)
                    )
                }
            }
            previewingId = null
        }
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("clip_animation_panel"),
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
                title = targetTitle,
                activeBadge = "${activeType.label} • ${ClipAnimType.entries.size}",
                onDone = onDone,
                doneTestTag = "confirm_clip_anim_panel_button"
            )

            // Masuk / Keluar mode tabs matching AnimationPickerBottomPanel
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ClipAnimSlotMode.entries.forEach { slot ->
                    val isTabSelected = slot == activeSlot
                    val hasAssigned = if (slot == ClipAnimSlotMode.IN) {
                        inAnim != ClipAnimType.NONE
                    } else {
                        outAnim != ClipAnimType.NONE
                    }
                    val baseLabel = if (slot == ClipAnimSlotMode.IN) {
                        stringResource(R.string.anim_mode_in)
                    } else {
                        stringResource(R.string.anim_mode_out)
                    }
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .height(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onSelectSlot(slot) }
                            .testTag("clip_anim_slot_${slot.name.lowercase()}"),
                        shape = RoundedCornerShape(10.dp),
                        color = if (isTabSelected) StudioSurfaceHighlight else StudioSurfaceElevated,
                        border = BorderStroke(
                            width = if (isTabSelected) 1.5.dp else 1.dp,
                            color = if (isTabSelected) ElectricCyan else StudioBorder
                        )
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = if (hasAssigned) "$baseLabel •" else baseLabel,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = if (isTabSelected) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = if (isTabSelected) ElectricCyan else TextSecondary
                            )
                        }
                    }
                }
            }

            // Duration slider strip matching AnimationPickerBottomPanel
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
                    value = activeDurationMs.toFloat(),
                    onValueChange = { onUpdateClipAnimDuration(it.toLong(), false) },
                    onValueChangeFinished = { onUpdateClipAnimDuration(activeDurationMs, true) },
                    valueRange = 250f..2000f,
                    enabled = activeType != ClipAnimType.NONE,
                    colors = SliderDefaults.colors(
                        thumbColor = ElectricCyan,
                        activeTrackColor = ElectricCyan,
                        inactiveTrackColor = StudioSurfaceElevated
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(28.dp)
                        .testTag("clip_anim_duration_slider")
                )
                Text(
                    text = String.format(Locale.US, "%.1fs", activeDurationMs / 1000f),
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = if (activeType != ClipAnimType.NONE) ElectricCyan else TextSecondary
                )
            }

            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 94.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(206.dp)
                    .testTag("clip_anim_thumbnail_grid"),
                contentPadding = PaddingValues(bottom = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(
                    items = ClipAnimType.entries,
                    key = { it.id }
                ) { anim ->
                    val isPreviewing = previewingId == anim.id
                    val restingProgress = when (anim) {
                        ClipAnimType.NONE -> 1f
                        ClipAnimType.FADE -> 0.55f
                        ClipAnimType.SLIDE_LEFT,
                        ClipAnimType.SLIDE_RIGHT,
                        ClipAnimType.SLIDE_UP,
                        ClipAnimType.SLIDE_DOWN -> 0.52f
                        ClipAnimType.ZOOM_IN,
                        ClipAnimType.ZOOM_OUT,
                        ClipAnimType.SPIN_IN,
                        ClipAnimType.BOUNCE_IN,
                        ClipAnimType.WIPE_HORIZ -> 0.58f
                    }
                    ClipAnimMiniThumbnail(
                        anim = anim,
                        activeSlot = activeSlot,
                        progressProvider = if (isPreviewing) {
                            { previewAnimatable.value }
                        } else {
                            { restingProgress }
                        },
                        selected = anim == activeType,
                        onClick = {
                            previewingId = anim.id
                            previewTrigger++
                            onSelectClipAnimation(anim)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun ClipAnimMiniThumbnail(
    anim: ClipAnimType,
    activeSlot: ClipAnimSlotMode,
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
            .testTag("clip_anim_item_${anim.id}"),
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
                                ElectricCyan.copy(alpha = 0.16f),
                                StudioObsidian,
                                Color(0xFF6C5CE7).copy(alpha = 0.18f)
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                val rawP = progressProvider().coerceIn(0f, 1f)
                val motion = ClipMotionHelper.resolveClipMotion(
                    timeMs = (rawP * 1000L).toLong(),
                    startMs = if (activeSlot == ClipAnimSlotMode.IN) 0L else -1000L,
                    endMs = if (activeSlot == ClipAnimSlotMode.IN) 2000L else 1000L,
                    inAnim = if (activeSlot == ClipAnimSlotMode.IN) anim else ClipAnimType.NONE,
                    outAnim = if (activeSlot == ClipAnimSlotMode.OUT) anim else ClipAnimType.NONE,
                    inDurationMs = 1000L,
                    outDurationMs = 1000L
                )
                Box(
                    modifier = Modifier
                        .size(width = 46.dp, height = 28.dp)
                        .graphicsLayer {
                            alpha = motion.alpha
                            translationX = motion.txNorm * 32f
                            translationY = motion.tyNorm * 22f
                            scaleX = motion.scale * motion.wipeFraction
                            scaleY = motion.scale
                            rotationZ = motion.rotationDeg
                        }
                        .clip(RoundedCornerShape(6.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    ElectricCyan.copy(alpha = 0.85f),
                                    Color(0xFF5B6CFF)
                                )
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "KLIP",
                        fontFamily = SyneFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 10.sp,
                        color = StudioObsidian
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
                    text = anim.label,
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
fun TransitionBottomPanel(
    clip: CompositionClip,
    onSelectTransition: (ClipTransitionType) -> Unit,
    onUpdateDuration: (Long, Boolean) -> Unit,
    onDone: () -> Unit,
    modifier: Modifier = Modifier
) {
    var previewingId by remember { mutableStateOf<String?>(null) }
    var previewTrigger by remember { mutableIntStateOf(0) }
    val previewAnimatable = remember { Animatable(0.5f) }

    LaunchedEffect(previewingId, previewTrigger) {
        val id = previewingId
        if (id != null && id != ClipTransitionType.NONE.id) {
            repeat(2) {
                previewAnimatable.snapTo(0f)
                previewAnimatable.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 850, easing = LinearEasing)
                )
            }
            previewingId = null
        }
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("transition_bottom_panel"),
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
                title = stringResource(R.string.transition_panel_title),
                activeBadge = "${clip.transitionOut.label} • ${clip.label}",
                onDone = onDone,
                doneTestTag = "confirm_transition_panel_button"
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = stringResource(R.string.transition_duration_label),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
                Slider(
                    value = clip.transitionDurationMs.toFloat(),
                    onValueChange = { onUpdateDuration(it.toLong(), false) },
                    onValueChangeFinished = { onUpdateDuration(clip.transitionDurationMs, true) },
                    valueRange = 250f..1500f,
                    enabled = clip.transitionOut != ClipTransitionType.NONE,
                    colors = SliderDefaults.colors(
                        thumbColor = MotionCoral,
                        activeTrackColor = MotionCoral,
                        inactiveTrackColor = StudioSurfaceElevated
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(28.dp)
                        .testTag("transition_duration_slider")
                )
                Text(
                    text = String.format(Locale.US, "%.1fs", clip.transitionDurationMs / 1000f),
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = if (clip.transitionOut != ClipTransitionType.NONE) MotionCoral else TextSecondary
                )
            }

            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 94.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(214.dp)
                    .testTag("transition_thumbnail_grid"),
                contentPadding = PaddingValues(bottom = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(
                    items = ClipTransitionType.entries,
                    key = { it.id }
                ) { trans ->
                    val isPreviewing = previewingId == trans.id
                    TransitionMiniThumbnail(
                        transition = trans,
                        progressProvider = if (isPreviewing) {
                            { previewAnimatable.value }
                        } else {
                            { if (trans == ClipTransitionType.NONE) 1f else 0.45f }
                        },
                        selected = trans == clip.transitionOut,
                        onClick = {
                            previewingId = trans.id
                            previewTrigger++
                            onSelectTransition(trans)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun TransitionMiniThumbnail(
    transition: ClipTransitionType,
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
            .testTag("transition_item_${transition.id}"),
        shape = RoundedCornerShape(13.dp),
        color = if (selected) StudioSurfaceHighlight else StudioSurfaceElevated,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) MotionCoral else StudioBorder
        )
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            val p = progressProvider().coerceIn(0f, 1f)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .clipToBounds()
                    .background(StudioObsidian)
            ) {
                // Outgoing A & Incoming B visual card preview
                when (transition) {
                    ClipTransitionType.NONE -> {
                        Row(modifier = Modifier.fillMaxSize()) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(54.dp)
                                    .background(Color(0xFF1A2542)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("A", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = ElectricCyan)
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(54.dp)
                                    .background(Color(0xFF2B172A)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("B", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MotionCoral)
                            }
                        }
                    }

                    ClipTransitionType.CROSS_DISSOLVE -> {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .alpha(1f - p)
                                .background(Color(0xFF1A2542)),
                            contentAlignment = Alignment.Center
                        ) { Text("A", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = ElectricCyan) }
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .alpha(p)
                                .background(Color(0xFF2B172A)),
                            contentAlignment = Alignment.Center
                        ) { Text("B", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MotionCoral) }
                    }

                    ClipTransitionType.SLIDE_LEFT -> {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer { translationX = -p * 72f }
                                .background(Color(0xFF1A2542)),
                            contentAlignment = Alignment.Center
                        ) { Text("A", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = ElectricCyan) }
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer { translationX = (1f - p) * 72f }
                                .background(Color(0xFF2B172A)),
                            contentAlignment = Alignment.Center
                        ) { Text("B", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MotionCoral) }
                    }

                    ClipTransitionType.SLIDE_RIGHT -> {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer { translationX = p * 72f }
                                .background(Color(0xFF1A2542)),
                            contentAlignment = Alignment.Center
                        ) { Text("A", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = ElectricCyan) }
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer { translationX = -(1f - p) * 72f }
                                .background(Color(0xFF2B172A)),
                            contentAlignment = Alignment.Center
                        ) { Text("B", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MotionCoral) }
                    }

                    ClipTransitionType.WIPE_CENTER -> {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color(0xFF1A2542)),
                            contentAlignment = Alignment.Center
                        ) { Text("A", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = ElectricCyan) }
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer { scaleX = p.coerceAtLeast(0.05f) }
                                .background(Color(0xFF2B172A)),
                            contentAlignment = Alignment.Center
                        ) { Text("B", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MotionCoral) }
                    }

                    ClipTransitionType.ZOOM_BURST -> {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer {
                                    val s = 1f + p * 0.4f
                                    scaleX = s
                                    scaleY = s
                                    alpha = 1f - p
                                }
                                .background(Color(0xFF1A2542)),
                            contentAlignment = Alignment.Center
                        ) { Text("A", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = ElectricCyan) }
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer {
                                    val s = 0.6f + p * 0.4f
                                    scaleX = s
                                    scaleY = s
                                    alpha = p
                                }
                                .background(Color(0xFF2B172A)),
                            contentAlignment = Alignment.Center
                        ) { Text("B", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MotionCoral) }
                    }

                    ClipTransitionType.FLASH_WHITE -> {
                        val flashAlpha = (1f - kotlin.math.abs(p - 0.5f) * 2f).coerceIn(0f, 1f)
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(if (p < 0.5f) Color(0xFF1A2542) else Color(0xFF2B172A)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (p < 0.5f) "A" else "B",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = if (p < 0.5f) ElectricCyan else MotionCoral
                            )
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.White.copy(alpha = flashAlpha * 0.78f))
                        )
                    }

                    ClipTransitionType.GLITCH_CUT -> {
                        val jitter = if (p in 0.25f..0.75f) ((p * 25f).toInt() % 3 - 1) * 5f else 0f
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer { translationX = jitter }
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(ElectricCyan.copy(alpha = 0.25f), StudioObsidian, MotionCoral.copy(alpha = 0.28f))
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (p < 0.5f) "A" else "B",
                                fontFamily = SyneFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 14.sp,
                                color = Color.White
                            )
                        }
                    }
                }

                if (selected) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = MotionCoral,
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
                    text = transition.label,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = if (selected) MotionCoral else TextPrimary,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
