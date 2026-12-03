package com.gps_g6.bestbiddertcg.feature.profile.presentation.edit

import com.gps_g6.bestbiddertcg.feature.card.domain.model.CardCategory
import com.gps_g6.bestbiddertcg.feature.profile.domain.model.Profile
import com.gps_g6.bestbiddertcg.feature.profile.domain.usecase.GetPreferencesUseCase
import com.gps_g6.bestbiddertcg.feature.profile.domain.usecase.UpdatePreferencesUseCase
import com.gps_g6.bestbiddertcg.feature.profile.domain.usecase.UpdateProfileUseCase
import com.gps_g6.bestbiddertcg.feature.profile.session.ProfileManager
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.test.runCurrent
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import retrofit2.HttpException
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class EditProfileViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    private lateinit var profileManager: ProfileManager
    private lateinit var getPreferences: GetPreferencesUseCase
    private lateinit var updateProfile: UpdateProfileUseCase
    private lateinit var updatePreferences: UpdatePreferencesUseCase

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)

        profileManager = mockk()
        getPreferences = mockk()
        updateProfile = mockk()
        updatePreferences = mockk()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createProfile() = Profile(
        id = "user-1",
        username = "testuser",
        email = "test@example.com",
        description = "TCG collector",
        avatarNum = 3,
        createdAt = "2026-11-05T12:00:00"
    )

    private fun mockInitialData(
        profile: Profile = createProfile(),
        preferences: Set<CardCategory> = emptySet()
    ) {
        coEvery {
            profileManager.loadProfile()
        } returns profile

        coEvery {
            getPreferences()
        } returns preferences
    }

    private fun createViewModel() = EditProfileViewModel(
        profileManager,
        getPreferences,
        updateProfile,
        updatePreferences
    )

    // INITIAL LOAD

    @Test
    fun `loads profile data correctly`() = runTest(testDispatcher) {
        val profile = createProfile()

        val preferences = setOf(
            CardCategory.POKEMON,
            CardCategory.MAGIC
        )

        mockInitialData(profile, preferences)

        val viewModel = createViewModel()

        advanceUntilIdle()

        val state = viewModel.uiState.value

        assertEquals("testuser", state.form.username)
        assertEquals("TCG collector", state.form.description)
        assertEquals(3, state.form.avatarNum)
        assertEquals(preferences, state.form.preferences)

        assertEquals(state.form, state.saved)
        assertFalse(state.isLoading)
        assertNull(state.loadError)
    }

    @Test
    fun `shows connection error when profile cannot be loaded`() =
        runTest(testDispatcher) {
            coEvery {
                profileManager.loadProfile()
            } throws IOException()

            val viewModel = createViewModel()

            advanceUntilIdle()

            val state = viewModel.uiState.value

            assertFalse(state.isLoading)
            assertEquals(
                EditProfileError.NO_CONNECTION,
                state.loadError
            )
        }

    @Test
    fun `shows load error when preferences cannot be loaded`() =
        runTest(testDispatcher) {
            coEvery {
                profileManager.loadProfile()
            } returns createProfile()

            coEvery {
                getPreferences()
            } throws RuntimeException()

            val viewModel = createViewModel()

            advanceUntilIdle()

            assertFalse(viewModel.uiState.value.isLoading)
            assertEquals(
                EditProfileError.LOAD_FAILED,
                viewModel.uiState.value.loadError
            )
        }

    // FORM CHANGES

    @Test
    fun `updates username successfully`() = runTest(testDispatcher) {
        val profile = createProfile()
        val updatedProfile = profile.copy(username = "newuser")

        mockInitialData(profile)

        coEvery {
            updateProfile("newuser", null, null)
        } returns updatedProfile

        val viewModel = createViewModel()

        advanceUntilIdle()

        viewModel.onUsernameChange("newuser")
        viewModel.save()

        advanceUntilIdle()

        val state = viewModel.uiState.value

        assertEquals("newuser", state.form.username)
        assertEquals("newuser", state.saved?.username)
        assertFalse(state.isSaving)
        assertNull(state.saveError)
        assertNull(state.usernameError)
        assertTrue(state.isSaved)

        coVerify(exactly = 1) {
            updateProfile("newuser", null, null)
        }
    }

    @Test
    fun `updates description successfully`() = runTest(testDispatcher) {
        val profile = createProfile()
        val updatedProfile = profile.copy(
            description = "New description"
        )

        mockInitialData(profile)

        coEvery {
            updateProfile(null, "New description", null)
        } returns updatedProfile

        val viewModel = createViewModel()

        advanceUntilIdle()

        viewModel.onDescriptionChange("  New description  ")
        viewModel.save()

        advanceUntilIdle()

        val state = viewModel.uiState.value

        assertEquals(
            "New description",
            state.form.description
        )

        assertEquals(
            "New description",
            state.saved?.description
        )

        assertTrue(state.isSaved)
        assertNull(state.saveError)

        coVerify(exactly = 1) {
            updateProfile(null, "New description", null)
        }
    }

    @Test
    fun `updates avatar successfully`() = runTest(testDispatcher) {
        val profile = createProfile()
        val updatedProfile = profile.copy(avatarNum = 5)

        mockInitialData(profile)

        coEvery {
            updateProfile(null, null, 5)
        } returns updatedProfile

        val viewModel = createViewModel()

        advanceUntilIdle()

        viewModel.onAvatarSelected(5)
        viewModel.save()

        advanceUntilIdle()

        assertEquals(5, viewModel.uiState.value.form.avatarNum)
        assertEquals(5, viewModel.uiState.value.saved?.avatarNum)
        assertTrue(viewModel.uiState.value.isSaved)

        coVerify(exactly = 1) {
            updateProfile(null, null, 5)
        }
    }

    @Test
    fun `updates collection preferences successfully`() =
        runTest(testDispatcher) {
            val profile = createProfile()

            val updatedPreferences = setOf(
                CardCategory.POKEMON,
                CardCategory.MAGIC
            )

            mockInitialData(profile)

            coEvery {
                updatePreferences(updatedPreferences)
            } returns updatedPreferences

            val viewModel = createViewModel()

            advanceUntilIdle()

            viewModel.onPreferenceToggle(CardCategory.POKEMON)
            viewModel.onPreferenceToggle(CardCategory.MAGIC)
            viewModel.save()

            advanceUntilIdle()

            val state = viewModel.uiState.value

            assertEquals(
                updatedPreferences,
                state.form.preferences
            )

            assertEquals(
                updatedPreferences,
                state.saved?.preferences
            )

            assertTrue(state.isSaved)

            coVerify(exactly = 1) {
                updatePreferences(updatedPreferences)
            }

            coVerify(exactly = 0) {
                updateProfile(any(), any(), any())
            }
        }

    @Test
    fun `removes selected collection preference`() =
        runTest(testDispatcher) {
            val initialPreferences = setOf(
                CardCategory.POKEMON,
                CardCategory.MAGIC
            )

            mockInitialData(
                preferences = initialPreferences
            )

            val viewModel = createViewModel()

            advanceUntilIdle()

            viewModel.onPreferenceToggle(CardCategory.POKEMON)

            assertEquals(
                setOf(CardCategory.MAGIC),
                viewModel.uiState.value.form.preferences
            )

            assertTrue(viewModel.uiState.value.hasUnsavedChanges)
        }

    @Test
    fun `limits username and description length`() =
        runTest(testDispatcher) {
            mockInitialData()

            val viewModel = createViewModel()

            advanceUntilIdle()

            val longUsername = "a".repeat(60)
            val longDescription = "b".repeat(600)

            viewModel.onUsernameChange(longUsername)
            viewModel.onDescriptionChange(longDescription)

            val state = viewModel.uiState.value

            assertEquals(50, state.form.username.length)
            assertEquals(500, state.form.description.length)
        }

    // VALIDATION

    @Test
    fun `does not save empty username`() = runTest(testDispatcher) {
        mockInitialData()

        val viewModel = createViewModel()

        advanceUntilIdle()

        viewModel.onUsernameChange("   ")
        viewModel.save()

        advanceUntilIdle()

        val state = viewModel.uiState.value

        assertEquals(
            EditProfileUsernameError.EMPTY,
            state.usernameError
        )

        assertFalse(state.isSaved)
        assertFalse(state.isSaving)

        coVerify(exactly = 0) {
            updateProfile(any(), any(), any())
        }
    }

    @Test
    fun `does not save invalid username`() = runTest(testDispatcher) {
        mockInitialData()

        val viewModel = createViewModel()

        advanceUntilIdle()

        viewModel.onUsernameChange("ab")
        viewModel.save()

        advanceUntilIdle()

        val state = viewModel.uiState.value

        assertEquals(
            EditProfileUsernameError.INVALID_FORMAT,
            state.usernameError
        )

        assertFalse(state.isSaved)

        coVerify(exactly = 0) {
            updateProfile(any(), any(), any())
        }
    }

    @Test
    fun `does not save when there are no changes`() =
        runTest(testDispatcher) {
            mockInitialData()

            val viewModel = createViewModel()

            advanceUntilIdle()

            viewModel.save()

            advanceUntilIdle()

            assertFalse(viewModel.uiState.value.isSaved)
            assertFalse(viewModel.uiState.value.isSaving)

            coVerify(exactly = 0) {
                updateProfile(any(), any(), any())
            }

            coVerify(exactly = 0) {
                updatePreferences(any())
            }
        }

    // SAVE ERRORS

    @Test
    fun `shows error when username is already taken`() =
        runTest(testDispatcher) {
            mockInitialData()

            val conflict = mockk<HttpException>()

            every {
                conflict.code()
            } returns 409

            coEvery {
                updateProfile("existinguser", null, null)
            } throws conflict

            val viewModel = createViewModel()

            advanceUntilIdle()

            viewModel.onUsernameChange("existinguser")
            viewModel.save()

            advanceUntilIdle()

            val state = viewModel.uiState.value

            assertEquals(
                EditProfileUsernameError.TAKEN,
                state.usernameError
            )

            assertFalse(state.isSaving)
            assertFalse(state.isSaved)
        }

    @Test
    fun `shows connection error when profile update fails`() =
        runTest(testDispatcher) {
            mockInitialData()

            coEvery {
                updateProfile("newuser", null, null)
            } throws IOException()

            val viewModel = createViewModel()

            advanceUntilIdle()

            viewModel.onUsernameChange("newuser")
            viewModel.save()

            advanceUntilIdle()

            val state = viewModel.uiState.value

            assertEquals(
                EditProfileError.NO_CONNECTION,
                state.saveError
            )

            assertFalse(state.isSaving)
            assertFalse(state.isSaved)
        }

    @Test
    fun `shows error when preferences update fails`() =
        runTest(testDispatcher) {
            mockInitialData()

            coEvery {
                updatePreferences(setOf(CardCategory.POKEMON))
            } throws RuntimeException()

            val viewModel = createViewModel()

            advanceUntilIdle()

            viewModel.onPreferenceToggle(CardCategory.POKEMON)
            viewModel.save()

            advanceUntilIdle()

            val state = viewModel.uiState.value

            assertEquals(
                EditProfileError.SAVE_FAILED,
                state.saveError
            )

            assertFalse(state.isSaving)
            assertFalse(state.isSaved)
        }

    @Test
    fun `retries only pending preferences after partial save`() =
        runTest(testDispatcher) {
            val profile = createProfile()
            val updatedProfile = profile.copy(
                username = "newuser"
            )

            val preferences = setOf(CardCategory.POKEMON)

            mockInitialData(profile)

            coEvery {
                updateProfile("newuser", null, null)
            } returns updatedProfile

            coEvery {
                updatePreferences(preferences)
            } throws IOException() andThen preferences

            val viewModel = createViewModel()

            advanceUntilIdle()

            viewModel.onUsernameChange("newuser")
            viewModel.onPreferenceToggle(CardCategory.POKEMON)

            viewModel.save()

            advanceUntilIdle()

            assertEquals(
                "newuser",
                viewModel.uiState.value.saved?.username
            )

            assertEquals(
                EditProfileError.NO_CONNECTION,
                viewModel.uiState.value.saveError
            )

            assertFalse(viewModel.uiState.value.isSaved)

            viewModel.save()

            advanceUntilIdle()

            val state = viewModel.uiState.value

            assertTrue(state.isSaved)
            assertNull(state.saveError)
            assertEquals("newuser", state.saved?.username)
            assertEquals(preferences, state.saved?.preferences)

            coVerify(exactly = 1) {
                updateProfile("newuser", null, null)
            }

            coVerify(exactly = 2) {
                updatePreferences(preferences)
            }
        }

    @Test
    fun `has unsaved changes after editing a field`() =
        runTest(testDispatcher) {
            mockInitialData()

            val viewModel = createViewModel()

            advanceUntilIdle()

            viewModel.onDescriptionChange("New description")

            assertTrue(viewModel.uiState.value.hasUnsavedChanges)
        }

    @Test
    fun `has no unsaved changes after reverting to original value`() =
        runTest(testDispatcher) {
            mockInitialData()

            val viewModel = createViewModel()

            advanceUntilIdle()

            viewModel.onDescriptionChange("New description")
            assertTrue(viewModel.uiState.value.hasUnsavedChanges)

            viewModel.onDescriptionChange("TCG collector")

            assertFalse(viewModel.uiState.value.hasUnsavedChanges)
        }

    @Test
    fun `ignores edits while saving`() =
        runTest(testDispatcher) {
            val profile = createProfile()
            val saveResult = CompletableDeferred<Profile>()

            mockInitialData(profile)

            coEvery {
                updateProfile("newuser", null, null)
            } coAnswers {
                saveResult.await()
            }

            val viewModel = createViewModel()

            advanceUntilIdle()

            viewModel.onUsernameChange("newuser")
            viewModel.save()

            runCurrent()

            assertTrue(viewModel.uiState.value.isSaving)

            viewModel.onDescriptionChange("Changed during save")

            assertEquals(
                "TCG collector",
                viewModel.uiState.value.form.description
            )

            saveResult.complete(profile.copy(username = "newuser"))
            advanceUntilIdle()

            assertFalse(viewModel.uiState.value.isSaving)
            assertEquals(
                "TCG collector",
                viewModel.uiState.value.form.description
            )
        }

    @Test
    fun `does not reload profile while a load is in progress`() =
        runTest(testDispatcher) {
            val loadResult = CompletableDeferred<Profile>()

            coEvery {
                profileManager.loadProfile()
            } coAnswers {
                loadResult.await()
            }

            coEvery {
                getPreferences()
            } returns emptySet()

            val viewModel = createViewModel()

            runCurrent()

            viewModel.load()
            runCurrent()

            coVerify(exactly = 1) {
                profileManager.loadProfile()
            }

            loadResult.complete(createProfile())
            advanceUntilIdle()

            assertEquals(
                "testuser",
                viewModel.uiState.value.form.username
            )
        }

    @Test
    fun `editing username clears username error`() =
        runTest(testDispatcher) {
            mockInitialData()

            val viewModel = createViewModel()

            advanceUntilIdle()

            viewModel.onUsernameChange("   ")
            viewModel.save()

            assertEquals(
                EditProfileUsernameError.EMPTY,
                viewModel.uiState.value.usernameError
            )

            viewModel.onUsernameChange("newuser")

            assertNull(viewModel.uiState.value.usernameError)
        }
}
