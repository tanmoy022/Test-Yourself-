package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.TrendingDown
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.engine.ExamScorer
import com.example.model.AppLanguage
import com.example.model.ExamResult
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatMiniPill
import com.example.ui.i18n.Strings
import com.example.ui.theme.LocalAppPalette
import com.example.ui.theme.MonoNumericStyle
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun StatsScreen(
    results: List<ExamResult>,
    language: AppLanguage,
    onOpenResult: (String) -> Unit,
    onDeleteResult: (String) -> Unit
) {
    val palette = LocalAppPalette.current
    val locale = LocalLocale.current.platformLocale
    val dateFmt = remember(locale) { SimpleDateFormat("dd MMM yyyy, hh:mm a", locale) }

    val totalCorrect = results.sumOf { it.correctCount }
    val totalWrong = results.sumOf { it.wrongCount }
    val totalAttempted = totalCorrect + totalWrong
    val overallAcc = if (totalAttempted > 0) (totalCorrect * 100.0) / totalAttempted else 0.0

    val subjectAnalytics = results
        .flatMap { it.records }
        .groupBy { it.subject }
        .map { (subj, recs) ->
            val ok = recs.count { it.selectedIndex == it.correctIndex }
            val attempted = recs.count { it.selectedIndex != null }
            Triple(subj, ok, attempted)
        }
        .sortedByDescending { it.third }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.canvas),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Overview Stats
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatMiniPill(
                    label = Strings.t(language, "মোট পরীক্ষা", "Exams"),
                    value = "${results.size}",
                    accent = palette.primary,
                    modifier = Modifier.weight(1f)
                )
                StatMiniPill(
                    label = Strings.t(language, "সঠিক", "Correct"),
                    value = "$totalCorrect",
                    accent = palette.success,
                    modifier = Modifier.weight(1f)
                )
                StatMiniPill(
                    label = Strings.t(language, "নির্ভুলতা", "Accuracy"),
                    value = "${String.format(Locale.US, "%.0f", overallAcc)}%",
                    accent = palette.soft,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Subject Analytics
        if (subjectAnalytics.isNotEmpty()) {
            item {
                SectionHeader(title = Strings.t(language, "বিষয়ভিত্তিক বিশ্লেষণ", "Subject Analytics"))
                Spacer(Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = palette.surface,
                    border = BorderStroke(1.dp, palette.border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        subjectAnalytics.forEach { (subj, ok, attempted) ->
                            val ratio = if (attempted > 0) ok.toFloat() / attempted.toFloat() else 0f
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(subj, style = MaterialTheme.typography.titleSmall, color = palette.text)
                                    Text(
                                        text = "$ok/$attempted (${(ratio * 100).toInt()}%)",
                                        style = MonoNumericStyle.copy(fontSize = 12.sp),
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

        // Exam History
        item {
            SectionHeader(title = Strings.t(language, "পরীক্ষার ইতিহাস (${results.size})", "Exam History (${results.size})"))
        }

        if (results.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = palette.surface,
                    border = BorderStroke(1.dp, palette.border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            Strings.t(language, "এখনো কোনো পরীক্ষার রেকর্ড নেই", "No exam history yet"),
                            style = MaterialTheme.typography.titleSmall,
                            color = palette.text
                        )
                    }
                }
            }
        } else {
            items(results, key = { it.id }) { res ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = palette.surface,
                    border = BorderStroke(1.dp, palette.border),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onOpenResult(res.id) }
                        .testTag("stats_result_card_${res.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = res.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = palette.text,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = dateFmt.format(Date(res.completedAt)),
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.textMuted
                            )
                            Text(
                                text = "✓${res.correctCount}  ✕${res.wrongCount}  –${res.skippedCount}  ·  ${Strings.formatDuration(res.timeTakenSeconds)}",
                                style = MonoNumericStyle.copy(fontSize = 11.sp),
                                color = palette.soft
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "${Strings.formatNum(res.netScore)}/${Strings.formatNum(res.maxScore)}",
                                style = MonoNumericStyle.copy(fontSize = 15.sp, fontWeight = FontWeight.Bold),
                                color = palette.primary
                            )
                            Text(
                                text = "${String.format(Locale.US, "%.1f", res.percentage)}%",
                                style = MonoNumericStyle.copy(fontSize = 11.sp),
                                color = palette.success
                            )
                        }
                        IconButton(
                            onClick = { onDeleteResult(res.id) },
                            modifier = Modifier.testTag("stats_delete_${res.id}")
                        ) {
                            Icon(Icons.Rounded.Delete, contentDescription = Strings.delete(language), tint = palette.danger)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ResultDetailScreen(
    result: ExamResult,
    previousResult: ExamResult?,
    bookmarkedIds: Set<String>,
    language: AppLanguage,
    onBack: () -> Unit,
    onToggleBookmark: (String, Boolean) -> Unit,
    onRetakeWrong: (ExamResult) -> Unit
) {
    BackHandler(onBack = onBack)
    val palette = LocalAppPalette.current
    val delta = ExamScorer.compareWithPrevious(result, previousResult)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.canvas),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("result_back_button")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = palette.text)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(result.title, style = MaterialTheme.typography.headlineSmall, color = palette.text, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(
                        text = if (result.autoSubmitted) Strings.t(language, "সময় শেষে স্বয়ংক্রিয় জমা", "Auto-submitted on timeout") else Strings.t(language, "বিস্তারিত ফলাফল বিশ্লেষণ", "Detailed Score Analysis"),
                        style = MaterialTheme.typography.bodySmall,
                        color = if (result.autoSubmitted) palette.warning else palette.textMuted
                    )
                }
            }
        }

        // Score Summary Grid
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = palette.elevated,
                border = BorderStroke(1.dp, palette.primary.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(Strings.t(language, "চূড়ান্ত স্কোর", "Net Score"), style = MaterialTheme.typography.labelLarge, color = palette.textMuted)
                            Text(
                                text = "${Strings.formatNum(result.netScore)} / ${Strings.formatNum(result.maxScore)}",
                                style = MonoNumericStyle.copy(fontSize = 28.sp, fontWeight = FontWeight.Bold),
                                color = palette.primary
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "${String.format(Locale.US, "%.1f", result.percentage)}%",
                                style = MonoNumericStyle.copy(fontSize = 22.sp, fontWeight = FontWeight.Bold),
                                color = palette.success
                            )
                            Text(
                                text = "${Strings.t(language, "সময়", "Time")} ${Strings.formatDuration(result.timeTakenSeconds)}",
                                style = MonoNumericStyle.copy(fontSize = 12.sp),
                                color = palette.textMuted
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatMiniPill(Strings.t(language, "সঠিক", "Correct"), "${result.correctCount}", palette.success, Modifier.weight(1f))
                        StatMiniPill(Strings.t(language, "ভুল", "Wrong"), "${result.wrongCount}", palette.danger, Modifier.weight(1f))
                        StatMiniPill(Strings.t(language, "বাদ", "Skipped"), "${result.skippedCount}", palette.warning, Modifier.weight(1f))
                        StatMiniPill(Strings.t(language, "নির্ভুলতা", "Acc."), "${String.format(Locale.US, "%.0f", result.accuracy)}%", palette.soft, Modifier.weight(1f))
                    }
                }
            }
        }

        // Previous Exam Comparison Card
        if (delta != null && previousResult != null) {
            item {
                val up = delta.scoreDiff >= 0
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = palette.surface,
                    border = BorderStroke(1.dp, palette.border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (up) Icons.AutoMirrored.Rounded.TrendingUp else Icons.AutoMirrored.Rounded.TrendingDown,
                                contentDescription = null,
                                tint = if (up) palette.success else palette.danger
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = Strings.t(language, "পূর্ববর্তী পরীক্ষার সাথে তুলনা", "Previous Exam Comparison"),
                                style = MaterialTheme.typography.titleSmall,
                                color = palette.text
                            )
                        }
                        Text(
                            text = "vs ${previousResult.title}",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.textMuted
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            val signScore = if (delta.scoreDiff >= 0) "+" else ""
                            val signAcc = if (delta.accuracyDiff >= 0) "+" else ""
                            val signTime = if (delta.timeDiffSeconds >= 0) "+" else ""
                            StatMiniPill(
                                label = Strings.t(language, "স্কোর Δ", "Score Δ"),
                                value = "$signScore${Strings.formatNum(delta.scoreDiff)}",
                                accent = if (delta.scoreDiff >= 0) palette.success else palette.danger,
                                modifier = Modifier.weight(1f)
                            )
                            StatMiniPill(
                                label = Strings.t(language, "নির্ভুলতা Δ", "Acc. Δ"),
                                value = "$signAcc${String.format(Locale.US, "%.1f", delta.accuracyDiff)}%",
                                accent = if (delta.accuracyDiff >= 0) palette.success else palette.danger,
                                modifier = Modifier.weight(1f)
                            )
                            StatMiniPill(
                                label = Strings.t(language, "সময় Δ", "Time Δ"),
                                value = "${signTime}${delta.timeDiffSeconds}s",
                                accent = palette.soft,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        // Retake Wrong Questions Action
        if (result.wrongCount > 0) {
            item {
                Button(
                    onClick = { onRetakeWrong(result) },
                    colors = ButtonDefaults.buttonColors(containerColor = palette.primary, contentColor = palette.onAccent),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("result_retake_wrong_button")
                ) {
                    Icon(Icons.Rounded.Replay, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(Strings.t(language, "ভুল প্রশ্নগুলো আবার দিন (${result.wrongCount})", "Retake Wrong Questions (${result.wrongCount})"))
                }
            }
        }

        // Full Per-Question Review
        item {
            SectionHeader(title = Strings.t(language, "প্রশ্নভিত্তিক পর্যালোচনা", "Full Question Review"))
        }

        items(result.records, key = { it.questionId }) { rec ->
            val isCorrect = rec.selectedIndex == rec.correctIndex
            val isSkipped = rec.selectedIndex == null
            val isBm = rec.questionId in bookmarkedIds
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = palette.surface,
                border = BorderStroke(
                    1.dp,
                    when {
                        isSkipped -> palette.border
                        isCorrect -> palette.success.copy(alpha = 0.55f)
                        else -> palette.danger.copy(alpha = 0.55f)
                    }
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = when {
                                isCorrect -> Icons.Rounded.CheckCircle
                                else -> Icons.Rounded.Cancel
                            },
                            contentDescription = null,
                            tint = when {
                                isSkipped -> palette.warning
                                isCorrect -> palette.success
                                else -> palette.danger
                            },
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = when {
                                isSkipped -> Strings.t(language, "উত্তর দেননি", "Skipped")
                                isCorrect -> Strings.t(language, "সঠিক", "Correct")
                                else -> Strings.t(language, "ভুল", "Wrong")
                            },
                            style = MaterialTheme.typography.labelLarge,
                            color = when {
                                isSkipped -> palette.warning
                                isCorrect -> palette.success
                                else -> palette.danger
                            }
                        )
                        Spacer(Modifier.weight(1f))
                        IconButton(onClick = { onToggleBookmark(rec.questionId, isBm) }) {
                            Icon(
                                imageVector = if (isBm) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                                contentDescription = Strings.bookmarks(language),
                                tint = if (isBm) palette.warning else palette.textMuted
                            )
                        }
                    }

                    Text(rec.question, style = MaterialTheme.typography.titleSmall, color = palette.text)
                    rec.options.forEachIndexed { idx, opt ->
                        val tagColor = when {
                            idx == rec.correctIndex -> palette.success
                            idx == rec.selectedIndex -> palette.danger
                            else -> palette.textMuted
                        }
                        val suffix = when {
                            idx == rec.correctIndex -> "  ✓"
                            idx == rec.selectedIndex -> "  ✕"
                            else -> ""
                        }
                        Text(
                            text = "${Strings.optionMarker(idx, language)}. $opt$suffix",
                            style = MaterialTheme.typography.bodySmall,
                            color = tagColor,
                            fontWeight = if (idx == rec.correctIndex || idx == rec.selectedIndex) FontWeight.SemiBold else FontWeight.Normal
                        )
                    }
                    if (rec.explanation.isNotBlank()) {
                        Text(
                            text = rec.explanation,
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.soft
                        )
                    }
                }
            }
        }
    }
}
