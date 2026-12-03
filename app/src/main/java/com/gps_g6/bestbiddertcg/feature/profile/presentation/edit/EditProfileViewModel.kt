package com.gps_g6.bestbiddertcg.feature.profile.presentation.edit

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gps_g6.bestbiddertcg.feature.card.domain.model.CardCategory
import com.gps_g6.bestbiddertcg.feature.profile.domain.usecase.GetPreferencesUseCase
import com.gps_g6.bestbiddertcg.feature.profile.domain.usecase.UpdatePreferencesUseCase
import com.gps_g6.bestbiddertcg.feature.profile.domain.usecase.UpdateProfileUseCase
import com.gps_g6.bestbiddertcg.feature.profile.domain.validation.ProfileValidator
import com.gps_g6.bestbiddertcg.feature.profile.domain.validation.UsernameValidation
import com.gps_g6.bestbiddertcg.feature.profile.session.ProfileManager
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

class EditProfileViewModel(
    private val profileManager: ProfileManager,
    private val getPreferences: GetPreferencesUseCase,
    private val updateProfile: UpdateProfileUseCase,
    private val updatePreferences: UpdatePreferencesUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(EditProfileUiState())
    val uiState = _uiState.asStateFlow()

    private var loadInProgress = false

    init { load() }

    fun load() {
        if (loadInProgress) return
        loadInProgress = true
        _uiState.update { it.copy(isLoading = true, loadError = null) }

        viewModelScope.launch {
            try {
                val profile = profileManager.loadProfile()
                val preferences = getPreferences()
                val snapshot = EditProfileForm(
                    username = profile.username,
                    description = profile.description.orEmpty(),
                    avatarNum = profile.avatarNum,
                    preferences = preferences
                )
                _uiState.update {
                    it.copy(form = snapshot, saved = snapshot, isLoading = false)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: IOException) {
                _uiState.update {
                    it.copy(isLoading = false, loadError = EditProfileError.NO_CONNECTION)
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isLoading = false, loadError = EditProfileError.LOAD_FAILED)
                }
            } finally {
                loadInProgress = false
            }
        }
    }

    private fun edit(transform: (EditProfileForm) -> EditProfileForm) {
        _uiState.update {
            if (it.isSaving || it.isLoading) it
            else it.copy(
                form = transform(it.form),
                usernameError = null,
                saveError = null
            )
        }
    }

    fun onUsernameChange(value: String) =
        edit { it.copy(username = value.take(ProfileValidator.USERNAME_MAX_LENGTH)) }

    fun onDescriptionChange(value: String) =
        edit { it.copy(description = value.take(ProfileValidator.DESCRIPTION_MAX_LENGTH)) }

    fun onAvatarSelected(avatarNum: Int) {
        require(avatarNum in 1..12)
        edit { it.copy(avatarNum = avatarNum) }
    }

    fun onPreferenceToggle(category: CardCategory) = edit {
        it.copy(
            preferences = if (category in it.preferences) it.preferences - category
            else it.preferences + category
        )
    }

    fun save() {
        val state = _uiState.value
        val saved = state.saved ?: return
        if (!state.canSave) return

        val form = state.form.normalized()

        val validationError = when (ProfileValidator.validateUsername(form.username)) {
            UsernameValidation.VALID -> null
            UsernameValidation.EMPTY -> EditProfileUsernameError.EMPTY
            UsernameValidation.INVALID_FORMAT -> EditProfileUsernameError.INVALID_FORMAT
        }
        if (validationError != null) {
            _uiState.update { it.copy(usernameError = validationError) }
            return
        }

        val profileChanged = form.username != saved.username ||
                form.description != saved.description ||
                form.avatarNum != saved.avatarNum
        val preferencesChanged = form.preferences != saved.preferences

        _uiState.update { it.copy(isSaving = true, saveError = null, usernameError = null) }

        viewModelScope.launch {
            var persisted = saved
            var usernameError: EditProfileUsernameError? = null
            var error: EditProfileError? = null

            if (profileChanged) {
                try {
                    val profile = updateProfile(
                        username = form.username.takeIf { it != saved.username },
                        description = form.description.takeIf { it != saved.description },
                        avatarNum = form.avatarNum.takeIf { it != saved.avatarNum }
                    )
                    persisted = persisted.copy(
                        username = profile.username,
                        description = profile.description.orEmpty(),
                        avatarNum = profile.avatarNum
                    )
                } catch (e: CancellationException) {
                    throw e
                } catch (e: HttpException) {
                    if (e.code() == 409) usernameError = EditProfileUsernameError.TAKEN
                    else error = EditProfileError.SAVE_FAILED
                } catch (e: IOException) {
                    error = EditProfileError.NO_CONNECTION
                } catch (e: Exception) {
                    error = EditProfileError.SAVE_FAILED
                }
            }

            if (error == null && usernameError == null && preferencesChanged) {
                try {
                    persisted = persisted.copy(preferences = updatePreferences(form.preferences))
                } catch (e: CancellationException) {
                    throw e
                } catch (e: IOException) {
                    error = EditProfileError.NO_CONNECTION
                } catch (e: Exception) {
                    error = if (profileChanged) EditProfileError.PREFERENCES_FAILED
                    else EditProfileError.SAVE_FAILED
                }
            }

            val success = error == null && usernameError == null
            _uiState.update {
                it.copy(
                    saved = persisted,                      // un reintento solo reenvía lo pendiente
                    form = if (success) persisted else it.form,
                    isSaving = false,
                    usernameError = usernameError,
                    saveError = error,
                    isSaved = success
                )
            }
        }
    }
}