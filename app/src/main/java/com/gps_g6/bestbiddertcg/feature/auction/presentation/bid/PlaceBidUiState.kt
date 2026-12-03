package com.gps_g6.bestbiddertcg.feature.auction.presentation.bid

import java.math.BigDecimal
import java.math.RoundingMode

/**
 * Estado de la pantalla de realización de pujas.
 */
data class PlaceBidUiState(
    val auctionId: String = "",

    // Información de la carta
    val cardName: String = "",
    val cardImage: String? = null,
    val cardCategory: String = "",

    // Información de la subasta
    val currentBid: Double = 0.0,
    val hasBids: Boolean = false,
    val minimumIncrement: Double = 1.0,
    val remainingTime: String = "",

    // Datos del formulario
    val bidAmount: String = "",

    // Información de cartera
    val walletBalance: Double? = null,
    val isWalletBalanceLoading: Boolean = true,
    val walletBalanceError: Boolean = false,

    // Estados de la interfaz
    val hasOutbid: Boolean = false,
    val isAuctionFinished: Boolean = false,
    val isLoading: Boolean = false,
    val isBidSuccessful: Boolean = false,
    val errorMessage: String? = null,
    val boosted: Boolean = false
) {
    /**
     * Calcula el importe mínimo permitido.
     */
    val minimumAllowedBid: Double
        get() = roundToCents(
            if (hasBids) currentBid + minimumIncrement else currentBid
        )

    /**
     * Importe mínimo como texto editable ("12,50") para rellenar el campo automáticamente.
     */
    val minimumAllowedBidText: String
        get() = BigDecimal.valueOf(minimumAllowedBid)
            .setScale(2, RoundingMode.HALF_UP)
            .toPlainString()
            .replace('.', ',')

    /**
     * Hay un importe escrito pero es inferior al mínimo permitido.
     */
    val isBelowMinimum: Boolean
        get() = parsedBidAmount?.let { it < minimumAllowedBid } ?: false

    /**
     * Convierte el importe introducido a Double.
     */
    val parsedBidAmount: Double?
        get() = bidAmount.replace(',', '.').toDoubleOrNull()

    /**
     * Comprueba si el importe introducido es válido.
     */
    val isBidAmountValid: Boolean
        get() = parsedBidAmount?.let { it >= minimumAllowedBid } ?: false

    val hasSufficientBalance: Boolean
        get() = parsedBidAmount?.let {
            walletBalance != null && it <= walletBalance
        } ?: false

    val canPlaceBid: Boolean
        get() = isBidAmountValid &&
                hasSufficientBalance &&
                !isWalletBalanceLoading &&
                !walletBalanceError &&
                !isLoading &&
                !isAuctionFinished
}

private fun roundToCents(value: Double): Double =
    BigDecimal.valueOf(value).setScale(2, RoundingMode.HALF_UP).toDouble()