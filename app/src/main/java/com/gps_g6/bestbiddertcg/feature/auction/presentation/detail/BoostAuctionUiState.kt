package com.gps_g6.bestbiddertcg.feature.auction.presentation.detail

import com.gps_g6.bestbiddertcg.feature.auction.domain.model.AUCTION_BOOST_COST

data class BoostAuctionUiState(
    val balance: Double? = null,
    val isLoading: Boolean = true,
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null
) {
    val canConfirm: Boolean get() = !isLoading && !isSubmitting && errorMessage == null &&
            balance != null && balance.isFinite() && balance >= AUCTION_BOOST_COST
}
