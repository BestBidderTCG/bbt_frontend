package com.gps_g6.bestbiddertcg.feature.wallet.presentation

object TopUpAmountParser {

    fun parse(value: String): Double? {
        val amount = value.replace(",", ".").toDoubleOrNull()

        return amount?.takeIf { it > 0.0 }
    }
}