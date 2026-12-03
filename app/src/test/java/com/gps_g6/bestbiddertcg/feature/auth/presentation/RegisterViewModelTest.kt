package com.gps_g6.bestbiddertcg.feature.auth.presentation

import com.gps_g6.bestbiddertcg.core.auth.SessionManager
import com.gps_g6.bestbiddertcg.feature.auth.domain.repository.AuthRepository
import com.gps_g6.bestbiddertcg.feature.auth.domain.model.AuthSession
import com.gps_g6.bestbiddertcg.feature.card.domain.model.CardCategory
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class RegisterViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    private lateinit var repository: AuthRepository
    private lateinit var sessionManager: SessionManager

    private var saveProfileCalls = 0
    private var savedDescription: String? = null
    private var savedAvatar: Int? = null

    private var savePreferencesCalls = 0
    private var savedPreferences: Set<CardCategory>? = null

    private var profileShouldFail = false
    private var preferencesShouldFail = false

    private lateinit var viewModel: RegisterViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)

        repository = mockk()
        sessionManager = mockk(relaxed = true)
        coEvery {
            repository.emailExists(any())
        } returns false

        coEvery {
            repository.usernameExists(any())
        } returns false

        saveProfileCalls = 0
        savedDescription = null
        savedAvatar = null
        savePreferencesCalls = 0
        savedPreferences = null
        profileShouldFail = false
        preferencesShouldFail = false

        // Successful registration response.
        coEvery {
            repository.register(any(), any(), any())
        } returns AuthSession(
            accessToken = "test-access-token",
            refreshToken = "test-refresh-token"
        )

        // Successful login response with test tokens.
        coEvery {
            repository.login(any(), any())
        } returns mockk {
            every { accessToken } returns "test-access-token"
            every { refreshToken } returns "test-refresh-token"
        }

        viewModel = RegisterViewModel(
            repository = repository,
            sessionManager = sessionManager,
            saveProfile = { description, avatarNum ->
                saveProfileCalls++

                if (profileShouldFail) {
                    throw IOException("Profile update failed")
                }

                savedDescription = description
                savedAvatar = avatarNum
            },
            savePreferences = { preferences ->
                savePreferencesCalls++

                if (preferencesShouldFail) {
                    throw IOException("Preferences update failed")
                }

                savedPreferences = preferences
            },
            ioDispatcher = testDispatcher
        )

        // Valid registration data.
        viewModel.onEmailChange("test@example.com")
        viewModel.onPasswordChange("Test123456")
        viewModel.onConfirmPasswordChange("Test123456")
        viewModel.onUsernameChange("testuser")
        viewModel.onDescriptionChange("Colecciono cartas TCG")
        viewModel.onAvatarSelected(4)
        viewModel.onPreferenceToggle(CardCategory.POKEMON)
        viewModel.onPreferenceToggle(CardCategory.MAGIC)
        viewModel.onTermsAcceptedChange(true)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `successful registration saves profile and preferences`() = runTest(
        testDispatcher
    ) {
        viewModel.registerAndLogin()
        advanceUntilIdle()

        val state = viewModel.uiState.value

        assertTrue(state.accountCreated)
        assertTrue(state.loginCompleted)
        assertTrue(state.isRegistered)
        assertFalse(state.isLoading)
        assertNull(state.errorMessage)

        coVerify(exactly = 1) {
            repository.register(
                "test@example.com",
                "testuser",
                "Test123456"
            )
        }

        coVerify(exactly = 0) {
            repository.login(any(), any())
        }

        verify(exactly = 1) {
            sessionManager.saveSession(
                "test-access-token",
                "test-refresh-token"
            )
        }

        assertEquals(1, saveProfileCalls)
        assertEquals(
            "Colecciono cartas TCG",
            savedDescription
        )
        assertEquals(4, savedAvatar)

        assertEquals(1, savePreferencesCalls)
        assertEquals(
            setOf(CardCategory.POKEMON, CardCategory.MAGIC),
            savedPreferences
        )
    }

    @Test
    fun `registration with no preferences selected sends an empty set`() =
        runTest(testDispatcher) {

            // Deselect the preferences chosen in setUp.
            viewModel.onPreferenceToggle(CardCategory.POKEMON)
            viewModel.onPreferenceToggle(CardCategory.MAGIC)

            viewModel.registerAndLogin()
            advanceUntilIdle()

            assertTrue(viewModel.uiState.value.isRegistered)
            assertEquals(1, savePreferencesCalls)
            assertEquals(emptySet<CardCategory>(), savedPreferences)
        }

    @Test
    fun `registration failure does not attempt login or profile update`() =
        runTest(testDispatcher) {

            coEvery {
                repository.register(any(), any(), any())
            } throws IOException("Registration failed")

            viewModel.registerAndLogin()
            advanceUntilIdle()

            val state = viewModel.uiState.value

            assertFalse(state.accountCreated)
            assertFalse(state.loginCompleted)
            assertFalse(state.isRegistered)
            assertFalse(state.isLoading)
            assertNotNull(state.errorMessage)

            coVerify(exactly = 1) {
                repository.register(any(), any(), any())
            }

            coVerify(exactly = 0) {
                repository.login(any(), any())
            }

            assertEquals(0, saveProfileCalls)
            assertEquals(0, savePreferencesCalls)
        }

    @Test
    fun `session saving failure can retry without registering again`() =
        runTest(testDispatcher) {

            every {
                sessionManager.saveSession(any(), any())
            } throws IOException("Session saving failed")

            // First attempt: registration succeeds, but session saving fails.
            viewModel.registerAndLogin()
            advanceUntilIdle()

            assertTrue(viewModel.uiState.value.accountCreated)
            assertFalse(viewModel.uiState.value.loginCompleted)
            assertFalse(viewModel.uiState.value.isRegistered)

            assertEquals(0, saveProfileCalls)
            assertEquals(0, savePreferencesCalls)

            // Allow session saving on retry.
            every {
                sessionManager.saveSession(any(), any())
            } returns Unit

            // Second attempt: recover the session using login.
            viewModel.registerAndLogin()
            advanceUntilIdle()

            assertTrue(viewModel.uiState.value.isRegistered)
            assertNull(viewModel.uiState.value.errorMessage)

            // The account must not be registered twice.
            coVerify(exactly = 1) {
                repository.register(any(), any(), any())
            }

            // Login is only used to recover the session.
            coVerify(exactly = 1) {
                repository.login(
                    "test@example.com",
                    "Test123456"
                )
            }

            assertEquals(1, saveProfileCalls)
            assertEquals(1, savePreferencesCalls)
        }

    @Test
    fun `profile failure retries profile and preferences without registering again`() =
        runTest(testDispatcher) {

            profileShouldFail = true

            // First attempt: register and login succeed,
            // but saving the profile fails.
            viewModel.registerAndLogin()
            advanceUntilIdle()

            val failedState = viewModel.uiState.value

            assertTrue(failedState.accountCreated)
            assertTrue(failedState.loginCompleted)
            assertFalse(failedState.isRegistered)
            assertNotNull(failedState.errorMessage)

            // Preferences are saved after the profile, so they were never reached.
            assertEquals(1, saveProfileCalls)
            assertEquals(0, savePreferencesCalls)

            // Second attempt: profile and preferences succeed.
            profileShouldFail = false

            viewModel.registerAndLogin()
            advanceUntilIdle()

            assertTrue(viewModel.uiState.value.isRegistered)

            coVerify(exactly = 1) {
                repository.register(any(), any(), any())
            }

            coVerify(exactly = 0) {
                repository.login(any(), any())
            }

            assertEquals(2, saveProfileCalls)
            assertEquals(4, savedAvatar)
            assertEquals(1, savePreferencesCalls)
            assertEquals(
                setOf(CardCategory.POKEMON, CardCategory.MAGIC),
                savedPreferences
            )
        }

    @Test
    fun `preferences failure retries without registering or logging in again`() =
        runTest(testDispatcher) {

            preferencesShouldFail = true

            // First attempt: account, login and profile succeed,
            // but saving the preferences fails.
            viewModel.registerAndLogin()
            advanceUntilIdle()

            val failedState = viewModel.uiState.value

            assertTrue(failedState.accountCreated)
            assertTrue(failedState.loginCompleted)
            assertFalse(failedState.isRegistered)
            assertFalse(failedState.isLoading)
            assertNotNull(failedState.errorMessage)

            assertEquals(1, saveProfileCalls)
            assertEquals(1, savePreferencesCalls)
            assertNull(savedPreferences)

            // Second attempt: preferences succeed.
            preferencesShouldFail = false

            viewModel.registerAndLogin()
            advanceUntilIdle()

            val finalState = viewModel.uiState.value

            assertTrue(finalState.isRegistered)
            assertNull(finalState.errorMessage)

            coVerify(exactly = 1) {
                repository.register(any(), any(), any())
            }

            coVerify(exactly = 0) {
                repository.login(any(), any())
            }

            // The profile update is idempotent and is repeated on retry.
            assertEquals(2, saveProfileCalls)
            assertEquals(2, savePreferencesCalls)
            assertEquals(
                setOf(CardCategory.POKEMON, CardCategory.MAGIC),
                savedPreferences
            )
        }

    @Test
    fun `completed registration cannot be submitted twice`() =
        runTest(testDispatcher) {

            viewModel.registerAndLogin()
            advanceUntilIdle()

            assertTrue(viewModel.uiState.value.isRegistered)

            viewModel.registerAndLogin()
            advanceUntilIdle()

            coVerify(exactly = 1) {
                repository.register(any(), any(), any())
            }

            coVerify(exactly = 0) {
                repository.login(any(), any())
            }

            assertEquals(1, saveProfileCalls)
            assertEquals(1, savePreferencesCalls)
        }

    @Test
    fun `available email allows continuing`() = runTest(testDispatcher) {
        var continued = false

        viewModel.continueWithEmail {
            continued = true
        }

        advanceUntilIdle()

        assertTrue(continued)
        assertNull(viewModel.uiState.value.emailAvailabilityError)
        assertFalse(viewModel.uiState.value.isCheckingAvailability)

        coVerify(exactly = 1) {
            repository.emailExists("test@example.com")
        }
    }

    @Test
    fun `registered email prevents continuing`() = runTest(testDispatcher) {
        coEvery {
            repository.emailExists("test@example.com")
        } returns true

        var continued = false

        viewModel.continueWithEmail {
            continued = true
        }

        advanceUntilIdle()

        assertFalse(continued)

        assertEquals(
            "Este correo electrónico ya está registrado.",
            viewModel.uiState.value.emailAvailabilityError
        )
    }

    @Test
    fun `available username allows continuing`() = runTest(testDispatcher) {
        var continued = false

        viewModel.continueWithUsername {
            continued = true
        }

        advanceUntilIdle()

        assertTrue(continued)
        assertNull(viewModel.uiState.value.usernameAvailabilityError)

        coVerify(exactly = 1) {
            repository.usernameExists("testuser")
        }
    }

    @Test
    fun `registered username prevents continuing`() = runTest(testDispatcher) {
        coEvery {
            repository.usernameExists("testuser")
        } returns true

        var continued = false

        viewModel.continueWithUsername {
            continued = true
        }

        advanceUntilIdle()

        assertFalse(continued)

        assertEquals(
            "Este nombre de usuario ya está en uso.",
            viewModel.uiState.value.usernameAvailabilityError
        )
    }

    @Test
    fun `email availability failure prevents continuing`() =
        runTest(testDispatcher) {
            coEvery {
                repository.emailExists(any())
            } throws IOException("Connection error")

            var continued = false

            viewModel.continueWithEmail {
                continued = true
            }

            advanceUntilIdle()

            assertFalse(continued)
            assertFalse(viewModel.uiState.value.isCheckingAvailability)
            assertNotNull(viewModel.uiState.value.emailAvailabilityError)
        }

    @Test
    fun `username availability failure prevents continuing`() =
        runTest(testDispatcher) {
            coEvery {
                repository.usernameExists(any())
            } throws IOException("Connection error")

            var continued = false

            viewModel.continueWithUsername {
                continued = true
            }

            advanceUntilIdle()

            assertFalse(continued)
            assertFalse(viewModel.uiState.value.isCheckingAvailability)
            assertNotNull(viewModel.uiState.value.usernameAvailabilityError)
        }

    @Test
    fun `email validation requires accepted terms`() =
        runTest(testDispatcher) {

            viewModel.onTermsAcceptedChange(false)

            var continued = false

            viewModel.continueWithEmail {
                continued = true
            }

            advanceUntilIdle()

            assertFalse(continued)
            assertTrue(viewModel.uiState.value.termsError)

            coVerify(exactly = 0) {
                repository.emailExists(any())
            }
        }

    @Test
    fun `registration without accepted terms is rejected`() =
        runTest(testDispatcher) {

            viewModel.onTermsAcceptedChange(false)

            viewModel.registerAndLogin()
            advanceUntilIdle()

            val state = viewModel.uiState.value

            assertFalse(state.accountCreated)
            assertFalse(state.isRegistered)
            assertTrue(state.termsError)

            coVerify(exactly = 0) {
                repository.register(any(), any(), any())
            }

            coVerify(exactly = 0) {
                repository.login(any(), any())
            }

            assertEquals(0, saveProfileCalls)
            assertEquals(0, savePreferencesCalls)
        }

    @Test
    fun `accepting terms clears validation error`() =
        runTest(testDispatcher) {

            viewModel.onTermsAcceptedChange(false)

            viewModel.continueWithEmail {}
            advanceUntilIdle()

            assertTrue(viewModel.uiState.value.termsError)

            viewModel.onTermsAcceptedChange(true)

            assertTrue(viewModel.uiState.value.termsAccepted)
            assertFalse(viewModel.uiState.value.termsError)
        }

}