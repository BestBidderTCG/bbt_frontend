package com.gps_g6.bestbiddertcg.feature.wallet.data.remote.dto
import kotlinx.serialization.Serializable

@Serializable
data class PaymentCardDto(
    val holderName: String,
    val maskedNumber: String,
    val expiryMonth: Int,
    val expiryYear: Int
)