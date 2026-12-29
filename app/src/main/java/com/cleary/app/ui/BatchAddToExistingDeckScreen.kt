package com.cleary.app.ui

import androidx.compose.foundation.layout.fillMaxWidth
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
import com.cleary.app.batch.BatchFormat
import com.cleary.app.batch.PhotoPool
import com.cleary.app.batch.PickedPhoto
import com.cleary.app.data.Deck
import com.cleary.app.data.DeckType
import com.cleary.app.data.Folder
import com.cleary.app.settings.AppSettings
import com.cleary.app.ui.components.ClearyTextField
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
 * Step 2: set the format boxes and paste the text.
 */
@Composable
fun BatchAddToExistingDeckScreen(
    vm: MainViewModel,
    settings: AppSettings,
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
    } else {
        PasteForm(vm = vm, settings = settings, deck = deck, onBack = { selectedDeck = null }, onDone = onDone)
    }
}

@Composable
private fun PasteForm(vm: MainViewModel, settings: AppSettings, deck: Deck, onBack: () -> Unit, onDone: () -> Unit) {
    var text by rememberSaveable(deck.id) { mutableStateOf("") }
    var photos by rememberSaveable(deck.id) { mutableStateOf(listOf<PickedPhoto>()) }
    val pool = PhotoPool(photos)
    val config = settings.batchFormat
    val isCards = deck.type == DeckType.CARD
    val cards = if (isCards) BatchFormat.parseCards(text, config, pool) else null
    val questions = if (!isCards) BatchFormat.parseQuestions(text, config, pool) else null
    val count = cards?.items?.size ?: questions?.items?.size ?: 0
    val problems = cards?.problems ?: questions?.problems ?: emptyList()
    val noun = if (isCards) "card" else "question"

    ClearyListScreen(
        title = deck.name,
        subtitle = if (isCards) "Add cards" else "Add questions",
        onBack = onBack,
        bottomBar = {
            ClearyActionBar {
                if (problems.isNotEmpty() && text.isNotBlank()) {
                    Text(
                        "Fix the highlighted parts to continue.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                }
                PillButton(
                    text = "Add $count $noun${if (count == 1) "" else "s"}",
                    onClick = {
                        if (cards != null) vm.addParsedCards(deck.id, cards.items, pool)
                        if (questions != null) vm.addParsedQuestions(deck.id, questions.items, pool)
                        onDone()
                    },
                    enabled = count > 0 && problems.isEmpty()
                )
            }
        }
    ) {
        item(key = "format") {
            BatchCard(if (isCards) "Card format" else "Quiz format") {
                if (isCards) {
                    CardFormatFields(config) { settings.updateBatchFormat(it) }
                } else {
                    QuizFormatFields(config) { settings.updateBatchFormat(it) }
                }
            }
        }
        item(key = "text") {
            BatchCard("Paste here", topSpacing = 16.dp) {
                ClearyTextField(
                    value = text,
                    onValueChange = { text = it },
                    label = "Paste ${noun}s here",
                    minLines = 8,
                    supportingText = "$count $noun${if (count == 1) "" else "s"} found",
                    modifier = Modifier.fillMaxWidth()
                )
                if (text.isNotBlank()) ParseProblems(problems)
            }
        }
        item(key = "photos") {
            PhotoPoolCard(photos = photos, onChange = { photos = it }, topSpacing = 16.dp)
        }
    }
}
