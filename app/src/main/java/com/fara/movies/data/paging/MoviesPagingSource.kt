package com.fara.movies.data.paging

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.fara.movies.data.mapper.toDomain
import com.fara.movies.data.remote.api.TmdbApi
import com.fara.movies.domain.model.Movie

class MoviesPagingSource(
    private val api: TmdbApi,
    private val genreId: Int
) : PagingSource<Int, Movie>() {

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Movie> {
        return try {
            val page = params.key ?: 1
            val response = api.discoverMoviesByGenre(genreId = genreId, page = page)
            val movies = response.results?.map { it.toDomain() }.orEmpty()

            LoadResult.Page(
                data = movies,
                prevKey = if (page == 1) null else page - 1,
                nextKey = if (movies.isEmpty() || page >= (response.totalPages ?: 1)) null else page + 1
            )
        } catch (e: Exception) {
            LoadResult.Error(e)
        }
    }

    override fun getRefreshKey(state: PagingState<Int, Movie>): Int? {
        return state.anchorPosition?.let { anchorPosition ->
            state.closestPageToPosition(anchorPosition)?.prevKey?.plus(1)
                ?: state.closestPageToPosition(anchorPosition)?.nextKey?.minus(1)
        }
    }
}