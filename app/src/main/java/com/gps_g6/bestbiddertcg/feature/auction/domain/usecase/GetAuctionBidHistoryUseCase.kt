package com.gps_g6.bestbiddertcg.feature.auction.domain.usecase

import com.gps_g6.bestbiddertcg.feature.auction.domain.model.BidHistoryItem
import com.gps_g6.bestbiddertcg.feature.auction.domain.repository.AuctionRepository

class GetAuctionBidHistoryUseCase(
    private val repository: AuctionRepository
) {
    suspend operator fun invoke(auctionId: String): List<BidHistoryItem> {
        return repository.getBidHistory(auctionId)
    }
}