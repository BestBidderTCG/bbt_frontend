package com.gps_g6.bestbiddertcg.feature.notification.domain.port

interface FcmTokenProvider {
    suspend fun getToken(): String
}