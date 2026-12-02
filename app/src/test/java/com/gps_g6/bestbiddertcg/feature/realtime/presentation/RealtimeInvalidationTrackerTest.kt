package com.gps_g6.bestbiddertcg.feature.realtime.presentation

import com.gps_g6.bestbiddertcg.feature.realtime.domain.model.RealtimeEventType
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class RealtimeInvalidationTrackerTest {

    private lateinit var tracker: RealtimeInvalidationTracker

    @Before
    fun setUp() {
        tracker = RealtimeInvalidationTracker()
    }

    @Test
    fun `initially no invalidations are pending`() {
        assertNull(tracker.pendingExplore())
        assertNull(tracker.pendingFavorites())
        assertNull(tracker.pendingSocial())
    }

    @Test
    fun `auction creation invalidates only explore`() {
        tracker.onEvent(RealtimeEventType.AUCTION_CREATED)

        assertEquals(1L, tracker.pendingExplore())
        assertNull(tracker.pendingFavorites())
        assertNull(tracker.pendingSocial())
    }

    @Test
    fun `auction updates invalidate explore and favorites`() {
        val events = listOf(
            RealtimeEventType.AUCTION_UPDATED,
            RealtimeEventType.AUCTION_STARTED,
            RealtimeEventType.AUCTION_ENDED,
            RealtimeEventType.BID_PLACED
        )

        events.forEach { event ->
            tracker.onEvent(event)
        }

        assertEquals(4L, tracker.pendingExplore())
        assertEquals(4L, tracker.pendingFavorites())
        assertNull(tracker.pendingSocial())
    }

    @Test
    fun `followers changes invalidate only social`() {
        tracker.onEvent(RealtimeEventType.FOLLOWERS_CHANGED)

        assertNull(tracker.pendingExplore())
        assertNull(tracker.pendingFavorites())
        assertEquals(1L, tracker.pendingSocial())
    }

    @Test
    fun `balance changes do not invalidate these sections`() {
        tracker.onEvent(RealtimeEventType.BALANCE_CHANGED)

        assertNull(tracker.pendingExplore())
        assertNull(tracker.pendingFavorites())
        assertNull(tracker.pendingSocial())
    }

    @Test
    fun `checking an invalidation does not consume it`() {
        tracker.onEvent(RealtimeEventType.AUCTION_CREATED)

        val firstCheck = tracker.pendingExplore()
        val secondCheck = tracker.pendingExplore()

        assertEquals(1L, firstCheck)
        assertEquals(firstCheck, secondCheck)
    }

    @Test
    fun `successful refresh confirms its revision`() {
        tracker.onEvent(RealtimeEventType.AUCTION_CREATED)

        val revision = requireNotNull(tracker.pendingExplore())

        tracker.confirmExplore(revision)

        assertNull(tracker.pendingExplore())
    }

    @Test
    fun `failed refresh leaves invalidation pending`() {
        tracker.onEvent(RealtimeEventType.AUCTION_CREATED)

        val revision = tracker.pendingExplore()

        // REST fails, so confirmExplore is not called.

        assertEquals(revision, tracker.pendingExplore())
    }

    @Test
    fun `new invalidations remain pending after confirming an older revision`() {
        tracker.onEvent(RealtimeEventType.AUCTION_CREATED)

        val requestedRevision =
            requireNotNull(tracker.pendingExplore())

        // Another SSE event arrives while REST is running.
        tracker.onEvent(RealtimeEventType.AUCTION_UPDATED)

        // The first REST request succeeds.
        tracker.confirmExplore(requestedRevision)

        // The newer revision must remain pending.
        assertEquals(2L, tracker.pendingExplore())

        tracker.confirmExplore(2L)

        assertNull(tracker.pendingExplore())
    }

    @Test
    fun `confirming a revision does not affect other sections`() {
        tracker.onEvent(RealtimeEventType.AUCTION_UPDATED)

        tracker.confirmExplore(1L)

        assertNull(tracker.pendingExplore())
        assertEquals(1L, tracker.pendingFavorites())
        assertNull(tracker.pendingSocial())
    }

    @Test
    fun `all sections are invalidated after reconnection`() {
        tracker.invalidateAll()

        assertEquals(1L, tracker.pendingExplore())
        assertEquals(1L, tracker.pendingFavorites())
        assertEquals(1L, tracker.pendingSocial())
    }

    @Test
    fun `confirming all sections clears their pending invalidations`() {
        tracker.invalidateAll()

        tracker.confirmExplore(
            requireNotNull(tracker.pendingExplore())
        )
        tracker.confirmFavorites(
            requireNotNull(tracker.pendingFavorites())
        )
        tracker.confirmSocial(
            requireNotNull(tracker.pendingSocial())
        )

        assertNull(tracker.pendingExplore())
        assertNull(tracker.pendingFavorites())
        assertNull(tracker.pendingSocial())
    }

    @Test
    fun `confirming an older revision cannot undo a newer confirmation`() {
        tracker.onEvent(RealtimeEventType.AUCTION_CREATED)
        tracker.onEvent(RealtimeEventType.AUCTION_CREATED)

        tracker.confirmExplore(2L)
        tracker.confirmExplore(1L)

        assertNull(tracker.pendingExplore())
    }

    @Test
    fun `confirmation cannot acknowledge revisions beyond current revision`() {
        tracker.onEvent(RealtimeEventType.FOLLOWERS_CHANGED)

        tracker.confirmSocial(100L)

        assertNull(tracker.pendingSocial())

        tracker.onEvent(RealtimeEventType.FOLLOWERS_CHANGED)

        assertEquals(2L, tracker.pendingSocial())
    }
}
