package com.gps_g6.bestbiddertcg.feature.wallet.presentation

import com.gps_g6.bestbiddertcg.feature.wallet.domain.model.PaymentCardInput

object PaymentCardInputFactory {

    fun create(
        cardNumber: String,
        cardholder: String,
        expiration: String,
        cvv: String
    ): PaymentCardInput? {
        val parts = expiration.split("/")
        if (parts.size != 2) return null

        val month = parts[0].toIntOrNull() ?: return null
        val shortYear = parts[1].toIntOrNull() ?: return null

        if (month !in 1..12) return null
        if (parts[1].length != 2 && parts[1].length != 4) return null

        val year = if (shortYear < 100) {
            2000 + shortYear
        } else {
            shortYear
        }

        val cleanCardNumber = cardNumber.filter { it.isDigit() }
        val cleanCvv = cvv.filter { it.isDigit() }

        if (cleanCardNumber.length != 16) return null
        if (cleanCvv.length != 3) return null
        if (cardholder.isBlank()) return null

        return PaymentCardInput(
            cardNumber = cleanCardNumber,
            holderName = cardholder.trim(),
            expiryMonth = month,
            expiryYear = year,
            cvv = cleanCvv
        )
    }
}
