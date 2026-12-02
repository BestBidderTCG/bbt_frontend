package com.gps_g6.bestbiddertcg.feature.wallet.presentation.model

data class WalletMovementGroupUiModel(
    val date: String,
    val movements: List<WalletMovementUiModel>
)