package com.gps_g6.bestbiddertcg.feature.social.presentation

import com.gps_g6.bestbiddertcg.feature.auction.domain.model.AuctionStatus
import com.gps_g6.bestbiddertcg.feature.auction.presentation.AuctionUiModel

/** Ejemplos locales */
object SocialSampleData {
    val auctions = listOf(
        AuctionUiModel("1", "Piplup", "45,00 €", AuctionStatus.ACTIVE, "2 h 35 min"),
        AuctionUiModel("2", "Piplup", "10,00 €", AuctionStatus.UPCOMING, "Inicio en 2 días"),
        AuctionUiModel("3", "Piplup", "45,00 €", AuctionStatus.FINISHED, "ArianaGrande"),
        AuctionUiModel("4", "Piplup", "45,00 €", AuctionStatus.ACTIVE, "2 h 35 min"),
        AuctionUiModel("5", "Piplup", "45,00 €", AuctionStatus.ACTIVE, "2 h 35 min"),
        AuctionUiModel("6", "Piplup", "45,00 €", AuctionStatus.ACTIVE, "2 h 35 min")
    )
}
