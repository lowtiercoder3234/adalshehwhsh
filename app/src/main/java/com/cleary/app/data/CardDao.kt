package com.cleary.app.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface CardDao {
    @Query("SELECT * FROM cards WHERE deckId = :deckId ORDER BY createdAt DESC")
    fun observeCards(deckId: Long): Flow<List<Card>>

    @Query("SELECT * FROM cards WHERE deckId = :deckId AND dueAt <= :now ORDER BY dueAt ASC")
    suspend fun getDueCards(deckId: Long, now: Long): List<Card>

    @Query("SELECT * FROM cards WHERE deckId = :deckId")
    suspend fun getAllCards(deckId: Long): List<Card>

    @Query("SELECT frontImage FROM cards WHERE deckId = :deckId AND frontImage IS NOT NULL")
    suspend fun frontImagesInDeck(deckId: Long): List<String>

    @Query("SELECT backImage FROM cards WHERE deckId = :deckId AND backImage IS NOT NULL")
    suspend fun backImagesInDeck(deckId: Long): List<String>

    @Query("SELECT frontImage FROM cards WHERE deckId IN (SELECT id FROM decks WHERE folderId = :folderId) AND frontImage IS NOT NULL")
    suspend fun frontImagesInFolder(folderId: Long): List<String>

    @Query("SELECT backImage FROM cards WHERE deckId IN (SELECT id FROM decks WHERE folderId = :folderId) AND backImage IS NOT NULL")
    suspend fun backImagesInFolder(folderId: Long): List<String>

    @Insert
    suspend fun insert(card: Card): Long

    @Insert
    suspend fun insertAll(cards: List<Card>)

    @Update
    suspend fun update(card: Card)

    @Delete
    suspend fun delete(card: Card)
}
