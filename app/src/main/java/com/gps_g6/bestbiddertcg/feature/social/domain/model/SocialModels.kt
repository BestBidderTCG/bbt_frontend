package com.gps_g6.bestbiddertcg.feature.social.domain.model

import com.gps_g6.bestbiddertcg.feature.auction.domain.model.AuctionStatus
import com.gps_g6.bestbiddertcg.feature.card.domain.model.CardCategory

data class SocialCollector(val id: String, val username: String, val avatarNum: Int?, val followedByMe: Boolean)

data class SocialStats(val followersCount: Long = 0, val followingCount: Long = 0, val following: Boolean = false)

data class SocialCard(
    val id: String, val name: String, val imageUrl: String?,
    val category: CardCategory? = null
)

typealias SocialAuction = com.gps_g6.bestbiddertcg.feature.auction.domain.model.AuctionActivity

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