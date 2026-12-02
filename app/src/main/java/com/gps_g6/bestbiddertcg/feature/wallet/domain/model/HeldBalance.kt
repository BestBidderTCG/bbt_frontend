package com.gps_g6.bestbiddertcg.feature.wallet.domain.model

data class HeldBalance(
    val total: Double,
    val bids: List<HeldBid>
)