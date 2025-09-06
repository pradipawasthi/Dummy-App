        package com.pradip.dummyapp.data


        import com.pradip.dummyapp.data.mapper.toDomain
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

//            override fun getSampleItems(): Flow<Result<List<SampleItem>>> = flow {
//                try {
//                    val response = apiService.getSampleData()
//                    emit(Result.success(response.items.map { it.toDomain() }))
//                } catch (e: Exception) {
//                    // In a real app, handle different types of exceptions (network, parsing, etc.)
//                    emit(Result.failure(e))
//                }
//            }

            // In SampleRepositoryImpl.kt
            override fun getSampleItems(): Flow<Result<List<SampleItem>>> = flow {
                try {
                    val response = apiService.getSampleData() // Network call is handled by Retrofit's dispatcher
                    // If this mapping was complex, flowOn(Dispatchers.IO) would be beneficial for it too
                    val domainItems = response.items.map { it.toDomain() }
                    emit(Result.success(domainItems))
                } catch (e: Exception) {
                    emit(Result.failure(e))
                }
            }.flowOn(Dispatchers.IO) // Ensures the flow emission and operations within the block run on IO dispatcher

        }