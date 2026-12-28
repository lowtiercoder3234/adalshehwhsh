package com.cleary.app.ui

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.cleary.app.MainViewModel
import com.cleary.app.batch.CardDraft
import com.cleary.app.batch.DeckDraft
import com.cleary.app.batch.QuestionDraft
import com.cleary.app.batch.removedAt
import com.cleary.app.batch.replacedAt
import com.cleary.app.data.DeckType
import com.cleary.app.data.Folder
import com.cleary.app.ui.components.ClearyActionBar
import com.cleary.app.ui.components.ClearyListScreen
import com.cleary.app.ui.components.ClearyTextField
import com.cleary.app.ui.components.PillButton
import com.cleary.app.ui.components.SegmentedControl

/**
 * Create several decks at once. Each deck is a card with a name, a type (cards or quiz) and its own
 * list of entries, every one a set of boxes. Decks with nothing typed in them are skipped.
 */
@Composable
fun BatchAddDecksScreen(
    vm: MainViewModel,
    folder: Folder,
    onDone: () -> Unit
) {
    var decks by rememberSaveable { mutableStateOf(listOf(DeckDraft())) }
    val ready = decks.filter { !it.isBlank() }
    val hasProblem = ready.any { it.hasProblem() }

    ClearyListScreen(
        title = "Batch Add Decks",
        subtitle = "New decks go into \"${folder.name}\"",
        onBack = onDone,
        bottomBar = {
            ClearyActionBar {
                if (hasProblem) {
                    Text(
                        "Fix the highlighted boxes to continue.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                }
                PillButton(
                    text = "Create ${ready.size} deck${if (ready.size == 1) "" else "s"}",
                    onClick = {
                        vm.addDeckBatch(folder.id, ready.map { it.toParsed() }, folder.defaultScoringEnabled)
                        onDone()
                    },
                    enabled = ready.isNotEmpty() && !hasProblem
                )
            }
        }
    ) {
        decks.forEachIndexed { deckIndex, deck ->
            item(key = "deck-$deckIndex") {
                EntryCard(
                    title = "Deck ${deckIndex + 1}",
                    topSpacing = if (deckIndex == 0) 0.dp else 24.dp,
                    onRemove = if (decks.size > 1) {
                        { decks = decks.removedAt(deckIndex) }
                    } else {
                        null
                    }
                ) {
                    ClearyTextField(
                        value = deck.name,
                        onValueChange = { value -> decks = decks.replacedAt(deckIndex) { it.copy(name = value) } },
                        label = "Deck name",
                        singleLine = true,
                        isError = deck.nameProblem() != null,
                        supportingText = deck.nameProblem(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    SegmentedControl(
                        options = listOf("Cards", "Quiz"),
                        selectedIndex = if (deck.type == DeckType.CARD) 0 else 1,
                        onSelect = { index ->
                            val type = if (index == 0) DeckType.CARD else DeckType.QUIZ
                            decks = decks.replacedAt(deckIndex) { it.copy(type = type) }
                        }
                    )
                }
            }

            if (deck.type == DeckType.CARD) {
                deck.cards.forEachIndexed { cardIndex, card ->
                    item(key = "deck-$deckIndex-card-$cardIndex") {
                        EntryCard(
                            title = "Card ${cardIndex + 1}",
                            topSpacing = 10.dp,
                            onRemove = if (deck.cards.size > 1) {
                                {
                                    decks = decks.replacedAt(deckIndex) { it.copy(cards = it.cards.removedAt(cardIndex)) }
                                }
                            } else {
                                null
                            }
                        ) {
                            CardEntryFields(card) { updated ->
                                decks = decks.replacedAt(deckIndex) {
                                    it.copy(cards = it.cards.replacedAt(cardIndex) { updated })
                                }
                            }
                        }
                    }
                }
                item(key = "deck-$deckIndex-add") {
                    AddEntryButton("Add card", topSpacing = 10.dp) {
                        decks = decks.replacedAt(deckIndex) { it.copy(cards = it.cards + CardDraft()) }
                    }
                }
            } else {
                deck.questions.forEachIndexed { questionIndex, question ->
                    item(key = "deck-$deckIndex-question-$questionIndex") {
                        EntryCard(
                            title = "Question ${questionIndex + 1}",
                            topSpacing = 10.dp,
                            onRemove = if (deck.questions.size > 1) {
                                {
                                    decks = decks.replacedAt(deckIndex) {
                                        it.copy(questions = it.questions.removedAt(questionIndex))
                                    }
                                }
                            } else {
                                null
                            }
                        ) {
                            QuestionEntryFields(question) { updated ->
                                decks = decks.replacedAt(deckIndex) {
                                    it.copy(questions = it.questions.replacedAt(questionIndex) { updated })
                                }
                            }
                        }
                    }
                }
                item(key = "deck-$deckIndex-add") {
                    AddEntryButton("Add question", topSpacing = 10.dp) {
                        decks = decks.replacedAt(deckIndex) { it.copy(questions = it.questions + QuestionDraft()) }
                    }
                }
            }
        }

        item(key = "add-deck") {
            AddEntryButton("Add another deck", topSpacing = 24.dp) { decks = decks + DeckDraft() }
        }
    }
}
