package com.gps_g6.bestbiddertcg.feature.profile.presentation

import com.gps_g6.bestbiddertcg.feature.auction.domain.model.AuctionStatus
import com.gps_g6.bestbiddertcg.feature.auction.presentation.BidOutcome
import com.gps_g6.bestbiddertcg.feature.card.domain.model.CardCategory

object ProfileSampleData {

    val profile = ProfileUiState(
        username = "EntrenadoraTCG",
        email = "coleccionista@example.com",
        cardsCount = 24,
        auctionsCount = 5,
        bidsCount = 4,
        collection = (1..24).map { index ->
            CollectionCardUiModel(
                id = index.toString(),
                name = "Piplup",
                category = CardCategory.POKEMON
            )
        },
        bids = listOf(
            AuctionUiModel("bid-1", "Piplup", "45,00 €", AuctionStatus.ACTIVE, "", bidOutcome = BidOutcome.LEADING),
            AuctionUiModel("bid-2", "Piplup", "32,00 €", AuctionStatus.ACTIVE, "", bidOutcome = BidOutcome.OUTBID),
            AuctionUiModel("bid-3", "Piplup", "45,00 €", AuctionStatus.FINISHED, "", bidOutcome = BidOutcome.WON),
            AuctionUiModel("bid-4", "Piplup", "15,00 €", AuctionStatus.FINISHED, "", bidOutcome = BidOutcome.LOST)
        ),
        auctions = listOf(
            AuctionUiModel(
                id = "1",
                cardName = "Piplup",
                price = "45,00 €",
                status = AuctionStatus.ACTIVE,
                detail = "2 h 35 min"
            ),
            AuctionUiModel(
                id = "2",
                cardName = "Piplup",
                price = "18,00 €",
                status = AuctionStatus.UPCOMING,
                detail = "Inicio: 30/10/2026, 18h00"
            ),
            AuctionUiModel(
                id = "3",
                cardName = "Piplup",
                price = "28,00 €",
                status = AuctionStatus.FINISHED,
                detail = "Ganador: @ArianaGrande"
            )
        )
    )

}