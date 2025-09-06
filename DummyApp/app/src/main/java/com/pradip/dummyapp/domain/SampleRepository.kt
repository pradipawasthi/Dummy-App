        package com.pradip.dummyapp.domain

        import androidx.paging.PagingData
        import kotlinx.coroutines.flow.Flow

        interface SampleRepository {
//            fun getSampleItems(): Flow<Result<List<SampleItem>>>

            fun getMoviesPager(searchQuery: String?): Flow<PagingData<Movie>>
        }