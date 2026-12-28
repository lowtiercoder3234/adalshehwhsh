package com.cleary.app.batch

import com.cleary.app.data.DeckType

/**
 * Parsers for the app's plain-text batch-import formats (inspired by Anki's
 * text-import: a predictable, line-based format you can type or paste).
 *
 * --- Card format (one card per line) ---
 *   Front text::Back text
 *
 * --- Quiz format (one question per block, blocks separated by a blank line) ---
 *   Q: Question text
 *   A) First option
 *   B) Second option
 *   C) Third option
 *   ANSWER: B
 *
 * --- Folder batch format (one folder name per line) ---
 *   Folder name one
 *   Folder name two
 *
 * --- Multi-deck batch format (creates several new decks, each with content) ---
 *   [Deck: Deck Name | Type: card]
 *   Front::Back
 *   Front::Back
 *
 *   [Deck: Deck Name 2 | Type: quiz]
 *   Q: ...
 *   A) ...
 *   B) ...
 *   ANSWER: A
 */

data class ParsedCard(val front: String, val back: String)

data class ParsedQuestion(val questionText: String, val options: List<String>, val correctOptionIndex: Int)

sealed class ParseIssue(val message: String) {
    class InvalidCardLine(lineNumber: Int, line: String) :
        ParseIssue("Line $lineNumber: missing \"::\" separator — \"$line\"")
    class InvalidQuestionBlock(blockNumber: Int, reason: String) :
        ParseIssue("Question block $blockNumber: $reason")
    class InvalidDeckHeader(lineNumber: Int, line: String) :
        ParseIssue("Line $lineNumber: malformed deck header — \"$line\"")
}

data class ParsedDeckBatch(
    val name: String,
    val type: DeckType,
    val cards: List<ParsedCard>,
    val questions: List<ParsedQuestion>
)

data class ParseResult<T>(val items: List<T>, val issues: List<ParseIssue>)

object BatchFormat {

    private val deckHeaderRegex =
        Regex("""^\[Deck:\s*(.+?)\s*\|\s*Type:\s*(card|quiz)\s*]\s*$""", RegexOption.IGNORE_CASE)
    private val optionLineRegex = Regex("""^([A-Za-z])\)\s*(.+)$""")

    fun parseCards(text: String): ParseResult<ParsedCard> {
        val items = mutableListOf<ParsedCard>()
        val issues = mutableListOf<ParseIssue>()

        text.lines().forEachIndexed { index, rawLine ->
            val line = rawLine.trim()
            if (line.isEmpty()) return@forEachIndexed
            val parts = line.split("::", limit = 2)
            if (parts.size != 2 || parts[0].isBlank() || parts[1].isBlank()) {
                issues += ParseIssue.InvalidCardLine(index + 1, line)
                return@forEachIndexed
            }
            items += ParsedCard(parts[0].trim(), parts[1].trim())
        }
        return ParseResult(items, issues)
    }

    fun parseQuestions(text: String): ParseResult<ParsedQuestion> {
        val blocks = splitIntoBlocks(text)
        val items = mutableListOf<ParsedQuestion>()
        val issues = mutableListOf<ParseIssue>()

        blocks.forEachIndexed { blockIndex, block ->
            var questionText: String? = null
            val options = LinkedHashMap<Char, String>()
            var answerLetter: Char? = null

            for (rawLine in block) {
                val line = rawLine.trim()
                if (line.isEmpty()) continue
                when {
                    line.startsWith("Q:", ignoreCase = true) ->
                        questionText = line.substringAfter(':').trim()
                    line.startsWith("ANSWER:", ignoreCase = true) ->
                        answerLetter = line.substringAfter(':').trim().firstOrNull()?.uppercaseChar()
                    optionLineRegex.matches(line) -> {
                        val match = optionLineRegex.find(line)!!
                        val letter = match.groupValues[1].first().uppercaseChar()
                        options[letter] = match.groupValues[2].trim()
                    }
                }
            }

            val blockNum = blockIndex + 1
            if (questionText.isNullOrBlank()) {
                issues += ParseIssue.InvalidQuestionBlock(blockNum, "no \"Q:\" line found")
                return@forEachIndexed
            }
            if (options.size < 2) {
                issues += ParseIssue.InvalidQuestionBlock(blockNum, "needs at least 2 options (A), B), ...)")
                return@forEachIndexed
            }
            if (answerLetter == null || !options.containsKey(answerLetter)) {
                issues += ParseIssue.InvalidQuestionBlock(blockNum, "\"ANSWER:\" doesn't match any option letter")
                return@forEachIndexed
            }

            val optionList = options.values.toList()
            val correctIndex = options.keys.indexOf(answerLetter)
            items += ParsedQuestion(questionText!!.trim(), optionList, correctIndex)
        }
        return ParseResult(items, issues)
    }

    fun parseFolderNames(text: String): List<String> =
        text.lines().map { it.trim() }.filter { it.isNotEmpty() }

    fun parseDeckBatch(text: String): ParseResult<ParsedDeckBatch> {
        val lines = text.lines()
        val issues = mutableListOf<ParseIssue>()
        val decks = mutableListOf<ParsedDeckBatch>()

        var currentName: String? = null
        var currentType: DeckType? = null
        val currentContent = StringBuilder()

        fun flushCurrent() {
            val name = currentName ?: return
            val type = currentType ?: return
            val contentText = currentContent.toString()
            when (type) {
                DeckType.CARD -> {
                    val result = parseCards(contentText)
                    issues += result.issues
                    decks += ParsedDeckBatch(name, type, result.items, emptyList())
                }
                DeckType.QUIZ -> {
                    val result = parseQuestions(contentText)
                    issues += result.issues
                    decks += ParsedDeckBatch(name, type, emptyList(), result.items)
                }
            }
        }

        lines.forEachIndexed { index, rawLine ->
            val match = deckHeaderRegex.find(rawLine.trim())
            if (rawLine.trim().startsWith("[Deck:", ignoreCase = true) && match == null) {
                issues += ParseIssue.InvalidDeckHeader(index + 1, rawLine.trim())
                return@forEachIndexed
            }
            if (match != null) {
                flushCurrent()
                currentName = match.groupValues[1].trim()
                currentType = if (match.groupValues[2].equals("quiz", ignoreCase = true)) DeckType.QUIZ else DeckType.CARD
                currentContent.clear()
            } else {
                currentContent.appendLine(rawLine)
            }
        }
        flushCurrent()

        return ParseResult(decks, issues)
    }

    private fun splitIntoBlocks(text: String): List<List<String>> {
        val blocks = mutableListOf<MutableList<String>>()
        var current = mutableListOf<String>()
        for (line in text.lines()) {
            if (line.isBlank()) {
                if (current.isNotEmpty()) {
                    blocks += current
                    current = mutableListOf()
                }
            } else {
                current += line
            }
        }
        if (current.isNotEmpty()) blocks += current
        return blocks
    }
}
