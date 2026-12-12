package com.fara.movies.data.paging

import androidx.paging.PagingConfig
import androidx.paging.PagingSource
import androidx.paging.testing.TestPager
import com.fara.movies.data.remote.api.TmdbApi
import com.fara.movies.data.remote.dto.AuthorDetailsDto
import com.fara.movies.data.remote.dto.ReviewDto
import com.fara.movies.data.remote.dto.ReviewResponseDto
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

class ReviewsPagingSourceTest {

    private lateinit var api: TmdbApi
    private val movieId = 101

    private val fakeReviewDtoPage1 = ReviewDto(
        id = "rev_1",
        author = "John Doe",
        authorDetails = AuthorDetailsDto(
            rating = 8.5
        ),
        content = "Amazing cinematography and sound design!",
        createdAt = "2024-03-01T10:00:00.000Z"
    )

    private val fakeReviewDtoPage2 = ReviewDto(
        id = "rev_2",
        author = "Jane Smith",
        authorDetails = AuthorDetailsDto(
            rating = 9.0
        ),
        content = "A masterpiece of sci-fi storytelling.",
        createdAt = "2024-03-02T14:30:00.000Z"
    )

    @Before
    fun setUp() {
        api = mockk()
    }

    @Test
    fun `refresh returns first page when getMovieReviews succeeds`() = runTest {
        // Given
        coEvery { api.getMovieReviews(movieId = movieId, page = 1) } returns ReviewResponseDto(
            page = 1,
            totalPages = 2,
            results = listOf(fakeReviewDtoPage1)
        )

        val pagingSource = ReviewsPagingSource(api = api, movieId = movieId)
        val pager = TestPager(config = PagingConfig(pageSize = 20), pagingSource = pagingSource)

        // When
        val result = pager.refresh()

        // Then
        assertTrue(result is PagingSource.LoadResult.Page)
        val page = result as PagingSource.LoadResult.Page
        assertEquals(1, page.data.size)
        assertEquals("John Doe", page.data.first().author)
        assertNull(page.prevKey)
        assertEquals(2, page.nextKey)
        coVerify(exactly = 1) { api.getMovieReviews(movieId = movieId, page = 1) }
    }

    @Test
    fun `append loads second page and sets nextKey to null on last page`() = runTest {
        // Given
        coEvery { api.getMovieReviews(movieId = movieId, page = 1) } returns ReviewResponseDto(
            page = 1,
            totalPages = 2,
            results = listOf(fakeReviewDtoPage1)
        )
        coEvery { api.getMovieReviews(movieId = movieId, page = 2) } returns ReviewResponseDto(
            page = 2,
            totalPages = 2,
            results = listOf(fakeReviewDtoPage2)
        )

        val pagingSource = ReviewsPagingSource(api = api, movieId = movieId)
        val pager = TestPager(config = PagingConfig(pageSize = 20), pagingSource = pagingSource)

        // When
        pager.refresh()
        val appendResult = pager.append()

        // Then
        assertTrue(appendResult is PagingSource.LoadResult.Page)
        val page2 = appendResult as PagingSource.LoadResult.Page
        assertEquals("Jane Smith", page2.data.first().author)
        assertEquals(1, page2.prevKey)
        assertNull(page2.nextKey)
    }

    @Test
    fun `refresh returns empty Page with null nextKey when movie has no reviews`() = runTest {
        // Given
        coEvery { api.getMovieReviews(movieId = movieId, page = 1) } returns ReviewResponseDto(
            page = 1,
            totalPages = 1,
            results = emptyList()
        )

        val pagingSource = ReviewsPagingSource(api = api, movieId = movieId)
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
        coEvery { api.getMovieReviews(movieId = movieId, page = 1) } throws IOException("No internet connection")

        val pagingSource = ReviewsPagingSource(api = api, movieId = movieId)
        val pager = TestPager(config = PagingConfig(pageSize = 20), pagingSource = pagingSource)

        // When
        val result = pager.refresh()

        // Then
        assertTrue(result is PagingSource.LoadResult.Error)
        val error = result as PagingSource.LoadResult.Error
        assertTrue(error.throwable is IOException)
    }
}