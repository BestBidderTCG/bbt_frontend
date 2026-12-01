package com.gps_g6.bestbiddertcg.feature.card.presentation.edit

import com.gps_g6.bestbiddertcg.feature.card.domain.model.Card

data class EditCardUiState(
    val card: Card? = null,
    val isLoading: Boolean = true,
    val isSaving: Boolean = false,
    val isSaved: Boolean = false,
    val errorMessage: String? = null
)
