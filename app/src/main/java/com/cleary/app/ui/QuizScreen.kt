package com.cleary.app.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.cleary.app.MainViewModel
import com.cleary.app.data.Deck
import com.cleary.app.data.Question
import com.cleary.app.ui.theme.ClearyColors

/**
 * One quiz session: a queue of due questions, shown one at a time.
 * Selecting an option immediately reveals correct/incorrect, grades via SM-2
 * (correct -> Good, incorrect -> Again), and tracks a score if the deck has it enabled.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuizScreen(
    vm: MainViewModel,
    deck: Deck,
    onFinish: () -> Unit
) {
    var queue by remember { mutableStateOf<List<Question>?>(null) }
    var selectedIndex by remember { mutableStateOf<Int?>(null) }
    var totalAnswered by remember { mutableStateOf(0) }
    var correctCount by remember { mutableStateOf(0) }

    LaunchedEffect(deck.id) {
        queue = vm.getDueQuestions(deck.id)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Quiz: ${deck.name}") },
                navigationIcon = {
                    IconButton(onClick = onFinish) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Finish")
                    }
                }
            )
        }
    ) { padding ->
        val currentQueue = queue
        val current = currentQueue?.firstOrNull()

        Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
            when {
                currentQueue == null -> CircularProgressIndicator()
                current == null -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Done! No more questions to review.", textAlign = TextAlign.Center)
                    if (deck.scoringEnabled && totalAnswered > 0) {
                        Spacer(Modifier.height(8.dp))
                        val percent = (correctCount * 100) / totalAnswered
                        Text("Score: $correctCount/$totalAnswered correct ($percent%)", style = MaterialTheme.typography.titleMedium)
                    }
                    Spacer(Modifier.height(16.dp))
                    Button(onClick = onFinish) { Text("Back to deck") }
                }
                else -> QuizQuestionContent(
                    question = current,
                    selectedIndex = selectedIndex,
                    onSelect = { index ->
                        if (selectedIndex == null) {
                            selectedIndex = index
                            val isCorrect = index == current.correctOptionIndex
                            vm.answerQuestion(current, isCorrect)
                            totalAnswered += 1
                            if (isCorrect) correctCount += 1
                        }
                    },
                    onNext = {
                        selectedIndex = null
                        queue = currentQueue.drop(1)
                    }
                )
            }
        }
    }
}

@Composable
private fun QuizQuestionContent(
    question: Question,
    selectedIndex: Int?,
    onSelect: (Int) -> Unit,
    onNext: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Card(modifier = Modifier.fillMaxWidth()) {
            Box(modifier = Modifier.fillMaxWidth().padding(20.dp)) {
                Text(question.questionText, style = MaterialTheme.typography.headlineSmall)
            }
        }

        question.options.forEachIndexed { index, optionText ->
            val isSelected = selectedIndex == index
            val isCorrectOption = index == question.correctOptionIndex
            val revealed = selectedIndex != null

            val containerColor = when {
                !revealed -> MaterialTheme.colorScheme.surfaceVariant
                isCorrectOption -> ClearyColors.Success.copy(alpha = 0.18f)
                isSelected && !isCorrectOption -> ClearyColors.Error.copy(alpha = 0.16f)
                else -> MaterialTheme.colorScheme.surfaceVariant
            }

            Card(
                onClick = { onSelect(index) },
                enabled = !revealed,
                colors = CardDefaults.cardColors(containerColor = containerColor),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("${('A' + index)})", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.width(12.dp))
                    Text(optionText, modifier = Modifier.weight(1f))
                }
            }
        }

        Spacer(Modifier.weight(1f))

        if (selectedIndex != null) {
            Button(onClick = onNext, modifier = Modifier.fillMaxWidth()) {
                Text("Next")
            }
        }
    }
}
