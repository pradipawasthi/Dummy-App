package com.pradip.dummyapp.domain

import androidx.paging.PagingData
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject


class GetMoviesUseCase @Inject constructor(
    private val repository: SampleRepository
) {
    operator fun invoke(searchQuery: String?): Flow<PagingData<Movie>> { // Accept query
        return repository.getMoviesPager(searchQuery)
    }
}