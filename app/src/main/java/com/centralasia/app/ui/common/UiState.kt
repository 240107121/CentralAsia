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
    is IOException -> "网络连接失败，请检查网络后重试"
    is HttpException -> "服务暂时不可用（错误码 ${code()}），请稍后重试"
    else -> "数据加载失败，请稍后重试"
}
