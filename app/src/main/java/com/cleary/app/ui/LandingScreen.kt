package com.cleary.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.cleary.app.settings.AppSettings
import com.cleary.app.ui.components.ClearyTextField
import com.cleary.app.ui.components.PillButton
import com.cleary.app.ui.components.clearyMuted
import com.cleary.app.ui.components.glassSurface
import com.cleary.app.ui.theme.ClearyRadius

/**
 * The first screen. It greets the user, asks for a name the first time, and leads into the folders
 * so the app doesn't open abruptly on a list.
 */
@Composable
fun LandingScreen(
    settings: AppSettings,
    onContinue: () -> Unit
) {
    var editing by remember { mutableStateOf(settings.userName.isBlank()) }
    var draft by remember { mutableStateOf(settings.userName) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            "Cleary",
            style = MaterialTheme.typography.displayMedium,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(Modifier.height(8.dp))
        Text(
            "Flashcards and quizzes that help you remember.",
            style = MaterialTheme.typography.bodyLarge,
            color = clearyMuted(),
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(32.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .glassSurface(RoundedCornerShape(ClearyRadius.xl))
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (editing) {
                Text(
                    if (settings.userName.isBlank()) "Welcome! What should we call you?" else "Change your name",
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center
                )
                ClearyTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    label = "Your name",
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                PillButton(
                    text = if (settings.userName.isBlank()) "Get started" else "Save",
                    onClick = {
                        settings.updateUserName(draft)
                        editing = false
                        if (settings.userName.isNotBlank()) onContinue()
                    },
                    enabled = draft.isNotBlank()
                )
            } else {
                Text(
                    "Hello, ${settings.userName}",
                    style = MaterialTheme.typography.headlineMedium,
                    textAlign = TextAlign.Center
                )
                PillButton(text = "Open my folders", onClick = onContinue)
                TextButton(onClick = {
                    draft = settings.userName
                    editing = true
                }) { Text("Not you? Change name") }
            }
        }
    }
}
