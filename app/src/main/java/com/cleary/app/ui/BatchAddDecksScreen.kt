package com.cleary.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.cleary.app.MainViewModel
import com.cleary.app.batch.BatchFormat
import com.cleary.app.data.DeckType
import com.cleary.app.data.Folder
import com.cleary.app.ui.components.ClearyPlainScreen
import com.cleary.app.ui.components.ClearyTextField
import com.cleary.app.ui.components.PillButton
import com.cleary.app.ui.components.clearyMuted
import com.cleary.app.ui.theme.ClearyRadius

private val sampleBatchDeckText = """
    [Deck: Spanish Basics | Type: card]
    Hello::Hola
    Goodbye::Adiós

    [Deck: Spanish Grammar Quiz | Type: quiz]
    Q: Which word means "the" (masculine, singular) in Spanish?
    A) la
    B) el
    C) los
    D) las
    ANSWER: B
""".trimIndent()

@Composable
fun BatchAddDecksScreen(
    vm: MainViewModel,
    folder: Folder,
    onDone: () -> Unit
) {
    var text by remember { mutableStateOf("") }
    var showGuide by remember { mutableStateOf(false) }
    val result = remember(text) { BatchFormat.parseDeckBatch(text) }

    ClearyPlainScreen(title = "Batch Add Decks", onBack = onDone) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                "Creates new decks (with their cards or questions) in \"${folder.name}\".",
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.bodyMedium,
                color = clearyMuted()
            )
            TextButton(onClick = { showGuide = !showGuide }) { Text(if (showGuide) "Hide format" else "Show format") }
        }

        if (showGuide) {
            CodeBlock(sampleBatchDeckText)
            Spacer(Modifier.height(8.dp))
        }

        ClearyTextField(
            value = text,
            onValueChange = { text = it },
            label = "Deck batch text",
            placeholder = sampleBatchDeckText,
            modifier = Modifier.fillMaxWidth().weight(1f)
        )

        Spacer(Modifier.height(12.dp))

        if (result.issues.isNotEmpty()) {
            IssueBox(count = result.issues.size, messages = result.issues.map { it.message })
            Spacer(Modifier.height(8.dp))
        }

        if (result.items.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    "Will create ${result.items.size} deck${if (result.items.size == 1) "" else "s"}",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onBackground
                )
                result.items.take(3).forEach { deck ->
                    val count = if (deck.type == DeckType.CARD) deck.cards.size else deck.questions.size
                    Text(
                        "${deck.name} · ${deck.type.name.lowercase()} · $count item${if (count == 1) "" else "s"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = clearyMuted()
                    )
                }
                if (result.items.size > 3) {
                    Text(
                        "and ${result.items.size - 3} more",
                        style = MaterialTheme.typography.bodySmall,
                        color = clearyMuted()
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
        }

        PillButton(
            text = "Create ${result.items.size} deck${if (result.items.size == 1) "" else "s"}",
            onClick = {
                vm.addDeckBatch(folder.id, result.items, folder.defaultScoringEnabled)
                onDone()
            },
            enabled = result.items.isNotEmpty()
        )
    }
}

/** Monospace sample text in a soft rounded box. */
@Composable
internal fun CodeBlock(text: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(ClearyRadius.md))
            .background(MaterialTheme.colorScheme.surface)
            .padding(12.dp)
    ) {
        Text(
            text,
            style = MaterialTheme.typography.bodySmall,
            fontFamily = FontFamily.Monospace,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

/** Red-tinted box listing lines the parser couldn't understand. */
@Composable
internal fun IssueBox(count: Int, messages: List<String>) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(ClearyRadius.md))
            .background(MaterialTheme.colorScheme.errorContainer)
            .padding(12.dp)
    ) {
        Text(
            "Couldn't parse $count item${if (count == 1) "" else "s"}",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onErrorContainer
        )
        Column(
            modifier = Modifier.heightIn(max = 96.dp).verticalScroll(rememberScrollState())
        ) {
            messages.forEach { message ->
                Text(
                    "• $message",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onErrorContainer
                )
            }
        }
    }
}
