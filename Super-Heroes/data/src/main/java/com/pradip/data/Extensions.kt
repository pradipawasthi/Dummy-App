package com.pradip.data

import com.pradip.data.remote.SuperHeroesConfig
import kotlinx.coroutines.delay


sealed class SuperHeroError(message: String, cause: Throwable? = null) : Exception(message, cause) {
    object NetworkError : SuperHeroError("Network connection failed")
    data class ApiError(val code: Int, val errorMessage: String) : SuperHeroError("API Error $code: $errorMessage")
    object DatabaseError : SuperHeroError("Database operation failed")
    data class ValidationError(val field: String) : SuperHeroError("Invalid $field")
    data class NotFoundError(val id: Int) : SuperHeroError("Superhero with ID $id not found")
    data class UnknownError(val originalError: Throwable) : SuperHeroError("Unknown error occurred", originalError)
}

suspend fun <T> handleError(
    exception: Exception,
    fallback: suspend () -> List<T>
): Result<List<T>> {
    return try {
        val cached = fallback()
        if (cached.isNotEmpty()) {
            Result.success(cached)
        } else {
            Result.failure(mapException(exception))
        }
    } catch (e: Exception) {
        Result.failure(mapException(exception))
    }
}
 fun mapException(exception: Exception): SuperHeroError = when (exception) {
    is SuperHeroError -> exception
    is java.net.UnknownHostException, is java.net.ConnectException -> SuperHeroError.NetworkError
    is java.net.SocketTimeoutException -> SuperHeroError.NetworkError
    is retrofit2.HttpException -> SuperHeroError.ApiError(exception.code(), exception.message())
    else -> SuperHeroError.UnknownError(exception)
}

fun validateSearchQuery(query: String) {
    if (query.isBlank()) throw SuperHeroError.ValidationError("search query")
    if (query.length > SuperHeroesConfig.MAX_SEARCH_QUERY_LENGTH) {
        throw SuperHeroError.ValidationError("search query too long")
    }
}

fun validateId(id: Int) {
    if (id <= 0) throw SuperHeroError.ValidationError("superhero ID must be positive")
}

 suspend fun <T> performApiCallWithRetry(apiCall: suspend () -> T): T {
    repeat(SuperHeroesConfig.RETRY_ATTEMPTS) { attempt ->
        try {
            return apiCall()
        } catch (e: Exception) {
            if (attempt == SuperHeroesConfig.RETRY_ATTEMPTS - 1) throw e
            delay(SuperHeroesConfig.RETRY_DELAY_MS * (attempt + 1))
        }
    }
    throw IllegalStateException("Should not reach here")
}
