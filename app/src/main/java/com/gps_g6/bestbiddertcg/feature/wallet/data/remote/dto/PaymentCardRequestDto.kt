package com.gps_g6.bestbiddertcg.feature.wallet.data.remote.dto
import kotlinx.serialization.Serializable

@Serializable
data class PaymentCardRequestDto(
    val cardNumber: String,
    val holderName: String,
    val expiryMonth: Int,
    val expiryYear: Int,
    val cvv: String
)