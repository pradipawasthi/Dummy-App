        package com.pradip.dummyapp.data

        import retrofit2.http.GET

        interface ApiService {
            // This endpoint won't actually be called due to the interceptor,
            // but Retrofit requires a declared endpoint.
            @GET("mock/sample") // Placeholder, will be intercepted
            suspend fun getSampleData(): SampleResponseDto
        }
        