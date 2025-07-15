package com.pradip.domain.usecase

import com.pradip.domain.commons.UseCase
import com.pradip.domain.model.SuperHero
import com.pradip.domain.repository.SuperHeroesRepository
import javax.inject.Inject

class GetSuperHeroByIdUseCase @Inject constructor(
    private val repository: SuperHeroesRepository
) : UseCase<Int, Result<SuperHero>> {

    override suspend fun invoke(params: Int): Result<SuperHero> {
        return repository.getSuperHeroById(params)
    }
}