package com.gps_g6.bestbiddertcg.feature.auction.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class UserAuctionDto(
    val id: String, val cardName: String, val cardImage: String, val status: String,
    val minPrize: Double, val currentBid: Double, val startedAt: Long, val endsAt: Long,
    val winnerUsername: String? = null,
    val boosted: Boolean = false
)