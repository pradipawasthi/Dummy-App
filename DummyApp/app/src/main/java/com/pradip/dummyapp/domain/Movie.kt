package com.pradip.dummyapp.domain


data class Movie(
    val id: String,
    val title: String,
    val releaseYear: String,
    val overview: String,
    val userScorePercentage: Int,
    val genres: List<String>,
    val imageUrl: String
)