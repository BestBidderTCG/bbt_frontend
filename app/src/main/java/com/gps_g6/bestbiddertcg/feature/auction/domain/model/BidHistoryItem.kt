package com.gps_g6.bestbiddertcg.feature.auction.domain.model

data class BidHistoryItem(
    val bidderId: String,
    val bidderName: String,
    val bidderAvatar: Int,
    val amount: Double
)