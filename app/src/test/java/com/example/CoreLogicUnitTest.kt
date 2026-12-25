package com.example

import com.example.data.BackupManager
import com.example.engine.ExamScorer
import com.example.engine.SmartMcqEngine
import com.example.model.AppLanguage
import com.example.model.AppSettings
import com.example.model.AppThemeId
import com.example.model.BackupPayload
import com.example.model.Difficulty
import com.example.model.ExamDraft
import com.example.model.QuestionItem
import com.example.model.ScanSourceType
import com.example.model.VerificationLabel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class CoreLogicUnitTest {

    @Test
    fun `parse full 4-option MCQ preserves original options and key`() {
        val sample = """
            1. Which planet is known as the Red Planet?
            A) Mars
            B) Venus
            C) Jupiter
            D) Saturn
            Answer: A
        """.trimIndent()

        val drafts = SmartMcqEngine.parseTextToDrafts(sample)
        assertEquals(1, drafts.size)
        val d = drafts.first()
        assertEquals(ScanSourceType.ORIGINAL_4OPT, d.sourceType)
        assertEquals(listOf("Mars", "Venus", "Jupiter", "Saturn"), d.options)
        assertEquals(0, d.correctIndex)
        assertTrue(d.hasPrintedAnswerKey)
        assertTrue(d.validationReport.allPassed)
    }

    @Test
    fun `table rows generate distractors from same column peers`() {
        val table = """
            | Country | Capital |
            | France | Paris |
            | Germany | Berlin |
            | Italy | Rome |
            | Spain | Madrid |
        """.trimIndent()

        val drafts = SmartMcqEngine.parseTextToDrafts(table)
        assertEquals(4, drafts.size)
        val expectedPeers = setOf("Paris", "Berlin", "Rome", "Madrid")
        drafts.forEach { d ->
            assertEquals(ScanSourceType.TABLE_ROW, d.sourceType)
            assertEquals(4, d.options.toSet().size)
            assertTrue(expectedPeers.containsAll(d.options))
            assertFalse(d.needsManual)
        }
    }

    @Test
    fun `time-sensitive and pen-mark warnings are flagged properly`() {
        val text = """
            Bangladesh's current GDP growth forecast for 2026?
            Ans: 6.5%
        """.trimIndent()

        val drafts = SmartMcqEngine.parseTextToDrafts(
            rawText = text,
            sourcePageLabel = "Page 1",
            penMarksFilteredPercent = 2.4f
        )
        assertEquals(1, drafts.size)
        val d = drafts.first()
        assertTrue(d.isTimeSensitive)
        assertTrue(d.hasPenMarkWarning)
        assertTrue(d.isFlagged)
        assertFalse(d.canSave)
        assertFalse(d.validationReport.checks[1].passed)
    }

    @Test
    fun `unknown category leaves distractors blank and flags NEEDS_MANUAL`() {
        val text = """
            What is the special nickname of the local festival?
            Ans: Shorobor
        """.trimIndent()

        val drafts = SmartMcqEngine.parseTextToDrafts(text)
        assertEquals(1, drafts.size)
        val d = drafts.first()
        assertEquals("UNKNOWN", d.category)
        assertTrue(d.needsManual)
        assertEquals(listOf("Shorobor", "", "", ""), d.options)
        assertFalse(d.canSave)
    }

    @Test
    fun `exam scorer computes negative marking and caps auto-submit time`() {
        val q1 = QuestionItem("q1", "Q1?", listOf("A", "B", "C", "D"), 0)
        val q2 = QuestionItem("q2", "Q2?", listOf("A", "B", "C", "D"), 1)
        val q3 = QuestionItem("q3", "Q3?", listOf("A", "B", "C", "D"), 2)
        val q4 = QuestionItem("q4", "Q4?", listOf("A", "B", "C", "D"), 3)

        val draft = ExamDraft(
            title = "CU Mock",
            questions = listOf(q1, q2, q3, q4),
            answers = mapOf("q1" to 0, "q2" to 1, "q3" to 0), // 2 correct, 1 wrong, 1 skipped
            flaggedIds = emptySet(),
            currentIndex = 3,
            remainingSeconds = 0L,
            totalDurationSeconds = 300L,
            correctMark = 2.5, // preferred total 10 / 4
            wrongPenalty = 0.25,
            unansweredMark = 0.0
        )

        val result = ExamScorer.scoreDraft(draft, elapsedSeconds = 999L, autoSubmitted = true)
        assertEquals(2, result.correctCount)
        assertEquals(1, result.wrongCount)
        assertEquals(1, result.skippedCount)
        assertEquals(10.0, result.maxScore, 0.001)
        assertEquals(4.75, result.netScore, 0.001) // 5.0 - 0.25
        assertEquals(300L, result.timeTakenSeconds) // capped at duration
        assertTrue(result.autoSubmitted)
    }

    @Test
    fun `json backup round-trip preserves theme language penalty questions and results`() {
        val settings = AppSettings(
            language = AppLanguage.EN,
            themeId = AppThemeId.OBSIDIAN_LAVENDER,
            defaultWrongPenalty = 0.50
        )
        val q = QuestionItem(
            id = "backup_q1",
            question = "Capital of Japan?",
            options = listOf("Tokyo", "Kyoto", "Osaka", "Nagoya"),
            correctIndex = 0,
            subject = "General Knowledge",
            topic = "Capitals",
            difficulty = Difficulty.EASY,
            isBookmarked = true,
            verificationLabel = VerificationLabel.PATTERN_MODEL
        )
        val payload = BackupPayload(
            version = 1,
            exportedAt = 1700000000000L,
            settings = settings,
            questions = listOf(q),
            examResults = emptyList()
        )

        val json = BackupManager.exportToJson(payload)
        val restored = BackupManager.importFromJson(json).getOrThrow()

        assertEquals(AppLanguage.EN, restored.settings.language)
        assertEquals(AppThemeId.OBSIDIAN_LAVENDER, restored.settings.themeId)
        assertEquals(0.50, restored.settings.defaultWrongPenalty, 0.001)
        assertEquals(1, restored.questions.size)
        assertEquals("backup_q1", restored.questions.first().id)
        assertTrue(restored.questions.first().isBookmarked)
    }

    @Test
    fun `full-text answer starting with option letter resolves accurately`() {
        val sample = """
            Which element has atomic number 6?
            A) Nitrogen
            B) Oxygen
            C) Boron
            D) Carbon
            Answer: Carbon
        """.trimIndent()

        val drafts = SmartMcqEngine.parseTextToDrafts(sample)
        assertEquals(1, drafts.size)
        assertEquals(3, drafts.first().correctIndex) // D) Carbon, NOT C) Boron
    }

    @Test
    fun `philosophy question is not misclassified as Chemistry via ph substring`() {
        val sample = """
            Who wrote the classic book of Philosophy?
            Ans: Aristotle
        """.trimIndent()

        val drafts = SmartMcqEngine.parseTextToDrafts(sample)
        assertEquals(1, drafts.size)
        assertEquals("General Knowledge", drafts.first().subject)
    }

    @Test
    fun `round2 safely handles NaN and Infinity`() {
        assertEquals(0.0, ExamScorer.round2(Double.NaN), 0.0)
        assertEquals(0.0, ExamScorer.round2(Double.POSITIVE_INFINITY), 0.0)
        assertEquals(12.35, ExamScorer.round2(12.345), 0.001)
    }
}
