package com.gps_g6.bestbiddertcg.feature.notification.data.repository

import com.gps_g6.bestbiddertcg.feature.notification.data.remote.DeviceApi
import com.gps_g6.bestbiddertcg.feature.notification.data.remote.dto.RegisterDeviceRequest
import com.gps_g6.bestbiddertcg.feature.notification.domain.repository.DeviceRepository
import retrofit2.HttpException

class DeviceRepositoryImpl(
    private val api: DeviceApi
) : DeviceRepository {

    override suspend fun registerDevice(token: String) {
        val response = api.registerDevice(
            RegisterDeviceRequest(
                token = token,
                platform = "ANDROID"
            )
        )

        if (!response.isSuccessful) {
            throw HttpException(response)
        }
    }

    override suspend fun unregisterDevice(token: String) {
        val response = api.unregisterDevice(token)

        if (!response.isSuccessful) {
            throw HttpException(response)
        }
    }
}