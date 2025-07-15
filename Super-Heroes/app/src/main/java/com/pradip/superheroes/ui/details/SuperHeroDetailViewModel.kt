package com.pradip.superheroes.ui.details

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pradip.domain.usecase.GetSuperHeroByIdUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SuperHeroDetailViewModel @Inject constructor(
    private val getSuperHeroByIdUseCase: GetSuperHeroByIdUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(SuperHeroDetailUiState())
    val uiState: StateFlow<SuperHeroDetailUiState> = _uiState.asStateFlow()

    fun loadSuperHero(id: Int) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)

            getSuperHeroByIdUseCase(id)
                .onSuccess { hero ->
                    _uiState.value = _uiState.value.copy(
                        superhero = hero,
                        isLoading = false,
                        error = null
                    )
                }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        superhero = null,
                        isLoading = false,
                        error = error.message ?: "Failed to load superhero"
                    )
                }
        }
    }

    fun retry(id: Int) = loadSuperHero(id)

}