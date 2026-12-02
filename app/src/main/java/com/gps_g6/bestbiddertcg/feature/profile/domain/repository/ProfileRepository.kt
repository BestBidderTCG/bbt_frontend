package com.gps_g6.bestbiddertcg.feature.profile.domain.repository

import com.gps_g6.bestbiddertcg.feature.card.domain.model.CardCategory
import com.gps_g6.bestbiddertcg.feature.profile.domain.model.AccountDeletionCheck
import com.gps_g6.bestbiddertcg.feature.profile.domain.model.AccountDeletionStatus
import com.gps_g6.bestbiddertcg.feature.profile.domain.model.Profile

interface ProfileRepository {

    suspend fun getCurrentProfile(): Profile

    suspend fun updateProfile(
        username: String?,
        description: String?,
        avatarNum: Int?
    ): Profile

    suspend fun checkAccountDeletion(): AccountDeletionCheck

    suspend fun requestAccountDeletion(): AccountDeletionStatus

    suspend fun getPreferences(): Set<CardCategory>
    suspend fun updatePreferences(preferences: Set<CardCategory>): Set<CardCategory>

    suspend fun changePassword(currentPassword: String, newPassword: String)
}
