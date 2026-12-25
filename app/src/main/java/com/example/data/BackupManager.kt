package com.example.data

import com.example.model.AppLanguage
import com.example.model.AppSettings
import com.example.model.AppThemeId
import com.example.model.BackupPayload
import com.example.model.Difficulty
import com.example.model.ExamAnswerRecord
import com.example.model.ExamResult
import com.example.model.QuestionItem
import com.example.model.VerificationLabel
import org.json.JSONArray
import org.json.JSONObject

object BackupManager {
    private const val BACKUP_SCHEMA_VERSION = 1

    fun exportToJson(payload: BackupPayload): String {
        val root = JSONObject()
        root.put("schemaVersion", BACKUP_SCHEMA_VERSION)
        root.put("app", "Test yourself")
        root.put("exportedAt", payload.exportedAt)

        val settingsObj = JSONObject()
            .put("language", payload.settings.language.code)
            .put("themeId", payload.settings.themeId.key)
            .put("defaultWrongPenalty", payload.settings.defaultWrongPenalty)
        root.put("settings", settingsObj)

        val questionsArr = JSONArray()
        payload.questions.forEach { questionsArr.put(questionToJson(it)) }
        root.put("questions", questionsArr)

        val resultsArr = JSONArray()
        payload.examResults.forEach { resultsArr.put(resultToJson(it)) }
        root.put("examResults", resultsArr)

        return root.toString(2)
    }

    fun importFromJson(rawJson: String): Result<BackupPayload> = runCatching {
        val root = JSONObject(rawJson)
        val settingsObj = root.optJSONObject("settings")
        val settings = if (settingsObj != null) {
            AppSettings(
                language = AppLanguage.fromCode(settingsObj.optString("language", "bn")),
                themeId = AppThemeId.fromKey(settingsObj.optString("themeId", AppThemeId.DARK_BABY_PINK.key)),
                defaultWrongPenalty = settingsObj.optDouble("defaultWrongPenalty", 0.25)
            )
        } else {
            AppSettings()
        }

        val qArr = root.optJSONArray("questions") ?: JSONArray()
        val questions = List(qArr.length()) { jsonToQuestion(qArr.getJSONObject(it)) }

        val rArr = root.optJSONArray("examResults") ?: JSONArray()
        val results = List(rArr.length()) { jsonToResult(rArr.getJSONObject(it)) }

        BackupPayload(
            version = root.optInt("schemaVersion", 1),
            exportedAt = root.optLong("exportedAt", System.currentTimeMillis()),
            settings = settings,
            questions = questions,
            examResults = results
        )
    }

    fun questionToJson(q: QuestionItem): JSONObject {
        val opts = JSONArray()
        q.options.forEach { opts.put(it) }
        return JSONObject()
            .put("id", q.id)
            .put("question", q.question)
            .put("options", opts)
            .put("correctIndex", q.correctIndex)
            .put("subject", q.subject)
            .put("topic", q.topic)
            .put("difficulty", q.difficulty.key)
            .put("explanation", q.explanation)
            .put("isBookmarked", q.isBookmarked)
            .put("sourceLabel", q.sourceLabel)
            .put("universityUnit", q.universityUnit)
            .put("examYear", q.examYear)
            .put("verificationLabel", q.verificationLabel.key)
            .put("verificationNote", q.verificationNote)
            .put("createdAt", q.createdAt)
    }

    fun jsonToQuestion(obj: JSONObject): QuestionItem {
        val optsArr = obj.optJSONArray("options") ?: JSONArray()
        val opts = List(optsArr.length()) { optsArr.optString(it) }
        return QuestionItem(
            id = obj.optString("id"),
            question = obj.optString("question"),
            options = opts,
            correctIndex = obj.optInt("correctIndex", 0),
            subject = obj.optString("subject", "General Knowledge"),
            topic = obj.optString("topic", "General"),
            difficulty = Difficulty.fromKey(obj.optString("difficulty", "medium")),
            explanation = obj.optString("explanation", ""),
            isBookmarked = obj.optBoolean("isBookmarked", false),
            sourceLabel = obj.optString("sourceLabel", ""),
            universityUnit = obj.optString("universityUnit", ""),
            examYear = obj.optString("examYear", ""),
            verificationLabel = VerificationLabel.fromKey(obj.optString("verificationLabel", "USER_CREATED")),
            verificationNote = obj.optString("verificationNote", ""),
            createdAt = obj.optLong("createdAt", System.currentTimeMillis())
        )
    }

    private fun resultToJson(r: ExamResult): JSONObject {
        val recArr = JSONArray()
        r.records.forEach { rec ->
            val opts = JSONArray()
            rec.options.forEach { opts.put(it) }
            recArr.put(
                JSONObject()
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
            )
        }
        return JSONObject()
            .put("id", r.id)
            .put("title", r.title)
            .put("completedAt", r.completedAt)
            .put("totalQuestions", r.totalQuestions)
            .put("correctCount", r.correctCount)
            .put("wrongCount", r.wrongCount)
            .put("skippedCount", r.skippedCount)
            .put("netScore", r.netScore)
            .put("maxScore", r.maxScore)
            .put("percentage", r.percentage)
            .put("accuracy", r.accuracy)
            .put("timeTakenSeconds", r.timeTakenSeconds)
            .put("durationSeconds", r.durationSeconds)
            .put("correctMark", r.correctMark)
            .put("wrongPenalty", r.wrongPenalty)
            .put("unansweredMark", r.unansweredMark)
            .put("universityUnit", r.universityUnit)
            .put("autoSubmitted", r.autoSubmitted)
            .put("records", recArr)
    }

    private fun jsonToResult(obj: JSONObject): ExamResult {
        val recArr = obj.optJSONArray("records") ?: JSONArray()
        val recs = List(recArr.length()) { idx ->
            val recObj = recArr.getJSONObject(idx)
            val optsArr = recObj.optJSONArray("options") ?: JSONArray()
            val opts = List(optsArr.length()) { optsArr.optString(it) }
            val sel = if (recObj.isNull("selectedIndex")) null else recObj.optInt("selectedIndex")
            ExamAnswerRecord(
                questionId = recObj.optString("questionId"),
                question = recObj.optString("question"),
                options = opts,
                correctIndex = recObj.optInt("correctIndex"),
                selectedIndex = sel,
                subject = recObj.optString("subject"),
                topic = recObj.optString("topic"),
                explanation = recObj.optString("explanation"),
                universityUnit = recObj.optString("universityUnit"),
                verificationLabel = VerificationLabel.fromKey(recObj.optString("verificationLabel"))
            )
        }
        return ExamResult(
            id = obj.optString("id"),
            title = obj.optString("title"),
            completedAt = obj.optLong("completedAt"),
            totalQuestions = obj.optInt("totalQuestions"),
            correctCount = obj.optInt("correctCount"),
            wrongCount = obj.optInt("wrongCount"),
            skippedCount = obj.optInt("skippedCount"),
            netScore = obj.optDouble("netScore", 0.0),
            maxScore = obj.optDouble("maxScore", 0.0),
            percentage = obj.optDouble("percentage", 0.0),
            accuracy = obj.optDouble("accuracy", 0.0),
            timeTakenSeconds = obj.optLong("timeTakenSeconds", 0L),
            durationSeconds = obj.optLong("durationSeconds", 0L),
            correctMark = obj.optDouble("correctMark", 1.0),
            wrongPenalty = obj.optDouble("wrongPenalty", 0.25),
            unansweredMark = obj.optDouble("unansweredMark", 0.0),
            universityUnit = obj.optString("universityUnit", ""),
            autoSubmitted = obj.optBoolean("autoSubmitted", false),
            records = recs
        )
    }
}
