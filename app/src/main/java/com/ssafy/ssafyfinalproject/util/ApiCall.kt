package com.ssafy.ssafyfinalproject.util

import java.io.IOException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.withTimeout
import retrofit2.HttpException
import retrofit2.Response

@PublishedApi
internal const val DEFAULT_RETRY_DELAY_MS = 300L

object ApiCall {
    suspend fun <T> safeCall(
        retryCount: Int = 0,
        retryDelayMs: Long = DEFAULT_RETRY_DELAY_MS,
        timeoutMs: Long? = null,
        call: suspend () -> T
    ): ApiResult<T> {
        return try {
            val result = executeWithRetry(retryCount, retryDelayMs) {
                if (timeoutMs != null) {
                    withTimeout(timeoutMs) { call() }
                } else {
                    call()
                }
            }
            ApiResult.Success(result)
        } catch (e: Throwable) {
            mapError(e)
        }
    }

    suspend inline fun <reified T> safeResponseCall(
        retryCount: Int = 0,
        retryDelayMs: Long = DEFAULT_RETRY_DELAY_MS,
        timeoutMs: Long? = null,
        crossinline call: suspend () -> Response<T>
    ): ApiResult<T> {
        return try {
            val response = executeWithRetry(retryCount, retryDelayMs) {
                if (timeoutMs != null) {
                    withTimeout(timeoutMs) { call() }
                } else {
                    call()
                }
            }
            if (response.isSuccessful) {
                val body = response.body()
                if (body != null) {
                    ApiResult.Success(body, response.code())
                } else if (T::class == Unit::class || T::class == Void::class) {
                    @Suppress("UNCHECKED_CAST")
                    ApiResult.Success(Unit as T, response.code())
                } else {
                    ApiResult.Error(code = response.code(), message = "Empty response body")
                }
            } else {
                ApiResult.Error(
                    code = response.code(),
                    message = response.errorBody()?.string()
                )
            }
        } catch (e: Throwable) {
            mapError(e)
        }
    }

    @PublishedApi
    internal fun mapError(e: Throwable): ApiResult.Error {
        return when (e) {
            is HttpException -> ApiResult.Error(code = e.code(), message = e.message(), throwable = e)
            is IOException -> ApiResult.Error(
                code = HttpStatus.NETWORK_ERROR,
                message = e.message,
                throwable = e
            )
            is TimeoutCancellationException -> ApiResult.Error(
                code = HttpStatus.NETWORK_ERROR,
                message = "timeout",
                throwable = e
            )
            else -> ApiResult.Error(message = e.message, throwable = e)
        }
    }

    @PublishedApi
    internal suspend fun <T> executeWithRetry(
        retryCount: Int,
        retryDelayMs: Long,
        block: suspend () -> T
    ): T {
        var attempt = 0
        while (true) {
            try {
                return block()
            } catch (e: Throwable) {
                if (!shouldRetry(e) || attempt >= retryCount) {
                    throw e
                }
                attempt += 1
                delay(retryDelayMs)
            }
        }
    }

    @PublishedApi
    internal fun shouldRetry(e: Throwable): Boolean {
        return e is IOException || e is TimeoutCancellationException
    }
}
