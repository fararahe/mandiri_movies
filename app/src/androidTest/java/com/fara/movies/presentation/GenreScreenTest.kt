package com.fara.movies.presentation

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.fara.movies.common.ui.theme.MoviesTheme
import com.fara.movies.domain.model.Genre
import com.fara.movies.presentation.genre.GenreContent
import com.fara.movies.presentation.genre.GenreUiState
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class GenreScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun genreContent_displaysGenresAndHandlesClick() {
        var clickedGenreId = -1
        val sampleGenres = listOf(
            Genre(id = 28, name = "Action"),
            Genre(id = 878, name = "Science Fiction")
        )

        composeTestRule.setContent {
            MoviesTheme {
                GenreContent(
                    uiState = GenreUiState(
                        isLoading = false,
                        genres = sampleGenres,
                        errorMessage = null
                    ),
                    onGenreClick = { genreId, _ -> clickedGenreId = genreId },
                    onRetryClick = {}
                )
            }
        }

        // Pastikan teks genre muncul di layar
        composeTestRule.onNodeWithText("Action").assertIsDisplayed()
        composeTestRule.onNodeWithText("Science Fiction").assertIsDisplayed()

        // Simulasikan klik pada item genre
        composeTestRule.onNodeWithText("Science Fiction").performClick()
        assertEquals(878, clickedGenreId)
    }

    @Test
    fun genreContent_displaysErrorAndTriggersRetry() {
        var retryClicked = false

        composeTestRule.setContent {
            MoviesTheme {
                GenreContent(
                    uiState = GenreUiState(
                        isLoading = false,
                        genres = emptyList(),
                        errorMessage = "No internet connection"
                    ),
                    onGenreClick = { _, _ -> },
                    onRetryClick = { retryClicked = true }
                )
            }
        }

        // Pastikan pesan error dan tombol Retry tampil
        composeTestRule.onNodeWithText("No internet connection").assertIsDisplayed()
        composeTestRule.onNodeWithText("Retry").performClick()
        assertEquals(true, retryClicked)
    }
}