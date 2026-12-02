package com.gps_g6.bestbiddertcg.feature.auction.domain.usecase

import com.gps_g6.bestbiddertcg.feature.auction.domain.repository.AuctionRepository

class BoostAuctionUseCase(private val repository: AuctionRepository) {
    suspend operator fun invoke(auctionId: String): Double = repository.boostAuction(auctionId)
}
