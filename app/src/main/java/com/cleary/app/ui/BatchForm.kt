package com.cleary.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.cleary.app.batch.BatchFormat
import com.cleary.app.batch.CardDraft
import com.cleary.app.batch.ChoicesResult
import com.cleary.app.batch.QuestionDraft
import com.cleary.app.ui.components.ClearyTextField
import com.cleary.app.ui.components.PillButton
import com.cleary.app.ui.components.PillKind
import com.cleary.app.ui.components.clearyMuted
import com.cleary.app.ui.components.glassSurface
import com.cleary.app.ui.theme.ClearyRadius

/* Pieces shared by the three batch-add forms. */

/** A glass card holding one entry (a card, a question, a deck...) with an optional remove button. */
@Composable
internal fun EntryCard(
    title: String,
    onRemove: (() -> Unit)?,
    topSpacing: Dp = 0.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = Modifier
            .padding(top = topSpacing)
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .glassSurface(RoundedCornerShape(ClearyRadius.lg))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                title,
                style = MaterialTheme.typography.titleSmall,
                color = clearyMuted(),
                modifier = Modifier.weight(1f)
            )
            if (onRemove != null) {
                IconButton(onClick = onRemove, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Default.Close, contentDescription = "Remove", tint = clearyMuted())
                }
            }
        }
        content()
    }
}

/** Full-width soft button that adds another entry to a form. */
@Composable
internal fun AddEntryButton(text: String, topSpacing: Dp = 0.dp, onClick: () -> Unit) {
    PillButton(
        text = text,
        onClick = onClick,
        kind = PillKind.Tonal,
        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = topSpacing)
    )
}

/** The two boxes of a flashcard. */
@Composable
internal fun CardEntryFields(draft: CardDraft, onChange: (CardDraft) -> Unit) {
    val problem = draft.problem()
    ClearyTextField(
        value = draft.front,
        onValueChange = { onChange(draft.copy(front = it)) },
        label = "Front",
        isError = problem == "Fill in the front",
        supportingText = if (problem == "Fill in the front") problem else null,
        modifier = Modifier.fillMaxWidth()
    )
    ClearyTextField(
        value = draft.back,
        onValueChange = { onChange(draft.copy(back = it)) },
        label = "Back",
        isError = problem == "Fill in the back",
        supportingText = if (problem == "Fill in the back") problem else null,
        modifier = Modifier.fillMaxWidth()
    )
}

/** The two boxes of a quiz question: the question, and its choices as `<a, b*, c>`. */
@Composable
internal fun QuestionEntryFields(draft: QuestionDraft, onChange: (QuestionDraft) -> Unit) {
    val missingQuestion = draft.problem() == "Write the question"
    val choicesResult = if (draft.choices.isBlank()) null else BatchFormat.parseChoices(draft.choices)

    ClearyTextField(
        value = draft.question,
        onValueChange = { onChange(draft.copy(question = it)) },
        label = "Question",
        isError = missingQuestion,
        supportingText = if (missingQuestion) "Write the question" else null,
        modifier = Modifier.fillMaxWidth()
    )
    ClearyTextField(
        value = draft.choices,
        onValueChange = { onChange(draft.copy(choices = it)) },
        label = "Choices",
        placeholder = "<Madrid, Paris*, Rome>",
        isError = choicesResult is ChoicesResult.Error,
        supportingText = when (choicesResult) {
            is ChoicesResult.Ok ->
                "${choicesResult.options.size} choices · correct: ${choicesResult.options[choicesResult.correctIndex]}"
            is ChoicesResult.Error -> choicesResult.message
            null -> "Separate with commas and put * after the correct one"
        },
        modifier = Modifier.fillMaxWidth()
    )
}
