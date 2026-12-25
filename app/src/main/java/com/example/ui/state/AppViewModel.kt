package com.example.ui.state

import android.app.Application
import android.content.Context
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AdmissionSeedData
import com.example.data.AppDatabase
import com.example.data.AppRepository
import com.example.data.SettingsDataStore
import com.example.engine.ExamScorer
import com.example.engine.OcrEngine
import com.example.engine.SmartMcqEngine
import com.example.model.AdmissionUnit
import com.example.model.AppLanguage
import com.example.model.AppSettings
import com.example.model.AppThemeId
import com.example.model.Difficulty
import com.example.model.DraftMcq
import com.example.model.ExamConfig
import com.example.model.ExamDraft
import com.example.model.ExamResult
import com.example.model.ExamSource
import com.example.model.QuestionItem
import com.example.model.ScanPage
import com.example.model.VerificationLabel
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

sealed class AppRoute {
    data object Home : AppRoute()
    data object Scan : AppRoute()
    data class Bank(val initialBookmarksOnly: Boolean = false) : AppRoute()
    data object ExamHub : AppRoute()
    data object Stats : AppRoute()
    data class UniversityUnitDetail(val unit: AdmissionUnit) : AppRoute()
    data class ExamSetup(
        val initialSource: ExamSource = ExamSource.FULL_BANK,
        val initialUnit: AdmissionUnit? = null
    ) : AppRoute()
    data object LiveExam : AppRoute()
    data class ResultDetail(val resultId: String) : AppRoute()
}

data class ScanUiState(
    val pages: List<ScanPage> = emptyList(),
    val drafts: List<DraftMcq> = emptyList(),
    val suppressPenMarks: Boolean = true,
    val isScanning: Boolean = false,
    val activeFilter: String = "ALL"
)

data class MainUiState(
    val settings: AppSettings = AppSettings(),
    val questions: List<QuestionItem> = emptyList(),
    val examResults: List<ExamResult> = emptyList(),
    val activeDraft: ExamDraft? = null,
    val routeStack: List<AppRoute> = listOf(AppRoute.Home),
    val scanState: ScanUiState = ScanUiState(),
    val showSettingsSheet: Boolean = false
) {
    val currentRoute: AppRoute get() = routeStack.lastOrNull() ?: AppRoute.Home
    val bookmarkCount: Int get() = questions.count { it.isBookmarked }
}

class AppViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = AppRepository(
        database = AppDatabase.getInstance(application),
        settingsDataStore = SettingsDataStore(application)
    )

    private val routeStack = MutableStateFlow<List<AppRoute>>(listOf(AppRoute.Home))
    private val scanState = MutableStateFlow(ScanUiState())
    private val showSettingsSheet = MutableStateFlow(false)
    private val _liveDraft = MutableStateFlow<ExamDraft?>(null)
    val liveDraft: StateFlow<ExamDraft?> = _liveDraft.asStateFlow()

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    private var timerJob: Job? = null

    val uiState: StateFlow<MainUiState> = combine(
        repository.settings,
        repository.questions,
        repository.examResults,
        repository.activeDraft,
        routeStack,
        scanState,
        showSettingsSheet
    ) { arr ->
        @Suppress("UNCHECKED_CAST")
        MainUiState(
            settings = arr[0] as AppSettings,
            questions = arr[1] as List<QuestionItem>,
            examResults = arr[2] as List<ExamResult>,
            activeDraft = arr[3] as ExamDraft?,
            routeStack = arr[4] as List<AppRoute>,
            scanState = arr[5] as ScanUiState,
            showSettingsSheet = arr[6] as Boolean
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = MainUiState()
    )

    init {
        // Seed initial sample pack cleanly once on first launch so app is immediately rich & testable offline
        viewModelScope.launch {
            repository.loadSamplePackIfNeeded(force = false)
        }
    }

    private fun toast(bn: String, en: String) {
        val lang = uiState.value.settings.language
        _messages.tryEmit(if (lang == AppLanguage.BN) bn else en)
    }

    // Navigation
    fun switchTab(route: AppRoute) {
        routeStack.value = listOf(route)
    }

    fun navigateTo(route: AppRoute) {
        routeStack.update { stack ->
            if (stack.lastOrNull() == route) stack else stack + route
        }
    }

    fun navigateBack() {
        val current = routeStack.value.lastOrNull()
        if (current is AppRoute.LiveExam) {
            pauseAndSaveDraft()
        }
        routeStack.update { stack ->
            if (stack.size > 1) stack.dropLast(1) else listOf(AppRoute.Home)
        }
    }

    fun openSettingsSheet(show: Boolean) {
        showSettingsSheet.value = show
    }

    // Settings
    fun toggleLanguage() {
        val next = if (uiState.value.settings.language == AppLanguage.BN) AppLanguage.EN else AppLanguage.BN
        setLanguage(next)
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch { repository.setLanguage(language) }
    }

    fun setTheme(themeId: AppThemeId) {
        viewModelScope.launch { repository.setTheme(themeId) }
    }

    fun setDefaultWrongPenalty(penalty: Double) {
        viewModelScope.launch { repository.setDefaultWrongPenalty(penalty) }
    }

    // Sample Pack & Question Bank CRUD
    fun loadSamplePack() {
        viewModelScope.launch {
            val count = repository.loadSamplePackIfNeeded(force = true)
            toast(
                "${count}টি নমুনা প্রশ্ন লোড হয়েছে!",
                "Loaded $count admission sample questions!"
            )
        }
    }

    fun saveQuestion(item: QuestionItem) {
        viewModelScope.launch {
            repository.upsertQuestion(item)
            toast("প্রশ্নটি সংরক্ষিত হয়েছে", "Question saved to bank")
        }
    }

    fun saveQuestionsBatch(items: List<QuestionItem>, label: String) {
        viewModelScope.launch {
            repository.upsertQuestions(items)
            toast(
                "${items.size}টি প্রশ্ন ব্যাংকে যোগ হয়েছে ($label)",
                "Saved ${items.size} questions to bank ($label)"
            )
        }
    }

    fun toggleBookmark(id: String, current: Boolean) {
        viewModelScope.launch {
            repository.setBookmarked(id, !current)
        }
    }

    fun deleteQuestion(id: String) {
        viewModelScope.launch {
            repository.deleteQuestion(id)
            toast("প্রশ্নটি মুছে ফেলা হয়েছে", "Question deleted")
        }
    }

    fun deleteExamResult(id: String) {
        viewModelScope.launch {
            repository.deleteExamResult(id)
            toast("ফলাফল মুছে ফেলা হয়েছে", "Exam result deleted")
        }
    }

    // Backup JSON
    suspend fun exportBackupJson(): String = repository.exportBackupJson()

    fun importBackupJson(rawJson: String) {
        viewModelScope.launch {
            val res = repository.importBackupJson(rawJson)
            res.onSuccess { payload ->
                toast(
                    "ব্যাকআপ পুনরুদ্ধার হয়েছে: ${payload.questions.size} প্রশ্ন, ${payload.examResults.size} পরীক্ষা",
                    "Backup restored: ${payload.questions.size} questions, ${payload.examResults.size} exams"
                )
            }.onFailure { err ->
                toast(
                    "ব্যাকআপ ফাইল সঠিক নয়: ${err.message}",
                    "Invalid backup JSON: ${err.message}"
                )
            }
        }
    }

    // Smart Book Scanner
    fun togglePenMarkSuppression(enabled: Boolean) {
        scanState.update { it.copy(suppressPenMarks = enabled) }
    }

    fun setScanFilter(filter: String) {
        scanState.update { it.copy(activeFilter = filter) }
    }

    fun addScanImages(context: Context, uris: List<Uri>) {
        if (uris.isEmpty()) return
        val startIndex = scanState.value.pages.size + 1
        val newPages = uris.mapIndexed { idx, uri ->
            ScanPage(
                uriString = uri.toString(),
                label = "Page ${startIndex + idx}",
                isProcessing = true
            )
        }
        scanState.update { it.copy(pages = it.pages + newPages, isScanning = true) }
        val suppressPen = scanState.value.suppressPenMarks

        viewModelScope.launch {
            for (page in newPages) {
                val result = runCatching {
                    withContext(Dispatchers.Default) {
                        OcrEngine.recognizePage(context, Uri.parse(page.uriString), suppressPen)
                    }
                }
                result.onSuccess { ocr ->
                    val parsed = withContext(Dispatchers.Default) {
                        SmartMcqEngine.parseTextToDrafts(
                            rawText = ocr.text,
                            sourcePageLabel = page.label,
                            penMarksFilteredPercent = ocr.penMarksFilteredPercent
                        )
                    }
                    scanState.update { st ->
                        st.copy(
                            pages = st.pages.map {
                                if (it.id == page.id) {
                                    it.copy(
                                        rotationDegrees = ocr.rotationDegrees,
                                        enhanced = ocr.enhanced,
                                        penMarksFilteredPercent = ocr.penMarksFilteredPercent,
                                        processedText = ocr.text,
                                        isProcessing = false
                                    )
                                } else it
                            },
                            drafts = st.drafts + parsed
                        )
                    }
                }.onFailure { err ->
                    scanState.update { st ->
                        st.copy(
                            pages = st.pages.map {
                                if (it.id == page.id) {
                                    it.copy(isProcessing = false, error = err.message ?: "OCR failed")
                                } else it
                            }
                        )
                    }
                }
            }
            scanState.update { it.copy(isScanning = false) }
            toast(
                "স্ক্যান সম্পন্ন হয়েছে — ড্রাফটগুলো যাচাই করুন",
                "Scan complete — review extracted drafts"
            )
        }
    }

    fun parsePastedText(rawText: String, pageLabel: String = "Typed / Pasted") {
        if (rawText.isBlank()) return
        viewModelScope.launch {
            val drafts = withContext(Dispatchers.Default) {
                SmartMcqEngine.parseTextToDrafts(
                    rawText = rawText,
                    sourcePageLabel = pageLabel,
                    penMarksFilteredPercent = 0f
                )
            }
            scanState.update { st -> st.copy(drafts = drafts + st.drafts) }
            toast(
                "${drafts.size}টি খসড়া প্রশ্ন তৈরি হয়েছে",
                "Generated ${drafts.size} draft MCQs"
            )
        }
    }

    fun removeScanPage(pageId: String) {
        scanState.update { st -> st.copy(pages = st.pages.filterNot { it.id == pageId }) }
    }

    fun updateDraftCorrectOption(draftId: String, optionIndex: Int) {
        scanState.update { st ->
            st.copy(
                drafts = st.drafts.map { d ->
                    if (d.id == draftId) {
                        val hasAllDistinctOptions = d.options.size == 4 &&
                            d.options.all { it.isNotBlank() } &&
                            d.options.map { it.trim().lowercase() }.distinct().size == 4
                        val updated = d.copy(
                            correctIndex = optionIndex,
                            hasPrintedAnswerKey = true,
                            needsManual = if (d.sourceType == com.example.model.ScanSourceType.ORIGINAL_4OPT && hasAllDistinctOptions) false else d.needsManual,
                            flagReasons = d.flagReasons.filterNot { it.contains("No printed answer key") }
                        )
                        updated.copy(validationReport = SmartMcqEngine.validateDraft(updated))
                    } else d
                }
            )
        }
    }

    fun editDraft(updatedDraft: DraftMcq) {
        val cleaned = updatedDraft.copy(
            needsManual = false,
            flagReasons = updatedDraft.flagReasons.filterNot {
                it.contains("No printed answer key") ||
                    it.contains("Category unknown") ||
                    it.contains("missing distractors")
            }
        )
        val revalidated = cleaned.copy(
            validationReport = SmartMcqEngine.validateDraft(cleaned)
        )
        scanState.update { st ->
            st.copy(drafts = st.drafts.map { if (it.id == updatedDraft.id) revalidated else it })
        }
    }

    fun regenerateDraftDistractors(draftId: String) {
        scanState.update { st ->
            st.copy(
                drafts = st.drafts.map { d ->
                    if (d.id == draftId) SmartMcqEngine.regenerateDistractors(d) else d
                }
            )
        }
    }

    fun toggleApproveDraft(draftId: String) {
        scanState.update { st ->
            st.copy(
                drafts = st.drafts.map { d ->
                    if (d.id == draftId) d.copy(isApproved = !d.isApproved) else d
                }
            )
        }
    }

    fun deleteDraft(draftId: String) {
        scanState.update { st -> st.copy(drafts = st.drafts.filterNot { it.id == draftId }) }
    }

    fun saveValidDraftsToBank() {
        val currentDrafts = scanState.value.drafts
        val saveable = currentDrafts.filter { it.canSave }
        val blockedCount = currentDrafts.size - saveable.size

        if (saveable.isEmpty()) {
            toast(
                "কোনো সংরক্ষণযোগ্য প্রশ্ন নেই। ফ্ল্যাগ করা প্রশ্নগুলো সম্পাদনা বা অনুমোদন করুন।",
                "No saveable drafts. Approve or complete flagged items first."
            )
            return
        }

        val items = saveable.map { d ->
            QuestionItem(
                id = UUID.randomUUID().toString(),
                question = d.question,
                options = d.options,
                correctIndex = d.correctIndex,
                subject = d.subject,
                topic = d.topic,
                difficulty = Difficulty.MEDIUM,
                explanation = d.explanation,
                sourceLabel = d.sourcePageLabel,
                verificationLabel = VerificationLabel.USER_CREATED,
                verificationNote = if (d.isApproved) "Manually approved after review." else "Passed 6-point validator."
            )
        }
        viewModelScope.launch {
            repository.upsertQuestions(items)
            val savedIds = saveable.map { it.id }.toSet()
            scanState.update { st -> st.copy(drafts = st.drafts.filterNot { it.id in savedIds }) }
            val msgBn = if (blockedCount > 0) "${items.size}টি সংরক্ষিত (${blockedCount}টি ফ্ল্যাগড বাকি)" else "${items.size}টি প্রশ্ন ব্যাংকে সংরক্ষিত হয়েছে!"
            val msgEn = if (blockedCount > 0) "Saved ${items.size} (${blockedCount} flagged blocked)" else "Saved ${items.size} questions to bank!"
            toast(msgBn, msgEn)
        }
    }

    // Exam Lifecycle
    fun startExam(config: ExamConfig, customPool: List<QuestionItem>? = null) {
        val basePool = customPool ?: when (config.source) {
            ExamSource.BOOKMARKS -> uiState.value.questions.filter { it.isBookmarked }
            ExamSource.ADMISSION_PACK -> AdmissionSeedData.allUnitQuestions
            ExamSource.RETRY_WRONG -> emptyList()
            ExamSource.FULL_BANK -> uiState.value.questions
        }

        val filtered = basePool.filter { q ->
            val unitOk = config.universityUnit.isBlank() || q.universityUnit == config.universityUnit
            val subjOk = config.selectedSubjects.isEmpty() || q.subject in config.selectedSubjects
            val topicOk = config.selectedTopics.isEmpty() || q.topic in config.selectedTopics
            val diffOk = config.difficultyFilter == null || q.difficulty == config.difficultyFilter
            unitOk && subjOk && topicOk && diffOk
        }

        if (filtered.isEmpty()) {
            toast(
                "নির্বাচিত ফিল্টারে কোনো প্রশ্ন পাওয়া যায়নি!",
                "No questions match the selected filters!"
            )
            return
        }

        val prepared = (if (config.shuffleQuestions) filtered.shuffled() else filtered)
            .take(config.questionCount.coerceAtLeast(1).coerceAtMost(filtered.size))

        val effectiveCorrectMark = ExamScorer.calculateEffectiveCorrectMark(
            preferredTotalMarks = config.preferredTotalMarks,
            questionCount = prepared.size,
            manualCorrectMark = config.correctMark
        )

        val durationSec = (config.durationMinutes.coerceAtLeast(1) * 60L)
        val draft = ExamDraft(
            title = config.title.ifBlank {
                if (uiState.value.settings.language == AppLanguage.BN) "মক পরীক্ষা" else "Mock Exam"
            },
            questions = prepared,
            answers = emptyMap(),
            flaggedIds = emptySet(),
            currentIndex = 0,
            remainingSeconds = durationSec,
            totalDurationSeconds = durationSec,
            correctMark = effectiveCorrectMark,
            wrongPenalty = config.wrongPenalty,
            unansweredMark = config.unansweredMark,
            universityUnit = config.universityUnit,
            isPracticeMode = config.isPracticeMode
        )

        launchDraft(draft)
    }

    fun resumeActiveDraft() {
        val draft = uiState.value.activeDraft ?: return
        launchDraft(draft)
    }

    fun discardActiveDraft() {
        viewModelScope.launch {
            repository.clearActiveDraft()
            toast("অসমাপ্ত পরীক্ষা মুছে ফেলা হয়েছে", "Active exam draft discarded")
        }
    }

    fun retakeWrongQuestions(result: ExamResult) {
        val wrongItems = result.records
            .filter { it.selectedIndex != null && it.selectedIndex != it.correctIndex }
            .map { rec ->
                QuestionItem(
                    id = rec.questionId,
                    question = rec.question,
                    options = rec.options,
                    correctIndex = rec.correctIndex,
                    subject = rec.subject,
                    topic = rec.topic,
                    explanation = rec.explanation,
                    universityUnit = rec.universityUnit,
                    verificationLabel = rec.verificationLabel
                )
            }
        if (wrongItems.isEmpty()) {
            toast("কোনো ভুল প্রশ্ন নেই!", "No wrong questions to retake!")
            return
        }
        val config = ExamConfig(
            title = "Retry: ${result.title}",
            source = ExamSource.RETRY_WRONG,
            questionCount = wrongItems.size,
            durationMinutes = (wrongItems.size * 1).coerceIn(5, 60),
            correctMark = result.correctMark,
            wrongPenalty = result.wrongPenalty,
            unansweredMark = result.unansweredMark,
            shuffleQuestions = true
        )
        startExam(config, customPool = wrongItems)
    }

    private fun launchDraft(draft: ExamDraft) {
        _liveDraft.value = draft
        viewModelScope.launch { repository.saveActiveDraft(draft) }
        navigateTo(AppRoute.LiveExam)
        startCountdownTimer()
    }

    private fun startCountdownTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1_000L)
                val current = _liveDraft.value ?: break
                if (current.isPracticeMode) continue
                val nextRem = current.remainingSeconds - 1L
                if (nextRem <= 0L) {
                    _liveDraft.value = current.copy(remainingSeconds = 0L)
                    submitLiveExam(autoSubmitted = true)
                    break
                } else {
                    val updated = current.copy(remainingSeconds = nextRem)
                    _liveDraft.value = updated
                    if (nextRem % 5L == 0L) {
                        repository.saveActiveDraft(updated)
                    }
                }
            }
        }
    }

    fun selectLiveAnswer(questionId: String, optionIndex: Int?) {
        val current = _liveDraft.value ?: return
        val newAnswers = current.answers.toMutableMap()
        if (optionIndex == null) {
            newAnswers.remove(questionId)
        } else {
            newAnswers[questionId] = optionIndex
        }
        val updated = current.copy(answers = newAnswers, savedAt = System.currentTimeMillis())
        _liveDraft.value = updated
        viewModelScope.launch { repository.saveActiveDraft(updated) }
    }

    fun toggleLiveFlag(questionId: String) {
        val current = _liveDraft.value ?: return
        val newFlags = current.flaggedIds.toMutableSet()
        if (!newFlags.add(questionId)) newFlags.remove(questionId)
        val updated = current.copy(flaggedIds = newFlags)
        _liveDraft.value = updated
        viewModelScope.launch { repository.saveActiveDraft(updated) }
    }

    fun jumpToLiveQuestion(index: Int) {
        val current = _liveDraft.value ?: return
        if (index !in current.questions.indices) return
        val updated = current.copy(currentIndex = index)
        _liveDraft.value = updated
        viewModelScope.launch { repository.saveActiveDraft(updated) }
    }

    fun pauseAndSaveDraft() {
        timerJob?.cancel()
        val current = _liveDraft.value ?: return
        viewModelScope.launch { repository.saveActiveDraft(current) }
    }

    fun submitLiveExam(autoSubmitted: Boolean = false) {
        timerJob?.cancel()
        val current = _liveDraft.value ?: return
        val elapsed = (current.totalDurationSeconds - current.remainingSeconds)
            .coerceIn(1L, current.totalDurationSeconds)
        val result = ExamScorer.scoreDraft(
            draft = current,
            elapsedSeconds = elapsed,
            autoSubmitted = autoSubmitted
        )
        _liveDraft.value = null
        viewModelScope.launch {
            repository.saveExamResult(result)
            repository.clearActiveDraft()
            routeStack.update { stack ->
                val withoutLive = stack.filterNot { it is AppRoute.LiveExam }
                withoutLive + AppRoute.ResultDetail(result.id)
            }
            if (autoSubmitted) {
                toast("সময় শেষ! পরীক্ষা স্বয়ংক্রিয়ভাবে জমা হয়েছে।", "Time expired! Exam auto-submitted.")
            } else {
                toast("পরীক্ষা জমা হয়েছে!", "Exam submitted!")
            }
        }
    }

    override fun onCleared() {
        timerJob?.cancel()
        super.onCleared()
    }
}
