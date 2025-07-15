package com.pradip.data.remote.service

import com.pradip.data.entity.SuperHeroEntity
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface ApiService {
    @GET("superheroes")
    suspend fun getAllSuperHeroes(): Response<List<SuperHeroEntity>>

    @GET("superheroes")
    suspend fun searchSuperHeroes(@Query("name_like") name: String): Response<List<SuperHeroEntity>>

}