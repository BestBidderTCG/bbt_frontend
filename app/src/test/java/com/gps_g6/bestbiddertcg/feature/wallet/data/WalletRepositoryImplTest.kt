package com.gps_g6.bestbiddertcg.feature.wallet.data

import com.gps_g6.bestbiddertcg.feature.wallet.data.remote.PaymentCardApi
import com.gps_g6.bestbiddertcg.feature.wallet.data.remote.WalletApi
import com.gps_g6.bestbiddertcg.feature.wallet.data.remote.dto.BalanceDto
import com.gps_g6.bestbiddertcg.feature.wallet.data.remote.dto.HeldBalanceDto
import com.gps_g6.bestbiddertcg.feature.wallet.data.remote.dto.HeldBidDto
import com.gps_g6.bestbiddertcg.feature.wallet.data.remote.dto.PaymentCardDto
import com.gps_g6.bestbiddertcg.feature.wallet.data.remote.dto.PaymentCardRequestDto
import com.gps_g6.bestbiddertcg.feature.wallet.data.remote.dto.TopUpRequestDto
import com.gps_g6.bestbiddertcg.feature.wallet.data.remote.dto.WalletTransactionDto
import com.gps_g6.bestbiddertcg.feature.wallet.domain.model.PaymentCardInput
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.runBlocking
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Before
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response

class WalletRepositoryImplTest {

    private lateinit var walletApi: WalletApi
    private lateinit var paymentCardApi: PaymentCardApi
    private lateinit var repository: WalletRepositoryImpl

    private val paymentCardInput = PaymentCardInput(
        cardNumber = "1234567812345678",
        holderName = "Test User",
        expiryMonth = 12,
        expiryYear = 2030,
        cvv = "123"
    )

    private val paymentCardDto = PaymentCardDto(
        holderName = "Test User",
        maskedNumber = "**** **** **** 5678",
        expiryMonth = 12,
        expiryYear = 2030
    )

    @Before
    fun setUp() {
        walletApi = mockk()
        paymentCardApi = mockk()
        repository = WalletRepositoryImpl(walletApi, paymentCardApi)
    }

    @Test
    fun `getBalance returns mapped wallet balance`() = runBlocking {
        coEvery { walletApi.getBalance() } returns BalanceDto(150.0)

        val result = repository.getBalance()

        assertEquals(150.0, result.amount, 0.0)
        coVerify(exactly = 1) { walletApi.getBalance() }
    }

    @Test
    fun `getHeldBalance maps total and held bids`() = runBlocking {
        val bid = HeldBidDto(
            auctionId = "auction-1",
            cardName = "Charizard",
            cardImage = "charizard.png",
            amount = 75.0,
            endsAt = "2030-12-31T20:00:00"
        )

        coEvery {
            walletApi.getHeldBalance()
        } returns HeldBalanceDto(
            total = 75.0,
            bids = listOf(bid)
        )

        val result = repository.getHeldBalance()

        assertEquals(75.0, result.total, 0.0)
        assertEquals(1, result.bids.size)
        assertEquals("auction-1", result.bids[0].auctionId)
        assertEquals("Charizard", result.bids[0].cardName)
        assertEquals("charizard.png", result.bids[0].cardImage)
        assertEquals(75.0, result.bids[0].amount, 0.0)
        assertEquals("2030-12-31T20:00:00", result.bids[0].endsAt)
    }

    @Test
    fun `getHeldBalance returns empty bids when none exist`() = runBlocking {
        coEvery {
            walletApi.getHeldBalance()
        } returns HeldBalanceDto(
            total = 0.0,
            bids = emptyList()
        )

        val result = repository.getHeldBalance()

        assertEquals(0.0, result.total, 0.0)
        assertEquals(0, result.bids.size)
    }

    @Test
    fun `getTransactions maps all transaction fields`() = runBlocking {
        val transaction = WalletTransactionDto(
            id = "transaction-1",
            type = "TOP_UP",
            amount = 50.0,
            balanceAfter = 200.0,
            description = "Wallet top up",
            createdAt = "2030-01-15T10:00:00"
        )

        coEvery {
            walletApi.getTransactions()
        } returns listOf(transaction)

        val result = repository.getTransactions()

        assertEquals(1, result.size)
        assertEquals("transaction-1", result[0].id)
        assertEquals("TOP_UP", result[0].type)
        assertEquals(50.0, result[0].amount, 0.0)
        assertEquals(200.0, result[0].balanceAfter, 0.0)
        assertEquals("Wallet top up", result[0].description)
        assertEquals("2030-01-15T10:00:00", result[0].createdAt)
    }

    @Test
    fun `getTransactions returns empty list when no transactions exist`() = runBlocking {
        coEvery { walletApi.getTransactions() } returns emptyList()

        val result = repository.getTransactions()

        assertEquals(emptyList<Any>(), result)
    }

    @Test
    fun `topUp sends requested amount and maps response`() = runBlocking {
        coEvery {
            walletApi.topUp(TopUpRequestDto(amount = 50.0))
        } returns WalletTransactionDto(
            id = "top-up-1",
            type = "TOP_UP",
            amount = 50.0,
            balanceAfter = 250.0,
            description = "Wallet top up",
            createdAt = "2030-01-15T10:00:00"
        )

        val result = repository.topUp(50.0)

        assertEquals("top-up-1", result.id)
        assertEquals("TOP_UP", result.type)
        assertEquals(50.0, result.amount, 0.0)
        assertEquals(250.0, result.balanceAfter, 0.0)
        assertEquals("Wallet top up", result.description)

        coVerify(exactly = 1) {
            walletApi.topUp(TopUpRequestDto(amount = 50.0))
        }
    }

    @Test
    fun `getPaymentCard maps saved card`() = runBlocking {
        coEvery {
            paymentCardApi.getPaymentCard()
        } returns paymentCardDto

        val result = repository.getPaymentCard()

        assertEquals(paymentCardDto.holderName, result?.holderName)
        assertEquals(paymentCardDto.maskedNumber, result?.maskedNumber)
        assertEquals(paymentCardDto.expiryMonth, result?.expiryMonth)
        assertEquals(paymentCardDto.expiryYear, result?.expiryYear)
    }

    @Test
    fun `getPaymentCard returns null when card does not exist`() = runBlocking {
        coEvery {
            paymentCardApi.getPaymentCard()
        } throws httpException(404)

        val result = repository.getPaymentCard()

        assertNull(result)
    }

    @Test
    fun `getPaymentCard propagates server errors`() = runBlocking {
        val exception = httpException(500)

        coEvery {
            paymentCardApi.getPaymentCard()
        } throws exception

        val thrown = assertThrows(HttpException::class.java) {
            runBlocking {
                repository.getPaymentCard()
            }
        }

        assertEquals(500, thrown.code())
    }

    @Test
    fun `getPaymentCard propagates cancellation`() = runBlocking {
        val exception = CancellationException("Request cancelled")

        coEvery {
            paymentCardApi.getPaymentCard()
        } throws exception

        val thrown = assertThrows(CancellationException::class.java) {
            runBlocking {
                repository.getPaymentCard()
            }
        }

        assertEquals("Request cancelled", thrown.message)
    }

    @Test
    fun `registerPaymentCard sends input and maps response`() = runBlocking {
        val expectedRequest = PaymentCardRequestDto(
            cardNumber = paymentCardInput.cardNumber,
            holderName = paymentCardInput.holderName,
            expiryMonth = paymentCardInput.expiryMonth,
            expiryYear = paymentCardInput.expiryYear,
            cvv = paymentCardInput.cvv
        )

        coEvery {
            paymentCardApi.registerPaymentCard(expectedRequest)
        } returns paymentCardDto

        val result = repository.registerPaymentCard(paymentCardInput)

        assertEquals(paymentCardDto.holderName, result.holderName)
        assertEquals(paymentCardDto.maskedNumber, result.maskedNumber)
        assertEquals(paymentCardDto.expiryMonth, result.expiryMonth)
        assertEquals(paymentCardDto.expiryYear, result.expiryYear)

        coVerify(exactly = 1) {
            paymentCardApi.registerPaymentCard(expectedRequest)
        }
    }

    @Test
    fun `updatePaymentCard sends input and maps response`() = runBlocking {
        val expectedRequest = PaymentCardRequestDto(
            cardNumber = paymentCardInput.cardNumber,
            holderName = paymentCardInput.holderName,
            expiryMonth = paymentCardInput.expiryMonth,
            expiryYear = paymentCardInput.expiryYear,
            cvv = paymentCardInput.cvv
        )

        coEvery {
            paymentCardApi.updatePaymentCard(expectedRequest)
        } returns paymentCardDto

        val result = repository.updatePaymentCard(paymentCardInput)

        assertEquals(paymentCardDto.holderName, result.holderName)
        assertEquals(paymentCardDto.maskedNumber, result.maskedNumber)
        assertEquals(paymentCardDto.expiryMonth, result.expiryMonth)
        assertEquals(paymentCardDto.expiryYear, result.expiryYear)

        coVerify(exactly = 1) {
            paymentCardApi.updatePaymentCard(expectedRequest)
        }
    }

    @Test
    fun `deletePaymentCard calls api`() = runBlocking {
        coEvery {
            paymentCardApi.deletePaymentCard()
        } returns Unit

        repository.deletePaymentCard()

        coVerify(exactly = 1) {
            paymentCardApi.deletePaymentCard()
        }
    }

    @Test
    fun `registerPaymentCard propagates api errors`() = runBlocking {
        val exception = httpException(400)

        coEvery {
            paymentCardApi.registerPaymentCard(any())
        } throws exception

        val thrown = assertThrows(HttpException::class.java) {
            runBlocking {
                repository.registerPaymentCard(paymentCardInput)
            }
        }

        assertEquals(400, thrown.code())
    }

    @Test
    fun `updatePaymentCard propagates api errors`() = runBlocking {
        val exception = httpException(500)

        coEvery {
            paymentCardApi.updatePaymentCard(any())
        } throws exception

        val thrown = assertThrows(HttpException::class.java) {
            runBlocking {
                repository.updatePaymentCard(paymentCardInput)
            }
        }

        assertEquals(500, thrown.code())
    }

    private fun httpException(code: Int): HttpException {
        val response = Response.error<String>(
            code,
            "Error".toResponseBody()
        )

        return HttpException(response)
    }
}
