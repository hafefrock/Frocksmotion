package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.DataObject
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.studio.BlueprintSummary
import com.example.studio.StudioAiBlueprintKit
import com.example.studio.StudioAnimationCatalog
import com.example.studio.StudioEffectCatalog
import com.example.studio.StudioFontCatalog
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MotionCoral
import com.example.ui.theme.RenderGreen
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioObsidian
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioSurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiBridgeBottomSheet(
    isInStudio: Boolean,
    projectTitle: String,
    onBuildSpec: (includeCurrentProject: Boolean) -> String,
    onExportBlueprintJson: () -> String,
    onImportBlueprint: suspend (rawInput: String, asNewProject: Boolean) -> Result<BlueprintSummary>,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var jsonInput by rememberSaveable { mutableStateOf("") }
    var importAsNewDraft by rememberSaveable { mutableStateOf(!isInStudio) }
    var statusMessage by remember { mutableStateOf<String?>(null) }
    var statusIsError by remember { mutableStateOf(false) }
    var pendingSaveContent by remember { mutableStateOf<String?>(null) }
    var isImporting by remember { mutableStateOf(false) }

    val decodedPreview = remember(jsonInput) {
        if (jsonInput.isBlank()) {
            null
        } else {
            StudioAiBlueprintKit.decodeBlueprint(jsonInput).map { StudioAiBlueprintKit.summarize(it) }
        }
    }

    val saveSpecLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/markdown")
    ) { uri ->
        val content = pendingSaveContent
        pendingSaveContent = null
        if (uri != null && content != null) {
            scope.launch {
                val ok = withContext(Dispatchers.IO) {
                    runCatching {
                        context.contentResolver.openOutputStream(uri)?.use { out ->
                            out.write(content.toByteArray(Charsets.UTF_8))
                        } ?: error("Stream gagal dibuka")
                    }.isSuccess
                }
                statusIsError = !ok
                statusMessage = if (ok) {
                    "Spec fullset (.md) berhasil disimpan."
                } else {
                    "Gagal menyimpan file .md."
                }
            }
        }
    }

    val saveJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        val content = pendingSaveContent
        pendingSaveContent = null
        if (uri != null && content != null) {
            scope.launch {
                val ok = withContext(Dispatchers.IO) {
                    runCatching {
                        context.contentResolver.openOutputStream(uri)?.use { out ->
                            out.write(content.toByteArray(Charsets.UTF_8))
                        } ?: error("Stream gagal dibuka")
                    }.isSuccess
                }
                statusIsError = !ok
                statusMessage = if (ok) {
                    "Blueprint JSON berhasil disimpan."
                } else {
                    "Gagal menyimpan file .json."
                }
            }
        }
    }

    val openJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val text = withContext(Dispatchers.IO) {
                    runCatching {
                        context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use {
                            it.readText()
                        }
                    }.getOrNull()
                }
                if (!text.isNullOrBlank()) {
                    jsonInput = text
                    statusIsError = false
                    statusMessage = "File JSON dimuat. Periksa ringkasan lalu tekan Terapkan."
                } else {
                    statusIsError = true
                    statusMessage = "File kosong atau tidak bisa dibaca."
                }
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = StudioSurface,
        contentColor = TextPrimary,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        dragHandle = {
            Surface(
                modifier = Modifier
                    .padding(vertical = 10.dp)
                    .size(width = 40.dp, height = 4.dp),
                shape = CircleShape,
                color = StudioBorder
            ) {}
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 18.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = ElectricCyan.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.45f))
                ) {
                    Box(
                        modifier = Modifier.size(44.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DataObject,
                            contentDescription = null,
                            tint = ElectricCyan,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.ai_bridge_title),
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary
                    )
                    Text(
                        text = stringResource(R.string.ai_bridge_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("ai_bridge_close_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.action_close),
                        tint = TextSecondary
                    )
                }
            }

            // Live Fullset Counts
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CatalogCountBadge("${StudioEffectCatalog.allEffects.size} Efek")
                CatalogCountBadge("${StudioFontCatalog.allFonts.size} Font")
                CatalogCountBadge("${StudioAnimationCatalog.allAnimations.size} Animasi")
                CatalogCountBadge("Schema v${StudioAiBlueprintKit.SCHEMA_VERSION}")
            }

            if (statusMessage != null) {
                val accent = if (statusIsError) MotionCoral else RenderGreen
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("ai_bridge_status_banner"),
                    shape = RoundedCornerShape(12.dp),
                    color = accent.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = if (statusIsError) Icons.Rounded.ErrorOutline else Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = statusMessage.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = TextPrimary,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Section 1: Spec Fullset untuk AI Luar
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = StudioSurfaceElevated,
                border = BorderStroke(1.dp, StudioBorder)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = stringResource(R.string.ai_bridge_spec_section),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = ElectricCyan
                    )
                    Text(
                        text = "Berisi daftar semua ID Video FX, Kamera Motion, Color Grading, Font, Animasi Teks, Stiker, Transisi, Beat, Keyframe, dan aturan JSON.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                val spec = onBuildSpec(false)
                                copyToClipboard(context, "FROCKSMOTION Spec Fullset", spec)
                                statusIsError = false
                                statusMessage = "Spec Fullset (Dari 0) disalin ke clipboard (${spec.length / 1024} KB). Tempel ke ChatGPT/Claude/Gemini."
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("ai_copy_spec_scratch"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ElectricCyan,
                                contentColor = StudioObsidian
                            ),
                            contentPadding = PaddingValues(horizontal = 10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ContentCopy,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.ai_bridge_copy_spec_scratch),
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        if (isInStudio) {
                            OutlinedButton(
                                onClick = {
                                    val spec = onBuildSpec(true)
                                    copyToClipboard(context, "FROCKSMOTION Spec + Proyek", spec)
                                    statusIsError = false
                                    statusMessage = "Spec + JSON Proyek Aktif disalin (${spec.length / 1024} KB)."
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("ai_copy_spec_project"),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.65f)),
                                contentPadding = PaddingValues(horizontal = 10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = ElectricCyan,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = stringResource(R.string.ai_bridge_copy_spec_project),
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = ElectricCyan,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                val spec = onBuildSpec(isInStudio)
                                pendingSaveContent = spec
                                saveSpecLauncher.launch("frocksmotion_ai_spec.md")
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("ai_save_spec_md"),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, StudioBorder),
                            contentPadding = PaddingValues(horizontal = 10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Download,
                                contentDescription = null,
                                tint = TextPrimary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.ai_bridge_save_md),
                                style = MaterialTheme.typography.labelMedium,
                                color = TextPrimary
                            )
                        }

                        OutlinedButton(
                            onClick = {
                                val spec = onBuildSpec(isInStudio)
                                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_SUBJECT, "FROCKSMOTION AI Fullset Spec")
                                    putExtra(Intent.EXTRA_TEXT, spec)
                                }
                                context.startActivity(
                                    Intent.createChooser(sendIntent, "Bagikan Spec AI")
                                )
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("ai_share_spec_button"),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, StudioBorder),
                            contentPadding = PaddingValues(horizontal = 10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Share,
                                contentDescription = null,
                                tint = TextPrimary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.ai_bridge_share_spec),
                                style = MaterialTheme.typography.labelMedium,
                                color = TextPrimary
                            )
                        }
                    }
                }
            }

            // Section 2: Ekspor & Impor Blueprint JSON
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = StudioSurfaceElevated,
                border = BorderStroke(1.dp, StudioBorder)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = stringResource(R.string.ai_bridge_blueprint_section),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = ElectricCyan
                    )

                    if (isInStudio) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    val json = onExportBlueprintJson()
                                    copyToClipboard(context, "Blueprint $projectTitle", json)
                                    statusIsError = false
                                    statusMessage = "Blueprint JSON \"$projectTitle\" disalin ke clipboard."
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("ai_copy_blueprint_json"),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, StudioBorder),
                                contentPadding = PaddingValues(horizontal = 10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ContentCopy,
                                    contentDescription = null,
                                    tint = ElectricCyan,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = stringResource(R.string.ai_bridge_copy_json),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TextPrimary
                                )
                            }

                            OutlinedButton(
                                onClick = {
                                    val json = onExportBlueprintJson()
                                    pendingSaveContent = json
                                    val safeFileName = projectTitle
                                        .lowercase()
                                        .replace(Regex("[^a-z0-9]+"), "_")
                                        .trim('_')
                                        .ifEmpty { "blueprint" }
                                    saveJsonLauncher.launch("${safeFileName}.json")
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("ai_save_blueprint_json"),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, StudioBorder),
                                contentPadding = PaddingValues(horizontal = 10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Download,
                                    contentDescription = null,
                                    tint = ElectricCyan,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = stringResource(R.string.ai_bridge_save_json),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TextPrimary
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                val pasted = readFromClipboard(context)
                                if (!pasted.isNullOrBlank()) {
                                    jsonInput = pasted
                                    statusIsError = false
                                    statusMessage = "Teks ditempel dari clipboard."
                                } else {
                                    statusIsError = true
                                    statusMessage = "Clipboard kosong atau tidak berisi teks."
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("ai_paste_clipboard"),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.55f)),
                            contentPadding = PaddingValues(horizontal = 8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ContentPaste,
                                contentDescription = null,
                                tint = ElectricCyan,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = stringResource(R.string.ai_bridge_paste_clipboard),
                                style = MaterialTheme.typography.labelMedium,
                                color = TextPrimary,
                                maxLines = 1
                            )
                        }

                        OutlinedButton(
                            onClick = {
                                openJsonLauncher.launch(arrayOf("application/json", "text/plain", "text/*"))
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("ai_pick_json_file"),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, StudioBorder),
                            contentPadding = PaddingValues(horizontal = 8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.FolderOpen,
                                contentDescription = null,
                                tint = TextPrimary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = stringResource(R.string.ai_bridge_pick_json),
                                style = MaterialTheme.typography.labelMedium,
                                color = TextPrimary,
                                maxLines = 1
                            )
                        }

                        OutlinedButton(
                            onClick = {
                                jsonInput = StudioAiBlueprintKit.createStarterExampleBlueprintJson()
                                statusIsError = false
                                statusMessage = "Contoh blueprint Remotion-style dimuat. Siap diterapkan ke Studio."
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("ai_load_sample_json"),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, StudioBorder),
                            contentPadding = PaddingValues(horizontal = 8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = RenderGreen,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = stringResource(R.string.ai_bridge_load_sample),
                                style = MaterialTheme.typography.labelMedium,
                                color = TextPrimary,
                                maxLines = 1
                            )
                        }
                    }

                    OutlinedTextField(
                        value = jsonInput,
                        onValueChange = { jsonInput = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("ai_json_input"),
                        placeholder = {
                            Text(
                                text = stringResource(R.string.ai_bridge_json_hint),
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted
                            )
                        },
                        trailingIcon = if (jsonInput.isNotEmpty()) {
                            {
                                IconButton(
                                    onClick = { jsonInput = "" },
                                    modifier = Modifier.minimumInteractiveComponentSize()
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Bersihkan JSON",
                                        tint = TextMuted
                                    )
                                }
                            }
                        } else null,
                        textStyle = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 11.sp,
                            color = TextPrimary
                        ),
                        minLines = 4,
                        maxLines = 7,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ElectricCyan,
                            unfocusedBorderColor = StudioBorder,
                            focusedContainerColor = StudioObsidian,
                            unfocusedContainerColor = StudioObsidian
                        )
                    )

                    if (decodedPreview != null) {
                        decodedPreview.fold(
                            onSuccess = { summary ->
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("ai_blueprint_valid_preview"),
                                    shape = RoundedCornerShape(12.dp),
                                    color = RenderGreen.copy(alpha = 0.10f),
                                    border = BorderStroke(1.dp, RenderGreen.copy(alpha = 0.45f))
                                ) {
                                    Column(
                                        modifier = Modifier.padding(10.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.CheckCircle,
                                                contentDescription = null,
                                                tint = RenderGreen,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Text(
                                                text = "Siap Dimuat: ${summary.title ?: "Komposisi AI"}",
                                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                                color = TextPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Text(
                                            text = "${summary.aspectRatio.shortLabel} • ${summary.durationMs / 1000}s • ${summary.clipCount} Klip • ${summary.textCount} Teks • ${summary.effectCount} Efek • ${summary.overlayCount} Overlay • ${summary.audioCount} Audio",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontFamily = JetBrainsMonoFontFamily
                                            ),
                                            color = TextSecondary
                                        )
                                    }
                                }
                            },
                            onFailure = { err ->
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("ai_blueprint_error_preview"),
                                    shape = RoundedCornerShape(12.dp),
                                    color = MotionCoral.copy(alpha = 0.12f),
                                    border = BorderStroke(1.dp, MotionCoral.copy(alpha = 0.5f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.ErrorOutline,
                                            contentDescription = null,
                                            tint = MotionCoral,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = err.message ?: "JSON tidak valid.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextPrimary
                                        )
                                    }
                                }
                            }
                        )
                    }

                    if (isInStudio && decodedPreview?.isSuccess == true) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                selected = !importAsNewDraft,
                                onClick = { importAsNewDraft = false },
                                label = {
                                    Text(
                                        text = stringResource(R.string.ai_bridge_replace_current),
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                modifier = Modifier.weight(1f),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ElectricCyan.copy(alpha = 0.18f),
                                    selectedLabelColor = ElectricCyan
                                )
                            )
                            FilterChip(
                                selected = importAsNewDraft,
                                onClick = { importAsNewDraft = true },
                                label = {
                                    Text(
                                        text = stringResource(R.string.ai_bridge_open_as_new),
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                modifier = Modifier.weight(1f),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ElectricCyan.copy(alpha = 0.18f),
                                    selectedLabelColor = ElectricCyan
                                )
                            )
                        }
                    }

                    Button(
                        onClick = {
                            if (isImporting) return@Button
                            isImporting = true
                            scope.launch {
                                val res = onImportBlueprint(jsonInput, importAsNewDraft || !isInStudio)
                                isImporting = false
                                res.onFailure { err ->
                                    statusIsError = true
                                    statusMessage = err.message ?: "Gagal memuat blueprint."
                                }
                            }
                        },
                        enabled = decodedPreview?.isSuccess == true && !isImporting,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("ai_apply_blueprint_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ElectricCyan,
                            contentColor = StudioObsidian,
                            disabledContainerColor = StudioBorder.copy(alpha = 0.4f),
                            disabledContentColor = TextMuted
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.ai_bridge_apply_studio),
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun CatalogCountBadge(text: String) {
    Surface(
        shape = RoundedCornerShape(50),
        color = StudioObsidian,
        border = BorderStroke(1.dp, StudioBorder)
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold
            ),
            color = ElectricCyan
        )
    }
}

private fun copyToClipboard(context: Context, label: String, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return
    clipboard.setPrimaryClip(ClipData.newPlainText(label, text))
}

private fun readFromClipboard(context: Context): String? {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return null
    val clip = clipboard.primaryClip ?: return null
    if (clip.itemCount <= 0) return null
    return clip.getItemAt(0).coerceToText(context)?.toString()
}
