package com.pradip.dummyapp.data.mapper

import com.pradip.dummyapp.data.SampleItemDto
import com.pradip.dummyapp.domain.SampleItem

fun SampleItemDto.toDomain(): SampleItem {
    return SampleItem(
        id = this.id,
        name = this.name,
        description = this.description,
        imageUrl = this.imageUrl
    )
}