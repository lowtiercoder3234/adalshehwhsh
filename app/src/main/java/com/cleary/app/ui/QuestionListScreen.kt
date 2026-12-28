package com.cleary.app.ui

import com.cleary.app.ui.components.ClearyFab
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.cleary.app.MainViewModel
import com.cleary.app.data.Deck

@OptIn(ExperimentalMaterial3Api::class)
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

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(deck.name) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = onOpenDeckSettings) {
                        Icon(Icons.Default.Settings, contentDescription = "Deck settings")
                    }
                }
            )
        },
        floatingActionButton = {
            ClearyFab(onClick = { showAddDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "Add question")
            }
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            Button(
                onClick = onStartQuiz,
                enabled = dueCount > 0,
                modifier = Modifier.fillMaxWidth().padding(12.dp)
            ) {
                Text(if (dueCount > 0) "Start quiz ($dueCount due)" else "No questions due")
            }

            if (questions.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No questions yet in this deck.")
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(questions, key = { it.id }) { question ->
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(question.questionText, style = MaterialTheme.typography.bodyLarge)
                                    question.options.forEachIndexed { index, option ->
                                        val isCorrect = index == question.correctOptionIndex
                                        Text(
                                            "${('A' + index)}) $option" + if (isCorrect) "  ✓" else "",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = if (isCorrect) MaterialTheme.colorScheme.primary else Color.Unspecified
                                        )
                                    }
                                }
                                IconButton(onClick = { vm.deleteQuestion(question) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete question")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddQuestionDialog(
            onDismiss = { showAddDialog = false },
            onCreate = { questionText, options, correctIndex ->
                vm.addQuestion(deck.id, questionText, options, correctIndex)
                showAddDialog = false
            }
        )
    }
}

@Composable
private fun AddQuestionDialog(
    onDismiss: () -> Unit,
    onCreate: (String, List<String>, Int) -> Unit
) {
    var questionText by remember { mutableStateOf("") }
    val optionTexts = remember { mutableStateListOf("", "") }
    var correctIndex by remember { mutableStateOf(0) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New question") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = questionText,
                    onValueChange = { questionText = it },
                    label = { Text("Question") },
                    modifier = Modifier.fillMaxWidth()
                )
                optionTexts.forEachIndexed { index, text ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(selected = correctIndex == index, onClick = { correctIndex = index })
                        OutlinedTextField(
                            value = text,
                            onValueChange = { optionTexts[index] = it },
                            label = { Text("Option ${('A' + index)}") },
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
                onCreate(questionText, optionTexts.toList(), correctIndex)
            }) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
