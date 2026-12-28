package com.cleary.app.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.cleary.app.MainViewModel
import com.cleary.app.batch.BatchFormat

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BatchAddFoldersScreen(
    vm: MainViewModel,
    onDone: () -> Unit
) {
    var text by remember { mutableStateOf("") }
    val parsedNames = remember(text) { BatchFormat.parseFolderNames(text) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Batch Add Folders") },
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("One folder name per line.", style = MaterialTheme.typography.bodyMedium)
            Text("Example:\nSpanish\nBiology\nDriving test prep", style = MaterialTheme.typography.bodySmall)

            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                label = { Text("Folder names") },
                placeholder = { Text("Spanish\nBiology\nDriving test prep") },
                modifier = Modifier.fillMaxWidth().weight(1f),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Default)
            )

            Text("${parsedNames.size} folder${if (parsedNames.size == 1) "" else "s"} will be created", style = MaterialTheme.typography.labelLarge)

            Button(
                onClick = {
                    vm.addFoldersBatch(parsedNames)
                    onDone()
                },
                enabled = parsedNames.isNotEmpty(),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Create ${parsedNames.size} folder${if (parsedNames.size == 1) "" else "s"}")
            }
        }
    }
}
