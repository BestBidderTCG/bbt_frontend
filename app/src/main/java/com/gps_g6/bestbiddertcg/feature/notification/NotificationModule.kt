package com.gps_g6.bestbiddertcg.feature.notification

import android.content.Context
import com.gps_g6.bestbiddertcg.core.network.NetworkModule
import com.gps_g6.bestbiddertcg.feature.notification.data.fcm.FirebaseTokenProvider
import com.gps_g6.bestbiddertcg.feature.notification.data.repository.NotificationPreferencesRepositoryImpl
import com.gps_g6.bestbiddertcg.feature.notification.data.remote.DeviceApi
import com.gps_g6.bestbiddertcg.feature.notification.data.repository.DeviceRepositoryImpl
import com.gps_g6.bestbiddertcg.feature.notification.domain.port.FcmTokenProvider
import com.gps_g6.bestbiddertcg.feature.notification.domain.repository.DeviceRepository
import com.gps_g6.bestbiddertcg.feature.notification.domain.repository.NotificationPreferencesRepository
import com.gps_g6.bestbiddertcg.feature.notification.domain.usecase.RegisterDeviceUseCase
import com.gps_g6.bestbiddertcg.feature.notification.domain.usecase.UnregisterDeviceUseCase

object NotificationModule {

    private val deviceApi: DeviceApi by lazy {
        NetworkModule.retrofit.create(DeviceApi::class.java)
    }

    private val deviceRepository: DeviceRepository by lazy {
        DeviceRepositoryImpl(deviceApi)
    }

    private val tokenProvider: FcmTokenProvider by lazy {
        FirebaseTokenProvider()
    }

    val registerDeviceUseCase: RegisterDeviceUseCase by lazy {
        RegisterDeviceUseCase(
            repository = deviceRepository,
            tokenProvider = tokenProvider
        )
    }

    val unregisterDeviceUseCase: UnregisterDeviceUseCase by lazy {
        UnregisterDeviceUseCase(
            repository = deviceRepository,
            tokenProvider = tokenProvider
        )
    }

    fun notificationPreferences(
        context: Context
    ): NotificationPreferencesRepository =
        NotificationPreferencesRepositoryImpl(context)
}