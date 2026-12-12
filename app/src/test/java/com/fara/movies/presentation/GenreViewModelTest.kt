package com.fara.movies.presentation

import com.fara.movies.common.util.ResultState
import com.fara.movies.domain.model.Genre
import com.fara.movies.domain.usecase.GetGenresUseCase
import com.fara.movies.presentation.genre.GenreViewModel
import com.fara.movies.util.MainDispatcherRule
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class GenreViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var getGenresUseCase: GetGenresUseCase

    @Before
    fun setUp() {
        getGenresUseCase = mockk()
    }

    @Test
    fun `fetchGenres success updates uiState with genres list`() = runTest {
        // Given
        val sampleGenres = listOf(
            Genre(28, "Action"),
            Genre(878, "Science Fiction")
        )
        coEvery { getGenresUseCase() } returns ResultState.Success(sampleGenres)

        // When
        val viewModel = GenreViewModel(getGenresUseCase)
        advanceUntilIdle()

        // Then
        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertEquals(sampleGenres, state.genres)
        assertNull(state.errorMessage)
    }

    @Test
    fun `fetchGenres error updates uiState with errorMessage`() = runTest {
        // Given
        coEvery { getGenresUseCase() } returns ResultState.Error("Unable to reach server")

        // When
        val viewModel = GenreViewModel(getGenresUseCase)
        advanceUntilIdle()

        // Then
        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertTrue(state.genres.isEmpty())
        assertEquals("Unable to reach server", state.errorMessage)
    }
}