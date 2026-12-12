package com.fara.movies.domain.repository

import androidx.paging.PagingData
import com.fara.movies.common.util.ResultState
import com.fara.movies.domain.model.Genre
import com.fara.movies.domain.model.Movie
import com.fara.movies.domain.model.MovieDetail
import com.fara.movies.domain.model.Review
import kotlinx.coroutines.flow.Flow

interface MovieRepository {
    suspend fun getGenres(): ResultState<List<Genre>>
    fun getMoviesByGenre(genreId: Int): Flow<PagingData<Movie>>
    fun searchMovies(query: String): Flow<PagingData<Movie>>
    suspend fun getMovieDetail(movieId: Int): ResultState<MovieDetail>
    fun getMovieReviews(movieId: Int): Flow<PagingData<Review>>
    suspend fun getMovieTrailerKey(movieId: Int): ResultState<String?>
}