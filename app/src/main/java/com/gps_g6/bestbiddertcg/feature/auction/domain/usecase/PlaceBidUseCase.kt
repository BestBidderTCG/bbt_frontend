package com.gps_g6.bestbiddertcg.feature.auction.domain.usecase

import com.gps_g6.bestbiddertcg.feature.auction.domain.model.Bid
import com.gps_g6.bestbiddertcg.feature.auction.domain.repository.AuctionRepository

class PlaceBidUseCase(
    private val repository: AuctionRepository
) {
    suspend operator fun invoke(
        auctionId: String,
        amount: Double
    ): Bid {
        return repository.placeBid(auctionId, amount)
    }
}