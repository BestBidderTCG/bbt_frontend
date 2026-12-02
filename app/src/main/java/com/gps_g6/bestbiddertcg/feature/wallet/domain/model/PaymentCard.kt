package com.gps_g6.bestbiddertcg.feature.wallet.domain.model

data class PaymentCard(
    val holderName: String,
    val maskedNumber: String,
    val expiryMonth: Int,
    val expiryYear: Int
)