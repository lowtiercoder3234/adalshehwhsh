package com.cleary.app.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface QuestionDao {
    @Query("SELECT * FROM questions WHERE deckId = :deckId ORDER BY createdAt DESC")
    fun observeQuestions(deckId: Long): Flow<List<Question>>

    @Query("SELECT * FROM questions WHERE deckId = :deckId AND dueAt <= :now ORDER BY dueAt ASC")
    suspend fun getDueQuestions(deckId: Long, now: Long): List<Question>

    @Query("SELECT * FROM questions WHERE deckId = :deckId")
    suspend fun getAllQuestions(deckId: Long): List<Question>

    @Query("SELECT questionImage FROM questions WHERE deckId = :deckId AND questionImage IS NOT NULL")
    suspend fun imagesInDeck(deckId: Long): List<String>

    @Query("SELECT questionImage FROM questions WHERE deckId IN (SELECT id FROM decks WHERE folderId = :folderId) AND questionImage IS NOT NULL")
    suspend fun imagesInFolder(folderId: Long): List<String>

    @Insert
    suspend fun insert(question: Question): Long

    @Insert
    suspend fun insertAll(questions: List<Question>)

    @Update
    suspend fun update(question: Question)

    @Delete
    suspend fun delete(question: Question)
}
