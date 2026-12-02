package com.gps_g6.bestbiddertcg.feature.auction.domain.repository

import com.gps_g6.bestbiddertcg.feature.auction.domain.model.Auction
import com.gps_g6.bestbiddertcg.feature.auction.domain.model.AuctionActivity
import com.gps_g6.bestbiddertcg.feature.auction.domain.model.AuctionSort
import com.gps_g6.bestbiddertcg.feature.auction.domain.model.AuctionSummary
import com.gps_g6.bestbiddertcg.feature.auction.domain.model.CreateAuction
import com.gps_g6.bestbiddertcg.feature.auction.domain.model.UpdateAuction
import com.gps_g6.bestbiddertcg.feature.auction.domain.model.AuctionDetail
import com.gps_g6.bestbiddertcg.feature.auction.domain.model.NotificationMode
import kotlinx.coroutines.flow.StateFlow
import com.gps_g6.bestbiddertcg.feature.auction.domain.model.Bid
import com.gps_g6.bestbiddertcg.feature.auction.domain.model.BidHistoryItem

interface AuctionRepository {

    // Lista de favoritos en memoria (se actualiza al cargar, añadir o quitar).
    val favorites: StateFlow<List<AuctionSummary>>

    // Modo de notificación de cada favorito (clave = id de la subasta).
    val favoriteNotificationModes: StateFlow<Map<String, NotificationMode>>

    // Obtener todas las subastas sin filtros.
    suspend fun getAllAuctions(sort: AuctionSort = AuctionSort.ENDING_SOON): List<AuctionSummary>

    // Crear una nueva subasta.
    suspend fun createAuction(request: CreateAuction): Auction

    // Guardar los cambios de una subasta que aún no ha empezado.
    suspend fun updateAuction(request: UpdateAuction)

    // Obtener el detalle de una subasta.
    suspend fun getAuctionById(auctionId: String): AuctionDetail

    // Saldo disponible y saldo restante tras potenciar.
    suspend fun getBoostBalance(): Double
    suspend fun boostAuction(auctionId: String): Double

    // Realizar una puja en una subasta.
    suspend fun placeBid(auctionId: String, amount: Double): Bid

    // Obtener el historial de pujas de una subasta, de mayor a menor importe.
    suspend fun getBidHistory(auctionId: String): List<BidHistoryItem>

    suspend fun getMyAuctions(): List<AuctionActivity>
    suspend fun getMyBids(): List<AuctionActivity>

    // Obtener subastas favoritas (también actualiza `favorites`).
    suspend fun getFavorites(): List<AuctionSummary>

    suspend fun removeFavorite(auctionId: String)
    // Añadir con el elemento completo: lo mete en la lista sin otra llamada.
    suspend fun addFavoriteNotificationMode(auction: AuctionSummary, mode: NotificationMode)
    // Añadir solo con el ID: recarga la lista de favoritos tras el OK.
    suspend fun addFavoriteNotificationMode(auctionId: String, mode: NotificationMode)
    suspend fun changeFavoriteNotificationMode(auctionId: String, mode: NotificationMode)
}