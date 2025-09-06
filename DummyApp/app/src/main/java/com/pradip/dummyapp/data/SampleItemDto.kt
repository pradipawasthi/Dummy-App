        package com.pradip.dummyapp.data

        data class SampleItemDto(
            val id: Int,
            val name: String,
            val description: String,
            val imageUrl: String
        )

        data class SampleResponseDto(
            val items: List<SampleItemDto>
        )