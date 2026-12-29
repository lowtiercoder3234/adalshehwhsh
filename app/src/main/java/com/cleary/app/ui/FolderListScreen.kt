package com.cleary.app.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.dp
import com.cleary.app.MainViewModel
import com.cleary.app.data.Folder
import com.cleary.app.ui.components.Chevron
import com.cleary.app.ui.components.ClearyListScreen
import com.cleary.app.ui.components.ClearyRow
import com.cleary.app.ui.components.ClearyTextField
import com.cleary.app.ui.components.EmptyState
import com.cleary.app.ui.components.FolderIcon
import com.cleary.app.ui.components.IconTile
import com.cleary.app.ui.components.PhotoTile
import com.cleary.app.ui.components.groupedItems

@Composable
fun FolderListScreen(
    vm: MainViewModel,
    onOpenFolder: (Folder) -> Unit,
    onOpenFolderSettings: (Folder) -> Unit,
    onBatchAddFolders: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenMenu: () -> Unit,
    userName: String
) {
    val folders by vm.observeFolders().collectAsState(initial = emptyList())
    var showAddMenu by remember { mutableStateOf(false) }
    var showNewFolderDialog by remember { mutableStateOf(false) }
    var newFolderName by remember { mutableStateOf("") }

    ClearyListScreen(
        title = "Folders",
        subtitle = if (userName.isNotBlank()) "Hi, $userName" else null,
        actions = {
            IconButton(onClick = onOpenMenu) {
                Icon(Icons.Default.Menu, contentDescription = "Menu")
            }
            IconButton(onClick = onOpenSettings) {
                Icon(Icons.Default.Settings, contentDescription = "Settings")
            }
            IconButton(onClick = { showAddMenu = true }) {
                Icon(Icons.Default.Add, contentDescription = "Add")
            }
        }
    ) {
        if (folders.isEmpty()) {
            item(key = "__empty") {
                EmptyState(
                    title = "No folders yet",
                    message = "Folders keep your decks organized. Create one to get started.",
                    actionLabel = "New folder",
                    onAction = { showNewFolderDialog = true }
                )
            }
        } else {
            groupedItems(folders, key = { it.id }, dividerStart = 68.dp) { folder ->
                FolderRow(
                    vm = vm,
                    folder = folder,
                    onClick = { onOpenFolder(folder) },
                    onLongClick = { onOpenFolderSettings(folder) }
                )
            }
        }
    }

    if (showAddMenu) {
        OptionsDialog(
            title = "Add",
            options = listOf(
                DialogOption("New Folder", "Create a single empty folder") { showNewFolderDialog = true },
                DialogOption("Batch Add Folders", "Paste a list of names, one folder per line") { onBatchAddFolders() }
            ),
            onDismiss = { showAddMenu = false }
        )
    }

    if (showNewFolderDialog) {
        AlertDialog(
            onDismissRequest = { showNewFolderDialog = false },
            title = { Text("New folder") },
            text = {
                ClearyTextField(
                    value = newFolderName,
                    onValueChange = { newFolderName = it },
                    label = "Folder name",
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    vm.addFolder(newFolderName)
                    newFolderName = ""
                    showNewFolderDialog = false
                }) { Text("Create") }
            },
            dismissButton = {
                TextButton(onClick = { showNewFolderDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun FolderRow(vm: MainViewModel, folder: Folder, onClick: () -> Unit, onLongClick: () -> Unit) {
    val deckCount by vm.observeDeckCount(folder.id).collectAsState(initial = 0)

    ClearyRow(
        title = folder.name,
        subtitle = "$deckCount deck${if (deckCount == 1) "" else "s"}",
        leading = {
            if (folder.coverImage != null) PhotoTile(folder.coverImage) else IconTile(FolderIcon)
        },
        trailing = { Chevron() },
        onClick = onClick,
        onLongClick = onLongClick
    )
}
