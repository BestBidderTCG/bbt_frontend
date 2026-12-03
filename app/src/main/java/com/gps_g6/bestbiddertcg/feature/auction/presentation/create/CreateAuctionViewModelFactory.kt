package com.gps_g6.bestbiddertcg.feature.auction.presentation.create

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.gps_g6.bestbiddertcg.feature.auction.domain.usecase.CreateAuctionUseCase
import com.gps_g6.bestbiddertcg.feature.card.data.local.CardImageReader
import com.gps_g6.bestbiddertcg.feature.card.domain.usecase.CreateCardUseCase
import com.gps_g6.bestbiddertcg.feature.card.domain.usecase.GetMyCardsUseCase
import com.gps_g6.bestbiddertcg.feature.profile.session.ProfileManager

/**
 * Factory para crear instancias del ViewModel.
 */
class CreateAuctionViewModelFactory(
    private val createAuctionUseCase: CreateAuctionUseCase,
    private val getMyCardsUseCase: GetMyCardsUseCase,
    private val profileManager: ProfileManager,
    private val createCardUseCase: CreateCardUseCase,
    private val imageReader: CardImageReader
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CreateAuctionViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return CreateAuctionViewModel(
                createAuctionUseCase = createAuctionUseCase,
                getMyCardsUseCase = getMyCardsUseCase,
                profileManager = profileManager,
                createCardUseCase = createCardUseCase,
                imageReader = imageReader
            ) as T
        }

        throw IllegalArgumentException("Unknown ViewModel class")
    }
}