package com.fara.movies.presentation.detail.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.BrokenImage
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import com.fara.movies.common.ui.theme.MoviesTheme
import com.fara.movies.domain.model.Genre
import com.fara.movies.domain.model.MovieDetail
import java.util.Locale

@Composable
fun MovieDetailHeader(
    movie: MovieDetail,
    trailerKey: String?,
    numOfReview: Int,
    onPlayTrailerClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(356.dp)
    ) {
        // Backdrop Image + Single Gradient Scrim + Play Trailer Button
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(260.dp)
        ) {
            SubcomposeAsyncImage(
                model = movie.backdropUrl.ifEmpty { movie.posterUrl },
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .background(colors.surfaceContainerHigh)
            )

            // Gradient Scrim
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.45f),
                                colors.background.copy(alpha = 0.55f),
                                colors.background
                            )
                        )
                    )
            )

            // Tombol Play Trailer di tengah backdrop (muncul hanya jika trailer tersedia)
            if (!trailerKey.isNullOrBlank()) {
                Surface(
                    onClick = { onPlayTrailerClick(trailerKey) },
                    shape = CircleShape,
                    color = colors.primary.copy(alpha = 0.92f),
                    contentColor = colors.onPrimary,
                    border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.35f)),
                    shadowElevation = 8.dp,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(bottom = 36.dp)
                        .size(54.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = "Play Trailer",
                            modifier = Modifier.size(30.dp)
                        )
                    }
                }
            }
        }

        // Poster Card + Info Column dengan tinggi sejajar (IntrinsicSize.Min)
        Row(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
                .padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, colors.outlineVariant),
                color = colors.surfaceContainerHigh,
                shadowElevation = 6.dp,
                modifier = Modifier
                    .width(120.dp)
                    .aspectRatio(2f / 3f)
            ) {
                SubcomposeAsyncImage(
                    model = movie.posterUrl,
                    contentDescription = movie.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                    loading = {
                        Box(contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                strokeWidth = 2.dp
                            )
                        }
                    },
                    error = {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.BrokenImage,
                                contentDescription = null,
                                tint = colors.onSurfaceVariant.copy(alpha = 0.5f)
                            )
                        }
                    }
                )
            }

            // Column sejajar penuh dengan tinggi poster (180.dp)
            Column(
                modifier = Modifier
                    .weight(1f),
            ) {
                // Bagian Atas: Judul Film
                Text(
                    text = movie.title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = colors.onBackground,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Bagian Tengah: Rating Chip + Jumlah Review
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = colors.surfaceContainerHigh,
                        border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.5f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = null,
                                tint = Color(0xFFFFC107),
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = String.format(Locale.US, "%.1f", movie.voteAverage),
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.onSurface
                            )
                        }
                    }

                    val reviewText = when (numOfReview) {
                        0 -> "(No reviews yet)"
                        1 -> "(1 review)"
                        else -> "(${numOfReview} reviews)"
                    }

                    Text(
                        text = reviewText,
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))
                // Bagian Bawah: Release Date, Duration & Genres
                Column(
                    verticalArrangement = Arrangement.spacedBy(15.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CalendarToday,
                            contentDescription = null,
                            tint = colors.primary,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = movie.releaseDate.ifEmpty { "TBA" },
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.onSurfaceVariant
                        )
                    }

                    if (movie.runtime > 0) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AccessTime,
                                contentDescription = null,
                                tint = colors.primary,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = "${movie.runtime} min",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun MovieDetailHeaderPreview() {
    MoviesTheme {
        MovieDetailHeader(
            movie = MovieDetail(
                id = 1,
                title = "Dune: Part Two",
                overview = "",
                posterUrl = "",
                backdropUrl = "",
                releaseDate = "2024-02-27",
                runtime = 166,
                voteAverage = 8.3,
                genres = listOf(
                    Genre(878, "Sci-Fi"),
                    Genre(12, "Adventure")
                )
            ),
            trailerKey = "Way9Dexny3w",
            numOfReview = 1,
            onPlayTrailerClick = {},
        )
    }
}