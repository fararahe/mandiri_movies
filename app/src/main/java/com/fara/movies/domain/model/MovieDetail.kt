package com.fara.movies.domain.model

data class MovieDetail(
    val id: Int,
    val title: String,
    val overview: String,
    val posterUrl: String,
    val backdropUrl: String,
    val releaseDate: String,
    val runtime: Int,
    val voteAverage: Double,
    val genres: List<Genre>
)