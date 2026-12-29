package com.cleary.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.cleary.app.MainViewModel
import com.cleary.app.data.Deck
import com.cleary.app.data.Question
import com.cleary.app.ui.components.PhotoBlock
import com.cleary.app.ui.components.ClearyPlainScreen
import com.cleary.app.ui.components.ClearyProgressBar
import com.cleary.app.ui.components.PillButton
import com.cleary.app.ui.components.clearyMuted
import com.cleary.app.ui.components.glassSurface
import com.cleary.app.ui.theme.ClearyColors
import com.cleary.app.ui.theme.ClearyRadius

/**
 * One quiz session: a queue of due questions, shown one at a time.
 * Selecting an option immediately reveals correct/incorrect, grades via SM-2
 * (correct -> Good, incorrect -> Again), and tracks a score if the deck has it enabled.
 */
@Composable
fun QuizScreen(
    vm: MainViewModel,
    deck: Deck,
    onFinish: () -> Unit
) {
    var queue by remember { mutableStateOf<List<Question>?>(null) }
    var initialSize by remember { mutableStateOf(0) }
    var selectedIndex by remember { mutableStateOf<Int?>(null) }
    var totalAnswered by remember { mutableStateOf(0) }
    var correctCount by remember { mutableStateOf(0) }
    // Bumped every time a question is shown, so each showing gets its own random choice order.
    var presentation by remember { mutableStateOf(0) }
    var practice by remember { mutableStateOf(false) }

    LaunchedEffect(deck.id) {
        val session = vm.getSessionQuestions(deck.id)
        practice = session.practice
        initialSize = session.items.size
        queue = session.items
    }

    ClearyPlainScreen(title = deck.name, onBack = onFinish) {
        val currentQueue = queue
        val current = currentQueue?.firstOrNull()

        when {
            currentQueue == null -> Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }

            current == null -> SessionDone(
                heading = if (totalAnswered == 0) "Nothing to review" else "All done",
                detail = if (practice) "You went through every question in this deck." else "No more questions are due in this deck.",
                scoreText = if (deck.scoringEnabled && totalAnswered > 0) {
                    "$correctCount of $totalAnswered correct"
                } else {
                    null
                },
                percent = if (deck.scoringEnabled && totalAnswered > 0) (correctCount * 100) / totalAnswered else null,
                onFinish = onFinish
            )

            else -> {
                val progress = if (initialSize > 0) totalAnswered.toFloat() / initialSize else 0f
                ClearyProgressBar(progress)
                if (practice) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Practice · only questions you miss change your schedule",
                        style = MaterialTheme.typography.bodySmall,
                        color = clearyMuted()
                    )
                }
                Spacer(Modifier.height(16.dp))
                // The answer stays tied to the choice itself (its index in the stored list), never to
                // its position on screen, so shuffling can't change which choice is correct.
                val order = remember(current.id, presentation) { current.options.indices.shuffled() }
                QuizQuestionContent(
                    question = current,
                    order = order,
                    selectedIndex = selectedIndex,
                    onSelect = { index ->
                        if (selectedIndex == null) {
                            selectedIndex = index
                            val isCorrect = index == current.correctOptionIndex
                            // In practice mode only a wrong answer reschedules.
                            if (!practice || !isCorrect) vm.answerQuestion(current, isCorrect)
                            totalAnswered += 1
                            if (isCorrect) correctCount += 1
                        }
                    },
                    onNext = {
                        selectedIndex = null
                        presentation += 1
                        queue = currentQueue.drop(1)
                    }
                )
            }
        }
    }
}

@Composable
private fun ColumnScope.QuizQuestionContent(
    question: Question,
    order: List<Int>,
    selectedIndex: Int?,
    onSelect: (Int) -> Unit,
    onNext: () -> Unit
) {
    Column(
        modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .glassSurface(RoundedCornerShape(ClearyRadius.xl))
                .padding(20.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (question.questionImage != null) PhotoBlock(question.questionImage)
                if (question.questionText.isNotEmpty()) {
                    Text(
                        question.questionText,
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        Spacer(Modifier.height(4.dp))

        // `position` is where the choice is drawn (and its letter); `optionIndex` is which stored
        // choice it is. Selection and correctness always use `optionIndex`.
        order.forEachIndexed { position, optionIndex ->
            QuizOptionRow(
                letter = ('A' + position).toString(),
                text = question.options[optionIndex],
                isSelected = selectedIndex == optionIndex,
                isCorrectOption = optionIndex == question.correctOptionIndex,
                revealed = selectedIndex != null,
                onClick = { onSelect(optionIndex) }
            )
        }
    }

    Spacer(Modifier.height(12.dp))

    if (selectedIndex != null) {
        PillButton(text = "Next", onClick = onNext)
    } else {
        // Keeps the layout from jumping when "Next" appears.
        Spacer(Modifier.height(50.dp))
    }
}

@Composable
private fun QuizOptionRow(
    letter: String,
    text: String,
    isSelected: Boolean,
    isCorrectOption: Boolean,
    revealed: Boolean,
    onClick: () -> Unit
) {
    val tint = when {
        revealed && isCorrectOption -> ClearyColors.Success.copy(alpha = 0.22f)
        revealed && isSelected -> MaterialTheme.colorScheme.error.copy(alpha = 0.20f)
        else -> Color.Transparent
    }
    val dimmed = revealed && !isCorrectOption && !isSelected
    val shape = RoundedCornerShape(ClearyRadius.lg)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .glassSurface(shape)
            .background(tint)
            .clickable(enabled = !revealed, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)),
            contentAlignment = Alignment.Center
        ) {
            Text(letter, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
        }
        Spacer(Modifier.width(12.dp))
        Text(
            text,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = if (dimmed) 0.5f else 1f),
            modifier = Modifier.weight(1f)
        )
        if (revealed && isCorrectOption) {
            Icon(Icons.Default.Check, contentDescription = "Correct", tint = ClearyColors.Success)
        } else if (revealed && isSelected) {
            Icon(Icons.Default.Close, contentDescription = "Incorrect", tint = MaterialTheme.colorScheme.error)
        }
    }
}
