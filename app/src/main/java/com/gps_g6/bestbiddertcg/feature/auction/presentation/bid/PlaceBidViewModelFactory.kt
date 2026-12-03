package com.gps_g6.bestbiddertcg.feature.auction.presentation.bid

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.gps_g6.bestbiddertcg.feature.auction.domain.usecase.PlaceBidUseCase
import com.gps_g6.bestbiddertcg.feature.wallet.domain.usecase.GetWalletBalanceUseCase
import com.gps_g6.bestbiddertcg.feature.wallet.session.WalletBalanceManager
import com.gps_g6.bestbiddertcg.feature.auction.domain.usecase.GetAuctionDetailUseCase

/**
 * Factory para crear instancias del ViewModel de pujas.
 */
class PlaceBidViewModelFactory(
    private val placeBidUseCase: PlaceBidUseCase,
    private val getAuctionDetailUseCase: GetAuctionDetailUseCase,
    private val getWalletBalanceUseCase: GetWalletBalanceUseCase,
    private val balanceManager: WalletBalanceManager
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(PlaceBidViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return PlaceBidViewModel(
                placeBidUseCase = placeBidUseCase,
                getAuctionDetailUseCase = getAuctionDetailUseCase,
                getWalletBalanceUseCase = getWalletBalanceUseCase,
                balanceManager = balanceManager
            ) as T
        }

        throw IllegalArgumentException("Unknown ViewModel class")
    }
}