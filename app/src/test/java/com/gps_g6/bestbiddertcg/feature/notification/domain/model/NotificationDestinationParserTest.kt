package com.gps_g6.bestbiddertcg.feature.notification.domain.model

import org.junit.Assert.*
import org.junit.Test

class NotificationDestinationParserTest {

    private val auctionEvents = NotificationEventType.entries.filter {
        it != NotificationEventType.NEW_FOLLOWER &&
                it != NotificationEventType.TEST
    }

    private fun payload(
        type: NotificationEventType,
        idKey: String,
        id: String
    ): Map<String, String> = mapOf(
        NotificationPayloadKeys.TYPE to type.name,
        idKey to id
    )

    @Test
    fun `new follower opens follower profile`() {
        val destination = NotificationDestinationParser.parse(
            payload(
                NotificationEventType.NEW_FOLLOWER,
                NotificationPayloadKeys.USER_ID,
                "user-1"
            )
        )

        assertEquals(
            NotificationDestination.UserProfile("user-1"),
            destination
        )
    }

    @Test
    fun `all auction events open auction details`() {
        auctionEvents.forEach { type ->
            val destination = NotificationDestinationParser.parse(
                payload(
                    type,
                    NotificationPayloadKeys.AUCTION_ID,
                    "auction-1"
                )
            )

            assertEquals(
                "Failed for $type",
                NotificationDestination.Auction("auction-1"),
                destination
            )
        }
    }

    @Test
    fun `test notification does not navigate`() {
        val destination = NotificationDestinationParser.parse(
            mapOf(
                NotificationPayloadKeys.TYPE to
                        NotificationEventType.TEST.name
            )
        )

        assertNull(destination)
    }

    @Test
    fun `unknown notification type does not navigate`() {
        val destination = NotificationDestinationParser.parse(
            mapOf(
                NotificationPayloadKeys.TYPE to "UNKNOWN_EVENT",
                NotificationPayloadKeys.AUCTION_ID to "auction-1"
            )
        )

        assertNull(destination)
    }

    @Test
    fun `missing event type does not navigate`() {
        val destination = NotificationDestinationParser.parse(
            mapOf(
                NotificationPayloadKeys.AUCTION_ID to "auction-1"
            )
        )

        assertNull(destination)
    }

    @Test
    fun `missing auction id does not navigate`() {
        val destination = NotificationDestinationParser.parse(
            mapOf(
                NotificationPayloadKeys.TYPE to
                        NotificationEventType.OUTBID.name
            )
        )

        assertNull(destination)
    }

    @Test
    fun `blank auction id does not navigate`() {
        val destination = NotificationDestinationParser.parse(
            payload(
                NotificationEventType.OUTBID,
                NotificationPayloadKeys.AUCTION_ID,
                "  "
            )
        )

        assertNull(destination)
    }

    @Test
    fun `missing user id does not navigate`() {
        val destination = NotificationDestinationParser.parse(
            mapOf(
                NotificationPayloadKeys.TYPE to
                        NotificationEventType.NEW_FOLLOWER.name
            )
        )

        assertNull(destination)
    }

    @Test
    fun `blank user id does not navigate`() {
        val destination = NotificationDestinationParser.parse(
            payload(
                NotificationEventType.NEW_FOLLOWER,
                NotificationPayloadKeys.USER_ID,
                ""
            )
        )

        assertNull(destination)
    }

    @Test
    fun `empty payload does not navigate`() {
        assertNull(
            NotificationDestinationParser.parse(emptyMap())
        )
    }
}
