package com.gps_g6.bestbiddertcg.feature.social.presentation

import com.gps_g6.bestbiddertcg.feature.social.domain.model.*
import com.gps_g6.bestbiddertcg.feature.social.domain.repository.SocialRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class SocialViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private val repository = mockk<SocialRepository>()

    @Before fun setUp() { Dispatchers.setMain(dispatcher) }
    @After fun tearDown() { Dispatchers.resetMain() }

    @Test
    fun `follow refreshes stats from the server`() = runTest(dispatcher) {
        coEvery { repository.getFeed() } returns SocialFeed(stats = SocialStats(followingCount = 1))
        coEvery { repository.setFollowing("u", true) } returns Unit
        val viewModel = SocialViewModel(repository)
        viewModel.setFollowing("u", true)
        advanceUntilIdle()
        assertEquals(1L, viewModel.uiState.value.feed.stats.followingCount)
        assertFalse(viewModel.uiState.value.changingFollow)
        coVerify(exactly = 1) { repository.setFollowing("u", true) }
        coVerify(exactly = 1) { repository.getFeed() }
    }

    @Test
    fun `failed unfollow exposes error instead of inventing new counts`() = runTest(dispatcher) {
        coEvery { repository.getFeed() } returns SocialFeed(stats = SocialStats(followingCount = 1))
        coEvery { repository.setFollowing("u", false) } throws IOException()
        val viewModel = SocialViewModel(repository)
        viewModel.setFollowing("u", false)
        advanceUntilIdle()
        assertNotNull(viewModel.uiState.value.actionError)
        assertEquals(1L, viewModel.uiState.value.feed.stats.followingCount)
        assertFalse(viewModel.uiState.value.changingFollow)
    }

    @Test
    fun `failed feed load can be retried`() = runTest(dispatcher) {
        coEvery { repository.getFeed() } throws IOException()
        val viewModel = SocialViewModel(repository)
        viewModel.loadFeed()
        advanceUntilIdle()
        assertNotNull(viewModel.uiState.value.error)
        coEvery { repository.getFeed() } returns SocialFeed()
        viewModel.loadFeed()
        advanceUntilIdle()
        assertNull(viewModel.uiState.value.error)
        assertFalse(viewModel.uiState.value.loading)
    }

    @Test
    fun `automatic feed requests do not duplicate loads`() = runTest(dispatcher) {
        coEvery { repository.getFeed() } returns SocialFeed()

        val viewModel = SocialViewModel(repository)

        viewModel.loadFeedIfIdle()
        viewModel.loadFeedIfIdle()

        advanceUntilIdle()

        coVerify(exactly = 1) { repository.getFeed() }

        viewModel.loadFeedIfIdle()

        advanceUntilIdle()

        coVerify(exactly = 1) { repository.getFeed() }
    }

    @Test
    fun `explicit feed refresh reloads previously loaded data`() = runTest(dispatcher) {
        coEvery { repository.getFeed() } returns SocialFeed()

        val viewModel = SocialViewModel(repository)

        viewModel.loadFeedIfIdle()
        advanceUntilIdle()

        viewModel.loadFeed()
        advanceUntilIdle()

        coVerify(exactly = 2) { repository.getFeed() }
    }

    @Test
    fun `failed automatic feed load can be retried`() = runTest(dispatcher) {
        coEvery { repository.getFeed() } throws IOException()

        val viewModel = SocialViewModel(repository)

        viewModel.loadFeedIfIdle()
        advanceUntilIdle()

        assertNotNull(viewModel.uiState.value.error)

        coEvery { repository.getFeed() } returns SocialFeed()

        viewModel.loadFeedIfIdle()
        advanceUntilIdle()

        assertNull(viewModel.uiState.value.error)
        coVerify(exactly = 2) { repository.getFeed() }
    }

    @Test
    fun `successful feed refresh returns true`() = runTest(dispatcher) {
        coEvery {
            repository.getFeed()
        } returns SocialFeed()

        val viewModel = SocialViewModel(repository)

        val result = viewModel.loadFeed()
        advanceUntilIdle()

        assertTrue(result.await())
        assertFalse(viewModel.uiState.value.loading)
        assertNull(viewModel.uiState.value.error)

        coVerify(exactly = 1) {
            repository.getFeed()
        }
    }

    @Test
    fun `failed feed refresh returns false`() = runTest(dispatcher) {
        coEvery {
            repository.getFeed()
        } throws IOException("Network error")

        val viewModel = SocialViewModel(repository)

        val result = viewModel.loadFeed()
        advanceUntilIdle()

        assertFalse(result.await())
        assertFalse(viewModel.uiState.value.loading)
        assertNotNull(viewModel.uiState.value.error)

        coVerify(exactly = 1) {
            repository.getFeed()
        }
    }

    @Test
    fun `returning to social refreshes once without duplicating an active request`() =
        runTest(dispatcher) {
            coEvery { repository.getFeed() } returns SocialFeed()

            val viewModel = SocialViewModel(repository)

            viewModel.loadFeedIfIdle()
            advanceUntilIdle()

            viewModel.loadFeedIfIdle(refresh = true)
            viewModel.loadFeedIfIdle(refresh = true)

            advanceUntilIdle()

            coVerify(exactly = 2) { repository.getFeed() }
        }

    @Test
    fun `known boosted auction updates community and repeated bids without network calls`() =
        runTest(dispatcher) {
            val auction = SocialAuction(
                "a",
                "a",
                "Carta",
                null,
                10.0,
                com.gps_g6.bestbiddertcg.feature.auction.domain.model.AuctionStatus.ACTIVE
            )

            val other = auction.copy(id = "b", auctionId = "b")

            coEvery { repository.getFeed() } returns SocialFeed(
                auctions = listOf(auction, other)
            )

            coEvery { repository.getCollector("u") } returns PublicCollector(
                "u",
                "User",
                null,
                null,
                SocialStats(),
                emptyList(),
                listOf(auction),
                listOf(
                    auction.copy(id = "bid1", isBid = true),
                    auction.copy(id = "bid2", isBid = true)
                )
            )

            val viewModel = SocialViewModel(repository)

            viewModel.loadFeed()
            viewModel.loadCollector("u")
            advanceUntilIdle()

            viewModel.markAuctionBoosted("a")

            assertEquals(
                listOf(true, false),
                viewModel.uiState.value.feed.auctions.map { it.boosted }
            )

            assertTrue(
                viewModel.uiState.value.collector!!.auctions.single().boosted
            )

            assertTrue(
                viewModel.uiState.value.collector!!.bids.all { it.boosted }
            )

            coVerify(exactly = 1) { repository.getFeed() }
            coVerify(exactly = 1) { repository.getCollector("u") }
        }

}