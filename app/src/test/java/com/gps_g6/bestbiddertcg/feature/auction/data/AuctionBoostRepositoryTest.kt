package com.gps_g6.bestbiddertcg.feature.auction.data

import com.gps_g6.bestbiddertcg.feature.auction.data.remote.AuctionApi
import com.gps_g6.bestbiddertcg.feature.auction.data.remote.dto.*
import com.gps_g6.bestbiddertcg.feature.auction.domain.model.AuctionSort
import com.gps_g6.bestbiddertcg.feature.auction.presentation.toActivityUi
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import org.junit.Assert.*
import org.junit.Test
import retrofit2.http.GET
import retrofit2.http.POST

class AuctionBoostRepositoryTest {
    private val api = mockk<AuctionApi>()
    private val repository = AuctionRepositoryImpl(api)
    private val summary = AuctionSummaryDto("a", "Piplup", "", 15.0, 2, "NEW", "Pokémon", status = "IN_PROGRESS", notificationMode = "NONE", boosted = true)

    @Test
    fun `explore uses popularity contract and keeps boosted`() = runTest {
        coEvery { api.getAllAuctions("POPULARITY") } returns listOf(summary, summary.copy(id = "b", boosted = false))
        assertEquals(listOf(true, false), repository.getAllAuctions(AuctionSort.POPULAR).map { it.boosted })
        coVerify(exactly = 1) { api.getAllAuctions("POPULARITY") }
    }

    @Test
    fun `favorite indicator survives response and successful boost updates cached item`() = runTest {
        coEvery { api.getFavorites() } returns listOf(summary.copy(boosted = false), summary.copy(id = "b"))
        coEvery { api.boostAuction("a") } returns BoostAuctionResponseDto("tx", "AUCTION_BOOST", 3.0, 12.0, "Boost", "2026-12-01T22:00:00")
        repository.getFavorites()
        assertEquals(listOf(true, false), repository.favorites.value.map { it.boosted })
        assertEquals(12.0, repository.boostAuction("a"), 0.0)
        assertTrue(repository.favorites.value.all { it.boosted })
        coVerify(exactly = 1) { api.getFavorites() }
        coVerify(exactly = 1) { api.boostAuction("a") }
    }

    @Test
    fun `detail deserializes and maps boost flag`() = runTest {
        val json = """{"id":"a","status":"UPCOMING","cardName":"Piplup","cardImage":"","cardState":"NEW","minPrize":10.0,"increment":1.0,"bidCount":0,"startedAt":1,"endsAt":2,"boosted":true}"""
        coEvery { api.getAuctionById("a") } returns Json.decodeFromString<AuctionDetailDto>(json)
        assertTrue(repository.getAuctionById("a").boosted)
    }

    @Test
    fun `own auctions and bids keep flag through UI mapping`() = runTest {
        coEvery { api.getMyAuctions() } returns listOf(UserAuctionDto("a", "A", "", "UPCOMING", 10.0, 10.0, 1, 2, boosted = true))
        coEvery { api.getMyBids() } returns listOf(UserBidHistoryDto("b", "B", "", 20.0, "FINISHED", true, boosted = true))
        assertTrue(repository.getMyAuctions().single().toActivityUi().boosted)
        assertTrue(repository.getMyBids().single().toActivityUi().boosted)
    }

    @Test
    fun `balance and boost use backend paths and response fields`() = runTest {
        coEvery { api.getBoostBalance() } returns Json.decodeFromString<BoostBalanceDto>("""{"balance":15.0}""")
        assertEquals(15.0, repository.getBoostBalance(), 0.0)
        val result = Json.decodeFromString<BoostAuctionResponseDto>("""{"id":"tx","type":"AUCTION_BOOST","amount":3.0,"balanceAfter":12.0,"description":"Boost","createdAt":"2026-12-01T22:00:00"}""")
        coEvery { api.boostAuction("a") } returns result
        assertEquals(12.0, repository.boostAuction("a"), 0.0)
        val methods = AuctionApi::class.java.methods.associateBy { it.name }
        assertEquals("api/wallet/balance", requireNotNull(methods.getValue("getBoostBalance").getAnnotation(GET::class.java)).value)
        assertEquals("api/auction/{id}/boost", requireNotNull(methods.getValue("boostAuction").getAnnotation(POST::class.java)).value)
    }
}
