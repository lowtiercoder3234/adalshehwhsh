package com.cleary.app.batch

import com.cleary.app.data.DeckType

/**
 * Batch add reads pasted text using a format the user sets in boxes.
 *
 * A *format* is a template with placeholders, e.g. `({front})<{back}>` or `{front}::{back}`.
 * Everything that isn't a placeholder is a literal marker the parser looks for. Items are split
 * apart with a separator (`\n` means a new line, `\t` a tab; anything else is taken literally).
 *
 * Cards:  placeholders {front} {back}, and optionally {frontphoto} {backphoto}.
 * Quiz:   placeholders {question} {choices}, and optionally {answer} and {photo}.
 *         A photo placeholder holds the name of a photo the user picked (e.g. kucing.jpg).
 *         Choices are split with the choice separator. The correct one is either marked with the
 *         correct-choice marker (e.g. `Paris*`), or, if the format has {answer}, named by that
 *         placeholder, written as the choice's number or its text.
 *
 * Inside a choice a backslash makes the next character literal (`\,`, `\*`), so a choice can
 * contain the separator or the marker.
 */

/** [frontPhoto] / [backPhoto] / [questionPhoto] are photo names as written in the text; see [PhotoPool]. */
data class ParsedCard(
    val front: String,
    val back: String,
    val frontPhoto: String? = null,
    val backPhoto: String? = null
)

data class ParsedQuestion(
    val questionText: String,
    val options: List<String>,
    val correctOptionIndex: Int,
    val questionPhoto: String? = null
)

data class ParsedDeckBatch(
    val name: String,
    val type: DeckType,
    val cards: List<ParsedCard>,
    val questions: List<ParsedQuestion>
)

/** The user's batch-add format. Strings are stored as typed, so `\n` is two characters here. */
data class BatchFormatConfig(
    val cardTemplate: String = "{front}::{back}",
    val cardSeparator: String = "\\n",
    val quizTemplate: String = "{question}::<{choices}>",
    val quizSeparator: String = "\\n",
    val choiceSeparator: String = ",",
    val correctMarker: String = "*",
    val folderSeparator: String = "\\n"
)

data class ParseOutcome<T>(val items: List<T>, val problems: List<String>)

object BatchFormat {

    const val MAX_CHOICES = 10

    // Stands in for an unmarked-yet-unescaped marker while a choice list is being split.
    private const val MARK = '\uE000'

    private val placeholderRegex = Regex("\\{(\\w+)\\}")

    private val CARD_REQUIRED = setOf("front", "back")
    private val CARD_OPTIONAL = setOf("frontphoto", "backphoto")
    private val QUIZ_REQUIRED = setOf("question", "choices")
    private val QUIZ_OPTIONAL = setOf("answer", "photo")

    /** Turns the typed two-character `\n` and `\t` into a real new line / tab. */
    fun unescapeControl(raw: String): String = raw.replace("\\n", "\n").replace("\\t", "\t")

    // ---------------------------------------------------------------------------------------
    // Templates
    // ---------------------------------------------------------------------------------------

    private class Template(val regex: Regex, val names: List<String>)

    private fun compile(
        template: String,
        required: Set<String>,
        optional: Set<String>
    ): Pair<Template?, String?> {
        val usable = (required + optional).joinToString(", ") { "{$it}" }
        if (template.isBlank()) return null to "Write the format using $usable"

        val matches = placeholderRegex.findAll(template).toList()
        val names = matches.map { it.groupValues[1] }

        val unknown = names.firstOrNull { it !in required && it !in optional }
        if (unknown != null) return null to "{$unknown} isn't known. Use $usable"
        for (name in required) {
            if (names.count { it == name } != 1) return null to "Use {$name} exactly once"
        }
        for (name in optional) {
            if (names.count { it == name } > 1) return null to "Use {$name} only once"
        }

        // Literal text before, between and after the placeholders.
        val literals = mutableListOf<String>()
        var position = 0
        for (match in matches) {
            literals += unescapeControl(template.substring(position, match.range.first))
            position = match.range.last + 1
        }
        literals += unescapeControl(template.substring(position))

        for (k in 1 until literals.size - 1) {
            if (literals[k].isBlank()) {
                return null to "Put a symbol or text between {${names[k - 1]}} and {${names[k]}}"
            }
        }

        val pattern = StringBuilder("^\\s*")
        val lead = literals.first().trim()
        if (lead.isNotEmpty()) pattern.append(Regex.escape(lead)).append("\\s*")
        for (k in names.indices) {
            pattern.append("(.*?)")
            if (k < names.size - 1) {
                pattern.append("\\s*").append(Regex.escape(literals[k + 1].trim())).append("\\s*")
            }
        }
        val tail = literals.last().trim()
        if (tail.isNotEmpty()) pattern.append("\\s*").append(Regex.escape(tail))
        pattern.append("\\s*$")

        return Template(Regex(pattern.toString(), RegexOption.DOT_MATCHES_ALL), names) to null
    }

    fun cardTemplateProblem(template: String): String? = compile(template, CARD_REQUIRED, CARD_OPTIONAL).second

    fun quizTemplateProblem(template: String): String? = compile(template, QUIZ_REQUIRED, QUIZ_OPTIONAL).second

    fun quizUsesAnswer(template: String): Boolean =
        placeholderRegex.findAll(template).any { it.groupValues[1] == "answer" }

    fun separatorProblem(separator: String): String? =
        if (unescapeControl(separator).isEmpty()) "Type what separates the items (\\n = new line)" else null

    private fun splitItems(text: String, separatorRaw: String): List<String> {
        val separator = unescapeControl(separatorRaw)
        val normalized = text.replace("\r\n", "\n")
        val parts = if (separator.isEmpty()) listOf(normalized) else normalized.split(separator)
        return parts.map { it.trim() }.filter { it.isNotEmpty() }
    }

    private fun shorten(piece: String): String {
        val oneLine = piece.replace("\n", " ")
        return if (oneLine.length > 40) oneLine.take(40) + "…" else oneLine
    }

    // ---------------------------------------------------------------------------------------
    // Parsing
    // ---------------------------------------------------------------------------------------

    fun parseNames(text: String, separator: String): List<String> = splitItems(text, separator)

    fun parseCards(
        text: String,
        config: BatchFormatConfig,
        photos: PhotoPool = PhotoPool.EMPTY
    ): ParseOutcome<ParsedCard> {
        val (template, problem) = compile(config.cardTemplate, CARD_REQUIRED, CARD_OPTIONAL)
        if (template == null) return ParseOutcome(emptyList(), listOf(problem ?: "Card format isn't valid"))
        separatorProblem(config.cardSeparator)?.let { return ParseOutcome(emptyList(), listOf(it)) }

        val items = mutableListOf<ParsedCard>()
        val problems = mutableListOf<String>()
        splitItems(text, config.cardSeparator).forEachIndexed { index, piece ->
            val match = template.regex.matchEntire(piece)
            if (match == null) {
                problems += "Item ${index + 1} doesn't match the card format: \"${shorten(piece)}\""
                return@forEachIndexed
            }
            val values = template.names.mapIndexed { k, name -> name to match.groupValues[k + 1].trim() }.toMap()
            val front = values["front"].orEmpty()
            val back = values["back"].orEmpty()
            val frontPhoto = values["frontphoto"].orEmpty().ifEmpty { null }
            val backPhoto = values["backphoto"].orEmpty().ifEmpty { null }
            val missing = listOfNotNull(frontPhoto, backPhoto).firstOrNull { photos.find(it) == null }
            if (missing != null) {
                problems += "Item ${index + 1}: photo \"$missing\" isn't among the picked photos"
            } else if ((front.isEmpty() && frontPhoto == null) || (back.isEmpty() && backPhoto == null)) {
                problems += "Item ${index + 1} has an empty front or back"
            } else {
                items += ParsedCard(front, back, frontPhoto, backPhoto)
            }
        }
        return ParseOutcome(items, problems)
    }

    fun parseQuestions(
        text: String,
        config: BatchFormatConfig,
        photos: PhotoPool = PhotoPool.EMPTY
    ): ParseOutcome<ParsedQuestion> {
        val (template, problem) = compile(config.quizTemplate, QUIZ_REQUIRED, QUIZ_OPTIONAL)
        if (template == null) return ParseOutcome(emptyList(), listOf(problem ?: "Question format isn't valid"))
        separatorProblem(config.quizSeparator)?.let { return ParseOutcome(emptyList(), listOf(it)) }
        separatorProblem(config.choiceSeparator)?.let {
            return ParseOutcome(emptyList(), listOf("Type what separates the choices, e.g. a comma"))
        }
        val usesAnswer = template.names.contains("answer")
        if (!usesAnswer && unescapeControl(config.correctMarker).isEmpty()) {
            return ParseOutcome(emptyList(), listOf("Type the symbol that marks the correct choice, e.g. *"))
        }

        val items = mutableListOf<ParsedQuestion>()
        val problems = mutableListOf<String>()
        splitItems(text, config.quizSeparator).forEachIndexed { index, piece ->
            val number = index + 1
            val match = template.regex.matchEntire(piece)
            if (match == null) {
                problems += "Item $number doesn't match the question format: \"${shorten(piece)}\""
                return@forEachIndexed
            }
            val values = template.names.mapIndexed { k, name -> name to match.groupValues[k + 1].trim() }.toMap()
            val question = values["question"].orEmpty()
            val photo = values["photo"].orEmpty().ifEmpty { null }
            if (photo != null && photos.find(photo) == null) {
                problems += "Item $number: photo \"$photo\" isn't among the picked photos"
                return@forEachIndexed
            }
            if (question.isEmpty() && photo == null) {
                problems += "Item $number has an empty question"
                return@forEachIndexed
            }

            val list = parseChoiceList(
                raw = values["choices"].orEmpty(),
                separatorRaw = config.choiceSeparator,
                markerRaw = if (usesAnswer) "" else config.correctMarker
            )
            if (list.error != null) {
                problems += "Item $number: ${list.error}"
                return@forEachIndexed
            }

            val correct: Int
            if (usesAnswer) {
                val answer = values["answer"].orEmpty()
                val byNumber = answer.toIntOrNull()?.let { if (it in 1..list.options.size) it - 1 else null }
                val index2 = byNumber ?: list.options.indexOfFirst { it.equals(answer, ignoreCase = true) }
                if (index2 < 0) {
                    problems += "Item $number: the answer \"${shorten(answer)}\" isn't one of the choices (use its number or its text)"
                    return@forEachIndexed
                }
                correct = index2
            } else {
                if (list.marked == -1) {
                    problems += "Item $number: mark the correct choice with ${unescapeControl(config.correctMarker)}"
                    return@forEachIndexed
                }
                correct = list.marked
            }
            items += ParsedQuestion(question, list.options, correct, photo)
        }
        return ParseOutcome(items, problems)
    }

    private class ChoiceList(val options: List<String>, val marked: Int, val error: String?)

    private fun parseChoiceList(raw: String, separatorRaw: String, markerRaw: String): ChoiceList {
        val separator = unescapeControl(separatorRaw)
        val marker = unescapeControl(markerRaw)

        val pieces = mutableListOf<String>()
        val current = StringBuilder()
        var i = 0
        while (i < raw.length) {
            val c = raw[i]
            when {
                c == '\\' && i + 1 < raw.length -> {
                    current.append(raw[i + 1])
                    i += 2
                }
                separator.isNotEmpty() && raw.startsWith(separator, i) -> {
                    pieces += current.toString()
                    current.clear()
                    i += separator.length
                }
                marker.isNotEmpty() && raw.startsWith(marker, i) -> {
                    current.append(MARK)
                    i += marker.length
                }
                else -> {
                    current.append(c)
                    i += 1
                }
            }
        }
        pieces += current.toString()

        val options = mutableListOf<String>()
        var marked = -1
        for ((position, piece) in pieces.withIndex()) {
            var choice = piece.trim()
            val marks = choice.count { it == MARK }
            if (marks > 0) {
                if (marks > 1 || !choice.endsWith(MARK)) {
                    return ChoiceList(emptyList(), -1, "put the marker once, right after the correct choice")
                }
                choice = choice.dropLast(1).trim()
                if (marked != -1) return ChoiceList(emptyList(), -1, "only one choice can be marked correct")
                marked = position
            }
            if (choice.isEmpty()) return ChoiceList(emptyList(), -1, "choice ${position + 1} is empty")
            options += choice
        }
        if (options.size < 2) return ChoiceList(emptyList(), -1, "add at least 2 choices")
        if (options.size > MAX_CHOICES) return ChoiceList(emptyList(), -1, "at most $MAX_CHOICES choices")
        return ChoiceList(options, marked, null)
    }

    // ---------------------------------------------------------------------------------------
    // Examples shown under the format boxes
    // ---------------------------------------------------------------------------------------

    private fun render(template: String, values: Map<String, String>): String =
        placeholderRegex.replace(unescapeControl(template)) { values[it.groupValues[1]] ?: it.value }

    /** Two sample cards written in the current format, or null while the format isn't valid. */
    fun cardExample(config: BatchFormatConfig): String? {
        if (cardTemplateProblem(config.cardTemplate) != null || separatorProblem(config.cardSeparator) != null) return null
        val one = render(
            config.cardTemplate,
            mapOf("front" to "Hello", "back" to "Hola", "frontphoto" to "hello.jpg", "backphoto" to "hola.jpg")
        )
        val two = render(
            config.cardTemplate,
            mapOf("front" to "Goodbye", "back" to "Adiós", "frontphoto" to "bye.jpg", "backphoto" to "adios.jpg")
        )
        return one + unescapeControl(config.cardSeparator) + two
    }

    /** Two sample questions written in the current format, or null while the format isn't valid. */
    fun quizExample(config: BatchFormatConfig): String? {
        if (quizTemplateProblem(config.quizTemplate) != null) return null
        if (separatorProblem(config.quizSeparator) != null || separatorProblem(config.choiceSeparator) != null) return null
        val usesAnswer = quizUsesAnswer(config.quizTemplate)
        val marker = unescapeControl(config.correctMarker)
        if (!usesAnswer && marker.isEmpty()) return null
        val separator = unescapeControl(config.choiceSeparator)

        fun sample(question: String, options: List<String>, correct: Int, photo: String): String {
            val choices = options.mapIndexed { k, option ->
                if (!usesAnswer && k == correct) option + marker else option
            }.joinToString(separator)
            return render(
                config.quizTemplate,
                mapOf("question" to question, "choices" to choices, "answer" to (correct + 1).toString(), "photo" to "$photo.jpg")
            )
        }

        val one = sample("Capital of Spain?", listOf("Madrid", "Paris", "Rome"), 0, "spain")
        val two = sample("2 + 2 = ?", listOf("3", "4", "5"), 1, "math")
        return one + unescapeControl(config.quizSeparator) + two
    }
}
