package com.gps_g6.bestbiddertcg.feature.auction.presentation.detail

import com.gps_g6.bestbiddertcg.feature.auction.domain.usecase.GetBoostBalanceUseCase
import com.gps_g6.bestbiddertcg.feature.auction.domain.usecase.BoostAuctionUseCase
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.gps_g6.bestbiddertcg.feature.auction.domain.usecase.GetAuctionDetailUseCase
import com.gps_g6.bestbiddertcg.feature.auction.domain.usecase.ManageFavoriteAuctionUseCase
import com.gps_g6.bestbiddertcg.feature.profile.session.ProfileManager
import com.gps_g6.bestbiddertcg.feature.auction.domain.usecase.GetAuctionBidHistoryUseCase

class AuctionDetailViewModelFactory(
    private val getAuctionDetailUseCase: GetAuctionDetailUseCase,
    private val manageFavoriteAuctionUseCase: ManageFavoriteAuctionUseCase,
    private val profileManager: ProfileManager,
    private val getAuctionBidHistoryUseCase: GetAuctionBidHistoryUseCase,
    private val getBoostBalanceUseCase: GetBoostBalanceUseCase,
    private val boostAuctionUseCase: BoostAuctionUseCase
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AuctionDetailViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return AuctionDetailViewModel(
                getAuctionDetailUseCase = getAuctionDetailUseCase,
                manageFavoriteAuctionUseCase = manageFavoriteAuctionUseCase,
                profileManager = profileManager,
                getAuctionBidHistoryUseCase = getAuctionBidHistoryUseCase,
                getBoostBalanceUseCase = getBoostBalanceUseCase,
                boostAuctionUseCase = boostAuctionUseCase
            ) as T
        }

        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
