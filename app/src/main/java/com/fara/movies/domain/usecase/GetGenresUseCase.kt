package com.fara.movies.domain.usecase

import com.fara.movies.common.util.ResultState
import com.fara.movies.domain.model.Genre
import com.fara.movies.domain.repository.MovieRepository
import javax.inject.Inject

class GetGenresUseCase @Inject constructor(
    private val repository: MovieRepository
) {
    suspend operator fun invoke(): ResultState<List<Genre>> {
        return repository.getGenres()
    }
}