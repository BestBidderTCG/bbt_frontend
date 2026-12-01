package com.gps_g6.bestbiddertcg.feature.card.domain.usecase

import com.gps_g6.bestbiddertcg.feature.card.domain.repository.CardRepository

class DeleteCardUseCase(
    private val repository: CardRepository
) {
    suspend operator fun invoke(cardId: String) {
        require(cardId.isNotBlank()) {
            "El identificador de la carta es obligatorio."
        }

        repository.deleteCard(cardId)
    }
}
