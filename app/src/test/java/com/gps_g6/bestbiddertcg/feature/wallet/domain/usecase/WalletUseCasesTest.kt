package com.gps_g6.bestbiddertcg.feature.wallet.domain.usecase

import com.gps_g6.bestbiddertcg.feature.wallet.domain.model.HeldBalance
import com.gps_g6.bestbiddertcg.feature.wallet.domain.model.HeldBid
import com.gps_g6.bestbiddertcg.feature.wallet.domain.model.PaymentCard
import com.gps_g6.bestbiddertcg.feature.wallet.domain.model.PaymentCardInput
import com.gps_g6.bestbiddertcg.feature.wallet.domain.model.WalletBalance
import com.gps_g6.bestbiddertcg.feature.wallet.domain.model.WalletTransaction
import com.gps_g6.bestbiddertcg.feature.wallet.domain.repository.WalletRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class WalletUseCasesTest {

    private val repository = mockk<WalletRepository>()

    private val balance = WalletBalance(250.0)

    private val heldBalance = HeldBalance(
        total = 75.0,
        bids = listOf(
            HeldBid(
                auctionId = "auction-1",
                cardName = "Charizard",
                cardImage = "charizard.png",
                amount = 75.0,
                endsAt = "2030-12-31T20:00:00"
            )
        )
    )

    private val transaction = WalletTransaction(
        id = "transaction-1",
        type = "TOP_UP",
        amount = 50.0,
        balanceAfter = 300.0,
        description = "Wallet top up",
        createdAt = "2030-01-15T10:00:00"
    )

    private val paymentCard = PaymentCard(
        holderName = "Test User",
        maskedNumber = "**** **** **** 5678",
        expiryMonth = 12,
        expiryYear = 2030
    )

    private val paymentCardInput = PaymentCardInput(
        cardNumber = "1234567812345678",
        holderName = "Test User",
        expiryMonth = 12,
        expiryYear = 2030,
        cvv = "123"
    )

    @Test
    fun `get wallet balance returns repository result`() = runBlocking {
        coEvery { repository.getBalance() } returns balance

        val result = GetWalletBalanceUseCase(repository)()

        assertEquals(balance, result)
        coVerify(exactly = 1) { repository.getBalance() }
    }

    @Test
    fun `get held balance returns repository result`() = runBlocking {
        coEvery { repository.getHeldBalance() } returns heldBalance

        val result = GetHeldBalanceUseCase(repository)()

        assertEquals(heldBalance, result)
        coVerify(exactly = 1) { repository.getHeldBalance() }
    }

    @Test
    fun `get wallet transactions returns repository result`() = runBlocking {
        val transactions = listOf(transaction)

        coEvery {
            repository.getTransactions()
        } returns transactions

        val result = GetWalletTransactionsUseCase(repository)()

        assertEquals(transactions, result)
        coVerify(exactly = 1) { repository.getTransactions() }
    }

    @Test
    fun `top up wallet sends amount and returns transaction`() = runBlocking {
        coEvery {
            repository.topUp(50.0)
        } returns transaction

        val result = TopUpWalletUseCase(repository)(50.0)

        assertEquals(transaction, result)
        coVerify(exactly = 1) { repository.topUp(50.0) }
    }

    @Test
    fun `get payment card returns saved card`() = runBlocking {
        coEvery {
            repository.getPaymentCard()
        } returns paymentCard

        val result = GetPaymentCardUseCase(repository)()

        assertEquals(paymentCard, result)
        coVerify(exactly = 1) { repository.getPaymentCard() }
    }

    @Test
    fun `get payment card returns null when no card exists`() = runBlocking {
        coEvery {
            repository.getPaymentCard()
        } returns null

        val result = GetPaymentCardUseCase(repository)()

        assertNull(result)
        coVerify(exactly = 1) { repository.getPaymentCard() }
    }

    @Test
    fun `register payment card sends input and returns card`() = runBlocking {
        coEvery {
            repository.registerPaymentCard(paymentCardInput)
        } returns paymentCard

        val result = RegisterPaymentCardUseCase(repository)(paymentCardInput)

        assertEquals(paymentCard, result)
        coVerify(exactly = 1) {
            repository.registerPaymentCard(paymentCardInput)
        }
    }

    @Test
    fun `update payment card sends input and returns card`() = runBlocking {
        coEvery {
            repository.updatePaymentCard(paymentCardInput)
        } returns paymentCard

        val result = UpdatePaymentCardUseCase(repository)(paymentCardInput)

        assertEquals(paymentCard, result)
        coVerify(exactly = 1) {
            repository.updatePaymentCard(paymentCardInput)
        }
    }

    @Test
    fun `delete payment card calls repository`() = runBlocking {
        coEvery {
            repository.deletePaymentCard()
        } returns Unit

        DeletePaymentCardUseCase(repository)()

        coVerify(exactly = 1) {
            repository.deletePaymentCard()
        }
    }
}
