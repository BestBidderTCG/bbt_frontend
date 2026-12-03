package com.gps_g6.bestbiddertcg.feature.settings.presentation

import android.content.Intent
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.core.app.NotificationManagerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gps_g6.bestbiddertcg.R
import com.gps_g6.bestbiddertcg.core.network.NetworkModule
import com.gps_g6.bestbiddertcg.feature.auth.data.AuthRepositoryImpl
import com.gps_g6.bestbiddertcg.feature.auth.data.remote.AuthApi
import com.gps_g6.bestbiddertcg.feature.auth.domain.usecase.LogoutUseCase
import com.gps_g6.bestbiddertcg.feature.auth.presentation.LogoutViewModel
import com.gps_g6.bestbiddertcg.feature.notification.NotificationModule
import com.gps_g6.bestbiddertcg.feature.profile.di.ProfileModule
import com.gps_g6.bestbiddertcg.feature.wallet.di.WalletModule
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

@Composable
fun SettingsRoute(
    onBackClick: () -> Unit,
    onDeleteAccountClick: () -> Unit,
    onChangePasswordClick: () -> Unit,
    onLogoutSuccess: () -> Unit
) {
    val context = LocalContext.current

    val enableNotificationsError =
        stringResource(R.string.notification_enable_error)

    val disableNotificationsError =
        stringResource(R.string.notification_disable_error)

    val featureUnavailable =
        stringResource(R.string.settings_feature_unavailable)

    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()

    val notificationPreferences = remember(context) {
        NotificationModule.notificationPreferences(context)
    }

    fun systemNotificationsEnabled(): Boolean =
        NotificationManagerCompat.from(context)
            .areNotificationsEnabled()

    var notificationsEnabled by remember {
        mutableStateOf(
            notificationPreferences.isEnabled() &&
                    systemNotificationsEnabled()
        )
    }

    var isUpdatingNotifications by remember {
        mutableStateOf(false)
    }

    fun showMessage(message: String) {
        Toast.makeText(
            context,
            message,
            Toast.LENGTH_SHORT
        ).show()
    }

    fun enableNotifications() {
        if (isUpdatingNotifications) return

        isUpdatingNotifications = true

        scope.launch {
            try {
                NotificationModule.registerDeviceUseCase()
                notificationPreferences.setEnabled(true)
                notificationsEnabled = true
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                showMessage(enableNotificationsError)
            } finally {
                isUpdatingNotifications = false
            }
        }
    }

    val notificationSettingsLauncher =
        rememberLauncherForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) {
            if (systemNotificationsEnabled()) {
                enableNotifications()
            } else {
                notificationsEnabled = false
            }
        }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                notificationsEnabled =
                    notificationPreferences.isEnabled() &&
                            systemNotificationsEnabled()
            }
        }

        lifecycleOwner.lifecycle.addObserver(observer)

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    val factory = remember {
        object : ViewModelProvider.Factory {

            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(
                modelClass: Class<T>
            ): T {
                require(
                    modelClass.isAssignableFrom(
                        LogoutViewModel::class.java
                    )
                )

                val api = NetworkModule.retrofit
                    .create(AuthApi::class.java)

                val repository = AuthRepositoryImpl(api)

                val logoutUseCase = LogoutUseCase(
                    repository = repository,
                    sessionManager = NetworkModule.sessionManager,
                    unregisterDevice = {
                        if (notificationPreferences.isEnabled()) {
                            NotificationModule.unregisterDeviceUseCase()
                        }
                    }
                )

                return LogoutViewModel(logoutUseCase) as T
            }
        }
    }

    val logoutViewModel: LogoutViewModel = viewModel(
        factory = factory
    )

    val logoutState by logoutViewModel.uiState.collectAsState()

    BackHandler(
        enabled = logoutState.isLoading || isUpdatingNotifications
    ) {
        // Prevent leaving Settings while an operation is running.
    }

    // Clear cached profile and wallet data after logout.
    LaunchedEffect(logoutState.isLoggedOut) {
        if (logoutState.isLoggedOut) {
            ProfileModule.profileManager.clearProfile()
            WalletModule.balanceManager.clear()
            onLogoutSuccess()
        }
    }

    // Display logout errors.
    LaunchedEffect(logoutState.errorMessage) {
        logoutState.errorMessage?.let { message ->
            showMessage(message)
        }
    }

    fun showNotAvailable() {
        showMessage(featureUnavailable)
    }

    SettingsScreen(
        notificationsEnabled = notificationsEnabled,
        onNotificationsChange = { enabled ->
            if (!isUpdatingNotifications) {
                if (enabled) {
                    if (systemNotificationsEnabled()) {
                        enableNotifications()
                    } else {
                        val intent = Intent(
                            Settings.ACTION_APP_NOTIFICATION_SETTINGS
                        ).apply {
                            putExtra(
                                Settings.EXTRA_APP_PACKAGE,
                                context.packageName
                            )
                        }

                        notificationSettingsLauncher.launch(intent)
                    }
                } else {
                    isUpdatingNotifications = true

                    scope.launch {
                        try {
                            NotificationModule.unregisterDeviceUseCase()

                            notificationPreferences.setEnabled(false)
                            notificationsEnabled = false
                        } catch (e: CancellationException) {
                            throw e
                        } catch (_: Exception) {
                            showMessage(disableNotificationsError)
                        } finally {
                            isUpdatingNotifications = false
                        }
                    }
                }
            }
        },
        onChangePasswordClick = {
            onChangePasswordClick()
        },
        onPrivacyClick = {
            showNotAvailable()
        },
        onTermsClick = {
            showNotAvailable()
        },
        onLogoutClick = {
            if (!isUpdatingNotifications) {
                logoutViewModel.logout()
            }
        },
        onDeleteAccountClick = {
            if (!logoutState.isLoading && !isUpdatingNotifications) {
                onDeleteAccountClick()
            }
        },
        onBackClick = {
            if (!logoutState.isLoading && !isUpdatingNotifications) {
                onBackClick()
            }
        },
        isLoggingOut = logoutState.isLoading
    )
}