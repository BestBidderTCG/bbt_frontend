package com.gps_g6.bestbiddertcg.feature.notification.domain.repository

interface DeviceRepository {
    suspend fun registerDevice(token: String)
    suspend fun unregisterDevice(token: String)
}