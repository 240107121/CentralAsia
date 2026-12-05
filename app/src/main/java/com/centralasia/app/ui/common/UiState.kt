package com.centralasia.app.ui.common

import retrofit2.HttpException
import java.io.IOException

/**
 * Requirement 8 – the four UI states of a network request.
 * The ViewModel exposes `StateFlow<UiState<T>>`; the screen renders one composable per state.
 */
sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
    data object Empty : UiState<Nothing>
}

/** Turns an exception into a short, user-facing Chinese message. */
fun Throwable.toUserMessage(): String = when (this) {
    is IOException -> "Network error, please check your connection and try again"
    is HttpException -> "Service temporarily unavailable (error ${code()}), please try again later"
    else -> "Failed to load data, please try again later"
}
