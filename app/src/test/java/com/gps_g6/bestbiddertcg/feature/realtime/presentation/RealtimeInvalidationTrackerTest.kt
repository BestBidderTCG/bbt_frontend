package com.gps_g6.bestbiddertcg.feature.realtime.presentation

import com.gps_g6.bestbiddertcg.feature.realtime.domain.model.RealtimeEventType
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RealtimeInvalidationTrackerTest {

    @Test
    fun `new tracker has no pending invalidations`() {
        val tracker = RealtimeInvalidationTracker()

        assertFalse(tracker.consumeExplore())
        assertFalse(tracker.consumeFavorites())
        assertFalse(tracker.consumeSocial())
    }

    @Test
    fun `created auction invalidates only explore`() {
        val tracker = RealtimeInvalidationTracker()

        tracker.onEvent(RealtimeEventType.AUCTION_CREATED)

        assertTrue(tracker.consumeExplore())
        assertFalse(tracker.consumeExplore())
        assertFalse(tracker.consumeFavorites())
        assertFalse(tracker.consumeSocial())
    }

    @Test
    fun `auction changes invalidate explore and favorites`() {
        val tracker = RealtimeInvalidationTracker()

        tracker.onEvent(RealtimeEventType.AUCTION_UPDATED)

        assertTrue(tracker.consumeExplore())
        assertTrue(tracker.consumeFavorites())
        assertFalse(tracker.consumeSocial())
    }

    @Test
    fun `followers changed invalidates only social`() {
        val tracker = RealtimeInvalidationTracker()

        tracker.onEvent(RealtimeEventType.FOLLOWERS_CHANGED)

        assertFalse(tracker.consumeExplore())
        assertFalse(tracker.consumeFavorites())
        assertTrue(tracker.consumeSocial())
    }

    @Test
    fun `new event after consumption remains pending`() {
        val tracker = RealtimeInvalidationTracker()

        tracker.onEvent(RealtimeEventType.AUCTION_CREATED)
        assertTrue(tracker.consumeExplore())

        tracker.onEvent(RealtimeEventType.AUCTION_CREATED)

        assertTrue(tracker.consumeExplore())
        assertFalse(tracker.consumeExplore())
    }

    @Test
    fun `reconnection invalidates all sections`() {
        val tracker = RealtimeInvalidationTracker()

        tracker.invalidateAll()

        assertTrue(tracker.consumeExplore())
        assertTrue(tracker.consumeFavorites())
        assertTrue(tracker.consumeSocial())
    }

    @Test
    fun `invalidations remain pending until consumed`() {
        val tracker = RealtimeInvalidationTracker()

        tracker.onEvent(RealtimeEventType.AUCTION_CREATED)
        tracker.onEvent(RealtimeEventType.FOLLOWERS_CHANGED)

        assertTrue(tracker.consumeSocial())
        assertTrue(tracker.consumeExplore())
        assertFalse(tracker.consumeFavorites())
    }
}
