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
import com.cleary.app.data.Folder
import com.cleary.app.ui.components.ClearyListScreen
import com.cleary.app.ui.components.ClearyRow
import com.cleary.app.ui.components.GroupCard
import com.cleary.app.ui.components.GroupTextField
import com.cleary.app.ui.components.SectionFooter
import com.cleary.app.ui.components.SectionHeader

@Composable
fun FolderSettingsScreen(
    vm: MainViewModel,
    folder: Folder,
    onBack: () -> Unit,
    onFolderDeleted: () -> Unit
) {
    val liveFolder by vm.observeFolder(folder.id).collectAsState(initial = folder)
    val current = liveFolder ?: folder

    var name by remember(current.id) { mutableStateOf(current.name) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    ClearyListScreen(title = "Folder Settings", subtitle = current.name, onBack = onBack) {
        item { SectionHeader("Name") }
        item {
            GroupCard {
                GroupTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        if (it.isNotBlank()) vm.updateFolder(current.copy(name = it))
                    },
                    placeholder = "Folder name"
                )
            }
        }

        item { Spacer(Modifier.height(24.dp)) }
        item {
            GroupCard {
                ClearyRow(
                    title = "Score new decks by default",
                    trailing = {
                        Switch(
                            checked = current.defaultScoringEnabled,
                            onCheckedChange = { vm.updateFolder(current.copy(defaultScoringEnabled = it)) }
                        )
                    }
                )
            }
        }
        item { SectionFooter("Applies when you create a new deck in this folder. Each deck can still override it.") }

        item { Spacer(Modifier.height(32.dp)) }
        item {
            GroupCard {
                ClearyRow(
                    title = "Delete Folder",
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
            text = { Text("This deletes every deck, card, and question inside this folder. This can't be undone.") },
            confirmButton = {
                TextButton(onClick = {
                    vm.deleteFolder(current)
                    showDeleteConfirm = false
                    onFolderDeleted()
                }) { Text("Delete", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text("Cancel") }
            }
        )
    }
}
