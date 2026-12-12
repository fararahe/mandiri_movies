package com.fara.movies.data.mapper

import com.fara.movies.BuildConfig
import com.fara.movies.data.remote.dto.GenreDto
import com.fara.movies.data.remote.dto.MovieDetailDto
import com.fara.movies.data.remote.dto.MovieDto
import com.fara.movies.data.remote.dto.ReviewDto
import com.fara.movies.domain.model.Genre
import com.fara.movies.domain.model.Movie
import com.fara.movies.domain.model.MovieDetail
import com.fara.movies.domain.model.Review

fun GenreDto.toDomain(): Genre = Genre(
    id = id,
    name = name
)

fun MovieDto.toDomain(): Movie = Movie(
    id = id,
    title = title,
    posterUrl = posterPath?.let { "${BuildConfig.BASE_URL}$it" }.orEmpty(),
    releaseDate = releaseDate.orEmpty(),
    voteAverage = voteAverage ?: 0.0
)

fun MovieDetailDto.toDomain(): MovieDetail = MovieDetail(
    id = id,
    title = title,
    overview = overview.orEmpty(),
    backdropUrl = backdropPath?.let { "${BuildConfig.BASE_URL}$it" }.orEmpty(),
    posterUrl = posterPath?.let { "${BuildConfig.BASE_URL}$it" }.orEmpty(),
    releaseDate = releaseDate.orEmpty(),
    runtime = runtime ?: 0,
    voteAverage = voteAverage ?: 0.0,
    genres = genres?.map { it.toDomain() }.orEmpty(),
)

fun ReviewDto.toDomain(): Review = Review(
    id = id,
    author = author.orEmpty(),
    content = content.orEmpty(),
    createdAt = createdAt.orEmpty(),
    rating = authorDetails?.rating
)