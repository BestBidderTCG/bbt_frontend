package com.gps_g6.bestbiddertcg.feature.card.presentation.create

data class AddCardUiState(
    val isCreating: Boolean = false,
    val createdCardId: String? = null,
    val errorMessage: String? = null
)
