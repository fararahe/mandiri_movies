package com.fara.movies.presentation.detail

import android.content.res.Configuration
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.LoadState
import androidx.paging.LoadStates
import androidx.paging.PagingData
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import com.fara.movies.common.ui.theme.MoviesTheme
import com.fara.movies.domain.model.Genre
import com.fara.movies.domain.model.MovieDetail
import com.fara.movies.domain.model.Review
import com.fara.movies.presentation.detail.components.MovieDetailHeader
import com.fara.movies.presentation.detail.components.MovieDetailTopBar
import com.fara.movies.presentation.detail.components.MovieOverviewSection
import com.fara.movies.presentation.detail.components.YoutubeTrailerPlayer
import com.fara.movies.presentation.detail.components.movieReviewSection
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch

@Composable
fun MovieDetailScreen(
    onBackClick: () -> Unit,
    viewModel: MovieDetailViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val reviews = viewModel.reviewsPagingFlow.collectAsLazyPagingItems()

    MovieDetailContent(
        uiState = uiState,
        reviews = reviews,
        onBackClick = onBackClick,
        onRetryClick = viewModel::fetchMovieDetail
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MovieDetailContent(
    uiState: MovieDetailUiState,
    reviews: LazyPagingItems<Review>,
    onBackClick: () -> Unit,
    onRetryClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val listState = rememberLazyListState()
    val isScrolled by remember {
        derivedStateOf {
            listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 140
        }
    }
    val coroutineScope = rememberCoroutineScope()
    val showScrollToTop by remember {
        derivedStateOf {
            listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 500
        }
    }
    var activeTrailerKey by remember { mutableStateOf<String?>(null) }

    Scaffold(
        modifier = modifier,
        containerColor = colors.background
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            when {
                uiState.isLoading -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }

                uiState.errorMessage != null -> {
                    Column(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = uiState.errorMessage,
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center,
                            color = colors.error
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(onClick = onRetryClick) {
                            Text(
                                text = "Retry",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }

                uiState.movieDetail != null -> {
                    val movie = uiState.movieDetail
                    val uriHandler = LocalUriHandler.current

                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 32.dp)
                    ) {
                        item(key = "detail_header") {
                            MovieDetailHeader(
                                movie = movie,
                                numOfReview = reviews.itemCount,
                                trailerKey = uiState.trailerKey,
                                onPlayTrailerClick = { key ->
                                    activeTrailerKey = key
                                }
                            )
                        }

                        item(key = "overview_section") {
                            MovieOverviewSection(
                                genres = movie.genres,
                                overview = movie.overview
                            )
                        }

                        movieReviewSection(reviews = reviews)
                    }
                }
            }

            MovieDetailTopBar(
                title = uiState.movieDetail?.title,
                isScrolled = isScrolled,
                onBackClick = onBackClick,
                modifier = Modifier.align(Alignment.TopCenter)
            )

            AnimatedVisibility(
                visible = showScrollToTop && uiState.movieDetail != null,
                enter = fadeIn() + scaleIn(initialScale = 0.85f),
                exit = fadeOut() + scaleOut(targetScale = 0.85f),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .navigationBarsPadding()
                    .padding(20.dp)
            ) {
                SmallFloatingActionButton(
                    onClick = {
                        coroutineScope.launch {
                            listState.animateScrollToItem(0)
                        }
                    },
                    shape = CircleShape,
                    containerColor = colors.primaryContainer,
                    contentColor = colors.onPrimaryContainer
                ) {
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowUp,
                        contentDescription = "Scroll to top"
                    )
                }
            }

            activeTrailerKey?.let { videoId ->
                val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

                ModalBottomSheet(
                    onDismissRequest = { activeTrailerKey = null },
                    sheetState = sheetState,
                    containerColor = colors.surface
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                            .padding(bottom = 28.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = uiState.movieDetail?.title ?: "Official Trailer",
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.onSurface
                        )

                        YoutubeTrailerPlayer(videoId = videoId)
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, name = "Movie Detail - Light")
@Preview(
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    name = "Movie Detail - Dark"
)
@Composable
private fun MovieDetailDarkScreenPreview() {
    val sampleReviews = flowOf(
        PagingData.from(
            data = listOf(
                Review(
                    id = "1",
                    author = "CinemaEnthusiast",
                    rating = 9.0,
                    content = "Denis Villeneuve delivers a monumental sci-fi sequel that expands the world of Arrakis with breathtaking cinematography, thunderous sound design, and deeply compelling character arcs.",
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
        MovieDetailContent(
            uiState = MovieDetailUiState(
                movieDetail = MovieDetail(
                    id = 1,
                    title = "Dune: Part Two",
                    overview = "Follow the mythic journey of Paul Atreides as he unites with Chani and the Fremen while on a path of revenge against the conspirators who destroyed his family.",
                    posterUrl = "",
                    backdropUrl = "",
                    releaseDate = "2024-02-27",
                    runtime = 166,
                    voteAverage = 8.3,
                    genres = listOf(
                        Genre(878, "Science Fiction"),
                        Genre(12, "Adventure"),
                        Genre(18, "Drama")
                    )
                ),
                trailerKey = "Way9Dexny3w"
            ),
            reviews = sampleReviews,
            onBackClick = {},
            onRetryClick = {}
        )
    }
}