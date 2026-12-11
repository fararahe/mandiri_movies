package com.fara.movies.core.network

import com.fara.movies.BuildConfig
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject

class AuthInterceptor @Inject constructor() : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()
        val urlWithApiKey = originalRequest.url.newBuilder()
            .addQueryParameter("api_key", BuildConfig.TMDB_API_KEY)
            .build()

        val request = originalRequest.newBuilder()
            .url(urlWithApiKey)
            .header("Accept", "application/json")
            .build()

        return chain.proceed(request)
    }
}