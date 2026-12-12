package com.fara.movies.domain.usecase

import com.fara.movies.common.util.ResultState
import com.fara.movies.domain.repository.MovieRepository
import javax.inject.Inject

class GetMovieTrailerUseCase @Inject constructor(
    private val repository: MovieRepository
) {
    suspend operator fun invoke(movieId: Int): ResultState<String?> {
        return repository.getMovieTrailerKey(movieId)
    }
}