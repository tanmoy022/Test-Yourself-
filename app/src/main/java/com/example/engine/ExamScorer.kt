package com.example.engine

import com.example.model.ExamAnswerRecord
import com.example.model.ExamDraft
import com.example.model.ExamResult
import kotlin.math.roundToInt

data class ScoreDelta(
    val scoreDiff: Double,
    val accuracyDiff: Double,
    val timeDiffSeconds: Long
)

object ExamScorer {

    fun calculateEffectiveCorrectMark(
        preferredTotalMarks: Double?,
        questionCount: Int,
        manualCorrectMark: Double
    ): Double {
        return if (preferredTotalMarks != null && questionCount > 0) {
            preferredTotalMarks / questionCount.toDouble()
        } else {
            manualCorrectMark
        }
    }

    fun round2(value: Double): Double =
        if (value.isFinite()) (value * 100.0).roundToInt() / 100.0 else 0.0

    fun scoreDraft(
        draft: ExamDraft,
        elapsedSeconds: Long,
        autoSubmitted: Boolean,
        completedAt: Long = System.currentTimeMillis()
    ): ExamResult {
        var correct = 0
        var wrong = 0
        var skipped = 0

        val records = draft.questions.map { q ->
            val selected = draft.answers[q.id]
            when {
                selected == null -> skipped++
                selected == q.correctIndex -> correct++
                else -> wrong++
            }
            ExamAnswerRecord(
                questionId = q.id,
                question = q.question,
                options = q.options,
                correctIndex = q.correctIndex,
                selectedIndex = selected,
                subject = q.subject,
                topic = q.topic,
                explanation = q.explanation,
                universityUnit = q.universityUnit,
                verificationLabel = q.verificationLabel
            )
        }

        val total = draft.questions.size
        val rawMax = total * draft.correctMark
        val maxScore = round2(rawMax)
        val rawNet = (correct * draft.correctMark) - (wrong * draft.wrongPenalty) + (skipped * draft.unansweredMark)
        val netScore = round2(rawNet)
        val percentage = if (maxScore > 0.0) round2((netScore / maxScore) * 100.0) else 0.0
        val attempted = correct + wrong
        val accuracy = if (attempted > 0) round2((correct.toDouble() / attempted.toDouble()) * 100.0) else 0.0
        val cappedTime = elapsedSeconds.coerceIn(0L, draft.totalDurationSeconds.coerceAtLeast(1L))

        return ExamResult(
            title = draft.title,
            completedAt = completedAt,
            totalQuestions = total,
            correctCount = correct,
            wrongCount = wrong,
            skippedCount = skipped,
            netScore = netScore,
            maxScore = maxScore,
            percentage = percentage,
            accuracy = accuracy,
            timeTakenSeconds = cappedTime,
            durationSeconds = draft.totalDurationSeconds,
            correctMark = draft.correctMark,
            wrongPenalty = draft.wrongPenalty,
            unansweredMark = draft.unansweredMark,
            universityUnit = draft.universityUnit,
            autoSubmitted = autoSubmitted,
            records = records
        )
    }

    fun compareWithPrevious(current: ExamResult, previous: ExamResult?): ScoreDelta? {
        if (previous == null) return null
        return ScoreDelta(
            scoreDiff = round2(current.netScore - previous.netScore),
            accuracyDiff = round2(current.accuracy - previous.accuracy),
            timeDiffSeconds = current.timeTakenSeconds - previous.timeTakenSeconds
        )
    }
}
