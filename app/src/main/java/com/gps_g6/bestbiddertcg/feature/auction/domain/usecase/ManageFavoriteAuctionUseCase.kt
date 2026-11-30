package com.gps_g6.bestbiddertcg.feature.auction.domain.usecase

import com.gps_g6.bestbiddertcg.feature.auction.domain.model.NotificationMode
import com.gps_g6.bestbiddertcg.feature.auction.domain.repository.AuctionRepository

class ManageFavoriteAuctionUseCase(
    private val repository: AuctionRepository
) {
    suspend operator fun invoke(auctionId: String) {
        repository.removeFavorite(auctionId)
    }

    suspend operator fun invoke(auctionId: String, mode: NotificationMode) {
        repository.addFavoriteNotificationMode(auctionId, mode)
    }

    suspend fun update(auctionId: String, mode: NotificationMode) {
        repository.changeFavoriteNotificationMode(auctionId, mode)
    }
}