package com.gps_g6.bestbiddertcg.feature.notification.domain.usecase

import com.gps_g6.bestbiddertcg.feature.notification.domain.port.FcmTokenProvider
import com.gps_g6.bestbiddertcg.feature.notification.domain.repository.DeviceRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import java.io.IOException

class RegisterDeviceUseCaseTest {

    private val repository = mockk<DeviceRepository>()
    private val tokenProvider = mockk<FcmTokenProvider>()
    private val useCase = RegisterDeviceUseCase(repository, tokenProvider)

    @Test
    fun `registers current device token`() = runBlocking {
        coEvery { tokenProvider.getToken() } returns "token-123"
        coEvery { repository.registerDevice("token-123") } returns Unit

        useCase()

        coVerify(exactly = 1) {
            tokenProvider.getToken()
        }
        coVerify(exactly = 1) {
            repository.registerDevice("token-123")
        }
    }

    @Test
    fun `registers renewed token without requesting current token`() = runBlocking {
        coEvery { repository.registerDevice("new-token") } returns Unit

        useCase("new-token")

        coVerify(exactly = 0) {
            tokenProvider.getToken()
        }
        coVerify(exactly = 1) {
            repository.registerDevice("new-token")
        }
    }

    @Test
    fun `rejects blank explicit token`() = runBlocking {
        try {
            useCase("   ")
            fail("Expected IllegalArgumentException")
        } catch (_: IllegalArgumentException) {
            // Expected validation error
        }

        coVerify(exactly = 0) {
            repository.registerDevice(any())
        }
    }

    @Test
    fun `rejects blank token from provider`() = runBlocking {
        coEvery { tokenProvider.getToken() } returns ""

        try {
            useCase()
            fail("Expected IllegalArgumentException")
        } catch (_: IllegalArgumentException) {
            // Expected validation error
        }

        coVerify(exactly = 0) {
            repository.registerDevice(any())
        }
    }

    @Test
    fun `propagates token provider errors`() = runBlocking {
        coEvery {
            tokenProvider.getToken()
        } throws IOException("Firebase unavailable")

        try {
            useCase()
            fail("Expected IOException")
        } catch (_: IOException) {
            // Error must propagate
        }

        coVerify(exactly = 0) {
            repository.registerDevice(any())
        }
    }

    @Test
    fun `propagates repository errors`() = runBlocking {
        coEvery {
            repository.registerDevice("token-123")
        } throws IOException("Backend unavailable")

        try {
            useCase("token-123")
            fail("Expected IOException")
        } catch (_: IOException) {
            // Error must propagate
        }

        coVerify(exactly = 1) {
            repository.registerDevice("token-123")
        }
    }
}
