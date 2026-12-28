package com.cleary.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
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
import com.cleary.app.data.Deck
import com.cleary.app.data.DeckType
import com.cleary.app.data.Folder
import com.cleary.app.ui.components.Chevron
import com.cleary.app.ui.components.ClearyListScreen
import com.cleary.app.ui.components.ClearyRow
import com.cleary.app.ui.components.ClearyTextField
import com.cleary.app.ui.components.CountBadge
import com.cleary.app.ui.components.EmptyState
import com.cleary.app.ui.components.LetterTile
import com.cleary.app.ui.components.QuizTint
import com.cleary.app.ui.components.groupedItems

@Composable
fun DeckListScreen(
    vm: MainViewModel,
    folder: Folder,
    onBack: () -> Unit,
    onOpenFolderSettings: () -> Unit,
    onOpenDeck: (Deck) -> Unit,
    onOpenDeckSettings: (Deck) -> Unit,
    onBatchAddDecks: () -> Unit,
    onBatchAddToExistingDeck: () -> Unit
) {
    val decks by vm.observeDecks(folder.id).collectAsState(initial = emptyList())
    val liveFolder by vm.observeFolder(folder.id).collectAsState(initial = folder)
    var showAddMenu by remember { mutableStateOf(false) }
    var showNewDeckDialog by remember { mutableStateOf(false) }

    ClearyListScreen(
        title = liveFolder?.name ?: folder.name,
        subtitle = "${decks.size} deck${if (decks.size == 1) "" else "s"}",
        onBack = onBack,
        actions = {
            IconButton(onClick = onOpenFolderSettings) {
                Icon(Icons.Default.Settings, contentDescription = "Folder settings")
            }
            IconButton(onClick = { showAddMenu = true }) {
                Icon(Icons.Default.Add, contentDescription = "Add")
            }
        }
    ) {
        if (decks.isEmpty()) {
            item(key = "__empty") {
                EmptyState(
                    title = "No decks yet",
                    message = "Add a card deck for flashcards or a quiz deck for multiple choice.",
                    actionLabel = "New deck",
                    onAction = { showNewDeckDialog = true }
                )
            }
        } else {
            groupedItems(decks, key = { it.id }, dividerStart = 68.dp) { deck ->
                DeckRow(
                    vm = vm,
                    deck = deck,
                    onClick = { onOpenDeck(deck) },
                    onLongClick = { onOpenDeckSettings(deck) }
                )
            }
        }
    }

    if (showAddMenu) {
        OptionsDialog(
            title = "Add",
            options = listOf(
                DialogOption("New Deck", "Create a single empty card deck or quiz deck") { showNewDeckDialog = true },
                DialogOption("Batch Add Decks", "Paste text to create several new decks with content at once") { onBatchAddDecks() },
                DialogOption("Batch Add to Existing Deck", "Paste cards or questions into a deck you already have") { onBatchAddToExistingDeck() }
            ),
            onDismiss = { showAddMenu = false }
        )
    }

    if (showNewDeckDialog) {
        NewDeckDialog(
            defaultScoringEnabled = liveFolder?.defaultScoringEnabled ?: true,
            onDismiss = { showNewDeckDialog = false },
            onCreate = { name, type, scoringEnabled ->
                vm.addDeck(folder.id, name, type, scoringEnabled)
                showNewDeckDialog = false
            }
        )
    }
}

@Composable
private fun NewDeckDialog(
    defaultScoringEnabled: Boolean,
    onDismiss: () -> Unit,
    onCreate: (String, DeckType, Boolean) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var type by remember { mutableStateOf(DeckType.CARD) }
    var scoringEnabled by remember { mutableStateOf(defaultScoringEnabled) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New deck") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                ClearyTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = "Deck name",
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = type == DeckType.CARD, onClick = { type = DeckType.CARD }, label = { Text("Card deck") })
                    FilterChip(selected = type == DeckType.QUIZ, onClick = { type = DeckType.QUIZ }, label = { Text("Quiz deck") })
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Enable scoring", modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
                    Switch(checked = scoringEnabled, onCheckedChange = { scoringEnabled = it })
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onCreate(name, type, scoringEnabled) }) { Text("Create") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun DeckRow(vm: MainViewModel, deck: Deck, onClick: () -> Unit, onLongClick: () -> Unit) {
    val isCards = deck.type == DeckType.CARD
    val count by (if (isCards) vm.observeCardCount(deck.id) else vm.observeQuestionCount(deck.id))
        .collectAsState(initial = 0)
    val dueCount by (if (isCards) vm.observeCardDueCount(deck.id) else vm.observeQuestionDueCount(deck.id))
        .collectAsState(initial = 0)

    val itemWord = if (isCards) "card" else "question"
    val subtitle = "$count $itemWord${if (count == 1) "" else "s"}" +
        (if (dueCount > 0) " · $dueCount due" else "") +
        (if (!deck.scoringEnabled) " · scoring off" else "")

    ClearyRow(
        title = deck.name,
        subtitle = subtitle,
        leading = {
            LetterTile(
                text = deck.name.trim().take(1).uppercase(),
                tint = if (isCards) MaterialTheme.colorScheme.primary else QuizTint
            )
        },
        trailing = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                if (dueCount > 0) CountBadge(dueCount)
                Chevron()
            }
        },
        onClick = onClick,
        onLongClick = onLongClick
    )
}
