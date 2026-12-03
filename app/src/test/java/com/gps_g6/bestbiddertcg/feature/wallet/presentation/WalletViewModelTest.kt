package com.gps_g6.bestbiddertcg.feature.wallet.presentation

import com.gps_g6.bestbiddertcg.feature.wallet.domain.model.HeldBalance
import com.gps_g6.bestbiddertcg.feature.wallet.domain.model.PaymentCard
import com.gps_g6.bestbiddertcg.feature.wallet.domain.model.PaymentCardInput
import com.gps_g6.bestbiddertcg.feature.wallet.domain.model.WalletBalance
import com.gps_g6.bestbiddertcg.feature.wallet.domain.model.WalletTransaction
import com.gps_g6.bestbiddertcg.feature.wallet.domain.usecase.DeletePaymentCardUseCase
import com.gps_g6.bestbiddertcg.feature.wallet.domain.usecase.GetHeldBalanceUseCase
import com.gps_g6.bestbiddertcg.feature.wallet.domain.usecase.GetPaymentCardUseCase
import com.gps_g6.bestbiddertcg.feature.wallet.domain.usecase.GetWalletBalanceUseCase
import com.gps_g6.bestbiddertcg.feature.wallet.domain.usecase.GetWalletTransactionsUseCase
import com.gps_g6.bestbiddertcg.feature.wallet.domain.usecase.RegisterPaymentCardUseCase
import com.gps_g6.bestbiddertcg.feature.wallet.domain.usecase.TopUpWalletUseCase
import com.gps_g6.bestbiddertcg.feature.wallet.domain.usecase.UpdatePaymentCardUseCase
import com.gps_g6.bestbiddertcg.feature.wallet.session.WalletBalanceManager
import com.gps_g6.bestbiddertcg.R
import java.time.LocalDate
import io.mockk.coEvery
import io.mockk.coVerify
import java.time.format.DateTimeFormatter
import java.util.Locale
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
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
class WalletViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    private lateinit var getWalletBalance: GetWalletBalanceUseCase
    private lateinit var getHeldBalance: GetHeldBalanceUseCase
    private lateinit var getWalletTransactions: GetWalletTransactionsUseCase
    private lateinit var topUpWallet: TopUpWalletUseCase
    private lateinit var getPaymentCard: GetPaymentCardUseCase
    private lateinit var registerPaymentCard: RegisterPaymentCardUseCase
    private lateinit var balanceManager: WalletBalanceManager
    private lateinit var updatePaymentCard: UpdatePaymentCardUseCase
    private lateinit var deletePaymentCard: DeletePaymentCardUseCase

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)

        getWalletBalance = mockk()
        getHeldBalance = mockk()
        getWalletTransactions = mockk()
        topUpWallet = mockk()
        getPaymentCard = mockk()
        registerPaymentCard = mockk()
        balanceManager = mockk(relaxed = true)
        updatePaymentCard = mockk()
        deletePaymentCard = mockk()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createCard() = PaymentCard(
        holderName = "TEST USER",
        maskedNumber = "**** **** **** 1234",
        expiryMonth = 12,
        expiryYear = 2028
    )

    private fun createCardInput() = PaymentCardInput(
        cardNumber = "4111111111111111",
        holderName = "TEST USER",
        expiryMonth = 12,
        expiryYear = 2028,
        cvv = "123"
    )

    private fun createTransaction(
        id: String = "transaction-1",
        type: String = "TOP_UP",
        amount: Double = 25.0,
        date: String = "invalid-date"
    ) = WalletTransaction(
        id = id,
        type = type,
        amount = amount,
        balanceAfter = 100.0,
        description = "Wallet movement",
        createdAt = date
    )

    private fun mockInitialWallet(
        balance: Double = 100.0,
        held: Double = 20.0,
        transactions: List<WalletTransaction> = emptyList(),
        card: PaymentCard? = createCard()
    ) {
        coEvery {
            getWalletBalance()
        } returns WalletBalance(balance)

        coEvery {
            getHeldBalance()
        } returns HeldBalance(
            total = held,
            bids = emptyList()
        )

        coEvery {
            getWalletTransactions()
        } returns transactions

        coEvery {
            getPaymentCard()
        } returns card
    }

    private fun createViewModel() = WalletViewModel(
        getWalletBalance,
        getHeldBalance,
        getWalletTransactions,
        topUpWallet,
        getPaymentCard,
        registerPaymentCard,
        balanceManager,
        updatePaymentCard,
        deletePaymentCard
    )

    // INITIAL LOAD

    @Test
    fun `loads wallet data correctly`() = runTest(testDispatcher) {
        mockInitialWallet(
            balance = 150.0,
            held = 35.0
        )

        val viewModel = createViewModel()

        advanceUntilIdle()

        val state = viewModel.uiState.value

        assertEquals(150.0, state.availableBalance, 0.001)
        assertEquals(35.0, state.heldBalance, 0.001)
        assertNotNull(state.paymentCard)
        assertFalse(state.isLoading)
        assertNull(state.error)

        verify(exactly = 1) {
            balanceManager.update(150.0)
        }
    }

    @Test
    fun `loads wallet transactions correctly`() =
        runTest(testDispatcher) {
            val transactions = listOf(
                createTransaction("transaction-1"),
                createTransaction(
                    id = "transaction-2",
                    type = "BID_HOLD",
                    amount = 15.0
                )
            )

            mockInitialWallet(transactions = transactions)

            val viewModel = createViewModel()

            advanceUntilIdle()

            assertEquals(
                2,
                viewModel.uiState.value.transactions.size
            )

            assertEquals(
                "transaction-1",
                viewModel.uiState.value.transactions[0].id
            )

            assertFalse(viewModel.uiState.value.isLoading)
        }

    @Test
    fun `loads wallet without registered payment card`() =
        runTest(testDispatcher) {
            mockInitialWallet(card = null)

            val viewModel = createViewModel()

            advanceUntilIdle()

            assertNull(viewModel.uiState.value.paymentCard)
            assertFalse(viewModel.uiState.value.isLoading)
            assertNull(viewModel.uiState.value.error)
        }

    @Test
    fun `shows error when wallet loading fails`() =
        runTest(testDispatcher) {
            coEvery {
                getWalletBalance()
            } throws IOException()

            val viewModel = createViewModel()

            advanceUntilIdle()

            val state = viewModel.uiState.value

            assertFalse(state.isLoading)
            assertEquals(
                "No se ha podido cargar el monedero.",
                state.error
            )
        }

    @Test
    fun `can retry wallet loading after error`() =
        runTest(testDispatcher) {
            coEvery {
                getWalletBalance()
            } throws IOException() andThen WalletBalance(200.0)

            mockWalletRemainingData()

            val viewModel = createViewModel()

            advanceUntilIdle()

            assertNotNull(viewModel.uiState.value.error)

            viewModel.loadWallet()

            advanceUntilIdle()

            assertEquals(
                200.0,
                viewModel.uiState.value.availableBalance,
                0.001
            )

            assertNull(viewModel.uiState.value.error)
            assertFalse(viewModel.uiState.value.isLoading)
        }

    private fun mockWalletRemainingData() {
        coEvery {
            getHeldBalance()
        } returns HeldBalance(0.0, emptyList())

        coEvery {
            getWalletTransactions()
        } returns emptyList()

        coEvery {
            getPaymentCard()
        } returns null
    }

    // BALANCE TOP UP

    @Test
    fun `tops up wallet successfully`() = runTest(testDispatcher) {
        mockInitialWallet(balance = 100.0)

        coEvery {
            topUpWallet(50.0)
        } returns createTransaction(amount = 50.0)

        coEvery {
            getWalletBalance()
        } returns WalletBalance(150.0)

        val viewModel = createViewModel()

        advanceUntilIdle()

        viewModel.topUp(50.0)

        advanceUntilIdle()

        val state = viewModel.uiState.value

        assertEquals(150.0, state.availableBalance, 0.001)
        assertTrue(state.operationSuccess == true)
        assertFalse(state.isTopUpLoading)
        assertNull(state.error)

        coVerify(exactly = 1) {
            topUpWallet(50.0)
        }
    }

    @Test
    fun `does not top up wallet with zero amount`() =
        runTest(testDispatcher) {
            mockInitialWallet()

            val viewModel = createViewModel()

            advanceUntilIdle()

            viewModel.topUp(0.0)

            advanceUntilIdle()

            coVerify(exactly = 0) {
                topUpWallet(any())
            }

            assertNull(viewModel.uiState.value.operationSuccess)
        }

    @Test
    fun `does not top up wallet with negative amount`() =
        runTest(testDispatcher) {
            mockInitialWallet()

            val viewModel = createViewModel()

            advanceUntilIdle()

            viewModel.topUp(-10.0)

            advanceUntilIdle()

            coVerify(exactly = 0) {
                topUpWallet(any())
            }

            assertNull(viewModel.uiState.value.operationSuccess)
        }

    @Test
    fun `shows error when top up fails`() =
        runTest(testDispatcher) {
            mockInitialWallet()

            coEvery {
                topUpWallet(50.0)
            } throws IOException()

            val viewModel = createViewModel()

            advanceUntilIdle()

            viewModel.topUp(50.0)

            advanceUntilIdle()

            val state = viewModel.uiState.value

            assertEquals(
                "No se ha podido añadir saldo.",
                state.error
            )

            assertEquals(false, state.operationSuccess)
            assertFalse(state.isTopUpLoading)
        }

    // PAYMENT CARD

    @Test
    fun `registers payment card successfully`() =
        runTest(testDispatcher) {
            val input = createCardInput()
            val card = createCard()

            mockInitialWallet()

            coEvery {
                registerPaymentCard(input)
            } returns card

            val viewModel = createViewModel()

            advanceUntilIdle()

            viewModel.registerPaymentCard(input)

            advanceUntilIdle()

            val state = viewModel.uiState.value

            assertTrue(state.operationSuccess == true)
            assertFalse(state.isCardLoading)
            assertNull(state.error)

            coVerify(exactly = 1) {
                registerPaymentCard(input)
            }
        }

    @Test
    fun `updates payment card successfully`() =
        runTest(testDispatcher) {
            val input = createCardInput()
            val updatedCard = createCard().copy(
                holderName = "NEW USER"
            )

            mockInitialWallet()

            coEvery {
                updatePaymentCard(input)
            } returns updatedCard

            coEvery {
                getPaymentCard()
            } returns updatedCard

            val viewModel = createViewModel()

            advanceUntilIdle()

            viewModel.updatePaymentCard(input)

            advanceUntilIdle()

            val state = viewModel.uiState.value

            assertEquals(
                "NEW USER",
                state.paymentCard?.holderName
            )

            assertTrue(state.operationSuccess == true)
            assertFalse(state.isCardLoading)
            assertNull(state.error)

            coVerify(exactly = 1) {
                updatePaymentCard(input)
            }
        }

    @Test
    fun `deletes payment card successfully`() =
        runTest(testDispatcher) {
            mockInitialWallet()

            coEvery {
                deletePaymentCard()
            } returns Unit

            coEvery {
                getPaymentCard()
            } returns null

            val viewModel = createViewModel()

            advanceUntilIdle()

            viewModel.deletePaymentCard()

            advanceUntilIdle()

            val state = viewModel.uiState.value

            assertNull(state.paymentCard)
            assertTrue(state.operationSuccess == true)
            assertFalse(state.isCardLoading)
            assertNull(state.error)

            coVerify(exactly = 1) {
                deletePaymentCard()
            }
        }

    @Test
    fun `shows error when registering payment card fails`() =
        runTest(testDispatcher) {
            val input = createCardInput()

            mockInitialWallet()

            coEvery {
                registerPaymentCard(input)
            } throws IOException()

            val viewModel = createViewModel()

            advanceUntilIdle()

            viewModel.registerPaymentCard(input)

            advanceUntilIdle()

            val state = viewModel.uiState.value

            assertEquals(
                "No se ha podido guardar la tarjeta.",
                state.error
            )

            assertEquals(false, state.operationSuccess)
            assertFalse(state.isCardLoading)
        }

    @Test
    fun `shows error when updating payment card fails`() =
        runTest(testDispatcher) {
            val input = createCardInput()

            mockInitialWallet()

            coEvery {
                updatePaymentCard(input)
            } throws IOException()

            val viewModel = createViewModel()

            advanceUntilIdle()

            viewModel.updatePaymentCard(input)

            advanceUntilIdle()

            val state = viewModel.uiState.value

            assertEquals(
                "No se ha podido guardar la tarjeta.",
                state.error
            )

            assertEquals(false, state.operationSuccess)
            assertFalse(state.isCardLoading)
        }

    @Test
    fun `shows error when deleting payment card fails`() =
        runTest(testDispatcher) {
            mockInitialWallet()

            coEvery {
                deletePaymentCard()
            } throws IOException()

            val viewModel = createViewModel()

            advanceUntilIdle()

            viewModel.deletePaymentCard()

            advanceUntilIdle()

            val state = viewModel.uiState.value

            assertEquals(
                "No se ha podido eliminar la tarjeta.",
                state.error
            )

            assertEquals(false, state.operationSuccess)
            assertFalse(state.isCardLoading)
        }

    // OPERATION RESULT

    @Test
    fun `consumes operation result`() = runTest(testDispatcher) {
        mockInitialWallet()

        coEvery {
            topUpWallet(20.0)
        } returns createTransaction(amount = 20.0)

        val viewModel = createViewModel()

        advanceUntilIdle()

        viewModel.topUp(20.0)

        advanceUntilIdle()

        assertEquals(true, viewModel.uiState.value.operationSuccess)

        viewModel.consumeOperationResult()

        assertNull(viewModel.uiState.value.operationSuccess)
    }

    // MOVEMENT GROUPS

    @Test
    fun `groups movements by date`() = runTest(testDispatcher) {
        val transactions = listOf(
            createTransaction(
                id = "transaction-1",
                date = "2026-11-05T10:00:00"
            ),
            createTransaction(
                id = "transaction-2",
                date = "2026-11-05T12:00:00"
            ),
            createTransaction(
                id = "transaction-3",
                date = "2026-11-06T09:00:00"
            )
        )

        mockInitialWallet(transactions = transactions)

        val viewModel = createViewModel()

        advanceUntilIdle()

        val groups = viewModel.getMovementGroups()

        assertEquals(2, groups.size)
        assertEquals(2, groups[0].movements.size)
        assertEquals(1, groups[1].movements.size)
    }

    @Test
    fun `classifies positive and negative movements correctly`() =
        runTest(testDispatcher) {
            val transactions = listOf(
                createTransaction(
                    id = "top-up",
                    type = "TOP_UP"
                ),
                createTransaction(
                    id = "refund",
                    type = "BID_REFUND"
                ),
                createTransaction(
                    id = "sale",
                    type = "AUCTION_SALE"
                ),
                createTransaction(
                    id = "hold",
                    type = "BID_HOLD"
                ),
                createTransaction(
                    id = "purchase",
                    type = "AUCTION_PURCHASE"
                ),
                createTransaction(
                    id = "boost",
                    type = "AUCTION_BOOST"
                )
            )

            mockInitialWallet(transactions = transactions)

            val viewModel = createViewModel()

            advanceUntilIdle()

            val movements = viewModel.getMovementGroups()
                .flatMap { it.movements }
                .associateBy { it.id }

            assertTrue(movements.getValue("top-up").isPositive)
            assertTrue(movements.getValue("refund").isPositive)
            assertTrue(movements.getValue("sale").isPositive)

            assertFalse(movements.getValue("hold").isPositive)
            assertFalse(movements.getValue("purchase").isPositive)
            assertFalse(movements.getValue("boost").isPositive)
        }

    @Test
    fun `keeps original date when date format is invalid`() =
        runTest(testDispatcher) {
            val transactions = listOf(
                createTransaction(
                    date = "invalid-date"
                )
            )

            mockInitialWallet(transactions = transactions)

            val viewModel = createViewModel()

            advanceUntilIdle()

            val groups = viewModel.getMovementGroups()

            assertEquals(1, groups.size)
            assertEquals("invalid-date", groups.first().date)
        }

    @Test
    fun `shows Hoy for transactions from today`() =
        runTest(testDispatcher) {
            val today = LocalDate.now()

            val transactions = listOf(
                createTransaction(date = "${today}T10:00:00")
            )

            mockInitialWallet(transactions = transactions)

            val viewModel = createViewModel()

            advanceUntilIdle()

            val groups = viewModel.getMovementGroups()

            val expected = "Hoy, " + today.format(
                DateTimeFormatter.ofPattern("d 'de' MMMM", Locale.forLanguageTag("es-ES"))
            )
            assertEquals(expected, groups.first().date)
        }

    @Test
    fun `shows Ayer for transactions from yesterday`() =
        runTest(testDispatcher) {
            val yesterday = LocalDate.now().minusDays(1)

            val transactions = listOf(
                createTransaction(date = "${yesterday}T10:00:00")
            )

            mockInitialWallet(transactions = transactions)

            val viewModel = createViewModel()

            advanceUntilIdle()

            val groups = viewModel.getMovementGroups()

            val expected = "Ayer, " + yesterday.format(
                DateTimeFormatter.ofPattern("d 'de' MMMM", Locale.forLanguageTag("es-ES"))
            )
            assertEquals(expected, groups.first().date)
        }

    @Test
    fun `uses default icon for unknown transaction type`() =
        runTest(testDispatcher) {
            val transactions = listOf(
                createTransaction(type = "UNKNOWN_TYPE")
            )

            mockInitialWallet(transactions = transactions)

            val viewModel = createViewModel()

            advanceUntilIdle()

            val movement = viewModel.getMovementGroups()
                .flatMap { it.movements }
                .first()

            assertEquals(R.drawable.ic_wallet, movement.icon)
        }
}
