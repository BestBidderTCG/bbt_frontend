package com.gps_g6.bestbiddertcg.feature.auction.domain.usecase

import com.gps_g6.bestbiddertcg.feature.auction.domain.model.UpdateAuction
import com.gps_g6.bestbiddertcg.feature.auction.domain.repository.AuctionRepository

// Caso de uso para guardar los cambios de una subasta.
class UpdateAuctionUseCase(
    private val repository: AuctionRepository
) {

    suspend operator fun invoke(request: UpdateAuction) {
        repository.updateAuction(request)
    }
}
