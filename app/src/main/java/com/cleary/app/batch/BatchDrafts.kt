package com.cleary.app.batch

import com.cleary.app.data.DeckType
import java.io.Serializable

/**
 * What the user has typed into one deck of the "Batch Add Decks" form. It's a plain immutable data
 * class (and Serializable) so the form survives screen rotation via rememberSaveable.
 * [content] is the pasted text, read with the current [BatchFormatConfig].
 */
data class DeckDraft(
    val name: String = "",
    val type: DeckType = DeckType.CARD,
    val content: String = ""
) : Serializable {
    /** A deck with nothing typed in it is skipped when saving. */
    fun isBlank(): Boolean = name.isBlank() && content.isBlank()
}

/** The result of reading one [DeckDraft]. */
data class DeckParse(val deck: ParsedDeckBatch, val problems: List<String>, val count: Int)

fun DeckDraft.parse(config: BatchFormatConfig, photos: PhotoPool = PhotoPool.EMPTY): DeckParse = when (type) {
    DeckType.CARD -> {
        val result = BatchFormat.parseCards(content, config, photos)
        DeckParse(ParsedDeckBatch(name.trim(), type, result.items, emptyList()), result.problems, result.items.size)
    }
    DeckType.QUIZ -> {
        val result = BatchFormat.parseQuestions(content, config, photos)
        DeckParse(ParsedDeckBatch(name.trim(), type, emptyList(), result.items), result.problems, result.items.size)
    }
}

fun <T> List<T>.replacedAt(index: Int, transform: (T) -> T): List<T> =
    mapIndexed { i, value -> if (i == index) transform(value) else value }

fun <T> List<T>.removedAt(index: Int): List<T> = filterIndexed { i, _ -> i != index }
