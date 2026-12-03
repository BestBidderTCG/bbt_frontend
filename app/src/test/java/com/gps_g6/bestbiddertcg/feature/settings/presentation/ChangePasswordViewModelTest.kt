package com.gps_g6.bestbiddertcg.feature.settings.presentation

import com.gps_g6.bestbiddertcg.feature.settings.domain.usecase.ChangePasswordUseCase
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class ChangePasswordViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    private lateinit var changePasswordUseCase: ChangePasswordUseCase

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        changePasswordUseCase = mockk()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel() = ChangePasswordViewModel(
        changePassword = changePasswordUseCase
    )

    private fun httpError(code: Int): HttpException {
        val body = "{}".toResponseBody(
            "application/json".toMediaType()
        )
        return HttpException(Response.error<Any>(code, body))
    }

    private fun fillValidFields(viewModel: ChangePasswordViewModel) {
        viewModel.onCurrentPasswordChange("OldPassword123")
        viewModel.onNewPasswordChange("NewPassword123")
        viewModel.onConfirmPasswordChange("NewPassword123")
    }

    @Test
    fun `empty fields show validation errors`() = runTest {
        val viewModel = createViewModel()

        viewModel.save()

        assertTrue(viewModel.uiState.value.currentPasswordError)
        assertTrue(viewModel.uiState.value.newPasswordError)
        assertTrue(viewModel.uiState.value.confirmPasswordError)

        coVerify(exactly = 0) {
            changePasswordUseCase.invoke(any(), any())
        }
    }

    @Test
    fun `new password shorter than six characters shows error`() = runTest {
        val viewModel = createViewModel()

        viewModel.onCurrentPasswordChange("OldPassword123")
        viewModel.onNewPasswordChange("12345")
        viewModel.onConfirmPasswordChange("12345")

        viewModel.save()

        assertTrue(viewModel.uiState.value.newPasswordError)
        assertFalse(viewModel.uiState.value.confirmPasswordError)

        coVerify(exactly = 0) {
            changePasswordUseCase.invoke(any(), any())
        }
    }

    @Test
    fun `new password longer than fifty characters shows error`() = runTest {
        val viewModel = createViewModel()
        val longPassword = "a".repeat(51)

        viewModel.onCurrentPasswordChange("OldPassword123")
        viewModel.onNewPasswordChange(longPassword)
        viewModel.onConfirmPasswordChange(longPassword)

        viewModel.save()

        assertTrue(viewModel.uiState.value.newPasswordError)

        coVerify(exactly = 0) {
            changePasswordUseCase.invoke(any(), any())
        }
    }

    @Test
    fun `different passwords show confirmation error`() = runTest {
        val viewModel = createViewModel()

        viewModel.onCurrentPasswordChange("OldPassword123")
        viewModel.onNewPasswordChange("NewPassword123")
        viewModel.onConfirmPasswordChange("DifferentPassword123")

        viewModel.save()

        assertFalse(viewModel.uiState.value.newPasswordError)
        assertTrue(viewModel.uiState.value.confirmPasswordError)

        coVerify(exactly = 0) {
            changePasswordUseCase.invoke(any(), any())
        }
    }

    @Test
    fun `successful password change marks operation as completed`() = runTest {
        val viewModel = createViewModel()

        fillValidFields(viewModel)

        coEvery {
            changePasswordUseCase.invoke(
                "OldPassword123",
                "NewPassword123"
            )
        } returns Unit

        viewModel.save()
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value.changeSucceeded)
        assertFalse(viewModel.uiState.value.isSaving)
        assertFalse(viewModel.uiState.value.currentPasswordError)

        coVerify(exactly = 1) {
            changePasswordUseCase.invoke(
                "OldPassword123",
                "NewPassword123"
            )
        }
    }

    @Test
    fun `incorrect current password shows current password error`() = runTest {
        val viewModel = createViewModel()

        fillValidFields(viewModel)

        coEvery {
            changePasswordUseCase.invoke(any(), any())
        } throws httpError(401)

        viewModel.save()
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value.currentPasswordError)
        assertFalse(viewModel.uiState.value.isSaving)
        assertFalse(viewModel.uiState.value.changeSucceeded)
    }

    @Test
    fun `network error keeps operation unsuccessful`() = runTest {
        val viewModel = createViewModel()

        fillValidFields(viewModel)

        coEvery {
            changePasswordUseCase.invoke(any(), any())
        } throws IOException("Connection lost")

        viewModel.save()
        advanceUntilIdle()

        assertFalse(viewModel.uiState.value.isSaving)
        assertFalse(viewModel.uiState.value.changeSucceeded)
    }

    @Test
    fun `editing current password clears its error`() = runTest {
        val viewModel = createViewModel()

        fillValidFields(viewModel)

        coEvery {
            changePasswordUseCase.invoke(any(), any())
        } throws httpError(401)

        viewModel.save()
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value.currentPasswordError)

        viewModel.onCurrentPasswordChange("CorrectPassword123")

        assertFalse(viewModel.uiState.value.currentPasswordError)
    }

    @Test
    fun `editing new password clears its errors`() = runTest {
        val viewModel = createViewModel()

        viewModel.onCurrentPasswordChange("OldPassword123")
        viewModel.onNewPasswordChange("12345")
        viewModel.onConfirmPasswordChange("12345")

        viewModel.save()

        assertTrue(viewModel.uiState.value.newPasswordError)

        viewModel.onNewPasswordChange("NewPassword123")

        assertFalse(viewModel.uiState.value.newPasswordError)
        assertFalse(viewModel.uiState.value.confirmPasswordError)
    }

    @Test
    fun `editing confirm password clears confirmation error`() = runTest {
        val viewModel = createViewModel()

        viewModel.onCurrentPasswordChange("OldPassword123")
        viewModel.onNewPasswordChange("NewPassword123")
        viewModel.onConfirmPasswordChange("DifferentPassword123")

        viewModel.save()

        assertTrue(viewModel.uiState.value.confirmPasswordError)

        viewModel.onConfirmPasswordChange("NewPassword123")

        assertFalse(viewModel.uiState.value.confirmPasswordError)
    }
}