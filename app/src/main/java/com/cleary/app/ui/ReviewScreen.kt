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
import com.cleary.app.data.Card
import com.cleary.app.data.Deck
import com.cleary.app.srs.Grade

/**
 * One flashcard review session: a queue of cards due now, shown one at a time.
 * Tap to flip front -> back, then grade recall to reschedule via SM-2.
 * If the deck has scoring enabled, tracks how many cards were remembered (Good/Easy).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReviewScreen(
    vm: MainViewModel,
    deck: Deck,
    onFinish: () -> Unit
) {
    var queue by remember { mutableStateOf<List<Card>?>(null) }
    var showBack by remember { mutableStateOf(false) }
    var totalReviewed by remember { mutableStateOf(0) }
    var remembered by remember { mutableStateOf(0) }

    LaunchedEffect(deck.id) {
        queue = vm.getDueCards(deck.id)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Review: ${deck.name}") },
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
                    Text("Done! No more cards to review.", textAlign = TextAlign.Center)
                    if (deck.scoringEnabled && totalReviewed > 0) {
                        Spacer(Modifier.height(8.dp))
                        val percent = (remembered * 100) / totalReviewed
                        Text("Score: $remembered/$totalReviewed remembered ($percent%)", style = MaterialTheme.typography.titleMedium)
                    }
                    Spacer(Modifier.height(16.dp))
                    Button(onClick = onFinish) { Text("Back to deck") }
                }
                else -> ReviewCardContent(
                    card = current,
                    showBack = showBack,
                    onFlip = { showBack = true },
                    onGrade = { grade ->
                        vm.gradeCard(current, grade)
                        totalReviewed += 1
                        if (grade == Grade.GOOD || grade == Grade.EASY) remembered += 1
                        showBack = false
                        queue = currentQueue.drop(1)
                    }
                )
            }
        }
    }
}

@Composable
private fun ReviewCardContent(
    card: Card,
    showBack: Boolean,
    onFlip: () -> Unit,
    onGrade: (Grade) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Card(
            onClick = { if (!showBack) onFlip() },
            modifier = Modifier.fillMaxWidth().weight(1f)
        ) {
            Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(card.front, style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center)
                    if (showBack) {
                        Spacer(Modifier.height(16.dp))
                        HorizontalDivider()
                        Spacer(Modifier.height(16.dp))
                        Text(card.back, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
                    } else {
                        Spacer(Modifier.height(12.dp))
                        Text("(Tap to reveal the answer)", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        if (showBack) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                GradeButton("Again", Modifier.weight(1f)) { onGrade(Grade.AGAIN) }
                GradeButton("Hard", Modifier.weight(1f)) { onGrade(Grade.HARD) }
                GradeButton("Good", Modifier.weight(1f)) { onGrade(Grade.GOOD) }
                GradeButton("Easy", Modifier.weight(1f)) { onGrade(Grade.EASY) }
            }
        }
    }
}

@Composable
private fun GradeButton(label: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    OutlinedButton(onClick = onClick, modifier = modifier) {
        Text(label)
    }
}
