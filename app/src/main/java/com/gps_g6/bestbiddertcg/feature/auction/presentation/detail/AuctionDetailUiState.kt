package com.gps_g6.bestbiddertcg.feature.auction.presentation.detail

import com.gps_g6.bestbiddertcg.R
import com.gps_g6.bestbiddertcg.feature.auction.domain.model.BidHistoryItem
import com.gps_g6.bestbiddertcg.feature.auction.domain.model.AuctionStatus
import com.gps_g6.bestbiddertcg.feature.auction.domain.model.NotificationMode
import com.gps_g6.bestbiddertcg.feature.card.domain.model.CardCategory
import com.gps_g6.bestbiddertcg.feature.card.domain.model.CardCollection
import com.gps_g6.bestbiddertcg.feature.card.domain.model.CardCondition

/**
 * Contiene los datos de la subasta.
 */
data class AuctionDetailUiState(
    val auctionId: String = "",
    val cardName: String = "",
    val cardImage: String? = null,
    val cardCategory: CardCategory? = null,
    val cardCollection: CardCollection? = null,
    val cardNumber: String = "",

    val status: AuctionStatus = AuctionStatus.ACTIVE,
    val isOwner: Boolean = false,
    val isWinningBid: Boolean = false,

    val currentBid: Double = 0.0,
    val startingPrice: Double = 0.0,
    val bidCount: Int = 0,
    val remainingTime: String = "",
    val countdownTargetMillis: Long = 0L,

    val cardCondition: CardCondition = CardCondition.NEW,
    val minimumIncrement: Double = 0.0,
    val publishedAt: String = "",
    val scheduledStart: String = "",
    val duration: String = "",

    val description: String = "",

    val sellerName: String = "",
    val sellerAvatar: Int = 0,

    val isFavorite: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val sellerId: String? = null,
    val finishedAt: String = "",
    val currentUserId: String? = null,
    val bidHistory: List<BidHistoryItem> = emptyList(),
    val bidHistoryError: Boolean = false,
    val boosted: Boolean = false,
    val notificationMode: NotificationMode = NotificationMode.DEFAULT,
) {
    val canBoost: Boolean get() = isOwner && !boosted &&
            (status == AuctionStatus.ACTIVE || status == AuctionStatus.UPCOMING) &&
            !isLoading && errorMessage == null

    val hasBids: Boolean get() = bidCount > 0

    val canViewHistory: Boolean get() = status != AuctionStatus.UPCOMING &&
            (!isOwner || status == AuctionStatus.ACTIVE || hasBids)

    val leadingBid: BidHistoryItem? get() = bidHistory.firstOrNull()
        ?.takeIf { !bidHistoryError && hasBids && status != AuctionStatus.UPCOMING }

    val isCurrentUserWinner: Boolean get() = status == AuctionStatus.FINISHED &&
            !isOwner && currentUserId != null && leadingBid?.bidderId == currentUserId

    fun isMyBid(bidder: BidHistoryItem): Boolean =
        currentUserId != null && bidder.bidderId == currentUserId

    fun bidIndicatorRes(index: Int): Int? {
        if (index != 0 || leadingBid == null) return null
        val isMe = leadingBid?.let(::isMyBid) == true
        return when {
            status == AuctionStatus.FINISHED && isMe -> R.string.auction_history_you_won
            status == AuctionStatus.FINISHED -> R.string.auction_history_winning_bid
            isMe -> R.string.auction_history_you_lead
            else -> R.string.auction_history_highest_bid
        }
    }

    val canBidFromEmptyHistory: Boolean get() = status == AuctionStatus.ACTIVE &&
            !isOwner && !hasBids && !bidHistoryError

    val priceLabelRes: Int get() = when {
        status == AuctionStatus.UPCOMING -> R.string.auction_history_starting_price
        status == AuctionStatus.FINISHED && !hasBids -> R.string.auction_history_starting_price
        !hasBids -> R.string.auction_history_initial_price
        status == AuctionStatus.ACTIVE -> R.string.auction_history_current_bid
        isOwner -> R.string.auction_history_sale_price
        else -> R.string.auction_history_winning_bid
    }

    val displayedPrice: Double get() = if (status == AuctionStatus.UPCOMING || !hasBids) {
        startingPrice
    } else currentBid
}