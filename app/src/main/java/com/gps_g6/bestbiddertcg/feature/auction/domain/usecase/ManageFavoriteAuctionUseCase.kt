package com.gps_g6.bestbiddertcg.feature.auction.domain.usecase

import com.gps_g6.bestbiddertcg.feature.auction.domain.model.AuctionSummary
import com.gps_g6.bestbiddertcg.feature.auction.domain.model.NotificationMode
import com.gps_g6.bestbiddertcg.feature.auction.domain.repository.AuctionRepository
import kotlinx.coroutines.flow.StateFlow

class ManageFavoriteAuctionUseCase(
    private val repository: AuctionRepository
) {
    // Lista de favoritos en memoria; cambia sola al añadir o quitar.
    val favourites: StateFlow<List<AuctionSummary>> = repository.favourites

    val notificationModes: StateFlow<Map<String, NotificationMode>> =
        repository.favouriteNotificationModes

    // Quitar de favoritos.
    suspend operator fun invoke(auctionId: String) {
        repository.removeFavorite(auctionId)
    }

    // Añadir a favoritos (recibe la subasta para meterla en la lista sin otra llamada).
    suspend operator fun invoke(auction: AuctionSummary, mode: NotificationMode) {
        repository.addFavoriteNotificationMode(auction, mode)
    }

    // Añadir a favoritos solo con el ID (recarga la lista tras el OK).
    suspend operator fun invoke(auctionId: String, mode: NotificationMode) {
        repository.addFavoriteNotificationMode(auctionId, mode)
    }

    suspend fun update(auctionId: String, mode: NotificationMode) {
        repository.changeFavoriteNotificationMode(auctionId, mode)
    }
}