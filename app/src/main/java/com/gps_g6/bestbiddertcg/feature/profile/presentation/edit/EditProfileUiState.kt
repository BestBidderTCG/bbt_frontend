package com.gps_g6.bestbiddertcg.feature.profile.presentation.edit

import com.gps_g6.bestbiddertcg.feature.card.domain.model.CardCategory

data class EditProfileForm(
    val username: String = "",
    val description: String = "",
    val avatarNum: Int? = null,
    val preferences: Set<CardCategory> = emptySet()
) {
    fun normalized() = copy(username = username.trim(), description = description.trim())
}

enum class EditProfileUsernameError { EMPTY, INVALID_FORMAT, TAKEN }

enum class EditProfileError { NO_CONNECTION, LOAD_FAILED, SAVE_FAILED, PREFERENCES_FAILED }

data class EditProfileUiState(
    val form: EditProfileForm = EditProfileForm(),
    val saved: EditProfileForm? = null,
    val isLoading: Boolean = true,
    val loadError: EditProfileError? = null,
    val usernameError: EditProfileUsernameError? = null,
    val isSaving: Boolean = false,
    val saveError: EditProfileError? = null,
    val isSaved: Boolean = false
) {
    val hasUnsavedChanges: Boolean
        get() = saved != null && form.normalized() != saved

    val canSave: Boolean
        get() = hasUnsavedChanges && !isSaving && !isLoading
}