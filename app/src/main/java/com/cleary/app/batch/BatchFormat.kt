package com.cleary.app.batch

import com.cleary.app.data.DeckType

/**
 * Data produced by the batch-add forms and the one bit of syntax they still parse: the "Choices" box
 * of a quiz question.
 *
 * --- Choices syntax ---
 *   <Madrid, Paris*, Rome, Lisbon>
 * Choices are separated by commas, the correct one ends with `*`, and the angle brackets are
 * optional. There are no letters in the syntax: the quiz screen adds A, B, C... itself and shuffles
 * the order each time a question is shown. To use a literal comma, `*`, `<` or `>` inside a
 * choice, put a backslash in front of it (`\,`).
 */

data class ParsedCard(val front: String, val back: String)

data class ParsedQuestion(val questionText: String, val options: List<String>, val correctOptionIndex: Int)

data class ParsedDeckBatch(
    val name: String,
    val type: DeckType,
    val cards: List<ParsedCard>,
    val questions: List<ParsedQuestion>
)

sealed interface ChoicesResult {
    data class Ok(val options: List<String>, val correctIndex: Int) : ChoicesResult
    data class Error(val message: String) : ChoicesResult
}

object BatchFormat {

    const val MAX_CHOICES = 10

    // Stands in for an unescaped `*` while splitting, so it can't be confused with an escaped one.
    private const val STAR = '\uE000'

    fun parseChoices(raw: String): ChoicesResult {
        var text = raw.trim()
        if (text.isEmpty()) return ChoicesResult.Error("Enter the choices, e.g. <Madrid, Paris*, Rome>")
        if (text.startsWith("<")) text = text.substring(1)
        if (text.endsWith(">") && !text.endsWith("\\>")) text = text.substring(0, text.length - 1)

        // Split on unescaped commas, honouring backslash escapes.
        val pieces = mutableListOf<String>()
        val current = StringBuilder()
        var i = 0
        while (i < text.length) {
            val c = text[i]
            when {
                c == '\\' && i + 1 < text.length -> {
                    current.append(text[i + 1])
                    i += 1
                }
                c == ',' -> {
                    pieces += current.toString()
                    current.clear()
                }
                c == '*' -> current.append(STAR)
                else -> current.append(c)
            }
            i += 1
        }
        pieces += current.toString()

        val options = mutableListOf<String>()
        var correctIndex = -1
        for ((position, piece) in pieces.withIndex()) {
            var choice = piece.trim()
            val stars = choice.count { it == STAR }
            if (stars > 0) {
                if (stars > 1 || !choice.endsWith(STAR)) {
                    return ChoicesResult.Error("Put a single * at the very end of the correct choice")
                }
                choice = choice.dropLast(1).trim()
                if (correctIndex != -1) return ChoicesResult.Error("Only one choice can be marked correct")
                correctIndex = position
            }
            if (choice.isEmpty()) return ChoicesResult.Error("Choice ${position + 1} is empty")
            options += choice
        }

        if (options.size < 2) return ChoicesResult.Error("Add at least 2 choices, separated by commas")
        if (options.size > MAX_CHOICES) return ChoicesResult.Error("At most $MAX_CHOICES choices")
        if (correctIndex == -1) return ChoicesResult.Error("Mark the correct choice with *")
        return ChoicesResult.Ok(options, correctIndex)
    }
}
