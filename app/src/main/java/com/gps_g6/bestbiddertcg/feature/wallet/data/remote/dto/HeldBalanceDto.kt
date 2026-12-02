package com.gps_g6.bestbiddertcg.feature.wallet.data.remote.dto
import kotlinx.serialization.Serializable

@Serializable
data class HeldBalanceDto(
    val total: Double,
    val bids: List<HeldBidDto>
)

@Serializable
data class HeldBidDto(
    val auctionId: String,
    val cardName: String,
    val cardImage: String,
    val amount: Double,
    val endsAt: String
)