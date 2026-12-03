package com.gps_g6.bestbiddertcg.app.navigation

import android.util.Log
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.NavType
import androidx.navigation.navArgument
import androidx.navigation.NavGraph.Companion.findStartDestination
import com.gps_g6.bestbiddertcg.app.BestBidderApp
import com.gps_g6.bestbiddertcg.core.network.NetworkModule
import com.gps_g6.bestbiddertcg.feature.auth.data.AuthRepositoryImpl
import com.gps_g6.bestbiddertcg.feature.auth.data.remote.AuthApi
import com.gps_g6.bestbiddertcg.feature.auth.domain.usecase.RefreshSessionUseCase
import com.gps_g6.bestbiddertcg.feature.auth.domain.usecase.RestoreSessionUseCase
import com.gps_g6.bestbiddertcg.feature.auth.presentation.*
import com.gps_g6.bestbiddertcg.feature.profile.di.ProfileModule
import com.gps_g6.bestbiddertcg.feature.card.presentation.edit.EditCardRoute
import com.gps_g6.bestbiddertcg.feature.card.presentation.details.MyCardDetailsRoute
import com.gps_g6.bestbiddertcg.feature.notification.NotificationModule
import com.gps_g6.bestbiddertcg.feature.notification.domain.model.NotificationDestination
import com.gps_g6.bestbiddertcg.feature.profile.domain.usecase.ProfileSetupUseCase
import com.gps_g6.bestbiddertcg.feature.profile.presentation.*
import com.gps_g6.bestbiddertcg.feature.profile.presentation.edit.EditProfileRoute
import com.gps_g6.bestbiddertcg.feature.wallet.presentation.WalletRoute
import com.gps_g6.bestbiddertcg.feature.realtime.RealtimeModule
import com.gps_g6.bestbiddertcg.feature.realtime.domain.model.RealtimeEvent
import com.gps_g6.bestbiddertcg.feature.realtime.presentation.RealtimeInvalidationTracker
import com.gps_g6.bestbiddertcg.feature.settings.presentation.DeleteAccountRequestedScreen
import com.gps_g6.bestbiddertcg.feature.settings.presentation.ChangePasswordRoute
import com.gps_g6.bestbiddertcg.feature.settings.presentation.DeleteAccountRoute
import com.gps_g6.bestbiddertcg.feature.settings.presentation.SettingsRoute
import com.gps_g6.bestbiddertcg.feature.auction.presentation.create.CreateAuctionRoute
import com.gps_g6.bestbiddertcg.feature.realtime.domain.model.RealtimeEventType
import com.gps_g6.bestbiddertcg.feature.settings.presentation.PrivacyPolicyScreen
import com.gps_g6.bestbiddertcg.feature.settings.presentation.TermsAndConditionsScreen
import com.gps_g6.bestbiddertcg.feature.wallet.di.WalletModule
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.launch

/**
 * Coordinates navigation between authentication,
 * profile creation and the main application.
 */
@Composable
fun AppNavigation(
    notificationDestination: NotificationDestination? = null,
    onNotificationHandled: () -> Unit = {},
    onRequestNotificationPermission: () -> Unit = {}
) {
    val navController = rememberNavController()

    var pendingAuctionId by remember {
        mutableStateOf<String?>(null)
    }

    val realtimeEvents = remember {
        MutableSharedFlow<RealtimeEvent>(
            extraBufferCapacity = 64
        )
    }

    val context = LocalContext.current

    val lifecycleOwner = LocalLifecycleOwner.current

    val registerFactory = remember {
        object : ViewModelProvider.Factory {

            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(
                modelClass: Class<T>
            ): T {
                require(
                    modelClass.isAssignableFrom(
                        RegisterViewModel::class.java
                    )
                )

                val api = NetworkModule.retrofit
                    .create(AuthApi::class.java)

                val repository = AuthRepositoryImpl(api)

                val profileSetupUseCase = ProfileSetupUseCase(
                    profileManager = ProfileModule.profileManager
                )

                return RegisterViewModel(
                    repository = repository,
                    sessionManager = NetworkModule.sessionManager,
                    saveProfile = { description, avatarNum ->
                        profileSetupUseCase(
                            description = description,
                            avatarNum = avatarNum
                        )
                    },
                    savePreferences = { preferences ->
                        ProfileModule.profileRepository.updatePreferences(preferences)
                    }
                ) as T

            }
        }
    }

    val registerViewModel: RegisterViewModel = viewModel(
        factory = registerFactory
    )

    val registerState by registerViewModel.uiState.collectAsState()

    val startupFactory = remember {
        object : ViewModelProvider.Factory {

            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(
                modelClass: Class<T>
            ): T {
                require(
                    modelClass.isAssignableFrom(
                        StartupViewModel::class.java
                    )
                )

                val api = NetworkModule.retrofit
                    .create(AuthApi::class.java)

                val repository = AuthRepositoryImpl(api)

                val refreshSession = RefreshSessionUseCase(
                    repository = repository,
                    sessionManager = NetworkModule.sessionManager
                )

                val restoreSession = RestoreSessionUseCase(
                    sessionManager = NetworkModule.sessionManager,
                    refreshSession = refreshSession
                )

                return StartupViewModel(
                    restoreSession = restoreSession,
                    sessionManager = NetworkModule.sessionManager
                ) as T
            }
        }
    }

    val startupViewModel: StartupViewModel = viewModel(
        factory = startupFactory
    )

    val startupState by startupViewModel.uiState.collectAsState()

    fun enterMainApp() {
        if (!NetworkModule.sessionManager.isAuthenticated()) {
            return
        }

        navController.navigate(AppDestination.MAIN.route) {
            popUpTo(AppDestination.WELCOME.route) {
                inclusive = true
            }
            launchSingleTop = true
        }
    }


    when (val state = startupState) {

        StartupUiState.Checking -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
            return
        }

        is StartupUiState.ConnectionError -> {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(text = state.message)

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = startupViewModel::checkSession
                ) {
                    Text("Reintentar")
                }

                TextButton(
                    onClick = startupViewModel::discardSessionAndContinue
                ) {
                    Text("Cerrar sesión")
                }
            }
            return
        }

        StartupUiState.Authenticated,
        StartupUiState.Unauthenticated -> Unit
    }

    val sessionTokens by NetworkModule.sessionManager.session.collectAsState()

    /**
     * Sincroniza el saldo con el estado de autenticación.
     *
     * Carga el saldo inicial al autenticarse y elimina el valor
     * almacenado al cerrar sesión.
     */
    LaunchedEffect(sessionTokens != null) {
        if (sessionTokens == null) {
            WalletModule.balanceManager.clear()
            return@LaunchedEffect
        }

        try {
            WalletModule.balanceManager.refresh()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(
                "BestBidderWallet",
                "Error al cargar el saldo inicial",
                e
            )
        }
    }

    /**
     * Registra el dispositivo al establecer una sesión autenticada.
     *
     * Las renovaciones de tokens y la navegación entre pantallas
     * no provocan registros adicionales.
     */
    LaunchedEffect(sessionTokens != null) {
        if (sessionTokens == null) {
            return@LaunchedEffect
        }

        val preferences =
            NotificationModule.notificationPreferences(context)

        if (!preferences.isEnabled()) {
            return@LaunchedEffect
        }

        onRequestNotificationPermission()

        try {
            NotificationModule.registerDeviceUseCase()

            Log.d(
                "BestBidderFCM",
                "Dispositivo registrado correctamente en FCM"
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(
                "BestBidderFCM",
                "No se ha podido registrar el dispositivo en FCM",
                e
            )
        }
    }

    val connectionGeneration by
    RealtimeModule.repository.connectionGeneration.collectAsState()

    val invalidations = remember(sessionTokens != null) {
        RealtimeInvalidationTracker()
    }

    val authenticatedSessionGeneration =
        if (sessionTokens != null) {
            NetworkModule.sessionManager.getSessionGeneration()
        } else {
            null
        }

    LaunchedEffect(
        authenticatedSessionGeneration,
        lifecycleOwner
    ) {
        if (sessionTokens == null) {
            Log.d(
                "BestBidderSSE",
                "No active session; SSE disabled"
            )
            return@LaunchedEffect
        }

        lifecycleOwner.lifecycle.repeatOnLifecycle(
            Lifecycle.State.STARTED
        ) {
            Log.d(
                "BestBidderSSE",
                "Starting SSE observation"
            )

            try {
                RealtimeModule.repository.observeEvents().collect { event ->
                    Log.d(
                        "BestBidderSSE",
                        "Received ${event.type}: ${event.data}"
                    )

                    invalidations.onEvent(event.type)

                    if (event.type == RealtimeEventType.BALANCE_CHANGED) {
                        /**
                         * Actualiza el saldo y las pujas propias cuando
                         * el servidor notifica un cambio externo.
                         */
                        ProfileModule.invalidateBids()

                        launch {
                            WalletModule.balanceManager.refresh()
                        }
                    }

                    realtimeEvents.emit(event)
                }
            } finally {
                Log.d(
                    "BestBidderSSE",
                    "SSE observation stopped"
                )
            }
        }
    }

    var lastObservedConnectionGeneration by remember(invalidations) {
        mutableLongStateOf(connectionGeneration)
    }

    var initialConnectionPending by remember(invalidations) {
        mutableStateOf(true)
    }

    /**
     * Gestiona las invalidaciones tras conexiones SSE.
     *
     * Ignora la primera conexión de la sesión, ya que las pantallas
     * realizan sus propias cargas iniciales. Las reconexiones
     * posteriores invalidan los datos para recuperar los cambios
     * que pudieran haberse producido durante la desconexión.
     */
    LaunchedEffect(connectionGeneration, invalidations) {
        if (
            sessionTokens == null ||
            connectionGeneration <= lastObservedConnectionGeneration
        ) {
            return@LaunchedEffect
        }

        lastObservedConnectionGeneration = connectionGeneration

        if (initialConnectionPending) {
            initialConnectionPending = false

            Log.d(
                "BestBidderSSE",
                "Primera conexión SSE de la sesión; sin invalidación"
            )

            return@LaunchedEffect
        }

        invalidations.invalidateAll()

        Log.d(
            "BestBidderSSE",
            "Datos invalidados tras reconexión SSE: $connectionGeneration"
        )
    }

    val initialDestination = when (startupState) {
        StartupUiState.Authenticated -> AppDestination.MAIN.route
        else -> AppDestination.WELCOME.route
    }

    LaunchedEffect(notificationDestination, startupState) {
        if (
            notificationDestination != null &&
            NetworkModule.sessionManager.isAuthenticated() &&
            navController.currentDestination?.route != AppDestination.MAIN.route
        ) {
            navController.navigate(AppDestination.MAIN.route) {
                popUpTo(AppDestination.MAIN.route) {
                    inclusive = false
                }
                launchSingleTop = true
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = initialDestination
    ) {

        // Welcome
        composable(AppDestination.WELCOME.route) {
            WelcomeScreen(
                onLoginClick = {
                    navController.navigate(
                        AppDestination.LOGIN.route
                    )
                },
                onRegisterClick = {
                    navController.navigate(
                        AppDestination.REGISTER.route
                    )
                }
            )
        }

        // Login
        composable(AppDestination.LOGIN.route) {
            LoginRoute(
                onLoginSuccess = {
                    enterMainApp()
                },
                onRegisterClick = {
                    navController.navigate(
                        AppDestination.REGISTER.route
                    )
                },
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }


        // Register
        composable(AppDestination.REGISTER.route) {
            RegisterScreen(
                email = registerState.email,
                onEmailChange = registerViewModel::onEmailChange,

                password = registerState.password,
                onPasswordChange = registerViewModel::onPasswordChange,

                confirmPassword = registerState.confirmPassword,
                onConfirmPasswordChange =
                    registerViewModel::onConfirmPasswordChange,

                onContinueClick = {
                    registerViewModel.continueWithEmail {
                        navController.navigate(
                            AppDestination.CREATE_PROFILE.route
                        )
                    }
                },

                onLoginClick = {
                    navController.navigate(
                        AppDestination.LOGIN.route
                    ) {
                        popUpTo(AppDestination.WELCOME.route)
                        launchSingleTop = true
                    }
                },

                onBackClick = {
                    navController.popBackStack()
                },

                emailError = registerState.emailError,
                passwordError = registerState.passwordError,
                confirmPasswordError = registerState.confirmPasswordError,
                emailAvailabilityError = registerState.emailAvailabilityError,
                isCheckingAvailability = registerState.isCheckingAvailability,

                termsAccepted = registerState.termsAccepted,
                termsError = registerState.termsError,
                onTermsAcceptedChange = registerViewModel::onTermsAcceptedChange,

                onTermsClick = {
                    navController.navigate(
                        AppDestination.TERMS_AND_CONDITIONS.route
                    )
                },

                onPrivacyClick = {
                    navController.navigate(
                        AppDestination.PRIVACY_POLICY.route
                    )
                },

            )
        }

        // Create profile - Step 1
        composable(AppDestination.CREATE_PROFILE.route) {
            CreateProfileScreen(
                username = registerState.username,
                onUsernameChange = registerViewModel::onUsernameChange,

                description = registerState.description,
                onDescriptionChange =
                    registerViewModel::onDescriptionChange,

                avatarNum = registerState.avatarNum,

                onAvatarClick = {
                    navController.navigate(
                        AppDestination.AVATAR_SELECTION.route
                    )
                },

                onContinueClick = {
                    registerViewModel.continueWithUsername {
                        navController.navigate(
                            AppDestination.PREFERENCES.route
                        )
                    }
                },

                onBackClick = {
                    navController.popBackStack()
                },

                usernameError = registerState.usernameError,
                usernameAvailabilityError = registerState.usernameAvailabilityError,
                isCheckingAvailability = registerState.isCheckingAvailability

            )
        }

        // Avatar selection
        composable(AppDestination.AVATAR_SELECTION.route) {
            AvatarSelectionScreen(
                selectedAvatar = registerState.avatarNum,

                onAvatarSelected =
                    registerViewModel::onAvatarSelected,

                onConfirmClick = {
                    navController.popBackStack()
                },

                onBackClick = {
                    navController.popBackStack()
                }
            )
        }

        // Preferences - Step 2
        composable(AppDestination.PREFERENCES.route) {

            BackHandler(enabled = registerState.isLoading) {
                // Bloquear la navegación solo durante la operación
            }

            LaunchedEffect(registerState.isRegistered) {
                if (registerState.isRegistered) {
                    enterMainApp()
                    registerViewModel.clearRegistration()
                }
            }

            PreferencesScreen(
                selectedPreferences = registerState.selectedPreferences,

                onPreferenceToggle =
                    registerViewModel::onPreferenceToggle,

                onFinishClick = {
                    registerViewModel.registerAndLogin()
                },

                onBackClick = {
                    if (!registerState.isLoading) {
                        navController.popBackStack()
                    }
                },

                isLoading = registerState.isLoading,
                errorMessage = registerState.errorMessage
            )
        }

        // Main application
        composable(AppDestination.MAIN.route) {

            BestBidderApp(
                invalidations = invalidations,
                connectionGeneration = connectionGeneration,
                realtimeEvents = realtimeEvents,
                notificationDestination = notificationDestination,
                onNotificationHandled = onNotificationHandled,
                pendingAuctionId = pendingAuctionId,
                onPendingAuctionHandled = {
                    pendingAuctionId = null
                },
                onCardClick = { cardId ->
                    navController.navigate("card_details/$cardId") {
                        launchSingleTop = true
                    }
                },
                onSettingsClick = {
                    navController.navigate(AppDestination.SETTINGS.route) {
                        launchSingleTop = true
                    }
                },
                onEditProfileClick = {
                    navController.navigate(AppDestination.EDIT_PROFILE.route) {
                        launchSingleTop = true
                    }
                },
                onWalletClick = {
                    navController.navigate(AppDestination.WALLET.route) {
                        launchSingleTop = true
                    }
                }
            )
        }

        // Edit profile
        composable(AppDestination.EDIT_PROFILE.route) {
            EditProfileRoute(
                onBackClick = {
                    navController.popBackStack()
                },
                onSaved = {
                    navController.popBackStack()
                }
            )
        }

        // Wallet
        composable(AppDestination.WALLET.route) {
            WalletRoute(
                onBackClick = {
                    navController.popBackStack()
                },
                onAddBalanceClick = {},
                onAddCardClick = {},
                onEditCardClick = {}
            )
        }

        // Own card details
        composable(
            route = "card_details/{cardId}",
            arguments = listOf(
                navArgument("cardId") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val cardId = requireNotNull(
                backStackEntry.arguments?.getString("cardId")
            )

            val cardUpdated by backStackEntry.savedStateHandle
                .getStateFlow("card_updated", false)
                .collectAsState()

            MyCardDetailsRoute(
                cardId = cardId,
                cardUpdated = cardUpdated,
                onCardUpdateHandled = {
                    backStackEntry.savedStateHandle["card_updated"] = false
                },
                onBackClick = {
                    navController.popBackStack()
                },
                onAuctionClick = { auctionId ->
                    pendingAuctionId = auctionId
                    navController.popBackStack()
                },
                onEditCardClick = { id ->
                    navController.navigate("edit_card/$id") {
                        launchSingleTop = true
                    }
                },
                onCreateAuctionClick = { id ->
                    navController.navigate("create_auction/$id") {
                        launchSingleTop = true
                    }
                },
                onDeleteCardClick = {
                    ProfileModule.invalidateCards()
                    navController.popBackStack()
                }
            )
        }

        // Create auction for an own card (card locked)
        composable(
            route = "create_auction/{cardId}",
            arguments = listOf(
                navArgument("cardId") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val cardId = requireNotNull(
                backStackEntry.arguments?.getString("cardId")
            )

            // CreateAuctionScreen usa applyTopInset = false,
            // así que aquí aplicamos los insets como hace el Scaffold
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.systemBars)
            ) {
                CreateAuctionRoute(
                    lockedCardId = cardId,
                    onBackClick = {
                        navController.popBackStack()
                    },
                    onAuctionCreated = {
                        ProfileModule.invalidateAuctions()

                        navController.previousBackStackEntry
                            ?.savedStateHandle
                            ?.set("card_updated", true)

                        navController.popBackStack()
                    }
                )
            }
        }

        // Settings
        composable(AppDestination.SETTINGS.route) {
            SettingsRoute(
                onBackClick = {
                    navController.popBackStack()
                },
                onDeleteAccountClick = {
                    navController.navigate(
                        AppDestination.DELETE_ACCOUNT.route
                    ) {
                        launchSingleTop = true
                    }
                },
                onChangePasswordClick = {
                    navController.navigate(
                        AppDestination.CHANGE_PASSWORD.route
                    ) {
                        launchSingleTop = true
                    }
                },
                onLogoutSuccess = {
                    navController.navigate(
                        AppDestination.WELCOME.route
                    ) {
                        popUpTo(
                            navController.graph.findStartDestination().id
                        ) {
                            inclusive = true
                        }
                        launchSingleTop = true
                    }
                },
                onPrivacyClick = {
                    navController.navigate(
                        AppDestination.PRIVACY_POLICY.route
                    )
                },
                onTermsClick = {
                    navController.navigate(
                        AppDestination.TERMS_AND_CONDITIONS.route
                    )
                }
            )
        }

        // Edit own card
        composable(
            route = "edit_card/{cardId}",
            arguments = listOf(
                navArgument("cardId") {
                    type = NavType.StringType
                }
            )
        ) { backStackEntry ->
            val cardId = requireNotNull(
                backStackEntry.arguments?.getString("cardId")
            )

            EditCardRoute(
                cardId = cardId,
                onBackClick = {
                    navController.popBackStack()
                },
                onCardUpdated = {
                    ProfileModule.invalidateCards()

                    navController.previousBackStackEntry
                        ?.savedStateHandle
                        ?.set("card_updated", true)

                    navController.popBackStack()
                }
            )
        }

        composable(AppDestination.DELETE_ACCOUNT.route) {
            DeleteAccountRoute(
                onBackClick = {
                    navController.popBackStack()
                },
                onRequestSucceeded = {
                    navController.navigate(
                        AppDestination.DELETE_ACCOUNT_REQUESTED.route
                    ) {
                        popUpTo(AppDestination.DELETE_ACCOUNT.route) {
                            inclusive = true
                        }
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(AppDestination.CHANGE_PASSWORD.route) {
            ChangePasswordRoute(
                onBackClick = {
                    navController.popBackStack()
                },
                onChangeSucceeded = {
                    navController.navigate(
                        AppDestination.WELCOME.route
                    ) {
                        popUpTo(
                            navController.graph.findStartDestination().id
                        ) {
                            inclusive = true
                        }
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(AppDestination.DELETE_ACCOUNT_REQUESTED.route) {
            BackHandler {
                navController.navigate(AppDestination.WELCOME.route) {
                    popUpTo(navController.graph.findStartDestination().id) {
                        inclusive = true
                    }
                    launchSingleTop = true
                }
            }

            DeleteAccountRequestedScreen(
                onUnderstoodClick = {
                    navController.navigate(
                        AppDestination.WELCOME.route
                    ) {
                        popUpTo(
                            navController.graph.findStartDestination().id
                        ) {
                            inclusive = true
                        }
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(AppDestination.PRIVACY_POLICY.route) {
            PrivacyPolicyScreen(
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }

        composable(AppDestination.TERMS_AND_CONDITIONS.route) {
            TermsAndConditionsScreen(
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }

    }
}