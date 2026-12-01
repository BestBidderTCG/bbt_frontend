package com.gps_g6.bestbiddertcg.feature.card.domain.model

data class CreateCard(
    val name: String,
    val category: CardCategory,
    val collection: CardCollection?,
    val num: Int?,
    val state: CardCondition,
    val description: String?
)

data class CardImageUpload(
    val bytes: ByteArray,
    val fileName: String,
    val mimeType: String
)
