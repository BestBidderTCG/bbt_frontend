package com.gps_g6.bestbiddertcg.feature.auction.domain.usecase

import com.gps_g6.bestbiddertcg.feature.auction.domain.repository.AuctionRepository

class GetBoostBalanceUseCase(private val repository: AuctionRepository) {
    suspend operator fun invoke(): Double = repository.getBoostBalance()
}
