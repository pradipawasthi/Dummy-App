package com.pradip.superheroes.ui.home

import com.pradip.domain.model.SuperHero

data class SuperHeroListUiState(
    val superheroes: List<SuperHero> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)