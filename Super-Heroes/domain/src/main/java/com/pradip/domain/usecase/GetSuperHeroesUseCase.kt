package com.pradip.domain.usecase

import com.pradip.domain.commons.UseCase
import com.pradip.domain.model.SuperHero
import com.pradip.domain.repository.SuperHeroesRepository
import javax.inject.Inject

class GetSuperHeroesUseCase @Inject constructor(
    private val repository: SuperHeroesRepository
) : UseCase<GetSuperHeroesUseCase.Params, Result<List<SuperHero>>> {

    data class Params(val forceRefresh: Boolean = false)

    override suspend fun invoke(params: Params): Result<List<SuperHero>> {
        return repository.getAllSuperHeroes(params.forceRefresh)
    }
}