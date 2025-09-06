//        package com.pradip.dummyapp.domain
//
//        import kotlinx.coroutines.flow.Flow
//        import javax.inject.Inject
//
//        class GetSampleItemsUseCase @Inject constructor(
//            private val repository: SampleRepository
//        ) {
//            operator fun invoke(): Flow<Result<List<SampleItem>>> {
//                return repository.getSampleItems()
//            }
//        }