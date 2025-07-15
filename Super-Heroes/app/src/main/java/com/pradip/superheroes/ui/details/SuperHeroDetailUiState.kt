package com.pradip.superheroes.ui.details

import com.pradip.domain.model.SuperHero

data class SuperHeroDetailUiState(
    val superhero: SuperHero? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)