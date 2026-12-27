package com.ankiklon.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.ankiklon.app.data.Deck
import com.ankiklon.app.ui.CardListScreen
import com.ankiklon.app.ui.DeckListScreen
import com.ankiklon.app.ui.ReviewScreen

private sealed class Screen {
    data object DeckList : Screen()
    data class CardList(val deck: Deck) : Screen()
    data class Review(val deck: Deck) : Screen()
}

class MainActivity : ComponentActivity() {
    private val vm: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier) {
                    var screen by rememberSaveableScreen()

                    when (val s = screen) {
                        is Screen.DeckList -> DeckListScreen(
                            vm = vm,
                            onOpenDeck = { deck -> screen = Screen.CardList(deck) }
                        )
                        is Screen.CardList -> CardListScreen(
                            vm = vm,
                            deck = s.deck,
                            onBack = { screen = Screen.DeckList },
                            onStartReview = { screen = Screen.Review(s.deck) }
                        )
                        is Screen.Review -> ReviewScreen(
                            vm = vm,
                            deck = s.deck,
                            onFinish = { screen = Screen.CardList(s.deck) }
                        )
                    }
                }
            }
        }
    }
}

// Screen isn't directly Parcelable/Saveable-friendly across process death here,
// so we keep it as simple in-memory nav state — adequate for this lightweight app.
@androidx.compose.runtime.Composable
private fun rememberSaveableScreen() =
    androidx.compose.runtime.remember { mutableStateOf<Screen>(Screen.DeckList) }
