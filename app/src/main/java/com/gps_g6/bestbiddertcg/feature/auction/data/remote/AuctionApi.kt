package com.gps_g6.bestbiddertcg.feature.auction.data.remote

import com.gps_g6.bestbiddertcg.feature.auction.data.remote.dto.AuctionDetailDto
import com.gps_g6.bestbiddertcg.feature.auction.data.remote.dto.AuctionResponseDto
import com.gps_g6.bestbiddertcg.feature.auction.data.remote.dto.AuctionSummaryDto
import com.gps_g6.bestbiddertcg.feature.auction.data.remote.dto.CreateAuctionRequestDto
import com.gps_g6.bestbiddertcg.feature.auction.data.remote.dto.PlaceBidRequestDto
import com.gps_g6.bestbiddertcg.feature.auction.data.remote.dto.BidResponseDto
import com.gps_g6.bestbiddertcg.feature.auction.data.remote.dto.AuctionBidHistoryDto
import com.gps_g6.bestbiddertcg.feature.auction.data.remote.dto.UserBidHistoryDto
import retrofit2.http.GET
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

    // Obtener el detalle de una subasta.
    @GET("api/auction/{id}")
    suspend fun getAuctionById(
        @Path("id") auctionId: String
    ): AuctionDetailDto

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

    // Obtener las pujas del usuario autenticado.
    @GET("api/bid/user/my-bids")
    suspend fun getMyBids(): List<UserBidHistoryDto>

}
