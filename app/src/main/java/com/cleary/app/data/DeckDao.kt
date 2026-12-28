package com.cleary.app.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface DeckDao {
    @Query("SELECT * FROM decks WHERE folderId = :folderId ORDER BY createdAt DESC")
    fun observeDecks(folderId: Long): Flow<List<Deck>>

    @Query("SELECT * FROM decks WHERE id = :deckId")
    fun observeDeck(deckId: Long): Flow<Deck?>

    @Query("SELECT * FROM decks WHERE id = :deckId")
    suspend fun getDeck(deckId: Long): Deck?

    @Insert
    suspend fun insert(deck: Deck): Long

    @Update
    suspend fun update(deck: Deck)

    @Delete
    suspend fun delete(deck: Deck)

    @Query("SELECT COUNT(*) FROM cards WHERE deckId = :deckId")
    fun observeCardCount(deckId: Long): Flow<Int>

    @Query("SELECT COUNT(*) FROM cards WHERE deckId = :deckId AND dueAt <= :now")
    fun observeCardDueCount(deckId: Long, now: Long): Flow<Int>

    @Query("SELECT COUNT(*) FROM questions WHERE deckId = :deckId")
    fun observeQuestionCount(deckId: Long): Flow<Int>

    @Query("SELECT COUNT(*) FROM questions WHERE deckId = :deckId AND dueAt <= :now")
    fun observeQuestionDueCount(deckId: Long, now: Long): Flow<Int>
}
