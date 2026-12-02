package com.gps_g6.bestbiddertcg.feature.wallet.domain.model

data class PaymentCardInput(
    val cardNumber: String,
    val holderName: String,
    val expiryMonth: Int,
    val expiryYear: Int,
    val cvv: String
)