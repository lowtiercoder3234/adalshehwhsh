package com.cleary.app.ui

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.cleary.app.MainViewModel
import com.cleary.app.batch.BatchFormat
import com.cleary.app.ui.components.ClearyPlainScreen
import com.cleary.app.ui.components.ClearyTextField
import com.cleary.app.ui.components.PillButton
import com.cleary.app.ui.components.clearyMuted

@Composable
fun BatchAddFoldersScreen(
    vm: MainViewModel,
    onDone: () -> Unit
) {
    var text by remember { mutableStateOf("") }
    val parsedNames = remember(text) { BatchFormat.parseFolderNames(text) }
    val countLabel = "${parsedNames.size} folder${if (parsedNames.size == 1) "" else "s"}"

    ClearyPlainScreen(title = "Batch Add Folders", onBack = onDone) {
        Text(
            "Type or paste one folder name per line.",
            style = MaterialTheme.typography.bodyMedium,
            color = clearyMuted()
        )
        Spacer(Modifier.height(12.dp))

        ClearyTextField(
            value = text,
            onValueChange = { text = it },
            label = "Folder names",
            placeholder = "Spanish\nBiology\nDriving test prep",
            modifier = Modifier.fillMaxWidth().weight(1f)
        )

        Spacer(Modifier.height(12.dp))
        Text(
            "$countLabel will be created",
            style = MaterialTheme.typography.bodyMedium,
            color = clearyMuted()
        )
        Spacer(Modifier.height(12.dp))

        PillButton(
            text = "Create $countLabel",
            onClick = {
                vm.addFoldersBatch(parsedNames)
                onDone()
            },
            enabled = parsedNames.isNotEmpty()
        )
    }
}
