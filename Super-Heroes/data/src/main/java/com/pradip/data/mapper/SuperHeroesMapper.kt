package com.pradip.data.mapper

import com.pradip.data.entity.AppearanceEntity
import com.pradip.data.entity.BiographyEntity
import com.pradip.data.entity.ConnectionsEntity
import com.pradip.data.entity.ImagesEntity
import com.pradip.data.entity.PowerStatsEntity
import com.pradip.data.entity.SuperHeroEntity
import com.pradip.data.entity.WorkEntity
import com.pradip.domain.model.Appearance
import com.pradip.domain.model.Biography
import com.pradip.domain.model.Connections
import com.pradip.domain.model.Images
import com.pradip.domain.model.PowerStats
import com.pradip.domain.model.SuperHero
import com.pradip.domain.model.Work

// Entity ↔ Domain mapping

fun SuperHeroEntity.toDomain(): SuperHero = SuperHero(
    id = id,
    name = name,
    slug = slug,
    powerStats = powerStats.toDomain(),
    appearance = appearance.toDomain(),
    biography = biography.toDomain(),
    work = work.toDomain(),
    connections = connections.toDomain(),
    images = images.toDomain(),
    lastUpdated = lastUpdated
)

fun PowerStatsEntity.toDomain(): PowerStats = PowerStats(
    intelligence = intelligence,
    strength = strength,
    speed = speed,
    durability = durability,
    power = power,
    combat = combat
)

fun AppearanceEntity.toDomain(): Appearance = Appearance(
    gender = gender,
    race = race,
    height = height,
    weight = weight,
    eyeColor = eyeColor,
    hairColor = hairColor
)

fun BiographyEntity.toDomain(): Biography = Biography(
    fullName = fullName,
    alterEgos = alterEgos,
    aliases = aliases,
    placeOfBirth = placeOfBirth,
    firstAppearance = firstAppearance,
    publisher = publisher,
    alignment = alignment
)

fun WorkEntity.toDomain(): Work = Work(
    occupation = occupation,
    base = base
)

fun ConnectionsEntity.toDomain(): Connections = Connections(
    groupAffiliation = groupAffiliation,
    relatives = relatives
)

fun ImagesEntity.toDomain(): Images = Images(
    xs = xs,
    sm = sm,
    md = md,
    lg = lg
)

fun SuperHero.toEntity(): SuperHeroEntity = SuperHeroEntity(
    id = id,
    name = name,
    slug = slug,
    powerStats = powerStats.toEntity(),
    appearance = appearance.toEntity(),
    biography = biography.toEntity(),
    work = work.toEntity(),
    connections = connections.toEntity(),
    images = images.toEntity(),
    lastUpdated = lastUpdated
)

fun PowerStats.toEntity(): PowerStatsEntity = PowerStatsEntity(
    intelligence = intelligence,
    strength = strength,
    speed = speed,
    durability = durability,
    power = power,
    combat = combat
)

fun Appearance.toEntity(): AppearanceEntity = AppearanceEntity(
    gender = gender,
    race = race,
    height = height,
    weight = weight,
    eyeColor = eyeColor,
    hairColor = hairColor
)

fun Biography.toEntity(): BiographyEntity = BiographyEntity(
    fullName = fullName,
    alterEgos = alterEgos,
    aliases = aliases,
    placeOfBirth = placeOfBirth,
    firstAppearance = firstAppearance,
    publisher = publisher,
    alignment = alignment
)

fun Work.toEntity(): WorkEntity = WorkEntity(
    occupation = occupation,
    base = base
)

fun Connections.toEntity(): ConnectionsEntity = ConnectionsEntity(
    groupAffiliation = groupAffiliation,
    relatives = relatives
)

fun Images.toEntity(): ImagesEntity = ImagesEntity(
    xs = xs,
    sm = sm,
    md = md,
    lg = lg
)