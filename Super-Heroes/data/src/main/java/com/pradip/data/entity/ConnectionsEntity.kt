package com.pradip.data.entity

import com.google.gson.annotations.SerializedName

data class ConnectionsEntity(
    @SerializedName("groupAffiliation") val groupAffiliation: String,
    val relatives: String
)