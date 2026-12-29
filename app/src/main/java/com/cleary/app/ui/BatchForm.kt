package com.cleary.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.cleary.app.batch.BatchFormat
import com.cleary.app.batch.BatchFormatConfig
import com.cleary.app.batch.PickedPhoto
import com.cleary.app.batch.mergePhotos
import com.cleary.app.photo.PhotoStore
import com.cleary.app.ui.components.PillButton
import com.cleary.app.ui.components.PillKind
import com.cleary.app.ui.components.ClearyTextField
import com.cleary.app.ui.components.clearyMuted
import com.cleary.app.ui.components.glassSurface
import com.cleary.app.ui.theme.ClearyRadius

/* Pieces shared by the batch-add screens. */

/** A glass card with a small heading. */
@Composable
internal fun BatchCard(
    title: String,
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
        Text(title, style = MaterialTheme.typography.titleSmall, color = clearyMuted())
        content()
    }
}

@Composable
private fun ExampleBlock(example: String?) {
    Text(
        if (example == null) "Fix the boxes above to see an example." else "Example:\n$example",
        style = MaterialTheme.typography.bodySmall,
        color = clearyMuted()
    )
}

/** The boxes that set how a pasted list of flashcards is read. */
@Composable
internal fun CardFormatFields(config: BatchFormatConfig, onChange: (BatchFormatConfig) -> Unit) {
    val templateProblem = BatchFormat.cardTemplateProblem(config.cardTemplate)
    val separatorProblem = BatchFormat.separatorProblem(config.cardSeparator)
    ClearyTextField(
        value = config.cardTemplate,
        onValueChange = { onChange(config.copy(cardTemplate = it)) },
        label = "Card format",
        placeholder = "({front})<{back}>",
        singleLine = true,
        isError = templateProblem != null,
        supportingText = templateProblem
            ?: "Write one card with {front} and {back}, plus your own symbols. Photos: {frontphoto} {backphoto}",
        modifier = Modifier.fillMaxWidth()
    )
    ClearyTextField(
        value = config.cardSeparator,
        onValueChange = { onChange(config.copy(cardSeparator = it)) },
        label = "Between cards",
        placeholder = "\\n",
        singleLine = true,
        isError = separatorProblem != null,
        supportingText = separatorProblem ?: "\\n = new line, or a symbol such as , or ;",
        modifier = Modifier.fillMaxWidth()
    )
    ExampleBlock(BatchFormat.cardExample(config))
}

/** The boxes that set how a pasted list of quiz questions is read. */
@Composable
internal fun QuizFormatFields(config: BatchFormatConfig, onChange: (BatchFormatConfig) -> Unit) {
    val templateProblem = BatchFormat.quizTemplateProblem(config.quizTemplate)
    val usesAnswer = BatchFormat.quizUsesAnswer(config.quizTemplate)
    ClearyTextField(
        value = config.quizTemplate,
        onValueChange = { onChange(config.copy(quizTemplate = it)) },
        label = "Question format",
        placeholder = "{question}::<{choices}>",
        singleLine = true,
        isError = templateProblem != null,
        supportingText = templateProblem
            ?: "Use {question} and {choices}. Optional: {answer} if written separately, {photo} for a photo",
        modifier = Modifier.fillMaxWidth()
    )
    ClearyTextField(
        value = config.quizSeparator,
        onValueChange = { onChange(config.copy(quizSeparator = it)) },
        label = "Between questions",
        placeholder = "\\n",
        singleLine = true,
        isError = BatchFormat.separatorProblem(config.quizSeparator) != null,
        supportingText = BatchFormat.separatorProblem(config.quizSeparator) ?: "\\n = new line",
        modifier = Modifier.fillMaxWidth()
    )
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        ClearyTextField(
            value = config.choiceSeparator,
            onValueChange = { onChange(config.copy(choiceSeparator = it)) },
            label = "Between choices",
            singleLine = true,
            isError = BatchFormat.separatorProblem(config.choiceSeparator) != null,
            modifier = Modifier.weight(1f)
        )
        if (!usesAnswer) {
            ClearyTextField(
                value = config.correctMarker,
                onValueChange = { onChange(config.copy(correctMarker = it)) },
                label = "Correct mark",
                singleLine = true,
                isError = BatchFormat.unescapeControl(config.correctMarker).isEmpty(),
                modifier = Modifier.weight(1f)
            )
        }
    }
    Text(
        if (usesAnswer) "The answer is its number (1, 2, 3...) or its text."
        else "Put the correct mark right after the correct choice. Use \\ before a symbol to type it literally.",
        style = MaterialTheme.typography.bodySmall,
        color = clearyMuted()
    )
    ExampleBlock(BatchFormat.quizExample(config))
}

/** Shows what went wrong while reading the pasted text (first few only). */
@Composable
internal fun ParseProblems(problems: List<String>) {
    if (problems.isEmpty()) return
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        problems.take(4).forEach {
            Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
        }
        if (problems.size > 4) {
            Text(
                "…and ${problems.size - 4} more",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error
            )
        }
    }
}

/**
 * Pick the photos the pasted text refers to. The text names them by file name (e.g. kucing.jpg),
 * so pick them all here first.
 */
@Composable
internal fun PhotoPoolCard(
    photos: List<PickedPhoto>,
    onChange: (List<PickedPhoto>) -> Unit,
    topSpacing: Dp = 0.dp
) {
    val context = LocalContext.current
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.GetMultipleContents()) { uris ->
        val added = uris.map { uri -> PickedPhoto(PhotoStore.displayName(context, uri) ?: "photo", uri.toString()) }
        if (added.isNotEmpty()) onChange(mergePhotos(photos, added))
    }
    BatchCard("Photos", topSpacing = topSpacing) {
        Text(
            "Pick the photos your text uses, then write their file names in the photo spots of the format.",
            style = MaterialTheme.typography.bodySmall,
            color = clearyMuted()
        )
        if (photos.isNotEmpty()) {
            Text(
                "${photos.size} picked: " + photos.joinToString(", ") { it.name },
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 4
            )
        }
        PillButton(
            text = if (photos.isEmpty()) "Pick photos" else "Pick more photos",
            onClick = { launcher.launch("image/*") },
            kind = PillKind.Tonal
        )
        if (photos.isNotEmpty()) {
            PillButton(text = "Clear photos", onClick = { onChange(emptyList()) }, kind = PillKind.Tonal)
        }
    }
}
