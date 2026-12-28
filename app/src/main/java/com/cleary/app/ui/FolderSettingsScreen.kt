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
import com.cleary.app.data.Folder

@OptIn(ExperimentalMaterial3Api::class)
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

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Folder settings") },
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
                    if (it.isNotBlank()) vm.updateFolder(current.copy(name = it))
                },
                label = { Text("Folder name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Card(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Score new decks by default", style = MaterialTheme.typography.bodyLarge)
                        Text(
                            "Applies when you create a new deck in this folder. Each deck can still override it.",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    Switch(
                        checked = current.defaultScoringEnabled,
                        onCheckedChange = { vm.updateFolder(current.copy(defaultScoringEnabled = it)) }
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
                Text("Delete folder")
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
