package com.fara.movies.presentation.movies

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import androidx.paging.compose.itemKey
import com.fara.movies.common.ui.theme.MoviesTheme
import com.fara.movies.domain.model.Movie
import com.fara.movies.presentation.movies.components.MovieCard
import com.fara.movies.presentation.movies.components.MovieListTopBar
import kotlinx.coroutines.flow.flowOf

@Composable
fun MovieListScreen(
    onBackClick: () -> Unit,
    onMovieClick: (movieId: Int) -> Unit,
    viewModel: MovieListViewModel = hiltViewModel()
) {
    val movies = viewModel.moviesPagingFlow.collectAsLazyPagingItems()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    var isSearchActive by rememberSaveable { mutableStateOf(false) }

    MovieListContent(
        genreName = viewModel.genreName,
        searchQuery = searchQuery,
        isSearchActive = isSearchActive,
        onSearchActiveChange = { isSearchActive = it },
        onSearchQueryChange = viewModel::onSearchQueryChange,
        movies = movies,
        onBackClick = onBackClick,
        onMovieClick = onMovieClick
    )
}

@Composable
fun MovieListContent(
    genreName: String,
    searchQuery: String,
    isSearchActive: Boolean,
    onSearchActiveChange: (Boolean) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    movies: LazyPagingItems<Movie>,
    onBackClick: () -> Unit,
    onMovieClick: (movieId: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val refreshState = movies.loadState.refresh

    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            MovieListTopBar(
                genreName = genreName,
                searchQuery = searchQuery,
                isSearchActive = isSearchActive,
                onSearchActiveChange = onSearchActiveChange,
                onSearchQueryChange = onSearchQueryChange,
                onBackClick = onBackClick
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when {
                refreshState is LoadState.Loading -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }

                refreshState is LoadState.Error -> {
                    Column(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = refreshState.error.localizedMessage ?: "Failed to load movies.",
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(onClick = { movies.retry() }) {
                            Text(
                                text = "Retry",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }

                refreshState is LoadState.NotLoading && movies.itemCount == 0 -> {
                    Text(
                        text = if (searchQuery.isNotBlank()) {
                            "No movies found for \"$searchQuery\""
                        } else {
                            "No movies available in this genre."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(24.dp)
                    )
                }

                else -> {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(
                            count = movies.itemCount,
                            key = movies.itemKey { it.id }
                        ) { index ->
                            movies[index]?.let { movie ->
                                MovieCard(
                                    movie = movie,
                                    onClick = { onMovieClick(movie.id) }
                                )
                            }
                        }

                        when (val appendState = movies.loadState.append) {
                            is LoadState.Loading -> {
                                item(span = { GridItemSpan(maxLineSpan) }) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 16.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        CircularProgressIndicator(modifier = Modifier.size(28.dp))
                                    }
                                }
                            }

                            is LoadState.Error -> {
                                item(span = { GridItemSpan(maxLineSpan) }) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 12.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            text = appendState.error.localizedMessage
                                                ?: "Could not load more movies.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.error,
                                            textAlign = TextAlign.Center
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        OutlinedButton(onClick = { movies.retry() }) {
                                            Text(
                                                text = "Load More",
                                                style = MaterialTheme.typography.labelMedium
                                            )
                                        }
                                    }
                                }
                            }

                            is LoadState.NotLoading -> Unit
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, name = "Movie List Screen Load")
@Preview(
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    name = "Movie List Screen Load - Dark"
)
@Composable
private fun MovieListScreenLoadPreview() {
    val sampleMovies = flowOf(
        PagingData.from(
            listOf(
                Movie(
                    id = 1,
                    title = "Dune: Part Two",
                    overview = "",
                    posterUrl = "",
                    backdropUrl = "",
                    releaseDate = "2024-02-27",
                    voteAverage = 8.3
                ),
                Movie(
                    id = 2,
                    title = "Oppenheimer",
                    overview = "",
                    posterUrl = "",
                    backdropUrl = "",
                    releaseDate = "2023-07-19",
                    voteAverage = 8.1
                ),
                Movie(
                    id = 3,
                    title = "Spider-Man: Across the Spider-Verse",
                    overview = "",
                    posterUrl = "",
                    backdropUrl = "",
                    releaseDate = "2023-05-31",
                    voteAverage = 8.4
                ),
                Movie(
                    id = 4,
                    title = "Interstellar",
                    overview = "",
                    posterUrl = "",
                    backdropUrl = "",
                    releaseDate = "2014-11-05",
                    voteAverage = 8.4
                )
            )
        )
    ).collectAsLazyPagingItems()

    MoviesTheme {
        MovieListContent(
            genreName = "Science Fiction",
            searchQuery = "",
            isSearchActive = false,
            onSearchActiveChange = {},
            onSearchQueryChange = {},
            movies = sampleMovies,
            onBackClick = {},
            onMovieClick = {}
        )
    }
}

@Preview(showBackground = true, name = "Movie List Screen")
@Preview(
    showBackground = true,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
    name = "Movie List Screen - Dark"
)
@Composable
private fun MovieListScreenPreview() {
    val sampleMovies = flowOf(
        PagingData.from(
            data = listOf(
                Movie(
                    id = 1,
                    title = "Dune: Part Two",
                    overview = "",
                    posterUrl = "https://image.tmdb.org/t/p/w500/5ffVOGY3x3Sn3jovzvycJeizpks.jpg",
                    backdropUrl = "",
                    releaseDate = "2024-02-27",
                    voteAverage = 8.3
                ),
                Movie(
                    id = 2,
                    title = "Oppenheimer",
                    overview = "",
                    posterUrl = "https://image.tmdb.org/t/p/w500/s5nq2q5tB9N0nUYsZE9LR1BuQw6.jpg",
                    backdropUrl = "",
                    releaseDate = "2023-07-19",
                    voteAverage = 8.1
                ),
                Movie(
                    id = 3,
                    title = "Spider-Man: Across the Spider-Verse",
                    overview = "",
                    posterUrl = "",
                    backdropUrl = "",
                    releaseDate = "2023-05-31",
                    voteAverage = 8.4
                ),
                Movie(
                    id = 4,
                    title = "Interstellar",
                    overview = "",
                    posterUrl = "",
                    backdropUrl = "",
                    releaseDate = "2014-11-05",
                    voteAverage = 8.4
                )
            ),
            sourceLoadStates = LoadStates(
                refresh = LoadState.NotLoading(endOfPaginationReached = false),
                prepend = LoadState.NotLoading(endOfPaginationReached = true),
                append = LoadState.NotLoading(endOfPaginationReached = false)
            )
        )
    ).collectAsLazyPagingItems()

    MoviesTheme {
        MovieListContent(
            genreName = "Science Fiction",
            searchQuery = "",
            isSearchActive = false,
            onSearchActiveChange = {},
            onSearchQueryChange = {},
            movies = sampleMovies,
            onBackClick = {},
            onMovieClick = {}
        )
    }
}