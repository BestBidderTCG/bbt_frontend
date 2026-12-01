package com.gps_g6.bestbiddertcg.feature.profile.presentation.edit

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gps_g6.bestbiddertcg.R
import com.gps_g6.bestbiddertcg.feature.profile.di.ProfileModule
import com.gps_g6.bestbiddertcg.feature.profile.presentation.AvatarSelectionScreen

@Composable
fun EditProfileRoute(
    onBackClick: () -> Unit,
    onSaved: () -> Unit
) {
    val factory = remember {
        object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                require(modelClass.isAssignableFrom(EditProfileViewModel::class.java))

                return EditProfileViewModel(
                    profileManager = ProfileModule.profileManager,
                    getPreferences = ProfileModule.getPreferencesUseCase,
                    updateProfile = ProfileModule.updateProfileUseCase,
                    updatePreferences = ProfileModule.updatePreferencesUseCase
                ) as T
            }
        }
    }

    val viewModel: EditProfileViewModel = viewModel(factory = factory)
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    var showAvatarPicker by rememberSaveable { mutableStateOf(false) }
    var pendingAvatar by rememberSaveable { mutableStateOf<Int?>(null) }

    LaunchedEffect(state.isSaved) {
        if (state.isSaved) {
            Toast.makeText(
                context,
                R.string.edit_profile_saved,
                Toast.LENGTH_SHORT
            ).show()
            onSaved()
        }
    }

    BackHandler(enabled = state.isSaving) {}

    when {
        showAvatarPicker -> {
            BackHandler {
                showAvatarPicker = false
            }

            AvatarSelectionScreen(
                selectedAvatar = pendingAvatar,
                onAvatarSelected = { pendingAvatar = it },
                onConfirmClick = {
                    pendingAvatar?.let(viewModel::onAvatarSelected)
                    showAvatarPicker = false
                },
                onBackClick = {
                    showAvatarPicker = false
                }
            )
        }

        state.isLoading -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }

        state.loadError != null -> {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(state.loadError!!.message())

                Spacer(modifier = Modifier.height(16.dp))

                Button(onClick = viewModel::load) {
                    Text(stringResource(R.string.common_retry))
                }

                TextButton(onClick = onBackClick) {
                    Text(stringResource(R.string.common_back))
                }
            }
        }

        else -> {
            EditProfileScreen(
                username = state.form.username,
                onUsernameChange = viewModel::onUsernameChange,
                description = state.form.description,
                onDescriptionChange = viewModel::onDescriptionChange,
                avatarNum = state.form.avatarNum,
                onAvatarClick = {
                    pendingAvatar = state.form.avatarNum
                    showAvatarPicker = true
                },
                selectedPreferences = state.form.preferences,
                onPreferenceToggle = viewModel::onPreferenceToggle,
                onSaveClick = viewModel::save,
                onBackClick = onBackClick,
                hasUnsavedChanges = state.hasUnsavedChanges,
                isSaving = state.isSaving,
                usernameError = state.usernameError,
                errorMessage = state.saveError?.message()
            )
        }
    }
}

@Composable
private fun EditProfileError.message(): String = stringResource(
    when (this) {
        EditProfileError.NO_CONNECTION ->
            R.string.edit_profile_error_no_connection

        EditProfileError.LOAD_FAILED ->
            R.string.edit_profile_error_load_failed

        EditProfileError.SAVE_FAILED ->
            R.string.edit_profile_error_save_failed

        EditProfileError.PREFERENCES_FAILED ->
            R.string.edit_profile_error_preferences_failed
    }
)
