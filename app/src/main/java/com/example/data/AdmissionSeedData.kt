package com.example.data

import com.example.model.AdmissionUnit
import com.example.model.Difficulty
import com.example.model.MockPreset
import com.example.model.QuestionItem
import com.example.model.VerificationLabel

object AdmissionSeedData {

    fun mockPresetsFor(unit: AdmissionUnit): List<MockPreset> = listOf(
        MockPreset(
            id = "${unit.code}_full",
            titleEn = "Full-Length Mock (${unit.titleEn})",
            titleBn = "পূর্ণাঙ্গ মক (${unit.titleBn})",
            subtitleEn = "Timed simulation following ${unit.sessionLabel}",
            subtitleBn = "${unit.sessionLabel} অনুসারে সময়বদ্ধ পরীক্ষা",
            typeTag = "FULL-LENGTH",
            questionCount = 12,
            durationMinutes = 15
        ),
        MockPreset(
            id = "${unit.code}_session",
            titleEn = "Session-Wise Model (${unit.sessionLabel})",
            titleBn = "সেশন ভিত্তিক মডেল (${unit.sessionLabel})",
            subtitleEn = "Weighted section distribution with −${unit.negativePenalty} penalty",
            subtitleBn = "বিভাগীয় বণ্টন ও −${unit.negativePenalty} নেগেটিভ মার্কিং",
            typeTag = "SESSION-WISE",
            questionCount = 10,
            durationMinutes = 12
        ),
        MockPreset(
            id = "${unit.code}_subject",
            titleEn = "Subject-Wise Drill (${unit.subjects.first()})",
            titleBn = "বিষয়ভিত্তিক অনুশীলন (${unit.subjects.first()})",
            subtitleEn = "Focused accuracy drill on core unit subject",
            subtitleBn = "মূল বিষয়ের ওপর নিবিড় অনুশীলন",
            typeTag = "SUBJECT-WISE",
            questionCount = 6,
            durationMinutes = 8,
            subjectFilter = unit.subjects.first()
        ),
        MockPreset(
            id = "${unit.code}_topic",
            titleEn = "Topic-Wise Quick Check",
            titleBn = "টপিক ভিত্তিক কুইক চেক",
            subtitleEn = "High-yield definitions, rules, and core concepts",
            subtitleBn = "গুরুত্বপূর্ণ সংজ্ঞা, নিয়ম ও মৌলিক ধারণা",
            typeTag = "TOPIC-WISE",
            questionCount = 5,
            durationMinutes = 6
        ),
        MockPreset(
            id = "${unit.code}_mixed",
            titleEn = "Mixed Practice Set",
            titleBn = "মিশ্র অনুশীলন সেট",
            subtitleEn = "Untimed shuffle mode with instant review",
            subtitleBn = "সময়সীমা ছাড়া এলোমেলো অনুশীলন",
            typeTag = "MIXED",
            questionCount = 8,
            durationMinutes = 20
        ),
        MockPreset(
            id = "${unit.code}_model_new",
            titleEn = "New Model Test",
            titleBn = "নতুন মডেল টেস্ট",
            subtitleEn = "Fresh pattern-aligned questions labeled PATTERN_MODEL",
            subtitleBn = "প্যাটার্ন অনুযায়ী নতুন প্রশ্ন (PATTERN_MODEL চিহ্নিত)",
            typeTag = "MODEL TEST",
            questionCount = 10,
            durationMinutes = 10
        )
    )

    val allUnitQuestions: List<QuestionItem> = buildList {
        // CU B Unit (Arts & Humanities) - Bangla, English, GK
        add(
            QuestionItem(
                id = "cu_b_1",
                question = "'সঞ্চিতা' কোন কবির কাব্যসংকলন?",
                options = listOf("কাজী নজরুল ইসলাম", "রবীন্দ্রনাথ ঠাকুর", "জসীমউদ্দীন", "জীবনানন্দ দাশ"),
                correctIndex = 0,
                subject = "Bangla",
                topic = "বাংলা সাহিত্য",
                difficulty = Difficulty.EASY,
                explanation = "'সঞ্চিতা' কাজী নজরুল ইসলামের এবং 'সঞ্চয়িতা' রবীন্দ্রনাথ ঠাকুরের কাব্যসংকলন।",
                sourceLabel = "CU B Pattern Model",
                universityUnit = AdmissionUnit.CU_B.code,
                examYear = "2024",
                verificationLabel = VerificationLabel.PATTERN_MODEL,
                verificationNote = "Syllabus-aligned literary fact labeled as PATTERN_MODEL (not claimed as a verbatim past paper scan)."
            )
        )
        add(
            QuestionItem(
                id = "cu_b_2",
                question = "'কবর' নাটকটি কোন ঐতিহাসিক প্রেক্ষাপটে রচিত?",
                options = listOf("১৯৫২ সালের ভাষা আন্দোলন", "১৯৭১ সালের মুক্তিযুদ্ধ", "১৯৬৯ সালের গণঅভ্যুত্থান", "১৯৪৭ সালের দেশভাগ"),
                correctIndex = 0,
                subject = "Bangla",
                topic = "বাংলা নাটক",
                difficulty = Difficulty.EASY,
                explanation = "মুনীর চৌধুরী ১৯৫২ সালের ভাষা আন্দোলনের প্রেক্ষাপটে 'কবর' নাটক রচনা করেন।",
                sourceLabel = "CU B Pattern Model",
                universityUnit = AdmissionUnit.CU_B.code,
                examYear = "2024",
                verificationLabel = VerificationLabel.PATTERN_MODEL,
                verificationNote = "Verified textbook fact aligned with CU B Unit Bangla syllabus."
            )
        )
        add(
            QuestionItem(
                id = "cu_b_3",
                question = "Choose the correct preposition: He is adept ___ solving complex problems.",
                options = listOf("at", "on", "to", "with"),
                correctIndex = 0,
                subject = "English",
                topic = "Preposition",
                difficulty = Difficulty.MEDIUM,
                explanation = "The standard collocation is 'adept at' doing something.",
                sourceLabel = "CU B Pattern Model",
                universityUnit = AdmissionUnit.CU_B.code,
                examYear = "2024",
                verificationLabel = VerificationLabel.PATTERN_MODEL,
                verificationNote = "Grammar model item matching CU B Unit English style."
            )
        )
        add(
            QuestionItem(
                id = "cu_b_4",
                question = "What is the synonym of 'Ephemeral'?",
                options = listOf("Short-lived", "Eternal", "Abundant", "Fragile"),
                correctIndex = 0,
                subject = "English",
                topic = "Vocabulary",
                difficulty = Difficulty.MEDIUM,
                explanation = "'Ephemeral' means lasting for a very short time.",
                sourceLabel = "CU B Pattern Model",
                universityUnit = AdmissionUnit.CU_B.code,
                examYear = "2023",
                verificationLabel = VerificationLabel.PATTERN_MODEL,
                verificationNote = "High-frequency vocabulary pattern model."
            )
        )
        add(
            QuestionItem(
                id = "cu_b_5",
                question = "বাংলাদেশের বৃহত্তম সমুদ্রবন্দর কোনটি?",
                options = listOf("চট্টগ্রাম বন্দর", "মোংলা বন্দর", "পায়রা বন্দর", "মাতারবাড়ী বন্দর"),
                correctIndex = 0,
                subject = "General Knowledge",
                topic = "বাংলাদেশ বিষয়াবলি",
                difficulty = Difficulty.EASY,
                explanation = "চট্টগ্রাম সমুদ্রবন্দর দেশের প্রাচীনতম ও বৃহত্তম সমুদ্রবন্দর।",
                sourceLabel = "CU B Static Fact",
                universityUnit = AdmissionUnit.CU_B.code,
                examYear = "2024",
                verificationLabel = VerificationLabel.VERIFIED_PAST,
                verificationNote = "Widely published recurring static admission fact; check official textbook for updates."
            )
        )
        add(
            QuestionItem(
                id = "cu_b_6",
                question = "বাংলাদেশের স্বাধীনতা দিবস কবে?",
                options = listOf("২৬ মার্চ", "১৬ ডিসেম্বর", "২১ ফেব্রুয়ারি", "৭ মার্চ"),
                correctIndex = 0,
                subject = "General Knowledge",
                topic = "মুক্তিযুদ্ধ",
                difficulty = Difficulty.EASY,
                explanation = "২৬ মার্চ বাংলাদেশের মহান স্বাধীনতা ও জাতীয় দিবস।",
                sourceLabel = "CU B Pattern Model",
                universityUnit = AdmissionUnit.CU_B.code,
                examYear = "2024",
                verificationLabel = VerificationLabel.PATTERN_MODEL,
                verificationNote = "Core historical date pattern item."
            )
        )

        // CU C Unit (Business Administration)
        add(
            QuestionItem(
                id = "cu_c_1",
                question = "Which accounting equation is always balanced?",
                options = listOf("Assets = Liabilities + Equity", "Assets + Liabilities = Equity", "Revenue = Assets − Expenses", "Equity = Liabilities + Cash"),
                correctIndex = 0,
                subject = "Accounting",
                topic = "Accounting Equation",
                difficulty = Difficulty.EASY,
                explanation = "The fundamental accounting equation is Assets = Liabilities + Owner's Equity.",
                sourceLabel = "CU C Pattern Model",
                universityUnit = AdmissionUnit.CU_C.code,
                examYear = "2024",
                verificationLabel = VerificationLabel.PATTERN_MODEL,
                verificationNote = "Core accounting principle matching CU C Unit syllabus."
            )
        )
        add(
            QuestionItem(
                id = "cu_c_2",
                question = "If all roses are flowers and some flowers fade quickly, which statement MUST be true?",
                options = listOf("None of the choices can be concluded with certainty", "All roses fade quickly", "Some roses fade quickly", "No flowers are roses"),
                correctIndex = 0,
                subject = "Analytical Skill",
                topic = "Syllogism",
                difficulty = Difficulty.HARD,
                explanation = "The 'some flowers' that fade quickly may not overlap with 'all roses'.",
                sourceLabel = "CU C Pattern Model",
                universityUnit = AdmissionUnit.CU_C.code,
                examYear = "2024",
                verificationLabel = VerificationLabel.PATTERN_MODEL,
                verificationNote = "Analytical reasoning pattern model."
            )
        )
        add(
            QuestionItem(
                id = "cu_c_3",
                question = "Identify the correctly spelled word:",
                options = listOf("Accommodation", "Accomodation", "Acommodation", "Acomodation"),
                correctIndex = 0,
                subject = "English",
                topic = "Spelling",
                difficulty = Difficulty.EASY,
                explanation = "'Accommodation' has double 'c' and double 'm'.",
                sourceLabel = "CU C Pattern Model",
                universityUnit = AdmissionUnit.CU_C.code,
                examYear = "2023",
                verificationLabel = VerificationLabel.PATTERN_MODEL,
                verificationNote = "Standard admission spelling pattern."
            )
        )
        add(
            QuestionItem(
                id = "cu_c_4",
                question = "ব্যবস্থাপনার প্রধান কাজগুলোর মধ্যে প্রথম ধাপ কোনটি?",
                options = listOf("পরিকল্পনা (Planning)", "সংগঠন (Organizing)", "নির্দেশনা (Directing)", "নিয়ন্ত্রণ (Controlling)"),
                correctIndex = 0,
                subject = "Management",
                topic = "ব্যবস্থাপনার কার্যাবলি",
                difficulty = Difficulty.EASY,
                explanation = "ব্যবস্থাপনার প্রথম ও ভিত্তিমূলক কাজ হলো পরিকল্পনা।",
                sourceLabel = "CU C Pattern Model",
                universityUnit = AdmissionUnit.CU_C.code,
                examYear = "2024",
                verificationLabel = VerificationLabel.PATTERN_MODEL,
                verificationNote = "Standard HSC Business Org textbook concept."
            )
        )
        add(
            QuestionItem(
                id = "cu_c_5",
                question = "A watch is sold at 20% profit for 240 BDT. What was its cost price?",
                options = listOf("200 BDT", "192 BDT", "210 BDT", "180 BDT"),
                correctIndex = 0,
                subject = "Analytical Skill",
                topic = "Profit & Loss",
                difficulty = Difficulty.MEDIUM,
                explanation = "Cost Price = 240 / 1.20 = 200 BDT.",
                sourceLabel = "CU C Pattern Model",
                universityUnit = AdmissionUnit.CU_C.code,
                examYear = "2024",
                verificationLabel = VerificationLabel.PATTERN_MODEL,
                verificationNote = "Quantitative problem-solving model."
            )
        )

        // GST A Unit (Science)
        add(
            QuestionItem(
                id = "gst_a_1",
                question = "What is the SI unit of Force?",
                options = listOf("Newton", "Joule", "Watt", "Pascal"),
                correctIndex = 0,
                subject = "Physics",
                topic = "Units & Dimensions",
                difficulty = Difficulty.EASY,
                explanation = "Force = mass × acceleration (kg·m/s²), defined as 1 Newton (N).",
                sourceLabel = "GST A Pattern Model",
                universityUnit = AdmissionUnit.GST_A.code,
                examYear = "2024",
                verificationLabel = VerificationLabel.VERIFIED_PAST,
                verificationNote = "Fundamental SI unit concept verified across HSC Physics texts."
            )
        )
        add(
            QuestionItem(
                id = "gst_a_2",
                question = "Which element has the atomic number 6?",
                options = listOf("Carbon", "Nitrogen", "Oxygen", "Boron"),
                correctIndex = 0,
                subject = "Chemistry",
                topic = "Periodic Table",
                difficulty = Difficulty.EASY,
                explanation = "Carbon (C) has atomic number 6 in the periodic table.",
                sourceLabel = "GST A Pattern Model",
                universityUnit = AdmissionUnit.GST_A.code,
                examYear = "2024",
                verificationLabel = VerificationLabel.PATTERN_MODEL,
                verificationNote = "Static chemistry reference fact."
            )
        )
        add(
            QuestionItem(
                id = "gst_a_3",
                question = "What is the derivative of sin(x) with respect to x?",
                options = listOf("cos(x)", "−cos(x)", "−sin(x)", "tan(x)"),
                correctIndex = 0,
                subject = "Mathematics",
                topic = "Calculus",
                difficulty = Difficulty.EASY,
                explanation = "d/dx [sin(x)] = cos(x).",
                sourceLabel = "GST A Pattern Model",
                universityUnit = AdmissionUnit.GST_A.code,
                examYear = "2023",
                verificationLabel = VerificationLabel.PATTERN_MODEL,
                verificationNote = "Standard calculus identity."
            )
        )
        add(
            QuestionItem(
                id = "gst_a_4",
                question = "Which organelle is known as the powerhouse of the cell?",
                options = listOf("Mitochondria", "Ribosome", "Golgi apparatus", "Lysosome"),
                correctIndex = 0,
                subject = "Biology",
                topic = "Cell Biology",
                difficulty = Difficulty.EASY,
                explanation = "Mitochondria generate most of the cell's supply of ATP.",
                sourceLabel = "GST A Pattern Model",
                universityUnit = AdmissionUnit.GST_A.code,
                examYear = "2024",
                verificationLabel = VerificationLabel.PATTERN_MODEL,
                verificationNote = "Core cell biology textbook fact."
            )
        )
        add(
            QuestionItem(
                id = "gst_a_5",
                question = "What is the pH of pure water at 25°C?",
                options = listOf("7", "5", "9", "1"),
                correctIndex = 0,
                subject = "Chemistry",
                topic = "Acid-Base",
                difficulty = Difficulty.EASY,
                explanation = "Pure neutral water at 25°C has [H⁺] = 10⁻⁷ M, so pH = 7.",
                sourceLabel = "GST A Pattern Model",
                universityUnit = AdmissionUnit.GST_A.code,
                examYear = "2024",
                verificationLabel = VerificationLabel.PATTERN_MODEL,
                verificationNote = "Standard HSC Chemistry fact."
            )
        )
        add(
            QuestionItem(
                id = "gst_a_6",
                question = "SI unit of electric potential difference is:",
                options = listOf("Volt", "Ampere", "Ohm", "Coulomb"),
                correctIndex = 0,
                subject = "Physics",
                topic = "Electrostatics",
                difficulty = Difficulty.EASY,
                explanation = "Potential difference (V = W/q) is measured in Volts.",
                sourceLabel = "GST A Pattern Model",
                universityUnit = AdmissionUnit.GST_A.code,
                examYear = "2023",
                verificationLabel = VerificationLabel.PATTERN_MODEL,
                verificationNote = "Standard SI unit model."
            )
        )

        // GST B Unit (Humanities)
        add(
            QuestionItem(
                id = "gst_b_1",
                question = "বাংলাদেশের জাতীয় কবির নাম কী?",
                options = listOf("কাজী নজরুল ইসলাম", "রবীন্দ্রনাথ ঠাকুর", "মাইকেল মধুসূদন দত্ত", "শামসুর রাহমান"),
                correctIndex = 0,
                subject = "Bangla",
                topic = "বাংলা সাহিত্য",
                difficulty = Difficulty.EASY,
                explanation = "বিদ্রোহী কবি কাজী নজরুল ইসলাম বাংলাদেশের জাতীয় কবি।",
                sourceLabel = "GST B Pattern Model",
                universityUnit = AdmissionUnit.GST_B.code,
                examYear = "2024",
                verificationLabel = VerificationLabel.PATTERN_MODEL,
                verificationNote = "Core literature fact aligned with GST B Unit."
            )
        )
        add(
            QuestionItem(
                id = "gst_b_2",
                question = "পদ্মা নদীর উৎপত্তিস্থল কোন হিমবাহ?",
                options = listOf("গঙ্গোত্রী হিমবাহ", "সিয়াচেন হিমবাহ", "চেমাযুংদুং হিমবাহ", "লুসাই পাহাড়"),
                correctIndex = 0,
                subject = "General Knowledge",
                topic = "নদ-নদী",
                difficulty = Difficulty.MEDIUM,
                explanation = "গঙ্গা (বাংলাদেশে পদ্মা) নদীর উৎপত্তিস্থল হিমালয়ের গঙ্গোত্রী হিমবাহ।",
                sourceLabel = "GST B Static Fact",
                universityUnit = AdmissionUnit.GST_B.code,
                examYear = "2024",
                verificationLabel = VerificationLabel.VERIFIED_PAST,
                verificationNote = "Static geographical fact commonly tested in GST Humanities."
            )
        )
        add(
            QuestionItem(
                id = "gst_b_3",
                question = "Select the passive form: 'They built the bridge in 2022.'",
                options = listOf("The bridge was built by them in 2022.", "The bridge is built by them in 2022.", "The bridge had been built in 2022.", "The bridge was building by them."),
                correctIndex = 0,
                subject = "English",
                topic = "Voice Change",
                difficulty = Difficulty.EASY,
                explanation = "Simple past active converts to 'was/were + past participle'.",
                sourceLabel = "GST B Pattern Model",
                universityUnit = AdmissionUnit.GST_B.code,
                examYear = "2024",
                verificationLabel = VerificationLabel.PATTERN_MODEL,
                verificationNote = "Grammar pattern model."
            )
        )
        add(
            QuestionItem(
                id = "gst_b_4",
                question = "জাতিসংঘ প্রতিষ্ঠিত হয় কোন সালে?",
                options = listOf("১৯৪৫", "১৯১৯", "১৯৪৮", "১৯৫২"),
                correctIndex = 0,
                subject = "General Knowledge",
                topic = "আন্তর্জাতিক সংস্থা",
                difficulty = Difficulty.EASY,
                explanation = "দ্বিতীয় বিশ্বযুদ্ধের পর ২৪ অক্টোবর ১৯৪৫ সালে জাতিসংঘ প্রতিষ্ঠিত হয়।",
                sourceLabel = "GST B Pattern Model",
                universityUnit = AdmissionUnit.GST_B.code,
                examYear = "2023",
                verificationLabel = VerificationLabel.PATTERN_MODEL,
                verificationNote = "Verified historical founding year."
            )
        )

        // GST C Unit (Business Studies)
        add(
            QuestionItem(
                id = "gst_c_1",
                question = "দু'তরফা দাখিলা পদ্ধতির জনক কে?",
                options = listOf("লুকা প্যাসিওলি", "অ্যাডাম স্মিথ", "হেনরি ফেয়ল", "এফ. ডব্লিউ. টেলর"),
                correctIndex = 0,
                subject = "Accounting",
                topic = "হিসাববিজ্ঞানের ইতিহাস",
                difficulty = Difficulty.EASY,
                explanation = "ইতালীয় গণিতবিদ লুকা প্যাসিওলি ১৪৯৪ সালে দু'তরফা দাখিলা পদ্ধতি প্রকাশ করেন।",
                sourceLabel = "GST C Pattern Model",
                universityUnit = AdmissionUnit.GST_C.code,
                examYear = "2024",
                verificationLabel = VerificationLabel.VERIFIED_PAST,
                verificationNote = "Classic accounting history fact."
            )
        )
        add(
            QuestionItem(
                id = "gst_c_2",
                question = "আধুনিক ব্যবস্থাপনার জনক হিসেবে কে পরিচিত?",
                options = listOf("হেনরি ফেয়ল", "লুকা প্যাসিওলি", "কার্ল মার্ক্স", "জন মেইনার্ড কেইনস"),
                correctIndex = 0,
                subject = "Management",
                topic = "ব্যবস্থাপনা নীতি",
                difficulty = Difficulty.EASY,
                explanation = "হেনরি ফেয়ল আধুনিক বা প্রশাসনিক ব্যবস্থাপনার জনক এবং ১৪টি নীতি প্রবর্তন করেন।",
                sourceLabel = "GST C Pattern Model",
                universityUnit = AdmissionUnit.GST_C.code,
                examYear = "2024",
                verificationLabel = VerificationLabel.PATTERN_MODEL,
                verificationNote = "Standard HSC Management textbook concept."
            )
        )
        add(
            QuestionItem(
                id = "gst_c_3",
                question = "অংশীদারি ব্যবসায় গঠনের মূল ভিত্তি কোনটি?",
                options = listOf("চুক্তি", "নিবন্ধন", "মূলধন", "বিশ্বাস"),
                correctIndex = 0,
                subject = "Management",
                topic = "অংশীদারি ব্যবসায়",
                difficulty = Difficulty.EASY,
                explanation = "১৯৩২ সালের অংশীদারি আইন অনুযায়ী চুক্তিই অংশীদারি ব্যবসায়ের মূল ভিত্তি।",
                sourceLabel = "GST C Pattern Model",
                universityUnit = AdmissionUnit.GST_C.code,
                examYear = "2024",
                verificationLabel = VerificationLabel.PATTERN_MODEL,
                verificationNote = "Core legal principle in Business Organization."
            )
        )
        add(
            QuestionItem(
                id = "gst_c_4",
                question = "কোন হিসাবটি বছর শেষে বন্ধ করে দেওয়া হয়?",
                options = listOf("নামিক হিসাব (আয়-ব্যয়)", "সম্পত্তি হিসাব", "দায় হিসাব", "মূলধন হিসাব"),
                correctIndex = 0,
                subject = "Accounting",
                topic = "হিসাবচক্র",
                difficulty = Difficulty.MEDIUM,
                explanation = "আয় ও ব্যয় হিসাব (নামিক হিসাব) বছর শেষে সমাপনী দাখিলার মাধ্যমে বন্ধ করা হয়।",
                sourceLabel = "GST C Pattern Model",
                universityUnit = AdmissionUnit.GST_C.code,
                examYear = "2023",
                verificationLabel = VerificationLabel.PATTERN_MODEL,
                verificationNote = "Standard accounting cycle rule."
            )
        )
    }

    fun starterSamplePack(): List<QuestionItem> = allUnitQuestions.take(12)

    fun questionsForUnit(unit: AdmissionUnit): List<QuestionItem> =
        allUnitQuestions.filter { it.universityUnit == unit.code }

    val allFormatScannerExample: String = """
1. Which planet is known as the Red Planet?
A) Mars
B) Venus
C) Jupiter
D) Saturn
Answer: A

2. Capital of Japan?
Ans: Tokyo

3. Largest river in Bangladesh — Meghna

| Country | Capital |
| France | Paris |
| Germany | Berlin |
| Italy | Rome |
| Spain | Madrid |

Newton: SI unit of force.

In 1952, the Bengali Language Movement reached its historic climax on 21 February.
Bangladesh's current GDP growth forecast for 2026 is estimated by economists.
    """.trimIndent()
}
