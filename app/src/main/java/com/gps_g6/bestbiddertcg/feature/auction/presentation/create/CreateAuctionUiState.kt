package com.gps_g6.bestbiddertcg.feature.auction.presentation.create

import com.gps_g6.bestbiddertcg.feature.auction.domain.model.Auction
import com.gps_g6.bestbiddertcg.feature.card.domain.model.CardCategory
import com.gps_g6.bestbiddertcg.feature.card.domain.model.CardCollection
import com.gps_g6.bestbiddertcg.feature.card.domain.model.CardCondition
import com.gps_g6.bestbiddertcg.feature.card.domain.model.CardSummary
import java.time.LocalDateTime

data class NewAuctionCardInput(
    val imageUri: String?,
    val name: String,
    val category: CardCategory?,
    val collection: CardCollection?,
    val number: String,
    val condition: CardCondition?,
    val description: String
)

/**
 * Estado de la pantalla de creación de subastas.
 */
data class CreateAuctionUiState(
    val cards: List<CardSummary> = emptyList(),
    val selectedCard: CardSummary? = null,
    val isLoadingCards: Boolean = false,
    val cardsError: String? = null,
    val startingPrice: String = "",
    val description: String = "",
    val startDateTime: LocalDateTime = defaultStartDateTime(),
    val durationInDays: Int = 3,
    val isCreating: Boolean = false,
    val errorMessage: String? = null,
    val createdAuction: Auction? = null,
    val savedNewCardId: String? = null,
    val lockedCardId: String? = null
)