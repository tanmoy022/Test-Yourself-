package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppLanguage
import com.example.model.Difficulty
import com.example.model.QuestionItem
import com.example.model.VerificationLabel
import com.example.ui.i18n.Strings
import com.example.ui.theme.LocalAppPalette
import com.example.ui.theme.MonoNumericStyle
import kotlinx.coroutines.launch

@Composable
fun BankScreen(
    questions: List<QuestionItem>,
    language: AppLanguage,
    initialBookmarksOnly: Boolean,
    onSaveQuestion: (QuestionItem) -> Unit,
    onToggleBookmark: (String, Boolean) -> Unit,
    onDeleteQuestion: (String) -> Unit,
    onExportBackup: suspend () -> String,
    onImportBackup: (String) -> Unit
) {
    val palette = LocalAppPalette.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var bookmarksOnly by remember(initialBookmarksOnly) { mutableStateOf(initialBookmarksOnly) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedSubject by remember { mutableStateOf("ALL") }
    var selectedDifficulty by remember { mutableStateOf<Difficulty?>(null) }
    var editingQuestion by remember { mutableStateOf<QuestionItem?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }

    val subjects = remember(questions) {
        listOf("ALL") + questions.map { it.subject }.distinct().sorted()
    }

    val filtered = remember(questions, bookmarksOnly, searchQuery, selectedSubject, selectedDifficulty) {
        questions.filter { q ->
            val bmOk = !bookmarksOnly || q.isBookmarked
            val subjOk = selectedSubject == "ALL" || q.subject == selectedSubject
            val diffOk = selectedDifficulty == null || q.difficulty == selectedDifficulty
            val searchOk = searchQuery.isBlank() ||
                q.question.contains(searchQuery, ignoreCase = true) ||
                q.topic.contains(searchQuery, ignoreCase = true) ||
                q.subject.contains(searchQuery, ignoreCase = true)
            bmOk && subjOk && diffOk && searchOk
        }
    }

    // SAF JSON Backup Export / Import (zero storage permissions!)
    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val res = runCatching {
                    val json = onExportBackup()
                    val out = context.contentResolver.openOutputStream(uri)
                        ?: error("Unable to open destination file")
                    out.use { it.write(json.toByteArray(Charsets.UTF_8)) }
                }
                val msg = if (res.isSuccess) {
                    Strings.t(language, "JSON ব্যাকআপ সংরক্ষিত হয়েছে", "JSON backup exported successfully")
                } else {
                    Strings.t(language, "ব্যাকআপ সংরক্ষণে ত্রুটি: ${res.exceptionOrNull()?.message}", "Export failed: ${res.exceptionOrNull()?.message}")
                }
                android.widget.Toast.makeText(context, msg, android.widget.Toast.LENGTH_SHORT).show()
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val res = runCatching {
                    context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                        ?: error("Unable to read selected file")
                }
                val content = res.getOrNull()
                if (!content.isNullOrBlank()) {
                    onImportBackup(content)
                } else {
                    val msg = Strings.t(language, "ফাইলটি খালি বা পড়া যায়নি", "Selected file is empty or unreadable")
                    android.widget.Toast.makeText(context, msg, android.widget.Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.canvas),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Bank vs Bookmarks Toggle + Add Button
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (!bookmarksOnly) palette.primary else palette.elevated,
                    border = BorderStroke(1.dp, if (!bookmarksOnly) palette.primary else palette.border),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { bookmarksOnly = false }
                        .testTag("bank_tab_all")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "${Strings.t(language, "সব প্রশ্ন", "All Bank")} (${questions.size})",
                            color = if (!bookmarksOnly) palette.onAccent else palette.text,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (bookmarksOnly) palette.primary else palette.elevated,
                    border = BorderStroke(1.dp, if (bookmarksOnly) palette.primary else palette.border),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { bookmarksOnly = true }
                        .testTag("bank_tab_bookmarks")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "${Strings.bookmarks(language)} (${questions.count { it.isBookmarked }})",
                            color = if (bookmarksOnly) palette.onAccent else palette.text,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = palette.primary,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { showAddDialog = true }
                        .testTag("bank_add_question_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.Add, contentDescription = Strings.t(language, "প্রশ্ন যোগ", "Add Question"), tint = palette.onAccent)
                    }
                }
            }
        }

        // JSON Backup Export / Import row
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = { exportLauncher.launch("test_yourself_backup.json") },
                    border = BorderStroke(1.dp, palette.border),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("bank_export_backup_button")
                ) {
                    Icon(Icons.Rounded.Upload, contentDescription = null, tint = palette.primary, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(Strings.t(language, "JSON ব্যাকআপ", "Export JSON"), color = palette.text)
                }
                OutlinedButton(
                    onClick = { importLauncher.launch(arrayOf("application/json", "text/*")) },
                    border = BorderStroke(1.dp, palette.border),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("bank_import_backup_button")
                ) {
                    Icon(Icons.Rounded.Download, contentDescription = null, tint = palette.soft, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(Strings.t(language, "ইমপোর্ট JSON", "Import JSON"), color = palette.text)
                }
            }
        }

        // Search Box
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = palette.textMuted) },
                placeholder = { Text(Strings.search(language)) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("bank_search_input")
            )
        }

        // Subject filter chips
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(subjects) { subj ->
                    FilterChip(
                        selected = selectedSubject == subj,
                        onClick = { selectedSubject = subj },
                        label = { Text(if (subj == "ALL") Strings.all(language) else subj) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = palette.primary.copy(alpha = 0.2f),
                            selectedLabelColor = palette.primary
                        )
                    )
                }
            }
        }

        // Difficulty chips
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = selectedDifficulty == null,
                        onClick = { selectedDifficulty = null },
                        label = { Text(Strings.t(language, "সব স্তর", "Any Level")) }
                    )
                }
                items(Difficulty.entries) { diff ->
                    FilterChip(
                        selected = selectedDifficulty == diff,
                        onClick = { selectedDifficulty = if (selectedDifficulty == diff) null else diff },
                        label = { Text(if (language == AppLanguage.BN) diff.labelBn else diff.labelEn) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = palette.soft.copy(alpha = 0.2f),
                            selectedLabelColor = palette.soft
                        )
                    )
                }
            }
        }

        // Question list
        if (filtered.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = palette.surface,
                    border = BorderStroke(1.dp, palette.border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = Strings.t(language, "কোনো প্রশ্ন পাওয়া যায়নি", "No matching questions"),
                            style = MaterialTheme.typography.titleSmall,
                            color = palette.text
                        )
                        Text(
                            text = Strings.t(language, "ফিল্টার পরিবর্তন করুন বা নতুন প্রশ্ন যোগ করুন।", "Try adjusting filters or add a new question."),
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.textMuted
                        )
                    }
                }
            }
        } else {
            items(filtered, key = { it.id }) { q ->
                BankQuestionCard(
                    item = q,
                    language = language,
                    onToggleBookmark = { onToggleBookmark(q.id, q.isBookmarked) },
                    onEdit = { editingQuestion = q },
                    onDelete = { onDeleteQuestion(q.id) }
                )
            }
        }
    }

    if (showAddDialog) {
        QuestionEditorDialog(
            initial = null,
            language = language,
            onDismiss = { showAddDialog = false },
            onSave = { item ->
                onSaveQuestion(item)
                showAddDialog = false
            }
        )
    }

    editingQuestion?.let { item ->
        QuestionEditorDialog(
            initial = item,
            language = language,
            onDismiss = { editingQuestion = null },
            onSave = { updated ->
                onSaveQuestion(updated)
                editingQuestion = null
            }
        )
    }
}

@Composable
private fun BankQuestionCard(
    item: QuestionItem,
    language: AppLanguage,
    onToggleBookmark: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val palette = LocalAppPalette.current
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = palette.surface,
        border = BorderStroke(1.dp, palette.border),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("bank_question_card_${item.id}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = palette.primary.copy(alpha = 0.14f)
                ) {
                    Text(
                        text = item.subject,
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.primary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                val labelColor = when (item.verificationLabel) {
                    VerificationLabel.VERIFIED_PAST -> palette.success
                    VerificationLabel.PATTERN_MODEL -> palette.soft
                    VerificationLabel.USER_CREATED -> palette.textMuted
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = labelColor.copy(alpha = 0.14f)
                ) {
                    Text(
                        text = item.verificationLabel.key,
                        style = MonoNumericStyle.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
                        color = labelColor,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                    )
                }
                Spacer(Modifier.weight(1f))
                IconButton(onClick = onToggleBookmark, modifier = Modifier.testTag("bank_bm_${item.id}")) {
                    Icon(
                        imageVector = if (item.isBookmarked) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = Strings.bookmarks(language),
                        tint = if (item.isBookmarked) palette.warning else palette.textMuted
                    )
                }
            }

            Text(
                text = item.question,
                style = MaterialTheme.typography.titleSmall,
                color = palette.text
            )

            item.options.forEachIndexed { idx, opt ->
                val isCorrect = idx == item.correctIndex
                Text(
                    text = "${Strings.optionMarker(idx, language)}. $opt${if (isCorrect) "  ✓" else ""}",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (isCorrect) palette.success else palette.textMuted,
                    fontWeight = if (isCorrect) FontWeight.SemiBold else FontWeight.Normal
                )
            }

            if (item.explanation.isNotBlank()) {
                Text(
                    text = item.explanation,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.soft
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                IconButton(onClick = onEdit, modifier = Modifier.testTag("bank_edit_${item.id}")) {
                    Icon(Icons.Rounded.Edit, contentDescription = Strings.edit(language), tint = palette.text)
                }
                IconButton(onClick = onDelete, modifier = Modifier.testTag("bank_delete_${item.id}")) {
                    Icon(Icons.Rounded.Delete, contentDescription = Strings.delete(language), tint = palette.danger)
                }
            }
        }
    }
}

@Composable
private fun QuestionEditorDialog(
    initial: QuestionItem?,
    language: AppLanguage,
    onDismiss: () -> Unit,
    onSave: (QuestionItem) -> Unit
) {
    val palette = LocalAppPalette.current
    var question by remember { mutableStateOf(initial?.question.orEmpty()) }
    var subject by remember { mutableStateOf(initial?.subject ?: "General Knowledge") }
    var topic by remember { mutableStateOf(initial?.topic ?: "General") }
    var explanation by remember { mutableStateOf(initial?.explanation.orEmpty()) }
    var opt0 by remember { mutableStateOf(initial?.options?.getOrElse(0) { "" }.orEmpty()) }
    var opt1 by remember { mutableStateOf(initial?.options?.getOrElse(1) { "" }.orEmpty()) }
    var opt2 by remember { mutableStateOf(initial?.options?.getOrElse(2) { "" }.orEmpty()) }
    var opt3 by remember { mutableStateOf(initial?.options?.getOrElse(3) { "" }.orEmpty()) }
    var correctIdx by remember { mutableIntStateOf(initial?.correctIndex ?: 0) }
    var difficulty by remember { mutableStateOf(initial?.difficulty ?: Difficulty.MEDIUM) }

    val canSave = question.isNotBlank() && opt0.isNotBlank() && opt1.isNotBlank() && opt2.isNotBlank() && opt3.isNotBlank()

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.surface,
        title = {
            Text(
                if (initial == null) Strings.t(language, "নতুন প্রশ্ন যোগ করুন", "Add New Question")
                else Strings.t(language, "প্রশ্ন সম্পাদনা করুন", "Edit Question"),
                color = palette.text
            )
        },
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
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = subject,
                        onValueChange = { subject = it },
                        label = { Text(Strings.t(language, "বিষয়", "Subject")) },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = topic,
                        onValueChange = { topic = it },
                        label = { Text(Strings.t(language, "টপিক", "Topic")) },
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Difficulty.entries.forEach { d ->
                        FilterChip(
                            selected = difficulty == d,
                            onClick = { difficulty = d },
                            label = { Text(if (language == AppLanguage.BN) d.labelBn else d.labelEn) }
                        )
                    }
                }
                listOf(opt0 to { v: String -> opt0 = v }, opt1 to { v: String -> opt1 = v }, opt2 to { v: String -> opt2 = v }, opt3 to { v: String -> opt3 = v })
                    .forEachIndexed { idx, (value, onChange) ->
                        OutlinedTextField(
                            value = value,
                            onValueChange = onChange,
                            label = { Text("${Strings.optionMarker(idx, language)}${if (idx == correctIdx) " ✓" else ""}") },
                            trailingIcon = {
                                TextButton(onClick = { correctIdx = idx }) {
                                    Text(
                                        if (idx == correctIdx) "Key" else "Set",
                                        color = if (idx == correctIdx) palette.success else palette.textMuted
                                    )
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                OutlinedTextField(
                    value = explanation,
                    onValueChange = { explanation = it },
                    label = { Text(Strings.t(language, "ব্যাখ্যা (ঐচ্ছিক)", "Explanation (optional)")) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                enabled = canSave,
                onClick = {
                    val result = (initial ?: QuestionItem(question = "", options = emptyList(), correctIndex = 0)).copy(
                        question = question.trim(),
                        options = listOf(opt0.trim(), opt1.trim(), opt2.trim(), opt3.trim()),
                        correctIndex = correctIdx,
                        subject = subject.trim().ifBlank { "General Knowledge" },
                        topic = topic.trim().ifBlank { "General" },
                        difficulty = difficulty,
                        explanation = explanation.trim()
                    )
                    onSave(result)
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
