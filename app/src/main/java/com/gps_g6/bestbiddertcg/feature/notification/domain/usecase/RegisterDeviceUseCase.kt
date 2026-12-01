package com.gps_g6.bestbiddertcg.feature.notification.domain.usecase

import com.gps_g6.bestbiddertcg.feature.notification.domain.port.FcmTokenProvider
import com.gps_g6.bestbiddertcg.feature.notification.domain.repository.DeviceRepository

class RegisterDeviceUseCase(
    private val repository: DeviceRepository,
    private val tokenProvider: FcmTokenProvider
) {
    suspend operator fun invoke(token: String? = null) {
        val deviceToken = token ?: tokenProvider.getToken()

        require(deviceToken.isNotBlank()) {
            "El token FCM no puede estar vacío."
        }

        repository.registerDevice(deviceToken)
    }
}