package com.gps_g6.bestbiddertcg.feature.auction.domain.model

enum class NotificationMode {
    NONE,
    BASIC,
    ALL;
    companion object {
        val DEFAULT = BASIC
    }
}