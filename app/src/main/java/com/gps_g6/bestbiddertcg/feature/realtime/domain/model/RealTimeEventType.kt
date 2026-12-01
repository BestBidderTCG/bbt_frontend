package com.gps_g6.bestbiddertcg.feature.realtime.domain.model

enum class RealtimeEventType {
    AUCTION_CREATED,
    AUCTION_UPDATED,
    AUCTION_STARTED,
    AUCTION_ENDED,
    BID_PLACED,
    FOLLOWERS_CHANGED,
    BALANCE_CHANGED;

    companion object {
        fun fromValue(value: String?): RealtimeEventType? =
            entries.firstOrNull { it.name == value }
    }
}