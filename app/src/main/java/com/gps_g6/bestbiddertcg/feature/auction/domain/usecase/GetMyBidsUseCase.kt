package com.gps_g6.bestbiddertcg.feature.auction.domain.usecase

import com.gps_g6.bestbiddertcg.feature.auction.domain.model.AuctionActivity
import com.gps_g6.bestbiddertcg.feature.auction.domain.repository.AuctionRepository

class GetMyBidsUseCase(private val repository: AuctionRepository) {
    suspend operator fun invoke(): List<AuctionActivity> = repository.getMyBids()
}
