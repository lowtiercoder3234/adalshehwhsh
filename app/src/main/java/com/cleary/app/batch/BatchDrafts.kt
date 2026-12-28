package com.cleary.app.batch

import com.cleary.app.data.DeckType
import java.io.Serializable

/*
 * What the user has typed into the batch-add forms. These are plain immutable data classes (and
 * Serializable) so a form survives screen rotation via rememberSaveable.
 *
 * A completely empty entry is ignored when saving. An entry with only part filled in is a problem
 * the form shows on the box and which blocks saving.
 */

data class CardDraft(val front: String = "", val back: String = "") : Serializable {
    fun isBlank(): Boolean = front.isBlank() && back.isBlank()

    fun problem(): String? = when {
        isBlank() -> null
        front.isBlank() -> "Fill in the front"
        back.isBlank() -> "Fill in the back"
        else -> null
    }

    fun toParsed(): ParsedCard? =
        if (isBlank() || problem() != null) null else ParsedCard(front.trim(), back.trim())
}

data class QuestionDraft(val question: String = "", val choices: String = "") : Serializable {
    fun isBlank(): Boolean = question.isBlank() && choices.isBlank()

    fun problem(): String? {
        if (isBlank()) return null
        if (question.isBlank()) return "Write the question"
        return (BatchFormat.parseChoices(choices) as? ChoicesResult.Error)?.message
    }

    fun toParsed(): ParsedQuestion? {
        if (isBlank() || question.isBlank()) return null
        val ok = BatchFormat.parseChoices(choices) as? ChoicesResult.Ok ?: return null
        return ParsedQuestion(question.trim(), ok.options, ok.correctIndex)
    }
}

data class DeckDraft(
    val name: String = "",
    val type: DeckType = DeckType.CARD,
    val cards: List<CardDraft> = listOf(CardDraft()),
    val questions: List<QuestionDraft> = listOf(QuestionDraft())
) : Serializable {

    private fun activeEntriesBlank(): Boolean = when (type) {
        DeckType.CARD -> cards.all { it.isBlank() }
        DeckType.QUIZ -> questions.all { it.isBlank() }
    }

    /** A deck with nothing typed anywhere is skipped when saving. */
    fun isBlank(): Boolean = name.isBlank() && activeEntriesBlank()

    fun nameProblem(): String? = if (!isBlank() && name.isBlank()) "Give the deck a name" else null

    fun hasProblem(): Boolean {
        if (isBlank()) return false
        if (name.isBlank()) return true
        return when (type) {
            DeckType.CARD -> cards.any { it.problem() != null }
            DeckType.QUIZ -> questions.any { it.problem() != null }
        }
    }

    fun toParsed(): ParsedDeckBatch = ParsedDeckBatch(
        name = name.trim(),
        type = type,
        cards = if (type == DeckType.CARD) cards.mapNotNull { it.toParsed() } else emptyList(),
        questions = if (type == DeckType.QUIZ) questions.mapNotNull { it.toParsed() } else emptyList()
    )
}

fun <T> List<T>.replacedAt(index: Int, transform: (T) -> T): List<T> =
    mapIndexed { i, value -> if (i == index) transform(value) else value }

fun <T> List<T>.removedAt(index: Int): List<T> = filterIndexed { i, _ -> i != index }
