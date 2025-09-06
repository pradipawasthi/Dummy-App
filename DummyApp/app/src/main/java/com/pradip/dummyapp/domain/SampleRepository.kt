        package com.pradip.dummyapp.domain

        import kotlinx.coroutines.flow.Flow

        interface SampleRepository {
            fun getSampleItems(): Flow<Result<List<SampleItem>>>
        }