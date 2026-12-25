package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.SettingsAppearanceSheet
import com.example.ui.components.TestYourselfBottomBar
import com.example.ui.components.TestYourselfTopBar
import com.example.ui.screens.BankScreen
import com.example.ui.screens.ExamHubScreen
import com.example.ui.screens.ExamSetupScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LiveExamScreen
import com.example.ui.screens.ResultDetailScreen
import com.example.ui.screens.ScanScreen
import com.example.ui.screens.StatsScreen
import com.example.ui.screens.UniversityUnitDetailScreen
import com.example.ui.state.AppRoute
import com.example.ui.state.AppViewModel
import com.example.ui.theme.LocalAppPalette
import com.example.ui.theme.TestYourselfTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: AppViewModel = viewModel()
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            val liveDraft by viewModel.liveDraft.collectAsStateWithLifecycle()

            TestYourselfTheme(
                themeId = state.settings.themeId,
                language = state.settings.language
            ) {
                TestYourselfApp(
                    viewModel = viewModel,
                    state = state,
                    liveDraft = liveDraft
                )
            }
        }
    }
}

@Composable
private fun TestYourselfApp(
    viewModel: AppViewModel,
    state: com.example.ui.state.MainUiState,
    liveDraft: com.example.model.ExamDraft?
) {
    val palette = LocalAppPalette.current
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val currentRoute = state.currentRoute
    val isLiveExam = currentRoute is AppRoute.LiveExam
    val bookmarkedIds = remember(state.questions) {
        state.questions.filter { it.isBookmarked }.map { it.id }.toSet()
    }

    LaunchedEffect(viewModel) {
        viewModel.messages.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    Scaffold(
        containerColor = palette.canvas,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            if (!isLiveExam) {
                TestYourselfTopBar(
                    language = state.settings.language,
                    bookmarkCount = state.bookmarkCount,
                    onBookmarksClick = { viewModel.switchTab(AppRoute.Bank(initialBookmarksOnly = true)) },
                    onSettingsClick = { viewModel.openSettingsSheet(true) },
                    onToggleLanguage = { viewModel.toggleLanguage() }
                )
            }
        },
        bottomBar = {
            if (!isLiveExam) {
                TestYourselfBottomBar(
                    currentRoute = currentRoute,
                    language = state.settings.language,
                    onSelectTab = { viewModel.switchTab(it) }
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(palette.canvas)
                .padding(innerPadding)
        ) {
            when (val route = currentRoute) {
                is AppRoute.Home -> HomeScreen(
                    state = state,
                    onOpenScan = { viewModel.switchTab(AppRoute.Scan) },
                    onOpenMockSetup = { viewModel.navigateTo(AppRoute.ExamSetup()) },
                    onOpenBank = { bmOnly -> viewModel.switchTab(AppRoute.Bank(initialBookmarksOnly = bmOnly)) },
                    onOpenExamHub = { viewModel.switchTab(AppRoute.ExamHub) },
                    onOpenUnit = { unit -> viewModel.navigateTo(AppRoute.UniversityUnitDetail(unit)) },
                    onLoadSamplePack = { viewModel.loadSamplePack() },
                    onResumeDraft = { viewModel.resumeActiveDraft() },
                    onDiscardDraft = { viewModel.discardActiveDraft() },
                    onOpenResult = { id -> viewModel.navigateTo(AppRoute.ResultDetail(id)) }
                )

                is AppRoute.Scan -> ScanScreen(
                    scanState = state.scanState,
                    language = state.settings.language,
                    onTogglePenSuppression = { viewModel.togglePenMarkSuppression(it) },
                    onSetFilter = { viewModel.setScanFilter(it) },
                    onImagesPicked = { uris -> viewModel.addScanImages(context, uris) },
                    onRemovePage = { viewModel.removeScanPage(it) },
                    onParsePastedText = { viewModel.parsePastedText(it) },
                    onSelectCorrectOption = { id, idx -> viewModel.updateDraftCorrectOption(id, idx) },
                    onEditDraft = { viewModel.editDraft(it) },
                    onRegenerateDistractors = { viewModel.regenerateDraftDistractors(it) },
                    onToggleApprove = { viewModel.toggleApproveDraft(it) },
                    onDeleteDraft = { viewModel.deleteDraft(it) },
                    onSaveValidDrafts = { viewModel.saveValidDraftsToBank() }
                )

                is AppRoute.Bank -> BankScreen(
                    questions = state.questions,
                    language = state.settings.language,
                    initialBookmarksOnly = route.initialBookmarksOnly,
                    onSaveQuestion = { viewModel.saveQuestion(it) },
                    onToggleBookmark = { id, cur -> viewModel.toggleBookmark(id, cur) },
                    onDeleteQuestion = { viewModel.deleteQuestion(it) },
                    onExportBackup = { viewModel.exportBackupJson() },
                    onImportBackup = { viewModel.importBackupJson(it) }
                )

                is AppRoute.ExamHub -> ExamHubScreen(
                    language = state.settings.language,
                    defaultPenalty = state.settings.defaultWrongPenalty,
                    onOpenUnit = { unit -> viewModel.navigateTo(AppRoute.UniversityUnitDetail(unit)) },
                    onOpenCustomSetup = { viewModel.navigateTo(AppRoute.ExamSetup()) },
                    onStartQuickExam = { config -> viewModel.startExam(config) }
                )

                is AppRoute.UniversityUnitDetail -> UniversityUnitDetailScreen(
                    unit = route.unit,
                    language = state.settings.language,
                    onBack = { viewModel.navigateBack() },
                    onSaveQuestionsToBank = { qs, label -> viewModel.saveQuestionsBatch(qs, label) },
                    onStartExam = { config, pool -> viewModel.startExam(config, pool) }
                )

                is AppRoute.ExamSetup -> ExamSetupScreen(
                    questions = state.questions,
                    language = state.settings.language,
                    defaultPenalty = state.settings.defaultWrongPenalty,
                    initialSource = route.initialSource,
                    onBack = { viewModel.navigateBack() },
                    onStartExam = { config -> viewModel.startExam(config) }
                )

                is AppRoute.LiveExam -> {
                    val active = liveDraft ?: state.activeDraft
                    if (active != null) {
                        LiveExamScreen(
                            draft = active,
                            bookmarkedIds = bookmarkedIds,
                            language = state.settings.language,
                            onSelectAnswer = { qId, idx -> viewModel.selectLiveAnswer(qId, idx) },
                            onToggleFlag = { qId -> viewModel.toggleLiveFlag(qId) },
                            onToggleBookmark = { qId, cur -> viewModel.toggleBookmark(qId, cur) },
                            onJumpToQuestion = { idx -> viewModel.jumpToLiveQuestion(idx) },
                            onSubmit = { viewModel.submitLiveExam(autoSubmitted = false) },
                            onPauseExit = { viewModel.navigateBack() }
                        )
                    } else {
                        Column(Modifier.fillMaxSize()) {}
                    }
                }

                is AppRoute.Stats -> StatsScreen(
                    results = state.examResults,
                    language = state.settings.language,
                    onOpenResult = { id -> viewModel.navigateTo(AppRoute.ResultDetail(id)) },
                    onDeleteResult = { viewModel.deleteExamResult(it) }
                )

                is AppRoute.ResultDetail -> {
                    val idx = state.examResults.indexOfFirst { it.id == route.resultId }
                    val res = if (idx >= 0) state.examResults[idx] else null
                    val prev = if (idx >= 0 && idx + 1 < state.examResults.size) state.examResults[idx + 1] else null
                    if (res != null) {
                        ResultDetailScreen(
                            result = res,
                            previousResult = prev,
                            bookmarkedIds = bookmarkedIds,
                            language = state.settings.language,
                            onBack = { viewModel.navigateBack() },
                            onToggleBookmark = { qId, cur -> viewModel.toggleBookmark(qId, cur) },
                            onRetakeWrong = { viewModel.retakeWrongQuestions(it) }
                        )
                    }
                }
            }
        }
    }

    if (state.showSettingsSheet) {
        SettingsAppearanceSheet(
            settings = state.settings,
            onDismiss = { viewModel.openSettingsSheet(false) },
            onSelectTheme = { viewModel.setTheme(it) },
            onSelectLanguage = { viewModel.setLanguage(it) },
            onSelectPenalty = { viewModel.setDefaultWrongPenalty(it) }
        )
    }
}
