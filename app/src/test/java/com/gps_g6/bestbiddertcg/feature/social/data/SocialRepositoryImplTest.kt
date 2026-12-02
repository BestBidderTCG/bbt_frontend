package com.gps_g6.bestbiddertcg.feature.social.data

import com.gps_g6.bestbiddertcg.feature.social.presentation.toUi
import com.gps_g6.bestbiddertcg.feature.auction.data.remote.dto.AuctionSummaryDto
import com.gps_g6.bestbiddertcg.feature.auction.domain.model.AuctionStatus
import com.gps_g6.bestbiddertcg.feature.card.data.remote.dto.CardSummaryDto
import com.gps_g6.bestbiddertcg.feature.card.domain.model.CardCategory
import com.gps_g6.bestbiddertcg.feature.social.presentation.toProfileUi
import com.gps_g6.bestbiddertcg.feature.social.data.remote.SocialApi
import com.gps_g6.bestbiddertcg.feature.social.data.remote.dto.*
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import java.io.IOException
import kotlinx.serialization.json.Json
import kotlinx.serialization.decodeFromString
import retrofit2.http.GET

class SocialRepositoryImplTest {
    private val api = mockk<SocialApi>()
    private val repository = SocialRepositoryImpl(api)

    @Test
    fun `feed loads all pages and maps real auction status`() = runBlocking {
        coEvery { api.myStats() } returns FollowStatsDto(0, 51, false)
        coEvery { api.following(0, 50) } returns (1..50).map {
            FollowListItemDto("user-$it", "User $it", null, true)
        }
        coEvery { api.following(1, 50) } returns listOf(FollowListItemDto("user-51", "User 51", 1, true))
        coEvery { api.followers(0, 50) } returns emptyList()
        coEvery { api.feed() } returns listOf(AuctionSummaryDto(
            id = "a", cardName = "Pikachu", cardImage = "", currentBid = 10.0,
            remainingDays = 1, cardState = "NEW", cardCategory = "Pokemon", status = "IN_PROGRESS", boosted = true))

        val feed = repository.getFeed()
        assertEquals(51, feed.following.size)
        assertEquals(51L, feed.stats.followingCount)
        assertEquals(AuctionStatus.ACTIVE, feed.auctions.single().status)
        assertEquals("a", feed.auctions.single().auctionId)
        assertTrue(feed.auctions.single().toUi().boosted)
        coVerify(exactly = 1) { api.following(1, 50) }
    }

    @Test
    fun `follow and unfollow dispatch to correct operations`() = runBlocking {
        coEvery { api.follow("user-2") } returns Unit
        coEvery { api.unfollow("user-2") } returns Unit
        repository.setFollowing("user-2", true)
        repository.setFollowing("user-2", false)
        coVerify(exactly = 1) { api.follow("user-2") }
        coVerify(exactly = 1) { api.unfollow("user-2") }
    }

    @Test
    fun `public profile keeps repeated bids distinct and follows backend stats`() = runBlocking {
        coEvery { api.collector("u") } returns PublicCollectorDto("u", "User", 1, "Bio")
        coEvery { api.stats("u") } returns FollowStatsDto(3, 5, true)
        coEvery { api.cards("u") } returns emptyList()
        coEvery { api.auctions("u") } returns emptyList()
        coEvery { api.bids("u") } returns listOf(
            CollectorBidDto("a", "Pikachu", "", 12.0, "IN_PROGRESS", true, boosted = true),
            CollectorBidDto("a", "Pikachu", "", 10.0, "IN_PROGRESS", false, boosted = true))
        val profile = repository.getCollector("u")
        assertTrue(profile.stats.following)
        assertEquals(2, profile.bids.size)
        assertEquals(2, profile.bids.map { it.id }.distinct().size)
        assertTrue(profile.bids.all { it.auctionId == "a" })
        assertTrue(profile.bids.all { it.toUi().boosted })
        assertEquals("Bio", profile.description)
    }
    @Test
    fun `failed public auctions does not block profile and following`() = runBlocking {
        coEvery { api.collector("u") } returns PublicCollectorDto("u", "User", 1, "Bio")
        coEvery { api.stats("u") } returns FollowStatsDto(3, 5, true)
        coEvery { api.cards("u") } returns emptyList()
        coEvery { api.auctions("u") } throws IOException("Not available")
        coEvery { api.bids("u") } returns listOf(
            CollectorBidDto("a", "Pikachu", "", 12.0, "IN_PROGRESS", true))
        val profile = repository.getCollector("u")
        assertTrue(profile.auctionsUnavailable)
        assertTrue(profile.stats.following)
        assertEquals(1, profile.bids.size)
        assertTrue(profile.auctions.isEmpty())
    }

    @Test
    fun `public auction contract decodes all states and uses actual routes`() = runBlocking {
        val payload = """[
            {"id":"a","cardName":"Charizard","cardImage":"","status":"UPCOMING","minPrize":20.0,"currentBid":20.0,"startedAt":1795996800000,"endsAt":1796601600000,"winnerUsername":null,"boosted":true},
            {"id":"b","cardName":"Pikachu","cardImage":"","status":"IN_PROGRESS","minPrize":10.0,"currentBid":35.5,"startedAt":1795900000000,"endsAt":1796601600000,"winnerUsername":null},
            {"id":"c","cardName":"Umbreon","cardImage":"","status":"FINISHED","minPrize":15.0,"currentBid":40.0,"startedAt":1795100000000,"endsAt":1795700000000,"winnerUsername":"user2"}
        ]"""
        val auctions = Json.decodeFromString<List<CollectorAuctionDto>>(payload)
        coEvery { api.collector("u") } returns PublicCollectorDto("u", "User", 1, null)
        coEvery { api.stats("u") } returns FollowStatsDto(0, 0, false)
        coEvery { api.cards("u") } returns emptyList()
        coEvery { api.auctions("u") } returns auctions
        coEvery { api.bids("u") } returns emptyList()
        val profile = repository.getCollector("u")
        assertFalse(profile.auctionsUnavailable)
        assertEquals(listOf(true, false, false), profile.auctions.map { it.toUi().boosted })
        assertEquals(listOf(AuctionStatus.UPCOMING, AuctionStatus.ACTIVE, AuctionStatus.FINISHED), profile.auctions.map { it.status })
        assertEquals(1795996800000L, profile.auctions.first().startsAt)
        assertEquals(20.0, profile.auctions[0].amount, 0.001)
        assertEquals(35.5, profile.auctions[1].amount, 0.001)
        assertEquals("user2", profile.auctions[2].winner)
        assertEquals(40.0, profile.auctions[2].amount, 0.001)
        val routes = SocialApi::class.java.methods.associate { it.name to it.getAnnotation(GET::class.java)?.value }
        assertEquals("api/auction/user/{id}", routes["auctions"])
        assertEquals("api/bid/user/{id}", routes["bids"])
    }
    @Test
    fun `public collection keeps categories for local filtering`() = runBlocking {
        coEvery { api.collector("u") } returns PublicCollectorDto("u", "User")
        coEvery { api.stats("u") } returns FollowStatsDto(0, 0, false)
        coEvery { api.auctions("u") } returns emptyList()
        coEvery { api.bids("u") } returns emptyList()
        coEvery { api.cards("u") } returns listOf(
            CardSummaryDto("p", "Pikachu", "", "Pokémon"),
            CardSummaryDto("m", "Black Lotus", "", "Magic"),
            CardSummaryDto("r", "Jinx", "", "Riftbound"),
            CardSummaryDto("x", "Otra", "", "Desconocida")
        )
        val profile = repository.getCollector("u").toProfileUi()
        assertEquals(4, profile.cardsCount)
        assertEquals(listOf(CardCategory.POKEMON, CardCategory.MAGIC, CardCategory.RIFTBOUND, null),
            profile.collection.map { it.category })
        coVerify(exactly = 1) { api.cards("u") }
    }
}