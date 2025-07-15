package com.pradip.superheroes.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pradip.domain.usecase.GetSuperHeroesUseCase
import com.pradip.domain.usecase.SearchSuperHeroesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SuperHeroListViewModel @Inject constructor(
    private val getSuperHeroesUseCase: GetSuperHeroesUseCase,
    private val searchSuperHeroesUseCase: SearchSuperHeroesUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(SuperHeroListUiState())
    val uiState: StateFlow<SuperHeroListUiState> = _uiState.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    init {
        loadSuperHeroes()
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
        if (query.isBlank()) {
            loadSuperHeroes()
        } else {
            searchSuperHeroes(query)
        }
    }

    fun refresh() = loadSuperHeroes(forceRefresh = true)

    private fun loadSuperHeroes(forceRefresh: Boolean = false) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)

            getSuperHeroesUseCase(GetSuperHeroesUseCase.Params(forceRefresh))
                .onSuccess { heroes ->
                    _uiState.value = _uiState.value.copy(
                        superheroes = heroes,
                        isLoading = false,
                        error = null
                    )
                }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        superheroes = emptyList(),
                        isLoading = false,
                        error = error.message ?: "Unknown error"
                    )
                }
        }
    }

    private fun searchSuperHeroes(query: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)

            searchSuperHeroesUseCase(query)
                .onSuccess { heroes ->
                    _uiState.value = _uiState.value.copy(
                        superheroes = heroes,
                        isLoading = false,
                        error = null
                    )
                }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        superheroes = emptyList(),
                        isLoading = false,
                        error = error.message ?: "Search failed"
                    )
                }
        }
    }

}