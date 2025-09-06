package com.pradip.dummyapp.data

import com.google.gson.annotations.SerializedName

data class MovieDto(
    @SerializedName("id") val id: String,
    @SerializedName("title") val title: String?,
    @SerializedName("release_year") val releaseYear: String?, // e.g., "2023"
    @SerializedName("overview") val overview: String?,
    @SerializedName("user_score") val userScore: Int?, // e.g., 85 (for 85%)
    @SerializedName("genres") val genres: List<String>?, // List of genre strings directly
    @SerializedName("poster_url") val posterUrl: String? // Full image URL directly in JSON
)

// MoviesResponseDto remains the same as it defines the overall structure
data class MoviesResponseDto(
    @SerializedName("page") val page: Int?,
    @SerializedName("results") val results: List<MovieDto>,
    @SerializedName("total_pages") val totalPages: Int?,
    @SerializedName("total_results") val totalResults: Int?
)

