package com.cleary.app.ui

import com.cleary.app.ui.components.ClearyFab
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.cleary.app.MainViewModel
import com.cleary.app.data.Deck

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CardListScreen(
    vm: MainViewModel,
    deck: Deck,
    onBack: () -> Unit,
    onOpenDeckSettings: () -> Unit,
    onStartReview: () -> Unit
) {
    val cards by vm.observeCards(deck.id).collectAsState(initial = emptyList())
    val dueCount by vm.observeCardDueCount(deck.id).collectAsState(initial = 0)
    var showAddDialog by remember { mutableStateOf(false) }
    var front by remember { mutableStateOf("") }
    var back by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(deck.name) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = onOpenDeckSettings) {
                        Icon(Icons.Default.Settings, contentDescription = "Deck settings")
                    }
                }
            )
        },
        floatingActionButton = {
            ClearyFab(onClick = { showAddDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "Add card")
            }
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            Button(
                onClick = onStartReview,
                enabled = dueCount > 0,
                modifier = Modifier.fillMaxWidth().padding(12.dp)
            ) {
                Text(if (dueCount > 0) "Start review ($dueCount due)" else "No cards due")
            }

            if (cards.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No cards yet in this deck.")
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(cards, key = { it.id }) { card ->
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(card.front, style = MaterialTheme.typography.bodyLarge)
                                    Text(card.back, style = MaterialTheme.typography.bodyMedium)
                                }
                                IconButton(onClick = { vm.deleteCard(card) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete card")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("New card") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = front, onValueChange = { front = it }, label = { Text("Front") })
                    OutlinedTextField(value = back, onValueChange = { back = it }, label = { Text("Back") })
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    vm.addCard(deck.id, front, back)
                    front = ""
                    back = ""
                    showAddDialog = false
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("Cancel") }
            }
        )
    }
}
