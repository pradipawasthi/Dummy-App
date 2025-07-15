package com.pradip.domain.usecase

import com.google.common.truth.Truth.assertThat
import com.pradip.domain.data.BatmanTestDomain
import com.pradip.domain.data.NetworkErrorTest
import com.pradip.domain.data.SpiderManTestDomain
import com.pradip.domain.data.SuperHeroTestDomain
import com.pradip.domain.data.ValidationErrorTest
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
class SearchSuperHeroesUseCaseTest {

    private val repository = mockk<SuperHeroesRepository>()
    private lateinit var useCase: SearchSuperHeroesUseCase

    @Before
    fun setup() {
        MockKAnnotations.init(this)
        useCase = SearchSuperHeroesUseCase(repository)
    }

    @After
    fun tearDown() {
        clearAllMocks()
    }

    @Test
    fun `invoke with valid query success`() = runTest {
        // Given
        val query = "superman"
        val expected = Result.success(listOf(SuperHeroTestDomain))
        coEvery { repository.searchSuperHeroes(query) } returns expected

        // When
        val actual = useCase.invoke(query)

        // Then
        assertThat(actual).isEqualTo(expected)
        assertThat(actual.isSuccess).isTrue()
        assertThat(actual.getOrNull()).isEqualTo(listOf(SuperHeroTestDomain))
        
        coVerify(exactly = 1) { repository.searchSuperHeroes(query) }
    }

    @Test
    fun `invoke with valid query returning multiple results success`() = runTest {
        // Given
        val query = "man"
        val expected = Result.success(listOf(SuperHeroTestDomain, BatmanTestDomain, SpiderManTestDomain))
        coEvery { repository.searchSuperHeroes(query) } returns expected

        // When
        val actual = useCase.invoke(query)

        // Then
        assertThat(actual).isEqualTo(expected)
        assertThat(actual.isSuccess).isTrue()
        assertThat(actual.getOrNull()).hasSize(3)
        
        coVerify(exactly = 1) { repository.searchSuperHeroes(query) }
    }

    @Test
    fun `invoke with query returning empty results success`() = runTest {
        // Given
        val query = "nonexistent"
        val expected = Result.success(emptyList<SuperHero>())
        coEvery { repository.searchSuperHeroes(query) } returns expected

        // When
        val actual = useCase.invoke(query)

        // Then
        assertThat(actual).isEqualTo(expected)
        assertThat(actual.isSuccess).isTrue()
        assertThat(actual.getOrNull()).isEmpty()
        
        coVerify(exactly = 1) { repository.searchSuperHeroes(query) }
    }

    @Test
    fun `invoke with invalid query failure`() = runTest {
        // Given
        val query = ""
        val expected = Result.failure<List<SuperHero>>(ValidationErrorTest)
        coEvery { repository.searchSuperHeroes(query) } returns expected

        // When
        val actual = useCase.invoke(query)

        // Then
        assertThat(actual).isEqualTo(expected)
        assertThat(actual.isFailure).isTrue()
        assertThat(actual.exceptionOrNull()).isEqualTo(ValidationErrorTest)
        
        coVerify(exactly = 1) { repository.searchSuperHeroes(query) }
    }

    @Test
    fun `invoke with network error failure`() = runTest {
        // Given
        val query = "batman"
        val expected = Result.failure<List<SuperHero>>(NetworkErrorTest)
        coEvery { repository.searchSuperHeroes(query) } returns expected

        // When
        val actual = useCase.invoke(query)

        // Then
        assertThat(actual).isEqualTo(expected)
        assertThat(actual.isFailure).isTrue()
        assertThat(actual.exceptionOrNull()).isEqualTo(NetworkErrorTest)
        
        coVerify(exactly = 1) { repository.searchSuperHeroes(query) }
    }

    @Test
    fun `invoke should pass query parameter correctly to repository`() = runTest {
        // Given
        val queries = listOf("superman", "batman", "spider", "hero", "villain")
        queries.forEach { query ->
            coEvery { repository.searchSuperHeroes(query) } returns Result.success(emptyList())
        }

        // When
        queries.forEach { query ->
            useCase.invoke(query)
        }

        // Then
        queries.forEach { query ->
            coVerify(exactly = 1) { repository.searchSuperHeroes(query) }
        }
    }

    @Test
    fun `invoke should handle special characters in query`() = runTest {
        // Given
        val specialQueries = listOf("spider-man", "x-men", "dr. doom", "mr. fantastic")
        specialQueries.forEach { query ->
            coEvery { repository.searchSuperHeroes(query) } returns Result.success(emptyList())
        }

        // When
        specialQueries.forEach { query ->
            useCase.invoke(query)
        }

        // Then
        specialQueries.forEach { query ->
            coVerify(exactly = 1) { repository.searchSuperHeroes(query) }
        }
    }

    @Test
    fun `invoke should handle case sensitivity correctly`() = runTest {
        // Given
        val caseVariations = listOf("SUPERMAN", "superman", "Superman", "sUpErMaN")
        caseVariations.forEach { query ->
            coEvery { repository.searchSuperHeroes(query) } returns Result.success(listOf(SuperHeroTestDomain))
        }

        // When
        caseVariations.forEach { query ->
            useCase.invoke(query)
        }

        // Then
        caseVariations.forEach { query ->
            coVerify(exactly = 1) { repository.searchSuperHeroes(query) }
        }
    }

    @Test
    fun `invoke should not modify repository result`() = runTest {
        // Given
        val query = "superman"
        val originalResult = Result.success(listOf(SuperHeroTestDomain))
        coEvery { repository.searchSuperHeroes(query) } returns originalResult

        // When
        val result = useCase.invoke(query)

        // Then
        assertThat(result).isEqualTo(originalResult)
        assertThat(result === originalResult).isTrue() // Same reference
    }
}