package com.pradip.superheroes.di

import com.pradip.data.local.SuperHeroesDao
import com.pradip.data.repository.SuperHeroesRepositoryImpl
import com.pradip.data.remote.service.ApiService
import com.pradip.domain.repository.SuperHeroesRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object SuperHeroesModule {

    @Provides
    @Singleton
    fun provideApiService(retrofit: Retrofit): ApiService {
        return retrofit.create(ApiService::class.java)
    }


    @Provides
    @Singleton
    fun provideSuperHeroesRepositoryImpl(
        apiService: ApiService,
        superHeroesDao: SuperHeroesDao
    ): SuperHeroesRepository = SuperHeroesRepositoryImpl(
        apiService,
        superheroDao = superHeroesDao
    )
}