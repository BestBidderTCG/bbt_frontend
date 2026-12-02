package com.gps_g6.bestbiddertcg.feature.settings.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gps_g6.bestbiddertcg.feature.settings.domain.usecase.ChangePasswordUseCase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

class ChangePasswordViewModel(
    private val changePassword: ChangePasswordUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        ChangePasswordUiState()
    )

    val uiState = _uiState.asStateFlow()

    fun onCurrentPasswordChange(value: String) {
        if (_uiState.value.isSaving) return

        _uiState.value = _uiState.value.copy(
            currentPassword = value,
            currentPasswordError = false
        )
    }

    fun onNewPasswordChange(value: String) {
        if (_uiState.value.isSaving) return

        _uiState.value = _uiState.value.copy(
            newPassword = value,
            newPasswordError = false,
            confirmPasswordError = false
        )
    }

    fun onConfirmPasswordChange(value: String) {
        if (_uiState.value.isSaving) return

        _uiState.value = _uiState.value.copy(
            confirmPassword = value,
            confirmPasswordError = false
        )
    }

    fun save() {
        val currentState = _uiState.value

        if (currentState.isSaving || currentState.changeSucceeded) {
            return
        }

        val currentPasswordError =
            currentState.currentPassword.isBlank()

        val newPasswordError =
            currentState.newPassword.length !in 6..50

        val confirmPasswordError =
            currentState.confirmPassword != currentState.newPassword ||
                    currentState.confirmPassword.isBlank()

        if (
            currentPasswordError ||
            newPasswordError ||
            confirmPasswordError
        ) {
            _uiState.value = currentState.copy(
                currentPasswordError = currentPasswordError,
                newPasswordError = newPasswordError,
                confirmPasswordError = confirmPasswordError
            )
            return
        }

        _uiState.value = currentState.copy(
            isSaving = true,
            currentPasswordError = false,
            newPasswordError = false,
            confirmPasswordError = false
        )

        viewModelScope.launch {
            try {
                changePassword(
                    currentPassword = currentState.currentPassword,
                    newPassword = currentState.newPassword
                )

                _uiState.value = _uiState.value.copy(
                    isSaving = false,
                    changeSucceeded = true
                )

            } catch (e: CancellationException) {
                throw e

            } catch (e: HttpException) {
                _uiState.value = _uiState.value.copy(
                    isSaving = false,
                    currentPasswordError = e.code() == 401
                )

            } catch (e: IOException) {
                _uiState.value = _uiState.value.copy(
                    isSaving = false
                )

            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isSaving = false
                )
            }
        }
    }
}