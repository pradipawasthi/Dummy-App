package com.pradip.data.local

import androidx.room.TypeConverter
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.pradip.data.entity.AppearanceEntity
import com.pradip.data.entity.BiographyEntity
import com.pradip.data.entity.ConnectionsEntity
import com.pradip.data.entity.ImagesEntity
import com.pradip.data.entity.PowerStatsEntity
import com.pradip.data.entity.WorkEntity
import kotlin.jvm.java

class Converters {
    private val gson = Gson()

    @TypeConverter
    fun fromPowerStats(powerStats: PowerStatsEntity): String = gson.toJson(powerStats)

    @TypeConverter
    fun toPowerStats(powerStatsString: String): PowerStatsEntity =
        gson.fromJson(powerStatsString, PowerStatsEntity::class.java)

    @TypeConverter
    fun fromAppearance(appearance: AppearanceEntity): String = gson.toJson(appearance)

    @TypeConverter
    fun toAppearance(appearanceString: String): AppearanceEntity =
        gson.fromJson(appearanceString, AppearanceEntity::class.java)

    @TypeConverter
    fun fromBiography(biography: BiographyEntity): String = gson.toJson(biography)

    @TypeConverter
    fun toBiography(biographyString: String): BiographyEntity =
        gson.fromJson(biographyString, BiographyEntity::class.java)

    @TypeConverter
    fun fromWork(work: WorkEntity): String = gson.toJson(work)

    @TypeConverter
    fun toWork(workString: String): WorkEntity =
        gson.fromJson(workString, WorkEntity::class.java)

    @TypeConverter
    fun fromConnections(connections: ConnectionsEntity): String = gson.toJson(connections)

    @TypeConverter
    fun toConnections(connectionsString: String): ConnectionsEntity =
        gson.fromJson(connectionsString, ConnectionsEntity::class.java)

    @TypeConverter
    fun fromImages(images: ImagesEntity): String = gson.toJson(images)

    @TypeConverter
    fun toImages(imagesString: String): ImagesEntity =
        gson.fromJson(imagesString, ImagesEntity::class.java)

    @TypeConverter
    fun fromStringList(value: List<String>): String = gson.toJson(value)

    @TypeConverter
    fun toStringList(value: String): List<String> =
        gson.fromJson(value, object : TypeToken<List<String>>() {}.type)
}