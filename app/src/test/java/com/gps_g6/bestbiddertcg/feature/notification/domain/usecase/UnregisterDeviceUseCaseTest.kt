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

class UnregisterDeviceUseCaseTest {

    private val repository = mockk<DeviceRepository>()
    private val tokenProvider = mockk<FcmTokenProvider>()
    private val useCase = UnregisterDeviceUseCase(repository, tokenProvider)

    @Test
    fun `unregisters current device token`() = runBlocking {
        coEvery { tokenProvider.getToken() } returns "token-123"
        coEvery { repository.unregisterDevice("token-123") } returns Unit

        useCase()

        coVerify(exactly = 1) {
            tokenProvider.getToken()
        }
        coVerify(exactly = 1) {
            repository.unregisterDevice("token-123")
        }
    }

    @Test
    fun `rejects blank current token`() = runBlocking {
        coEvery { tokenProvider.getToken() } returns "   "

        try {
            useCase()
            fail("Expected IllegalArgumentException")
        } catch (_: IllegalArgumentException) {
            // Expected validation error
        }

        coVerify(exactly = 0) {
            repository.unregisterDevice(any())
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
            repository.unregisterDevice(any())
        }
    }

    @Test
    fun `propagates repository errors`() = runBlocking {
        coEvery { tokenProvider.getToken() } returns "token-123"
        coEvery {
            repository.unregisterDevice("token-123")
        } throws IOException("Backend unavailable")

        try {
            useCase()
            fail("Expected IOException")
        } catch (_: IOException) {
            // Error must propagate
        }

        coVerify(exactly = 1) {
            repository.unregisterDevice("token-123")
        }
    }
}
