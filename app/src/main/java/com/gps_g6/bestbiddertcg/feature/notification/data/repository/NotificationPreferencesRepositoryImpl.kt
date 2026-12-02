package com.gps_g6.bestbiddertcg.feature.notification.data.repository

import android.content.Context
import com.gps_g6.bestbiddertcg.feature.notification.domain.repository.NotificationPreferencesRepository

class NotificationPreferencesRepositoryImpl(
    context: Context
) : NotificationPreferencesRepository {

    private val preferences = context.applicationContext
        .getSharedPreferences(
            "notification_preferences",
            Context.MODE_PRIVATE
        )

    override fun isEnabled(): Boolean =
        preferences.getBoolean("notifications_enabled", true)

    override fun setEnabled(enabled: Boolean) {
        preferences.edit()
            .putBoolean("notifications_enabled", enabled)
            .apply()
    }
}
