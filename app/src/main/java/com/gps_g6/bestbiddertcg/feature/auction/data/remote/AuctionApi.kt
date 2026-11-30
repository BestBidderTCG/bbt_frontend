package com.gps_g6.bestbiddertcg.feature.auction.data.remote

import com.gps_g6.bestbiddertcg.feature.auction.data.remote.dto.AuctionDetailDto
import com.gps_g6.bestbiddertcg.feature.auction.data.remote.dto.AuctionResponseDto
import com.gps_g6.bestbiddertcg.feature.auction.data.remote.dto.AuctionSummaryDto
import com.gps_g6.bestbiddertcg.feature.auction.data.remote.dto.CreateAuctionRequestDto
import retrofit2.http.GET
import retrofit2.http.DELETE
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

    // Obtener el detalle de una subasta.
    @GET("api/auction/{id}")
    suspend fun getAuctionById(
        @Path("id") auctionId: String
    ): AuctionDetailDto

    // Obtener el listado de subastas favoritas.
    @GET("api/auction/favorites")
    suspend fun getFavourites(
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


}
