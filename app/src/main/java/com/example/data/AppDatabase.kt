package com.example.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Update
import com.example.model.Difficulty
import com.example.model.ExamAnswerRecord
import com.example.model.ExamDraft
import com.example.model.ExamResult
import com.example.model.QuestionItem
import com.example.model.VerificationLabel
import kotlinx.coroutines.flow.Flow
import org.json.JSONArray
import org.json.JSONObject

@Entity(tableName = "questions")
data class QuestionEntity(
    @PrimaryKey val id: String,
    val question: String,
    val optionsJson: String,
    val correctIndex: Int,
    val subject: String,
    val topic: String,
    val difficulty: String,
    val explanation: String,
    val isBookmarked: Boolean,
    val sourceLabel: String,
    val universityUnit: String,
    val examYear: String,
    val verificationLabel: String,
    val verificationNote: String,
    val createdAt: Long
)

@Entity(tableName = "exam_results")
data class ExamResultEntity(
    @PrimaryKey val id: String,
    val title: String,
    val completedAt: Long,
    val totalQuestions: Int,
    val correctCount: Int,
    val wrongCount: Int,
    val skippedCount: Int,
    val netScore: Double,
    val maxScore: Double,
    val percentage: Double,
    val accuracy: Double,
    val timeTakenSeconds: Long,
    val durationSeconds: Long,
    val correctMark: Double,
    val wrongPenalty: Double,
    val unansweredMark: Double,
    val universityUnit: String,
    val autoSubmitted: Boolean,
    val recordsJson: String
)

@Entity(tableName = "exam_drafts")
data class ExamDraftEntity(
    @PrimaryKey val id: String,
    val title: String,
    val questionsJson: String,
    val answersJson: String,
    val flaggedIdsJson: String,
    val currentIndex: Int,
    val remainingSeconds: Long,
    val totalDurationSeconds: Long,
    val correctMark: Double,
    val wrongPenalty: Double,
    val unansweredMark: Double,
    val universityUnit: String,
    val isPracticeMode: Boolean,
    val savedAt: Long
)

@Dao
interface QuestionDao {
    @Query("SELECT * FROM questions ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<QuestionEntity>>

    @Query("SELECT COUNT(*) FROM questions")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: QuestionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<QuestionEntity>)

    @Update
    suspend fun update(item: QuestionEntity)

    @Query("UPDATE questions SET isBookmarked = :bookmarked WHERE id = :id")
    suspend fun setBookmarked(id: String, bookmarked: Boolean)

    @Query("DELETE FROM questions WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM questions")
    suspend fun deleteAll()
}

@Dao
interface ExamResultDao {
    @Query("SELECT * FROM exam_results ORDER BY completedAt DESC")
    fun observeAll(): Flow<List<ExamResultEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(result: ExamResultEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(results: List<ExamResultEntity>)

    @Query("DELETE FROM exam_results WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM exam_results")
    suspend fun deleteAll()
}

@Dao
interface ExamDraftDao {
    @Query("SELECT * FROM exam_drafts WHERE id = 'active_exam_draft' LIMIT 1")
    fun observeActiveDraft(): Flow<ExamDraftEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveDraft(draft: ExamDraftEntity)

    @Query("DELETE FROM exam_drafts WHERE id = 'active_exam_draft'")
    suspend fun clearActiveDraft()
}

@Database(
    entities = [QuestionEntity::class, ExamResultEntity::class, ExamDraftEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun questionDao(): QuestionDao
    abstract fun examResultDao(): ExamResultDao
    abstract fun examDraftDao(): ExamDraftDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "test_yourself_db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}

object EntityMappers {
    fun QuestionItem.toEntity(): QuestionEntity {
        val arr = JSONArray()
        options.forEach { arr.put(it) }
        return QuestionEntity(
            id = id,
            question = question,
            optionsJson = arr.toString(),
            correctIndex = correctIndex,
            subject = subject,
            topic = topic,
            difficulty = difficulty.key,
            explanation = explanation,
            isBookmarked = isBookmarked,
            sourceLabel = sourceLabel,
            universityUnit = universityUnit,
            examYear = examYear,
            verificationLabel = verificationLabel.key,
            verificationNote = verificationNote,
            createdAt = createdAt
        )
    }

    fun QuestionEntity.toModel(): QuestionItem {
        val arr = runCatching { JSONArray(optionsJson) }.getOrDefault(JSONArray())
        val opts = List(arr.length()) { arr.optString(it) }
        return QuestionItem(
            id = id,
            question = question,
            options = opts,
            correctIndex = correctIndex,
            subject = subject,
            topic = topic,
            difficulty = Difficulty.fromKey(difficulty),
            explanation = explanation,
            isBookmarked = isBookmarked,
            sourceLabel = sourceLabel,
            universityUnit = universityUnit,
            examYear = examYear,
            verificationLabel = VerificationLabel.fromKey(verificationLabel),
            verificationNote = verificationNote,
            createdAt = createdAt
        )
    }

    fun ExamResult.toEntity(): ExamResultEntity {
        val arr = JSONArray()
        records.forEach { rec ->
            val opts = JSONArray()
            rec.options.forEach { opts.put(it) }
            val obj = JSONObject()
                .put("questionId", rec.questionId)
                .put("question", rec.question)
                .put("options", opts)
                .put("correctIndex", rec.correctIndex)
                .put("selectedIndex", rec.selectedIndex ?: JSONObject.NULL)
                .put("subject", rec.subject)
                .put("topic", rec.topic)
                .put("explanation", rec.explanation)
                .put("universityUnit", rec.universityUnit)
                .put("verificationLabel", rec.verificationLabel.key)
            arr.put(obj)
        }
        return ExamResultEntity(
            id = id,
            title = title,
            completedAt = completedAt,
            totalQuestions = totalQuestions,
            correctCount = correctCount,
            wrongCount = wrongCount,
            skippedCount = skippedCount,
            netScore = netScore,
            maxScore = maxScore,
            percentage = percentage,
            accuracy = accuracy,
            timeTakenSeconds = timeTakenSeconds,
            durationSeconds = durationSeconds,
            correctMark = correctMark,
            wrongPenalty = wrongPenalty,
            unansweredMark = unansweredMark,
            universityUnit = universityUnit,
            autoSubmitted = autoSubmitted,
            recordsJson = arr.toString()
        )
    }

    fun ExamResultEntity.toModel(): ExamResult {
        val arr = runCatching { JSONArray(recordsJson) }.getOrDefault(JSONArray())
        val recs = List(arr.length()) { idx ->
            val obj = arr.getJSONObject(idx)
            val optsArr = obj.optJSONArray("options") ?: JSONArray()
            val opts = List(optsArr.length()) { optsArr.optString(it) }
            val sel = if (obj.isNull("selectedIndex")) null else obj.optInt("selectedIndex")
            ExamAnswerRecord(
                questionId = obj.optString("questionId"),
                question = obj.optString("question"),
                options = opts,
                correctIndex = obj.optInt("correctIndex"),
                selectedIndex = sel,
                subject = obj.optString("subject"),
                topic = obj.optString("topic"),
                explanation = obj.optString("explanation"),
                universityUnit = obj.optString("universityUnit"),
                verificationLabel = VerificationLabel.fromKey(obj.optString("verificationLabel"))
            )
        }
        return ExamResult(
            id = id,
            title = title,
            completedAt = completedAt,
            totalQuestions = totalQuestions,
            correctCount = correctCount,
            wrongCount = wrongCount,
            skippedCount = skippedCount,
            netScore = netScore,
            maxScore = maxScore,
            percentage = percentage,
            accuracy = accuracy,
            timeTakenSeconds = timeTakenSeconds,
            durationSeconds = durationSeconds,
            correctMark = correctMark,
            wrongPenalty = wrongPenalty,
            unansweredMark = unansweredMark,
            universityUnit = universityUnit,
            autoSubmitted = autoSubmitted,
            records = recs
        )
    }

    fun ExamDraft.toEntity(): ExamDraftEntity {
        val qArr = JSONArray()
        questions.forEach { q -> qArr.put(BackupManager.questionToJson(q)) }
        val ansObj = JSONObject()
        answers.forEach { (k, v) -> ansObj.put(k, v) }
        val flagArr = JSONArray()
        flaggedIds.forEach { flagArr.put(it) }
        return ExamDraftEntity(
            id = "active_exam_draft",
            title = title,
            questionsJson = qArr.toString(),
            answersJson = ansObj.toString(),
            flaggedIdsJson = flagArr.toString(),
            currentIndex = currentIndex,
            remainingSeconds = remainingSeconds,
            totalDurationSeconds = totalDurationSeconds,
            correctMark = correctMark,
            wrongPenalty = wrongPenalty,
            unansweredMark = unansweredMark,
            universityUnit = universityUnit,
            isPracticeMode = isPracticeMode,
            savedAt = savedAt
        )
    }

    fun ExamDraftEntity.toModel(): ExamDraft {
        val qArr = runCatching { JSONArray(questionsJson) }.getOrDefault(JSONArray())
        val qs = List(qArr.length()) { BackupManager.jsonToQuestion(qArr.getJSONObject(it)) }
        val ansObj = runCatching { JSONObject(answersJson) }.getOrDefault(JSONObject())
        val ansMap = mutableMapOf<String, Int>()
        val keys = ansObj.keys()
        while (keys.hasNext()) {
            val k = keys.next()
            ansMap[k] = ansObj.optInt(k)
        }
        val flagArr = runCatching { JSONArray(flaggedIdsJson) }.getOrDefault(JSONArray())
        val flags = buildSet {
            for (i in 0 until flagArr.length()) add(flagArr.optString(i))
        }
        return ExamDraft(
            id = id,
            title = title,
            questions = qs,
            answers = ansMap,
            flaggedIds = flags,
            currentIndex = currentIndex,
            remainingSeconds = remainingSeconds,
            totalDurationSeconds = totalDurationSeconds,
            correctMark = correctMark,
            wrongPenalty = wrongPenalty,
            unansweredMark = unansweredMark,
            universityUnit = universityUnit,
            isPracticeMode = isPracticeMode,
            savedAt = savedAt
        )
    }
}
