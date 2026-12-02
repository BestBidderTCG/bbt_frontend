package com.gps_g6.bestbiddertcg.feature.auction.data.remote.dto

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

@Serializable
data class AuctionBidHistoryDto(
    val bidderId: String,
    val bidderName: String,
    val bidderAvatar: Int,
    val amount: Double
)

@Serializable
data class UserBidHistoryDto(
    val auctionId: String,
    val cardName: String,
    val cardImage: String,
    val amount: Double,
    val status: String,
    @SerialName("iamWinning")
    val iAmWinning: Boolean? = null,
    val boosted: Boolean = false
)