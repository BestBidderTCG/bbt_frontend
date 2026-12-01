package com.gps_g6.bestbiddertcg.feature.card.domain.repository

import com.gps_g6.bestbiddertcg.feature.card.domain.model.Card
import com.gps_g6.bestbiddertcg.feature.card.domain.model.CardSummary
import com.gps_g6.bestbiddertcg.feature.card.domain.model.CreateCard
import com.gps_g6.bestbiddertcg.feature.card.domain.model.CardImageUpload
import com.gps_g6.bestbiddertcg.feature.card.domain.model.UpdateCard

interface CardRepository {
    suspend fun getMyCards(): List<CardSummary>

    suspend fun getCardDetails(cardId: String): Card

    suspend fun createCard(
        card: CreateCard,
        image: CardImageUpload
    ): Card

    suspend fun updateCard(
        cardId: String,
        card: UpdateCard,
        image: CardImageUpload? = null
    ): Card

    suspend fun deleteCard(cardId: String)

}
