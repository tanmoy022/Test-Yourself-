package com.example.ui.screens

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.DocumentScanner
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AdmissionUnit
import com.example.model.AppLanguage
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatMiniPill
import com.example.ui.i18n.Strings
import com.example.ui.state.MainUiState
import com.example.ui.theme.LocalAppPalette
import com.example.ui.theme.MonoNumericStyle
import java.util.Locale

@Composable
fun HomeScreen(
    state: MainUiState,
    onOpenScan: () -> Unit,
    onOpenMockSetup: () -> Unit,
    onOpenBank: (Boolean) -> Unit,
    onOpenExamHub: () -> Unit,
    onOpenUnit: (AdmissionUnit) -> Unit,
    onLoadSamplePack: () -> Unit,
    onResumeDraft: () -> Unit,
    onDiscardDraft: () -> Unit,
    onOpenResult: (String) -> Unit
) {
    val palette = LocalAppPalette.current
    val lang = state.settings.language
    val totalQuestions = state.questions.size
    val totalBookmarks = state.bookmarkCount
    val avgAccuracy = if (state.examResults.isNotEmpty()) {
        state.examResults.map { it.accuracy }.average()
    } else 0.0

    // Subject accuracy snapshot
    val subjectStats = state.examResults
        .flatMap { it.records }
        .filter { it.selectedIndex != null }
        .groupBy { it.subject }
        .map { (subj, recs) ->
            val ok = recs.count { it.selectedIndex == it.correctIndex }
            Triple(subj, ok, recs.size)
        }
        .sortedByDescending { it.third }
        .take(4)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.canvas),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero Summary Card
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(palette.elevated, palette.higher, palette.primary.copy(alpha = 0.25f))
                        )
                    )
                    .padding(18.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = Strings.t(lang, "তোমার প্রস্তুতি, তোমার গতিতে", "Your prep, at your pace"),
                                style = MaterialTheme.typography.headlineMedium,
                                color = palette.text
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = Strings.t(
                                    lang,
                                    "চবি (CU) ও জিএসটি (GST) অফলাইন ভর্তি প্রস্তুতি",
                                    "Offline CU & GST university admission toolkit"
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                color = palette.textMuted
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(palette.primary.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.School,
                                contentDescription = null,
                                tint = palette.primary,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        StatMiniPill(
                            label = Strings.t(lang, "প্রশ্নব্যাংক", "Questions"),
                            value = "$totalQuestions",
                            accent = palette.primary,
                            modifier = Modifier.weight(1f)
                        )
                        StatMiniPill(
                            label = Strings.t(lang, "পরীক্ষা", "Exams"),
                            value = "${state.examResults.size}",
                            accent = palette.soft,
                            modifier = Modifier.weight(1f)
                        )
                        StatMiniPill(
                            label = Strings.t(lang, "গড় নির্ভুলতা", "Accuracy"),
                            value = "${String.format(Locale.US, "%.0f", avgAccuracy)}%",
                            accent = palette.success,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Resume Active Exam Draft Banner
        state.activeDraft?.let { draft ->
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = palette.primary.copy(alpha = 0.14f),
                    border = BorderStroke(1.5.dp, palette.primary.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_resume_draft_banner")
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                tint = palette.primary
                            )
                            Spacer(Modifier.width(6.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = Strings.t(lang, "অসমাপ্ত পরীক্ষা চালু আছে", "Active Exam Draft Ready"),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = palette.primary
                                )
                                Text(
                                    text = "${draft.title} · ${draft.answers.size}/${draft.questions.size} · ${Strings.formatDuration(draft.remainingSeconds)}",
                                    style = MonoNumericStyle.copy(fontSize = 12.sp),
                                    color = palette.text
                                )
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = onResumeDraft,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = palette.primary,
                                    contentColor = palette.onAccent
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("home_resume_button")
                            ) {
                                Text(Strings.t(lang, "আবার শুরু করুন", "Resume Exam"))
                            }
                            OutlinedButton(
                                onClick = onDiscardDraft,
                                border = BorderStroke(1.dp, palette.border),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("home_discard_draft_button")
                            ) {
                                Text(Strings.delete(lang), color = palette.textMuted)
                            }
                        }
                    }
                }
            }
        }

        // CU & GST Admission Shortcut Cards
        item {
            SectionHeader(
                title = Strings.t(lang, "বিশ্ববিদ্যালয় ভর্তি হাব", "Admission Hubs"),
                subtitle = Strings.t(lang, "অফিসিয়াল নিয়ম ও প্যাটার্ন মডেল প্রশ্ন", "Official rules & pattern-aligned mocks"),
                actionLabel = Strings.t(lang, "সবগুলো", "View all"),
                onAction = onOpenExamHub
            )
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                UniversityShortcutCard(
                    badge = "CU",
                    title = Strings.t(lang, "চট্টগ্রাম বিশ্ববিদ্যালয়", "Chittagong Univ."),
                    units = "B · C Units",
                    accent = palette.primary,
                    onClick = { onOpenUnit(AdmissionUnit.CU_B) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("home_cu_card")
                )
                UniversityShortcutCard(
                    badge = "GST",
                    title = Strings.t(lang, "জিএসটি গুচ্ছ ভর্তি", "GST Cluster"),
                    units = "A · B · C Units",
                    accent = palette.soft,
                    onClick = { onOpenUnit(AdmissionUnit.GST_A) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("home_gst_card")
                )
            }
        }

        // Quick Actions Grid
        item {
            SectionHeader(title = Strings.t(lang, "দ্রুত কাজ", "Quick Actions"))
            Spacer(Modifier.height(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    QuickActionTile(
                        icon = Icons.Rounded.DocumentScanner,
                        title = Strings.t(lang, "বই স্ক্যান", "Scan Book"),
                        subtitle = Strings.t(lang, "OCR ও ৬-পয়েন্ট যাচাই", "OCR & 6-pt check"),
                        tint = palette.primary,
                        onClick = onOpenScan,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_action_scan")
                    )
                    QuickActionTile(
                        icon = Icons.Rounded.Quiz,
                        title = Strings.t(lang, "মক পরীক্ষা", "Mock Exam"),
                        subtitle = Strings.t(lang, "কাস্টম টাইমার ও মার্কিং", "Custom timer & marks"),
                        tint = palette.soft,
                        onClick = onOpenMockSetup,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_action_mock")
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    QuickActionTile(
                        icon = Icons.AutoMirrored.Rounded.MenuBook,
                        title = Strings.t(lang, "প্রশ্নব্যাংক", "Question Bank"),
                        subtitle = "$totalQuestions ${Strings.t(lang, "টি প্রশ্ন", "saved")}",
                        tint = palette.success,
                        onClick = { onOpenBank(false) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_action_bank")
                    )
                    QuickActionTile(
                        icon = Icons.Rounded.Bookmark,
                        title = Strings.bookmarks(lang),
                        subtitle = "$totalBookmarks ${Strings.t(lang, "টি চিহ্নিত", "starred")}",
                        tint = palette.warning,
                        onClick = { onOpenBank(true) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_action_bookmarks")
                    )
                }
                OutlinedButton(
                    onClick = onLoadSamplePack,
                    border = BorderStroke(1.dp, palette.border),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("quick_action_load_sample")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Download,
                        contentDescription = null,
                        tint = palette.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = Strings.loadSamplePack(lang) + " (CU & GST)",
                        color = palette.text
                    )
                }
            }
        }

        // Subject Accuracy Snapshot
        if (subjectStats.isNotEmpty()) {
            item {
                SectionHeader(title = Strings.t(lang, "বিষয়ভিত্তিক নির্ভুলতা", "Subject Accuracy Snapshot"))
                Spacer(Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = palette.surface,
                    border = BorderStroke(1.dp, palette.border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        subjectStats.forEach { (subject, correct, total) ->
                            val ratio = if (total > 0) correct.toFloat() / total.toFloat() else 0f
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = subject,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = palette.text
                                    )
                                    Text(
                                        text = "$correct/$total (${(ratio * 100).toInt()}%)",
                                        style = MonoNumericStyle.copy(fontSize = 12.sp, fontWeight = FontWeight.SemiBold),
                                        color = palette.primary
                                    )
                                }
                                LinearProgressIndicator(
                                    progress = { ratio },
                                    color = palette.primary,
                                    trackColor = palette.elevated,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(7.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                )
                            }
                        }
                    }
                }
            }
        }

        // Recent Exam Results
        item {
            SectionHeader(
                title = Strings.t(lang, "সাম্প্রতিক ফলাফল", "Recent Exam Results")
            )
        }

        if (state.examResults.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = palette.surface,
                    border = BorderStroke(1.dp, palette.border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Quiz,
                            contentDescription = null,
                            tint = palette.textMuted,
                            modifier = Modifier.size(32.dp)
                        )
                        Text(
                            text = Strings.t(lang, "এখনো কোনো পরীক্ষা দেওয়া হয়নি", "No completed exams yet"),
                            style = MaterialTheme.typography.titleSmall,
                            color = palette.text
                        )
                        Text(
                            text = Strings.t(lang, "উপরের মক পরীক্ষা বা CU/GST ইউনিট থেকে শুরু করুন।", "Start a custom mock exam or CU/GST drill above."),
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.textMuted
                        )
                    }
                }
            }
        } else {
            items(state.examResults.take(3), key = { it.id }) { res ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = palette.surface,
                    border = BorderStroke(1.dp, palette.border),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onOpenResult(res.id) }
                        .testTag("home_result_card_${res.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = res.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = palette.text,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${Strings.t(lang, "সঠিক", "Correct")} ${res.correctCount} · ${Strings.t(lang, "ভুল", "Wrong")} ${res.wrongCount} · ${Strings.formatDuration(res.timeTakenSeconds)}",
                                style = MonoNumericStyle.copy(fontSize = 11.sp),
                                color = palette.textMuted
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = "${Strings.formatNum(res.netScore)}/${Strings.formatNum(res.maxScore)}",
                            style = MonoNumericStyle.copy(fontSize = 15.sp, fontWeight = FontWeight.Bold),
                            color = palette.primary
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            tint = palette.textMuted,
                            modifier = Modifier
                                .padding(start = 6.dp)
                                .size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun UniversityShortcutCard(
    badge: String,
    title: String,
    units: String,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalAppPalette.current
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = palette.surface,
        border = BorderStroke(1.dp, palette.border),
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(accent.copy(alpha = 0.16f))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = badge,
                    style = MonoNumericStyle.copy(fontSize = 12.sp, fontWeight = FontWeight.Bold),
                    color = accent
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = palette.text,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = units,
                style = MaterialTheme.typography.bodySmall,
                color = palette.textMuted
            )
        }
    }
}

@Composable
private fun QuickActionTile(
    icon: ImageVector,
    title: String,
    subtitle: String,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalAppPalette.current
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = palette.surface,
        border = BorderStroke(1.dp, palette.border),
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(tint.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = tint,
                    modifier = Modifier.size(21.dp)
                )
            }
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = palette.text,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
