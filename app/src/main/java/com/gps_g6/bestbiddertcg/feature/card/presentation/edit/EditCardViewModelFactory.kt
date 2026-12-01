package com.gps_g6.bestbiddertcg.feature.card.presentation.edit

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.gps_g6.bestbiddertcg.feature.card.data.local.CardImageReader
import com.gps_g6.bestbiddertcg.feature.card.domain.usecase.GetCardDetailsUseCase
import com.gps_g6.bestbiddertcg.feature.card.domain.usecase.UpdateCardUseCase

class EditCardViewModelFactory(
    private val getCardDetailsUseCase: GetCardDetailsUseCase,
    private val updateCardUseCase: UpdateCardUseCase,
    private val imageReader: CardImageReader
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        require(modelClass.isAssignableFrom(EditCardViewModel::class.java))

        return EditCardViewModel(
            getCardDetailsUseCase = getCardDetailsUseCase,
            updateCardUseCase = updateCardUseCase,
            imageReader = imageReader
        ) as T
    }
}
