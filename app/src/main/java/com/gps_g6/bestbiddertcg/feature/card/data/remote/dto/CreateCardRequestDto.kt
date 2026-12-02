package com.gps_g6.bestbiddertcg.feature.card.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class CreateCardRequestDto(
    val name: String,
    val category: String,
    val collection: String? = null,
    val num: Int? = null,
    val state: String,
    val description: String? = null
)
