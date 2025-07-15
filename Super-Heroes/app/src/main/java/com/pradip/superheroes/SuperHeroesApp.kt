package com.pradip.superheroes

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entry
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSavedStateNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import androidx.navigation3.ui.rememberSceneSetupNavEntryDecorator
import com.pradip.superheroes.ui.details.SuperHeroDetailScreen
import com.pradip.superheroes.ui.home.screen.SuperHeroListScreen


@Composable
fun SuperHeroesApp() {

    val backStack = rememberNavBackStack(AppRoute.Home)
    val navTo: (AppRoute) -> Unit = { backStack.add(it) }
    val goBack: () -> Unit = { if (backStack.size > 1) backStack.removeLastOrNull() }

    NavDisplay(
        backStack = backStack,
        onBack = { steps -> repeat(steps) { goBack() } },
        entryDecorators = listOf(
            rememberSavedStateNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator(),
            rememberSceneSetupNavEntryDecorator()
        ),
        transitionSpec = {
            slideInHorizontally(animationSpec = tween(300)) + fadeIn() togetherWith
                    slideOutHorizontally(
                        targetOffsetX = { -it },
                        animationSpec = tween(300)
                    ) + fadeOut()
        },
        popTransitionSpec = {
            slideInHorizontally(animationSpec = tween(300)) + fadeIn() togetherWith
                    slideOutHorizontally(animationSpec = tween(300)) + fadeOut()
        },
        entryProvider = entryProvider {
            entry<AppRoute.Home> {
                SuperHeroListScreen(onNavigateToDetails = { heroId ->
                    navTo(AppRoute.HeroesDetail(heroId))
                })
            }
            entry<AppRoute.HeroesDetail> { route ->
                SuperHeroDetailScreen(
                    superheroId = route.superHeroId,
                    navigateUp = goBack
                )
            }
        }
    )
}
