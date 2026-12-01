package com.gps_g6.bestbiddertcg.feature.notification.domain.model

import org.junit.Assert.*
import org.junit.Test

class NotificationEventTypeTest {

    @Test
    fun `recognizes all defined event types`() {
        NotificationEventType.entries.forEach { type ->
            assertEquals(
                type,
                NotificationEventType.fromValue(type.name)
            )
        }
    }

    @Test
    fun `unknown type returns null`() {
        assertNull(
            NotificationEventType.fromValue("UNKNOWN_EVENT")
        )
    }

    @Test
    fun `null type returns null`() {
        assertNull(
            NotificationEventType.fromValue(null)
        )
    }

    @Test
    fun `event names match backend contract`() {
        assertEquals(
            11,
            NotificationEventType.entries.size
        )
    }
}
