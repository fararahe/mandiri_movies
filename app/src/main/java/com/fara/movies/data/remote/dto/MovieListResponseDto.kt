package com.fara.movies.data.remote.dto

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class MovieListResponseDto(
    @Json(name = "page") val page: Int? = null,
    @Json(name = "results") val results: List<MovieDto>? = null,
    @Json(name = "total_pages") val totalPages: Int? = null
)
