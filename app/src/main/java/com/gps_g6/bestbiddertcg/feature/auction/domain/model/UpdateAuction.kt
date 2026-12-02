package com.gps_g6.bestbiddertcg.feature.auction.domain.model

/**
 * Datos editables de una subasta que aún no ha empezado.
 */
data class UpdateAuction(
    val auctionId: String,
    val description: String?,
    val minPrize: Double,
    val startedAt: String,
    val durationInDays: Int
)
