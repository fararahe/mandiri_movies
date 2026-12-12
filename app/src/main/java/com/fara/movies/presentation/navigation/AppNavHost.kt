package com.fara.movies.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.fara.movies.presentation.detail.MovieDetailScreen
import com.fara.movies.presentation.genre.GenreScreen
import com.fara.movies.presentation.movies.MovieListScreen
import kotlinx.serialization.Serializable

@Serializable
data object GenreRoute

@Serializable
data class MovieListRoute(
    val genreId: Int,
    val genreName: String
)

@Serializable
data class MovieDetailRoute(
    val movieId: Int
)

@Composable
fun AppNavHost(
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = GenreRoute
    ) {
        composable<GenreRoute> {
            GenreScreen(
                onGenreClick = { genreId, genreName ->
                    navController.navigate(
                        MovieListRoute(
                            genreId = genreId,
                            genreName = genreName
                        )
                    )
                }
            )
        }

        composable<MovieListRoute> {
            MovieListScreen(
                onBackClick = { navController.navigateUp() },
                onMovieClick = { movieId ->
                    navController.navigate(MovieDetailRoute(movieId = movieId))
                }
            )
        }

        composable<MovieDetailRoute> {
            MovieDetailScreen(
                onBackClick = { navController.navigateUp() }
            )
        }
    }
}