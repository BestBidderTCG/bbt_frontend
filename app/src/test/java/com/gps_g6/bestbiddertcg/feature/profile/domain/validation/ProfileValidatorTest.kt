package com.gps_g6.bestbiddertcg.feature.profile.domain.validation

import org.junit.Assert.assertEquals
import org.junit.Test

class ProfileValidatorTest {

    @Test
    fun `returns empty when username is empty`() {
        val result = ProfileValidator.validateUsername("")

        assertEquals(UsernameValidation.EMPTY, result)
    }

    @Test
    fun `returns empty when username contains only spaces`() {
        val result = ProfileValidator.validateUsername("   ")

        assertEquals(UsernameValidation.EMPTY, result)
    }

    @Test
    fun `returns valid for correct username`() {
        val result = ProfileValidator.validateUsername("collector123")

        assertEquals(UsernameValidation.VALID, result)
    }

    @Test
    fun `trims username before validation`() {
        val result = ProfileValidator.validateUsername("  collector123  ")

        assertEquals(UsernameValidation.VALID, result)
    }

    @Test
    fun `returns invalid format for username shorter than three characters`() {
        val result = ProfileValidator.validateUsername("ab")

        assertEquals(UsernameValidation.INVALID_FORMAT, result)
    }

    @Test
    fun `returns invalid format for uppercase username`() {
        val result = ProfileValidator.validateUsername("Collector")

        assertEquals(UsernameValidation.INVALID_FORMAT, result)
    }

    @Test
    fun `returns invalid format for username with special characters`() {
        val result = ProfileValidator.validateUsername("collector@test")

        assertEquals(UsernameValidation.INVALID_FORMAT, result)
    }

    @Test
    fun `accepts username with dots and underscores`() {
        val result = ProfileValidator.validateUsername("card.collector_1")

        assertEquals(UsernameValidation.VALID, result)
    }

    @Test
    fun `accepts username with maximum allowed length`() {
        val username = "a".repeat(ProfileValidator.USERNAME_MAX_LENGTH)

        val result = ProfileValidator.validateUsername(username)

        assertEquals(UsernameValidation.VALID, result)
    }

    @Test
    fun `rejects username longer than maximum allowed length`() {
        val username = "a".repeat(ProfileValidator.USERNAME_MAX_LENGTH + 1)

        val result = ProfileValidator.validateUsername(username)

        assertEquals(UsernameValidation.INVALID_FORMAT, result)
    }
}
