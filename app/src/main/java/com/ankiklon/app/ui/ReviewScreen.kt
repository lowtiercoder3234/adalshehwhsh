package com.ankiklon.app.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.ankiklon.app.MainViewModel
import com.ankiklon.app.data.Card
import com.ankiklon.app.data.Deck
import com.ankiklon.app.srs.Grade

/**
 * One review session: a queue of cards due now, shown one at a time.
 * Tap to flip front -> back, then grade recall to reschedule via SM-2.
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

    LaunchedEffect(deck.id) {
        queue = vm.getDueCards(deck.id)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Review: ${deck.name}") },
                navigationIcon = {
                    IconButton(onClick = onFinish) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Selesai")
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
                    Text("Selesai! Tidak ada kartu lagi untuk direview.", textAlign = TextAlign.Center)
                    Spacer(Modifier.height(16.dp))
                    Button(onClick = onFinish) { Text("Kembali ke dek") }
                }
                else -> ReviewCardContent(
                    card = current,
                    showBack = showBack,
                    onFlip = { showBack = true },
                    onGrade = { grade ->
                        vm.gradeCard(current, grade)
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
        ElevatedCard(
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
                        Text("(Tap untuk lihat jawaban)", style = MaterialTheme.typography.bodySmall)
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
                GradeButton("Lagi", Modifier.weight(1f)) { onGrade(Grade.AGAIN) }
                GradeButton("Sulit", Modifier.weight(1f)) { onGrade(Grade.HARD) }
                GradeButton("Bagus", Modifier.weight(1f)) { onGrade(Grade.GOOD) }
                GradeButton("Mudah", Modifier.weight(1f)) { onGrade(Grade.EASY) }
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
