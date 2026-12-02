package com.gps_g6.bestbiddertcg.feature.wallet.domain.model

data class HeldBid(
    val auctionId: String,
    val cardName: String,
    val cardImage: String,
    val amount: Double,
    val endsAt: String
)