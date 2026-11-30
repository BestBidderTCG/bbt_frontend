package com.gps_g6.bestbiddertcg.feature.card.domain.model

data class UpdateCard(
    val name: String,
    val category: CardCategory,
    val collection: CardCollection?,
    val num: Int?,
    val state: CardCondition,
    val description: String?
)
