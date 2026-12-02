package com.gps_g6.bestbiddertcg.feature.auction.presentation

import com.gps_g6.bestbiddertcg.feature.auction.domain.model.AuctionStatus

data class AuctionUiModel(
    val id: String,
    val cardName: String,
    val price: String,
    val status: AuctionStatus,
    val detail: String,
    val imageUrl: String? = null,
    val auctionId: String = id,
    val priceLabel: String? = null,
    val bidOutcome: BidOutcome? = null,
    val boosted: Boolean = false
)

/** Resultado puja independiente del estado de su subasta PARA Q SEA TO DO BONITO. */
enum class BidOutcome { LEADING, OUTBID, WON, LOST, UNKNOWN }