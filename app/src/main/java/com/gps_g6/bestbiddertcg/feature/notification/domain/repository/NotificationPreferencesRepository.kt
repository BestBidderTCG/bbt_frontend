package com.gps_g6.bestbiddertcg.feature.notification.domain.repository

interface NotificationPreferencesRepository {
    fun isEnabled(): Boolean
    fun setEnabled(enabled: Boolean)
}
