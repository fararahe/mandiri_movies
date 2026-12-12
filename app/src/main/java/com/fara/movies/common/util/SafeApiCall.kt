package com.fara.movies.common.util

import kotlinx.coroutines.CancellationException
import retrofit2.HttpException
import java.io.IOException

suspend inline fun <T> safeApiCall(
    crossinline call: suspend () -> T
): ResultState<T> {
    return try {
        ResultState.Success(call())
    } catch (e: CancellationException) {
        throw e
    } catch (e: HttpException) {
        ResultState.Error("Server error (${e.code()}): ${e.message()}")
    } catch (e: IOException) {
        ResultState.Error("No internet connection. Please check your network.")
    } catch (e: Exception) {
        ResultState.Error(e.localizedMessage ?: "An unexpected error occurred")
    }
}