package com.cleary.app.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.cleary.app.MainViewModel
import com.cleary.app.data.Deck
import com.cleary.app.data.DeckType

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeckSettingsScreen(
    vm: MainViewModel,
    deck: Deck,
    onBack: () -> Unit,
    onDeckDeleted: () -> Unit
) {
    val liveDeck by vm.observeDeck(deck.id).collectAsState(initial = deck)
    val current = liveDeck ?: deck

    var name by remember(current.id) { mutableStateOf(current.name) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Deck settings") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = name,
                onValueChange = {
                    name = it
                    if (it.isNotBlank()) vm.updateDeck(current.copy(name = it))
                },
                label = { Text("Deck name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            AssistChip(onClick = {}, label = { Text(if (current.type == DeckType.CARD) "Card deck" else "Quiz deck") })

            Card(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Enable scoring", style = MaterialTheme.typography.bodyLarge)
                        Text(
                            "Shows a score summary at the end of each review session for this deck.",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    Switch(
                        checked = current.scoringEnabled,
                        onCheckedChange = { vm.updateDeck(current.copy(scoringEnabled = it)) }
                    )
                }
            }

            Spacer(Modifier.weight(1f))

            OutlinedButton(
                onClick = { showDeleteConfirm = true },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
            ) {
                Icon(Icons.Default.Delete, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Delete deck")
            }
        }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Delete \"${current.name}\"?") },
            text = { Text("This deletes every card or question inside this deck. This can't be undone.") },
            confirmButton = {
                TextButton(onClick = {
                    vm.deleteDeck(current)
                    showDeleteConfirm = false
                    onDeckDeleted()
                }) { Text("Delete", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text("Cancel") }
            }
        )
    }
}
