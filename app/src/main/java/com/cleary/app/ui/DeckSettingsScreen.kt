package com.cleary.app.ui

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.AlertDialog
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.cleary.app.MainViewModel
import com.cleary.app.data.Deck
import com.cleary.app.data.DeckType
import com.cleary.app.ui.components.ClearyListScreen
import com.cleary.app.ui.components.ClearyRow
import com.cleary.app.ui.components.GroupCard
import com.cleary.app.ui.components.GroupDivider
import com.cleary.app.ui.components.GroupTextField
import com.cleary.app.ui.components.SectionFooter
import com.cleary.app.ui.components.SectionHeader
import com.cleary.app.ui.components.clearyMuted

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

    ClearyListScreen(title = "Deck Settings", subtitle = current.name, onBack = onBack) {
        item { SectionHeader("Name") }
        item {
            GroupCard {
                GroupTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        if (it.isNotBlank()) vm.updateDeck(current.copy(name = it))
                    },
                    placeholder = "Deck name"
                )
            }
        }

        item { Spacer(Modifier.height(24.dp)) }
        item {
            GroupCard {
                ClearyRow(
                    title = "Type",
                    trailing = {
                        Text(
                            if (current.type == DeckType.CARD) "Card deck" else "Quiz deck",
                            style = MaterialTheme.typography.bodyLarge,
                            color = clearyMuted()
                        )
                    }
                )
                GroupDivider()
                ClearyRow(
                    title = "Enable scoring",
                    trailing = {
                        Switch(
                            checked = current.scoringEnabled,
                            onCheckedChange = { vm.updateDeck(current.copy(scoringEnabled = it)) }
                        )
                    }
                )
            }
        }
        item { SectionFooter("Shows a score summary at the end of each review session for this deck.") }

        item { Spacer(Modifier.height(32.dp)) }
        item {
            GroupCard {
                ClearyRow(
                    title = "Delete Deck",
                    titleColor = MaterialTheme.colorScheme.error,
                    onClick = { showDeleteConfirm = true }
                )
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
