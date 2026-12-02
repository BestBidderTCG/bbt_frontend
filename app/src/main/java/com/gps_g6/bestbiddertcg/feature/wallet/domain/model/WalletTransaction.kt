package com.gps_g6.bestbiddertcg.feature.wallet.domain.model

data class WalletTransaction(
    val id: String,
    val type: String,
    val amount: Double,
    val balanceAfter: Double,
    val description: String,
    val createdAt: String
)