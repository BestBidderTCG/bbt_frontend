package com.gps_g6.bestbiddertcg.feature.wallet.presentation

import com.gps_g6.bestbiddertcg.feature.wallet.domain.model.PaymentCard
import com.gps_g6.bestbiddertcg.feature.wallet.domain.model.WalletTransaction

data class WalletUiState(
    val availableBalance: Double = 0.0,
    val heldBalance: Double = 0.0,
    val paymentCard: PaymentCard? = null,
    val transactions: List<WalletTransaction> = emptyList(),
    val isLoading: Boolean = true,
    val isTopUpLoading: Boolean = false,
    val isCardLoading: Boolean = false,
    val error: String? = null,
    val operationSuccess: Boolean? = null
)
