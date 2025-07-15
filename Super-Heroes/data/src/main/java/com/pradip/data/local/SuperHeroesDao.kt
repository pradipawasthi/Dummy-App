package com.pradip.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.pradip.data.entity.SuperHeroEntity

@Dao
interface SuperHeroesDao {
    @Query("SELECT * FROM superheroes ORDER BY name ASC")
    suspend fun getAllSuperHeroes(): List<SuperHeroEntity>

    @Query("SELECT * FROM superheroes WHERE id = :id")
    suspend fun getSuperHeroById(id: Int): SuperHeroEntity?

    @Query("SELECT * FROM superheroes WHERE name LIKE '%' || :query || '%' ORDER BY name ASC")
    suspend fun searchSuperHeroes(query: String): List<SuperHeroEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSuperHeroes(superheroes: List<SuperHeroEntity>)

    @Query("DELETE FROM superheroes")
    suspend fun deleteAllSuperHeroes()

    @Query("SELECT COUNT(*) FROM superheroes")
    suspend fun getSuperHeroCount(): Int

    @Query("SELECT * FROM superheroes WHERE lastUpdated < :timestamp")
    suspend fun getStaleEntries(timestamp: Long): List<SuperHeroEntity>

}