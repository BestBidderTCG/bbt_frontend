package com.gps_g6.bestbiddertcg.feature.social.presentation

import com.gps_g6.bestbiddertcg.feature.auction.domain.model.AuctionStatus
import com.gps_g6.bestbiddertcg.feature.auction.presentation.BidOutcome
import com.gps_g6.bestbiddertcg.feature.social.domain.model.SocialAuction
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SocialBidPresentationTest {
    private fun bid(status: AuctionStatus, winning: Boolean?) = SocialAuction(
        id = "bid-1", auctionId = "auction-1", cardName = "Piplup", imageUrl = null,
        amount = 45.0, status = status, isBid = true, winning = winning
    )

    @Test
    fun `active and finished bids have distinct visual outcomes`() {
        assertEquals(BidOutcome.LEADING, bid(AuctionStatus.ACTIVE, true).toUi().bidOutcome)
        assertEquals(BidOutcome.OUTBID, bid(AuctionStatus.ACTIVE, false).toUi().bidOutcome)
        assertEquals(BidOutcome.WON, bid(AuctionStatus.FINISHED, true).toUi().bidOutcome)
        assertEquals(BidOutcome.LOST, bid(AuctionStatus.FINISHED, false).toUi().bidOutcome)
        assertEquals(BidOutcome.UNKNOWN, bid(AuctionStatus.ACTIVE, null).toUi().bidOutcome)
        assertEquals(BidOutcome.UNKNOWN, bid(AuctionStatus.FINISHED, null).toUi().bidOutcome)
        assertEquals(BidOutcome.UNKNOWN, bid(AuctionStatus.UPCOMING, true).toUi().bidOutcome)
    }

    @Test
    fun `normal auction retains its existing presentation`() {
        val auction = bid(AuctionStatus.ACTIVE, true).copy(isBid = false, remainingDays = 1).toUi()
        assertNull(auction.bidOutcome)
        assertEquals("1 día", auction.detail)
        assertEquals("auction-1", auction.auctionId)
    }
}
