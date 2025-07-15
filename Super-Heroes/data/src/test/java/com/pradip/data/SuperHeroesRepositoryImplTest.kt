package com.pradip.data

import com.google.common.truth.Truth.assertThat
import com.pradip.data.local.SuperHeroesDao
import com.pradip.data.remote.Config.MAX_SEARCH_QUERY_LENGTH
import com.pradip.data.remote.service.ApiService
import com.pradip.data.repository.SuperHeroesRepositoryImpl
import io.mockk.*
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.JUnit4
import retrofit2.Response



@RunWith(JUnit4::class)
class SuperHeroesRepositoryImplTest {

    private val apiService = mockk<ApiService>()
    private val superheroDao = mockk<SuperHeroesDao>()

    private lateinit var repository: SuperHeroesRepositoryImpl

    @Before
    fun setup() {
        MockKAnnotations.init(this)
        repository = SuperHeroesRepositoryImpl(apiService, superheroDao)
    }

    @After
    fun tearDown() {
        clearAllMocks()
    }

    // getAllSuperheroes Tests
    @Test
    fun `getAllSuperheroes with forceRefresh success`() = runTest {
        // Given
        val expected = SuperheroListTestDomain
        coEvery { apiService.getAllSuperHeroes() } returns Response.success(SuperheroListTestEntities)
        coEvery { superheroDao.deleteAllSuperHeroes() } just Runs
        coEvery { superheroDao.insertSuperHeroes(any()) } just Runs

        // When
        val actual = repository.getAllSuperHeroes(forceRefresh = true)

        // Then
        assertThat(actual.isSuccess).isTrue()
        assertThat(actual.getOrNull()).isEqualTo(expected)
    }

    @Test
    fun `getAllSuperheroes with forceRefresh failure should throw exception`() = runTest {
        // Given
        coEvery { apiService.getAllSuperHeroes() } throws RuntimeException("API Error")
        coEvery { superheroDao.getAllSuperHeroes() } returns emptyList()

        // When
        val result = repository.getAllSuperHeroes(forceRefresh = true)

        // Then
        assertThat(result.isFailure).isTrue()
    }

    @Test
    fun `getAllSuperheroes from cache when fresh`() = runTest {
        // Given
        val expected = SuperheroListTestDomain
        coEvery { superheroDao.getSuperHeroCount() } returns 3
        coEvery { superheroDao.getStaleEntries(any()) } returns emptyList() // Fresh cache
        coEvery { superheroDao.getAllSuperHeroes() } returns SuperheroListTestEntities // Return fresh entities

        // When
        val actual = repository.getAllSuperHeroes(forceRefresh = false)

        // Then
        assertThat(actual.isSuccess).isTrue()
        assertThat(actual.getOrNull()).isEqualTo(expected)

        // Verify cache was used, not API
        coVerify(exactly = 0) { apiService.getAllSuperHeroes() }
        coVerify { superheroDao.getSuperHeroCount() }
        coVerify { superheroDao.getStaleEntries(any()) }
        coVerify { superheroDao.getAllSuperHeroes() }
    }

    @Test
    fun `getAllSuperheroes fallback to cache when API fails`() = runTest {
        // Given
        val expected = SuperheroListTestDomain

        // Mock that cache has some data (not empty)
        coEvery { superheroDao.getSuperHeroCount() } returns 3

        // Mock that cache is stale (triggers API call)
        coEvery { superheroDao.getStaleEntries(any()) } returns StaleSuperheroTestEntities

        // Mock API failure
        coEvery { apiService.getAllSuperHeroes() } throws RuntimeException("API Error")

        // Mock successful fallback to cached data
        coEvery { superheroDao.getAllSuperHeroes() } returns SuperheroListTestEntities

        // When
        val actual = repository.getAllSuperHeroes(forceRefresh = false)

        // Then
        assertThat(actual.isSuccess).isTrue()
        assertThat(actual.getOrNull()).isEqualTo(expected)

        // Verify API was attempted but failed, then fallback to cache
        coVerify { apiService.getAllSuperHeroes() }
        coVerify { superheroDao.getAllSuperHeroes() }
    }

    @Test
    fun `getAllSuperheroes fetch from API when cache stale`() = runTest {
        // Given
        val expected = SuperheroListTestDomain
        coEvery { superheroDao.getSuperHeroCount() } returns 3
        coEvery { superheroDao.getStaleEntries(any()) } returns StaleSuperheroTestEntities
        coEvery { apiService.getAllSuperHeroes() } returns Response.success(SuperheroListTestEntities)
        coEvery { superheroDao.deleteAllSuperHeroes() } just Runs
        coEvery { superheroDao.insertSuperHeroes(any()) } just Runs

        // When
        val actual = repository.getAllSuperHeroes(forceRefresh = false)

        // Then
        assertThat(actual.isSuccess).isTrue()
        assertThat(actual.getOrNull()).isEqualTo(expected)
    }

    @Test
    fun `getAllSuperheroes failure when API fails and no cache should return failure`() = runTest {
        // Given
        coEvery { superheroDao.getSuperHeroCount() } returns 0
        coEvery { superheroDao.getAllSuperHeroes() } returns emptyList()
        coEvery { apiService.getAllSuperHeroes() } throws RuntimeException("API Error")

        // When
        val result = repository.getAllSuperHeroes(forceRefresh = false)

        // Then
        assertThat(result.isFailure).isTrue()
    }

    // searchSuperheroes Tests
    @Test
    fun `searchSuperheroes from cache when fresh success`() = runTest {
        // Given
        val query = "super"
        val expected = listOf(SuperheroTestDomain)
        coEvery { superheroDao.getSuperHeroCount() } returns 3
        coEvery { superheroDao.getStaleEntries(any()) } returns emptyList()
        coEvery { superheroDao.searchSuperHeroes(query) } returns listOf(SuperheroTestEntity)

        // When
        val actual = repository.searchSuperHeroes(query)

        // Then
        assertThat(actual.isSuccess).isTrue()
        assertThat(actual.getOrNull()).isEqualTo(expected)
    }

    @Test
    fun `searchSuperheroes failure with blank query should return failure`() = runTest {
        // When
        val result = repository.searchSuperHeroes("")

        // Then
        assertThat(result.isFailure).isTrue()
    }

    @Test
    fun `searchSuperheroes failure with too long query should return failure`() = runTest {
        // Given
        val longQuery = "a".repeat(MAX_SEARCH_QUERY_LENGTH + 1)

        // When
        val result = repository.searchSuperHeroes(longQuery)

        // Then
        assertThat(result.isFailure).isTrue()
    }

    // getSuperheroById Tests
    @Test
    fun `getSuperheroById from cache success`() = runTest {
        // Given
        val id = 1
        val expected = SuperheroTestDomain
        coEvery { superheroDao.getSuperHeroById(id) } returns SuperheroTestEntity

        // When
        val actual = repository.getSuperHeroById(id)

        // Then
        assertThat(actual.isSuccess).isTrue()
        assertThat(actual.getOrNull()).isEqualTo(expected)
    }

    @Test
    fun `getSuperheroById failure with invalid id should return failure`() = runTest {
        // When
        val result = repository.getSuperHeroById(-1)

        // Then
        assertThat(result.isFailure).isTrue()
    }

    @Test
    fun `getSuperheroById failure with zero id should return failure`() = runTest {
        // When
        val result = repository.getSuperHeroById(0)

        // Then
        assertThat(result.isFailure).isTrue()
    }
}