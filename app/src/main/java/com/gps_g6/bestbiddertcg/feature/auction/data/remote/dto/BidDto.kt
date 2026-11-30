package com.gps_g6.bestbiddertcg.feature.auction.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class PlaceBidRequestDto(
    val amount: Double
)

@Serializable
data class BidResponseDto(
    val id: String,
    val auctionId: String,
    val bidderId: String,
    val bidderUsername: String,
    val amount: Double,
    val timestamp: String
)