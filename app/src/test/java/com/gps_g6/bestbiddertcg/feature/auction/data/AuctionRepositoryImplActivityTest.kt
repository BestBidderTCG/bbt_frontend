package com.gps_g6.bestbiddertcg.feature.auction.data

import com.gps_g6.bestbiddertcg.feature.auction.data.remote.AuctionApi
import com.gps_g6.bestbiddertcg.feature.auction.data.remote.dto.UserAuctionDto
import com.gps_g6.bestbiddertcg.feature.auction.data.remote.dto.UserBidHistoryDto
import com.gps_g6.bestbiddertcg.feature.auction.domain.model.AuctionStatus
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import org.junit.Assert.*
import org.junit.Test

class AuctionRepositoryImplActivityTest {
    @Test
    fun `my bids decode backend boolean and preserve order and repeated auctions`() = runTest {
        val json = """[
            {"auctionId":"a","cardName":"Carta","cardImage":"https://example.com/a.jpg","amount":40.0,"status":"FINISHED","iamWinning":true},
            {"auctionId":"a","cardName":"Carta","cardImage":"https://example.com/a.jpg","amount":20.0,"status":"FINISHED","iamWinning":false},
            {"auctionId":"b","cardName":"Otra","cardImage":"https://example.com/b.jpg","amount":10.5,"status":"IN_PROGRESS","iamWinning":false}
        ]"""
        val api = mockk<AuctionApi>()
        coEvery { api.getMyBids() } returns Json.decodeFromString<List<UserBidHistoryDto>>(json)
        val rows = AuctionRepositoryImpl(api).getMyBids()
        assertEquals(listOf("a", "a", "b"), rows.map { it.auctionId })
        assertEquals(3, rows.map { it.id }.distinct().size)
        assertEquals(listOf(true, false, false), rows.map { it.winning })
        assertEquals(listOf(AuctionStatus.FINISHED, AuctionStatus.FINISHED, AuctionStatus.ACTIVE), rows.map { it.status })
    }

    @Test
    fun `my auctions preserve upcoming active and finished status`() = runTest {
        val api = mockk<AuctionApi>()
        coEvery { api.getMyAuctions() } returns listOf(
            UserAuctionDto("a", "A", "", "UPCOMING", 10.0, 0.0, 1, 2),
            UserAuctionDto("b", "B", "", "IN_PROGRESS", 10.0, 25.0, 1, 2),
            UserAuctionDto("c", "C", "", "FINISHED", 10.0, 30.0, 1, 2, "user2")
        )
        val rows = AuctionRepositoryImpl(api).getMyAuctions()
        assertEquals(listOf(AuctionStatus.UPCOMING, AuctionStatus.ACTIVE, AuctionStatus.FINISHED), rows.map { it.status })
        assertEquals(listOf(10.0, 25.0, 30.0), rows.map { it.amount })
        assertEquals("user2", rows.last().winner)
    }
}
