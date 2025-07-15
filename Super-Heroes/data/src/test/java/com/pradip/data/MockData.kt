package com.pradip.data

import com.pradip.data.entity.AppearanceEntity
import com.pradip.data.entity.BiographyEntity
import com.pradip.data.entity.ConnectionsEntity
import com.pradip.data.entity.ImagesEntity
import com.pradip.data.entity.PowerStatsEntity
import com.pradip.data.entity.SuperHeroEntity
import com.pradip.data.entity.WorkEntity
import com.pradip.data.mapper.toDomain


// Fixed timestamps for consistent testing
private const val FIXED_TIMESTAMP = 1752578729510L
private const val STALE_TIMESTAMP = FIXED_TIMESTAMP - (2 * 60 * 60 * 1000) // 2 hours ago
private const val FRESH_TIMESTAMP = FIXED_TIMESTAMP - (30 * 60 * 1000) // 30 minutes ago


val PowerStatsTestEntity = PowerStatsEntity(
    intelligence = 100,
    strength = 100,
    speed = 100,
    durability = 100,
    power = 100,
    combat = 100
)

val AppearanceTestEntity = AppearanceEntity(
    gender = "Male",
    race = "Kryptonian",
    height = listOf("6'3", "191 cm"),
    weight = listOf("225 lb", "101 kg"),
    eyeColor = "Blue",
    hairColor = "Black"
)

val BiographyTestEntity = BiographyEntity(
    fullName = "Clark Joseph Kent",
    alterEgos = "Superman",
    aliases = listOf("The Man of Steel", "The Last Son of Krypton", "Kal-El"),
    placeOfBirth = "Krypton",
    firstAppearance = "Action Comics #1",
    publisher = "DC Comics",
    alignment = "good"
)

val WorkTestEntity = WorkEntity(
    occupation = "Reporter",
    base = "Metropolis"
)

val ConnectionsTestEntity = ConnectionsEntity(
    groupAffiliation = "Justice League, Daily Planet",
    relatives = "Jor-El (father), Lara Lor-Van (mother)"
)

val ImagesTestEntity = ImagesEntity(
    xs = "https://cdn.superheroapi.com/images/xs/1-superman.jpg",
    sm = "https://cdn.superheroapi.com/images/sm/1-superman.jpg",
    md = "https://cdn.superheroapi.com/images/md/1-superman.jpg",
    lg = "https://cdn.superheroapi.com/images/lg/1-superman.jpg"
)

// Main Test Entity Objects with FIXED timestamps
val SuperheroTestEntity = SuperHeroEntity(
    id = 1,
    name = "Superman",
    slug = "superman",
    powerStats = PowerStatsTestEntity,
    appearance = AppearanceTestEntity,
    biography = BiographyTestEntity,
    work = WorkTestEntity,
    connections = ConnectionsTestEntity,
    images = ImagesTestEntity,
    lastUpdated = FIXED_TIMESTAMP
)

val BatmanTestEntity = SuperHeroEntity(
    id = 2,
    name = "Batman",
    slug = "batman",
    powerStats = PowerStatsTestEntity.copy(strength = 26, speed = 27),
    appearance = AppearanceTestEntity.copy(race = "Human"),
    biography = BiographyTestEntity.copy(
        fullName = "Bruce Wayne",
        placeOfBirth = "Gotham City",
        firstAppearance = "Detective Comics #27"
    ),
    work = WorkTestEntity.copy(occupation = "Businessman", base = "Gotham City"),
    connections = ConnectionsTestEntity.copy(groupAffiliation = "Justice League, Batman Family"),
    images = ImagesTestEntity.copy(
        xs = "https://cdn.superheroapi.com/images/xs/2-batman.jpg",
        sm = "https://cdn.superheroapi.com/images/sm/2-batman.jpg",
        md = "https://cdn.superheroapi.com/images/md/2-batman.jpg",
        lg = "https://cdn.superheroapi.com/images/lg/2-batman.jpg"
    ),
    lastUpdated = FIXED_TIMESTAMP
)

val SpiderManTestEntity = SuperHeroEntity(
    id = 3,
    name = "Spider-Man",
    slug = "spider-man",
    powerStats = PowerStatsTestEntity.copy(intelligence = 90, strength = 55),
    appearance = AppearanceTestEntity.copy(race = "Human", height = listOf("5'10", "178 cm")),
    biography = BiographyTestEntity.copy(
        fullName = "Peter Benjamin Parker",
        placeOfBirth = "New York City",
        firstAppearance = "Amazing Fantasy #15",
        publisher = "Marvel Comics"
    ),
    work = WorkTestEntity.copy(occupation = "Photographer", base = "New York City"),
    connections = ConnectionsTestEntity.copy(groupAffiliation = "Avengers, Daily Bugle"),
    images = ImagesTestEntity.copy(
        xs = "https://cdn.superheroapi.com/images/xs/3-spider-man.jpg",
        sm = "https://cdn.superheroapi.com/images/sm/3-spider-man.jpg",
        md = "https://cdn.superheroapi.com/images/md/3-spider-man.jpg",
        lg = "https://cdn.superheroapi.com/images/lg/3-spider-man.jpg"
    ),
    lastUpdated = FIXED_TIMESTAMP
)

// List of Test Entities
val SuperheroListTestEntities = listOf(
    SuperheroTestEntity,
    BatmanTestEntity,
    SpiderManTestEntity
)

// Stale and Fresh test data with FIXED timestamps
val StaleSuperheroTestEntities = SuperheroListTestEntities.map {
    it.copy(lastUpdated = STALE_TIMESTAMP)
}

val FreshSuperheroTestEntities = SuperheroListTestEntities.map {
    it.copy(lastUpdated = FRESH_TIMESTAMP)
}
val SuperheroTestDomain = SuperheroTestEntity.toDomain()
val BatmanTestDomain = BatmanTestEntity.toDomain()
val SpiderManTestDomain = SpiderManTestEntity.toDomain()
val SuperheroListTestDomain = SuperheroListTestEntities.map { it.toDomain() }