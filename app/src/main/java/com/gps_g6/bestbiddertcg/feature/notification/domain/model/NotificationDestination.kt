package com.gps_g6.bestbiddertcg.feature.notification.domain.model

sealed interface NotificationDestination {
    data class Auction(val auctionId: String) : NotificationDestination
    data class UserProfile(val userId: String) : NotificationDestination
}

object NotificationDestinationParser {

    fun parse(data: Map<String, String>): NotificationDestination? {
        return when (
            NotificationEventType.fromValue(
                data[NotificationPayloadKeys.TYPE]
            )
        ) {
            NotificationEventType.NEW_FOLLOWER -> {
                data[NotificationPayloadKeys.USER_ID]
                    ?.takeIf { it.isNotBlank() }
                    ?.let(NotificationDestination::UserProfile)
            }

            NotificationEventType.FOLLOWEE_CREATED_AUCTION,
            NotificationEventType.FAVORITE_STARTED,
            NotificationEventType.FAVORITE_ENDED,
            NotificationEventType.FAVORITE_NEW_BID,
            NotificationEventType.OUTBID,
            NotificationEventType.AUCTION_WON,
            NotificationEventType.OWN_AUCTION_STARTED,
            NotificationEventType.OWN_AUCTION_ENDED,
            NotificationEventType.OWN_AUCTION_NEW_BID -> {
                data[NotificationPayloadKeys.AUCTION_ID]
                    ?.takeIf { it.isNotBlank() }
                    ?.let(NotificationDestination::Auction)
            }

            NotificationEventType.TEST,
            null -> null
        }
    }
}
