package com.cleary.app.ui

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.cleary.app.MainViewModel
import com.cleary.app.batch.removedAt
import com.cleary.app.batch.replacedAt
import com.cleary.app.ui.components.ClearyActionBar
import com.cleary.app.ui.components.ClearyListScreen
import com.cleary.app.ui.components.ClearyTextField
import com.cleary.app.ui.components.PillButton
import com.cleary.app.ui.components.clearyMuted
import com.cleary.app.ui.components.SectionFooter

/** One box per folder name. Empty boxes are ignored. */
@Composable
fun BatchAddFoldersScreen(
    vm: MainViewModel,
    onDone: () -> Unit
) {
    var names by rememberSaveable { mutableStateOf(listOf("", "", "")) }
    val ready = names.map { it.trim() }.filter { it.isNotEmpty() }

    ClearyListScreen(
        title = "Batch Add Folders",
        subtitle = "One box per folder",
        onBack = onDone,
        bottomBar = {
            ClearyActionBar {
                PillButton(
                    text = "Create ${ready.size} folder${if (ready.size == 1) "" else "s"}",
                    onClick = {
                        vm.addFoldersBatch(ready)
                        onDone()
                    },
                    enabled = ready.isNotEmpty()
                )
            }
        }
    ) {
        itemsIndexed(names) { index, name ->
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ClearyTextField(
                    value = name,
                    onValueChange = { value -> names = names.replacedAt(index) { value } },
                    label = "Folder ${index + 1}",
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                if (names.size > 1) {
                    IconButton(onClick = { names = names.removedAt(index) }) {
                        Icon(Icons.Default.Close, contentDescription = "Remove", tint = clearyMuted())
                    }
                }
            }
        }
        item {
            AddEntryButton("Add another folder", topSpacing = 8.dp) { names = names + "" }
        }
        item { SectionFooter("Boxes you leave empty are skipped.") }
    }
}
