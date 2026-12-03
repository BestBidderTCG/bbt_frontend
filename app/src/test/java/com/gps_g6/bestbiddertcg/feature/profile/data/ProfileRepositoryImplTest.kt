package com.gps_g6.bestbiddertcg.feature.profile.data

import com.gps_g6.bestbiddertcg.feature.card.domain.model.CardCategory
import com.gps_g6.bestbiddertcg.feature.profile.data.remote.ProfileApi
import com.gps_g6.bestbiddertcg.feature.profile.data.remote.dto.AccountDeletionCheckDto
import com.gps_g6.bestbiddertcg.feature.profile.data.remote.dto.AccountDeletionStatusDto
import com.gps_g6.bestbiddertcg.feature.profile.data.remote.dto.PreferencesDto
import com.gps_g6.bestbiddertcg.feature.profile.data.remote.dto.ProfileDto
import com.gps_g6.bestbiddertcg.feature.profile.data.remote.dto.UpdateProfileRequestDto
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Test
import kotlinx.coroutines.runBlocking

class ProfileRepositoryImplTest {

    private val api = mockk<ProfileApi>()
    private val repository = ProfileRepositoryImpl(api)

    private val profileDto = ProfileDto(
        id = "user-1",
        username = "collector",
        email = "collector@example.com",
        description = "Card collector",
        avatarNum = 3,
        createdAt = "2026-01-01T10:00:00"
    )

    @Test
    fun `get current profile maps dto to domain`() = runBlocking {
        coEvery {
            api.getCurrentProfile()
        } returns profileDto

        val result = repository.getCurrentProfile()

        assertEquals(profileDto.id, result.id)
        assertEquals(profileDto.username, result.username)
        assertEquals(profileDto.email, result.email)
        assertEquals(profileDto.description, result.description)
        assertEquals(profileDto.avatarNum, result.avatarNum)
        assertEquals(profileDto.createdAt, result.createdAt)

        coVerify(exactly = 1) {
            api.getCurrentProfile()
        }
    }

    @Test
    fun `get current profile uses default avatar for invalid avatar number`() = runBlocking {
        coEvery {
            api.getCurrentProfile()
        } returns profileDto.copy(avatarNum = 13)

        val result = repository.getCurrentProfile()

        assertEquals(1, result.avatarNum)
    }

    @Test
    fun `get current profile uses default avatar for zero`() = runBlocking {
        coEvery {
            api.getCurrentProfile()
        } returns profileDto.copy(avatarNum = 0)

        val result = repository.getCurrentProfile()

        assertEquals(1, result.avatarNum)
    }

    @Test
    fun `get current profile preserves valid avatar number`() = runBlocking {
        coEvery {
            api.getCurrentProfile()
        } returns profileDto.copy(avatarNum = 12)

        val result = repository.getCurrentProfile()

        assertEquals(12, result.avatarNum)
    }

    @Test
    fun `update profile sends request and maps response`() = runBlocking {
        val request = UpdateProfileRequestDto(
            username = "newcollector",
            description = "New description",
            avatarNum = 5
        )

        val response = profileDto.copy(
            username = "newcollector",
            description = "New description",
            avatarNum = 5
        )

        coEvery {
            api.updateProfile(request)
        } returns response

        val result = repository.updateProfile(
            username = "newcollector",
            description = "New description",
            avatarNum = 5
        )

        assertEquals("newcollector", result.username)
        assertEquals("New description", result.description)
        assertEquals(5, result.avatarNum)

        coVerify(exactly = 1) {
            api.updateProfile(request)
        }
    }

    @Test
    fun `update profile preserves null fields`() = runBlocking {
        val request = UpdateProfileRequestDto(
            username = "newcollector",
            description = null,
            avatarNum = null
        )

        coEvery {
            api.updateProfile(request)
        } returns profileDto.copy(username = "newcollector")

        val result = repository.updateProfile(
            username = "newcollector",
            description = null,
            avatarNum = null
        )

        assertEquals("newcollector", result.username)

        coVerify(exactly = 1) {
            api.updateProfile(request)
        }
    }

    @Test
    fun `check account deletion maps response`() = runBlocking {
        coEvery {
            api.checkAccountDeletion()
        } returns AccountDeletionCheckDto(
            hasActiveAuction = true,
            isWinningAuction = false
        )

        val result = repository.checkAccountDeletion()

        assertEquals(true, result.hasActiveAuction)
        assertEquals(false, result.isWinningAuction)
    }

    @Test
    fun `request account deletion maps response`() = runBlocking {
        coEvery {
            api.requestAccountDeletion()
        } returns AccountDeletionStatusDto(
            status = "PENDING",
            deletionRequestedAt = "2026-01-01T10:00:00",
            scheduledPurgeAt = "2026-01-08T10:00:00"
        )

        val result = repository.requestAccountDeletion()

        assertEquals("PENDING", result.status)
        assertEquals("2026-01-01T10:00:00", result.deletionRequestedAt)
        assertEquals("2026-01-08T10:00:00", result.scheduledPurgeAt)
    }

    @Test
    fun `request account deletion preserves null dates`() = runBlocking {
        coEvery {
            api.requestAccountDeletion()
        } returns AccountDeletionStatusDto(
            status = "PENDING",
            deletionRequestedAt = null,
            scheduledPurgeAt = null
        )

        val result = repository.requestAccountDeletion()

        assertEquals("PENDING", result.status)
        assertEquals(null, result.deletionRequestedAt)
        assertEquals(null, result.scheduledPurgeAt)
    }

    @Test
    fun `get preferences maps enabled categories`() = runBlocking {
        coEvery {
            api.getPreferences()
        } returns PreferencesDto(
            pokemon = true,
            riftbound = false,
            magic = true
        )

        val result = repository.getPreferences()

        assertEquals(
            setOf(CardCategory.POKEMON, CardCategory.MAGIC),
            result
        )
    }

    @Test
    fun `get preferences returns empty set when no category is enabled`() = runBlocking {
        coEvery {
            api.getPreferences()
        } returns PreferencesDto(
            pokemon = false,
            riftbound = false,
            magic = false
        )

        val result = repository.getPreferences()

        assertEquals(emptySet<CardCategory>(), result)
    }

    @Test
    fun `update preferences sends enabled categories`() = runBlocking {
        val preferences = setOf(
            CardCategory.POKEMON,
            CardCategory.RIFTBOUND
        )

        val request = PreferencesDto(
            pokemon = true,
            riftbound = true,
            magic = false
        )

        coEvery {
            api.updatePreferences(request)
        } returns request

        val result = repository.updatePreferences(preferences)

        assertEquals(preferences, result)

        coVerify(exactly = 1) {
            api.updatePreferences(request)
        }
    }

    @Test
    fun `update preferences sends false for missing categories`() = runBlocking {
        val preferences = setOf(CardCategory.MAGIC)

        val request = PreferencesDto(
            pokemon = false,
            riftbound = false,
            magic = true
        )

        coEvery {
            api.updatePreferences(request)
        } returns request

        val result = repository.updatePreferences(preferences)

        assertEquals(preferences, result)
    }
}
