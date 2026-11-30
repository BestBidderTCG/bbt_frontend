package com.gps_g6.bestbiddertcg.feature.auction.domain.model

data class Bid(
    val id: String,
    val auctionId: String,
    val bidderId: String,
    val bidderUsername: String,
    val amount: Double,
    val timestamp: String
)