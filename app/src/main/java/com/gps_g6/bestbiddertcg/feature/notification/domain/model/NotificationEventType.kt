package com.gps_g6.bestbiddertcg.feature.notification.domain.model

enum class NotificationEventType {
    NEW_FOLLOWER,
    FOLLOWEE_CREATED_AUCTION,
    FAVORITE_STARTED,
    FAVORITE_ENDED,
    FAVORITE_NEW_BID,
    OUTBID,
    AUCTION_WON,
    OWN_AUCTION_STARTED,
    OWN_AUCTION_ENDED,
    OWN_AUCTION_NEW_BID,
    TEST;

    companion object {
        fun fromValue(value: String?): NotificationEventType? =
            entries.firstOrNull { it.name == value }
    }
}
