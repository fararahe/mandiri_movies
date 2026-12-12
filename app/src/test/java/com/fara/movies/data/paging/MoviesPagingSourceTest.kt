package com.fara.movies.data.paging

import androidx.paging.PagingConfig
import androidx.paging.PagingSource
import androidx.paging.testing.TestPager
import com.fara.movies.data.remote.api.TmdbApi
import com.fara.movies.data.remote.dto.MovieDto
import com.fara.movies.data.remote.dto.MovieListResponseDto
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.IOException

class MoviesPagingSourceTest {

    private lateinit var api: TmdbApi

    private val fakeMovieDtoPage1 = MovieDto(
        id = 1,
        title = "Dune: Part Two",
        posterPath = "/dune.jpg",
        backdropPath = "/dune_bg.jpg",
        voteAverage = 8.3,
        releaseDate = "2024-02-27"
    )

    private val fakeMovieDtoPage2 = MovieDto(
        id = 2,
        title = "Interstellar",
        posterPath = "/interstellar.jpg",
        backdropPath = "/interstellar_bg.jpg",
        voteAverage = 8.7,
        releaseDate = "2014-11-05"
    )

    @Before
    fun setUp() {
        api = mockk()
    }

    @Test
    fun `refresh returns first page when discoverMovies succeeds`() = runTest {
        // Given
        coEvery { api.discoverMoviesByGenre(genreId = 878, page = 1) } returns MovieListResponseDto(
            page = 1,
            totalPages = 2,
            results = listOf(fakeMovieDtoPage1)
        )

        val pagingSource = MoviesPagingSource(api = api, genreId = 878)
        val pager = TestPager(config = PagingConfig(pageSize = 20), pagingSource = pagingSource)

        // When
        val result = pager.refresh()

        // Then
        assertTrue(result is PagingSource.LoadResult.Page)
        val page = result as PagingSource.LoadResult.Page
        assertEquals(1, page.data.size)
        assertEquals("Dune: Part Two", page.data.first().title)
        assertNull(page.prevKey)
        assertEquals(2, page.nextKey)
    }

    @Test
    fun `append loads next page and sets nextKey null on last page`() = runTest {
        // Given
        coEvery { api.discoverMoviesByGenre(genreId = 878, page = 1) } returns MovieListResponseDto(
            page = 1,
            totalPages = 2,
            results = listOf(fakeMovieDtoPage1)
        )
        coEvery { api.discoverMoviesByGenre(genreId = 878, page = 2) } returns MovieListResponseDto(
            page = 2,
            totalPages = 2,
            results = listOf(fakeMovieDtoPage2)
        )

        val pagingSource = MoviesPagingSource(api = api, genreId = 878)
        val pager = TestPager(config = PagingConfig(pageSize = 20), pagingSource = pagingSource)

        // When: refresh page 1, then append page 2
        pager.refresh()
        val appendResult = pager.append()

        // Then
        assertTrue(appendResult is PagingSource.LoadResult.Page)
        val page2 = appendResult as PagingSource.LoadResult.Page
        assertEquals("Interstellar", page2.data.first().title)
        assertEquals(1, page2.prevKey)
        assertNull(page2.nextKey) // sudah halaman terakhir
    }

    @Test
    fun `refresh returns Error when api throws IOException`() = runTest {
        // Given
        coEvery { api.discoverMoviesByGenre(genreId = 878, page = 1) } throws IOException("No internet")

        val pagingSource = MoviesPagingSource(api = api, genreId = 878)
        val pager = TestPager(config = PagingConfig(pageSize = 20), pagingSource = pagingSource)

        // When
        val result = pager.refresh()

        // Then
        assertTrue(result is PagingSource.LoadResult.Error)
        val error = result as PagingSource.LoadResult.Error
        assertTrue(error.throwable is IOException)
    }
}