package com.pradip.data.local

import androidx.room.TypeConverters
import androidx.room.Database
import androidx.room.RoomDatabase
import com.pradip.data.entity.SuperHeroEntity

@Database(
    entities = [SuperHeroEntity::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class SuperHeroesDatabase : RoomDatabase() {
    abstract fun superHeroesDao(): SuperHeroesDao

    companion object {
        const val DATABASE_NAME = "superhero_database"
    }
}