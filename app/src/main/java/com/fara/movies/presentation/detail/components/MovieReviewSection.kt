package com.fara.movies.presentation.detail.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.paging.LoadState
import androidx.paging.LoadStates
import androidx.paging.PagingData
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import com.fara.movies.common.ui.theme.MoviesTheme
import com.fara.movies.domain.model.Review
import kotlinx.coroutines.flow.flowOf

fun LazyListScope.movieReviewSection(
    reviews: LazyPagingItems<Review>
) {
    // Header Section
    item(key = "reviews_header") {
        val colors = MaterialTheme.colorScheme

        HorizontalDivider(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 22.dp),
            color = colors.outlineVariant.copy(alpha = 0.4f)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "AUDIENCE REVIEWS",
                style = MaterialTheme.typography.labelSmall,
                color = colors.primary
            )

            if (reviews.itemCount > 0) {
                Surface(
                    shape = CircleShape,
                    color = colors.surfaceContainerHigh
                ) {
                    Text(
                        text = "${reviews.itemCount}",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }
        }
    }

    // Refresh States (Loading / Error / Empty)
    when (val refreshState = reviews.loadState.refresh) {
        is LoadState.Loading -> {
            item(key = "reviews_loading") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(28.dp))
                }
            }
        }

        is LoadState.Error -> {
            item(key = "reviews_error") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = refreshState.error.localizedMessage ?: "Failed to load reviews.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(onClick = { reviews.retry() }) {
                        Text("Retry Reviews")
                    }
                }
            }
        }

        is LoadState.NotLoading -> {
            if (reviews.itemCount == 0) {
                item(key = "reviews_empty") {
                    val colors = MaterialTheme.colorScheme
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = colors.surfaceContainerLow,
                        border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                    ) {
                        Text(
                            text = "No user reviews yet for this movie.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.onSurfaceVariant,
                            modifier = Modifier.padding(20.dp)
                        )
                    }
                }
            }
        }
    }

    // Paged Review Items
    items(
        count = reviews.itemCount,
        key = reviews.itemKey { it.id }
    ) { index ->
        reviews[index]?.let { review ->
            ReviewCard(
                review = review,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)
            )
        }
    }

    // Append States
    when (reviews.loadState.append) {
        is LoadState.Loading -> {
            item(key = "reviews_append_loading") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp))
                }
            }
        }

        is LoadState.Error -> {
            item(key = "reviews_append_error") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    OutlinedButton(onClick = { reviews.retry() }) {
                        Text("Load More Reviews")
                    }
                }
            }
        }

        is LoadState.NotLoading -> Unit
    }
}

@Preview(showBackground = true, name = "Review Section - Populated")
@Composable
private fun MovieReviewSectionPreview() {
    val sampleReviews = flowOf(
        PagingData.from(
            data = listOf(
                Review(
                    id = "1",
                    author = "CinemaEnthusiast",
                    rating = 9.0,
                    content = "Denis Villeneuve delivers a monumental sci-fi sequel that expands the world of Arrakis with breathtaking cinematography and thunderous sound design.",
                    createdAt = "2024-03-01"
                ),
                Review(
                    id = "2",
                    author = "FilmCriticID",
                    rating = 8.5,
                    content = "A rare blockbuster that trusts its audience. Every frame feels deliberate, immersive, and emotionally resonant from start to finish.",
                    createdAt = "2024-03-04"
                )
            ),
            sourceLoadStates = LoadStates(
                refresh = LoadState.NotLoading(endOfPaginationReached = true),
                prepend = LoadState.NotLoading(endOfPaginationReached = true),
                append = LoadState.NotLoading(endOfPaginationReached = true)
            )
        )
    ).collectAsLazyPagingItems()

    MoviesTheme {
        LazyColumn {
            movieReviewSection(reviews = sampleReviews)
        }
    }
}

@Preview(showBackground = true, name = "Review Section - Empty")
@Composable
private fun MovieReviewSectionEmptyPreview() {
    val emptyReviews = flowOf(
        PagingData.from(
            data = emptyList<Review>(),
            sourceLoadStates = LoadStates(
                refresh = LoadState.NotLoading(endOfPaginationReached = true),
                prepend = LoadState.NotLoading(endOfPaginationReached = true),
                append = LoadState.NotLoading(endOfPaginationReached = true)
            )
        )
    ).collectAsLazyPagingItems()

    MoviesTheme {
        LazyColumn {
            movieReviewSection(reviews = emptyReviews)
        }
    }
}