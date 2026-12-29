package com.cleary.app.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.TypeConverter

/**
 * A single multiple-choice question belonging to a QUIZ-type deck.
 * Uses the same SM-2 scheduling fields as Card, so quiz questions are
 * spaced-repetition reviewed too (correct -> good grade, wrong -> again grade).
 */
@Entity(
    tableName = "questions",
    foreignKeys = [
        ForeignKey(
            entity = Deck::class,
            parentColumns = ["id"],
            childColumns = ["deckId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("deckId")]
)
data class Question(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val deckId: Long,
    val questionText: String,
    val questionImage: String? = null,
    val options: List<String>,
    val correctOptionIndex: Int,
    val easeFactor: Double = 2.5,
    val intervalDays: Int = 0,
    val repetitions: Int = 0,
    val dueAt: Long = System.currentTimeMillis(),
    val lastReviewedAt: Long? = null,
    val createdAt: Long = System.currentTimeMillis()
)

/** Joins/splits the options list using a control character that will never appear in normal text. */
class OptionsListConverter {
    companion object {
        private const val SEPARATOR = "\u001F"
    }

    @TypeConverter
    fun fromList(options: List<String>): String = options.joinToString(SEPARATOR)

    @TypeConverter
    fun toList(raw: String): List<String> =
        if (raw.isEmpty()) emptyList() else raw.split(SEPARATOR)
}
