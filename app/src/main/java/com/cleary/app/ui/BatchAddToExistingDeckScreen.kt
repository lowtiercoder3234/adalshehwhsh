package com.cleary.app.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.cleary.app.MainViewModel
import com.cleary.app.batch.CardDraft
import com.cleary.app.batch.QuestionDraft
import com.cleary.app.batch.removedAt
import com.cleary.app.batch.replacedAt
import com.cleary.app.data.Deck
import com.cleary.app.data.DeckType
import com.cleary.app.data.Folder
import com.cleary.app.ui.components.Chevron
import com.cleary.app.ui.components.ClearyActionBar
import com.cleary.app.ui.components.ClearyListScreen
import com.cleary.app.ui.components.ClearyRow
import com.cleary.app.ui.components.EmptyState
import com.cleary.app.ui.components.LetterTile
import com.cleary.app.ui.components.PillButton
import com.cleary.app.ui.components.QuizTint
import com.cleary.app.ui.components.groupedItems

/**
 * Step 1: pick which existing deck to add content to.
 * Step 2: fill in boxes (Front/Back for a card deck, Question/Choices for a quiz deck).
 */
@Composable
fun BatchAddToExistingDeckScreen(
    vm: MainViewModel,
    folder: Folder,
    onDone: () -> Unit
) {
    val decks by vm.observeDecks(folder.id).collectAsState(initial = emptyList())
    var selectedDeck by remember { mutableStateOf<Deck?>(null) }

    val deck = selectedDeck
    if (deck == null) {
        ClearyListScreen(
            title = "Add to Deck",
            subtitle = "Choose a deck in ${folder.name}",
            onBack = onDone
        ) {
            if (decks.isEmpty()) {
                item(key = "__empty") {
                    EmptyState(
                        title = "No decks yet",
                        message = "Create a deck in this folder first, then come back to add content."
                    )
                }
            } else {
                groupedItems(decks, key = { it.id }, dividerStart = 68.dp) { d ->
                    ClearyRow(
                        title = d.name,
                        subtitle = if (d.type == DeckType.CARD) "Card deck" else "Quiz deck",
                        leading = {
                            LetterTile(
                                text = d.name.trim().take(1).uppercase(),
                                tint = if (d.type == DeckType.CARD) MaterialTheme.colorScheme.primary else QuizTint
                            )
                        },
                        trailing = { Chevron() },
                        onClick = { selectedDeck = d }
                    )
                }
            }
        }
    } else if (deck.type == DeckType.CARD) {
        CardsForm(vm = vm, deck = deck, onBack = { selectedDeck = null }, onDone = onDone)
    } else {
        QuestionsForm(vm = vm, deck = deck, onBack = { selectedDeck = null }, onDone = onDone)
    }
}

@Composable
private fun CardsForm(vm: MainViewModel, deck: Deck, onBack: () -> Unit, onDone: () -> Unit) {
    var cards by rememberSaveable(deck.id) { mutableStateOf(listOf(CardDraft())) }
    val ready = cards.mapNotNull { it.toParsed() }
    val hasProblem = cards.any { it.problem() != null }

    ClearyListScreen(
        title = deck.name,
        subtitle = "Add cards",
        onBack = onBack,
        bottomBar = {
            ClearyActionBar {
                if (hasProblem) FormProblemNote()
                PillButton(
                    text = "Add ${ready.size} card${if (ready.size == 1) "" else "s"}",
                    onClick = {
                        vm.addParsedCards(deck.id, ready)
                        onDone()
                    },
                    enabled = ready.isNotEmpty() && !hasProblem
                )
            }
        }
    ) {
        cards.forEachIndexed { index, card ->
            item(key = "card-$index") {
                EntryCard(
                    title = "Card ${index + 1}",
                    topSpacing = if (index == 0) 0.dp else 10.dp,
                    onRemove = if (cards.size > 1) {
                        { cards = cards.removedAt(index) }
                    } else {
                        null
                    }
                ) {
                    CardEntryFields(card) { updated -> cards = cards.replacedAt(index) { updated } }
                }
            }
        }
        item(key = "add") {
            AddEntryButton("Add card", topSpacing = 10.dp) { cards = cards + CardDraft() }
        }
    }
}

@Composable
private fun QuestionsForm(vm: MainViewModel, deck: Deck, onBack: () -> Unit, onDone: () -> Unit) {
    var questions by rememberSaveable(deck.id) { mutableStateOf(listOf(QuestionDraft())) }
    val ready = questions.mapNotNull { it.toParsed() }
    val hasProblem = questions.any { it.problem() != null }

    ClearyListScreen(
        title = deck.name,
        subtitle = "Add questions",
        onBack = onBack,
        bottomBar = {
            ClearyActionBar {
                if (hasProblem) FormProblemNote()
                PillButton(
                    text = "Add ${ready.size} question${if (ready.size == 1) "" else "s"}",
                    onClick = {
                        vm.addParsedQuestions(deck.id, ready)
                        onDone()
                    },
                    enabled = ready.isNotEmpty() && !hasProblem
                )
            }
        }
    ) {
        questions.forEachIndexed { index, question ->
            item(key = "question-$index") {
                EntryCard(
                    title = "Question ${index + 1}",
                    topSpacing = if (index == 0) 0.dp else 10.dp,
                    onRemove = if (questions.size > 1) {
                        { questions = questions.removedAt(index) }
                    } else {
                        null
                    }
                ) {
                    QuestionEntryFields(question) { updated -> questions = questions.replacedAt(index) { updated } }
                }
            }
        }
        item(key = "add") {
            AddEntryButton("Add question", topSpacing = 10.dp) { questions = questions + QuestionDraft() }
        }
    }
}

@Composable
private fun FormProblemNote() {
    Text(
        "Fix the highlighted boxes to continue.",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.error,
        modifier = Modifier.padding(bottom = 8.dp)
    )
}
