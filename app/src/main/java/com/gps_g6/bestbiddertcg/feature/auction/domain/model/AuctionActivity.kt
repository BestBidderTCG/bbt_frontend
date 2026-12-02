package com.gps_g6.bestbiddertcg.feature.auction.domain.model

/** Actividad de subastas y pujas, compartida por los perfiles. */
data class AuctionActivity(
    val id: String, val auctionId: String, val cardName: String, val imageUrl: String?,
    val amount: Double, val status: AuctionStatus, val remainingDays: Int? = null,
    val startsAt: Long? = null, val endsAt: Long? = null, val winner: String? = null,
    val isBid: Boolean = false, val winning: Boolean? = null,
    val boosted: Boolean = false
)