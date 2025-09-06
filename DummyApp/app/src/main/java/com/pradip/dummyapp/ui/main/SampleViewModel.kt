        package com.pradip.dummyapp.ui.main

        import androidx.lifecycle.ViewModel
        import androidx.lifecycle.viewModelScope
        import com.pradip.dummyapp.domain.GetSampleItemsUseCase
        import com.pradip.dummyapp.domain.SampleItem
        import dagger.hilt.android.lifecycle.HiltViewModel
        import kotlinx.coroutines.flow.MutableStateFlow
        import kotlinx.coroutines.flow.StateFlow
        import kotlinx.coroutines.flow.asStateFlow
        import kotlinx.coroutines.flow.launchIn
        import kotlinx.coroutines.flow.onEach
        import javax.inject.Inject

        sealed class UiState<out T> {
            object Loading : UiState<Nothing>()
            data class Success<T>(val data: T) : UiState<T>()
            data class Error(val message: String) : UiState<Nothing>()
        }

        @HiltViewModel
        class SampleViewModel @Inject constructor(
            private val getSampleItemsUseCase: GetSampleItemsUseCase
        ) : ViewModel() {

            private val _uiState = MutableStateFlow<UiState<List<SampleItem>>>(UiState.Loading)
            val uiState: StateFlow<UiState<List<SampleItem>>> = _uiState.asStateFlow()

            init {
                loadSampleItems()
            }

            fun loadSampleItems() {
                _uiState.value = UiState.Loading // Set loading state
                getSampleItemsUseCase()
                    .onEach { result ->
                        _uiState.value = when {
                            result.isSuccess -> UiState.Success(result.getOrNull() ?: emptyList())
                            result.isFailure -> UiState.Error(result.exceptionOrNull()?.message ?: "Unknown error")
                            else -> UiState.Error("Unknown state") // Should not happen with Result
                        }
                    }
                    .launchIn(viewModelScope)
            }

        }
        