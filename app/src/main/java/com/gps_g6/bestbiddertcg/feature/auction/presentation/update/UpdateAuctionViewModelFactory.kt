package com.gps_g6.bestbiddertcg.feature.auction.presentation.update

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.gps_g6.bestbiddertcg.feature.auction.domain.usecase.GetAuctionDetailUseCase
import com.gps_g6.bestbiddertcg.feature.auction.domain.usecase.UpdateAuctionUseCase

/**
 * Factory para crear instancias del ViewModel.
 */
class UpdateAuctionViewModelFactory(
    private val auctionId: String,
    private val getAuctionDetailUseCase: GetAuctionDetailUseCase,
    private val updateAuctionUseCase: UpdateAuctionUseCase
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(UpdateAuctionViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return UpdateAuctionViewModel(
                auctionId = auctionId,
                getAuctionDetailUseCase = getAuctionDetailUseCase,
                updateAuctionUseCase = updateAuctionUseCase
            ) as T
        }

        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
