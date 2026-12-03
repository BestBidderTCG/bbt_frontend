package com.gps_g6.bestbiddertcg.feature.auth.presentation

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gps_g6.bestbiddertcg.BuildConfig
import com.gps_g6.bestbiddertcg.core.auth.SessionManager
import com.gps_g6.bestbiddertcg.feature.auth.domain.repository.AuthRepository
import com.gps_g6.bestbiddertcg.feature.auth.domain.validation.AuthValidator
import com.gps_g6.bestbiddertcg.feature.card.domain.model.CardCategory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import retrofit2.HttpException
import java.io.IOException

class RegisterViewModel(
    private val repository: AuthRepository,
    private val sessionManager: SessionManager,
    private val saveProfile: suspend (String?, Int?) -> Unit,
    private val savePreferences: suspend (Set<CardCategory>) -> Unit,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) : ViewModel() {

    private val _uiState = MutableStateFlow(RegisterUiState())

    val uiState = _uiState.asStateFlow()


    fun onEmailChange(value: String) {
        _uiState.update {
            it.copy(
                email = value,
                emailError = false,
                emailAvailabilityError = null,
                errorMessage = null
            )
        }
    }

    fun onPasswordChange(value: String) {
        _uiState.update {
            it.copy(
                password = value,
                passwordError = false,
                confirmPasswordError = false,
                errorMessage = null
            )
        }
    }

    fun onConfirmPasswordChange(value: String) {
        _uiState.update {
            it.copy(
                confirmPassword = value,
                confirmPasswordError = false,
                errorMessage = null
            )
        }
    }

    fun onUsernameChange(value: String) {
        _uiState.update {
            it.copy(
                username = value,
                usernameError = false,
                usernameAvailabilityError = null,
                errorMessage = null
            )
        }
    }

    fun onDescriptionChange(value: String) {
        _uiState.update {
            it.copy(description = value)
        }
    }

    fun onAvatarSelected(avatarNum: Int) {
        require(avatarNum in 1..12) {
            "Avatar number must be between 1 and 12"
        }

        _uiState.update {
            it.copy(avatarNum = avatarNum)
        }
    }

    fun onPreferenceToggle(category: CardCategory) {
        _uiState.update { state ->

            val updatedPreferences =
                if (category in state.selectedPreferences) {
                    state.selectedPreferences - category
                } else {
                    state.selectedPreferences + category
                }

            state.copy(
                selectedPreferences = updatedPreferences
            )
        }
    }

    fun onTermsAcceptedChange(accepted: Boolean) {
        _uiState.update {
            it.copy(
                termsAccepted = accepted,
                termsError = false
            )
        }
    }

    fun clearRegistration() {
        _uiState.value = RegisterUiState()
    }

    fun validateCredentials(): Boolean {
        val state = _uiState.value

        val invalidEmail =
            !AuthValidator.isValidEmail(state.email.trim())

        val invalidPassword =
            !AuthValidator.isValidPassword(state.password)

        val invalidConfirmation =
            state.confirmPassword.isEmpty() ||
                    state.password != state.confirmPassword

        _uiState.update {
            it.copy(
                emailError = invalidEmail,
                passwordError = invalidPassword,
                confirmPasswordError = invalidConfirmation
            )
        }

        return !invalidEmail &&
                !invalidPassword &&
                !invalidConfirmation
    }

    fun continueWithEmail(onSuccess: () -> Unit) {
        val state = _uiState.value

        if (state.isCheckingAvailability || state.isLoading) return

        val validCredentials = validateCredentials()
        val validTerms = state.termsAccepted

        _uiState.update {
            it.copy(termsError = !validTerms)
        }

        if (!validCredentials || !validTerms) return

        val email = state.email.trim()

        _uiState.update {
            it.copy(
                isCheckingAvailability = true,
                emailAvailabilityError = null
            )
        }

        viewModelScope.launch {
            var shouldContinue = false

            try {
                val exists = withContext(ioDispatcher) {
                    repository.emailExists(email)
                }

                if (
                    _uiState.value.email.trim() != email ||
                    _uiState.value.password != state.password ||
                    _uiState.value.confirmPassword != state.confirmPassword
                ) return@launch

                if (exists) {
                    _uiState.update {
                        it.copy(
                            emailAvailabilityError =
                                "Este correo electrónico ya está registrado."
                        )
                    }
                } else {
                    shouldContinue = true
                }

            } catch (e: CancellationException) {
                throw e

            } catch (e: Exception) {
                if (_uiState.value.email.trim() == email) {
                    _uiState.update {
                        it.copy(
                            emailAvailabilityError =
                                "No se ha podido comprobar el correo. Inténtalo de nuevo."
                        )
                    }
                }

            } finally {
                _uiState.update {
                    it.copy(isCheckingAvailability = false)
                }
            }

            if (shouldContinue) {
                onSuccess()
            }
        }
    }

    fun validateProfileData(): Boolean {
        val state = _uiState.value

        val invalidUsername =
            !AuthValidator.isValidUsername(state.username.trim())

        _uiState.update {
            it.copy(
                usernameError = invalidUsername
            )
        }

        return !invalidUsername
    }

    fun continueWithUsername(onSuccess: () -> Unit) {
        val state = _uiState.value

        if (state.isCheckingAvailability || state.isLoading) return
        if (!validateProfileData()) return

        val username = state.username.trim()

        _uiState.update {
            it.copy(
                isCheckingAvailability = true,
                usernameAvailabilityError = null
            )
        }

        viewModelScope.launch {
            var shouldContinue = false

            try {
                val exists = withContext(ioDispatcher) {
                    repository.usernameExists(username)
                }

                // Ignore the result if the username was modified.
                if (_uiState.value.username.trim() != username) {
                    return@launch
                }

                if (exists) {
                    _uiState.update {
                        it.copy(
                            usernameAvailabilityError =
                                "Este nombre de usuario ya está en uso."
                        )
                    }
                } else {
                    shouldContinue = true
                }

            } catch (e: CancellationException) {
                throw e

            } catch (e: Exception) {
                if (_uiState.value.username.trim() == username) {
                    _uiState.update {
                        it.copy(
                            usernameAvailabilityError =
                                "No se ha podido comprobar el nombre de usuario. Inténtalo de nuevo."
                        )
                    }
                }

            } finally {
                _uiState.update {
                    it.copy(isCheckingAvailability = false)
                }
            }

            if (shouldContinue) {
                onSuccess()
            }
        }
    }

    fun registerAndLogin() {
        val current = _uiState.value

        if (current.isLoading || current.isRegistered) {
            return
        }

        if (!current.accountCreated && !current.termsAccepted) {
            _uiState.update {
                it.copy(termsError = true)
            }
            return
        }

        // Valida credenciales antes de crear la cuenta
        if (!current.accountCreated && !validateCredentials()) {
            return
        }

        if (!validateProfileData()) {
            return
        }

        val state = _uiState.value

        _uiState.update {
            it.copy(
                isLoading = true,
                errorMessage = null
            )
        }

        viewModelScope.launch {
            var created = state.accountCreated
            var loggedIn = state.loginCompleted

            try {
                // 1. Register the account and obtain the session tokens.
                if (!created) {
                    val session = withContext(ioDispatcher) {
                        repository.register(
                            email = state.email.trim(),
                            username = state.username.trim(),
                            password = state.password
                        )
                    }

                    created = true

                    _uiState.update {
                        it.copy(accountCreated = true)
                    }

                    // Registration now returns both access and refresh tokens.
                    withContext(ioDispatcher) {
                        sessionManager.saveSession(
                            accessToken = session.accessToken,
                            refreshToken = session.refreshToken
                        )
                    }

                    loggedIn = true

                    _uiState.update {
                        it.copy(
                            loginCompleted = true,
                            password = "",
                            confirmPassword = ""
                        )
                    }
                }

                // 2. Recovery path:
                // If registration succeeded but saving the session failed,
                // obtain a new session without registering the account again.
                if (!loggedIn) {
                    val session = withContext(ioDispatcher) {
                        repository.login(
                            identifier = state.email.trim(),
                            password = state.password
                        )
                    }

                    withContext(ioDispatcher) {
                        sessionManager.saveSession(
                            accessToken = session.accessToken,
                            refreshToken = session.refreshToken
                        )
                    }

                    loggedIn = true

                    _uiState.update {
                        it.copy(
                            loginCompleted = true,
                            password = "",
                            confirmPassword = ""
                        )
                    }
                }

                // 3. Save profile and preferences.
                // These operations can be repeated if a later step fails.
                withContext(ioDispatcher) {
                    saveProfile(
                        state.description,
                        state.avatarNum
                    )

                    savePreferences(state.selectedPreferences)
                }

                // 4. Finish registration only after all steps succeed.
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isRegistered = true,
                        errorMessage = null
                    )
                }

            } catch (e: CancellationException) {
                throw e

            } catch (e: HttpException) {

                if (BuildConfig.DEBUG) {
                    Log.e(
                        "BestBidderRegister",
                        "Registro rechazado: HTTP ${e.code()}, " +
                                "respuesta=${e.response()?.errorBody()?.string()}"
                    )
                }

                val message = when {
                    loggedIn ->
                        "La cuenta se ha creado, pero no se han podido guardar el perfil y las preferencias. Inténtalo de nuevo."

                    created ->
                        "La cuenta se ha creado, pero no se ha podido recuperar la sesión. Inténtalo de nuevo."

                    e.code() == 400 || e.code() == 409 ->
                        "El email o nombre de usuario ya existe, o los datos no son válidos."

                    e.code() == 429 ->
                        "Demasiados intentos. Inténtalo más tarde."

                    e.code() in 500..599 ->
                        "El servidor no está disponible en este momento."

                    else ->
                        "No se ha podido crear la cuenta."
                }

                _uiState.update {
                    it.copy(
                        accountCreated = created,
                        loginCompleted = loggedIn,
                        isLoading = false,
                        errorMessage = message
                    )
                }

            } catch (e: IOException) {
                val message = when {
                    loggedIn ->
                        "No se han podido guardar el perfil y las preferencias. Comprueba la conexión e inténtalo de nuevo."

                    created ->
                        "La cuenta se ha creado, pero no se ha podido guardar la sesión. Inténtalo de nuevo."

                    else ->
                        "No se ha podido conectar. Comprueba la conexión e inténtalo de nuevo."
                }

                _uiState.update {
                    it.copy(
                        accountCreated = created,
                        loginCompleted = loggedIn,
                        isLoading = false,
                        errorMessage = message
                    )
                }

            } catch (e: Exception) {
                val message = when {
                    loggedIn ->
                        "No se han podido guardar el perfil y las preferencias. Inténtalo de nuevo."

                    created ->
                        "La cuenta se ha creado, pero no se ha podido completar la autenticación."

                    else ->
                        "Ha ocurrido un error inesperado."
                }

                _uiState.update {
                    it.copy(
                        accountCreated = created,
                        loginCompleted = loggedIn,
                        isLoading = false,
                        errorMessage = message
                    )
                }
            }
        }
    }

}