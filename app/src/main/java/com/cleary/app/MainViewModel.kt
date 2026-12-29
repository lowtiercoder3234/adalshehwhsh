package com.cleary.app

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import android.net.Uri
import com.cleary.app.batch.ParsedDeckBatch
import com.cleary.app.batch.ParsedCard
import com.cleary.app.batch.ParsedQuestion
import com.cleary.app.batch.PhotoPool
import com.cleary.app.photo.PhotoStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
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

    // ---------- Photos ----------

    private val appContext get() = getApplication<Application>()

    /** Copies a picked image into app storage; returns its stored name, or null if unreadable. */
    private suspend fun importPhoto(uri: Uri?): String? =
        if (uri == null) null else withContext(Dispatchers.IO) { PhotoStore.import(appContext, uri) }

    private fun deletePhotos(vararg names: String?) {
        viewModelScope.launch(Dispatchers.IO) { names.forEach { PhotoStore.delete(appContext, it) } }
    }

    /** Imports each distinct photo named in [refs] once. Result: reference as written -> stored name. */
    private suspend fun importReferenced(refs: Collection<String?>, pool: PhotoPool): Map<String, String> {
        val stored = HashMap<String, String>()
        for (ref in refs.filterNotNull().distinct()) {
            val picked = pool.find(ref) ?: continue
            val name = importPhoto(Uri.parse(picked.uri)) ?: continue
            stored[ref] = name
        }
        return stored
    }

    private fun cardRows(deckId: Long, cards: List<ParsedCard>, stored: Map<String, String>) = cards.map {
        Card(
            deckId = deckId,
            front = it.front,
            back = it.back,
            frontImage = it.frontPhoto?.let { ref -> stored[ref] },
            backImage = it.backPhoto?.let { ref -> stored[ref] }
        )
    }

    private fun questionRows(deckId: Long, questions: List<ParsedQuestion>, stored: Map<String, String>) =
        questions.map {
            Question(
                deckId = deckId,
                questionText = it.questionText,
                options = it.options,
                correctOptionIndex = it.correctOptionIndex,
                questionImage = it.questionPhoto?.let { ref -> stored[ref] }
            )
        }

    // ---------- Folders ----------

    /** Sets (or with null, removes) the folder's cover photo. */
    fun setFolderCover(folder: Folder, uri: Uri?) {
        viewModelScope.launch {
            val stored = importPhoto(uri)
            if (uri != null && stored == null) return@launch
            val fresh = folderDao.getFolder(folder.id) ?: return@launch
            folderDao.update(fresh.copy(coverImage = stored))
            deletePhotos(fresh.coverImage)
        }
    }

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
        viewModelScope.launch {
            val photos = photoNamesInFolder(folder.id)
            folderDao.delete(folder)
            deletePhotos(folder.coverImage, *photos.toTypedArray())
        }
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
        viewModelScope.launch {
            val photos = cardDao.frontImagesInDeck(deck.id) + cardDao.backImagesInDeck(deck.id) +
                questionDao.imagesInDeck(deck.id)
            deckDao.delete(deck)
            deletePhotos(*photos.toTypedArray())
        }
    }

    private suspend fun photoNamesInFolder(folderId: Long): List<String> =
        cardDao.frontImagesInFolder(folderId) + cardDao.backImagesInFolder(folderId) +
            questionDao.imagesInFolder(folderId)

    /** Creates several new decks (with their content) from one batch-format paste. */
    fun addDeckBatch(
        folderId: Long,
        parsedDecks: List<ParsedDeckBatch>,
        defaultScoringEnabled: Boolean,
        pool: PhotoPool = PhotoPool.EMPTY
    ) {
        viewModelScope.launch {
            val refs = parsedDecks.flatMap { d ->
                d.cards.flatMap { listOf(it.frontPhoto, it.backPhoto) } + d.questions.map { it.questionPhoto }
            }
            val stored = importReferenced(refs, pool)
            for (parsed in parsedDecks) {
                val deckId = deckDao.insert(
                    Deck(folderId = folderId, name = parsed.name, type = parsed.type, scoringEnabled = defaultScoringEnabled)
                )
                when (parsed.type) {
                    DeckType.CARD -> cardDao.insertAll(cardRows(deckId, parsed.cards, stored))
                    DeckType.QUIZ -> questionDao.insertAll(questionRows(deckId, parsed.questions, stored))
                }
            }
        }
    }

    // ---------- Cards ----------

    fun observeCards(deckId: Long): Flow<List<Card>> = cardDao.observeCards(deckId)

    /** A side needs text or a photo. Photos are optional and picked from the phone. */
    fun addCard(deckId: Long, front: String, back: String, frontPhoto: Uri? = null, backPhoto: Uri? = null) {
        if ((front.isBlank() && frontPhoto == null) || (back.isBlank() && backPhoto == null)) return
        viewModelScope.launch {
            cardDao.insert(
                Card(
                    deckId = deckId,
                    front = front.trim(),
                    back = back.trim(),
                    frontImage = importPhoto(frontPhoto),
                    backImage = importPhoto(backPhoto)
                )
            )
        }
    }

    fun addParsedCards(deckId: Long, cards: List<ParsedCard>, pool: PhotoPool = PhotoPool.EMPTY) {
        viewModelScope.launch {
            val stored = importReferenced(cards.flatMap { listOf(it.frontPhoto, it.backPhoto) }, pool)
            cardDao.insertAll(cardRows(deckId, cards, stored))
        }
    }

    fun deleteCard(card: Card) {
        viewModelScope.launch {
            cardDao.delete(card)
            deletePhotos(card.frontImage, card.backImage)
        }
    }

    /**
     * The cards for a new session, in a fresh random order each time. Due cards come first; when
     * nothing is due the whole deck is offered for practice instead (so reviewing is never locked).
     */
    suspend fun getSessionCards(deckId: Long): SessionCards<Card> {
        val due = cardDao.getDueCards(deckId, System.currentTimeMillis())
        return if (due.isNotEmpty()) SessionCards(due.shuffled(), false)
        else SessionCards(cardDao.getAllCards(deckId).shuffled(), true)
    }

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

    fun addQuestion(
        deckId: Long,
        questionText: String,
        options: List<String>,
        correctOptionIndex: Int,
        photo: Uri? = null
    ) {
        if ((questionText.isBlank() && photo == null) || options.size < 2) return
        viewModelScope.launch {
            questionDao.insert(
                Question(
                    deckId = deckId,
                    questionText = questionText.trim(),
                    options = options.map { it.trim() },
                    correctOptionIndex = correctOptionIndex,
                    questionImage = importPhoto(photo)
                )
            )
        }
    }

    fun addParsedQuestions(deckId: Long, questions: List<ParsedQuestion>, pool: PhotoPool = PhotoPool.EMPTY) {
        viewModelScope.launch {
            val stored = importReferenced(questions.map { it.questionPhoto }, pool)
            questionDao.insertAll(questionRows(deckId, questions, stored))
        }
    }

    fun deleteQuestion(question: Question) {
        viewModelScope.launch {
            questionDao.delete(question)
            deletePhotos(question.questionImage)
        }
    }

    /** Same as [getSessionCards], for quiz questions. */
    suspend fun getSessionQuestions(deckId: Long): SessionCards<Question> {
        val due = questionDao.getDueQuestions(deckId, System.currentTimeMillis())
        return if (due.isNotEmpty()) SessionCards(due.shuffled(), false)
        else SessionCards(questionDao.getAllQuestions(deckId).shuffled(), true)
    }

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

/** Items for one session in random order; [practice] = nothing was due, so this is free practice. */
class SessionCards<T>(val items: List<T>, val practice: Boolean)
