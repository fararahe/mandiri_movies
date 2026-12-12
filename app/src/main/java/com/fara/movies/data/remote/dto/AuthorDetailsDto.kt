package com.fara.movies.data.remote.dto

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class AuthorDetailsDto(
    @Json(name = "rating") val rating: Double? = null
)
