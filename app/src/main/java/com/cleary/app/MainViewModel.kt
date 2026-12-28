package com.cleary.app

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.cleary.app.batch.ParsedDeckBatch
import com.cleary.app.data.AppDatabase
import com.cleary.app.data.Card
import com.cleary.app.data.Deck
import com.cleary.app.data.DeckType
import com.cleary.app.data.Folder
import com.cleary.app.data.Question
import com.cleary.app.srs.Grade
import com.cleary.app.srs.SchedulingState
import com.cleary.app.srs.Sm2
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getInstance(application)
    private val folderDao = db.folderDao()
    private val deckDao = db.deckDao()
    private val cardDao = db.cardDao()
    private val questionDao = db.questionDao()

    // ---------- Folders ----------

    fun observeFolders(): Flow<List<Folder>> = folderDao.observeFolders()
    fun observeFolder(folderId: Long): Flow<Folder?> = folderDao.observeFolder(folderId)
    fun observeDeckCount(folderId: Long): Flow<Int> = folderDao.observeDeckCount(folderId)

    fun addFolder(name: String) {
        if (name.isBlank()) return
        viewModelScope.launch { folderDao.insert(Folder(name = name.trim())) }
    }

    fun addFoldersBatch(names: List<String>) {
        viewModelScope.launch {
            names.forEach { name -> if (name.isNotBlank()) folderDao.insert(Folder(name = name.trim())) }
        }
    }

    fun updateFolder(folder: Folder) {
        viewModelScope.launch { folderDao.update(folder) }
    }

    fun deleteFolder(folder: Folder) {
        viewModelScope.launch { folderDao.delete(folder) }
    }

    // ---------- Decks ----------

    fun observeDecks(folderId: Long): Flow<List<Deck>> = deckDao.observeDecks(folderId)
    fun observeDeck(deckId: Long): Flow<Deck?> = deckDao.observeDeck(deckId)
    fun observeCardCount(deckId: Long): Flow<Int> = deckDao.observeCardCount(deckId)
    fun observeCardDueCount(deckId: Long): Flow<Int> = deckDao.observeCardDueCount(deckId, System.currentTimeMillis())
    fun observeQuestionCount(deckId: Long): Flow<Int> = deckDao.observeQuestionCount(deckId)
    fun observeQuestionDueCount(deckId: Long): Flow<Int> = deckDao.observeQuestionDueCount(deckId, System.currentTimeMillis())

    fun addDeck(folderId: Long, name: String, type: DeckType, scoringEnabled: Boolean) {
        if (name.isBlank()) return
        viewModelScope.launch {
            deckDao.insert(Deck(folderId = folderId, name = name.trim(), type = type, scoringEnabled = scoringEnabled))
        }
    }

    fun updateDeck(deck: Deck) {
        viewModelScope.launch { deckDao.update(deck) }
    }

    fun deleteDeck(deck: Deck) {
        viewModelScope.launch { deckDao.delete(deck) }
    }

    /** Creates several new decks (with their content) from one batch-format paste. */
    fun addDeckBatch(folderId: Long, parsedDecks: List<ParsedDeckBatch>, defaultScoringEnabled: Boolean) {
        viewModelScope.launch {
            for (parsed in parsedDecks) {
                val deckId = deckDao.insert(
                    Deck(folderId = folderId, name = parsed.name, type = parsed.type, scoringEnabled = defaultScoringEnabled)
                )
                when (parsed.type) {
                    DeckType.CARD -> cardDao.insertAll(parsed.cards.map { Card(deckId = deckId, front = it.front, back = it.back) })
                    DeckType.QUIZ -> questionDao.insertAll(
                        parsed.questions.map {
                            Question(deckId = deckId, questionText = it.questionText, options = it.options, correctOptionIndex = it.correctOptionIndex)
                        }
                    )
                }
            }
        }
    }

    // ---------- Cards ----------

    fun observeCards(deckId: Long): Flow<List<Card>> = cardDao.observeCards(deckId)

    fun addCard(deckId: Long, front: String, back: String) {
        if (front.isBlank() || back.isBlank()) return
        viewModelScope.launch { cardDao.insert(Card(deckId = deckId, front = front.trim(), back = back.trim())) }
    }

    fun addParsedCards(deckId: Long, cards: List<com.cleary.app.batch.ParsedCard>) {
        viewModelScope.launch {
            cardDao.insertAll(cards.map { Card(deckId = deckId, front = it.front, back = it.back) })
        }
    }

    fun deleteCard(card: Card) {
        viewModelScope.launch { cardDao.delete(card) }
    }

    suspend fun getDueCards(deckId: Long): List<Card> = cardDao.getDueCards(deckId, System.currentTimeMillis())

    fun gradeCard(card: Card, grade: Grade) {
        viewModelScope.launch {
            val result = Sm2.schedule(SchedulingState(card.easeFactor, card.intervalDays, card.repetitions), grade)
            cardDao.update(
                card.copy(
                    easeFactor = result.easeFactor,
                    intervalDays = result.intervalDays,
                    repetitions = result.repetitions,
                    dueAt = result.dueAt,
                    lastReviewedAt = result.lastReviewedAt
                )
            )
        }
    }

    // ---------- Questions ----------

    fun observeQuestions(deckId: Long): Flow<List<Question>> = questionDao.observeQuestions(deckId)

    fun addQuestion(deckId: Long, questionText: String, options: List<String>, correctOptionIndex: Int) {
        if (questionText.isBlank() || options.size < 2) return
        viewModelScope.launch {
            questionDao.insert(Question(deckId = deckId, questionText = questionText.trim(), options = options.map { it.trim() }, correctOptionIndex = correctOptionIndex))
        }
    }

    fun addParsedQuestions(deckId: Long, questions: List<com.cleary.app.batch.ParsedQuestion>) {
        viewModelScope.launch {
            questionDao.insertAll(
                questions.map { Question(deckId = deckId, questionText = it.questionText, options = it.options, correctOptionIndex = it.correctOptionIndex) }
            )
        }
    }

    fun deleteQuestion(question: Question) {
        viewModelScope.launch { questionDao.delete(question) }
    }

    suspend fun getDueQuestions(deckId: Long): List<Question> = questionDao.getDueQuestions(deckId, System.currentTimeMillis())

    /** Grades a question based on whether the selected option was correct, then reschedules via SM-2. */
    fun answerQuestion(question: Question, isCorrect: Boolean) {
        viewModelScope.launch {
            val grade = Sm2.gradeForCorrectness(isCorrect)
            val result = Sm2.schedule(SchedulingState(question.easeFactor, question.intervalDays, question.repetitions), grade)
            questionDao.update(
                question.copy(
                    easeFactor = result.easeFactor,
                    intervalDays = result.intervalDays,
                    repetitions = result.repetitions,
                    dueAt = result.dueAt,
                    lastReviewedAt = result.lastReviewedAt
                )
            )
        }
    }
}
