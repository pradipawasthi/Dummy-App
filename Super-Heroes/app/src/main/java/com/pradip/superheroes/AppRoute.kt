package com.pradip.superheroes

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable


@Serializable
sealed interface AppRoute : NavKey {
    @Serializable
    object Home : AppRoute

    @Serializable
    data class HeroesDetail(val superHeroId: Int) : AppRoute
}
