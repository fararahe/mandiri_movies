package com.fara.movies.data.paging

import androidx.paging.PagingConfig
import androidx.paging.PagingSource
import androidx.paging.testing.TestPager
import com.fara.movies.data.remote.api.TmdbApi
import com.fara.movies.data.remote.dto.MovieDto
import com.fara.movies.data.remote.dto.MovieListResponseDto
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.IOException

class SearchMoviesPagingSourceTest {

    private lateinit var api: TmdbApi
    private val searchQuery = "Inception"

    private val fakeMovieDtoPage1 = MovieDto(
        id = 1,
        title = "Inception",
        posterPath = "/inception.jpg",
        backdropPath = "/inception_bg.jpg",
        voteAverage = 8.8,
        releaseDate = "2010-07-16",
        overview = "A thief who steals corporate secrets..."
    )

    private val fakeMovieDtoPage2 = MovieDto(
        id = 2,
        title = "Inception: The Cobol Job",
        posterPath = "/cobol.jpg",
        backdropPath = "/cobol_bg.jpg",
        voteAverage = 7.4,
        releaseDate = "2010-12-07",
        overview = "Animated prequel comic."
    )

    @Before
    fun setUp() {
        api = mockk()
    }

    @Test
    fun `refresh returns first page when searchMovies succeeds`() = runTest {
        // Given
        coEvery { api.searchMovies(query = searchQuery, page = 1) } returns MovieListResponseDto(
            page = 1,
            totalPages = 2,
            results = listOf(fakeMovieDtoPage1)
        )

        val pagingSource = SearchMoviesPagingSource(api = api, query = searchQuery)
        val pager = TestPager(config = PagingConfig(pageSize = 20), pagingSource = pagingSource)

        // When
        val result = pager.refresh()

        // Then
        assertTrue(result is PagingSource.LoadResult.Page)
        val page = result as PagingSource.LoadResult.Page
        assertEquals(1, page.data.size)
        assertEquals("Inception", page.data.first().title)
        assertNull(page.prevKey)
        assertEquals(2, page.nextKey)
        coVerify(exactly = 1) { api.searchMovies(query = searchQuery, page = 1) }
    }

    @Test
    fun `append loads second page and sets nextKey to null on last page`() = runTest {
        // Given
        coEvery { api.searchMovies(query = searchQuery, page = 1) } returns MovieListResponseDto(
            page = 1,
            totalPages = 2,
            results = listOf(fakeMovieDtoPage1)
        )
        coEvery { api.searchMovies(query = searchQuery, page = 2) } returns MovieListResponseDto(
            page = 2,
            totalPages = 2,
            results = listOf(fakeMovieDtoPage2)
        )

        val pagingSource = SearchMoviesPagingSource(api = api, query = searchQuery)
        val pager = TestPager(config = PagingConfig(pageSize = 20), pagingSource = pagingSource)

        // When
        pager.refresh()
        val appendResult = pager.append()

        // Then
        assertTrue(appendResult is PagingSource.LoadResult.Page)
        val page2 = appendResult as PagingSource.LoadResult.Page
        assertEquals("Inception: The Cobol Job", page2.data.first().title)
        assertEquals(1, page2.prevKey)
        assertNull(page2.nextKey)
    }

    @Test
    fun `refresh returns empty Page with null nextKey when no movies match query`() = runTest {
        // Given
        coEvery { api.searchMovies(query = "UnknownMovieXYZ", page = 1) } returns MovieListResponseDto(
            page = 1,
            totalPages = 1,
            results = emptyList()
        )

        val pagingSource = SearchMoviesPagingSource(api = api, query = "UnknownMovieXYZ")
        val pager = TestPager(config = PagingConfig(pageSize = 20), pagingSource = pagingSource)

        // When
        val result = pager.refresh()

        // Then
        assertTrue(result is PagingSource.LoadResult.Page)
        val page = result as PagingSource.LoadResult.Page
        assertTrue(page.data.isEmpty())
        assertNull(page.prevKey)
        assertNull(page.nextKey)
    }

    @Test
    fun `refresh returns Error when api throws IOException`() = runTest {
        // Given
        coEvery { api.searchMovies(query = searchQuery, page = 1) } throws IOException("Network error")

        val pagingSource = SearchMoviesPagingSource(api = api, query = searchQuery)
        val pager = TestPager(config = PagingConfig(pageSize = 20), pagingSource = pagingSource)

        // When
        val result = pager.refresh()

        // Then
        assertTrue(result is PagingSource.LoadResult.Error)
        val error = result as PagingSource.LoadResult.Error
        assertTrue(error.throwable is IOException)
    }
}