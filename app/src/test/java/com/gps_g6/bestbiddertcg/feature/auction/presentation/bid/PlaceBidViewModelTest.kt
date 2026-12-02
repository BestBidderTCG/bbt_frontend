
package com.gps_g6.bestbiddertcg.feature.auction.presentation.bid

import com.gps_g6.bestbiddertcg.feature.auction.domain.model.AuctionDetail
import com.gps_g6.bestbiddertcg.feature.auction.domain.model.AuctionStatus
import com.gps_g6.bestbiddertcg.feature.auction.domain.model.Bid
import com.gps_g6.bestbiddertcg.feature.auction.domain.usecase.GetAuctionDetailUseCase
import com.gps_g6.bestbiddertcg.feature.auction.domain.usecase.PlaceBidUseCase
import com.gps_g6.bestbiddertcg.feature.auction.presentation.detail.AuctionDetailUiState
import com.gps_g6.bestbiddertcg.feature.card.domain.model.CardCondition
import com.gps_g6.bestbiddertcg.feature.wallet.domain.model.WalletBalance
import com.gps_g6.bestbiddertcg.feature.wallet.domain.usecase.GetWalletBalanceUseCase
import com.gps_g6.bestbiddertcg.feature.wallet.session.WalletBalanceManager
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
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response

@OptIn(ExperimentalCoroutinesApi::class)
class PlaceBidViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    private lateinit var placeBidUseCase: PlaceBidUseCase
    private lateinit var getAuctionDetailUseCase: GetAuctionDetailUseCase
    private lateinit var getWalletBalanceUseCase: GetWalletBalanceUseCase
    private lateinit var balanceManager: WalletBalanceManager
    private lateinit var viewModel: PlaceBidViewModel

    private val testBid = Bid(
        id = "bid-1",
        auctionId = "auction-1",
        bidderId = "user-1",
        bidderUsername = "testuser",
        amount = 12.5,
        timestamp = "2026-11-30T12:00:00"
    )

    private fun createAuctionState(
        status: AuctionStatus = AuctionStatus.ACTIVE,
        currentBid: Double = 12.0,
        bidCount: Int = 2,
        minimumIncrement: Double = 0.5
    ) = AuctionDetailUiState(
        auctionId = "auction-1",
        cardName = "Pikachu",
        cardCondition = CardCondition.NEAR_MINT,
        status = status,
        currentBid = currentBid,
        bidCount = bidCount,
        minimumIncrement = minimumIncrement
    )

    private fun createAuctionDetail(
        lastBid: Double? = 15.0,
        bidCount: Long = 3,
        status: AuctionStatus = AuctionStatus.ACTIVE
    ) = AuctionDetail(
        id = "auction-1",
        status = status,
        cardName = "Pikachu",
        cardImage = null,
        cardCategory = null,
        cardCollection = null,
        cardNumber = null,
        cardState = CardCondition.NEAR_MINT,
        minPrize = 10.0,
        increment = 0.5,
        lastBid = lastBid,
        bidCount = bidCount,
        startedAt = 0L,
        endsAt = 0L,
        description = null,
        creatorId = "seller-1",
        creatorUsername = "seller",
        creatorAvatarNum = 1,
        isFavorite = false
    )

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)

        placeBidUseCase = mockk()
        getAuctionDetailUseCase = mockk()
        getWalletBalanceUseCase = mockk()
        balanceManager = mockk(relaxed = true)

        coEvery {
            getWalletBalanceUseCase()
        } returns WalletBalance(amount = 100.0)

        viewModel = PlaceBidViewModel(
            placeBidUseCase = placeBidUseCase,
            getAuctionDetailUseCase = getAuctionDetailUseCase,
            getWalletBalanceUseCase = getWalletBalanceUseCase,
            balanceManager = balanceManager
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `auction data is initialized correctly`() =
        runTest(testDispatcher) {

            viewModel.initialize(createAuctionState())
            advanceUntilIdle()

            val state = viewModel.uiState.value

            assertEquals("auction-1", state.auctionId)
            assertEquals("Pikachu", state.cardName)
            assertEquals(12.0, state.currentBid, 0.0)
            assertEquals(0.5, state.minimumIncrement, 0.0)
            assertEquals(12.5, state.minimumAllowedBid, 0.0)
            assertTrue(state.hasBids)
            assertFalse(state.isLoading)
            assertFalse(state.isAuctionFinished)
            assertEquals(100.0, state.walletBalance!!, 0.0)
            assertFalse(state.isWalletBalanceLoading)
            assertFalse(state.walletBalanceError)
        }

    @Test
    fun `valid bid is sent successfully`() =
        runTest(testDispatcher) {

            coEvery {
                placeBidUseCase("auction-1", 12.5)
            } returns testBid

            viewModel.initialize(createAuctionState())
            advanceUntilIdle()

            viewModel.updateBidAmount("12.5")
            viewModel.placeBid()

            assertTrue(viewModel.uiState.value.isLoading)

            advanceUntilIdle()

            val state = viewModel.uiState.value

            assertFalse(state.isLoading)
            assertTrue(state.isBidSuccessful)
            assertNull(state.errorMessage)
            assertEquals(100.0, state.walletBalance!!, 0.0)

            coVerify(exactly = 1) {
                placeBidUseCase("auction-1", 12.5)
            }
        }

    @Test
    fun `bid below minimum amount is rejected`() =
        runTest(testDispatcher) {

            viewModel.initialize(createAuctionState())
            advanceUntilIdle()

            viewModel.updateBidAmount("12.0")
            viewModel.placeBid()

            advanceUntilIdle()

            val state = viewModel.uiState.value

            assertEquals(
                "Introduce un importe válido.",
                state.errorMessage
            )
            assertFalse(state.isLoading)

            coVerify(exactly = 0) {
                placeBidUseCase(any(), any())
            }
        }

    @Test
    fun `empty bid amount is rejected`() =
        runTest(testDispatcher) {

            viewModel.initialize(createAuctionState())
            advanceUntilIdle()

            viewModel.updateBidAmount("")
            viewModel.placeBid()

            advanceUntilIdle()

            assertEquals(
                "Introduce un importe válido.",
                viewModel.uiState.value.errorMessage
            )

            coVerify(exactly = 0) {
                placeBidUseCase(any(), any())
            }
        }

    @Test
    fun `finished auction does not accept bids`() =
        runTest(testDispatcher) {

            viewModel.initialize(
                createAuctionState(
                    status = AuctionStatus.FINISHED
                )
            )
            advanceUntilIdle()

            viewModel.updateBidAmount("20.0")
            viewModel.placeBid()

            advanceUntilIdle()

            val state = viewModel.uiState.value

            assertTrue(state.isAuctionFinished)
            assertFalse(state.isLoading)
            assertFalse(state.isBidSuccessful)

            coVerify(exactly = 0) {
                placeBidUseCase(any(), any())
            }
        }

    @Test
    fun `bid above wallet balance is rejected`() =
        runTest(testDispatcher) {

            coEvery {
                getWalletBalanceUseCase()
            } returns WalletBalance(amount = 10.0)

            viewModel.initialize(createAuctionState())
            advanceUntilIdle()

            viewModel.updateBidAmount("12.5")
            viewModel.placeBid()

            advanceUntilIdle()

            val state = viewModel.uiState.value

            assertEquals(10.0, state.walletBalance!!, 0.0)
            assertFalse(state.isBidSuccessful)

            assertEquals(
                "No tienes saldo suficiente para realizar esta puja.",
                state.errorMessage
            )

            coVerify(exactly = 0) {
                placeBidUseCase(any(), any())
            }
        }

    @Test
    fun `bid equal to wallet balance is allowed`() =
        runTest(testDispatcher) {

            coEvery {
                getWalletBalanceUseCase()
            } returns WalletBalance(amount = 12.5)

            coEvery {
                placeBidUseCase("auction-1", 12.5)
            } returns testBid

            viewModel.initialize(createAuctionState())
            advanceUntilIdle()

            viewModel.updateBidAmount("12.5")
            viewModel.placeBid()

            advanceUntilIdle()

            assertTrue(viewModel.uiState.value.isBidSuccessful)

            coVerify(exactly = 1) {
                placeBidUseCase("auction-1", 12.5)
            }
        }

    @Test
    fun `two quick clicks send only one bid`() =
        runTest(testDispatcher) {

            coEvery {
                placeBidUseCase("auction-1", 12.5)
            } returns testBid

            viewModel.initialize(createAuctionState())
            advanceUntilIdle()

            viewModel.updateBidAmount("12.5")

            viewModel.placeBid()
            viewModel.placeBid()

            advanceUntilIdle()

            coVerify(exactly = 1) {
                placeBidUseCase("auction-1", 12.5)
            }

            assertTrue(
                viewModel.uiState.value.isBidSuccessful
            )
        }

    @Test
    fun `successful result can be handled`() =
        runTest(testDispatcher) {

            coEvery {
                placeBidUseCase(any(), any())
            } returns testBid

            viewModel.initialize(createAuctionState())
            advanceUntilIdle()

            viewModel.updateBidAmount("12.5")
            viewModel.placeBid()

            advanceUntilIdle()

            assertTrue(
                viewModel.uiState.value.isBidSuccessful
            )

            viewModel.onBidSuccessfulHandled()

            assertFalse(
                viewModel.uiState.value.isBidSuccessful
            )
        }

    @Test
    fun `backend error message is displayed`() =
        runTest(testDispatcher) {

            val response = Response.error<Any>(
                400,
                """{"message":"La puja ha sido superada"}"""
                    .toResponseBody("application/json".toMediaType())
            )

            coEvery {
                placeBidUseCase(any(), any())
            } throws HttpException(response)

            coEvery {
                getAuctionDetailUseCase("auction-1")
            } returns createAuctionDetail()

            viewModel.initialize(createAuctionState())
            advanceUntilIdle()

            viewModel.updateBidAmount("12.5")
            viewModel.placeBid()

            advanceUntilIdle()

            val state = viewModel.uiState.value

            assertFalse(state.isLoading)
            assertEquals(
                "La puja ha sido superada",
                state.errorMessage
            )
            assertTrue(state.hasOutbid)
            assertEquals(15.0, state.currentBid, 0.0)
        }

    @Test
    fun `server error displays generic message`() =
        runTest(testDispatcher) {

            val response = Response.error<Any>(
                500,
                "".toResponseBody(null)
            )

            coEvery {
                placeBidUseCase(any(), any())
            } throws HttpException(response)

            coEvery {
                getAuctionDetailUseCase("auction-1")
            } returns createAuctionDetail()

            viewModel.initialize(createAuctionState())
            advanceUntilIdle()

            viewModel.updateBidAmount("12.5")
            viewModel.placeBid()

            advanceUntilIdle()

            val state = viewModel.uiState.value

            assertFalse(state.isLoading)
            assertEquals(
                "No se ha podido realizar la puja. Inténtalo de nuevo.",
                state.errorMessage
            )
        }

    @Test
    fun `connection error is handled correctly`() =
        runTest(testDispatcher) {

            coEvery {
                placeBidUseCase(any(), any())
            } throws RuntimeException("Connection error")

            viewModel.initialize(createAuctionState())
            advanceUntilIdle()

            viewModel.updateBidAmount("12.5")
            viewModel.placeBid()

            advanceUntilIdle()

            val state = viewModel.uiState.value

            assertFalse(state.isLoading)
            assertFalse(state.isBidSuccessful)
            assertNotNull(state.errorMessage)
        }

    @Test
    fun `boosted flag is preserved when initializing a bid`() =
        runTest(testDispatcher) {

            viewModel.initialize(
                createAuctionState().copy(boosted = true)
            )
            advanceUntilIdle()

            assertTrue(viewModel.uiState.value.boosted)

            viewModel.initialize(
                createAuctionState().copy(boosted = false)
            )
            advanceUntilIdle()

            assertFalse(viewModel.uiState.value.boosted)
        }
}
