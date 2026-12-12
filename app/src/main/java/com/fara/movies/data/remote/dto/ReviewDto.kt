package com.fara.movies.data.remote.dto

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class ReviewDto(
    @Json(name = "id") val id: String,
    @Json(name = "author") val author: String? = null,
    @Json(name = "content") val content: String? = null,
    @Json(name = "created_at") val createdAt: String? = null,
    @Json(name = "author_details") val authorDetails: AuthorDetailsDto? = null
)
