package com.example.ui.screens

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.engine.ExamScorer
import com.example.model.AppLanguage
import com.example.model.Difficulty
import com.example.model.ExamConfig
import com.example.model.ExamSource
import com.example.model.QuestionItem
import com.example.ui.i18n.Strings
import com.example.ui.theme.LocalAppPalette
import com.example.ui.theme.MonoNumericStyle
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun ExamSetupScreen(
    questions: List<QuestionItem>,
    language: AppLanguage,
    defaultPenalty: Double,
    initialSource: ExamSource,
    onBack: () -> Unit,
    onStartExam: (ExamConfig) -> Unit
) {
    BackHandler(onBack = onBack)
    val palette = LocalAppPalette.current

    var title by remember { mutableStateOf(Strings.t(language, "কাস্টম মক পরীক্ষা", "Custom Mock Exam")) }
    var source by remember { mutableStateOf(initialSource) }
    var selectedSubjects by remember { mutableStateOf<Set<String>>(emptySet()) }
    var selectedTopics by remember { mutableStateOf<Set<String>>(emptySet()) }
    var difficultyFilter by remember { mutableStateOf<Difficulty?>(null) }

    val availablePool = remember(questions, source, selectedSubjects, selectedTopics, difficultyFilter) {
        val base = if (source == ExamSource.BOOKMARKS) questions.filter { it.isBookmarked } else questions
        base.filter { q ->
            (selectedSubjects.isEmpty() || q.subject in selectedSubjects) &&
                (selectedTopics.isEmpty() || q.topic in selectedTopics) &&
                (difficultyFilter == null || q.difficulty == difficultyFilter)
        }
    }

    val allSubjects = remember(questions) { questions.map { it.subject }.distinct().sorted() }
    val allTopics = remember(questions, selectedSubjects) {
        questions
            .filter { selectedSubjects.isEmpty() || it.subject in selectedSubjects }
            .map { it.topic }
            .filter { it.isNotBlank() }
            .distinct()
            .sorted()
    }

    val maxAvail = availablePool.size.coerceAtLeast(1)
    var questionCount by remember(maxAvail) { mutableIntStateOf(minOf(10, maxAvail)) }
    var durationMinutes by remember { mutableIntStateOf(15) }
    var preferredTotalMarks by remember { mutableStateOf<Double?>(null) }
    var correctMark by remember { mutableDoubleStateOf(1.0) }
    var wrongPenalty by remember { mutableDoubleStateOf(defaultPenalty) }
    var unansweredMark by remember { mutableDoubleStateOf(0.0) }
    var shuffle by remember { mutableStateOf(true) }

    val effectiveCount = questionCount.coerceIn(1, maxAvail)
    val effectiveCorrectMark = ExamScorer.calculateEffectiveCorrectMark(preferredTotalMarks, effectiveCount, correctMark)
    val exactMaxScore = ExamScorer.round2(effectiveCorrectMark * effectiveCount)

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
                IconButton(onClick = onBack, modifier = Modifier.testTag("setup_back_button")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = palette.text)
                }
                Column {
                    Text(
                        text = Strings.t(language, "মক এক্সাম সেটআপ", "Custom Mock Exam Setup"),
                        style = MaterialTheme.typography.headlineSmall,
                        color = palette.text
                    )
                    Text(
                        text = "${availablePool.size} ${Strings.t(language, "টি প্রশ্ন পাওয়া গেছে", "questions match filters")}",
                        style = MonoNumericStyle.copy(fontSize = 12.sp),
                        color = palette.primary
                    )
                }
            }
        }

        // Title
        item {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text(Strings.t(language, "পরীক্ষার শিরোনাম", "Exam Title")) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("setup_title_input")
            )
        }

        // Source Toggle (Full Bank vs Bookmarks)
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                listOf(
                    ExamSource.FULL_BANK to Strings.t(language, "সম্পূর্ণ ব্যাংক", "Full Bank"),
                    ExamSource.BOOKMARKS to Strings.t(language, "শুধু বুকমার্ক", "Bookmarks Only")
                ).forEach { (src, label) ->
                    val active = source == src
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (active) palette.primary else palette.elevated,
                        border = BorderStroke(1.dp, if (active) palette.primary else palette.border),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { source = src }
                            .testTag("setup_source_${src.key}")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = label,
                                color = if (active) palette.onAccent else palette.text,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }
        }

        // Subject multi-select
        item {
            Text(Strings.t(language, "বিষয় নির্বাচন (মাল্টি-সিলেক্ট)", "Subjects (Multi-Select)"), style = MaterialTheme.typography.titleSmall, color = palette.text)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(allSubjects) { subj ->
                    val selected = subj in selectedSubjects
                    FilterChip(
                        selected = selected,
                        onClick = {
                            selectedSubjects = if (selected) selectedSubjects - subj else selectedSubjects + subj
                            selectedTopics = emptySet()
                        },
                        label = { Text(subj) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = palette.primary.copy(alpha = 0.2f),
                            selectedLabelColor = palette.primary
                        )
                    )
                }
            }
        }

        // Topic auto-populated chips
        if (allTopics.isNotEmpty()) {
            item {
                Text(Strings.t(language, "টপিক ফিল্টার", "Topics"), style = MaterialTheme.typography.titleSmall, color = palette.text)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(allTopics) { topic ->
                        val selected = topic in selectedTopics
                        FilterChip(
                            selected = selected,
                            onClick = {
                                selectedTopics = if (selected) selectedTopics - topic else selectedTopics + topic
                            },
                            label = { Text(topic) }
                        )
                    }
                }
            }
        }

        // Difficulty Filter
        item {
            Text(Strings.t(language, "কঠিনতার স্তর", "Difficulty"), style = MaterialTheme.typography.titleSmall, color = palette.text)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = difficultyFilter == null,
                        onClick = { difficultyFilter = null },
                        label = { Text(Strings.all(language)) }
                    )
                }
                items(Difficulty.entries) { diff ->
                    FilterChip(
                        selected = difficultyFilter == diff,
                        onClick = { difficultyFilter = if (difficultyFilter == diff) null else diff },
                        label = { Text(if (language == AppLanguage.BN) diff.labelBn else diff.labelEn) }
                    )
                }
            }
        }

        // Question Count Slider + Presets
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = palette.surface,
                border = BorderStroke(1.dp, palette.border),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(Strings.t(language, "প্রশ্ন সংখ্যা", "Question Count"), style = MaterialTheme.typography.titleSmall, color = palette.text)
                        Text("$effectiveCount / ${availablePool.size}", style = MonoNumericStyle.copy(fontWeight = FontWeight.Bold), color = palette.primary)
                    }
                    Slider(
                        value = effectiveCount.toFloat(),
                        onValueChange = { questionCount = it.roundToInt().coerceIn(1, maxAvail) },
                        valueRange = 1f..maxAvail.toFloat().coerceAtLeast(1f),
                        colors = SliderDefaults.colors(thumbColor = palette.primary, activeTrackColor = palette.primary)
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(listOf(5, 10, 20, 30, 50)) { preset ->
                            FilterChip(
                                selected = effectiveCount == preset.coerceAtMost(maxAvail),
                                onClick = { questionCount = preset.coerceAtMost(maxAvail) },
                                label = { Text("$preset", style = MonoNumericStyle) }
                            )
                        }
                        item {
                            FilterChip(
                                selected = effectiveCount == availablePool.size && availablePool.isNotEmpty(),
                                onClick = { questionCount = maxAvail },
                                label = { Text(Strings.all(language)) }
                            )
                        }
                    }
                }
            }
        }

        // Duration Slider + Presets (5m - 60m)
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = palette.surface,
                border = BorderStroke(1.dp, palette.border),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(Strings.t(language, "সময়সীমা (মিনিট)", "Duration (Minutes)"), style = MaterialTheme.typography.titleSmall, color = palette.text)
                        Text("${durationMinutes}m", style = MonoNumericStyle.copy(fontWeight = FontWeight.Bold), color = palette.primary)
                    }
                    Slider(
                        value = durationMinutes.toFloat(),
                        onValueChange = { durationMinutes = it.roundToInt() },
                        valueRange = 5f..60f,
                        colors = SliderDefaults.colors(thumbColor = palette.primary, activeTrackColor = palette.primary)
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(listOf(5, 10, 15, 20, 30, 45, 60)) { mins ->
                            FilterChip(
                                selected = durationMinutes == mins,
                                onClick = { durationMinutes = mins },
                                label = { Text("${mins}m", style = MonoNumericStyle) }
                            )
                        }
                    }
                }
            }
        }

        // Preferred Total Marks Scaling + Manual Steppers
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = palette.surface,
                border = BorderStroke(1.dp, palette.border),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(Strings.t(language, "মোট নম্বর স্কেলিং", "Preferred Total Marks"), style = MaterialTheme.typography.titleSmall, color = palette.text)
                        Text(
                            text = "Max: ${Strings.formatNum(exactMaxScore)}",
                            style = MonoNumericStyle.copy(fontWeight = FontWeight.Bold),
                            color = palette.success
                        )
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        val presets: List<Pair<Double?, String>> = listOf(
                            null to "Auto",
                            20.0 to "20",
                            30.0 to "30",
                            50.0 to "50",
                            100.0 to "100"
                        )
                        items(presets) { (valOpt, lbl) ->
                            FilterChip(
                                selected = preferredTotalMarks == valOpt,
                                onClick = { preferredTotalMarks = valOpt },
                                label = { Text(lbl, style = MonoNumericStyle) }
                            )
                        }
                    }

                    Text(
                        text = "${Strings.t(language, "প্রতি সঠিক উত্তর", "Per correct")}: +${String.format(Locale.US, "%.2f", effectiveCorrectMark)}",
                        style = MonoNumericStyle.copy(fontSize = 12.sp),
                        color = palette.textMuted
                    )

                    MarkingStepper(
                        label = Strings.t(language, "সঠিক উত্তর মার্ক (Auto বন্ধে)", "Correct Mark (Manual)"),
                        value = correctMark,
                        step = 0.5,
                        min = 0.5,
                        max = 10.0,
                        onChange = {
                            preferredTotalMarks = null
                            correctMark = it
                        }
                    )
                    MarkingStepper(
                        label = Strings.t(language, "ভুল উত্তরে কর্তন (−)", "Wrong Penalty (−)"),
                        value = wrongPenalty,
                        step = 0.25,
                        min = 0.0,
                        max = 2.0,
                        onChange = { wrongPenalty = it }
                    )
                    MarkingStepper(
                        label = Strings.t(language, "অনুত্তরিত মার্ক", "Unanswered Mark"),
                        value = unansweredMark,
                        step = 0.25,
                        min = -1.0,
                        max = 1.0,
                        onChange = { unansweredMark = it }
                    )
                }
            }
        }

        // Random Shuffle toggle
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
                    Text(
                        text = Strings.t(language, "প্রশ্নগুলো এলোমেলো করুন (Shuffle)", "Randomize question order (Shuffle)"),
                        style = MaterialTheme.typography.titleSmall,
                        color = palette.text,
                        modifier = Modifier.weight(1f)
                    )
                    Switch(checked = shuffle, onCheckedChange = { shuffle = it })
                }
            }
        }

        // Start Button
        item {
            Button(
                onClick = {
                    onStartExam(
                        ExamConfig(
                            title = title.trim(),
                            source = source,
                            selectedSubjects = selectedSubjects,
                            selectedTopics = selectedTopics,
                            difficultyFilter = difficultyFilter,
                            questionCount = effectiveCount,
                            durationMinutes = durationMinutes,
                            preferredTotalMarks = preferredTotalMarks,
                            correctMark = correctMark,
                            wrongPenalty = wrongPenalty,
                            unansweredMark = unansweredMark,
                            shuffleQuestions = shuffle
                        )
                    )
                },
                enabled = availablePool.isNotEmpty(),
                colors = ButtonDefaults.buttonColors(containerColor = palette.primary, contentColor = palette.onAccent),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("setup_start_exam_button")
            ) {
                Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(
                    text = Strings.t(
                        language,
                        "পরীক্ষা শুরু করুন ($effectiveCount প্রশ্ন · ${durationMinutes}m)",
                        "Start Exam ($effectiveCount Q · ${durationMinutes}m)"
                    ),
                    style = MaterialTheme.typography.titleSmall
                )
            }
        }
    }
}

@Composable
private fun MarkingStepper(
    label: String,
    value: Double,
    step: Double,
    min: Double,
    max: Double,
    onChange: (Double) -> Unit
) {
    val palette = LocalAppPalette.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = palette.text,
            modifier = Modifier.weight(1f)
        )
        IconButton(
            onClick = { onChange((value - step).coerceAtLeast(min)) }
        ) {
            Icon(Icons.Rounded.Remove, contentDescription = "Decrease", tint = palette.text)
        }
        Text(
            text = String.format(Locale.US, "%.2f", value),
            style = MonoNumericStyle.copy(fontSize = 14.sp, fontWeight = FontWeight.Bold),
            color = palette.primary
        )
        IconButton(
            onClick = { onChange((value + step).coerceAtMost(max)) }
        ) {
            Icon(Icons.Rounded.Add, contentDescription = "Increase", tint = palette.text)
        }
    }
}
