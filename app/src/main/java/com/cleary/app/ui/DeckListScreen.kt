package com.cleary.app.ui

import com.cleary.app.ui.components.ClearyFab
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.cleary.app.MainViewModel
import com.cleary.app.data.Deck
import com.cleary.app.data.DeckType
import com.cleary.app.data.Folder

@OptIn(ExperimentalMaterial3Api::class)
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

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(folder.name) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = onOpenFolderSettings) {
                        Icon(Icons.Default.Settings, contentDescription = "Folder settings")
                    }
                }
            )
        },
        floatingActionButton = {
            ClearyFab(onClick = { showAddMenu = true }) {
                Icon(Icons.Default.Add, contentDescription = "Add")
            }
        }
    ) { padding ->
        if (decks.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text("No decks yet in this folder. Tap + to create one.")
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(decks, key = { it.id }) { deck ->
                    DeckRow(vm = vm, deck = deck, onClick = { onOpenDeck(deck) }, onSettings = { onOpenDeckSettings(deck) })
                }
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
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Deck name") }, singleLine = true)

                Text("Deck type", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = type == DeckType.CARD, onClick = { type = DeckType.CARD }, label = { Text("Card deck") })
                    FilterChip(selected = type == DeckType.QUIZ, onClick = { type = DeckType.QUIZ }, label = { Text("Quiz deck") })
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Enable scoring", modifier = Modifier.weight(1f))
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
private fun DeckRow(vm: MainViewModel, deck: Deck, onClick: () -> Unit, onSettings: () -> Unit) {
    val count by (if (deck.type == DeckType.CARD) vm.observeCardCount(deck.id) else vm.observeQuestionCount(deck.id))
        .collectAsState(initial = 0)
    val dueCount by (if (deck.type == DeckType.CARD) vm.observeCardDueCount(deck.id) else vm.observeQuestionDueCount(deck.id))
        .collectAsState(initial = 0)

    Card(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(deck.name, style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.width(8.dp))
                    AssistChip(
                        onClick = {},
                        label = { Text(if (deck.type == DeckType.CARD) "Cards" else "Quiz") }
                    )
                }
                val itemWord = if (deck.type == DeckType.CARD) "card" else "question"
                Text(
                    "$count ${itemWord}${if (count == 1) "" else "s"} · $dueCount due" +
                        if (!deck.scoringEnabled) " · scoring off" else "",
                    style = MaterialTheme.typography.bodySmall
                )
            }
            IconButton(onClick = onSettings) {
                Icon(Icons.Default.Settings, contentDescription = "Deck settings")
            }
        }
    }
}
