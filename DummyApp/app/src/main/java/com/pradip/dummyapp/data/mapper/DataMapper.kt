package com.pradip.dummyapp.data.mapper

import com.pradip.dummyapp.data.MovieDto
import com.pradip.dummyapp.data.SampleItemDto
import com.pradip.dummyapp.domain.Movie
import com.pradip.dummyapp.domain.SampleItem

fun SampleItemDto.toDomain(): SampleItem {
    return SampleItem(
        id = this.id,
        name = this.name,
        description = this.description,
        imageUrl = this.imageUrl
    )
}


fun MovieDto.toDomain(): Movie {
    return Movie(
        id = this.id,
        title = this.title ?: "Untitled",
        releaseYear = this.releaseYear ?: "N/A",
        overview = this.overview ?: "No overview available.",
        userScorePercentage = this.userScore?.coerceIn(0, 100) ?: 0,
        genres = this.genres ?: emptyList(),
        imageUrl = this.posterUrl ?: "https://via.placeholder.com/342x513.png?text=No+Image" // Fallback
    )
}
