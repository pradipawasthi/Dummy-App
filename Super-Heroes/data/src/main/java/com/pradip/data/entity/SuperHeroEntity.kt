package com.pradip.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import com.google.gson.annotations.SerializedName
import com.pradip.data.local.Converters

@Entity(tableName = "superheroes")
@TypeConverters(Converters::class)
data class SuperHeroEntity(
    @PrimaryKey
    val id: Int,
    val name: String,
    val slug: String,
    @SerializedName("powerstats") val powerStats: PowerStatsEntity,
    val appearance: AppearanceEntity,
    val biography: BiographyEntity,
    val work: WorkEntity,
    val connections: ConnectionsEntity,
    val images: ImagesEntity,
    val lastUpdated: Long = System.currentTimeMillis() // LocalDatabase-only field
)









