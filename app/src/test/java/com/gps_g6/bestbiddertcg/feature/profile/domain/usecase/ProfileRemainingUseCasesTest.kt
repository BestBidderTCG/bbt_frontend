package com.gps_g6.bestbiddertcg.feature.profile.domain.usecase

import com.gps_g6.bestbiddertcg.core.auth.SessionManager
import com.gps_g6.bestbiddertcg.feature.card.domain.model.CardCategory
import com.gps_g6.bestbiddertcg.feature.profile.domain.model.Profile
import com.gps_g6.bestbiddertcg.feature.profile.domain.repository.ProfileRepository
import com.gps_g6.bestbiddertcg.feature.profile.session.ProfileManager
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Test
import kotlinx.coroutines.runBlocking

class ProfileRemainingUseCasesTest {

    private val repository = mockk<ProfileRepository>()
    private val sessionManager = mockk<SessionManager>()

    private val profileManager = ProfileManager(
        repository = repository,
        sessionManager = sessionManager
    )

    private val profile = Profile(
        id = "user-1",
        username = "TestUser",
        email = "test@example.com",
        description = "Test description",
        avatarNum = 1,
        createdAt = "2026-01-01T10:00:00"
    )

    @Test
    fun `get preferences returns repository preferences`() = runBlocking {
        val preferences = setOf(
            CardCategory.POKEMON,
            CardCategory.MAGIC
        )

        coEvery {
            repository.getPreferences()
        } returns preferences

        val result = GetPreferencesUseCase(repository)()

        assertEquals(preferences, result)

        coVerify(exactly = 1) {
            repository.getPreferences()
        }
    }

    @Test
    fun `update preferences sends selected categories`() = runBlocking {
        val preferences = setOf(
            CardCategory.RIFTBOUND,
            CardCategory.MAGIC
        )

        coEvery {
            repository.updatePreferences(preferences)
        } returns preferences

        val result = UpdatePreferencesUseCase(repository)(preferences)

        assertEquals(preferences, result)

        coVerify(exactly = 1) {
            repository.updatePreferences(preferences)
        }
    }

    @Test
    fun `update profile trims fields before saving`() = runBlocking {
        every {
            sessionManager.getAccessToken()
        } returns "access-token"

        coEvery {
            repository.updateProfile(
                username = "NewUser",
                description = "New description",
                avatarNum = 2
            )
        } returns profile.copy(
            username = "NewUser",
            description = "New description",
            avatarNum = 2
        )

        val result = UpdateProfileUseCase(profileManager)(
            username = "  NewUser  ",
            description = "  New description  ",
            avatarNum = 2
        )

        assertEquals("NewUser", result.username)
        assertEquals("New description", result.description)
        assertEquals(2, result.avatarNum)

        coVerify(exactly = 1) {
            repository.updateProfile(
                username = "NewUser",
                description = "New description",
                avatarNum = 2
            )
        }
    }

    @Test
    fun `update profile preserves null fields`() = runBlocking {
        every {
            sessionManager.getAccessToken()
        } returns "access-token"

        coEvery {
            repository.updateProfile(
                username = "NewUser",
                description = null,
                avatarNum = null
            )
        } returns profile.copy(username = "NewUser")

        val result = UpdateProfileUseCase(profileManager)(
            username = "NewUser",
            description = null,
            avatarNum = null
        )

        assertEquals("NewUser", result.username)
        assertEquals("Test description", profile.description)

        coVerify(exactly = 1) {
            repository.updateProfile(
                username = "NewUser",
                description = null,
                avatarNum = null
            )
        }
    }
}
