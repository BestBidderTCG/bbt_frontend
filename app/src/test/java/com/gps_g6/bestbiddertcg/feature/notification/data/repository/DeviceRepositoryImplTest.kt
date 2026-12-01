package com.gps_g6.bestbiddertcg.feature.notification.data.repository

import com.gps_g6.bestbiddertcg.feature.notification.data.remote.DeviceApi
import com.gps_g6.bestbiddertcg.feature.notification.data.remote.dto.RegisterDeviceRequest
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response

class DeviceRepositoryImplTest {

    private val api = mockk<DeviceApi>()
    private val repository = DeviceRepositoryImpl(api)

    @Test
    fun `register device sends correct request`() = runBlocking {
        coEvery {
            api.registerDevice(any())
        } returns Response.success(Unit)

        repository.registerDevice("token-123")

        coVerify(exactly = 1) {
            api.registerDevice(
                RegisterDeviceRequest(
                    token = "token-123",
                    platform = "ANDROID"
                )
            )
        }
    }

    @Test
    fun `unregister device sends correct token`() = runBlocking {
        coEvery {
            api.unregisterDevice("token-123")
        } returns Response.success(Unit)

        repository.unregisterDevice("token-123")

        coVerify(exactly = 1) {
            api.unregisterDevice("token-123")
        }
    }

    @Test
    fun `register device throws on unsuccessful response`() = runBlocking {
        val response = mockk<Response<Unit>>()

        coEvery {
            api.registerDevice(any())
        } returns response

        io.mockk.every { response.isSuccessful } returns false
        io.mockk.every { response.code() } returns 400
        io.mockk.every { response.message() } returns "Bad Request"

        try {
            repository.registerDevice("invalid-token")
            fail("Expected HttpException")
        } catch (e: HttpException) {
            assertEquals(400, e.code())
        }

        coVerify(exactly = 1) {
            api.registerDevice(any())
        }
    }

    @Test
    fun `unregister device throws on unsuccessful response`() = runBlocking {
        val response = mockk<Response<Unit>>()

        coEvery {
            api.unregisterDevice("unknown-token")
        } returns response

        io.mockk.every { response.isSuccessful } returns false
        io.mockk.every { response.code() } returns 404
        io.mockk.every { response.message() } returns "Not Found"

        try {
            repository.unregisterDevice("unknown-token")
            fail("Expected HttpException")
        } catch (e: HttpException) {
            assertEquals(404, e.code())
        }

        coVerify(exactly = 1) {
            api.unregisterDevice("unknown-token")
        }
    }
}
