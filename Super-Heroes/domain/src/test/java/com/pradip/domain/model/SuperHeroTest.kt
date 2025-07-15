package com.pradip.domain.model

import com.google.common.truth.Truth.assertThat
import com.pradip.domain.data.AppearanceTestDomain
import com.pradip.domain.data.BiographyTestDomain
import com.pradip.domain.data.ConnectionsTestDomain
import com.pradip.domain.data.ImagesTestDomain
import com.pradip.domain.data.PowerStatsTestDomain
import com.pradip.domain.data.SuperHeroTestDomain
import com.pradip.domain.data.WorkTestDomain
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.JUnit4

@RunWith(JUnit4::class)
class SuperHeroTest {

    @Test
    fun `Superhero data class should have correct properties`() {
        // When
        val superhero = SuperHeroTestDomain

        // Then
        assertThat(superhero.id).isEqualTo(1)
        assertThat(superhero.name).isEqualTo("Superman")
        assertThat(superhero.slug).isEqualTo("superman")
        assertThat(superhero.powerStats).isEqualTo(PowerStatsTestDomain)
        assertThat(superhero.appearance).isEqualTo(AppearanceTestDomain)
        assertThat(superhero.biography).isEqualTo(BiographyTestDomain)
        assertThat(superhero.work).isEqualTo(WorkTestDomain)
        assertThat(superhero.connections).isEqualTo(ConnectionsTestDomain)
        assertThat(superhero.images).isEqualTo(ImagesTestDomain)
    }

    @Test
    fun `Superhero should support copy functionality`() {
        // Given
        val original = SuperHeroTestDomain

        // When
        val copied = original.copy(name = "Clark Kent")

        // Then
        assertThat(copied.name).isEqualTo("Clark Kent")
        assertThat(copied.id).isEqualTo(original.id)
        assertThat(copied.slug).isEqualTo(original.slug)
        assertThat(original.name).isEqualTo("Superman") // Original unchanged
    }

    @Test
    fun `Superhero equality should work correctly`() {
        // Given
        val superhero1 = SuperHeroTestDomain
        val superhero2 = SuperHeroTestDomain.copy()
        val superhero3 = SuperHeroTestDomain.copy(id = 999)

        // Then
        assertThat(superhero1).isEqualTo(superhero2)
        assertThat(superhero1).isNotEqualTo(superhero3)
        assertThat(superhero1.hashCode()).isEqualTo(superhero2.hashCode())
    }

    @Test
    fun `PowerStats should have valid ranges`() {
        // Given
        val powerStats = PowerStatsTestDomain

        // Then
        assertThat(powerStats.intelligence).isAtLeast(0)
        assertThat(powerStats.strength).isAtLeast(0)
        assertThat(powerStats.speed).isAtLeast(0)
        assertThat(powerStats.durability).isAtLeast(0)
        assertThat(powerStats.power).isAtLeast(0)
        assertThat(powerStats.combat).isAtLeast(0)
    }

    @Test
    fun `Biography should contain required fields`() {
        // Given
        val biography = BiographyTestDomain

        // Then
        assertThat(biography.fullName).isNotEmpty()
        assertThat(biography.firstAppearance).isNotEmpty()
        assertThat(biography.publisher).isNotEmpty()
        assertThat(biography.alignment).isNotEmpty()
        assertThat(biography.aliases).isNotEmpty()
    }

    @Test
    fun `Appearance should have valid height and weight lists`() {
        // Given
        val appearance = AppearanceTestDomain

        // Then
        assertThat(appearance.height).hasSize(2) // Imperial and metric
        assertThat(appearance.weight).hasSize(2) // Imperial and metric
        assertThat(appearance.height).contains("6'3")
        assertThat(appearance.height).contains("191 cm")
        assertThat(appearance.weight).contains("225 lb")
        assertThat(appearance.weight).contains("101 kg")
    }

    @Test
    fun `Images should have all required sizes`() {
        // Given
        val images = ImagesTestDomain

        // Then
        assertThat(images.xs).isNotEmpty()
        assertThat(images.sm).isNotEmpty()
        assertThat(images.md).isNotEmpty()
        assertThat(images.lg).isNotEmpty()
        
        // Check URL format
        assertThat(images.xs).startsWith("https://")
        assertThat(images.sm).startsWith("https://")
        assertThat(images.md).startsWith("https://")
        assertThat(images.lg).startsWith("https://")
    }

    @Test
    fun `toString should return meaningful representation`() {
        // Given
        val superhero = SuperHeroTestDomain

        // When
        val stringRepresentation = superhero.toString()

        // Then
        assertThat(stringRepresentation).contains("Superman")
        assertThat(stringRepresentation).contains("1")
        assertThat(stringRepresentation).contains("superman")
    }
}