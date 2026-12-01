package com.gps_g6.bestbiddertcg.feature.card.domain.usecase

import com.gps_g6.bestbiddertcg.feature.card.domain.model.Card
import com.gps_g6.bestbiddertcg.feature.card.domain.model.CreateCard
import com.gps_g6.bestbiddertcg.feature.card.domain.model.CardImageUpload
import com.gps_g6.bestbiddertcg.feature.card.domain.repository.CardRepository

class CreateCardUseCase(
    private val repository: CardRepository
) {
    suspend operator fun invoke(
        card: CreateCard,
        image: CardImageUpload
    ): Card {
        require(card.name.isNotBlank()) {
            "El nombre de la carta es obligatorio."
        }

        require(image.bytes.isNotEmpty()) {
            "Debes seleccionar una imagen."
        }

        require(
            card.collection == null ||
                    card.collection.category == card.category
        ) {
            "La colección no corresponde a la categoría."
        }

        return repository.createCard(
            card = card.copy(name = card.name.trim()),
            image = image
        )
    }
}
