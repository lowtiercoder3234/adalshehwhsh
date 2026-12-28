package com.cleary.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.cleary.app.data.Deck
import com.cleary.app.data.DeckType
import com.cleary.app.data.Folder
import com.cleary.app.ui.theme.ClearyTheme
import com.cleary.app.ui.BatchAddDecksScreen
import com.cleary.app.ui.BatchAddFoldersScreen
import com.cleary.app.ui.BatchAddToExistingDeckScreen
import com.cleary.app.ui.CardListScreen
import com.cleary.app.ui.DeckListScreen
import com.cleary.app.ui.DeckSettingsScreen
import com.cleary.app.ui.FolderListScreen
import com.cleary.app.ui.FolderSettingsScreen
import com.cleary.app.ui.QuestionListScreen
import com.cleary.app.ui.QuizScreen
import com.cleary.app.ui.ReviewScreen

private sealed class Screen {
    data object FolderList : Screen()
    data class FolderSettings(val folder: Folder) : Screen()
    data class DeckList(val folder: Folder) : Screen()
    data class DeckSettings(val deck: Deck, val folder: Folder) : Screen()
    data class DeckContent(val deck: Deck, val folder: Folder) : Screen()
    data class Review(val deck: Deck, val folder: Folder) : Screen()
    data class Quiz(val deck: Deck, val folder: Folder) : Screen()
    data object BatchAddFolders : Screen()
    data class BatchAddDecks(val folder: Folder) : Screen()
    data class BatchAddToExistingDeck(val folder: Folder) : Screen()
}

/** Where the system back button / gesture goes from each screen (null = leave the app). */
private fun Screen.parent(): Screen? = when (this) {
    Screen.FolderList -> null
    is Screen.FolderSettings -> Screen.DeckList(folder)
    is Screen.DeckList -> Screen.FolderList
    is Screen.DeckSettings -> Screen.DeckContent(deck, folder)
    is Screen.DeckContent -> Screen.DeckList(folder)
    is Screen.Review -> Screen.DeckContent(deck, folder)
    is Screen.Quiz -> Screen.DeckContent(deck, folder)
    Screen.BatchAddFolders -> Screen.FolderList
    is Screen.BatchAddDecks -> Screen.DeckList(folder)
    is Screen.BatchAddToExistingDeck -> Screen.DeckList(folder)
}

class MainActivity : ComponentActivity() {
    private val vm: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ClearyTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    var screen by remember { mutableStateOf<Screen>(Screen.FolderList) }

                    val parent = screen.parent()
                    BackHandler(enabled = parent != null) {
                        if (parent != null) screen = parent
                    }

                    Crossfade(targetState = screen, animationSpec = tween(180), label = "screen") { s ->
                        when (s) {
                            is Screen.FolderList -> FolderListScreen(
                                vm = vm,
                                onOpenFolder = { folder -> screen = Screen.DeckList(folder) },
                                onOpenFolderSettings = { folder -> screen = Screen.FolderSettings(folder) },
                                onBatchAddFolders = { screen = Screen.BatchAddFolders }
                            )

                            is Screen.FolderSettings -> FolderSettingsScreen(
                                vm = vm,
                                folder = s.folder,
                                onBack = { screen = Screen.DeckList(s.folder) },
                                onFolderDeleted = { screen = Screen.FolderList }
                            )

                            is Screen.DeckList -> DeckListScreen(
                                vm = vm,
                                folder = s.folder,
                                onBack = { screen = Screen.FolderList },
                                onOpenFolderSettings = { screen = Screen.FolderSettings(s.folder) },
                                onOpenDeck = { deck -> screen = Screen.DeckContent(deck, s.folder) },
                                onOpenDeckSettings = { deck -> screen = Screen.DeckSettings(deck, s.folder) },
                                onBatchAddDecks = { screen = Screen.BatchAddDecks(s.folder) },
                                onBatchAddToExistingDeck = { screen = Screen.BatchAddToExistingDeck(s.folder) }
                            )

                            is Screen.DeckSettings -> DeckSettingsScreen(
                                vm = vm,
                                deck = s.deck,
                                onBack = { screen = Screen.DeckContent(s.deck, s.folder) },
                                onDeckDeleted = { screen = Screen.DeckList(s.folder) }
                            )

                            is Screen.DeckContent -> if (s.deck.type == DeckType.CARD) {
                                CardListScreen(
                                    vm = vm,
                                    deck = s.deck,
                                    onBack = { screen = Screen.DeckList(s.folder) },
                                    onOpenDeckSettings = { screen = Screen.DeckSettings(s.deck, s.folder) },
                                    onStartReview = { screen = Screen.Review(s.deck, s.folder) }
                                )
                            } else {
                                QuestionListScreen(
                                    vm = vm,
                                    deck = s.deck,
                                    onBack = { screen = Screen.DeckList(s.folder) },
                                    onOpenDeckSettings = { screen = Screen.DeckSettings(s.deck, s.folder) },
                                    onStartQuiz = { screen = Screen.Quiz(s.deck, s.folder) }
                                )
                            }

                            is Screen.Review -> ReviewScreen(
                                vm = vm,
                                deck = s.deck,
                                onFinish = { screen = Screen.DeckContent(s.deck, s.folder) }
                            )

                            is Screen.Quiz -> QuizScreen(
                                vm = vm,
                                deck = s.deck,
                                onFinish = { screen = Screen.DeckContent(s.deck, s.folder) }
                            )

                            is Screen.BatchAddFolders -> BatchAddFoldersScreen(
                                vm = vm,
                                onDone = { screen = Screen.FolderList }
                            )

                            is Screen.BatchAddDecks -> BatchAddDecksScreen(
                                vm = vm,
                                folder = s.folder,
                                onDone = { screen = Screen.DeckList(s.folder) }
                            )

                            is Screen.BatchAddToExistingDeck -> BatchAddToExistingDeckScreen(
                                vm = vm,
                                folder = s.folder,
                                onDone = { screen = Screen.DeckList(s.folder) }
                            )
                        }
                    }
                }
            }
        }
    }
}
