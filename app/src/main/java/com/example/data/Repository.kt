package com.example.data

import com.example.data.EntityMappers.toEntity
import com.example.data.EntityMappers.toModel
import com.example.model.AppLanguage
import com.example.model.AppSettings
import com.example.model.AppThemeId
import com.example.model.BackupPayload
import com.example.model.ExamDraft
import com.example.model.ExamResult
import com.example.model.QuestionItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

class AppRepository(
    private val database: AppDatabase,
    private val settingsDataStore: SettingsDataStore
) {
    private val questionDao = database.questionDao()
    private val examResultDao = database.examResultDao()
    private val examDraftDao = database.examDraftDao()

    val settings: Flow<AppSettings> = settingsDataStore.settingsFlow

    val questions: Flow<List<QuestionItem>> =
        questionDao.observeAll().map { list -> list.map { it.toModel() } }

    val examResults: Flow<List<ExamResult>> =
        examResultDao.observeAll().map { list -> list.map { it.toModel() } }

    val activeDraft: Flow<ExamDraft?> =
        examDraftDao.observeActiveDraft().map { it?.toModel() }

    suspend fun setLanguage(language: AppLanguage) = settingsDataStore.setLanguage(language)
    suspend fun setTheme(themeId: AppThemeId) = settingsDataStore.setTheme(themeId)
    suspend fun setDefaultWrongPenalty(penalty: Double) = settingsDataStore.setDefaultWrongPenalty(penalty)

    suspend fun upsertQuestion(question: QuestionItem) = questionDao.upsert(question.toEntity())
    suspend fun upsertQuestions(items: List<QuestionItem>) = questionDao.upsertAll(items.map { it.toEntity() })
    suspend fun setBookmarked(id: String, bookmarked: Boolean) = questionDao.setBookmarked(id, bookmarked)
    suspend fun deleteQuestion(id: String) = questionDao.deleteById(id)

    suspend fun saveExamResult(result: ExamResult) = examResultDao.upsert(result.toEntity())
    suspend fun deleteExamResult(id: String) = examResultDao.deleteById(id)

    suspend fun saveActiveDraft(draft: ExamDraft) = examDraftDao.saveDraft(draft.toEntity())
    suspend fun clearActiveDraft() = examDraftDao.clearActiveDraft()

    suspend fun loadSamplePackIfNeeded(force: Boolean = false): Int {
        val currentCount = questionDao.count()
        if (!force && currentCount > 0) return 0
        val pack = AdmissionSeedData.allUnitQuestions
        questionDao.upsertAll(pack.map { it.toEntity() })
        return pack.size
    }

    suspend fun exportBackupJson(): String {
        val payload = BackupPayload(
            version = 1,
            exportedAt = System.currentTimeMillis(),
            settings = settings.first(),
            questions = questions.first(),
            examResults = examResults.first()
        )
        return BackupManager.exportToJson(payload)
    }

    suspend fun importBackupJson(rawJson: String): Result<BackupPayload> {
        val parsed = BackupManager.importFromJson(rawJson)
        parsed.onSuccess { payload ->
            settingsDataStore.applySettings(payload.settings)
            if (payload.questions.isNotEmpty()) {
                questionDao.upsertAll(payload.questions.map { it.toEntity() })
            }
            if (payload.examResults.isNotEmpty()) {
                examResultDao.upsertAll(payload.examResults.map { it.toEntity() })
            }
        }
        return parsed
    }
}
