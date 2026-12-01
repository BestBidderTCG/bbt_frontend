package com.gps_g6.bestbiddertcg.feature.profile.domain.validation

import com.gps_g6.bestbiddertcg.feature.auth.domain.validation.AuthValidator

enum class UsernameValidation { VALID, EMPTY, INVALID_FORMAT }

object ProfileValidator {
    const val USERNAME_MAX_LENGTH = 50
    const val DESCRIPTION_MAX_LENGTH = 500

    fun validateUsername(raw: String): UsernameValidation {
        val username = raw.trim()
        return when {
            username.isEmpty() -> UsernameValidation.EMPTY
            !AuthValidator.isValidUsername(username) -> UsernameValidation.INVALID_FORMAT
            else -> UsernameValidation.VALID
        }
    }
}