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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppLanguage
import com.example.model.ExamDraft
import com.example.ui.i18n.Strings
import com.example.ui.theme.LocalAppPalette
import com.example.ui.theme.MonoNumericStyle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LiveExamScreen(
    draft: ExamDraft,
    bookmarkedIds: Set<String>,
    language: AppLanguage,
    onSelectAnswer: (String, Int?) -> Unit,
    onToggleFlag: (String) -> Unit,
    onToggleBookmark: (String, Boolean) -> Unit,
    onJumpToQuestion: (Int) -> Unit,
    onSubmit: () -> Unit,
    onPauseExit: () -> Unit
) {
    val palette = LocalAppPalette.current
    var showGridSheet by remember { mutableStateOf(false) }
    var showExitDialog by remember { mutableStateOf(false) }
    var showSubmitDialog by remember { mutableStateOf(false) }

    BackHandler { showExitDialog = true }

    val question = draft.questions.getOrNull(draft.currentIndex) ?: return
    val selectedIdx = draft.answers[question.id]
    val isFlagged = question.id in draft.flaggedIds
    val isBookmarked = question.id in bookmarkedIds
    val progress = if (draft.questions.isNotEmpty()) (draft.currentIndex + 1).toFloat() / draft.questions.size.toFloat() else 0f
    val lowTime = !draft.isPracticeMode && draft.remainingSeconds <= 60L

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.canvas)
    ) {
        // Focused Distraction-Free Header
        Surface(
            color = palette.surface,
            tonalElevation = 0.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { showExitDialog = true },
                        modifier = Modifier.testTag("live_exam_exit_button")
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = "Pause & Exit", tint = palette.text)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = draft.title,
                            style = MaterialTheme.typography.titleSmall,
                            color = palette.text,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${draft.currentIndex + 1}/${draft.questions.size} · ${Strings.t(language, "উত্তর", "Answered")} ${draft.answers.size}",
                            style = MonoNumericStyle.copy(fontSize = 11.sp),
                            color = palette.textMuted
                        )
                    }
                    if (!draft.isPracticeMode) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (lowTime) palette.danger.copy(alpha = 0.16f) else palette.elevated,
                            border = BorderStroke(1.dp, if (lowTime) palette.danger else palette.border)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Timer,
                                    contentDescription = null,
                                    tint = if (lowTime) palette.danger else palette.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = Strings.formatDuration(draft.remainingSeconds),
                                    style = MonoNumericStyle.copy(fontSize = 14.sp, fontWeight = FontWeight.Bold),
                                    color = if (lowTime) palette.danger else palette.text
                                )
                            }
                        }
                    }
                    IconButton(
                        onClick = { showGridSheet = true },
                        modifier = Modifier.testTag("live_exam_grid_button")
                    ) {
                        Icon(Icons.Rounded.GridView, contentDescription = "Question Grid", tint = palette.text)
                    }
                }
                Spacer(Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { progress },
                    color = palette.primary,
                    trackColor = palette.elevated,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(RoundedCornerShape(3.dp))
                )
            }
        }

        // Question & Options (NO answer revealed during live exam!)
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = palette.primary.copy(alpha = 0.14f)
                ) {
                    Text(
                        text = question.subject,
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.primary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                Spacer(Modifier.weight(1f))
                IconButton(
                    onClick = { onToggleFlag(question.id) },
                    modifier = Modifier.testTag("live_exam_flag_button")
                ) {
                    Icon(
                        imageVector = if (isFlagged) Icons.Rounded.Flag else Icons.Outlined.Flag,
                        contentDescription = Strings.t(language, "রিভিউয়ের জন্য চিহ্নিত", "Flag for review"),
                        tint = if (isFlagged) palette.warning else palette.textMuted
                    )
                }
                IconButton(
                    onClick = { onToggleBookmark(question.id, isBookmarked) },
                    modifier = Modifier.testTag("live_exam_bookmark_button")
                ) {
                    Icon(
                        imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = Strings.bookmarks(language),
                        tint = if (isBookmarked) palette.warning else palette.textMuted
                    )
                }
            }

            Text(
                text = question.question,
                style = MaterialTheme.typography.headlineSmall,
                color = palette.text
            )

            Spacer(Modifier.height(4.dp))

            question.options.forEachIndexed { idx, opt ->
                val isSelected = selectedIdx == idx
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (isSelected) palette.primary.copy(alpha = 0.18f) else palette.surface,
                    border = BorderStroke(
                        width = if (isSelected) 2.dp else 1.dp,
                        color = if (isSelected) palette.primary else palette.border
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onSelectAnswer(question.id, idx) }
                        .testTag("live_exam_option_$idx")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(RoundedCornerShape(9.dp))
                                .background(if (isSelected) palette.primary else palette.elevated),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = Strings.optionMarker(idx, language),
                                style = MaterialTheme.typography.titleSmall,
                                color = if (isSelected) palette.onAccent else palette.text
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = opt,
                            style = MaterialTheme.typography.bodyLarge,
                            color = palette.text,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            if (selectedIdx != null) {
                TextButton(
                    onClick = { onSelectAnswer(question.id, null) },
                    modifier = Modifier.testTag("live_exam_clear_selection")
                ) {
                    Text(
                        text = Strings.t(language, "উত্তর মুছে ফেলুন", "Clear Selection"),
                        color = palette.textMuted
                    )
                }
            }
        }

        // Bottom Controls
        Surface(
            color = palette.surface,
            tonalElevation = 0.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = { onJumpToQuestion(draft.currentIndex - 1) },
                    enabled = draft.currentIndex > 0,
                    border = BorderStroke(1.dp, palette.border),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("live_exam_prev_button")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(Strings.t(language, "পূর্বের", "Prev"))
                }

                if (draft.currentIndex < draft.questions.lastIndex) {
                    Button(
                        onClick = { onJumpToQuestion(draft.currentIndex + 1) },
                        colors = ButtonDefaults.buttonColors(containerColor = palette.primary, contentColor = palette.onAccent),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("live_exam_next_button")
                    ) {
                        Text(Strings.t(language, "পরের প্রশ্ন", "Next"))
                        Spacer(Modifier.width(4.dp))
                        Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                } else {
                    Button(
                        onClick = { showSubmitDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = palette.success, contentColor = palette.onAccent),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("live_exam_submit_button")
                    ) {
                        Text(Strings.t(language, "জমা দিন", "Submit Exam"))
                    }
                }

                if (draft.currentIndex < draft.questions.lastIndex) {
                    OutlinedButton(
                        onClick = { showSubmitDialog = true },
                        border = BorderStroke(1.dp, palette.success),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("live_exam_finish_early_button")
                    ) {
                        Text(Strings.t(language, "জমা", "Finish"), color = palette.success)
                    }
                }
            }
        }
    }

    if (showGridSheet) {
        ModalBottomSheet(
            onDismissRequest = { showGridSheet = false },
            containerColor = palette.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = Strings.t(language, "প্রশ্ন নেভিগেশন গ্রিড", "Question Navigator"),
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.text
                )
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 52.dp),
                    contentPadding = PaddingValues(vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.height(260.dp)
                ) {
                    itemsIndexed(draft.questions) { index, q ->
                        val answered = q.id in draft.answers
                        val flagged = q.id in draft.flaggedIds
                        val isCurrent = index == draft.currentIndex
                        val bg = when {
                            isCurrent -> palette.primary
                            flagged -> palette.warning.copy(alpha = 0.25f)
                            answered -> palette.success.copy(alpha = 0.22f)
                            else -> palette.elevated
                        }
                        val fg = when {
                            isCurrent -> palette.onAccent
                            flagged -> palette.warning
                            answered -> palette.success
                            else -> palette.text
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = bg,
                            border = BorderStroke(1.dp, if (isCurrent) palette.primary else palette.border),
                            modifier = Modifier
                                .height(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    onJumpToQuestion(index)
                                    showGridSheet = false
                                }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "${index + 1}",
                                    style = MonoNumericStyle.copy(fontWeight = FontWeight.Bold),
                                    color = fg
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showExitDialog) {
        AlertDialog(
            onDismissRequest = { showExitDialog = false },
            containerColor = palette.surface,
            title = { Text(Strings.t(language, "পরীক্ষা সংরক্ষণ ও বিরতি?", "Pause & Save Draft?"), color = palette.text) },
            text = {
                Text(
                    Strings.t(
                        language,
                        "আপনার বর্তমান উত্তর ও সময় স্বয়ংক্রিয়ভাবে সংরক্ষিত থাকবে। পরে হোম স্ক্রিন থেকে আবার শুরু করতে পারবেন।",
                        "Your progress and remaining timer are saved offline so you can resume anytime from Home."
                    ),
                    color = palette.textMuted
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showExitDialog = false
                        onPauseExit()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = palette.primary, contentColor = palette.onAccent)
                ) {
                    Text(Strings.t(language, "সংরক্ষণ করে বের হন", "Save & Exit"))
                }
            },
            dismissButton = {
                TextButton(onClick = { showExitDialog = false }) {
                    Text(Strings.t(language, "পরীক্ষা চালিয়ে যান", "Continue"), color = palette.textMuted)
                }
            }
        )
    }

    if (showSubmitDialog) {
        val unanswered = draft.questions.size - draft.answers.size
        AlertDialog(
            onDismissRequest = { showSubmitDialog = false },
            containerColor = palette.surface,
            title = { Text(Strings.t(language, "পরীক্ষা জমা দেবেন?", "Submit Exam Now?"), color = palette.text) },
            text = {
                Text(
                    Strings.t(
                        language,
                        "উত্তর দিয়েছেন: ${draft.answers.size}/${draft.questions.size}। অনুত্তরিত: $unanswered।",
                        "Answered: ${draft.answers.size}/${draft.questions.size}. Unanswered: $unanswered."
                    ),
                    color = palette.textMuted
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showSubmitDialog = false
                        onSubmit()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = palette.success, contentColor = palette.onAccent),
                    modifier = Modifier.testTag("live_exam_confirm_submit")
                ) {
                    Text(Strings.t(language, "জমা দিন", "Submit"))
                }
            },
            dismissButton = {
                TextButton(onClick = { showSubmitDialog = false }) {
                    Text(Strings.cancel(language), color = palette.textMuted)
                }
            }
        )
    }
}
