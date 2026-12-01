package com.gps_g6.bestbiddertcg.feature.auction.presentation.detail

import com.gps_g6.bestbiddertcg.feature.auction.domain.model.AuctionDetail
import com.gps_g6.bestbiddertcg.feature.auction.domain.model.AuctionStatus
import com.gps_g6.bestbiddertcg.feature.auction.domain.model.BidHistoryItem
import com.gps_g6.bestbiddertcg.feature.auction.domain.usecase.GetAuctionDetailUseCase
import com.gps_g6.bestbiddertcg.feature.auction.domain.usecase.ManageFavoriteAuctionUseCase
import com.gps_g6.bestbiddertcg.feature.card.domain.model.CardCategory
import com.gps_g6.bestbiddertcg.feature.card.domain.model.CardCollection
import com.gps_g6.bestbiddertcg.feature.card.domain.model.CardCondition
import com.gps_g6.bestbiddertcg.feature.profile.domain.model.Profile
import com.gps_g6.bestbiddertcg.feature.profile.session.ProfileManager
import com.gps_g6.bestbiddertcg.feature.auction.domain.usecase.GetAuctionBidHistoryUseCase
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
import java.time.Instant

/**
 * Pruebas unitarias del ViewModel de detalle de subasta.
 *
 * Comprueba la carga de los datos, la identificación del propietario
 * y la gestión de errores y estados de la subasta.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class AuctionDetailViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    private lateinit var getAuctionDetailUseCase: GetAuctionDetailUseCase
    private lateinit var manageFavoriteAuctionUseCase: ManageFavoriteAuctionUseCase
    private lateinit var profileManager: ProfileManager
    private lateinit var viewModel: AuctionDetailViewModel
    private lateinit var getAuctionBidHistoryUseCase: GetAuctionBidHistoryUseCase

    private val testProfile = Profile(
        id = "user-1",
        username = "testuser",
        email = "test@example.com",
        description = null,
        avatarNum = 1,
        createdAt = "2026-11-05T12:00:00"
    )

    private val sampleHistory = listOf(
        BidHistoryItem("user-1", "testuser", 1, 12.0),
        BidHistoryItem("user-3", "collector", 2, 11.0),
        BidHistoryItem("user-1", "testuser", 1, 10.0)
    )

    private fun createAuctionDetail(
        status: AuctionStatus = AuctionStatus.UPCOMING,
        creatorId: String? = "user-2"
    ): AuctionDetail {
        val now = Instant.now()

        return AuctionDetail(
            id = "auction-1",
            status = status,
            cardName = "Pikachu",
            cardImage = "uploads/pikachu.jpg",
            cardCategory = CardCategory.POKEMON,
            cardCollection = CardCollection.POKEMON_151,
            cardNumber = 25,
            cardState = CardCondition.NEAR_MINT,
            minPrize = 10.0,
            increment = 0.5,
            lastBid = 12.0,
            bidCount = 3,
            startedAt = now.plusSeconds(3600).toEpochMilli(),
            endsAt = now.plusSeconds(86400).toEpochMilli(),
            description = "Test auction",
            creatorId = creatorId,
            creatorUsername = "seller",
            creatorAvatarNum = 2,
            isFavorite = true
        )
    }

    /**
     * Configura el entorno de prueba.
     */
    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)

        getAuctionDetailUseCase = mockk()
        manageFavoriteAuctionUseCase = mockk()
        profileManager = mockk()

        getAuctionBidHistoryUseCase = mockk()
        coEvery { getAuctionBidHistoryUseCase(any()) } returns sampleHistory

        viewModel = AuctionDetailViewModel(
            getAuctionDetailUseCase = getAuctionDetailUseCase,
            manageFavoriteAuctionUseCase = manageFavoriteAuctionUseCase,
            profileManager = profileManager,
            getAuctionBidHistoryUseCase = getAuctionBidHistoryUseCase
        )
    }

    /**
     * Limpia el entorno de prueba.
     */
    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    /**
     * Comprueba que los datos de una subasta se cargan correctamente.
     */
    @Test
    fun `auction detail is loaded successfully`() = runTest(testDispatcher) {
        val auctionDetail = createAuctionDetail()

        coEvery {
            getAuctionDetailUseCase("auction-1")
        } returns auctionDetail

        coEvery {
            profileManager.loadProfile()
        } returns testProfile

        viewModel.loadAuction("auction-1")
        advanceUntilIdle()

        val state = viewModel.uiState.value

        assertEquals("auction-1", state.auctionId)
        assertEquals("Pikachu", state.cardName)
        assertEquals("uploads/pikachu.jpg", state.cardImage)
        assertEquals(CardCollection.POKEMON_151, state.cardCollection)
        assertEquals(CardCategory.POKEMON, state.cardCategory)
        assertEquals(CardCondition.NEAR_MINT, state.cardCondition)
        assertEquals("25", state.cardNumber)
        assertEquals(12.0, state.currentBid, 0.0)
        assertEquals(10.0, state.startingPrice, 0.0)
        assertEquals(3, state.bidCount)
        assertEquals(0.5, state.minimumIncrement, 0.0)
        assertEquals("Test auction", state.description)
        assertEquals("seller", state.sellerName)
        assertEquals(2, state.sellerAvatar)
        assertTrue(state.isFavorite)
        assertFalse(state.isLoading)
        assertNull(state.errorMessage)

        coVerify(exactly = 1) {
            getAuctionDetailUseCase("auction-1")
        }
    }

    /**
     * Comprueba que no se carga una subasta con un identificador vacío.
     */
    @Test
    fun `auction detail with empty id is rejected`() {
        viewModel.loadAuction("")

        val state = viewModel.uiState.value

        assertFalse(state.isLoading)
        assertEquals(
            "El identificador de la subasta no es válido.",
            state.errorMessage
        )

        coVerify(exactly = 0) {
            getAuctionDetailUseCase(any())
        }
    }

    /**
     * Comprueba que se gestiona un error al cargar la subasta.
     */
    @Test
    fun `auction detail loading error is handled correctly`() =
        runTest(testDispatcher) {

            coEvery {
                getAuctionDetailUseCase("auction-1")
            } throws RuntimeException("Connection error")

            viewModel.loadAuction("auction-1")
            advanceUntilIdle()

            val state = viewModel.uiState.value

            assertFalse(state.isLoading)
            assertEquals(
                "No se ha podido cargar el detalle de la subasta.",
                state.errorMessage
            )

            coVerify(exactly = 1) {
                getAuctionDetailUseCase("auction-1")
            }
        }

    /**
     * Comprueba que una subasta propia se identifica correctamente.
     */
    @Test
    fun `own auction is identified correctly`() = runTest(testDispatcher) {
        val auctionDetail = createAuctionDetail(creatorId = "user-1")

        coEvery {
            getAuctionDetailUseCase("auction-1")
        } returns auctionDetail

        coEvery {
            profileManager.loadProfile()
        } returns testProfile

        viewModel.loadAuction("auction-1")
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value.isOwner)
    }

    /**
     * No creador si el usuario autenticado es el propietario.
     */
    @Test
    fun `auction with null creator is identified as own`() = runTest(testDispatcher) {
        coEvery { getAuctionDetailUseCase("auction-1") } returns
                createAuctionDetail(creatorId = null)
        coEvery { profileManager.loadProfile() } returns testProfile

        viewModel.loadAuction("auction-1")
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value.isOwner)
    }

    /**
     * Comprueba que una subasta de otro usuario no se identifica como propia.
     */
    @Test
    fun `another user auction is identified correctly`() =
        runTest(testDispatcher) {

            val auctionDetail = createAuctionDetail(
                creatorId = "user-2"
            )

            coEvery {
                getAuctionDetailUseCase("auction-1")
            } returns auctionDetail

            coEvery {
                profileManager.loadProfile()
            } returns testProfile

            viewModel.loadAuction("auction-1")
            advanceUntilIdle()

            val state = viewModel.uiState.value

            assertFalse(state.isOwner)
            assertEquals("seller", state.sellerName)
        }

    /**
     * Comprueba que una subasta próxima se representa correctamente.
     */
    @Test
    fun `upcoming auction status is mapped correctly`() =
        runTest(testDispatcher) {

            val auctionDetail = createAuctionDetail(
                status = AuctionStatus.UPCOMING
            )

            coEvery {
                getAuctionDetailUseCase("auction-1")
            } returns auctionDetail

            coEvery {
                profileManager.loadProfile()
            } returns testProfile

            viewModel.loadAuction("auction-1")
            advanceUntilIdle()

            val state = viewModel.uiState.value

            assertEquals(
                AuctionStatus.UPCOMING,
                state.status
            )
            assertTrue(state.remainingTime.isNotBlank())
            assertTrue(state.scheduledStart.isNotBlank())
            assertFalse(state.canViewHistory)
            coVerify(exactly = 0) { getAuctionBidHistoryUseCase(any()) }
        }

    /**
     * Comprueba que una subasta activa se representa correctamente.
     */
    @Test
    fun `active auction status is mapped correctly`() =
        runTest(testDispatcher) {

            val auctionDetail = createAuctionDetail(
                status = AuctionStatus.ACTIVE
            )

            coEvery {
                getAuctionDetailUseCase("auction-1")
            } returns auctionDetail

            coEvery {
                profileManager.loadProfile()
            } returns testProfile

            viewModel.loadAuction("auction-1")
            advanceUntilIdle()

            val state = viewModel.uiState.value

            assertEquals(
                AuctionStatus.ACTIVE,
                state.status
            )
            assertTrue(state.remainingTime.isNotBlank())
        }

    @Test
    fun `active history preserves all bids and identifies the leading user`() = runTest(testDispatcher) {
        coEvery { getAuctionDetailUseCase("auction-1") } returns createAuctionDetail(AuctionStatus.ACTIVE)
        coEvery { profileManager.loadProfile() } returns testProfile
        coEvery { getAuctionBidHistoryUseCase("auction-1") } returns sampleHistory.reversed()

        viewModel.loadAuction("auction-1")
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(sampleHistory, state.bidHistory)
        assertTrue(state.isWinningBid)
        assertFalse(state.isCurrentUserWinner)
        assertTrue(state.canViewHistory)
        assertFalse(state.bidHistoryError)
    }

    @Test
    fun `finished auction identifies current user as winner`() = runTest(testDispatcher) {
        coEvery { getAuctionDetailUseCase("auction-1") } returns createAuctionDetail(AuctionStatus.FINISHED)
        coEvery { profileManager.loadProfile() } returns testProfile

        viewModel.loadAuction("auction-1")
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state.isCurrentUserWinner)
        assertFalse(state.isWinningBid)
        assertEquals("user-1", state.leadingBid?.bidderId)
        assertEquals(12.0, state.displayedPrice, 0.0)
        assertTrue(state.finishedAt.isNotBlank())
    }

    @Test
    fun `finished own auction exposes buyer`() = runTest(testDispatcher) {
        coEvery { getAuctionDetailUseCase("auction-1") } returns createAuctionDetail(AuctionStatus.FINISHED, null)
        coEvery { profileManager.loadProfile() } returns testProfile
        val buyer = BidHistoryItem("buyer", "PokeCollector", 2, 12.0)
        coEvery { getAuctionBidHistoryUseCase("auction-1") } returns listOf(buyer, sampleHistory[1], sampleHistory[2].copy(bidderId = "buyer"))

        viewModel.loadAuction("auction-1")
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state.isOwner)
        assertEquals(buyer, state.leadingBid)
        assertTrue(state.canViewHistory)
        assertFalse(state.isCurrentUserWinner)
    }

    @Test
    fun `finished own auction without bids has no history access`() = runTest(testDispatcher) {
        coEvery { getAuctionDetailUseCase("auction-1") } returns createAuctionDetail(AuctionStatus.FINISHED, null).copy(bidCount = 0, lastBid = null)
        coEvery { profileManager.loadProfile() } returns testProfile
        coEvery { getAuctionBidHistoryUseCase("auction-1") } returns emptyList()
        viewModel.loadAuction("auction-1")
        advanceUntilIdle()
        val state = viewModel.uiState.value
        assertFalse(state.canViewHistory)
        assertFalse(state.hasBids)
        assertNull(state.leadingBid)
        assertEquals(10.0, state.displayedPrice, 0.0)
        assertFalse(state.bidHistoryError)
    }

    @Test
    fun `active foreign auction without bids exposes empty history`() = runTest(testDispatcher) {
        coEvery { getAuctionDetailUseCase("auction-1") } returns createAuctionDetail(AuctionStatus.ACTIVE).copy(bidCount = 0, lastBid = null)
        coEvery { profileManager.loadProfile() } returns testProfile
        coEvery { getAuctionBidHistoryUseCase("auction-1") } returns emptyList()
        viewModel.loadAuction("auction-1")
        advanceUntilIdle()
        val state = viewModel.uiState.value
        assertTrue(state.canViewHistory)
        assertTrue(state.bidHistory.isEmpty())
        assertFalse(state.bidHistoryError)
        assertFalse(state.isWinningBid)
    }

    @Test
    fun `history failure does not hide detail or invent winner and retry recovers`() = runTest(testDispatcher) {
        coEvery { getAuctionDetailUseCase("auction-1") } returns createAuctionDetail(AuctionStatus.FINISHED)
        coEvery { profileManager.loadProfile() } returns testProfile
        coEvery { getAuctionBidHistoryUseCase("auction-1") } throws IllegalStateException("Network error")
        viewModel.loadAuction("auction-1")
        advanceUntilIdle()
        assertTrue(viewModel.uiState.value.bidHistoryError)
        assertNull(viewModel.uiState.value.errorMessage)
        assertNull(viewModel.uiState.value.leadingBid)
        assertFalse(viewModel.uiState.value.isCurrentUserWinner)
        coEvery { getAuctionBidHistoryUseCase("auction-1") } returns sampleHistory
        viewModel.loadAuction("auction-1")
        advanceUntilIdle()
        assertFalse(viewModel.uiState.value.bidHistoryError)
        assertTrue(viewModel.uiState.value.isCurrentUserWinner)
    }

    @Test
    fun `inconsistent history never identifies a winner`() = runTest(testDispatcher) {
        coEvery { getAuctionDetailUseCase("auction-1") } returns createAuctionDetail(AuctionStatus.FINISHED)
        coEvery { profileManager.loadProfile() } returns testProfile
        coEvery { getAuctionBidHistoryUseCase("auction-1") } returns sampleHistory.take(1)
        viewModel.loadAuction("auction-1")
        advanceUntilIdle()
        assertTrue(viewModel.uiState.value.bidHistoryError)
        assertNull(viewModel.uiState.value.leadingBid)
    }
}
