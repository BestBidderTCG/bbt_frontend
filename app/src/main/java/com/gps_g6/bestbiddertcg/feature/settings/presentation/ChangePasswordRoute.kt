package com.gps_g6.bestbiddertcg.feature.settings.presentation

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.runtime.remember
import com.gps_g6.bestbiddertcg.R
import com.gps_g6.bestbiddertcg.core.network.NetworkModule
import com.gps_g6.bestbiddertcg.feature.profile.di.ProfileModule
import com.gps_g6.bestbiddertcg.feature.settings.domain.usecase.ChangePasswordUseCase

@Composable
fun ChangePasswordRoute(
    onBackClick: () -> Unit,
    onChangeSucceeded: () -> Unit
) {
    val context = LocalContext.current

    val factory = remember {
        object : ViewModelProvider.Factory {

            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(
                modelClass: Class<T>
            ): T {
                require(
                    modelClass.isAssignableFrom(
                        ChangePasswordViewModel::class.java
                    )
                )

                val useCase = ChangePasswordUseCase(
                    repository = ProfileModule.profileRepository,
                    sessionManager = NetworkModule.sessionManager,
                    profileManager = ProfileModule.profileManager
                )

                return ChangePasswordViewModel(useCase) as T
            }
        }
    }

    val changePasswordViewModel: ChangePasswordViewModel = viewModel(
        factory = factory
    )

    val state by changePasswordViewModel.uiState.collectAsState()

    BackHandler(enabled = state.isSaving) {
        // Prevent leaving while the password is being changed.
    }

    LaunchedEffect(state.changeSucceeded) {
        if (state.changeSucceeded) {
            onChangeSucceeded()
        }
    }

    ChangePasswordScreen(
        currentPassword = state.currentPassword,
        onCurrentPasswordChange = {
            changePasswordViewModel.onCurrentPasswordChange(it)
        },
        newPassword = state.newPassword,
        onNewPasswordChange = {
            changePasswordViewModel.onNewPasswordChange(it)
        },
        confirmPassword = state.confirmPassword,
        onConfirmPasswordChange = {
            changePasswordViewModel.onConfirmPasswordChange(it)
        },
        onSaveClick = {
            changePasswordViewModel.save()
        },
        onBackClick = {
            if (!state.isSaving) {
                onBackClick()
            }
        },
        isSaving = state.isSaving,
        currentPasswordError = state.currentPasswordError,
        newPasswordError = state.newPasswordError,
        confirmPasswordError = state.confirmPasswordError
    )
}