package com.cleary.app.ui

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.cleary.app.MainViewModel
import com.cleary.app.batch.BatchFormat
import com.cleary.app.settings.AppSettings
import com.cleary.app.ui.components.ClearyActionBar
import com.cleary.app.ui.components.ClearyListScreen
import com.cleary.app.ui.components.ClearyTextField
import com.cleary.app.ui.components.PillButton

/** Paste folder names, split by a symbol of the user's choice. */
@Composable
fun BatchAddFoldersScreen(
    vm: MainViewModel,
    settings: AppSettings,
    onDone: () -> Unit
) {
    var text by rememberSaveable { mutableStateOf("") }
    val config = settings.batchFormat
    val separatorProblem = BatchFormat.separatorProblem(config.folderSeparator)
    val names = if (separatorProblem == null) BatchFormat.parseNames(text, config.folderSeparator) else emptyList()

    ClearyListScreen(
        title = "Batch Add Folders",
        subtitle = "Paste the names",
        onBack = onDone,
        bottomBar = {
            ClearyActionBar {
                PillButton(
                    text = "Create ${names.size} folder${if (names.size == 1) "" else "s"}",
                    onClick = {
                        vm.addFoldersBatch(names)
                        onDone()
                    },
                    enabled = names.isNotEmpty()
                )
            }
        }
    ) {
        item(key = "format") {
            BatchCard("Format") {
                ClearyTextField(
                    value = config.folderSeparator,
                    onValueChange = { settings.updateBatchFormat(config.copy(folderSeparator = it)) },
                    label = "Between folders",
                    placeholder = "\\n",
                    singleLine = true,
                    isError = separatorProblem != null,
                    supportingText = separatorProblem ?: "\\n = new line, or a symbol such as , or ;",
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
        item(key = "text") {
            BatchCard("Paste here", topSpacing = 16.dp) {
                ClearyTextField(
                    value = text,
                    onValueChange = { text = it },
                    label = "Paste folder names here",
                    minLines = 8,
                    supportingText = "${names.size} folder${if (names.size == 1) "" else "s"} found",
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
