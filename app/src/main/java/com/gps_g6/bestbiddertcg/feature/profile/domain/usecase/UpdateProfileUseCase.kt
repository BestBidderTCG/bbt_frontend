package com.gps_g6.bestbiddertcg.feature.profile.domain.usecase

import com.gps_g6.bestbiddertcg.feature.profile.domain.model.Profile
import com.gps_g6.bestbiddertcg.feature.profile.session.ProfileManager

class UpdateProfileUseCase(private val profileManager: ProfileManager) {
    suspend operator fun invoke(
        username: String?,
        description: String?,
        avatarNum: Int?
    ): Profile = profileManager.updateProfile(
        username = username?.trim(),
        description = description?.trim(),
        avatarNum = avatarNum
    )
}