package com.fara.movies.presentation.genre

import com.fara.movies.domain.model.Genre

data class GenreUiState(
    val isLoading: Boolean = false,
    val genres: List<Genre> = emptyList(),
    val errorMessage: String? = null
)