package com.gps_g6.bestbiddertcg.feature.auction.presentation.detail

import com.gps_g6.bestbiddertcg.R
import com.gps_g6.bestbiddertcg.feature.auction.domain.model.AuctionStatus
import com.gps_g6.bestbiddertcg.feature.auction.domain.model.BidHistoryItem
import org.junit.Assert.*
import org.junit.Test

class AuctionHistoryUiStateTest {
    private val winner = BidHistoryItem("user-1", "PokeCollector", 1, 45.0)
    private val previous = BidHistoryItem("user-1", "PokeCollector", 1, 25.0)

    private val base = AuctionDetailUiState(
        currentUserId = "user-2", startingPrice = 10.0, currentBid = 45.0,
        bidCount = 2, bidHistory = listOf(winner, previous)
    )

    @Test
    fun `history access follows ownership status and bids`() {
        for (isOwner in listOf(true, false)) {
            for (status in AuctionStatus.entries) {
                for (hasBids in listOf(true, false)) {
                    val state = base.copy(status = status, isOwner = isOwner,
                        bidCount = if (hasBids) 2 else 0,
                        bidHistory = if (hasBids) base.bidHistory else emptyList())
                    val expected = when (status) {
                        AuctionStatus.UPCOMING -> false
                        AuctionStatus.ACTIVE -> true
                        AuctionStatus.FINISHED -> !isOwner || hasBids
                    }
                    assertEquals(expected, state.canViewHistory)
                    assertEquals(!isOwner && status == AuctionStatus.ACTIVE && !hasBids, state.canBidFromEmptyHistory)
                }
            }
        }
    }

    @Test
    fun `only highest bid has indicator even when same bidder appears twice`() {
        assertEquals(R.string.auction_history_highest_bid, base.bidIndicatorRes(0))
        assertNull(base.bidIndicatorRes(1))
        val leading = base.copy(currentUserId = "user-1")
        assertTrue(leading.isMyBid(previous))
        assertEquals(R.string.auction_history_you_lead, leading.bidIndicatorRes(0))
        assertNull(leading.bidIndicatorRes(1))
        val finished = leading.copy(status = AuctionStatus.FINISHED)
        assertTrue(finished.isCurrentUserWinner)
        assertEquals(R.string.auction_history_you_won, finished.bidIndicatorRes(0))
        assertEquals(R.string.auction_history_winning_bid, finished.copy(currentUserId = "user-2").bidIndicatorRes(0))
    }

    @Test
    fun `finished owner gets sale price and other user gets winning bid price`() {
        val finished = base.copy(status = AuctionStatus.FINISHED)
        assertEquals(R.string.auction_history_winning_bid, finished.priceLabelRes)
        assertEquals(R.string.auction_history_sale_price, finished.copy(isOwner = true).priceLabelRes)
        assertEquals(45.0, finished.displayedPrice, 0.0)
        val noBids = finished.copy(bidCount = 0, bidHistory = emptyList())
        assertEquals(R.string.auction_history_starting_price, noBids.priceLabelRes)
        assertEquals(10.0, noBids.displayedPrice, 0.0)
        assertEquals(R.string.auction_history_initial_price, noBids.copy(status = AuctionStatus.ACTIVE).priceLabelRes)
    }

    @Test
    fun `history failure suppresses winner indicator and empty history bid action`() {
        val failed = base.copy(status = AuctionStatus.FINISHED, currentUserId = "user-1", bidHistoryError = true)
        assertNull(failed.leadingBid)
        assertNull(failed.bidIndicatorRes(0))
        assertFalse(failed.isCurrentUserWinner)
        assertFalse(failed.copy(status = AuctionStatus.ACTIVE, bidCount = 0).canBidFromEmptyHistory)
    }
}
