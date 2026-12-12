package com.fara.movies.common.util

sealed interface ResultState<out T> {
    data class Success<out T>(val data: T) : ResultState<T>
    data class Error(
        val message: String,
        val throwable: Throwable? = null
    ) : ResultState<Nothing>
    data object Loading: ResultState<Nothing>
}

inline fun <T, R> ResultState<T>.map(transform: (T) -> R): ResultState<R> {
    return when (this) {
        is ResultState.Success -> ResultState.Success(transform(data))
        is ResultState.Error -> ResultState.Error(message, throwable)
        is ResultState.Loading -> ResultState.Loading
    }
}