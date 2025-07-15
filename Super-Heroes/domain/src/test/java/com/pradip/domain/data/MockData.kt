package com.pradip.domain.data

import com.pradip.domain.model.Appearance
import com.pradip.domain.model.Biography
import com.pradip.domain.model.Connections
import com.pradip.domain.model.Images
import com.pradip.domain.model.PowerStats
import com.pradip.domain.model.SuperHero
import com.pradip.domain.model.Work


// Domain model test objects
val PowerStatsTestDomain = PowerStats(
    intelligence = 100,
    strength = 100,
    speed = 100,
    durability = 100,
    power = 100,
    combat = 100
)

val AppearanceTestDomain = Appearance(
    gender = "Male",
    race = "Kryptonian",
    height = listOf("6'3", "191 cm"),
    weight = listOf("225 lb", "101 kg"),
    eyeColor = "Blue",
    hairColor = "Black"
)

val BiographyTestDomain = Biography(
    fullName = "Clark Joseph Kent",
    alterEgos = "Superman",
    aliases = listOf("The Man of Steel", "The Last Son of Krypton", "Kal-El"),
    placeOfBirth = "Krypton",
    firstAppearance = "Action Comics #1",
    publisher = "DC Comics",
    alignment = "good"
)

val WorkTestDomain = Work(
    occupation = "Reporter",
    base = "Metropolis"
)

val ConnectionsTestDomain = Connections(
    groupAffiliation = "Justice League, Daily Planet",
    relatives = "Jor-El (father), Lara Lor-Van (mother)"
)

val ImagesTestDomain = Images(
    xs = "https://cdn.superheroapi.com/images/xs/1-superman.jpg",
    sm = "https://cdn.superheroapi.com/images/sm/1-superman.jpg",
    md = "https://cdn.superheroapi.com/images/md/1-superman.jpg",
    lg = "https://cdn.superheroapi.com/images/lg/1-superman.jpg"
)

// Main test domain objects
val SuperHeroTestDomain = SuperHero(
    id = 1,
    name = "Superman",
    slug = "superman",
    powerStats = PowerStatsTestDomain,
    appearance = AppearanceTestDomain,
    biography = BiographyTestDomain,
    work = WorkTestDomain,
    connections = ConnectionsTestDomain,
    images = ImagesTestDomain
)

val BatmanTestDomain = SuperHero(
    id = 2,
    name = "Batman",
    slug = "batman",
    powerStats = PowerStatsTestDomain.copy(strength = 26, speed = 27),
    appearance = AppearanceTestDomain.copy(race = "Human"),
    biography = BiographyTestDomain.copy(
        fullName = "Bruce Wayne",
        placeOfBirth = "Gotham City",
        firstAppearance = "Detective Comics #27"
    ),
    work = WorkTestDomain.copy(occupation = "Businessman", base = "Gotham City"),
    connections = ConnectionsTestDomain.copy(groupAffiliation = "Justice League, Batman Family"),
    images = ImagesTestDomain.copy(
        xs = "https://cdn.superheroapi.com/images/xs/2-batman.jpg",
        sm = "https://cdn.superheroapi.com/images/sm/2-batman.jpg",
        md = "https://cdn.superheroapi.com/images/md/2-batman.jpg",
        lg = "https://cdn.superheroapi.com/images/lg/2-batman.jpg"
    )
)

val SpiderManTestDomain = SuperHero(
    id = 3,
    name = "Spider-Man",
    slug = "spider-man",
    powerStats = PowerStatsTestDomain.copy(intelligence = 90, strength = 55),
    appearance = AppearanceTestDomain.copy(race = "Human", height = listOf("5'10", "178 cm")),
    biography = BiographyTestDomain.copy(
        fullName = "Peter Benjamin Parker",
        placeOfBirth = "New York City",
        firstAppearance = "Amazing Fantasy #15",
        publisher = "Marvel Comics"
    ),
    work = WorkTestDomain.copy(occupation = "Photographer", base = "New York City"),
    connections = ConnectionsTestDomain.copy(groupAffiliation = "Avengers, Daily Bugle"),
    images = ImagesTestDomain.copy(
        xs = "https://cdn.superheroapi.com/images/xs/3-spider-man.jpg",
        sm = "https://cdn.superheroapi.com/images/sm/3-spider-man.jpg",
        md = "https://cdn.superheroapi.com/images/md/3-spider-man.jpg",
        lg = "https://cdn.superheroapi.com/images/lg/3-spider-man.jpg"
    )
)

// List of test domain objects
val SuperHeroListTestDomain = listOf(
    SuperHeroTestDomain,
    BatmanTestDomain,
    SpiderManTestDomain
)


// Error test objects
val NetworkErrorTest = Exception("Network connection failed")
val ValidationErrorTest = Exception("Invalid search query")
val NotFoundErrorTest = Exception("Superhero with ID 999 not found")