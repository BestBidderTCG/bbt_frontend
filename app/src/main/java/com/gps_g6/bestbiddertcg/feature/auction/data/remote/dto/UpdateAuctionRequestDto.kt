package com.gps_g6.bestbiddertcg.feature.auction.data.remote.dto

import kotlinx.serialization.Serializable

/**
 * DTO para editar una subasta.
 */
@Serializable
data class UpdateAuctionRequestDto(
    val description: String? = null,
    val min_prize: Double,
    val started_at: String,
    val duration_in_days: Int
)
