        package com.pradip.dummyapp.data

        import retrofit2.http.GET
        import retrofit2.http.Query

        interface ApiService {
            // This endpoint won't actually be called due to the interceptor,
            // but Retrofit requires a declared endpoint.
            @GET("mock/sample") // Placeholder, will be intercepted
            suspend fun getSampleData(): SampleResponseDto


            @GET("mock/movies_paging") // Placeholder, will be intercepted
            suspend fun getMovies(
                @Query("page") page: Int,
                @Query("page_size") pageSize: Int = MoviePagingSource.NETWORK_PAGE_SIZE
            ): MoviesResponseDto
        }
        