package com.fara.movies.data.remote.dto

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class MovieResultDto(
    @Json(name = "site") val site: String,
    @Json(name = "type") val type: String,
    @Json(name = "key") val key: String
)
