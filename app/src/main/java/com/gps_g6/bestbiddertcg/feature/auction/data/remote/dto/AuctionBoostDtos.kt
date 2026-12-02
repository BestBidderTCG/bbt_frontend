package com.gps_g6.bestbiddertcg.feature.auction.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class BoostBalanceDto(val balance: Double)

@Serializable
data class BoostAuctionResponseDto(
    val id: String,
    val type: String,
    val amount: Double,
    val balanceAfter: Double,
    val description: String,
    val createdAt: String
)
