package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.TextSnippet
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.OpenInBrowser
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import coil.compose.AsyncImage
import com.example.data.AdmissionSeedData
import com.example.model.AppLanguage
import com.example.model.DraftMcq
import com.example.model.ScanPage
import com.example.model.ScanSourceType
import com.example.ui.components.StatMiniPill
import com.example.ui.i18n.Strings
import com.example.ui.state.ScanUiState
import com.example.ui.theme.LocalAppPalette
import com.example.ui.theme.MonoNumericStyle
import java.io.File
import java.util.Locale

@Composable
fun ScanScreen(
    scanState: ScanUiState,
    language: AppLanguage,
    onTogglePenSuppression: (Boolean) -> Unit,
    onSetFilter: (String) -> Unit,
    onImagesPicked: (List<Uri>) -> Unit,
    onRemovePage: (String) -> Unit,
    onParsePastedText: (String) -> Unit,
    onSelectCorrectOption: (String, Int) -> Unit,
    onEditDraft: (DraftMcq) -> Unit,
    onRegenerateDistractors: (String) -> Unit,
    onToggleApprove: (String) -> Unit,
    onDeleteDraft: (String) -> Unit,
    onSaveValidDrafts: () -> Unit
) {
    val palette = LocalAppPalette.current
    val context = LocalContext.current

    var showPasteDialog by remember { mutableStateOf(false) }
    var editingDraft by remember { mutableStateOf<DraftMcq?>(null) }
    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }
    var cameraPermissionDenied by remember { mutableStateOf(false) }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia()
    ) { uris ->
        if (uris.isNotEmpty()) {
            onImagesPicked(uris)
        }
    }

    val takePictureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val uri = pendingCameraUri
        if (success && uri != null) {
            onImagesPicked(listOf(uri))
        }
    }

    fun launchCameraCapture() {
        val dir = File(context.cacheDir, "captures").apply { mkdirs() }
        val file = File(dir, "scan_${System.currentTimeMillis()}.jpg")
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        pendingCameraUri = uri
        takePictureLauncher.launch(uri)
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            cameraPermissionDenied = false
            launchCameraCapture()
        } else {
            cameraPermissionDenied = true
        }
    }

    val allDrafts = scanState.drafts
    val original4Count = allDrafts.count { it.sourceType == ScanSourceType.ORIGINAL_4OPT }
    val generatedCount = allDrafts.count { it.sourceType == ScanSourceType.Q_AND_A || it.sourceType == ScanSourceType.INLINE_QA || it.sourceType == ScanSourceType.KEY_VALUE }
    val factsTablesCount = allDrafts.count { it.sourceType == ScanSourceType.TABLE_ROW || it.sourceType == ScanSourceType.FACT_PARAGRAPH }
    val needsReviewCount = allDrafts.count { it.isFlagged && !it.isApproved }
    val saveableCount = allDrafts.count { it.canSave }

    val filteredDrafts = remember(allDrafts, scanState.activeFilter) {
        when (scanState.activeFilter) {
            "ORIGINAL" -> allDrafts.filter { it.sourceType == ScanSourceType.ORIGINAL_4OPT }
            "GENERATED" -> allDrafts.filter { it.sourceType == ScanSourceType.Q_AND_A || it.sourceType == ScanSourceType.INLINE_QA || it.sourceType == ScanSourceType.KEY_VALUE }
            "FACTS" -> allDrafts.filter { it.sourceType == ScanSourceType.TABLE_ROW || it.sourceType == ScanSourceType.FACT_PARAGRAPH }
            "REVIEW" -> allDrafts.filter { it.isFlagged && !it.isApproved }
            else -> allDrafts
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.canvas),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Honest OCR Architecture Banner
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = palette.elevated,
                border = BorderStroke(1.dp, palette.border),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Info,
                        contentDescription = null,
                        tint = palette.primary,
                        modifier = Modifier
                            .padding(top = 2.dp)
                            .size(20.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            text = Strings.t(language = language, bn = "স্মার্ট বুক স্ক্যানার (অফলাইন ML Kit)", en = "Smart Book Scanner (On-Device ML Kit)"),
                            style = MaterialTheme.typography.titleSmall,
                            color = palette.text
                        )
                        Text(
                            text = Strings.t(
                                language,
                                "বান্ডেল করা ML Kit Latin OCR ইংরেজি ও সংখ্যার পৃষ্ঠা পড়ে। বাংলা লিপি বা জটিল টেবিলের জন্য নিচের 'পেস্ট / টাইপ (BN & EN)' বাটন ব্যবহার করুন।",
                                "Bundled ML Kit Latin OCR reads English & numeric pages offline. For Bengali script or complex tables, use the 'Paste / Type Q&A Text (BN & EN)' dialog below."
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.textMuted
                        )
                    }
                }
            }
        }

        // Capture Actions Row
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = {
                            galleryLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.primary,
                            contentColor = palette.onAccent
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("scan_pick_gallery_button")
                    ) {
                        Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(Strings.t(language, "গ্যালারি (বহু)", "Gallery (Multi)"), maxLines = 1)
                    }

                    OutlinedButton(
                        onClick = {
                            val granted = ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.CAMERA
                            ) == PackageManager.PERMISSION_GRANTED
                            if (granted) {
                                launchCameraCapture()
                            } else {
                                cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                            }
                        },
                        border = BorderStroke(1.dp, palette.border),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("scan_camera_button")
                    ) {
                        Icon(Icons.Rounded.CameraAlt, contentDescription = null, tint = palette.primary, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(Strings.t(language, "ক্যামেরা", "Camera"), color = palette.text)
                    }
                }

                OutlinedButton(
                    onClick = { showPasteDialog = true },
                    border = BorderStroke(1.dp, palette.primary.copy(alpha = 0.6f)),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("scan_paste_text_button")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.TextSnippet, contentDescription = null, tint = palette.primary, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        Strings.t(language, "পেস্ট / টাইপ প্রশ্ন ও উত্তর (BN & EN)", "Paste / Type Q&A Text (BN & EN)"),
                        color = palette.primary
                    )
                }

                if (cameraPermissionDenied) {
                    Text(
                        text = Strings.t(
                            language,
                            "ক্যামেরা অনুমতি বাতিল হয়েছে — গ্যালারি বা পেস্ট ডায়ালগ ব্যবহার করতে পারেন।",
                            "Camera permission denied. You can still use Gallery or Paste Text."
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.warning
                    )
                }
            }
        }

        // Pen-Mark & Highlighter Filter Toggle
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = palette.surface,
                border = BorderStroke(1.dp, palette.border),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = palette.soft,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = Strings.t(language, "কলমের দাগ ও হাইলাইটার ফিল্টার", "Pen-Mark & Highlighter Suppression"),
                            style = MaterialTheme.typography.titleSmall,
                            color = palette.text
                        )
                        Text(
                            text = Strings.t(language, "নীল/লাল কালি, টিক ও নিওন হাইলাইট মুছে ফেলে", "Suppresses blue/red ballpoint ink & neon highlighters"),
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.textMuted
                        )
                    }
                    Switch(
                        checked = scanState.suppressPenMarks,
                        onCheckedChange = onTogglePenSuppression,
                        modifier = Modifier.testTag("scan_pen_filter_switch")
                    )
                }
            }
        }

        // Queued Scanned Pages with Telemetry
        if (scanState.pages.isNotEmpty()) {
            item {
                Text(
                    text = Strings.t(language, "পৃষ্ঠা কিউ (${scanState.pages.size})", "Scan Queue (${scanState.pages.size})"),
                    style = MaterialTheme.typography.titleSmall,
                    color = palette.text
                )
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(scanState.pages, key = { it.id }) { page ->
                        ScanPageQueueCard(
                            page = page,
                            language = language,
                            onRemove = { onRemovePage(page.id) }
                        )
                    }
                }
            }
        }

        // Summary Stat Tiles + Save Button
        if (allDrafts.isNotEmpty()) {
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatMiniPill(
                        label = Strings.t(language, "মোট", "Total"),
                        value = "${allDrafts.size}",
                        accent = palette.text,
                        modifier = Modifier.weight(1f)
                    )
                    StatMiniPill(
                        label = Strings.t(language, "সংরক্ষণযোগ্য", "Ready"),
                        value = "$saveableCount",
                        accent = palette.success,
                        modifier = Modifier.weight(1f)
                    )
                    StatMiniPill(
                        label = Strings.t(language, "যাচাই বাকি", "Review"),
                        value = "$needsReviewCount",
                        accent = if (needsReviewCount > 0) palette.warning else palette.success,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Filter Chips
            item {
                val filters = listOf(
                    "ALL" to "${Strings.all(language)} (${allDrafts.size})",
                    "ORIGINAL" to "${Strings.t(language, "মূল ৪ অপশন", "Original 4-Opt")} ($original4Count)",
                    "GENERATED" to "${Strings.t(language, "জেনারেটেড", "Generated")} ($generatedCount)",
                    "FACTS" to "${Strings.t(language, "তথ্য ও টেবিল", "Facts & Tables")} ($factsTablesCount)",
                    "REVIEW" to "${Strings.t(language, "যাচাই প্রয়োজন", "Needs Review")} ($needsReviewCount)"
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(filters) { (key, label) ->
                        FilterChip(
                            selected = scanState.activeFilter == key,
                            onClick = { onSetFilter(key) },
                            label = { Text(label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = palette.primary.copy(alpha = 0.2f),
                                selectedLabelColor = palette.primary
                            ),
                            modifier = Modifier.testTag("scan_filter_$key")
                        )
                    }
                }
            }

            // Save Approved Bar
            item {
                Button(
                    onClick = onSaveValidDrafts,
                    enabled = saveableCount > 0,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.primary,
                        contentColor = palette.onAccent
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("scan_save_approved_button")
                ) {
                    Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        Strings.t(
                            language,
                            "ব্যাংকে সংরক্ষণ করুন ($saveableCount/${allDrafts.size})",
                            "Save Valid Drafts to Bank ($saveableCount/${allDrafts.size})"
                        )
                    )
                }
            }
        }

        // Draft Cards with 6-Point ValidationReport
        if (filteredDrafts.isEmpty() && !scanState.isScanning) {
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = palette.surface,
                    border = BorderStroke(1.dp, palette.border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.TextSnippet,
                            contentDescription = null,
                            tint = palette.textMuted,
                            modifier = Modifier.size(36.dp)
                        )
                        Text(
                            text = Strings.t(language, "কোনো ড্রাফট MCQ নেই", "No extracted drafts yet"),
                            style = MaterialTheme.typography.titleSmall,
                            color = palette.text
                        )
                        Text(
                            text = Strings.t(
                                language,
                                "ছবি স্ক্যান করুন অথবা পেস্ট ডায়ালগে 'উদাহরণ লোড করুন' চেপে ৬টি ফরম্যাট একসাথে পরীক্ষা করুন।",
                                "Pick book photos or open Paste Text and tap 'Load Example' to test all 6 formats."
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.textMuted
                        )
                    }
                }
            }
        } else {
            items(filteredDrafts, key = { it.id }) { draft ->
                DraftMcqCard(
                    draft = draft,
                    language = language,
                    onSelectCorrect = { idx -> onSelectCorrectOption(draft.id, idx) },
                    onEdit = { editingDraft = draft },
                    onRegenerate = { onRegenerateDistractors(draft.id) },
                    onApprove = { onToggleApprove(draft.id) },
                    onDelete = { onDeleteDraft(draft.id) },
                    onVerifyOnWeb = {
                        val intent = Intent(
                            Intent.ACTION_VIEW,
                            Uri.parse("https://www.google.com/search?q=${Uri.encode(draft.question)}")
                        )
                        runCatching { context.startActivity(intent) }
                    }
                )
            }
        }
    }

    if (showPasteDialog) {
        PasteTextDialog(
            language = language,
            onDismiss = { showPasteDialog = false },
            onSubmit = { text ->
                onParsePastedText(text)
                showPasteDialog = false
            }
        )
    }

    editingDraft?.let { draft ->
        EditDraftDialog(
            draft = draft,
            language = language,
            onDismiss = { editingDraft = null },
            onSave = { updated ->
                onEditDraft(updated)
                editingDraft = null
            }
        )
    }
}

@Composable
private fun ScanPageQueueCard(
    page: ScanPage,
    language: AppLanguage,
    onRemove: () -> Unit
) {
    val palette = LocalAppPalette.current
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = palette.surface,
        border = BorderStroke(1.dp, palette.border),
        modifier = Modifier.width(156.dp)
    ) {
        Column(modifier = Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(82.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(palette.elevated)
            ) {
                AsyncImage(
                    model = page.uriString,
                    contentDescription = page.label,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                if (page.isProcessing) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(palette.canvas.copy(alpha = 0.65f)),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            color = palette.primary,
                            modifier = Modifier.size(24.dp),
                            strokeWidth = 2.5.dp
                        )
                    }
                }
                IconButton(
                    onClick = onRemove,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .testTag("scan_remove_page_${page.id}")
                ) {
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(palette.canvas.copy(alpha = 0.8f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = Strings.delete(language),
                            tint = palette.text,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
            Text(
                text = page.label,
                style = MaterialTheme.typography.labelLarge,
                color = palette.text,
                maxLines = 1
            )
            // Telemetry Badges
            Text(
                text = buildString {
                    append("${page.rotationDegrees}°")
                    if (page.enhanced) append(" · Enhanced")
                    append(" · Ink -${String.format(Locale.US, "%.1f", page.penMarksFilteredPercent)}%")
                },
                style = MonoNumericStyle.copy(fontSize = 10.sp),
                color = palette.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            page.error?.let { err ->
                Text(
                    text = err,
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.danger,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun DraftMcqCard(
    draft: DraftMcq,
    language: AppLanguage,
    onSelectCorrect: (Int) -> Unit,
    onEdit: () -> Unit,
    onRegenerate: () -> Unit,
    onApprove: () -> Unit,
    onDelete: () -> Unit,
    onVerifyOnWeb: () -> Unit
) {
    val palette = LocalAppPalette.current
    val statusColor = when {
        draft.isApproved -> palette.success
        draft.isFlagged -> palette.warning
        else -> palette.success
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = palette.surface,
        border = BorderStroke(
            width = 1.dp,
            color = if (draft.isFlagged && !draft.isApproved) palette.warning.copy(alpha = 0.6f) else palette.border
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("draft_card_${draft.id}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Header badges
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BadgePill(
                    text = if (language == AppLanguage.BN) draft.sourceType.labelBn else draft.sourceType.labelEn,
                    color = palette.primary
                )
                BadgePill(text = draft.category, color = palette.soft)
                Spacer(Modifier.weight(1f))
                Text(
                    text = "${draft.validationReport.passedCount}/6",
                    style = MonoNumericStyle.copy(fontSize = 12.sp, fontWeight = FontWeight.Bold),
                    color = statusColor
                )
            }

            // Question text
            Text(
                text = draft.question,
                style = MaterialTheme.typography.titleMedium,
                color = palette.text
            )

            // Warning tags
            if (draft.flagReasons.isNotEmpty()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = palette.warning.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, palette.warning.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        draft.flagReasons.forEach { reason ->
                            Row(verticalAlignment = Alignment.Top) {
                                Icon(
                                    imageVector = Icons.Rounded.Warning,
                                    contentDescription = null,
                                    tint = palette.warning,
                                    modifier = Modifier
                                        .padding(top = 1.dp)
                                        .size(14.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = reason,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.warning
                                )
                            }
                        }
                    }
                }
            }

            // Inline options (tap to set correct)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                draft.options.forEachIndexed { idx, opt ->
                    val isCorrect = idx == draft.correctIndex
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isCorrect) palette.success.copy(alpha = 0.16f) else palette.elevated,
                        border = BorderStroke(
                            1.dp,
                            if (isCorrect) palette.success else palette.border
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onSelectCorrect(idx) }
                            .testTag("draft_${draft.id}_opt_$idx")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = Strings.optionMarker(idx, language),
                                style = MaterialTheme.typography.labelLarge,
                                color = if (isCorrect) palette.success else palette.primary,
                                modifier = Modifier.width(24.dp)
                            )
                            Text(
                                text = opt.ifBlank { Strings.t(language, "(ফাঁকা — সম্পাদনা করুন)", "(Blank — tap Edit)") },
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (opt.isBlank()) palette.danger else palette.text,
                                modifier = Modifier.weight(1f)
                            )
                            if (isCorrect) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = palette.success,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Strict 6-Point ValidationReport Grid
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = palette.canvas.copy(alpha = 0.55f),
                border = BorderStroke(1.dp, palette.border),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = Strings.t(language, "৬-পয়েন্ট প্রি-সেভ যাচাই রিপোর্ট", "6-Point Pre-Save Validation"),
                        style = MaterialTheme.typography.labelLarge,
                        color = palette.text
                    )
                    draft.validationReport.checks.forEach { chk ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (chk.passed) Icons.Rounded.CheckCircle else Icons.Rounded.ErrorOutline,
                                contentDescription = null,
                                tint = if (chk.passed) palette.success else palette.danger,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "${chk.index}. ${if (language == AppLanguage.BN) chk.titleBn else chk.titleEn}",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (chk.passed) palette.text else palette.danger,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // Action Buttons Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onApprove,
                    border = BorderStroke(1.dp, if (draft.isApproved) palette.success else palette.border),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("draft_approve_${draft.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = if (draft.isApproved) palette.success else palette.textMuted,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = if (draft.isApproved) Strings.t(language, "অনুমোদিত", "Approved") else Strings.t(language, "অনুমোদন", "Approve"),
                        color = if (draft.isApproved) palette.success else palette.text,
                        style = MaterialTheme.typography.labelMedium
                    )
                }

                IconButton(onClick = onEdit, modifier = Modifier.testTag("draft_edit_${draft.id}")) {
                    Icon(Icons.Rounded.Edit, contentDescription = Strings.edit(language), tint = palette.text)
                }
                IconButton(onClick = onRegenerate, modifier = Modifier.testTag("draft_regen_${draft.id}")) {
                    Icon(Icons.Rounded.Refresh, contentDescription = Strings.t(language, "নতুন অপশন", "Regenerate"), tint = palette.soft)
                }
                IconButton(onClick = onVerifyOnWeb, modifier = Modifier.testTag("draft_verify_web_${draft.id}")) {
                    Icon(Icons.Rounded.OpenInBrowser, contentDescription = Strings.t(language, "ওয়েবে যাচাই", "Verify on Web"), tint = palette.primary)
                }
                Spacer(Modifier.weight(1f))
                IconButton(onClick = onDelete, modifier = Modifier.testTag("draft_delete_${draft.id}")) {
                    Icon(Icons.Rounded.Delete, contentDescription = Strings.delete(language), tint = palette.danger)
                }
            }
        }
    }
}

@Composable
private fun BadgePill(text: String, color: androidx.compose.ui.graphics.Color) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = color.copy(alpha = 0.14f)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = color,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            maxLines = 1
        )
    }
}

@Composable
private fun PasteTextDialog(
    language: AppLanguage,
    onDismiss: () -> Unit,
    onSubmit: (String) -> Unit
) {
    val palette = LocalAppPalette.current
    var text by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.surface,
        titleContentColor = palette.text,
        title = {
            Text(Strings.t(language, "পেস্ট / টাইপ প্রশ্ন ও উত্তর (BN & EN)", "Paste / Type Q&A Text (BN & EN)"))
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = Strings.t(
                        language,
                        "৪-অপশন MCQ, প্রশ্ন+উত্তর, Q—A, টেবিল (|), Key:Value ও তথ্যমূলক অনুচ্ছেদ সব সাপোর্ট করে।",
                        "Supports 4-option MCQs, Q+Answer, inline Q—A, pipe/tab tables, Key: Value, and factual sentences."
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textMuted
                )
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    placeholder = { Text(Strings.t(language, "এখানে প্রশ্ন ও উত্তর পেস্ট করুন...", "Paste questions here...")) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(190.dp)
                        .testTag("paste_dialog_input"),
                    maxLines = 15
                )
                TextButton(
                    onClick = { text = AdmissionSeedData.allFormatScannerExample },
                    modifier = Modifier.testTag("paste_load_example_button")
                ) {
                    Text(
                        Strings.t(language, "সব ফরম্যাটের উদাহরণ লোড করুন", "Load All-Format Example"),
                        color = palette.primary
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmit(text) },
                enabled = text.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = palette.primary, contentColor = palette.onAccent),
                modifier = Modifier.testTag("paste_dialog_submit")
            ) {
                Text(Strings.t(language, "MCQ তৈরি করুন", "Generate MCQs"))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(Strings.cancel(language), color = palette.textMuted)
            }
        }
    )
}

@Composable
private fun EditDraftDialog(
    draft: DraftMcq,
    language: AppLanguage,
    onDismiss: () -> Unit,
    onSave: (DraftMcq) -> Unit
) {
    val palette = LocalAppPalette.current
    var question by remember { mutableStateOf(draft.question) }
    var opt0 by remember { mutableStateOf(draft.options.getOrElse(0) { "" }) }
    var opt1 by remember { mutableStateOf(draft.options.getOrElse(1) { "" }) }
    var opt2 by remember { mutableStateOf(draft.options.getOrElse(2) { "" }) }
    var opt3 by remember { mutableStateOf(draft.options.getOrElse(3) { "" }) }
    var correctIdx by remember { mutableIntStateOf(draft.correctIndex) }
    var subject by remember { mutableStateOf(draft.subject) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.surface,
        title = { Text(Strings.t(language, "ড্রাফট সম্পাদনা", "Edit Draft MCQ"), color = palette.text) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = question,
                    onValueChange = { question = it },
                    label = { Text(Strings.t(language, "প্রশ্ন", "Question")) },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = subject,
                    onValueChange = { subject = it },
                    label = { Text(Strings.t(language, "বিষয়", "Subject")) },
                    modifier = Modifier.fillMaxWidth()
                )
                listOf(opt0 to { v: String -> opt0 = v }, opt1 to { v: String -> opt1 = v }, opt2 to { v: String -> opt2 = v }, opt3 to { v: String -> opt3 = v })
                    .forEachIndexed { i, (valStr, onChg) ->
                        OutlinedTextField(
                            value = valStr,
                            onValueChange = onChg,
                            label = { Text("${Strings.optionMarker(i, language)}${if (i == correctIdx) " ✓" else ""}") },
                            trailingIcon = {
                                TextButton(onClick = { correctIdx = i }) {
                                    Text(
                                        if (i == correctIdx) "Correct" else "Set",
                                        color = if (i == correctIdx) palette.success else palette.textMuted
                                    )
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        draft.copy(
                            question = question.trim(),
                            options = listOf(opt0.trim(), opt1.trim(), opt2.trim(), opt3.trim()),
                            correctIndex = correctIdx,
                            subject = subject.trim().ifBlank { "General Knowledge" },
                            hasPrintedAnswerKey = true
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = palette.primary, contentColor = palette.onAccent)
            ) {
                Text(Strings.save(language))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(Strings.cancel(language), color = palette.textMuted) }
        }
    )
}
