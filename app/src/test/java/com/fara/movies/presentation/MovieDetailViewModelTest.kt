package com.fara.movies.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.paging.PagingData
import com.fara.movies.common.util.ResultState
import com.fara.movies.domain.model.Genre
import com.fara.movies.domain.model.MovieDetail
import com.fara.movies.domain.usecase.GetMovieDetailUseCase
import com.fara.movies.domain.usecase.GetMovieReviewsUseCase
import com.fara.movies.domain.usecase.GetMovieTrailerUseCase
import com.fara.movies.presentation.detail.MovieDetailViewModel
import com.fara.movies.util.MainDispatcherRule
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Rule
import org.junit.Test


@OptIn(ExperimentalCoroutinesApi::class)
class MovieDetailViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var getMovieDetailUseCase: GetMovieDetailUseCase
    private lateinit var getMovieTrailerUseCase: GetMovieTrailerUseCase
    private lateinit var getMovieReviewsUseCase: GetMovieReviewsUseCase
    private lateinit var savedStateHandle: SavedStateHandle

    private val movieId = 101

    private val fakeMovieDetail = MovieDetail(
        id = movieId,
        title = "Dune: Part Two",
        overview = "Paul Atreides unites with Chani and the Fremen.",
        posterUrl = "https://image.tmdb.org/t/p/w500/poster.jpg",
        backdropUrl = "https://image.tmdb.org/t/p/w780/backdrop.jpg",
        releaseDate = "2024-02-27",
        runtime = 166,
        voteAverage = 8.3,
        genres = listOf(Genre(878, "Science Fiction"))
    )

    @Before
    fun setUp() {
        getMovieDetailUseCase = mockk()
        getMovieTrailerUseCase = mockk()
        getMovieReviewsUseCase = mockk()
        savedStateHandle = SavedStateHandle(mapOf("movieId" to movieId))

        every { getMovieReviewsUseCase(movieId) } returns flowOf(PagingData.empty())
    }

    @Test
    fun `init fetches movie detail and trailer successfully`() = runTest {
        // Given
        coEvery { getMovieDetailUseCase(movieId) } returns ResultState.Success(fakeMovieDetail)
        coEvery { getMovieTrailerUseCase(movieId) } returns ResultState.Success("Way9Dexny3w")

        // When
        val viewModel = createViewModel()
        advanceUntilIdle()

        // Then
        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertEquals(fakeMovieDetail, state.movieDetail)
        assertEquals("Way9Dexny3w", state.trailerKey)
        assertNull(state.errorMessage)
    }

    @Test
    fun `init still displays movie detail when trailer fails`() = runTest {
        // Given
        coEvery { getMovieDetailUseCase(movieId) } returns ResultState.Success(fakeMovieDetail)
        coEvery { getMovieTrailerUseCase(movieId) } returns ResultState.Error("No trailer found")

        // When
        val viewModel = createViewModel()
        advanceUntilIdle()

        // Then
        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertEquals(fakeMovieDetail, state.movieDetail)
        assertNull(state.trailerKey)
        assertNull(state.errorMessage)
    }

    @Test
    fun `init sets errorMessage when movie detail fails`() = runTest {
        // Given
        coEvery { getMovieDetailUseCase(movieId) } returns ResultState.Error("No internet connection")
        coEvery { getMovieTrailerUseCase(movieId) } returns ResultState.Error("No internet connection")

        // When
        val viewModel = createViewModel()
        advanceUntilIdle()

        // Then
        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertNull(state.movieDetail)
        assertEquals("No internet connection", state.errorMessage)
    }

    @Test
    fun `fetchMovieDetail retry recovers from previous error`() = runTest {
        // Given: first call fails, second call succeeds
        coEvery { getMovieDetailUseCase(movieId) } returnsMany listOf(
            ResultState.Error("Network timeout"),
            ResultState.Success(fakeMovieDetail)
        )
        coEvery { getMovieTrailerUseCase(movieId) } returns ResultState.Success("Way9Dexny3w")

        val viewModel = createViewModel()
        advanceUntilIdle()
        assertEquals("Network timeout", viewModel.uiState.value.errorMessage)

        // When: user clicks Retry
        viewModel.fetchMovieDetail()
        advanceUntilIdle()

        // Then
        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertEquals(fakeMovieDetail, state.movieDetail)
        assertNull(state.errorMessage)
        coVerify(exactly = 2) { getMovieDetailUseCase(movieId) }
    }

    private fun createViewModel(): MovieDetailViewModel {
        return MovieDetailViewModel(
            savedStateHandle = savedStateHandle,
            getMovieDetailUseCase = getMovieDetailUseCase,
            getMovieTrailerUseCase = getMovieTrailerUseCase,
            getMovieReviewsUseCase = getMovieReviewsUseCase
        )
    }
}