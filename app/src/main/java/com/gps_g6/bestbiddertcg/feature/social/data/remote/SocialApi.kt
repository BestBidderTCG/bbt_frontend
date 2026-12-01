package com.gps_g6.bestbiddertcg.feature.social.data.remote

import com.gps_g6.bestbiddertcg.feature.auction.data.remote.dto.AuctionSummaryDto
import com.gps_g6.bestbiddertcg.feature.card.data.remote.dto.CardSummaryDto
import com.gps_g6.bestbiddertcg.feature.social.data.remote.dto.*
import retrofit2.http.*

interface SocialApi {
    @GET("api/social/me/follow-stats")
    suspend fun myStats(): FollowStatsDto

    @GET("api/social/me/following")
    suspend fun following(@Query("page") page: Int, @Query("size") size: Int): List<FollowListItemDto>

    @GET("api/social/me/followers")
    suspend fun followers(@Query("page") page: Int, @Query("size") size: Int): List<FollowListItemDto>

    @GET("api/social/me/following/auctions")
    suspend fun feed(): List<AuctionSummaryDto>

    @POST("api/social/{id}/follow")
    suspend fun follow(@Path("id") id: String)

    @DELETE("api/social/{id}/follow")
    suspend fun unfollow(@Path("id") id: String)

    @GET("api/social/{id}/follow-stats")
    suspend fun stats(@Path("id") id: String): FollowStatsDto

    @GET("api/users/{id}")
    suspend fun collector(@Path("id") id: String): PublicCollectorDto

    @GET("api/card/user/{id}")
    suspend fun cards(@Path("id") id: String): List<CardSummaryDto>

    @GET("api/auction/user/{id}")
    suspend fun auctions(@Path("id") id: String): List<CollectorAuctionDto>

    @GET("api/bid/user/{id}")
    suspend fun bids(@Path("id") id: String): List<CollectorBidDto>
}
