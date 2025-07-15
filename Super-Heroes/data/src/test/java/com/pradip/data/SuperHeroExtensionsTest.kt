package com.pradip.data

import com.google.common.truth.Truth.assertThat
import com.pradip.data.remote.SuperHeroesConfig.MAX_SEARCH_QUERY_LENGTH
import com.pradip.data.remote.SuperHeroesConfig.RETRY_ATTEMPTS
import kotlinx.coroutines.test.runTest
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.JUnit4
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException



@RunWith(JUnit4::class)
class SuperHeroExtensionsTest {

    @Test
    fun `validateSearchQuery success with valid query`() {
        // Given
        val validQuery = "superman"

        // When & Then (no exception should be thrown)
        validateSearchQuery(validQuery)
    }

    @Test
    fun `validateSearchQuery failure with blank query should throw exception`() {
        // When & Then
        try {
            validateSearchQuery("")
            assertThat(false).isTrue() // Should not reach here
        } catch (exception: SuperHeroError.ValidationError) {
            assertThat(exception.field).isEqualTo("search query")
        }
    }

    @Test
    fun `validateSearchQuery failure with whitespace query should throw exception`() {
        // When & Then
        try {
            validateSearchQuery("   ")
            assertThat(false).isTrue() // Should not reach here
        } catch (exception: SuperHeroError.ValidationError) {
            assertThat(exception.field).isEqualTo("search query")
        }
    }

    @Test
    fun `validateSearchQuery failure with too long query should throw exception`() {
        // Given
        val longQuery = "a".repeat(MAX_SEARCH_QUERY_LENGTH + 1)

        // When & Then
        try {
            validateSearchQuery(longQuery)
            assertThat(false).isTrue() // Should not reach here
        } catch (exception: SuperHeroError.ValidationError) {
            assertThat(exception.field).isEqualTo("search query too long")
        }
    }

    @Test
    fun `validateId success with valid id`() {
        // Given
        val validId = 1

        // When & Then (no exception should be thrown)
        validateId(validId)
    }

    @Test
    fun `validateId failure with zero id should throw exception`() {
        // When & Then
        try {
            validateId(0)
            assertThat(false).isTrue() // Should not reach here
        } catch (exception: SuperHeroError.ValidationError) {
            assertThat(exception.field).isEqualTo("superhero ID must be positive")
        }
    }

    @Test
    fun `validateId failure with negative id should throw exception`() {
        // When & Then
        try {
            validateId(-1)
            assertThat(false).isTrue() // Should not reach here
        } catch (exception: SuperHeroError.ValidationError) {
            assertThat(exception.field).isEqualTo("superhero ID must be positive")
        }
    }

    @Test
    fun `mapException returns original SuperHeroError`() {
        // Given
        val originalError = SuperHeroError.NetworkError

        // When
        val result = mapException(originalError)

        // Then
        assertThat(result).isEqualTo(originalError)
    }

    @Test
    fun `mapException maps UnknownHostException to NetworkError`() {
        // Given
        val exception = UnknownHostException("Host not found")

        // When
        val result = mapException(exception)

        // Then
        assertThat(result).isInstanceOf(SuperHeroError.NetworkError::class.java)
    }

    @Test
    fun `mapException maps ConnectException to NetworkError`() {
        // Given
        val exception = ConnectException("Connection refused")

        // When
        val result = mapException(exception)

        // Then
        assertThat(result).isInstanceOf(SuperHeroError.NetworkError::class.java)
    }

    @Test
    fun `mapException maps SocketTimeoutException to NetworkError`() {
        // Given
        val exception = SocketTimeoutException("Connection timeout")

        // When
        val result = mapException(exception)

        // Then
        assertThat(result).isInstanceOf(SuperHeroError.NetworkError::class.java)
    }

    @Test
    fun `handleError success with fallback data`() = runTest {
        // Given
        val exception = SuperHeroError.NetworkError
        val fallbackData = listOf("cached1", "cached2")
        val fallback: suspend () -> List<String> = { fallbackData }

        // When
        val result = handleError(exception, fallback)

        // Then
        assertThat(result.isSuccess).isTrue()
        assertThat(result.getOrNull()).isEqualTo(fallbackData)
    }

    @Test
    fun `handleError failure when fallback data empty`() = runTest {
        // Given
        val exception = SuperHeroError.NetworkError
        val fallback: suspend () -> List<String> = { emptyList() }

        // When
        val result = handleError(exception, fallback)

        // Then
        assertThat(result.isFailure).isTrue()
        assertThat(result.exceptionOrNull()).isEqualTo(exception)
    }

    @Test
    fun `handleError failure when fallback throws exception`() = runTest {
        // Given
        val originalException = SuperHeroError.NetworkError
        val fallbackException = SuperHeroError.DatabaseError
        val fallback: suspend () -> List<String> = { throw fallbackException }

        // When
        val result = handleError(originalException, fallback)

        // Then
        assertThat(result.isFailure).isTrue()
        assertThat(result.exceptionOrNull()).isEqualTo(originalException) // Should return original exception
    }

    @Test
    fun `performApiCallWithRetry success on first attempt`() = runTest {
        // Given
        val expectedResult = "success"
        val apiCall: suspend () -> String = { expectedResult }

        // When
        val result = performApiCallWithRetry(apiCall)

        // Then
        assertThat(result).isEqualTo(expectedResult)
    }

    @Test
    fun `performApiCallWithRetry success on retry`() = runTest {
        // Given
        var attemptCount = 0
        val apiCall: suspend () -> String = {
            attemptCount++
            if (attemptCount == 1) {
                throw SuperHeroError.NetworkError
            } else {
                "success"
            }
        }

        // When
        val result = performApiCallWithRetry(apiCall)

        // Then
        assertThat(result).isEqualTo("success")
        assertThat(attemptCount).isEqualTo(2)
    }

    @Test
    fun `performApiCallWithRetry failure after max retries should throw exception`() = runTest {
        // Given
        var attemptCount = 0
        val apiCall: suspend () -> String = {
            attemptCount++
            throw SuperHeroError.NetworkError
        }

        // When & Then
        try {
            performApiCallWithRetry(apiCall)
            assertThat(false).isTrue() // Should not reach here
        } catch (exception: SuperHeroError.NetworkError) {
            assertThat(attemptCount).isEqualTo(RETRY_ATTEMPTS)
        }
    }
}