package com.ssafy.ssafyfinalproject.util

sealed class ApiResult<out T> {
    data class Success<T>(val data: T, val code: Int? = null) : ApiResult<T>()
    data class Error(
        val code: Int? = null,
        val message: String? = null,
        val throwable: Throwable? = null
    ) : ApiResult<Nothing>()
}

inline fun <T> ApiResult<T>.onSuccess(block: (T, Int?) -> Unit): ApiResult<T> {
    if (this is ApiResult.Success) {
        block(data, code)
    }
    return this
}

inline fun <T> ApiResult<T>.onError(block: (ApiResult.Error) -> Unit): ApiResult<T> {
    if (this is ApiResult.Error) {
        block(this)
    }
    return this
}
