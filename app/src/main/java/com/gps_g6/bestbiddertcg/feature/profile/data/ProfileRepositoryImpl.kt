package com.gps_g6.bestbiddertcg.feature.profile.data

import com.gps_g6.bestbiddertcg.feature.card.domain.model.CardCategory
import com.gps_g6.bestbiddertcg.feature.profile.data.remote.ProfileApi
import com.gps_g6.bestbiddertcg.feature.profile.data.remote.dto.PreferencesDto
import com.gps_g6.bestbiddertcg.feature.profile.data.remote.dto.ProfileDto
import com.gps_g6.bestbiddertcg.feature.profile.data.remote.dto.UpdateProfileRequestDto
import com.gps_g6.bestbiddertcg.feature.profile.domain.model.AccountDeletionCheck
import com.gps_g6.bestbiddertcg.feature.profile.domain.model.AccountDeletionStatus
import com.gps_g6.bestbiddertcg.feature.profile.domain.model.Profile
import com.gps_g6.bestbiddertcg.feature.profile.domain.repository.ProfileRepository
import com.gps_g6.bestbiddertcg.feature.settings.data.remote.dto.ChangePasswordRequestDto

class ProfileRepositoryImpl(
    private val api: ProfileApi
) : ProfileRepository {

    override suspend fun getCurrentProfile(): Profile {
        return api.getCurrentProfile().toDomain()
    }

    override suspend fun updateProfile(
        username: String?,
        description: String?,
        avatarNum: Int?
    ): Profile {
        return api.updateProfile(
            UpdateProfileRequestDto(
                username = username,
                description = description,
                avatarNum = avatarNum
            )
        ).toDomain()
    }

    override suspend fun checkAccountDeletion(): AccountDeletionCheck {
        val response = api.checkAccountDeletion()

        return AccountDeletionCheck(
            hasActiveAuction = response.hasActiveAuction,
            isWinningAuction = response.isWinningAuction
        )
    }

    override suspend fun requestAccountDeletion(): AccountDeletionStatus {
        val response = api.requestAccountDeletion()

        return AccountDeletionStatus(
            status = response.status,
            deletionRequestedAt = response.deletionRequestedAt,
            scheduledPurgeAt = response.scheduledPurgeAt
        )
    }

    override suspend fun getPreferences(): Set<CardCategory> =
        api.getPreferences().toDomain()

    override suspend fun updatePreferences(
        preferences: Set<CardCategory>
    ): Set<CardCategory> = api.updatePreferences(
        PreferencesDto(
            pokemon = CardCategory.POKEMON in preferences,
            riftbound = CardCategory.RIFTBOUND in preferences,
            magic = CardCategory.MAGIC in preferences
        )
    ).toDomain()

    override suspend fun changePassword(
        currentPassword: String,
        newPassword: String
    ) {
        api.changePassword(
            ChangePasswordRequestDto(
                currentPassword = currentPassword,
                newPassword = newPassword
            )
        )
    }

    private fun PreferencesDto.toDomain(): Set<CardCategory> = buildSet {
        if (pokemon) add(CardCategory.POKEMON)
        if (riftbound) add(CardCategory.RIFTBOUND)
        if (magic) add(CardCategory.MAGIC)
    }

    private fun ProfileDto.toDomain(): Profile {
        return Profile(
            id = id,
            username = username,
            email = email,
            description = description,
            avatarNum = avatarNum?.takeIf { it in 1..12 } ?: 1,
            createdAt = createdAt
        )
    }

}
