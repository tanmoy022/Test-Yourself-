package com.example.engine

import com.example.model.DraftMcq
import com.example.model.ScanSourceType
import com.example.model.ValidationCheck
import com.example.model.ValidationReport
import java.util.Locale
import java.util.UUID
import kotlin.random.Random

object SmartMcqEngine {

    private data class CategoryPool(
        val id: String,
        val keywords: List<String>,
        val valuesEn: List<String>,
        val valuesBn: List<String>
    )

    // Strict 13 bilingual distractor categories — never mix unrelated categories
    private val categoryPools: List<CategoryPool> = listOf(
        CategoryPool(
            id = "SEAPORT",
            keywords = listOf("seaport", "port", "বন্দর", "সমুদ্রবন্দর"),
            valuesEn = listOf("Chattogram Port", "Mongla Port", "Payra Port", "Matarbari Port", "Port of Singapore", "Port of Rotterdam", "Port of Colombo", "Mumbai Port"),
            valuesBn = listOf("চট্টগ্রাম বন্দর", "মোংলা বন্দর", "পায়রা বন্দর", "মাতারবাড়ী বন্দর", "সিঙ্গাপুর বন্দর", "কলম্বো বন্দর", "মুম্বাই বন্দর", "চেন্নাই বন্দর")
        ),
        CategoryPool(
            id = "RIVER",
            keywords = listOf("river", "নদী", "নদ"),
            valuesEn = listOf("Padma", "Meghna", "Jamuna", "Brahmaputra", "Karnaphuli", "Nile", "Amazon", "Ganges", "Yangtze", "Danube"),
            valuesBn = listOf("পদ্মা", "মেঘনা", "যমুনা", "ব্রহ্মপুত্র", "কর্ণফুলী", "সুরমা", "তিস্তা", "নীল নদ", "আমাজন", "গঙ্গা")
        ),
        CategoryPool(
            id = "CAPITAL",
            keywords = listOf("capital", "রাজধানী"),
            valuesEn = listOf("Dhaka", "Tokyo", "Paris", "Berlin", "Rome", "Madrid", "London", "Canberra", "Ottawa", "Bangkok", "Jakarta", "Seoul", "New Delhi", "Beijing"),
            valuesBn = listOf("ঢাকা", "টোকিও", "প্যারিস", "বার্লিন", "রোম", "মাদ্রিদ", "লন্ডন", "ক্যানবেরা", "অটোয়া", "ব্যাংকক", "নয়াদিল্লি", "বেইজিং", "সিউল")
        ),
        CategoryPool(
            id = "COUNTRY",
            keywords = listOf("country", "nation", "দেশ", "রাষ্ট্র"),
            valuesEn = listOf("Bangladesh", "Japan", "France", "Germany", "Italy", "Spain", "India", "Brazil", "Canada", "Australia", "Egypt", "Norway"),
            valuesBn = listOf("বাংলাদেশ", "জাপান", "ফ্রান্স", "জার্মানি", "ইতালি", "স্পেন", "ভারত", "ব্রাজিল", "কানাডা", "অস্ট্রেলিয়া", "মিশর", "নরওয়ে")
        ),
        CategoryPool(
            id = "SCIENTIST",
            keywords = listOf("scientist", "inventor", "physicist", "chemist", "বিজ্ঞানী", "আবিষ্কারক", "জনক"),
            valuesEn = listOf("Isaac Newton", "Albert Einstein", "Galileo Galilei", "Marie Curie", "Michael Faraday", "Nikola Tesla", "Louis Pasteur", "Jagadish Chandra Bose"),
            valuesBn = listOf("আইজ্যাক নিউটন", "আলবার্ট আইনস্টাইন", "গ্যালিলিও গ্যালিলি", "মেরি কুরি", "মাইকেল ফ্যারাডে", "লুই পাস্তুর", "জগদীশ চন্দ্র বসু", "সত্যেন্দ্রনাথ বসু")
        ),
        CategoryPool(
            id = "ANIMAL",
            keywords = listOf("animal", "mammal", "bird", "প্রাণী", "পাখি", "জীব"),
            valuesEn = listOf("Royal Bengal Tiger", "Asian Elephant", "Blue Whale", "Cheetah", "Snow Leopard", "Doel", "Penguin", "Dolphin"),
            valuesBn = listOf("রয়েল বেঙ্গল টাইগার", "এশীয় হাতি", "নীল তিমি", "চিতা", "দোয়েল", "ময়ূর", "ডলফিন", "পেঙ্গুইন")
        ),
        CategoryPool(
            id = "PLANET",
            keywords = listOf("planet", "গ্রহ", "solar system", "সৌরজগৎ"),
            valuesEn = listOf("Mercury", "Venus", "Earth", "Mars", "Jupiter", "Saturn", "Uranus", "Neptune"),
            valuesBn = listOf("বুধ", "শুক্র", "পৃথিবী", "মঙ্গল", "বৃহস্পতি", "শনি", "ইউরেনাস", "নেপচুন")
        ),
        CategoryPool(
            id = "ELEMENT",
            keywords = listOf("element", "atom", "periodic", "মৌল", "পরমাণু", "প্রতীক"),
            valuesEn = listOf("Hydrogen", "Helium", "Carbon", "Nitrogen", "Oxygen", "Sodium", "Iron", "Copper", "Gold", "Silver", "Boron"),
            valuesBn = listOf("হাইড্রোজেন", "হিলিয়াম", "কার্বন", "নাইট্রোজেন", "অক্সিজেন", "সোডিয়াম", "লোহা", "তামা", "সোনা", "রুপা")
        ),
        CategoryPool(
            id = "SI_UNIT",
            keywords = listOf("si unit", "unit of", "একক"),
            valuesEn = listOf("Newton", "Joule", "Watt", "Pascal", "Volt", "Ampere", "Ohm", "Coulomb", "Kelvin", "Hertz"),
            valuesBn = listOf("নিউটন", "জুল", "ওয়াট", "প্যাসকেল", "ভোল্ট", "অ্যাম্পিয়ার", "ওহম", "কুলম্ব", "কেলভিন", "হার্টজ")
        ),
        CategoryPool(
            id = "LITERATURE_AUTHOR",
            keywords = listOf("author", "poet", "writer", "novel", "poem", "কবি", "লেখক", "উপন্যাস", "কাব্য", "নাটক"),
            valuesEn = listOf("Kazi Nazrul Islam", "Rabindranath Tagore", "Jasimuddin", "Jibanananda Das", "William Shakespeare", "Charles Dickens", "George Orwell", "Begum Rokeya"),
            valuesBn = listOf("কাজী নজরুল ইসলাম", "রবীন্দ্রনাথ ঠাকুর", "জসীমউদ্দীন", "জীবনানন্দ দাশ", "মুনীর চৌধুরী", "বেগম রোকেয়া", "শামসুর রাহমান", "মাইকেল মধুসূদন দত্ত")
        ),
        CategoryPool(
            id = "HISTORICAL_EVENT",
            keywords = listOf("movement", "war", "revolution", "independence", "treaty", "আন্দোলন", "মুক্তিযুদ্ধ", "অভ্যুত্থান", "চুক্তি", "বিপ্লব"),
            valuesEn = listOf("Language Movement 1952", "Liberation War 1971", "Mass Uprising 1969", "Six-Point Movement 1966", "Partition of Bengal 1947", "Industrial Revolution"),
            valuesBn = listOf("১৯৫২ সালের ভাষা আন্দোলন", "১৯৭১ সালের মুক্তিযুদ্ধ", "১৯৬৯ সালের গণঅভ্যুত্থান", "১৯৬৬ সালের ছয় দফা", "১৯৪৭ সালের দেশভাগ", "১৯৭০ সালের সাধারণ নির্বাচন")
        ),
        CategoryPool(
            id = "YEAR",
            keywords = listOf("year", "when", "sal", "সাল", "কবে", "কত সালে", "কোন সালে"),
            valuesEn = listOf("1945", "1947", "1952", "1966", "1969", "1971", "1972", "1991"),
            valuesBn = listOf("১৯৪৫", "১৯৪৭", "১৯৫২", "১৯৬৬", "১৯৬৯", "১৯৭১", "১৯৭২", "১৯৯১")
        ),
        CategoryPool(
            id = "NUMERIC_MATH",
            keywords = listOf("value", "sum", "count", "percent", "number", "ph", "মান", "সংখ্যা", "শতাংশ", "কত"),
            valuesEn = emptyList(),
            valuesBn = emptyList()
        )
    )

    private val timeSensitiveRegex = Regex(
        """\b(population|budget|gdp|ranking|rank|current|latest|president|prime\s+minister|incumbent|2024|2025|2026|forecast|estimated)\b|(জনসংখ্যা|বাজেট|জিডিপি|র‍্যাংকিং|বর্তমান|সর্বশেষ|রাষ্ট্রপতি|প্রধানমন্ত্রী|২০২৪|২০২৫|২০২৬)""",
        RegexOption.IGNORE_CASE
    )

    private val fullOptionStartRegex = Regex("""^\s*(?:\(?([A-Da-dকখগঘ])[\).:\]]|\b([A-Da-dকখগঘ])\s+)(.+)$""")
    private val answerLineRegex = Regex("""^\s*(?:ans(?:wer)?|correct\s*answer|key|উত্তর|সঠিক\s*উত্তর)\s*[:\-–—=]\s*(.+)$""", RegexOption.IGNORE_CASE)
    private val questionNumberPrefixRegex = Regex("""^\s*(?:Q\.?\s*)?[0-9০-৯]{1,3}[\).:\-]\s*""")
    private val inlineQaRegex = Regex("""^(.{8,}?)\s*[—–]\s*(.{1,60})$""")
    private val keyValueRegex = Regex("""^([A-Za-z\u0980-\u09FF][A-Za-z0-9\u0980-\u09FF\s()'\-]{1,42}):\s+(.{3,100})$""")
    private val yearRegex = Regex("""\b(1[5-9]\d{2}|20\d{2})\b|([১-২][০-৯]{3})""")
    private val numberRegex = Regex("""^[\-+]?\d+(?:\.\d+)?$""")

    fun parseTextToDrafts(
        rawText: String,
        sourcePageLabel: String = "Manual / OCR",
        penMarksFilteredPercent: Float = 0f,
        defaultSubject: String = "General Knowledge"
    ): List<DraftMcq> {
        val normalized = rawText.replace("\r\n", "\n").replace("\r", "\n")
        val lines = normalized.lines().map { it.trimEnd() }
        val penMarkWarning = penMarksFilteredPercent >= 0.8f
        val drafts = mutableListOf<DraftMcq>()

        // 1. Parse Tables first (pipe-delimited, tab-delimited, or wide-spaced columns)
        val tableConsumedIndices = mutableSetOf<Int>()
        drafts += parseTables(lines, tableConsumedIndices, sourcePageLabel, penMarkWarning, defaultSubject)

        // 2. Parse remaining lines sequentially
        var i = 0
        while (i < lines.size) {
            if (i in tableConsumedIndices) {
                i++
                continue
            }
            val line = lines[i].trim()
            if (line.isBlank()) {
                i++
                continue
            }

            // Skip standalone table separator lines
            if (line.matches(Regex("""^[\|\-\s:+]+$"""))) {
                i++
                continue
            }

            // Format 1: Full 4-option MCQ block
            val maybeOptionsStart = i + 1
            val collectedOptions = mutableListOf<Pair<String, String>>()
            var j = maybeOptionsStart
            var printedAnswerLine: String? = null

            while (j < lines.size && j !in tableConsumedIndices) {
                val sub = lines[j].trim()
                if (sub.isBlank()) {
                    if (collectedOptions.size >= 4) break
                    j++
                    continue
                }
                val optMatch = fullOptionStartRegex.find(sub)
                if (optMatch != null && collectedOptions.size < 4) {
                    val marker = (optMatch.groupValues[1].ifEmpty { optMatch.groupValues[2] }).uppercase()
                    val text = optMatch.groupValues[3].trim()
                    collectedOptions += marker to text
                    j++
                    continue
                }
                val ansMatch = answerLineRegex.find(sub)
                if (ansMatch != null && collectedOptions.size >= 2) {
                    printedAnswerLine = ansMatch.groupValues[1].trim()
                    j++
                    break
                }
                break
            }

            if (collectedOptions.size == 4) {
                val cleanQuestion = line.replace(questionNumberPrefixRegex, "").trim()
                val rawOptions = collectedOptions.map { it.second }
                val answerIdx = resolveOptionAnswerIndex(printedAnswerLine, collectedOptions)
                val hasKey = answerIdx != null
                val chosenIdx = answerIdx ?: 0
                val category = detectCategory(cleanQuestion, rawOptions[chosenIdx])
                val isTimeSens = isTimeSensitive(cleanQuestion + " " + rawOptions.joinToString(" "))
                val flags = mutableListOf<String>()
                if (!hasKey) flags += "No printed answer key found — please select the right option."
                if (penMarkWarning) flags += "Pen/highlighter marks detected (ignored during parsing; verify key)."
                if (isTimeSens) flags += "Time-sensitive fact detected — verify against latest source."

                val draft = buildDraft(
                    question = cleanQuestion,
                    options = rawOptions,
                    correctIndex = chosenIdx,
                    sourceType = ScanSourceType.ORIGINAL_4OPT,
                    category = category,
                    subject = inferSubject(cleanQuestion, defaultSubject),
                    isTimeSensitive = isTimeSens,
                    hasPenMarkWarning = penMarkWarning,
                    hasPrintedAnswerKey = hasKey,
                    needsManual = !hasKey,
                    flagReasons = flags,
                    sourcePageLabel = sourcePageLabel
                )
                drafts += draft
                i = j
                continue
            }

            // Format 2: Question + separate Answer line (Ans:, Answer:, উত্তর:, সঠিক উত্তর:)
            if (i + 1 < lines.size && (i + 1) !in tableConsumedIndices) {
                val nextLine = lines[i + 1].trim()
                val ansMatch = answerLineRegex.find(nextLine)
                if (ansMatch != null) {
                    val cleanQ = line.replace(questionNumberPrefixRegex, "").trim()
                    val ansText = ansMatch.groupValues[1].trim()
                    drafts += createGeneratedDraft(
                        question = cleanQ,
                        answer = ansText,
                        sourceType = ScanSourceType.Q_AND_A,
                        sourcePageLabel = sourcePageLabel,
                        penMarkWarning = penMarkWarning,
                        defaultSubject = defaultSubject
                    )
                    i += 2
                    continue
                }
            }

            // Format 3: Inline Q — A
            val inlineMatch = inlineQaRegex.find(line)
            if (inlineMatch != null) {
                val qPart = inlineMatch.groupValues[1].replace(questionNumberPrefixRegex, "").trim()
                val aPart = inlineMatch.groupValues[2].trim().trimEnd('.')
                if (qPart.length >= 6 && aPart.isNotBlank()) {
                    drafts += createGeneratedDraft(
                        question = if (qPart.endsWith("?")) qPart else "$qPart?",
                        answer = aPart,
                        sourceType = ScanSourceType.INLINE_QA,
                        sourcePageLabel = sourcePageLabel,
                        penMarkWarning = penMarkWarning,
                        defaultSubject = defaultSubject
                    )
                    i++
                    continue
                }
            }

            // Format 5: Key-Value / Definition (Term: Value)
            val kvMatch = keyValueRegex.find(line)
            if (kvMatch != null && !line.startsWith("http", ignoreCase = true) && !answerLineRegex.containsMatchIn(line)) {
                val term = kvMatch.groupValues[1].replace(questionNumberPrefixRegex, "").trim()
                val value = kvMatch.groupValues[2].trim().trimEnd('.')
                if (term.length in 2..40 && value.length in 2..90) {
                    val qText = if (containsBengali(term + value)) {
                        "'$term' বলতে কী বোঝায় / এর পরিচয় কী?"
                    } else {
                        "What is '$term'?"
                    }
                    drafts += createGeneratedDraft(
                        question = qText,
                        answer = value,
                        sourceType = ScanSourceType.KEY_VALUE,
                        sourcePageLabel = sourcePageLabel,
                        penMarkWarning = penMarkWarning,
                        defaultSubject = defaultSubject
                    )
                    i++
                    continue
                }
            }

            // Format 6: Factual paragraph / historical date sentence
            if (line.length >= 25 && (yearRegex.containsMatchIn(line) || line.contains("is known as", ignoreCase = true) || line.contains("পরিচিত") || line.contains("সালের"))) {
                val yearMatch = yearRegex.find(line)
                if (yearMatch != null) {
                    val year = yearMatch.value
                    val redacted = line.replaceFirst(year, "____").trim()
                    val qText = if (containsBengali(line)) {
                        "সঠিক সাল নির্বাচন করুন: $redacted"
                    } else {
                        "Identify the correct year: $redacted"
                    }
                    drafts += createGeneratedDraft(
                        question = qText,
                        answer = year,
                        sourceType = ScanSourceType.FACT_PARAGRAPH,
                        sourcePageLabel = sourcePageLabel,
                        penMarkWarning = penMarkWarning,
                        defaultSubject = defaultSubject,
                        forcedCategory = "YEAR",
                        fullContextText = line
                    )
                } else {
                    val isTimeSens = isTimeSensitive(line)
                    val flags = mutableListOf<String>()
                    if (isTimeSens) flags += "Time-sensitive statement — verify current accuracy."
                    if (penMarkWarning) flags += "Pen marks filtered on source page."
                    flags += "Auto-extracted factual sentence — review question & distractors."
                    drafts += buildDraft(
                        question = line.trimEnd('.') + "?",
                        options = listOf("", "", "", ""),
                        correctIndex = 0,
                        sourceType = ScanSourceType.FACT_PARAGRAPH,
                        category = "UNKNOWN",
                        subject = inferSubject(line, defaultSubject),
                        isTimeSensitive = isTimeSens,
                        hasPenMarkWarning = penMarkWarning,
                        hasPrintedAnswerKey = true,
                        needsManual = true,
                        flagReasons = flags,
                        sourcePageLabel = sourcePageLabel
                    )
                }
            }

            i++
        }

        return drafts
    }

    private fun parseTables(
        lines: List<String>,
        consumed: MutableSet<Int>,
        sourcePageLabel: String,
        penMarkWarning: Boolean,
        defaultSubject: String
    ): List<DraftMcq> {
        val result = mutableListOf<DraftMcq>()
        var idx = 0
        while (idx < lines.size) {
            val rowCells = splitTableRow(lines[idx])
            if (rowCells.size >= 2) {
                val localConsumed = mutableListOf<Int>()
                val rows = mutableListOf<List<String>>()
                while (idx < lines.size) {
                    val trimmed = lines[idx].trim()
                    if (trimmed.matches(Regex("""^[\|\-\s:+]+$"""))) {
                        localConsumed += idx
                        idx++
                        continue
                    }
                    val cells = splitTableRow(lines[idx])
                    if (cells.size >= 2) {
                        rows += cells
                        localConsumed += idx
                        idx++
                    } else {
                        break
                    }
                }
                if (rows.size >= 2) {
                    val header = rows.first()
                    val dataRows = rows.drop(1)
                    if (dataRows.isNotEmpty()) {
                        consumed.addAll(localConsumed)
                        val valueColIndex = 1
                        val peers = dataRows.mapNotNull { it.getOrNull(valueColIndex)?.trim() }.filter { it.isNotBlank() }.distinct()
                        val colHeaderKey = header.getOrNull(0).orEmpty().ifBlank { "Item" }
                        val colHeaderVal = header.getOrNull(valueColIndex).orEmpty().ifBlank { "Value" }

                        for (r in dataRows) {
                            val key = r.getOrNull(0)?.trim().orEmpty()
                            val ans = r.getOrNull(valueColIndex)?.trim().orEmpty()
                            if (key.isBlank() || ans.isBlank()) continue
                            val qText = if (containsBengali(key + ans + colHeaderVal)) {
                                "$key-এর $colHeaderVal কোনটি?"
                            } else {
                                "What is the $colHeaderVal of $key?"
                            }
                            val peerDistractors = peers.filterNot { it.equals(ans, ignoreCase = true) }
                            val options: List<String>
                            val needsManual: Boolean
                            val cat = detectCategory("$colHeaderVal $key", ans)
                            if (peerDistractors.size >= 3) {
                                options = (listOf(ans) + peerDistractors.shuffled(Random(qText.hashCode())).take(3)).shuffled(Random(ans.hashCode()))
                                needsManual = false
                            } else {
                                val fallback = generateDistractors(cat, ans, peerDistractors)
                                options = fallback.first
                                needsManual = fallback.second
                            }
                            val correctIdx = options.indexOfFirst { it.equals(ans, ignoreCase = true) }.coerceAtLeast(0)
                            val isTimeSens = isTimeSensitive("$colHeaderKey $colHeaderVal $key $ans")
                            val flags = mutableListOf<String>()
                            if (needsManual) flags += "Not enough same-column table peers — add missing distractors manually."
                            if (isTimeSens) flags += "Time-sensitive table value detected — verify latest figure."
                            if (penMarkWarning) flags += "Pen marks filtered on source page."

                            result += buildDraft(
                                question = qText,
                                options = options,
                                correctIndex = correctIdx,
                                sourceType = ScanSourceType.TABLE_ROW,
                                category = if (peerDistractors.size >= 3) "TABLE_PEER_${colHeaderVal.uppercase()}" else cat,
                                subject = inferSubject("$colHeaderVal $key", defaultSubject),
                                isTimeSensitive = isTimeSens,
                                hasPenMarkWarning = penMarkWarning,
                                hasPrintedAnswerKey = true,
                                needsManual = needsManual,
                                flagReasons = flags,
                                sourcePageLabel = sourcePageLabel,
                                tablePeers = peers
                            )
                        }
                    }
                }
            } else {
                idx++
            }
        }
        return result
    }

    private fun splitTableRow(line: String): List<String> {
        val trimmed = line.trim()
        if (trimmed.isBlank()) return emptyList()
        if (trimmed.contains("|")) {
            return trimmed.trim('|').split("|").map { it.trim() }.filter { it.isNotBlank() }
        }
        if (trimmed.contains("\t")) {
            return trimmed.split("\t").map { it.trim() }.filter { it.isNotBlank() }
        }
        if (trimmed.contains("   ")) {
            val cols = trimmed.split(Regex("""\s{3,}""")).map { it.trim() }.filter { it.isNotBlank() }
            if (cols.size >= 2) return cols
        }
        return emptyList()
    }

    private fun createGeneratedDraft(
        question: String,
        answer: String,
        sourceType: ScanSourceType,
        sourcePageLabel: String,
        penMarkWarning: Boolean,
        defaultSubject: String,
        forcedCategory: String? = null,
        fullContextText: String = "$question $answer"
    ): DraftMcq {
        val category = forcedCategory ?: detectCategory(question, answer)
        val (options, needsManual) = generateDistractors(category, answer, emptyList())
        val correctIndex = options.indexOfFirst { it.equals(answer, ignoreCase = true) }.coerceAtLeast(0)
        val isTimeSens = isTimeSensitive(fullContextText)

        val flags = mutableListOf<String>()
        if (needsManual) flags += "Category unknown — fill distractors manually (never mixes unrelated categories)."
        if (isTimeSens) flags += "Time-sensitive fact detected — verify against latest official source."
        if (penMarkWarning) flags += "Pen/highlighter marks filtered on source page."

        return buildDraft(
            question = question,
            options = options,
            correctIndex = correctIndex,
            sourceType = sourceType,
            category = category,
            subject = inferSubject(fullContextText, defaultSubject),
            isTimeSensitive = isTimeSens,
            hasPenMarkWarning = penMarkWarning,
            hasPrintedAnswerKey = true,
            needsManual = needsManual,
            flagReasons = flags,
            sourcePageLabel = sourcePageLabel
        )
    }

    fun regenerateDistractors(draft: DraftMcq): DraftMcq {
        val correctAnswer = draft.options.getOrNull(draft.correctIndex).orEmpty()
        if (correctAnswer.isBlank()) return draft
        val baseCategory = if (draft.category.startsWith("TABLE_PEER_")) {
            "TABLE_PEER"
        } else {
            detectCategory(draft.question, correctAnswer)
        }
        val (newOptions, needsManual) = if (baseCategory == "TABLE_PEER" && draft.tablePeers.size >= 4) {
            val others = draft.tablePeers.filterNot { it.equals(correctAnswer, ignoreCase = true) }.shuffled().take(3)
            ((listOf(correctAnswer) + others).shuffled()) to false
        } else {
            generateDistractors(baseCategory, correctAnswer, draft.tablePeers)
        }
        val newCorrectIdx = newOptions.indexOfFirst { it.equals(correctAnswer, ignoreCase = true) }.coerceAtLeast(0)
        val updated = draft.copy(
            options = newOptions,
            correctIndex = newCorrectIdx,
            needsManual = needsManual,
            category = if (baseCategory == "TABLE_PEER") draft.category else baseCategory,
            flagReasons = if (needsManual) {
                (draft.flagReasons + "Category unknown — fill distractors manually.").distinct()
            } else {
                draft.flagReasons.filterNot { it.contains("Category unknown") || it.contains("missing distractors") }
            }
        )
        return updated.copy(validationReport = validateDraft(updated))
    }

    fun generateDistractors(
        category: String,
        answer: String,
        tablePeers: List<String>
    ): Pair<List<String>, Boolean> {
        val peerChoices = tablePeers.map { it.trim() }.filter { it.isNotBlank() && !it.equals(answer, ignoreCase = true) }.distinct()
        if (peerChoices.size >= 3) {
            return (listOf(answer) + peerChoices.shuffled(Random(System.nanoTime())).take(3)).shuffled(Random(System.nanoTime())) to false
        }

        if (category == "NUMERIC_MATH") {
            val cleanNum = answer.replace(Regex("[^0-9.\\-]"), "")
            val parsed = cleanNum.toDoubleOrNull()
            if (parsed != null) {
                val isInt = !cleanNum.contains(".")
                val offsets = listOf(-2.0, -1.0, 1.0, 2.0, 5.0, 10.0)
                    .filter { parsed + it >= 0 || parsed < 0 }
                    .shuffled(Random(answer.hashCode()))
                    .take(3)
                val suffix = answer.replace(cleanNum, "").trim()
                val numDistractors = offsets.map { off ->
                    val v = parsed + off
                    val numStr = if (isInt) v.toInt().toString() else String.format(Locale.US, "%.2f", v)
                    if (suffix.isNotEmpty()) "$numStr $suffix" else numStr
                }
                return (listOf(answer) + numDistractors).shuffled(Random(answer.hashCode() + 7)) to false
            }
        }

        if (category == "YEAR") {
            val isBn = containsBengali(answer)
            val ascii = bengaliToAsciiDigits(answer).toIntOrNull()
            if (ascii != null) {
                val candidates = listOf(ascii - 4, ascii - 1, ascii + 1, ascii + 2, ascii + 5, ascii - 3)
                    .filter { it in 1400..2030 && it != ascii }
                    .distinct()
                    .take(3)
                    .map { if (isBn) asciiToBengaliDigits(it.toString()) else it.toString() }
                return (listOf(answer) + candidates).shuffled(Random(ascii)) to false
            }
        }

        val pool = categoryPools.firstOrNull { it.id == category }
        if (pool != null) {
            val isBn = containsBengali(answer)
            val sourceValues = if (isBn && pool.valuesBn.isNotEmpty()) pool.valuesBn else pool.valuesEn
            val distractors = sourceValues
                .filterNot { it.equals(answer, ignoreCase = true) }
                .distinct()
                .shuffled(Random(answer.hashCode() + 13))
                .take(3)
            if (distractors.size == 3) {
                return (listOf(answer) + distractors).shuffled(Random(answer.hashCode() + 31)) to false
            }
        }

        // Unknown category: NEVER mix unrelated categories — leave blank and flag NEEDS_MANUAL
        return listOf(answer, "", "", "") to true
    }

    fun detectCategory(question: String, answer: String): String {
        val combined = "$question $answer".lowercase()
        val trimmedAns = answer.trim()

        if (yearRegex.matches(trimmedAns)) return "YEAR"
        if (numberRegex.matches(trimmedAns)) return "NUMERIC_MATH"

        // Check keyword matches first
        for (pool in categoryPools) {
            if (pool.id == "NUMERIC_MATH") continue
            if (pool.keywords.any { combined.contains(it.lowercase()) }) {
                return pool.id
            }
        }

        // Check exact value membership across pools
        for (pool in categoryPools) {
            if (pool.valuesEn.any { it.equals(trimmedAns, ignoreCase = true) } ||
                pool.valuesBn.any { it.equals(trimmedAns, ignoreCase = true) }
            ) {
                return pool.id
            }
        }

        if (combined.contains("math") || Regex("""^\d+\s*[a-zA-Z%]+$""").matches(trimmedAns)) {
            return "NUMERIC_MATH"
        }

        return "UNKNOWN"
    }

    fun isTimeSensitive(text: String): Boolean = timeSensitiveRegex.containsMatchIn(text)

    fun validateDraft(draft: DraftMcq): ValidationReport {
        val qClean = draft.question.trim()
        val opts = draft.options
        val nonBlankCount = opts.count { it.isNotBlank() }
        val distinctCount = opts.map { it.trim().lowercase() }.filter { it.isNotBlank() }.distinct().size
        val ans = opts.getOrNull(draft.correctIndex).orEmpty().trim()

        val c1 = ValidationCheck(
            index = 1,
            titleEn = "Question readable & meaningful",
            titleBn = "প্রশ্নটি স্পষ্ট ও অর্থবহ",
            passed = qClean.length >= 8,
            detailEn = if (qClean.length >= 8) "Clear question length (${qClean.length} chars)" else "Question is too short or unclear",
            detailBn = if (qClean.length >= 8) "প্রশ্নটি স্পষ্ট (${qClean.length} অক্ষর)" else "প্রশ্নটি খুবই ছোট বা অস্পষ্ট"
        )

        val c2Passed = draft.hasPrintedAnswerKey && !draft.isTimeSensitive && !draft.hasPenMarkWarning && ans.isNotBlank()
        val c2 = ValidationCheck(
            index = 2,
            titleEn = "Answer verified",
            titleBn = "উত্তরটি যাচাইকৃত",
            passed = c2Passed,
            detailEn = when {
                !draft.hasPrintedAnswerKey -> "No printed answer key found"
                draft.hasPenMarkWarning -> "Source page had pen/highlighter marks"
                draft.isTimeSensitive -> "Time-sensitive fact needs verification"
                ans.isBlank() -> "Answer text missing"
                else -> "Key verified without warnings"
            },
            detailBn = when {
                !draft.hasPrintedAnswerKey -> "মুদ্রিত উত্তর পাওয়া যায়নি"
                draft.hasPenMarkWarning -> "পৃষ্ঠায় কলমের দাগ বা হাইলাইটার ছিল"
                draft.isTimeSensitive -> "সময়ের সাথে পরিবর্তনশীল তথ্য যাচাই করুন"
                ans.isBlank() -> "উত্তরটি ফাঁকা আছে"
                else -> "সতর্কতামুক্ত যাচাইকৃত উত্তর"
            }
        )

        val c3Passed = !draft.needsManual && (draft.sourceType == ScanSourceType.ORIGINAL_4OPT || draft.category != "UNKNOWN")
        val c3 = ValidationCheck(
            index = 3,
            titleEn = "Same-category / relevant options",
            titleBn = "একই ক্যাটাগরির প্রাসঙ্গিক অপশন",
            passed = c3Passed,
            detailEn = if (c3Passed) "Category: ${draft.category}" else "Unknown category — review options manually",
            detailBn = if (c3Passed) "ক্যাটাগরি: ${draft.category}" else "ক্যাটাগরি অজানা — ম্যানুয়ালি অপশন দিন"
        )

        val c4Passed = draft.correctIndex in 0..3 && ans.isNotBlank()
        val c4 = ValidationCheck(
            index = 4,
            titleEn = "Exactly 1 correct option",
            titleBn = "সঠিক উত্তর মাত্র ১টি",
            passed = c4Passed,
            detailEn = if (c4Passed) "Selected option #${draft.correctIndex + 1}" else "Select exactly one valid correct option",
            detailBn = if (c4Passed) "অপশন #${draft.correctIndex + 1} নির্বাচিত" else "সঠিক ১টি অপশন নির্বাচন করুন"
        )

        val c5Passed = opts.size == 4 && nonBlankCount == 4 && distinctCount == 4
        val c5 = ValidationCheck(
            index = 5,
            titleEn = "All 4 options distinct & non-blank",
            titleBn = "৪টি অপশনই ভিন্ন ও পূর্ণ",
            passed = c5Passed,
            detailEn = if (c5Passed) "4 unique non-blank options" else "$distinctCount/4 unique non-blank options",
            detailBn = if (c5Passed) "৪টি ভিন্ন পূর্ণ অপশন" else "$distinctCount/৪টি ভিন্ন অপশন"
        )

        val c6Passed = ans.isNotBlank() && qClean.length >= 8 && !ans.equals(qClean, ignoreCase = true)
        val c6 = ValidationCheck(
            index = 6,
            titleEn = "Answer matches question",
            titleBn = "উত্তর প্রশ্নের সাথে সামঞ্জস্যপূর্ণ",
            passed = c6Passed,
            detailEn = if (c6Passed) "Answer text aligns with prompt" else "Ensure answer isn't blank or duplicate of question",
            detailBn = if (c6Passed) "উত্তরটি প্রশ্নের সাথে মানানসই" else "উত্তরটি প্রশ্নের সমান বা ফাঁকা হতে পারবে না"
        )

        return ValidationReport(listOf(c1, c2, c3, c4, c5, c6))
    }

    private fun buildDraft(
        question: String,
        options: List<String>,
        correctIndex: Int,
        sourceType: ScanSourceType,
        category: String,
        subject: String,
        isTimeSensitive: Boolean,
        hasPenMarkWarning: Boolean,
        hasPrintedAnswerKey: Boolean,
        needsManual: Boolean,
        flagReasons: List<String>,
        sourcePageLabel: String,
        tablePeers: List<String> = emptyList()
    ): DraftMcq {
        val dummyReport = ValidationReport(emptyList())
        val base = DraftMcq(
            id = UUID.randomUUID().toString(),
            question = question,
            options = options,
            correctIndex = correctIndex,
            sourceType = sourceType,
            category = category,
            subject = subject,
            isTimeSensitive = isTimeSensitive,
            hasPenMarkWarning = hasPenMarkWarning,
            hasPrintedAnswerKey = hasPrintedAnswerKey,
            needsManual = needsManual,
            flagReasons = flagReasons,
            sourcePageLabel = sourcePageLabel,
            tablePeers = tablePeers,
            validationReport = dummyReport
        )
        return base.copy(validationReport = validateDraft(base))
    }

    private fun resolveOptionAnswerIndex(
        printedAnswerLine: String?,
        options: List<Pair<String, String>>
    ): Int? {
        if (printedAnswerLine.isNullOrBlank()) return null
        val cleaned = printedAnswerLine.trim()
        val letterMap = mapOf(
            "A" to 0, "B" to 1, "C" to 2, "D" to 3,
            "ক" to 0, "খ" to 1, "গ" to 2, "ঘ" to 3
        )
        // Exact text match first so answers like "Carbon" or "Berlin" never mis-match letter C/B
        val exactTextMatch = options.indexOfFirst { it.second.equals(cleaned, ignoreCase = true) }
        if (exactTextMatch >= 0) return exactTextMatch

        // Exact single-letter marker (e.g. "A", "(B)", "ক)", "C.")
        val markerOnlyMatch = Regex("""^\(?([A-Da-dকখগঘ])[\).:\]]?$""").find(cleaned)
        if (markerOnlyMatch != null) {
            letterMap[markerOnlyMatch.groupValues[1].uppercase(Locale.US)]?.let { return it }
        }

        // Prefix marker with mandatory separator followed by text (e.g. "A) Mars", "গ. পদ্মা")
        val markerPrefixMatch = Regex("""^\(?([A-Da-dকখগঘ])[\).:\]]\s*(.+)$""").find(cleaned)
        if (markerPrefixMatch != null) {
            letterMap[markerPrefixMatch.groupValues[1].uppercase(Locale.US)]?.let { return it }
        }

        return null
    }

    private fun inferSubject(text: String, fallback: String): String {
        val l = text.lowercase(Locale.US)
        val hasPhWord = Regex("""\bph\b""").containsMatchIn(l)
        return when {
            l.contains("force") || l.contains("newton") || l.contains("volt") || l.contains("planet") || l.contains("বল") || l.contains("একক") -> "Physics"
            l.contains("element") || l.contains("atom") || hasPhWord || l.contains("মৌল") || l.contains("রসায়ন") -> "Chemistry"
            l.contains("derivative") || l.contains("equation") || l.contains("profit") || l.contains("গণিত") -> "Mathematics"
            l.contains("cell") || l.contains("mitochondria") || l.contains("জীববিজ্ঞান") -> "Biology"
            l.contains("accounting") || l.contains("equity") || l.contains("হিসাব") -> "Accounting"
            l.contains("management") || l.contains("ব্যবস্থাপনা") -> "Management"
            l.contains("কবি") || l.contains("কাব্য") || l.contains("নাটক") || l.contains("সাহিত্য") -> "Bangla"
            l.contains("preposition") || l.contains("synonym") || l.contains("passive") || l.contains("spelling") -> "English"
            else -> fallback
        }
    }

    fun containsBengali(text: String): Boolean = text.any { it in '\u0980'..'\u09FF' }

    fun bengaliToAsciiDigits(text: String): String {
        val bn = "০১২৩৪৫৬৭৮৯"
        return buildString {
            for (ch in text) {
                val idx = bn.indexOf(ch)
                append(if (idx >= 0) idx.toString() else ch)
            }
        }
    }

    fun asciiToBengaliDigits(text: String): String {
        val bn = "০১২৩৪৫৬৭৮৯"
        return buildString {
            for (ch in text) {
                if (ch in '0'..'9') append(bn[ch - '0']) else append(ch)
            }
        }
    }
}
