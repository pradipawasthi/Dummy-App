package com.pradip.domain.usecase

import com.google.common.truth.Truth.assertThat
import com.pradip.domain.data.NotFoundErrorTest
import com.pradip.domain.data.SuperHeroTestDomain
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
class GetSuperHeroByIdUseCaseTest {

    private val repository = mockk<SuperHeroesRepository>()
    private lateinit var useCase: GetSuperHeroByIdUseCase

    @Before
    fun setup() {
        MockKAnnotations.init(this)
        useCase = GetSuperHeroByIdUseCase(repository)
    }

    @After
    fun tearDown() {
        clearAllMocks()
    }

    @Test
    fun `invoke with valid id success`() = runTest {
        // Given
        val id = 1
        val expected = Result.success(SuperHeroTestDomain)
        coEvery { repository.getSuperHeroById(id) } returns expected

        // When
        val actual = useCase.invoke(id)

        // Then
        assertThat(actual).isEqualTo(expected)
        assertThat(actual.isSuccess).isTrue()
        assertThat(actual.getOrNull()).isEqualTo(SuperHeroTestDomain)
        
        coVerify(exactly = 1) { repository.getSuperHeroById(id) }
    }

    @Test
    fun `invoke with valid id failure`() = runTest {
        // Given
        val id = 999
        val expected = Result.failure<SuperHero>(NotFoundErrorTest)
        coEvery { repository.getSuperHeroById(id) } returns expected

        // When
        val actual = useCase.invoke(id)

        // Then
        assertThat(actual).isEqualTo(expected)
        assertThat(actual.isFailure).isTrue()
        assertThat(actual.exceptionOrNull()).isEqualTo(NotFoundErrorTest)
        
        coVerify(exactly = 1) { repository.getSuperHeroById(id) }
    }

    @Test
    fun `invoke should pass parameters correctly to repository`() = runTest {
        // Given
        val id = 42
        val expected = Result.success(SuperHeroTestDomain)
        coEvery { repository.getSuperHeroById(id) } returns expected

        // When
        useCase.invoke(id)

        // Then
        coVerify(exactly = 1) { repository.getSuperHeroById(id) }
    }

    @Test
    fun `invoke with different ids should call repository with correct parameters`() = runTest {
        // Given
        val ids = listOf(1, 2, 3, 999)
        ids.forEach { id ->
            coEvery { repository.getSuperHeroById(id) } returns Result.success(SuperHeroTestDomain.copy(id = id))
        }

        // When
        ids.forEach { id ->
            useCase.invoke(id)
        }

        // Then
        ids.forEach { id ->
            coVerify(exactly = 1) { repository.getSuperHeroById(id) }
        }
    }

    @Test
    fun `invoke should not modify repository result`() = runTest {
        // Given
        val id = 1
        val originalResult = Result.success(SuperHeroTestDomain)
        coEvery { repository.getSuperHeroById(id) } returns originalResult

        // When
        val result = useCase.invoke(id)

        // Then
        assertThat(result).isEqualTo(originalResult)
    }
}