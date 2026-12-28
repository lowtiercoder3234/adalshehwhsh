package com.cleary.app.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.cleary.app.ui.components.Chevron
import com.cleary.app.ui.components.ClearyRow
import com.cleary.app.ui.components.GroupCard
import com.cleary.app.ui.components.GroupDivider
import com.cleary.app.ui.components.PillButton
import com.cleary.app.ui.components.PillKind
import com.cleary.app.ui.theme.ClearyRadius

data class DialogOption(val label: String, val description: String, val onClick: () -> Unit)

/** A bottom-sheet list of choices, used for the "+" menus (e.g. New vs Batch Add). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OptionsDialog(title: String, options: List<DialogOption>, onDismiss: () -> Unit) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.background,
        shape = RoundedCornerShape(topStart = ClearyRadius.lg, topEnd = ClearyRadius.lg)
    ) {
        Column(modifier = Modifier.padding(bottom = 16.dp)) {
            Text(
                title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
            )
            GroupCard {
                options.forEachIndexed { index, option ->
                    ClearyRow(
                        title = option.label,
                        subtitle = option.description,
                        trailing = { Chevron() },
                        onClick = {
                            onDismiss()
                            option.onClick()
                        }
                    )
                    if (index != options.lastIndex) GroupDivider()
                }
            }
            Spacer(Modifier.height(12.dp))
            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                PillButton(text = "Cancel", onClick = onDismiss, kind = PillKind.Tonal)
            }
        }
    }
}
