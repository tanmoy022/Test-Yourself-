package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.OpenInBrowser
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AdmissionSeedData
import com.example.model.AdmissionUnit
import com.example.model.AppLanguage
import com.example.model.ExamConfig
import com.example.model.ExamSource
import com.example.model.QuestionItem
import com.example.model.University
import com.example.model.VerificationLabel
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatMiniPill
import com.example.ui.i18n.Strings
import com.example.ui.theme.LocalAppPalette
import com.example.ui.theme.MonoNumericStyle

@Composable
fun ExamHubScreen(
    language: AppLanguage,
    defaultPenalty: Double,
    onOpenUnit: (AdmissionUnit) -> Unit,
    onOpenCustomSetup: () -> Unit,
    onStartQuickExam: (ExamConfig) -> Unit
) {
    val palette = LocalAppPalette.current
    val context = LocalContext.current

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.canvas),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Custom Mock Exam Hero CTA
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = palette.elevated,
                border = BorderStroke(1.dp, palette.primary.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Tune, contentDescription = null, tint = palette.primary)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = Strings.t(language, "কাস্টম মক পরীক্ষা তৈরি করুন", "Build a Custom Mock Exam"),
                            style = MaterialTheme.typography.titleLarge,
                            color = palette.text
                        )
                    }
                    Text(
                        text = Strings.t(
                            language,
                            "বিষয়, টপিক, কঠিনতা, সময়সীমা, টোটাল মার্ক স্কেলিং ও নেগেটিভ মার্কিং (−$defaultPenalty) নিজের মতো সেট করুন।",
                            "Customize source, subjects, topics, difficulty, timer, total mark scaling & negative marking (−$defaultPenalty)."
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textMuted
                    )
                    Button(
                        onClick = onOpenCustomSetup,
                        colors = ButtonDefaults.buttonColors(containerColor = palette.primary, contentColor = palette.onAccent),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("exam_hub_custom_setup_button")
                    ) {
                        Icon(Icons.Rounded.Quiz, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(Strings.t(language, "মক এক্সাম সেটআপ খুলুন", "Open Custom Exam Setup"))
                    }
                }
            }
        }

        // University of Chittagong (CU)
        item {
            UniversityHubCard(
                university = University.CU,
                units = listOf(AdmissionUnit.CU_B, AdmissionUnit.CU_C),
                language = language,
                onOpenPortal = { url ->
                    runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
                },
                onSelectUnit = onOpenUnit
            )
        }

        // GST Cluster Admission
        item {
            UniversityHubCard(
                university = University.GST,
                units = listOf(AdmissionUnit.GST_A, AdmissionUnit.GST_B, AdmissionUnit.GST_C),
                language = language,
                onOpenPortal = { url ->
                    runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
                },
                onSelectUnit = onOpenUnit
            )
        }

        // Quick 10-question mixed admission drill
        item {
            OutlinedButton(
                onClick = {
                    onStartQuickExam(
                        ExamConfig(
                            title = Strings.t(language, "দ্রুত মিশ্র অনুশীলন (১০)", "Quick Mixed Drill (10)"),
                            source = ExamSource.ADMISSION_PACK,
                            questionCount = 10,
                            durationMinutes = 10,
                            wrongPenalty = defaultPenalty,
                            shuffleQuestions = true
                        )
                    )
                },
                border = BorderStroke(1.dp, palette.border),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("exam_hub_quick_drill")
            ) {
                Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = palette.primary)
                Spacer(Modifier.width(6.dp))
                Text(Strings.t(language, "দ্রুত ১০ প্রশ্নের মিশ্র মক শুরু", "Start Quick 10-Q Mixed Mock"), color = palette.text)
            }
        }
    }
}

@Composable
private fun UniversityHubCard(
    university: University,
    units: List<AdmissionUnit>,
    language: AppLanguage,
    onOpenPortal: (String) -> Unit,
    onSelectUnit: (AdmissionUnit) -> Unit
) {
    val palette = LocalAppPalette.current
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = palette.surface,
        border = BorderStroke(1.dp, palette.border),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (language == AppLanguage.BN) university.nameBn else university.nameEn,
                        style = MaterialTheme.typography.titleLarge,
                        color = palette.text
                    )
                    Text(
                        text = university.portalUrl.removePrefix("https://"),
                        style = MonoNumericStyle.copy(fontSize = 11.sp),
                        color = palette.primary
                    )
                }
                IconButton(
                    onClick = { onOpenPortal(university.portalUrl) },
                    modifier = Modifier.testTag("portal_link_${university.code}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.OpenInBrowser,
                        contentDescription = Strings.t(language, "অফিসিয়াল পোর্টাল খুলুন", "Open Official Portal"),
                        tint = palette.primary
                    )
                }
            }

            units.forEach { unit ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = palette.elevated,
                    border = BorderStroke(1.dp, palette.border),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onSelectUnit(unit) }
                        .testTag("hub_unit_card_${unit.code}")
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${if (language == AppLanguage.BN) unit.titleBn else unit.titleEn} · ${if (language == AppLanguage.BN) unit.streamBn else unit.streamEn}",
                                style = MaterialTheme.typography.titleSmall,
                                color = palette.text
                            )
                            Text(
                                text = "${unit.mcqCount} MCQ · ${unit.durationMinutes}m · Pass ${Strings.formatNum(unit.passMark)} · −${unit.negativePenalty}",
                                style = MonoNumericStyle.copy(fontSize = 11.sp),
                                color = palette.textMuted
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            tint = palette.primary
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun UniversityUnitDetailScreen(
    unit: AdmissionUnit,
    language: AppLanguage,
    onBack: () -> Unit,
    onSaveQuestionsToBank: (List<QuestionItem>, String) -> Unit,
    onStartExam: (ExamConfig, List<QuestionItem>) -> Unit
) {
    BackHandler(onBack = onBack)
    val palette = LocalAppPalette.current
    val context = LocalContext.current

    val unitQuestions = remember(unit) { AdmissionSeedData.questionsForUnit(unit) }
    val presets = remember(unit) { AdmissionSeedData.mockPresetsFor(unit) }
    val years = remember(unitQuestions) { listOf("ALL") + unitQuestions.map { it.examYear }.filter { it.isNotBlank() }.distinct().sortedDescending() }
    val subjects = remember(unitQuestions) { listOf("ALL") + unitQuestions.map { it.subject }.distinct().sorted() }

    var selectedYear by remember { mutableStateOf("ALL") }
    var selectedSubject by remember { mutableStateOf("ALL") }

    val filtered = remember(unitQuestions, selectedYear, selectedSubject) {
        unitQuestions.filter { q ->
            (selectedYear == "ALL" || q.examYear == selectedYear) &&
                (selectedSubject == "ALL" || q.subject == selectedSubject)
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.canvas),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header + Back
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("unit_detail_back")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = palette.text)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (language == AppLanguage.BN) unit.titleBn else unit.titleEn,
                        style = MaterialTheme.typography.headlineSmall,
                        color = palette.text
                    )
                    Text(
                        text = "${if (language == AppLanguage.BN) unit.streamBn else unit.streamEn} · ${unit.sessionLabel}",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textMuted
                    )
                }
                IconButton(
                    onClick = {
                        runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(unit.university.portalUrl))) }
                    },
                    modifier = Modifier.testTag("unit_portal_button")
                ) {
                    Icon(Icons.Rounded.OpenInBrowser, contentDescription = "Official Portal", tint = palette.primary)
                }
            }
        }

        // Official Session Rules Dashboard
        item {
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
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatMiniPill(Strings.t(language, "মোট নম্বর", "Marks"), Strings.formatNum(unit.totalMarks), palette.primary, Modifier.weight(1f))
                        StatMiniPill(Strings.t(language, "সময়", "Time"), "${unit.durationMinutes}m", palette.soft, Modifier.weight(1f))
                        StatMiniPill(Strings.t(language, "পাস", "Pass"), Strings.formatNum(unit.passMark), palette.success, Modifier.weight(1f))
                        StatMiniPill(Strings.t(language, "ভুল", "Penalty"), "−${unit.negativePenalty}", palette.danger, Modifier.weight(1f))
                    }
                    Text(
                        text = Strings.t(language, "বিভাগীয় বণ্টন:", "Section Breakdown:"),
                        style = MaterialTheme.typography.labelLarge,
                        color = palette.text
                    )
                    (if (language == AppLanguage.BN) unit.sectionsBn else unit.sectionsEn).forEach { line ->
                        Text(
                            text = "• $line",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.textMuted
                        )
                    }
                    Text(
                        text = if (language == AppLanguage.BN) unit.ruleNoteBn else unit.ruleNoteEn,
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.warning
                    )
                }
            }
        }

        // Save unit pack to Bank
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = { onSaveQuestionsToBank(unitQuestions, unit.titleEn) },
                    colors = ButtonDefaults.buttonColors(containerColor = palette.primary, contentColor = palette.onAccent),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("unit_save_to_bank_button")
                ) {
                    Icon(Icons.Rounded.BookmarkAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(Strings.t(language, "ব্যাংকে সেভ (${unitQuestions.size})", "Save Pack (${unitQuestions.size})"))
                }
                OutlinedButton(
                    onClick = {
                        onStartExam(
                            ExamConfig(
                                title = "${unit.titleEn} Practice",
                                source = ExamSource.ADMISSION_PACK,
                                questionCount = unitQuestions.size,
                                durationMinutes = 30,
                                wrongPenalty = 0.0,
                                universityUnit = unit.code,
                                isPracticeMode = true
                            ),
                            unitQuestions
                        )
                    },
                    border = BorderStroke(1.dp, palette.border),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("unit_practice_mode_button")
                ) {
                    Text(Strings.t(language, "প্র্যাকটিস", "Practice"), color = palette.text)
                }
            }
        }

        // Ready-made Mock Test Presets
        item {
            SectionHeader(
                title = Strings.t(language, "রেডিমেড মক টেস্ট", "Ready-Made Mock Tests"),
                subtitle = Strings.t(language, "সেশন, বিষয় ও প্যাটার্ন ভিত্তিক সেট", "Full-length, session, subject, topic & model sets")
            )
            Spacer(Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(presets, key = { it.id }) { preset ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = palette.elevated,
                        border = BorderStroke(1.dp, palette.border),
                        modifier = Modifier
                            .width(210.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .clickable {
                                val pool = if (preset.subjectFilter != null) {
                                    unitQuestions.filter { it.subject.equals(preset.subjectFilter, ignoreCase = true) }.ifEmpty { unitQuestions }
                                } else unitQuestions
                                onStartExam(
                                    ExamConfig(
                                        title = if (language == AppLanguage.BN) preset.titleBn else preset.titleEn,
                                        source = ExamSource.ADMISSION_PACK,
                                        questionCount = preset.questionCount.coerceAtMost(pool.size),
                                        durationMinutes = preset.durationMinutes,
                                        wrongPenalty = unit.negativePenalty,
                                        universityUnit = unit.code,
                                        isPracticeMode = preset.typeTag == "MIXED"
                                    ),
                                    pool
                                )
                            }
                            .testTag("preset_card_${preset.id}")
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = preset.typeTag,
                                style = MonoNumericStyle.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                                color = palette.primary
                            )
                            Text(
                                text = if (language == AppLanguage.BN) preset.titleBn else preset.titleEn,
                                style = MaterialTheme.typography.titleSmall,
                                color = palette.text,
                                maxLines = 2
                            )
                            Text(
                                text = if (language == AppLanguage.BN) preset.subtitleBn else preset.subtitleEn,
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.textMuted,
                                maxLines = 2
                            )
                        }
                    }
                }
            }
        }

        // Year & Subject filters
        item {
            SectionHeader(
                title = Strings.t(language, "প্রশ্ন তালিকা (${filtered.size})", "Question Items (${filtered.size})"),
                subtitle = Strings.t(language, "প্রতিটি প্রশ্নে VERIFIED_PAST / PATTERN_MODEL চিহ্নিত", "Transparently labeled VERIFIED_PAST or PATTERN_MODEL")
            )
            Spacer(Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(years) { yr ->
                    FilterChip(
                        selected = selectedYear == yr,
                        onClick = { selectedYear = yr },
                        label = { Text(if (yr == "ALL") Strings.all(language) else yr) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = palette.primary.copy(alpha = 0.2f),
                            selectedLabelColor = palette.primary
                        )
                    )
                }
            }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(subjects) { subj ->
                    FilterChip(
                        selected = selectedSubject == subj,
                        onClick = { selectedSubject = subj },
                        label = { Text(if (subj == "ALL") Strings.all(language) else subj) }
                    )
                }
            }
        }

        items(filtered, key = { it.id }) { q ->
            val labelColor = if (q.verificationLabel == VerificationLabel.VERIFIED_PAST) palette.success else palette.soft
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = palette.surface,
                border = BorderStroke(1.dp, palette.border),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Verified, contentDescription = null, tint = labelColor, modifier = Modifier.size(14.dp))
                        Text(
                            text = "${q.verificationLabel.key} · ${q.examYear}",
                            style = MonoNumericStyle.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                            color = labelColor
                        )
                        Text(
                            text = "· ${q.subject}",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.textMuted
                        )
                    }
                    Text(q.question, style = MaterialTheme.typography.titleSmall, color = palette.text)
                    Text(
                        text = "${Strings.t(language, "উত্তর", "Answer")}: ${q.options.getOrElse(q.correctIndex) { "" }}",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.success
                    )
                    if (q.verificationNote.isNotBlank()) {
                        Text(
                            text = q.verificationNote,
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.textMuted
                        )
                    }
                }
            }
        }
    }
}
