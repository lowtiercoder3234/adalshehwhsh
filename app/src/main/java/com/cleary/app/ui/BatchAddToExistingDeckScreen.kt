package com.cleary.app.ui

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.cleary.app.MainViewModel
import com.cleary.app.batch.BatchFormat
import com.cleary.app.data.Deck
import com.cleary.app.data.DeckType
import com.cleary.app.data.Folder
import com.cleary.app.ui.components.Chevron
import com.cleary.app.ui.components.ClearyListScreen
import com.cleary.app.ui.components.ClearyPlainScreen
import com.cleary.app.ui.components.ClearyRow
import com.cleary.app.ui.components.ClearyTextField
import com.cleary.app.ui.components.EmptyState
import com.cleary.app.ui.components.LetterTile
import com.cleary.app.ui.components.PillButton
import com.cleary.app.ui.components.QuizTint
import com.cleary.app.ui.components.clearyMuted
import com.cleary.app.ui.components.groupedItems

private const val cardFormatSample = "Front text::Back text"
private val quizFormatSample = """
    Q: Question text
    A) First option
    B) Second option
    ANSWER: A
""".trimIndent()

/**
 * Step 1: pick which existing deck to add content to.
 * Step 2: paste text in the format matching that deck's type (card or quiz).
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
    } else {
        BatchPasteForDeck(vm = vm, deck = deck, onBack = { selectedDeck = null }, onDone = onDone)
    }
}

@Composable
private fun BatchPasteForDeck(
    vm: MainViewModel,
    deck: Deck,
    onBack: () -> Unit,
    onDone: () -> Unit
) {
    var text by remember { mutableStateOf("") }
    var showGuide by remember { mutableStateOf(false) }

    val cardResult = remember(text, deck.type) { if (deck.type == DeckType.CARD) BatchFormat.parseCards(text) else null }
    val quizResult = remember(text, deck.type) { if (deck.type == DeckType.QUIZ) BatchFormat.parseQuestions(text) else null }
    val itemCount = cardResult?.items?.size ?: quizResult?.items?.size ?: 0
    val issues = cardResult?.issues ?: quizResult?.issues ?: emptyList()
    val isCards = deck.type == DeckType.CARD

    ClearyPlainScreen(title = deck.name, onBack = onBack) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                "Adding to a ${if (isCards) "card" else "quiz"} deck.",
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.bodyMedium,
                color = clearyMuted()
            )
            TextButton(onClick = { showGuide = !showGuide }) { Text(if (showGuide) "Hide format" else "Show format") }
        }

        if (showGuide) {
            CodeBlock(if (isCards) cardFormatSample else quizFormatSample)
            Spacer(Modifier.height(8.dp))
        }

        ClearyTextField(
            value = text,
            onValueChange = { text = it },
            label = if (isCards) "Cards (one per line)" else "Questions (blocks separated by a blank line)",
            placeholder = if (isCards) cardFormatSample else quizFormatSample,
            modifier = Modifier.fillMaxWidth().weight(1f)
        )

        Spacer(Modifier.height(12.dp))

        if (issues.isNotEmpty()) {
            IssueBox(count = issues.size, messages = issues.map { it.message })
            Spacer(Modifier.height(8.dp))
        }

        Text(
            "$itemCount item${if (itemCount == 1) "" else "s"} will be added",
            style = MaterialTheme.typography.bodyMedium,
            color = clearyMuted()
        )
        Spacer(Modifier.height(12.dp))

        PillButton(
            text = "Add $itemCount item${if (itemCount == 1) "" else "s"}",
            onClick = {
                when (deck.type) {
                    DeckType.CARD -> cardResult?.let { vm.addParsedCards(deck.id, it.items) }
                    DeckType.QUIZ -> quizResult?.let { vm.addParsedQuestions(deck.id, it.items) }
                }
                onDone()
            },
            enabled = itemCount > 0
        )
    }
}
