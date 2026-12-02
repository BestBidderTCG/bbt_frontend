package com.gps_g6.bestbiddertcg.feature.notification.data.repository

import android.content.Context
import android.content.SharedPreferences
import com.gps_g6.bestbiddertcg.feature.notification.domain.repository.NotificationPreferencesRepository
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class NotificationPreferencesRepositoryImplTest {

    private val context = mockk<Context>()
    private val applicationContext = mockk<Context>()
    private val preferences = mockk<SharedPreferences>()
    private val editor = mockk<SharedPreferences.Editor>()

    private lateinit var repository: NotificationPreferencesRepository

    @Before
    fun setup() {
        every { context.applicationContext } returns applicationContext

        every {
            applicationContext.getSharedPreferences(
                "notification_preferences",
                Context.MODE_PRIVATE
            )
        } returns preferences

        repository = NotificationPreferencesRepositoryImpl(context)
    }

    @Test
    fun `notifications are enabled by default`() {
        every {
            preferences.getBoolean("notifications_enabled", true)
        } returns true

        assertTrue(repository.isEnabled())

        verify(exactly = 1) {
            preferences.getBoolean("notifications_enabled", true)
        }
    }

    @Test
    fun `returns false when notifications are disabled`() {
        every {
            preferences.getBoolean("notifications_enabled", true)
        } returns false

        assertFalse(repository.isEnabled())
    }

    @Test
    fun `disabling notifications persists false`() {
        every { preferences.edit() } returns editor
        every {
            editor.putBoolean("notifications_enabled", false)
        } returns editor
        every { editor.apply() } returns Unit

        repository.setEnabled(false)

        verify(exactly = 1) {
            editor.putBoolean("notifications_enabled", false)
        }
        verify(exactly = 1) {
            editor.apply()
        }
    }

    @Test
    fun `enabling notifications persists true`() {
        every { preferences.edit() } returns editor
        every {
            editor.putBoolean("notifications_enabled", true)
        } returns editor
        every { editor.apply() } returns Unit

        repository.setEnabled(true)

        verify(exactly = 1) {
            editor.putBoolean("notifications_enabled", true)
        }
        verify(exactly = 1) {
            editor.apply()
        }
    }

    @Test
    fun `uses application context for preferences`() {
        verify(exactly = 1) {
            context.applicationContext
        }

        verify(exactly = 1) {
            applicationContext.getSharedPreferences(
                "notification_preferences",
                Context.MODE_PRIVATE
            )
        }
    }
}
