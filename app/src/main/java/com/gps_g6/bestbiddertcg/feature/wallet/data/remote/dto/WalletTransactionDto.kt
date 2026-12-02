package com.gps_g6.bestbiddertcg.feature.wallet.data.remote.dto
import kotlinx.serialization.Serializable

@Serializable
data class WalletTransactionDto(
    val id: String,
    val type: String,
    val amount: Double,
    val balanceAfter: Double,
    val description: String,
    val createdAt: String
)