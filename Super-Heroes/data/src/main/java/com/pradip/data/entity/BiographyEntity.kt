package com.pradip.data.entity

import com.google.gson.annotations.SerializedName

data class BiographyEntity(
    @SerializedName("fullName") val fullName: String,
    @SerializedName("alterEgos") val alterEgos: String,
    val aliases: List<String>,
    @SerializedName("placeOfBirth") val placeOfBirth: String,
    @SerializedName("firstAppearance") val firstAppearance: String,
    val publisher: String? = "",
    val alignment: String
)