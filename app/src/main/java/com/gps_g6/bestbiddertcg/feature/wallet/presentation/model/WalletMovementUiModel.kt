package com.gps_g6.bestbiddertcg.feature.wallet.presentation.model

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color

data class WalletMovementUiModel(
    val id: String,
    val title: String,
    val description: String,
    val amount: String,
    @param:DrawableRes val icon: Int,
    val iconTint: Color,
    val isPositive: Boolean,
    val isMuted: Boolean = false
)