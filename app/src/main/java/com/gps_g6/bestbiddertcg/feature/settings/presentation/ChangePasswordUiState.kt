package com.gps_g6.bestbiddertcg.feature.settings.presentation

data class ChangePasswordUiState(
    val currentPassword: String = "",
    val newPassword: String = "",
    val confirmPassword: String = "",
    val isSaving: Boolean = false,
    val currentPasswordError: Boolean = false,
    val newPasswordError: Boolean = false,
    val confirmPasswordError: Boolean = false,
    val changeSucceeded: Boolean = false
)