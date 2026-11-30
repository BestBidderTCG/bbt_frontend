package com.gps_g6.bestbiddertcg.feature.auction.domain.repository

import com.gps_g6.bestbiddertcg.feature.auction.domain.model.Auction
import com.gps_g6.bestbiddertcg.feature.auction.domain.model.AuctionSort
import com.gps_g6.bestbiddertcg.feature.auction.domain.model.AuctionSummary
import com.gps_g6.bestbiddertcg.feature.auction.domain.model.CreateAuction
import com.gps_g6.bestbiddertcg.feature.auction.domain.model.AuctionDetail
import com.gps_g6.bestbiddertcg.feature.auction.domain.model.NotificationMode

interface AuctionRepository {

    // Obtener todas las subastas sin filtros.
    suspend fun getAllAuctions(sort: AuctionSort = AuctionSort.ENDING_SOON): List<AuctionSummary>

    // Crear una nueva subasta.
    suspend fun createAuction(request: CreateAuction): Auction

    // Obtener el detalle de una subasta.
    suspend fun getAuctionById(auctionId: String): AuctionDetail

    // Obtener subastas favoritas
    suspend fun getFavourites(): List<AuctionSummary>

    suspend fun removeFavorite(auctionId: String)
    suspend fun addFavoriteNotificationMode(auctionId: String, mode: NotificationMode)
    suspend fun changeFavoriteNotificationMode(auctionId: String, mode: NotificationMode)
}
