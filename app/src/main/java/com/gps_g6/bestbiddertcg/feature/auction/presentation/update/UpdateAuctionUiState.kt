package com.gps_g6.bestbiddertcg.feature.auction.presentation.update

import com.gps_g6.bestbiddertcg.feature.card.domain.model.CardCategory
import com.gps_g6.bestbiddertcg.feature.auction.presentation.create.defaultStartDateTime
import java.time.LocalDateTime

/**
 * Estado de la pantalla de edición de subastas.
 */
data class UpdateAuctionUiState(
    val isLoading: Boolean = true,
    val loadError: String? = null,
    // Carta (solo lectura: no se puede cambiar la carta de una subasta).
    val cardName: String = "",
    val cardImage: String? = null,
    val cardCategory: CardCategory? = null,
    // Campos editables.
    val startingPrice: String = "",
    val description: String = "",
    val startDateTime: LocalDateTime = defaultStartDateTime(),
    val durationInDays: Int = 3,
    // Solo se pueden editar subastas que aún no han empezado.
    val isEditable: Boolean = true,
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
    val isSaved: Boolean = false
)
