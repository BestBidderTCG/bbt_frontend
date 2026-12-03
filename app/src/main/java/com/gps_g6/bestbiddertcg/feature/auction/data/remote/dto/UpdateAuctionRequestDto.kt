package com.gps_g6.bestbiddertcg.feature.auction.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * DTO para editar una subasta.
 *
 * Los nombres JSON deben coincidir con los que espera el PATCH del backend
 * (los mismos que funcionan en Postman).
 */
@Serializable
data class UpdateAuctionRequestDto(
    val description: String? = null,
    @SerialName("minPrize") val min_prize: Double,
    @SerialName("startedAt") val started_at: String,
    @SerialName("durationInDays") val duration_in_days: Int
)