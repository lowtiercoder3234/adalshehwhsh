package com.cleary.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.cleary.app.MainViewModel
import com.cleary.app.data.Card
import com.cleary.app.data.Deck
import com.cleary.app.srs.Grade
import com.cleary.app.ui.components.PhotoBlock
import com.cleary.app.ui.components.ClearyPlainScreen
import com.cleary.app.ui.components.ClearyProgressBar
import com.cleary.app.ui.components.PillButton
import com.cleary.app.ui.components.PillKind
import com.cleary.app.ui.components.clearyMuted
import com.cleary.app.ui.components.glassSurface
import com.cleary.app.ui.theme.ClearyColors
import com.cleary.app.ui.theme.ClearyPillShape
import com.cleary.app.ui.theme.ClearyRadius

/**
 * One flashcard review session: a queue of cards due now, shown one at a time.
 * Tap to flip front -> back, then grade recall to reschedule via SM-2.
 * If the deck has scoring enabled, tracks how many cards were remembered (Good/Easy).
 */
@Composable
fun ReviewScreen(
    vm: MainViewModel,
    deck: Deck,
    onFinish: () -> Unit
) {
    var queue by remember { mutableStateOf<List<Card>?>(null) }
    var initialSize by remember { mutableStateOf(0) }
    var showBack by remember { mutableStateOf(false) }
    var totalReviewed by remember { mutableStateOf(0) }
    var remembered by remember { mutableStateOf(0) }
    var practice by remember { mutableStateOf(false) }

    LaunchedEffect(deck.id) {
        val session = vm.getSessionCards(deck.id)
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
                heading = if (totalReviewed == 0) "Nothing to review" else "All done",
                detail = if (practice) "You went through every card in this deck." else "No more cards are due in this deck.",
                scoreText = if (deck.scoringEnabled && totalReviewed > 0) {
                    "$remembered of $totalReviewed remembered"
                } else {
                    null
                },
                percent = if (deck.scoringEnabled && totalReviewed > 0) (remembered * 100) / totalReviewed else null,
                onFinish = onFinish
            )

            else -> {
                val progress = if (initialSize > 0) totalReviewed.toFloat() / initialSize else 0f
                ClearyProgressBar(progress)
                if (practice) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Practice · only cards you miss change your schedule",
                        style = MaterialTheme.typography.bodySmall,
                        color = clearyMuted()
                    )
                }
                Spacer(Modifier.height(16.dp))
                ReviewCardContent(
                    card = current,
                    showBack = showBack,
                    onFlip = { showBack = true },
                    onGrade = { grade ->
                        // In practice mode only a miss (Again) reschedules; everything else leaves it alone.
                        if (!practice || grade == Grade.AGAIN) vm.gradeCard(current, grade)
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
private fun androidx.compose.foundation.layout.ColumnScope.ReviewCardContent(
    card: Card,
    showBack: Boolean,
    onFlip: () -> Unit,
    onGrade: (Grade) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .weight(1f)
            .glassSurface(RoundedCornerShape(ClearyRadius.xl))
            .clickable(enabled = !showBack, onClick = onFlip)
            .padding(24.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text("FRONT", style = MaterialTheme.typography.labelMedium, color = clearyMuted())
            Spacer(Modifier.height(8.dp))
            if (card.frontImage != null) {
                PhotoBlock(card.frontImage)
                if (card.front.isNotEmpty()) Spacer(Modifier.height(12.dp))
            }
            if (card.front.isNotEmpty()) {
                Text(
                    card.front,
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )
            }
            if (showBack) {
                Spacer(Modifier.height(24.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(MaterialTheme.colorScheme.outlineVariant)
                )
                Spacer(Modifier.height(24.dp))
                Text("BACK", style = MaterialTheme.typography.labelMedium, color = clearyMuted())
                Spacer(Modifier.height(8.dp))
                if (card.backImage != null) {
                    PhotoBlock(card.backImage)
                    if (card.back.isNotEmpty()) Spacer(Modifier.height(12.dp))
                }
                if (card.back.isNotEmpty()) {
                    Text(
                        card.back,
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center
                    )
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
            GradeButton("Again", MaterialTheme.colorScheme.error, Modifier.weight(1f)) { onGrade(Grade.AGAIN) }
            GradeButton("Hard", ClearyColors.Warning, Modifier.weight(1f)) { onGrade(Grade.HARD) }
            GradeButton("Good", MaterialTheme.colorScheme.primary, Modifier.weight(1f)) { onGrade(Grade.GOOD) }
            GradeButton("Easy", ClearyColors.Success, Modifier.weight(1f)) { onGrade(Grade.EASY) }
        }
    } else {
        PillButton(text = "Show answer", onClick = onFlip)
    }
}

@Composable
private fun GradeButton(label: String, tint: Color, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = modifier.heightIn(min = 50.dp),
        shape = ClearyPillShape,
        contentPadding = PaddingValues(horizontal = 4.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = tint.copy(alpha = 0.14f),
            contentColor = tint
        ),
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = 0.dp,
            pressedElevation = 0.dp,
            focusedElevation = 0.dp,
            hoveredElevation = 0.dp,
            disabledElevation = 0.dp
        )
    ) {
        Text(label, style = MaterialTheme.typography.titleMedium, maxLines = 1)
    }
}

/** End-of-session screen shared by flashcard review and quiz. */
@Composable
internal fun androidx.compose.foundation.layout.ColumnScope.SessionDone(
    heading: String,
    detail: String,
    scoreText: String?,
    percent: Int?,
    onFinish: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth().weight(1f),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        if (percent != null) {
            Text(
                "$percent%",
                style = MaterialTheme.typography.displayLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.height(4.dp))
        }
        Text(
            heading,
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(8.dp))
        Text(
            scoreText ?: detail,
            style = MaterialTheme.typography.bodyLarge,
            color = clearyMuted(),
            textAlign = TextAlign.Center
        )
    }
    PillButton(text = "Back to deck", onClick = onFinish, kind = PillKind.Primary)
}
