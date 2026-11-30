package com.gps_g6.bestbiddertcg.feature.auction.domain.repository

import com.gps_g6.bestbiddertcg.feature.auction.domain.model.Auction
import com.gps_g6.bestbiddertcg.feature.auction.domain.model.AuctionSort
import com.gps_g6.bestbiddertcg.feature.auction.domain.model.AuctionSummary
import com.gps_g6.bestbiddertcg.feature.auction.domain.model.CreateAuction
import com.gps_g6.bestbiddertcg.feature.auction.domain.model.AuctionDetail
import com.gps_g6.bestbiddertcg.feature.auction.domain.model.Bid
import com.gps_g6.bestbiddertcg.feature.auction.domain.model.BidHistoryItem

interface AuctionRepository {

    // Obtener todas las subastas sin filtros.
    suspend fun getAllAuctions(sort: AuctionSort = AuctionSort.ENDING_SOON): List<AuctionSummary>

    // Crear una nueva subasta.
    suspend fun createAuction(request: CreateAuction): Auction

    // Obtener el detalle de una subasta.
    suspend fun getAuctionById(auctionId: String): AuctionDetail

    // Realizar una puja en una subasta.
    suspend fun placeBid(auctionId: String, amount: Double): Bid

    // Obtener el historial de pujas de una subasta, de mayor a menor importe.
    suspend fun getBidHistory(auctionId: String): List<BidHistoryItem>
}
