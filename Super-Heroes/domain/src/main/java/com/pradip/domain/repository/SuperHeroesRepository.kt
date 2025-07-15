package com.pradip.domain.repository

import com.pradip.domain.model.SuperHero

interface SuperHeroesRepository {

    suspend fun getAllSuperHeroes(forceRefresh: Boolean = false): Result<List<SuperHero>>
    suspend fun searchSuperHeroes(query: String): Result<List<SuperHero>>
    suspend fun getSuperHeroById(id: Int): Result<SuperHero>
}
