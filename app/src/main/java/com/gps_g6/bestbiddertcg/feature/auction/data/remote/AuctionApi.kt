package com.gps_g6.bestbiddertcg.feature.auction.data.remote

import com.gps_g6.bestbiddertcg.feature.auction.data.remote.dto.BoostBalanceDto
import com.gps_g6.bestbiddertcg.feature.auction.data.remote.dto.BoostAuctionResponseDto
import com.gps_g6.bestbiddertcg.feature.auction.data.remote.dto.AuctionDetailDto
import com.gps_g6.bestbiddertcg.feature.auction.data.remote.dto.AuctionResponseDto
import com.gps_g6.bestbiddertcg.feature.auction.data.remote.dto.AuctionSummaryDto
import com.gps_g6.bestbiddertcg.feature.auction.data.remote.dto.CreateAuctionRequestDto
import com.gps_g6.bestbiddertcg.feature.auction.data.remote.dto.PlaceBidRequestDto
import com.gps_g6.bestbiddertcg.feature.auction.data.remote.dto.BidResponseDto
import com.gps_g6.bestbiddertcg.feature.auction.data.remote.dto.AuctionBidHistoryDto
import com.gps_g6.bestbiddertcg.feature.auction.data.remote.dto.UpdateAuctionRequestDto
import com.gps_g6.bestbiddertcg.feature.auction.data.remote.dto.UserBidHistoryDto
import com.gps_g6.bestbiddertcg.feature.auction.data.remote.dto.UserAuctionDto
import retrofit2.http.GET
import retrofit2.http.DELETE
import retrofit2.http.PUT
import retrofit2.http.PATCH
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query
import retrofit2.http.Path

interface AuctionApi {

    // Obtener todas las subastas.
    @GET("api/auction/all")
    suspend fun getAllAuctions(
        @Query("sort") sort: String? = null
    ): List<AuctionSummaryDto>


    // Crear una nueva subasta.
    @POST("api/auction/create")
    suspend fun createAuction(
        @Body request: CreateAuctionRequestDto
    ): AuctionResponseDto

    // Editar una subasta que aún no ha empezado.
    @PATCH("api/auction/{id}")
    suspend fun updateAuction(
        @Path("id") auctionId: String,
        @Body request: UpdateAuctionRequestDto
    )

    // Obtener el detalle de una subasta.
    @GET("api/auction/{id}")
    suspend fun getAuctionById(
        @Path("id") auctionId: String
    ): AuctionDetailDto

    // Obtener el listado de subastas favoritas.
    @GET("api/auction/favorites")
    suspend fun getFavorites(
    ): List<AuctionSummaryDto>

    // Si usas Retrofit:
    @DELETE("api/auction/{auctionId}/favorite")
    suspend fun removeFavorite(
        @Path("auctionId") auctionId: String
    )

    @PATCH("api/auction/{auctionId}/favorite/{notificationMode}")
    suspend fun changeFavoriteNotificationMode(
        @Path("auctionId") auctionId: String,
        @Path("notificationMode") notificationMode: String
    )

    @POST("api/auction/{auctionId}/favorite/{notificationMode}")
    suspend fun addFavorite(
        @Path("auctionId") auctionId: String,
        @Path("notificationMode") notificationMode: String
    )


    // Consultar el saldo disponible para confirmar la potenciación.
    @GET("api/wallet/balance")
    suspend fun getBoostBalance(): BoostBalanceDto

    // Potenciar una subasta propia.
    @POST("api/auction/{id}/boost")
    suspend fun boostAuction(@Path("id") auctionId: String): BoostAuctionResponseDto

    // Realizar una puja en una subasta.
    @POST("api/bid/{auctionId}")
    suspend fun placeBid(
        @Path("auctionId") auctionId: String,
        @Body request: PlaceBidRequestDto
    ): BidResponseDto

    // Obtener el historial de pujas de una subasta.
    @GET("api/bid/history/{auctionId}")
    suspend fun getBidHistory(
        @Path("auctionId") auctionId: String
    ): List<AuctionBidHistoryDto>

    // Obtener las subastas del usuario autenticado (incluidas finalizadas).
    @GET("api/auction/user/my-auctions")
    suspend fun getMyAuctions(): List<UserAuctionDto>

    // Obtener las pujas del usuario autenticado.
    @GET("api/bid/user/my-bids")
    suspend fun getMyBids(): List<UserBidHistoryDto>

}
