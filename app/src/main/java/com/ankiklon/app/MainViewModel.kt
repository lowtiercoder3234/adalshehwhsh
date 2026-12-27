package com.ankiklon.app

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ankiklon.app.data.AppDatabase
import com.ankiklon.app.data.Card
import com.ankiklon.app.data.Deck
import com.ankiklon.app.srs.Grade
import com.ankiklon.app.srs.Sm2
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getInstance(application)
    private val deckDao = db.deckDao()
    private val cardDao = db.cardDao()

    fun observeDecks(): Flow<List<Deck>> = deckDao.observeDecks()
    fun observeCardCount(deckId: Long): Flow<Int> = deckDao.observeCardCount(deckId)
    fun observeDueCount(deckId: Long): Flow<Int> = deckDao.observeDueCount(deckId, System.currentTimeMillis())
    fun observeCards(deckId: Long): Flow<List<Card>> = cardDao.observeCards(deckId)
    fun observeTotalDueCount(): Flow<Int> = cardDao.observeTotalDueCount(System.currentTimeMillis())

    fun addDeck(name: String) {
        if (name.isBlank()) return
        viewModelScope.launch { deckDao.insert(Deck(name = name.trim())) }
    }

    fun deleteDeck(deck: Deck) {
        viewModelScope.launch { deckDao.delete(deck) }
    }

    fun addCard(deckId: Long, front: String, back: String) {
        if (front.isBlank() || back.isBlank()) return
        viewModelScope.launch {
            cardDao.insert(Card(deckId = deckId, front = front.trim(), back = back.trim()))
        }
    }

    fun deleteCard(card: Card) {
        viewModelScope.launch { cardDao.delete(card) }
    }

    suspend fun getDueCards(deckId: Long): List<Card> = cardDao.getDueCards(deckId, System.currentTimeMillis())

    fun gradeCard(card: Card, grade: Grade) {
        viewModelScope.launch {
            cardDao.update(Sm2.schedule(card, grade))
        }
    }
}
