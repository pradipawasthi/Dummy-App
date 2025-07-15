package com.pradip.domain.usecase

import com.pradip.domain.commons.UseCase
import com.pradip.domain.model.SuperHero
import com.pradip.domain.repository.SuperHeroesRepository
import javax.inject.Inject

class SearchSuperHeroesUseCase @Inject constructor(
    private val repository: SuperHeroesRepository
) : UseCase<String, Result<List<SuperHero>>> {

    override suspend fun invoke(params: String): Result<List<SuperHero>> {
        return repository.searchSuperHeroes(params)
    }
}