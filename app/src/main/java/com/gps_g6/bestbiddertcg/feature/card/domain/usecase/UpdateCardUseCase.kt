package com.gps_g6.bestbiddertcg.feature.card.domain.usecase

import com.gps_g6.bestbiddertcg.feature.card.domain.model.Card
import com.gps_g6.bestbiddertcg.feature.card.domain.model.CardImageUpload
import com.gps_g6.bestbiddertcg.feature.card.domain.model.UpdateCard
import com.gps_g6.bestbiddertcg.feature.card.domain.repository.CardRepository

class UpdateCardUseCase(
    private val repository: CardRepository
) {
    suspend operator fun invoke(
        cardId: String,
        card: UpdateCard,
        image: CardImageUpload? = null
    ): Card {
        require(cardId.isNotBlank()) {
            "El identificador de la carta es obligatorio."
        }

        require(card.name.isNotBlank()) {
            "El nombre de la carta es obligatorio."
        }

        require(
            card.collection == null ||
                    card.collection.category == card.category
        ) {
            "La colección no corresponde a la categoría."
        }

        return repository.updateCard(
            cardId = cardId,
            card = card.copy(name = card.name.trim()),
            image = image
        )
    }
}
