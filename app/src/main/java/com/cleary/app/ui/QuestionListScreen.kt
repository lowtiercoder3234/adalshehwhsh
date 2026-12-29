package com.cleary.app.ui

import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.cleary.app.MainViewModel
import com.cleary.app.data.Deck
import com.cleary.app.ui.components.ClearyActionBar
import com.cleary.app.ui.components.ClearyListScreen
import com.cleary.app.ui.components.ClearyRow
import com.cleary.app.ui.components.ClearyTextField
import com.cleary.app.ui.components.EmptyState
import com.cleary.app.ui.components.PhotoPickRow
import com.cleary.app.ui.components.PhotoTile
import com.cleary.app.ui.components.PillButton
import com.cleary.app.ui.components.clearyMuted
import com.cleary.app.ui.components.groupedItems

@Composable
fun QuestionListScreen(
    vm: MainViewModel,
    deck: Deck,
    onBack: () -> Unit,
    onOpenDeckSettings: () -> Unit,
    onStartQuiz: () -> Unit
) {
    val questions by vm.observeQuestions(deck.id).collectAsState(initial = emptyList())
    val dueCount by vm.observeQuestionDueCount(deck.id).collectAsState(initial = 0)
    var showAddDialog by remember { mutableStateOf(false) }

    ClearyListScreen(
        title = deck.name,
        subtitle = "${questions.size} question${if (questions.size == 1) "" else "s"}",
        onBack = onBack,
        actions = {
            IconButton(onClick = onOpenDeckSettings) {
                Icon(Icons.Default.Settings, contentDescription = "Deck settings")
            }
            IconButton(onClick = { showAddDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "Add question")
            }
        },
        bottomBar = {
            ClearyActionBar {
                PillButton(
                    text = if (dueCount > 0) "Start quiz · $dueCount due" else "Practice all questions",
                    onClick = onStartQuiz,
                    enabled = questions.isNotEmpty()
                )
            }
        }
    ) {
        if (questions.isEmpty()) {
            item(key = "__empty") {
                EmptyState(
                    title = "No questions yet",
                    message = "Add your first question with the + button.",
                    actionLabel = "New question",
                    onAction = { showAddDialog = true }
                )
            }
        } else {
            groupedItems(questions, key = { it.id }) { question ->
                val correctText = question.options.getOrNull(question.correctOptionIndex)
                val image = question.questionImage
                val thumb: (@Composable () -> Unit)? = if (image != null) {
                    { PhotoTile(image) }
                } else {
                    null
                }
                ClearyRow(
                    title = question.questionText.ifEmpty { "Photo question" },
                    leading = thumb,
                    subtitle = if (correctText != null) {
                        "Answer: $correctText · ${question.options.size} choices"
                    } else {
                        null
                    },
                    trailing = {
                        IconButton(onClick = { vm.deleteQuestion(question) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete question", tint = clearyMuted())
                        }
                    }
                )
            }
        }
    }

    if (showAddDialog) {
        AddQuestionDialog(
            onDismiss = { showAddDialog = false },
            onCreate = { questionText, options, correctIndex, photo ->
                vm.addQuestion(deck.id, questionText, options, correctIndex, photo)
                showAddDialog = false
            }
        )
    }
}

@Composable
private fun AddQuestionDialog(
    onDismiss: () -> Unit,
    onCreate: (String, List<String>, Int, Uri?) -> Unit
) {
    var questionText by remember { mutableStateOf("") }
    val optionTexts = remember { mutableStateListOf("", "") }
    var correctIndex by remember { mutableStateOf(0) }
    var photo by remember { mutableStateOf<Uri?>(null) }
    var photoName by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New question") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ClearyTextField(
                    value = questionText,
                    onValueChange = { questionText = it },
                    label = "Question",
                    modifier = Modifier.fillMaxWidth()
                )
                PhotoPickRow(
                    label = "Photo",
                    pickedName = photoName,
                    onPicked = { uri, name -> photo = uri; photoName = name },
                    onClear = { photo = null; photoName = null }
                )
                Text(
                    "Select the correct option",
                    style = androidx.compose.material3.MaterialTheme.typography.bodySmall,
                    color = clearyMuted(),
                    modifier = Modifier.padding(top = 4.dp)
                )
                optionTexts.forEachIndexed { index, text ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(selected = correctIndex == index, onClick = { correctIndex = index })
                        ClearyTextField(
                            value = text,
                            onValueChange = { optionTexts[index] = it },
                            label = "Option ${('A' + index)}",
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                        if (optionTexts.size > 2) {
                            IconButton(onClick = {
                                optionTexts.removeAt(index)
                                if (correctIndex >= optionTexts.size) correctIndex = optionTexts.size - 1
                            }) {
                                Icon(Icons.Default.Close, contentDescription = "Remove option")
                            }
                        }
                    }
                }
                if (optionTexts.size < 6) {
                    TextButton(onClick = { optionTexts.add("") }) { Text("+ Add option") }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                onCreate(questionText, optionTexts.toList(), correctIndex, photo)
            }) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
