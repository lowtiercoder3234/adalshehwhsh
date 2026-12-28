package com.cleary.app.ui

import com.cleary.app.ui.components.ClearyFab
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.cleary.app.MainViewModel
import com.cleary.app.data.Folder

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FolderListScreen(
    vm: MainViewModel,
    onOpenFolder: (Folder) -> Unit,
    onOpenFolderSettings: (Folder) -> Unit,
    onBatchAddFolders: () -> Unit
) {
    val folders by vm.observeFolders().collectAsState(initial = emptyList())
    var showAddMenu by remember { mutableStateOf(false) }
    var showNewFolderDialog by remember { mutableStateOf(false) }
    var newFolderName by remember { mutableStateOf("") }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Cleary") }) },
        floatingActionButton = {
            ClearyFab(onClick = { showAddMenu = true }) {
                Icon(Icons.Default.Add, contentDescription = "Add")
            }
        }
    ) { padding ->
        if (folders.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text("No folders yet. Tap + to create one.")
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(folders, key = { it.id }) { folder ->
                    FolderRow(
                        vm = vm,
                        folder = folder,
                        onClick = { onOpenFolder(folder) },
                        onSettings = { onOpenFolderSettings(folder) }
                    )
                }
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
                OutlinedTextField(
                    value = newFolderName,
                    onValueChange = { newFolderName = it },
                    label = { Text("Folder name") },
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
private fun FolderRow(vm: MainViewModel, folder: Folder, onClick: () -> Unit, onSettings: () -> Unit) {
    val deckCount by vm.observeDeckCount(folder.id).collectAsState(initial = 0)

    Card(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(folder.name, style = MaterialTheme.typography.titleMedium)
                Text("$deckCount deck${if (deckCount == 1) "" else "s"}", style = MaterialTheme.typography.bodySmall)
            }
            IconButton(onClick = onSettings) {
                Icon(Icons.Default.Settings, contentDescription = "Folder settings")
            }
        }
    }
}
