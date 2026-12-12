package com.fara.movies.presentation.detail

import com.fara.movies.domain.model.MovieDetail
import com.fara.movies.domain.model.Review

data class MovieDetailUiState(
    val isLoading: Boolean = false,
    val movieDetail: MovieDetail? = null,
    val trailerKey: String? = null,
    val reviews: List<Review> = emptyList(),
    val errorMessage: String? = null
)