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
import com.cleary.app.batch.DeckDraft
import com.cleary.app.batch.PhotoPool
import com.cleary.app.batch.PickedPhoto
import com.cleary.app.batch.parse
import com.cleary.app.batch.removedAt
import com.cleary.app.batch.replacedAt
import com.cleary.app.data.DeckType
import com.cleary.app.data.Folder
import com.cleary.app.settings.AppSettings
import com.cleary.app.ui.components.ClearyActionBar
import com.cleary.app.ui.components.ClearyListScreen
import com.cleary.app.ui.components.ClearyTextField
import com.cleary.app.ui.components.PillButton
import com.cleary.app.ui.components.PillKind
import com.cleary.app.ui.components.SegmentedControl

/**
 * Create several decks at once. The format boxes at the top say how pasted text is read; each deck
 * has a name, a type and a box to paste its content into. Decks with nothing typed are skipped.
 */
@Composable
fun BatchAddDecksScreen(
    vm: MainViewModel,
    settings: AppSettings,
    folder: Folder,
    onDone: () -> Unit
) {
    var decks by rememberSaveable { mutableStateOf(listOf(DeckDraft())) }
    var photos by rememberSaveable { mutableStateOf(listOf<PickedPhoto>()) }
    val pool = PhotoPool(photos)
    val config = settings.batchFormat
    val ready = decks.filter { !it.isBlank() }
    val parsed = ready.map { it.parse(config, pool) }
    val nameMissing = ready.any { it.name.isBlank() }
    val hasProblem = nameMissing || parsed.any { it.problems.isNotEmpty() }
    val anyCards = decks.any { it.type == DeckType.CARD }
    val anyQuiz = decks.any { it.type == DeckType.QUIZ }

    ClearyListScreen(
        title = "Batch Add Decks",
        subtitle = "New decks go into \"${folder.name}\"",
        onBack = onDone,
        bottomBar = {
            ClearyActionBar {
                if (hasProblem) {
                    Text(
                        "Fix the highlighted parts to continue.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                }
                PillButton(
                    text = "Create ${ready.size} deck${if (ready.size == 1) "" else "s"}",
                    onClick = {
                        vm.addDeckBatch(folder.id, parsed.map { it.deck }, folder.defaultScoringEnabled, pool)
                        onDone()
                    },
                    enabled = ready.isNotEmpty() && !hasProblem
                )
            }
        }
    ) {
        decks.forEachIndexed { index, deck ->
            item(key = "deck-$index") {
                val result = deck.parse(config, pool)
                val noun = if (deck.type == DeckType.CARD) "card" else "question"
                BatchCard("Deck ${index + 1}", topSpacing = if (index == 0) 0.dp else 24.dp) {
                    ClearyTextField(
                        value = deck.name,
                        onValueChange = { v -> decks = decks.replacedAt(index) { it.copy(name = v) } },
                        label = "Deck name",
                        singleLine = true,
                        isError = !deck.isBlank() && deck.name.isBlank(),
                        supportingText = if (!deck.isBlank() && deck.name.isBlank()) "Give the deck a name" else null,
                        modifier = Modifier.fillMaxWidth()
                    )
                    SegmentedControl(
                        options = listOf("Cards", "Quiz"),
                        selectedIndex = if (deck.type == DeckType.CARD) 0 else 1,
                        onSelect = { i ->
                            val type = if (i == 0) DeckType.CARD else DeckType.QUIZ
                            decks = decks.replacedAt(index) { it.copy(type = type) }
                        }
                    )
                    ClearyTextField(
                        value = deck.content,
                        onValueChange = { v -> decks = decks.replacedAt(index) { it.copy(content = v) } },
                        label = "Paste ${noun}s here",
                        minLines = 8,
                        supportingText = "${result.count} $noun${if (result.count == 1) "" else "s"} found",
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (deck.content.isNotBlank()) ParseProblems(result.problems)
                    if (decks.size > 1) {
                        PillButton(
                            text = "Remove deck",
                            onClick = { decks = decks.removedAt(index) },
                            kind = PillKind.Tonal
                        )
                    }
                }
            }
        }

        item(key = "add-deck") {
            PillButton(
                text = "Add another deck",
                onClick = { decks = decks + DeckDraft() },
                kind = PillKind.Tonal,
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 24.dp)
            )
        }

        if (anyCards) {
            item(key = "card-format") {
                BatchCard("Card format", topSpacing = 24.dp) {
                    CardFormatFields(config) { settings.updateBatchFormat(it) }
                }
            }
        }
        if (anyQuiz) {
            item(key = "quiz-format") {
                BatchCard("Quiz format", topSpacing = 16.dp) {
                    QuizFormatFields(config) { settings.updateBatchFormat(it) }
                }
            }
        }

        item(key = "photos") {
            PhotoPoolCard(
                photos = photos,
                onChange = { photos = it },
                topSpacing = 24.dp
            )
        }

    }
}
