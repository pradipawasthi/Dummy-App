package com.pradip.superheroes.di

import android.content.Context
import androidx.room.Room
import com.pradip.data.local.SuperHeroesDao
import com.pradip.data.local.SuperHeroesDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import kotlin.jvm.java

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideSuperHeroesDatabase(@ApplicationContext context: Context): SuperHeroesDatabase =
        Room.databaseBuilder(
            context,
            SuperHeroesDatabase::class.java,
            SuperHeroesDatabase.DATABASE_NAME
        )
            .fallbackToDestructiveMigration(false)
            .build()

    @Provides
    fun provideSuperHeroesDao(database: SuperHeroesDatabase): SuperHeroesDao =
        database.superHeroesDao()
}