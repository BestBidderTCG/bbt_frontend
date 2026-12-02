package com.gps_g6.bestbiddertcg.feature.settings.domain.usecase

import com.gps_g6.bestbiddertcg.core.auth.SessionManager
import com.gps_g6.bestbiddertcg.feature.profile.domain.repository.ProfileRepository
import com.gps_g6.bestbiddertcg.feature.profile.session.ProfileManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ChangePasswordUseCase(
    private val repository: ProfileRepository,
    private val sessionManager: SessionManager,
    private val profileManager: ProfileManager
) {

    suspend operator fun invoke(
        currentPassword: String,
        newPassword: String
    ) {

        repository.changePassword(
            currentPassword = currentPassword,
            newPassword = newPassword
        )

        withContext(Dispatchers.IO) {
            sessionManager.clearSession()
            profileManager.clearProfile()
        }
    }
}