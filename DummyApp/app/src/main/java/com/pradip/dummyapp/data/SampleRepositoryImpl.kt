        package com.pradip.dummyapp.data


        import androidx.paging.Pager
        import androidx.paging.PagingConfig
        import androidx.paging.PagingData
        import com.pradip.dummyapp.data.mapper.toDomain
        import com.pradip.dummyapp.domain.Movie
        import com.pradip.dummyapp.domain.SampleItem
        import com.pradip.dummyapp.domain.SampleRepository
        import kotlinx.coroutines.Dispatchers
        import kotlinx.coroutines.flow.Flow
        import kotlinx.coroutines.flow.flow
        import kotlinx.coroutines.flow.flowOn
        import javax.inject.Inject

        class SampleRepositoryImpl @Inject constructor(
            private val apiService: ApiService
        ) : SampleRepository {

            override fun getMoviesPager(searchQuery: String?): Flow<PagingData<Movie>> { // Accept query
                return Pager(
                    config = PagingConfig(
                        pageSize = MoviePagingSource.NETWORK_PAGE_SIZE,
                        enablePlaceholders = false,
                        // prefetchDistance = MoviePagingSource.NETWORK_PAGE_SIZE / 2
                    ),
                    pagingSourceFactory = { MoviePagingSource(apiService, searchQuery) } // Pass query to PagingSource
                ).flow
            }

//            override fun getMoviesPager(): Flow<PagingData<Movie>> { // Assuming Movie is your domain model
//                return Pager(
//                    config = PagingConfig(
//                        pageSize = MoviePagingSource.NETWORK_PAGE_SIZE, // Should be 5 based on your setup
//                        enablePlaceholders = false, // Usually false for network data
//                        // initialLoadSize = MoviePagingSource.NETWORK_PAGE_SIZE * 2, // Optional: can help load more initially
//                        prefetchDistance = MoviePagingSource.NETWORK_PAGE_SIZE / 2 // Optional: how far from the end to trigger next load
//                    ),
//                    pagingSourceFactory = { MoviePagingSource(apiService) }
//                ).flow
//            }
//
//            // In SampleRepositoryImpl.kt
//            override fun getSampleItems(): Flow<Result<List<SampleItem>>> = flow {
//                try {
//                    val response = apiService.getSampleData() // Network call is handled by Retrofit's dispatcher
//                    // If this mapping was complex, flowOn(Dispatchers.IO) would be beneficial for it too
//                    val domainItems = response.items.map { it.toDomain() }
//                    emit(Result.success(domainItems))
//                } catch (e: Exception) {
//                    emit(Result.failure(e))
//                }
//            }.flowOn(Dispatchers.IO) // Ensures the flow emission and operations within the block run on IO dispatcher

        }