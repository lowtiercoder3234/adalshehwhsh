package com.cleary.app.ui

import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.ui.unit.dp
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.cleary.app.MainViewModel
import com.cleary.app.data.Deck
import com.cleary.app.ui.components.ClearyActionBar
import com.cleary.app.ui.components.ClearyListScreen
import com.cleary.app.ui.components.ClearyRow
import com.cleary.app.ui.components.ClearyTextField
import com.cleary.app.ui.components.EmptyState
import com.cleary.app.ui.components.PhotoPickRow
import com.cleary.app.ui.components.PhotoTile
import com.cleary.app.ui.components.PillButton
import com.cleary.app.ui.components.clearyMuted
import com.cleary.app.ui.components.groupedItems
import androidx.compose.foundation.layout.fillMaxWidth

@Composable
fun CardListScreen(
    vm: MainViewModel,
    deck: Deck,
    onBack: () -> Unit,
    onOpenDeckSettings: () -> Unit,
    onStartReview: () -> Unit
) {
    val cards by vm.observeCards(deck.id).collectAsState(initial = emptyList())
    val dueCount by vm.observeCardDueCount(deck.id).collectAsState(initial = 0)
    var showAddDialog by remember { mutableStateOf(false) }
    var front by remember { mutableStateOf("") }
    var back by remember { mutableStateOf("") }
    var frontPhoto by remember { mutableStateOf<Uri?>(null) }
    var frontPhotoName by remember { mutableStateOf<String?>(null) }
    var backPhoto by remember { mutableStateOf<Uri?>(null) }
    var backPhotoName by remember { mutableStateOf<String?>(null) }

    ClearyListScreen(
        title = deck.name,
        subtitle = "${cards.size} card${if (cards.size == 1) "" else "s"}",
        onBack = onBack,
        actions = {
            IconButton(onClick = onOpenDeckSettings) {
                Icon(Icons.Default.Settings, contentDescription = "Deck settings")
            }
            IconButton(onClick = { showAddDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "Add card")
            }
        },
        bottomBar = {
            ClearyActionBar {
                PillButton(
                    text = if (dueCount > 0) "Start review · $dueCount due" else "Practice all cards",
                    onClick = onStartReview,
                    enabled = cards.isNotEmpty()
                )
            }
        }
    ) {
        if (cards.isEmpty()) {
            item(key = "__empty") {
                EmptyState(
                    title = "No cards yet",
                    message = "Add your first card with the + button.",
                    actionLabel = "New card",
                    onAction = { showAddDialog = true }
                )
            }
        } else {
            groupedItems(cards, key = { it.id }) { card ->
                val image = card.frontImage ?: card.backImage
                val thumb: (@Composable () -> Unit)? = if (image != null) {
                    { PhotoTile(image) }
                } else {
                    null
                }
                ClearyRow(
                    title = card.front.ifEmpty { "Photo" },
                    subtitle = card.back.ifEmpty { "Photo" },
                    leading = thumb,
                    trailing = {
                        IconButton(onClick = { vm.deleteCard(card) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete card", tint = clearyMuted())
                        }
                    }
                )
            }
        }
    }

    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("New card") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    ClearyTextField(value = front, onValueChange = { front = it }, label = "Front", modifier = Modifier.fillMaxWidth())
                    PhotoPickRow(
                        label = "Front photo",
                        pickedName = frontPhotoName,
                        onPicked = { uri, name -> frontPhoto = uri; frontPhotoName = name },
                        onClear = { frontPhoto = null; frontPhotoName = null }
                    )
                    ClearyTextField(value = back, onValueChange = { back = it }, label = "Back", modifier = Modifier.fillMaxWidth())
                    PhotoPickRow(
                        label = "Back photo",
                        pickedName = backPhotoName,
                        onPicked = { uri, name -> backPhoto = uri; backPhotoName = name },
                        onClear = { backPhoto = null; backPhotoName = null }
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    vm.addCard(deck.id, front, back, frontPhoto, backPhoto)
                    front = ""
                    back = ""
                    frontPhoto = null
                    frontPhotoName = null
                    backPhoto = null
                    backPhotoName = null
                    showAddDialog = false
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("Cancel") }
            }
        )
    }
}
