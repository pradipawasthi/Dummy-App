package com.pradip.dummyapp.ui.main

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.pradip.dummyapp.domain.GetMoviesUseCase
import com.pradip.dummyapp.domain.Movie
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

// ScreenUiState defined as before
sealed class ScreenUiState {
    object Loading : ScreenUiState()
    data class Success(val moviesPager: Flow<PagingData<Movie>>) : ScreenUiState()
    data class Error(val message: String) : ScreenUiState()
}

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
@HiltViewModel
class SampleViewModel @Inject constructor(
    private val getMoviesUseCase: GetMoviesUseCase
) : ViewModel() {

    // This StateFlow will be updated directly by the TextField's onValueChange
    private val _internalSearchQuery = MutableStateFlow<String>("") // Start with empty, not null
    val internalSearchQuery: StateFlow<String> = _internalSearchQuery.asStateFlow()

    private val _uiState = MutableStateFlow<ScreenUiState>(ScreenUiState.Loading)
    val uiState: StateFlow<ScreenUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            _internalSearchQuery
                .onStart { Log.d("SampleViewModel", "Search query flow processing started with initial: '${_internalSearchQuery.value}'") }
                .debounce(500L) // Increased debounce time for better UX while typing
                .distinctUntilChanged()
                .flatMapLatest { query ->
                    val effectiveQuery = query.trim().takeIf { it.isNotEmpty() } // Null if empty/blank
                    Log.d("SampleViewModel", "flatMapLatest - Effective query: '$effectiveQuery'")
                    _uiState.value = ScreenUiState.Loading // Set loading for new search/list
                    try {
                        val newPagerFlow = getMoviesUseCase(effectiveQuery).cachedIn(viewModelScope)
                        flowOf(ScreenUiState.Success(newPagerFlow))
                    } catch (e: Exception) {
                        Log.e("SampleViewModel", "Error creating Pager flow for query '$effectiveQuery': ${e.message}", e)
                        flowOf(ScreenUiState.Error(e.localizedMessage ?: "Failed to load movies"))
                    }
                }
                .catch { throwable ->
                    Log.e("SampleViewModel", "Error in search query processing flow: ${throwable.message}", throwable)
                    _uiState.emit(ScreenUiState.Error(throwable.localizedMessage ?: "An unexpected error occurred"))
                }
                .collect { state ->
                    _uiState.value = state
                }
        }
    }

    // Called by the UI's TextField onValueChange
    fun setSearchQuery(query: String) {
        _internalSearchQuery.value = query
        Log.d("SampleViewModel", "Search text updated in ViewModel to: '$query'")
    }

    // Retry for the current search query
    fun retryCurrentOperation() {
        // Re-trigger the flatMapLatest by slightly changing and then restoring the query,
        // or by having a separate retry signal. For simplicity, force re-evaluation.
        val currentQuery = _internalSearchQuery.value
        viewModelScope.launch {
            // This is a way to force re-emission if the value is the same.
            // A dedicated retry SharedFlow/StateFlow might be cleaner for complex scenarios.
            _internalSearchQuery.value = "" // Temporarily change
            _internalSearchQuery.value = currentQuery // Restore, will trigger if different or re-collect
        }
    }
}
