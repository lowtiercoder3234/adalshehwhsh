package com.cleary.app.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.cleary.app.MainViewModel
import com.cleary.app.batch.BatchFormat
import com.cleary.app.data.Deck
import com.cleary.app.data.DeckType
import com.cleary.app.data.Folder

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
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BatchAddToExistingDeckScreen(
    vm: MainViewModel,
    folder: Folder,
    onDone: () -> Unit
) {
    val decks by vm.observeDecks(folder.id).collectAsState(initial = emptyList())
    var selectedDeck by remember { mutableStateOf<Deck?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Batch Add to Existing Deck") },
                navigationIcon = {
                    IconButton(onClick = { if (selectedDeck == null) onDone() else selectedDeck = null }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        val deck = selectedDeck
        if (deck == null) {
            if (decks.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                    Text("No decks in this folder yet. Create one first.")
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(padding),
                    contentPadding = PaddingValues(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item { Text("Choose a deck to add to:", style = MaterialTheme.typography.titleMedium) }
                    items(decks, key = { it.id }) { d ->
                        Card(onClick = { selectedDeck = d }, modifier = Modifier.fillMaxWidth()) {
                            Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text(d.name, modifier = Modifier.weight(1f))
                                AssistChip(onClick = {}, label = { Text(if (d.type == DeckType.CARD) "Cards" else "Quiz") })
                            }
                        }
                    }
                }
            }
        } else {
            BatchPasteForDeck(vm = vm, deck = deck, padding = padding, onDone = onDone)
        }
    }
}

@Composable
private fun BatchPasteForDeck(
    vm: MainViewModel,
    deck: Deck,
    padding: PaddingValues,
    onDone: () -> Unit
) {
    var text by remember { mutableStateOf("") }
    var showGuide by remember { mutableStateOf(false) }

    val cardResult = remember(text, deck.type) { if (deck.type == DeckType.CARD) BatchFormat.parseCards(text) else null }
    val quizResult = remember(text, deck.type) { if (deck.type == DeckType.QUIZ) BatchFormat.parseQuestions(text) else null }
    val itemCount = cardResult?.items?.size ?: quizResult?.items?.size ?: 0
    val issues = cardResult?.issues ?: quizResult?.issues ?: emptyList()

    Column(
        modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Adding to \"${deck.name}\" (${if (deck.type == DeckType.CARD) "card deck" else "quiz deck"})", modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
            TextButton(onClick = { showGuide = !showGuide }) { Text(if (showGuide) "Hide format" else "Show format") }
        }

        if (showGuide) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Text(
                    if (deck.type == DeckType.CARD) cardFormatSample else quizFormatSample,
                    modifier = Modifier.padding(12.dp),
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        OutlinedTextField(
            value = text,
            onValueChange = { text = it },
            label = { Text(if (deck.type == DeckType.CARD) "Cards (one per line)" else "Questions (blocks separated by a blank line)") },
            placeholder = { Text(if (deck.type == DeckType.CARD) cardFormatSample else quizFormatSample) },
            modifier = Modifier.fillMaxWidth().weight(1f)
        )

        if (issues.isNotEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("Couldn't parse ${issues.size} item(s):", style = MaterialTheme.typography.labelLarge)
                    LazyColumn(modifier = Modifier.heightIn(max = 100.dp)) {
                        items(issues) { issue -> Text("• ${issue.message}", style = MaterialTheme.typography.bodySmall) }
                    }
                }
            }
        }

        Text("$itemCount item(s) will be added", style = MaterialTheme.typography.labelLarge)

        Button(
            onClick = {
                when (deck.type) {
                    DeckType.CARD -> cardResult?.let { vm.addParsedCards(deck.id, it.items) }
                    DeckType.QUIZ -> quizResult?.let { vm.addParsedQuestions(deck.id, it.items) }
                }
                onDone()
            },
            enabled = itemCount > 0,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Add $itemCount item${if (itemCount == 1) "" else "s"}")
        }
    }
}
