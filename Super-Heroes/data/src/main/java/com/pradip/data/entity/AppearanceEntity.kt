package com.pradip.data.entity

import com.google.gson.annotations.SerializedName

data class AppearanceEntity(
    val gender: String,
    val race: String?,
    val height: List<String>,
    val weight: List<String>,
    @SerializedName("eyeColor") val eyeColor: String,
    @SerializedName("hairColor") val hairColor: String
)