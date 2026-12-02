package com.gps_g6.bestbiddertcg.feature.notification.domain.usecase

import com.gps_g6.bestbiddertcg.feature.notification.domain.port.FcmTokenProvider
import com.gps_g6.bestbiddertcg.feature.notification.domain.repository.DeviceRepository

class UnregisterDeviceUseCase(
    private val repository: DeviceRepository,
    private val tokenProvider: FcmTokenProvider
) {
    suspend operator fun invoke() {
        val token = tokenProvider.getToken()

        require(token.isNotBlank()) {
            "El token FCM no puede estar vacío."
        }

        repository.unregisterDevice(token)
    }
}