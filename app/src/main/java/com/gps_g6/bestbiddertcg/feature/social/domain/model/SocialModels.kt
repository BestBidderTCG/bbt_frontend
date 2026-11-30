package com.gps_g6.bestbiddertcg.feature.social.domain.model

import com.gps_g6.bestbiddertcg.feature.auction.domain.model.AuctionStatus

data class SocialCollector(val id: String, val username: String, val avatarNum: Int?, val followedByMe: Boolean)

data class SocialStats(val followersCount: Long = 0, val followingCount: Long = 0, val following: Boolean = false)

data class SocialCard(val id: String, val name: String, val imageUrl: String?)

data class SocialAuction(
    val id: String, val auctionId: String, val cardName: String, val imageUrl: String?,
    val amount: Double, val status: AuctionStatus, val remainingDays: Int? = null,
    val startsAt: Long? = null, val endsAt: Long? = null, val winner: String? = null,
    val isBid: Boolean = false, val winning: Boolean? = null
)

data class SocialFeed(
    val stats: SocialStats = SocialStats(),
    val following: List<SocialCollector> = emptyList(),
    val followers: List<SocialCollector> = emptyList(),
    val auctions: List<SocialAuction> = emptyList()
)

data class PublicCollector(
    val id: String, val username: String, val avatarNum: Int?, val description: String?,
    val stats: SocialStats, val cards: List<SocialCard>, val auctions: List<SocialAuction>, val bids: List<SocialAuction>,
    val auctionsUnavailable: Boolean = false
)
