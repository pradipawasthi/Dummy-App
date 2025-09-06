package com.pradip.dummyapp.domain

import androidx.paging.PagingData
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetMoviesUseCase @Inject constructor(
    private val repository: SampleRepository
) {
    operator fun invoke(): Flow<PagingData<Movie>> {
        return repository.getMoviesPager()
    }
}