package com.pradip.dummyapp.ui.main

            import androidx.activity.result.launch
            import androidx.lifecycle.ViewModel
            import androidx.lifecycle.viewModelScope
            import androidx.paging.PagingData
            import androidx.paging.cachedIn
            import com.pradip.dummyapp.domain.GetMoviesUseCase
            import com.pradip.dummyapp.domain.Movie
            import com.pradip.dummyapp.domain.SampleItem
            import dagger.hilt.android.lifecycle.HiltViewModel
            import kotlinx.coroutines.flow.Flow
            import kotlinx.coroutines.flow.MutableStateFlow
            import kotlinx.coroutines.flow.StateFlow
            import kotlinx.coroutines.flow.asStateFlow
            import kotlinx.coroutines.flow.launchIn
            import kotlinx.coroutines.flow.onEach
            import kotlinx.coroutines.launch
            import javax.inject.Inject

        sealed class ScreenUiState { // Renamed to avoid confusion if you have other UiState types
            object Loading : ScreenUiState()
            data class Success(val moviesPager: Flow<PagingData<Movie>>) : ScreenUiState() // Holds the Flow for PagingData
            data class Error(val message: String) : ScreenUiState()
        }

@HiltViewModel
class SampleViewModel @Inject constructor(
            private val getMoviesUseCase: GetMoviesUseCase
        ) : ViewModel() {

            private val _uiState = MutableStateFlow<ScreenUiState>(ScreenUiState.Loading)
            val uiState: StateFlow<ScreenUiState> = _uiState.asStateFlow()

            init {
                loadMovies()
            }

            fun loadMovies() {
                _uiState.value = ScreenUiState.Loading
                viewModelScope.launch {
                    try {
                        // Get the Flow<PagingData<Movie>> and cache it immediately
                        val moviesFlow = getMoviesUseCase().cachedIn(viewModelScope)
                        // Emit Success with the Flow. The UI will collect this flow.
                        _uiState.value = ScreenUiState.Success(moviesFlow)
                    } catch (e: Exception) {
                        // This catch block might be for errors setting up the PagingSource/Pager itself,
                        // though PagingSource's load() method handles its own operational errors.
                        // However, if getMoviesUseCase() itself can throw an exception before returning a Flow,
                        // this is where you'd catch it.
                        _uiState.value = ScreenUiState.Error(e.localizedMessage ?: "Failed to initialize movie loading")
                    }
                }
            }

            // You might still want a retry mechanism at this ViewModel level
            // if the initial setup of the Pager fails.
            fun retryLoadMovies() {
                loadMovies()
            }
        }
        