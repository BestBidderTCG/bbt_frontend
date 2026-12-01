package com.gps_g6.bestbiddertcg.feature.card.presentation.create

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.gps_g6.bestbiddertcg.feature.card.data.local.CardImageReader
import com.gps_g6.bestbiddertcg.feature.card.domain.usecase.CreateCardUseCase

class AddCardViewModelFactory(
    private val createCardUseCase: CreateCardUseCase,
    private val imageReader: CardImageReader
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        require(modelClass.isAssignableFrom(AddCardViewModel::class.java))

        return AddCardViewModel(
            createCardUseCase = createCardUseCase,
            imageReader = imageReader
        ) as T
    }
}
