package com.gps_g6.bestbiddertcg.feature.social.data.remote.dto

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

@Serializable
data class FollowListItemDto(val id: String, val username: String, val avatarNum: Int? = null, val followedByMe: Boolean)

@Serializable
data class FollowStatsDto(val followersCount: Long, val followingCount: Long, val following: Boolean)

// El perfil no necesita el correo.
@Serializable
data class PublicCollectorDto(val id: String, val username: String, val avatarNum: Int? = null, val description: String? = null)

@Serializable
data class CollectorAuctionDto(
    val id: String, val cardName: String, val cardImage: String, val status: String,
    val minPrize: Double, val currentBid: Double, val startedAt: Long, val endsAt: Long,
    val winnerUsername: String? = null
)

@Serializable
data class CollectorBidDto(
    val auctionId: String,
    val cardName: String,
    val cardImage: String,
    val amount: Double,
    val status: String,
    @SerialName("iamWinning")
    val iAmWinning: Boolean? = null
)
