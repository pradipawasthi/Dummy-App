package com.pradip.domain.usecase

import com.google.common.truth.Truth.assertThat
import com.pradip.domain.data.NetworkErrorTest
import com.pradip.domain.data.SuperHeroListTestDomain
import com.pradip.domain.model.SuperHero
import com.pradip.domain.repository.SuperHeroesRepository
import io.mockk.*
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.JUnit4

@RunWith(JUnit4::class)
class GetSuperHeroesUseCaseTest {

    private val repository = mockk<SuperHeroesRepository>()
    private lateinit var useCase: GetSuperHeroesUseCase

    @Before
    fun setup() {
        MockKAnnotations.init(this)
        useCase = GetSuperHeroesUseCase(repository)
    }

    @After
    fun tearDown() {
        clearAllMocks()
    }

    @Test
    fun `invoke with forceRefresh false success`() = runTest {
        // Given
        val params = GetSuperHeroesUseCase.Params(forceRefresh = false)
        val expected = Result.success(SuperHeroListTestDomain)
        coEvery { repository.getAllSuperHeroes(false) } returns expected

        // When
        val actual = useCase.invoke(params)

        // Then
        assertThat(actual).isEqualTo(expected)
        assertThat(actual.isSuccess).isTrue()
        assertThat(actual.getOrNull()).isEqualTo(SuperHeroListTestDomain)
        
        coVerify(exactly = 1) { repository.getAllSuperHeroes(false) }
    }

    @Test
    fun `invoke with forceRefresh true success`() = runTest {
        // Given
        val params = GetSuperHeroesUseCase.Params(forceRefresh = true)
        val expected = Result.success(SuperHeroListTestDomain)
        coEvery { repository.getAllSuperHeroes(true) } returns expected

        // When
        val actual = useCase.invoke(params)

        // Then
        assertThat(actual).isEqualTo(expected)
        assertThat(actual.isSuccess).isTrue()
        assertThat(actual.getOrNull()).isEqualTo(SuperHeroListTestDomain)
        
        coVerify(exactly = 1) { repository.getAllSuperHeroes(true) }
    }

    @Test
    fun `invoke with default params should use forceRefresh false`() = runTest {
        // Given
        val params = GetSuperHeroesUseCase.Params() // Default forceRefresh = false
        val expected = Result.success(SuperHeroListTestDomain)
        coEvery { repository.getAllSuperHeroes(false) } returns expected

        // When
        val actual = useCase.invoke(params)

        // Then
        assertThat(actual.isSuccess).isTrue()
        coVerify(exactly = 1) { repository.getAllSuperHeroes(false) }
    }

    @Test
    fun `invoke failure should return repository failure`() = runTest {
        // Given
        val params = GetSuperHeroesUseCase.Params(forceRefresh = false)
        val expected = Result.failure<List<SuperHero>>(NetworkErrorTest)
        coEvery { repository.getAllSuperHeroes(false) } returns expected

        // When
        val actual = useCase.invoke(params)

        // Then
        assertThat(actual).isEqualTo(expected)
        assertThat(actual.isFailure).isTrue()
        assertThat(actual.exceptionOrNull()).isEqualTo(NetworkErrorTest)
        
        coVerify(exactly = 1) { repository.getAllSuperHeroes(false) }
    }

    @Test
    fun `invoke should pass forceRefresh parameter correctly`() = runTest {
        // Given - Test both true and false cases
        coEvery { repository.getAllSuperHeroes(true) } returns Result.success(SuperHeroListTestDomain)
        coEvery { repository.getAllSuperHeroes(false) } returns Result.success(SuperHeroListTestDomain)

        // When - Test both parameter values
        useCase.invoke(GetSuperHeroesUseCase.Params(forceRefresh = true))
        useCase.invoke(GetSuperHeroesUseCase.Params(forceRefresh = false))

        // Then - Verify each was called exactly once
        coVerify(exactly = 1) { repository.getAllSuperHeroes(true) }
        coVerify(exactly = 1) { repository.getAllSuperHeroes(false) }
    }

    @Test
    fun `invoke should not modify repository result`() = runTest {
        // Given
        val params = GetSuperHeroesUseCase.Params(forceRefresh = false)
        val originalResult = Result.success(SuperHeroListTestDomain)
        coEvery { repository.getAllSuperHeroes(false) } returns originalResult

        // When
        val result = useCase.invoke(params)

        // Then
        assertThat(result).isEqualTo(originalResult)
        assertThat(result === originalResult).isTrue() // Same reference
    }

    @Test
    fun `Params data class should have correct default values`() {
        // When
        val defaultParams = GetSuperHeroesUseCase.Params()
        val explicitParams = GetSuperHeroesUseCase.Params(forceRefresh = false)

        // Then
        assertThat(defaultParams.forceRefresh).isFalse()
        assertThat(defaultParams).isEqualTo(explicitParams)
    }

    @Test
    fun `Params data class should support copy`() {
        // Given
        val originalParams = GetSuperHeroesUseCase.Params(forceRefresh = false)

        // When
        val copiedParams = originalParams.copy(forceRefresh = true)

        // Then
        assertThat(originalParams.forceRefresh).isFalse()
        assertThat(copiedParams.forceRefresh).isTrue()
        assertThat(originalParams).isNotEqualTo(copiedParams)
    }
}