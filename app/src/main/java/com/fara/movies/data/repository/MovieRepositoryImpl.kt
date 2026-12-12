package com.fara.movies.data.repository

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import com.fara.movies.common.util.ResultState
import com.fara.movies.common.util.safeApiCall
import com.fara.movies.data.mapper.toDomain
import com.fara.movies.data.paging.MoviesPagingSource
import com.fara.movies.data.paging.ReviewsPagingSource
import com.fara.movies.data.paging.SearchMoviesPagingSource
import com.fara.movies.data.remote.api.TmdbApi
import com.fara.movies.domain.model.Genre
import com.fara.movies.domain.model.Movie
import com.fara.movies.domain.model.MovieDetail
import com.fara.movies.domain.model.Review
import com.fara.movies.domain.repository.MovieRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class MovieRepositoryImpl @Inject constructor(
    private val api: TmdbApi
): MovieRepository {
    override suspend fun getGenres(): ResultState<List<Genre>> = safeApiCall {
        val response = api.getGenres()
        response.genres?.map { it.toDomain() }.orEmpty()
    }

    override fun getMoviesByGenre(genreId: Int): Flow<PagingData<Movie>> {
        return Pager(
            config = PagingConfig(
                pageSize = 20,
                enablePlaceholders = false
            ),
            pagingSourceFactory = { MoviesPagingSource(api = api, genreId = genreId) }
        ).flow
    }

    override fun searchMovies(query: String): Flow<PagingData<Movie>> {
        return Pager(
            config = PagingConfig(pageSize = 20, enablePlaceholders = false),
            pagingSourceFactory = { SearchMoviesPagingSource(api = api, query = query) }
        ).flow
    }

    override suspend fun getMovieDetail(movieId: Int): ResultState<MovieDetail> = safeApiCall {
        api.getMovieDetail(movieId).toDomain()
    }

    override fun getMovieReviews(movieId: Int): Flow<PagingData<Review>> {
        return Pager(
            config = PagingConfig(
                pageSize = 20,
                enablePlaceholders = false
            ),
            pagingSourceFactory = { ReviewsPagingSource(api = api, movieId = movieId) }
        ).flow
    }

    override suspend fun getMovieTrailerKey(movieId: Int): ResultState<String?> = safeApiCall {
        val videos = api.getMovieVideos(movieId).results.orEmpty()
        val youtubeVideo = videos.filter { it.site.equals("Youtube", ignoreCase = true) }

        youtubeVideo.firstOrNull { it.type.equals("Trailer", ignoreCase = true) }?.key
            ?: youtubeVideo.firstOrNull()?.key
    }
}