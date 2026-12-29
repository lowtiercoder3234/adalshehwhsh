package com.cleary.app.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.cleary.app.ui.components.ClearyRow
import com.cleary.app.ui.components.ClearyTextField
import com.cleary.app.ui.components.LetterTile
import com.cleary.app.ui.components.glassSurface
import com.cleary.app.ui.theme.ClearyRadius
import com.cleary.app.ui.theme.LocalClearyDark

/**
 * Side menu. It covers the left half of the screen; the right half is a frosted-glass layer over
 * the screen underneath (really blurred on Android 12+, a milky tint on older phones — the caller
 * blurs the screen underneath). Tapping the glass closes it.
 */
@Composable
fun Sidebar(
    open: Boolean,
    userName: String,
    onClose: () -> Unit,
    onHome: () -> Unit,
    onFolders: () -> Unit,
    onSettings: () -> Unit,
    onRename: (String) -> Unit
) {
    val progress by animateFloatAsState(
        targetValue = if (open) 1f else 0f,
        animationSpec = tween(260),
        label = "sidebar"
    )
    if (progress <= 0f) return

    val dark = LocalClearyDark.current
    var showRename by remember { mutableStateOf(false) }
    var draft by remember { mutableStateOf(userName) }

    Box(modifier = Modifier.fillMaxSize()) {
        // The frosted layer: tinted, and tapping it closes the menu.
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { alpha = progress }
                .background(if (dark) Color.Black.copy(alpha = 0.35f) else Color.White.copy(alpha = 0.40f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onClose
                )
        )

        // The panel: exactly half the width, slides in from the left.
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(0.5f)
                .graphicsLayer { translationX = -size.width * (1f - progress) }
                .glassSurface(RoundedCornerShape(topEnd = ClearyRadius.xl, bottomEnd = ClearyRadius.xl))
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                LetterTile(text = userName.trim().take(1).uppercase().ifEmpty { "?" })
                Spacer(Modifier.height(10.dp))
                Text(
                    userName.ifBlank { "Guest" },
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1
                )
                Text(
                    "Edit name",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.clickable {
                        draft = userName
                        showRename = true
                    }
                )
            }
            Spacer(Modifier.height(16.dp))
            ClearyRow(title = "Home", onClick = { onHome(); onClose() })
            ClearyRow(title = "Folders", onClick = { onFolders(); onClose() })
            ClearyRow(title = "Settings", onClick = { onSettings(); onClose() })
        }
    }

    if (showRename) {
        AlertDialog(
            onDismissRequest = { showRename = false },
            title = { Text("Your name") },
            text = {
                ClearyTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    label = "Name",
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (draft.isNotBlank()) onRename(draft)
                        showRename = false
                    },
                    enabled = draft.isNotBlank()
                ) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showRename = false }) { Text("Cancel") } }
        )
    }
}
