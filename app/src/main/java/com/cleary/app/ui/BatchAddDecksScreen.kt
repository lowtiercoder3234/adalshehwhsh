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
import com.cleary.app.data.DeckType
import com.cleary.app.data.Folder

private val sampleBatchDeckText = """
    [Deck: Spanish Basics | Type: card]
    Hello::Hola
    Goodbye::Adiós

    [Deck: Spanish Grammar Quiz | Type: quiz]
    Q: Which word means "the" (masculine, singular) in Spanish?
    A) la
    B) el
    C) los
    D) las
    ANSWER: B
""".trimIndent()

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BatchAddDecksScreen(
    vm: MainViewModel,
    folder: Folder,
    onDone: () -> Unit
) {
    var text by remember { mutableStateOf("") }
    var showGuide by remember { mutableStateOf(false) }
    val result = remember(text) { BatchFormat.parseDeckBatch(text) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Batch Add Decks") },
                navigationIcon = {
                    IconButton(onClick = onDone) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Creates new decks (with their cards or questions) in \"${folder.name}\".", modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                TextButton(onClick = { showGuide = !showGuide }) { Text(if (showGuide) "Hide format" else "Show format") }
            }

            if (showGuide) {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Text(sampleBatchDeckText, modifier = Modifier.padding(12.dp), style = MaterialTheme.typography.bodySmall)
                }
            }

            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                label = { Text("Deck batch text") },
                placeholder = { Text(sampleBatchDeckText) },
                modifier = Modifier.fillMaxWidth().weight(1f)
            )

            if (result.issues.isNotEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Couldn't parse ${result.issues.size} item(s):", style = MaterialTheme.typography.labelLarge)
                        LazyColumn(modifier = Modifier.heightIn(max = 100.dp)) {
                            items(result.issues) { issue -> Text("• ${issue.message}", style = MaterialTheme.typography.bodySmall) }
                        }
                    }
                }
            }

            if (result.items.isNotEmpty()) {
                Text("Will create ${result.items.size} deck(s):", style = MaterialTheme.typography.labelLarge)
                result.items.forEach { deck ->
                    val count = if (deck.type == DeckType.CARD) deck.cards.size else deck.questions.size
                    Text("• ${deck.name} (${deck.type.name.lowercase()}, $count item(s))", style = MaterialTheme.typography.bodySmall)
                }
            }

            Button(
                onClick = {
                    vm.addDeckBatch(folder.id, result.items, folder.defaultScoringEnabled)
                    onDone()
                },
                enabled = result.items.isNotEmpty(),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Create ${result.items.size} deck${if (result.items.size == 1) "" else "s"}")
            }
        }
    }
}
