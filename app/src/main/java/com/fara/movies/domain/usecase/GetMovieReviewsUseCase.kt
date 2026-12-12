package com.fara.movies.domain.usecase

import androidx.paging.PagingData
import com.fara.movies.domain.model.Review
import kotlinx.coroutines.flow.Flow
import com.fara.movies.domain.repository.MovieRepository
import javax.inject.Inject

class GetMovieReviewsUseCase @Inject constructor(
    private val repository: MovieRepository
) {
    operator fun invoke(movieId: Int): Flow<PagingData<Review>> {
        return repository.getMovieReviews(movieId)
    }
}