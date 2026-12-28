package com.cleary.app.data

import androidx.room.TypeConverter

enum class DeckType {
    CARD, // flashcard deck: front / back
    QUIZ  // multiple-choice deck: question / options / correct answer
}

class DeckTypeConverter {
    @TypeConverter
    fun fromDeckType(type: DeckType): String = type.name

    @TypeConverter
    fun toDeckType(raw: String): DeckType = DeckType.valueOf(raw)
}
