package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.*
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.example.model.Book
import com.example.model.WebnovelRepository
import com.example.ui.components.ImmersiveReaderEngine

sealed class Screen {
    object Home : Screen()
    data class BookProfile(val book: Book) : Screen()
    data class ChapterReader(val book: Book, val chapterNumber: Int) : Screen()
}

@Composable
fun MainAppContainer() {
    // Standard interactive backstack representation
    var currentScreen by remember { mutableStateOf<Screen>(Screen.Home) }

    // Intercept hardware and gesture backs and process appropriately
    BackHandler(enabled = currentScreen != Screen.Home) {
        currentScreen = when (val screen = currentScreen) {
            is Screen.BookProfile -> Screen.Home
            is Screen.ChapterReader -> Screen.BookProfile(screen.book)
            else -> Screen.Home
        }
    }

    Crossfade(
        targetState = currentScreen,
        label = "main_screen_navigator",
        modifier = Modifier.fillMaxSize()
    ) { screen ->
        when (screen) {
            is Screen.Home -> {
                MainBottomTabShell(
                    onBookClick = { clickedBook ->
                        currentScreen = Screen.BookProfile(clickedBook)
                    },
                    onDirectReadClick = { clickedBook ->
                        currentScreen = Screen.ChapterReader(clickedBook, 1)
                    }
                )
            }

            is Screen.BookProfile -> {
                BookProfileScreen(
                    book = screen.book,
                    onBack = { currentScreen = Screen.Home },
                    onReadNow = { book, chNum ->
                        currentScreen = Screen.ChapterReader(book, chNum)
                    }
                )
            }

            is Screen.ChapterReader -> {
                // Find chapter details from mock database
                val chapters = WebnovelRepository.chaptersMap[screen.book.id] ?: emptyList()
                val targetChapter = chapters.find { it.number == screen.chapterNumber } 
                    ?: chapters.firstOrNull() 
                    ?: com.example.model.Chapter(1, "Beginning", "Today", false)

                ImmersiveReaderEngine(
                    book = screen.book,
                    chapter = targetChapter,
                    onBack = {
                        currentScreen = Screen.BookProfile(screen.book)
                    },
                    onChapterUnlocked = {
                        // Action triggers unlocked rendering state
                    }
                )
            }
        }
    }
}
