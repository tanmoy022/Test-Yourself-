package com.example.model

import java.util.UUID

enum class AppLanguage(val code: String, val label: String) {
    BN("bn", "বাংলা"),
    EN("en", "EN");

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: BN
    }
}

enum class AppThemeId(val key: String, val isDark: Boolean) {
    DARK_BABY_PINK("dark_baby_pink", true),
    OBSIDIAN_LAVENDER("obsidian_lavender", true),
    BLACK_MAROON("black_maroon", true),
    DARK_SKY_BLUE("dark_sky_blue", true),
    LIGHT_LAVENDER("light_lavender", false),
    LIGHT_SKY_BLUE("light_sky_blue", false),
    LIGHT_BABY_PINK("light_baby_pink", false);

    companion object {
        fun fromKey(key: String?): AppThemeId =
            entries.firstOrNull { it.key.equals(key, ignoreCase = true) } ?: DARK_BABY_PINK
    }
}

enum class Difficulty(val key: String, val labelEn: String, val labelBn: String) {
    EASY("easy", "Easy", "সহজ"),
    MEDIUM("medium", "Medium", "মধ্যম"),
    HARD("hard", "Hard", "কঠিন");

    companion object {
        fun fromKey(key: String?): Difficulty =
            entries.firstOrNull { it.key.equals(key, ignoreCase = true) } ?: MEDIUM
    }
}

enum class VerificationLabel(val key: String, val labelEn: String, val labelBn: String) {
    VERIFIED_PAST("VERIFIED_PAST", "Verified Past", "যাচাইকৃত বিগত"),
    PATTERN_MODEL("PATTERN_MODEL", "Pattern Model", "প্যাটার্ন মডেল"),
    USER_CREATED("USER_CREATED", "User Added", "নিজের যোগ করা");

    companion object {
        fun fromKey(key: String?): VerificationLabel =
            entries.firstOrNull { it.key.equals(key, ignoreCase = true) } ?: USER_CREATED
    }
}

enum class University(
    val code: String,
    val nameEn: String,
    val nameBn: String,
    val shortEn: String,
    val shortBn: String,
    val portalUrl: String
) {
    CU(
        code = "CU",
        nameEn = "University of Chittagong",
        nameBn = "চট্টগ্রাম বিশ্ববিদ্যালয়",
        shortEn = "CU",
        shortBn = "চবি",
        portalUrl = "https://admission.cu.ac.bd"
    ),
    GST(
        code = "GST",
        nameEn = "GST Cluster Admission",
        nameBn = "জিএসটি গুচ্ছ ভর্তি",
        shortEn = "GST",
        shortBn = "গুচ্ছ",
        portalUrl = "https://gstadmission.ac.bd"
    )
}

enum class AdmissionUnit(
    val code: String,
    val university: University,
    val titleEn: String,
    val titleBn: String,
    val streamEn: String,
    val streamBn: String,
    val totalMarks: Double,
    val mcqCount: Int,
    val durationMinutes: Int,
    val passMark: Double,
    val negativePenalty: Double,
    val sessionLabel: String,
    val sectionsEn: List<String>,
    val sectionsBn: List<String>,
    val subjects: List<String>,
    val ruleNoteEn: String,
    val ruleNoteBn: String
) {
    CU_B(
        code = "CU_B",
        university = University.CU,
        titleEn = "CU B Unit",
        titleBn = "চবি বি ইউনিট",
        streamEn = "Arts & Humanities",
        streamBn = "কলা ও মানববিদ্যা",
        totalMarks = 100.0,
        mcqCount = 100,
        durationMinutes = 60,
        passMark = 40.0,
        negativePenalty = 0.25,
        sessionLabel = "2024–25 Pattern",
        sectionsEn = listOf(
            "Bangla / Elective Language: 35 marks",
            "English: 35 marks",
            "General Knowledge: 30 marks"
        ),
        sectionsBn = listOf(
            "বাংলা / ঐচ্ছিক ভাষা: ৩৫ নম্বর",
            "ইংরেজি: ৩৫ নম্বর",
            "সাধারণ জ্ঞান: ৩০ নম্বর"
        ),
        subjects = listOf("Bangla", "English", "General Knowledge"),
        ruleNoteEn = "Verify final seat matrix and cutoff circulars on admission.cu.ac.bd before applying.",
        ruleNoteBn = "আবেদনের পূর্বে admission.cu.ac.bd থেকে চূড়ান্ত আসন ও শর্তাবলি যাচাই করুন।"
    ),
    CU_C(
        code = "CU_C",
        university = University.CU,
        titleEn = "CU C Unit",
        titleBn = "চবি সি ইউনিট",
        streamEn = "Business Administration",
        streamBn = "ব্যবসায় প্রশাসন",
        totalMarks = 100.0,
        mcqCount = 100,
        durationMinutes = 60,
        passMark = 40.0,
        negativePenalty = 0.25,
        sessionLabel = "2024–25 Pattern",
        sectionsEn = listOf(
            "English: 30 marks",
            "Analytical Skill: 30 marks",
            "Problem Solving: 20 marks",
            "Accounting / Business: 20 marks"
        ),
        sectionsBn = listOf(
            "ইংরেজি: ৩০ নম্বর",
            "অ্যানালিটিক্যাল স্কিল: ৩০ নম্বর",
            "প্রবলেম সলভিং: ২০ নম্বর",
            "হিসাববিজ্ঞান / ব্যবসায়: ২০ নম্বর"
        ),
        subjects = listOf("English", "Analytical Skill", "Accounting", "Management"),
        ruleNoteEn = "Standard MCQ rules: +1 correct, −0.25 wrong. Confirm latest circular on admission.cu.ac.bd.",
        ruleNoteBn = "সাধারণ নিয়ম: সঠিক +১, ভুল −০.২৫। সর্বশেষ বিজ্ঞপ্তি admission.cu.ac.bd-এ দেখুন।"
    ),
    GST_A(
        code = "GST_A",
        university = University.GST,
        titleEn = "GST A Unit",
        titleBn = "জিএসটি এ ইউনিট",
        streamEn = "Science",
        streamBn = "বিজ্ঞান",
        totalMarks = 100.0,
        mcqCount = 100,
        durationMinutes = 60,
        passMark = 30.0,
        negativePenalty = 0.25,
        sessionLabel = "2024–25 Pattern",
        sectionsEn = listOf(
            "Physics (Mandatory): 25 marks",
            "Chemistry (Mandatory): 25 marks",
            "Math / Biology (Choose 2 or 1+Lang): 50 marks"
        ),
        sectionsBn = listOf(
            "পদার্থবিজ্ঞান (বাধ্যতামূলক): ২৫ নম্বর",
            "রসায়ন (বাধ্যতামূলক): ২৫ নম্বর",
            "গণিত / জীববিজ্ঞান / ভাষা: ৫০ নম্বর"
        ),
        subjects = listOf("Physics", "Chemistry", "Mathematics", "Biology"),
        ruleNoteEn = "Standard GST cluster rule: 100 MCQ, 60 min, −0.25 penalty. Verify on gstadmission.ac.bd.",
        ruleNoteBn = "গুচ্ছ সাধারণ নিয়ম: ১০০ MCQ, ৬০ মিনিট, ভুল −০.২৫। চূড়ান্ত তথ্য gstadmission.ac.bd-এ।"
    ),
    GST_B(
        code = "GST_B",
        university = University.GST,
        titleEn = "GST B Unit",
        titleBn = "জিএসটি বি ইউনিট",
        streamEn = "Humanities",
        streamBn = "মানবিক",
        totalMarks = 100.0,
        mcqCount = 100,
        durationMinutes = 60,
        passMark = 30.0,
        negativePenalty = 0.25,
        sessionLabel = "2024–25 Pattern",
        sectionsEn = listOf(
            "Bangla: 35 marks",
            "English: 35 marks",
            "General Knowledge: 30 marks"
        ),
        sectionsBn = listOf(
            "বাংলা: ৩৫ নম্বর",
            "ইংরেজি: ৩৫ নম্বর",
            "সাধারণ জ্ঞান: ৩০ নম্বর"
        ),
        subjects = listOf("Bangla", "English", "General Knowledge"),
        ruleNoteEn = "Standard GST Humanities MCQ format. Confirm participating universities on gstadmission.ac.bd.",
        ruleNoteBn = "গুচ্ছ মানবিক বিভাগের আদর্শ MCQ বিন্যাস। অংশগ্রহণকারী বিশ্ববিদ্যালয় gstadmission.ac.bd-এ দেখুন।"
    ),
    GST_C(
        code = "GST_C",
        university = University.GST,
        titleEn = "GST C Unit",
        titleBn = "জিএসটি সি ইউনিট",
        streamEn = "Business Studies",
        streamBn = "ব্যবসায় শিক্ষা",
        totalMarks = 100.0,
        mcqCount = 100,
        durationMinutes = 60,
        passMark = 30.0,
        negativePenalty = 0.25,
        sessionLabel = "2024–25 Pattern",
        sectionsEn = listOf(
            "Accounting: 35 marks",
            "Business Org & Management: 35 marks",
            "Bangla: 15 marks",
            "English: 15 marks"
        ),
        sectionsBn = listOf(
            "হিসাববিজ্ঞান: ৩৫ নম্বর",
            "ব্যবসায় সংগঠন ও ব্যবস্থাপনা: ৩৫ নম্বর",
            "বাংলা: ১৫ নম্বর",
            "ইংরেজি: ১৫ নম্বর"
        ),
        subjects = listOf("Accounting", "Management", "Bangla", "English"),
        ruleNoteEn = "Standard GST Business format. Check calculator & syllabus notices on gstadmission.ac.bd.",
        ruleNoteBn = "গুচ্ছ ব্যবসায় শিক্ষা বিন্যাস। সিলেবাস ও ক্যালকুলেটর নির্দেশনা gstadmission.ac.bd-এ যাচাই করুন।"
    );

    companion object {
        fun fromCode(code: String?): AdmissionUnit? =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) }
    }
}

enum class ScanSourceType(val key: String, val labelEn: String, val labelBn: String) {
    ORIGINAL_4OPT("ORIGINAL_4OPT", "Original 4-Opt", "মূল ৪ অপশন"),
    Q_AND_A("Q_AND_A", "Q & Answer", "প্রশ্ন ও উত্তর"),
    INLINE_QA("INLINE_QA", "Inline Q—A", "এক লাইন Q—A"),
    TABLE_ROW("TABLE_ROW", "Table Row", "সারণি/টেবিল"),
    KEY_VALUE("KEY_VALUE", "Key-Value", "সংজ্ঞা/জোড়া"),
    FACT_PARAGRAPH("FACT_PARAGRAPH", "Fact / Date", "তথ্য/তারিখ")
}

data class QuestionItem(
    val id: String = UUID.randomUUID().toString(),
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val subject: String = "General Knowledge",
    val topic: String = "General",
    val difficulty: Difficulty = Difficulty.MEDIUM,
    val explanation: String = "",
    val isBookmarked: Boolean = false,
    val sourceLabel: String = "",
    val universityUnit: String = "",
    val examYear: String = "",
    val verificationLabel: VerificationLabel = VerificationLabel.USER_CREATED,
    val verificationNote: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

data class ValidationCheck(
    val index: Int,
    val titleEn: String,
    val titleBn: String,
    val passed: Boolean,
    val detailEn: String,
    val detailBn: String
)

data class ValidationReport(
    val checks: List<ValidationCheck>
) {
    val passedCount: Int get() = checks.count { it.passed }
    val allPassed: Boolean get() = checks.size == 6 && checks.all { it.passed }
}

data class DraftMcq(
    val id: String = UUID.randomUUID().toString(),
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val sourceType: ScanSourceType,
    val category: String = "UNKNOWN",
    val subject: String = "General Knowledge",
    val topic: String = "Scanned",
    val explanation: String = "",
    val isTimeSensitive: Boolean = false,
    val hasPenMarkWarning: Boolean = false,
    val hasPrintedAnswerKey: Boolean = true,
    val needsManual: Boolean = false,
    val isApproved: Boolean = false,
    val flagReasons: List<String> = emptyList(),
    val sourcePageLabel: String = "",
    val tablePeers: List<String> = emptyList(),
    val validationReport: ValidationReport
) {
    val isFlagged: Boolean
        get() = needsManual || isTimeSensitive || hasPenMarkWarning || !hasPrintedAnswerKey || !validationReport.allPassed

    val canSave: Boolean
        get() = options.size == 4 &&
            correctIndex in 0..3 &&
            options.all { it.isNotBlank() } &&
            options.map { it.trim().lowercase() }.distinct().size == 4 &&
            (!isFlagged || isApproved)
}

data class ScanPage(
    val id: String = UUID.randomUUID().toString(),
    val uriString: String,
    val label: String,
    val rotationDegrees: Int = 0,
    val enhanced: Boolean = false,
    val penMarksFilteredPercent: Float = 0f,
    val processedText: String = "",
    val isProcessing: Boolean = false,
    val error: String? = null
)

enum class ExamSource(val key: String) {
    FULL_BANK("full_bank"),
    BOOKMARKS("bookmarks"),
    ADMISSION_PACK("admission_pack"),
    RETRY_WRONG("retry_wrong")
}

data class ExamConfig(
    val title: String,
    val source: ExamSource = ExamSource.FULL_BANK,
    val selectedSubjects: Set<String> = emptySet(),
    val selectedTopics: Set<String> = emptySet(),
    val difficultyFilter: Difficulty? = null,
    val questionCount: Int = 10,
    val durationMinutes: Int = 15,
    val preferredTotalMarks: Double? = null,
    val correctMark: Double = 1.0,
    val wrongPenalty: Double = 0.25,
    val unansweredMark: Double = 0.0,
    val shuffleQuestions: Boolean = true,
    val universityUnit: String = "",
    val isPracticeMode: Boolean = false
) {
    val effectiveCorrectMark: Double
        get() = if (preferredTotalMarks != null && questionCount > 0) {
            preferredTotalMarks / questionCount.toDouble()
        } else {
            correctMark
        }

    val maxScore: Double
        get() = if (preferredTotalMarks != null && questionCount > 0) {
            preferredTotalMarks
        } else {
            correctMark * questionCount.toDouble()
        }
}

data class ExamDraft(
    val id: String = "active_exam_draft",
    val title: String,
    val questions: List<QuestionItem>,
    val answers: Map<String, Int>,
    val flaggedIds: Set<String>,
    val currentIndex: Int,
    val remainingSeconds: Long,
    val totalDurationSeconds: Long,
    val correctMark: Double,
    val wrongPenalty: Double,
    val unansweredMark: Double,
    val universityUnit: String = "",
    val isPracticeMode: Boolean = false,
    val savedAt: Long = System.currentTimeMillis()
)

data class ExamAnswerRecord(
    val questionId: String,
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val selectedIndex: Int?,
    val subject: String,
    val topic: String,
    val explanation: String,
    val universityUnit: String = "",
    val verificationLabel: VerificationLabel = VerificationLabel.USER_CREATED
)

data class ExamResult(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val completedAt: Long = System.currentTimeMillis(),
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
    val universityUnit: String = "",
    val autoSubmitted: Boolean = false,
    val records: List<ExamAnswerRecord>
)

data class AppSettings(
    val language: AppLanguage = AppLanguage.BN,
    val themeId: AppThemeId = AppThemeId.DARK_BABY_PINK,
    val defaultWrongPenalty: Double = 0.25
)

data class MockPreset(
    val id: String,
    val titleEn: String,
    val titleBn: String,
    val subtitleEn: String,
    val subtitleBn: String,
    val typeTag: String,
    val questionCount: Int,
    val durationMinutes: Int,
    val subjectFilter: String? = null,
    val yearFilter: String? = null
)

data class BackupPayload(
    val version: Int = 1,
    val exportedAt: Long = System.currentTimeMillis(),
    val settings: AppSettings,
    val questions: List<QuestionItem>,
    val examResults: List<ExamResult>
)
