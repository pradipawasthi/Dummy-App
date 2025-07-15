package com.pradip.data.repository

import com.pradip.data.SuperHeroError
import com.pradip.data.handleError
import com.pradip.data.local.SuperHeroesDao
import com.pradip.data.mapException
import com.pradip.data.mapper.toDomain
import com.pradip.data.performApiCallWithRetry
import com.pradip.data.remote.SuperHeroesConfig
import com.pradip.data.remote.service.ApiService
import com.pradip.data.validateId
import com.pradip.data.validateSearchQuery
import com.pradip.domain.model.SuperHero
import com.pradip.domain.repository.SuperHeroesRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SuperHeroesRepositoryImpl @Inject constructor(
    private val apiService: ApiService,
    private val superheroDao: SuperHeroesDao
) : SuperHeroesRepository {

    override suspend fun getAllSuperHeroes(forceRefresh: Boolean): Result<List<SuperHero>> {
        return try {
            when {
                forceRefresh -> fetchFromApiAndCache()
                shouldRefreshCache() -> fetchFromApiAndCache()
                else -> getCachedOrFetch()
            }
        } catch (e: Exception) {
            handleError(e) { superheroDao.getAllSuperHeroes().map { it.toDomain() } }
        }
    }


    override suspend fun searchSuperHeroes(query: String): Result<List<SuperHero>> {
        return try {
            validateSearchQuery(query)

            if (isCacheFresh()) {
                val localResults = superheroDao.searchSuperHeroes(query).map { it.toDomain() }
                Result.success(localResults)
            } else {
                searchFromApiWithFallback(query)
            }
        } catch (e: Exception) {
            handleError(e) { superheroDao.searchSuperHeroes(query).map { it.toDomain() } }
        }
    }

    override suspend fun getSuperHeroById(id: Int): Result<SuperHero> {
        return try {
            validateId(id)
            superheroDao.getSuperHeroById(id)?.let { entity ->
                return Result.success(entity.toDomain())
            }

            fetchFromApiAndCache().fold(
                onSuccess = {
                    superheroDao.getSuperHeroById(id)?.let { entity ->
                        Result.success(entity.toDomain())
                    } ?: Result.failure(SuperHeroError.NotFoundError(id))
                },
                onFailure = { Result.failure(SuperHeroError.NotFoundError(id)) }
            )
        } catch (e: Exception) {
            Result.failure(mapException(e))
        }
    }


    private suspend fun fetchFromApiAndCache(): Result<List<SuperHero>> =
        performApiCallWithRetry {
            val response = apiService.getAllSuperHeroes()
            if (response.isSuccessful) {
                val heroEntities = response.body() ?: emptyList()
                // Add timestamp and cache directly
                val heroesWithTimestamp = heroEntities.map {
                    it.copy(lastUpdated = System.currentTimeMillis())
                }
                superheroDao.deleteAllSuperHeroes()
                superheroDao.insertSuperHeroes(heroesWithTimestamp)

                val heroes = heroEntities.map { it.toDomain() }
                Result.success(heroes)
            } else {
                Result.failure(SuperHeroError.ApiError(response.code(), response.message()))
            }
        }

    private suspend fun getCachedOrFetch(): Result<List<SuperHero>> {
        val cached = superheroDao.getAllSuperHeroes().map { it.toDomain() }
        return if (cached.isNotEmpty()) {
            Result.success(cached)
        } else {
            fetchFromApiAndCache()
        }
    }

    private suspend fun searchFromApiWithFallback(query: String): Result<List<SuperHero>> =
        performApiCallWithRetry {
            val response = apiService.searchSuperHeroes(query)
            if (response.isSuccessful) {
                val heroEntities = response.body() ?: emptyList()
                Result.success(heroEntities.map { it.toDomain() })
            } else {
                val localResults = superheroDao.searchSuperHeroes(query).map { it.toDomain() }
                Result.success(localResults)
            }
        }

    private suspend fun shouldRefreshCache(): Boolean {
        val count = superheroDao.getSuperHeroCount()
        if (count == 0) return true

        val cutoff = System.currentTimeMillis() - SuperHeroesConfig.CACHE_EXPIRY_MS
        return superheroDao.getStaleEntries(cutoff).isNotEmpty()
    }

    private suspend fun isCacheFresh(): Boolean = !shouldRefreshCache()


}