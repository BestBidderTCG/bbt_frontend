package com.gps_g6.bestbiddertcg.feature.notification.domain.model

sealed interface NotificationDestination {
    data class Auction(val auctionId: String) : NotificationDestination
    data class UserProfile(val userId: String) : NotificationDestination
}

object NotificationDestinationParser {

    private val auctionEvents = setOf(
        "FOLLOWEE_CREATED_AUCTION",
        "FAVORITE_STARTED",
        "FAVORITE_ENDED",
        "FAVORITE_NEW_BID",
        "OUTBID",
        "AUCTION_WON",
        "OWN_AUCTION_STARTED",
        "OWN_AUCTION_ENDED",
        "OWN_AUCTION_NEW_BID"
    )

    fun parse(data: Map<String, String>): NotificationDestination? {
        return when (data["type"]) {
            "NEW_FOLLOWER" -> {
                data["userId"]
                    ?.takeIf { it.isNotBlank() }
                    ?.let(NotificationDestination::UserProfile)
            }

            in auctionEvents -> {
                data["auctionId"]
                    ?.takeIf { it.isNotBlank() }
                    ?.let(NotificationDestination::Auction)
            }

            else -> null
        }
    }
}
