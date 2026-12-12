package com.fara.movies.presentation.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.fara.movies.common.util.ResultState
import com.fara.movies.domain.model.Review
import com.fara.movies.domain.usecase.GetMovieDetailUseCase
import com.fara.movies.domain.usecase.GetMovieReviewsUseCase
import com.fara.movies.domain.usecase.GetMovieTrailerUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MovieDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getMovieDetailUseCase: GetMovieDetailUseCase,
    private val getMovieTrailerUseCase: GetMovieTrailerUseCase,
    getMovieReviewsUseCase: GetMovieReviewsUseCase,
) : ViewModel() {

    private val movieId: Int = savedStateHandle["movieId"] ?: 0

    private val _uiState = MutableStateFlow(MovieDetailUiState())
    val uiState: StateFlow<MovieDetailUiState> = _uiState.asStateFlow()

    val reviewsPagingFlow: Flow<PagingData<Review>> = getMovieReviewsUseCase(movieId)
        .cachedIn(viewModelScope)

    init {
        fetchMovieDetail()
    }

    fun fetchMovieDetail() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            val detailDeferred = async { getMovieDetailUseCase(movieId) }
            val trailerDeferred = async { getMovieTrailerUseCase(movieId) }

            val detailResult = detailDeferred.await()
            val trailerResult = trailerDeferred.await()

            val trailerKey = (trailerResult as? ResultState.Success)?.data

            when (detailResult) {
                is ResultState.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            movieDetail = detailResult.data,
                            trailerKey = trailerKey,
                            errorMessage = null
                        )
                    }
                }
                is ResultState.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = detailResult.message
                        )
                    }
                }
                is ResultState.Loading -> {
                    _uiState.update { it.copy(isLoading = true) }
                }
            }
        }
    }
}