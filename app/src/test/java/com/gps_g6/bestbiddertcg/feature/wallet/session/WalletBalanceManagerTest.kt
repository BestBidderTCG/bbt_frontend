package com.gps_g6.bestbiddertcg.feature.wallet.session

import com.gps_g6.bestbiddertcg.core.auth.SessionManager
import com.gps_g6.bestbiddertcg.feature.wallet.domain.model.HeldBalance
import com.gps_g6.bestbiddertcg.feature.wallet.domain.model.PaymentCard
import com.gps_g6.bestbiddertcg.feature.wallet.domain.model.PaymentCardInput
import com.gps_g6.bestbiddertcg.feature.wallet.domain.model.WalletBalance
import com.gps_g6.bestbiddertcg.feature.wallet.domain.model.WalletTransaction
import com.gps_g6.bestbiddertcg.feature.wallet.domain.repository.WalletRepository
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Test

class WalletBalanceManagerTest {

    private class FakeWalletRepository : WalletRepository {

        var balance = WalletBalance(100.0)
        var getBalanceCalls = 0
        var balanceError: Exception? = null

        override suspend fun getBalance(): WalletBalance {
            getBalanceCalls++

            balanceError?.let {
                throw it
            }

            return balance
        }

        override suspend fun getHeldBalance() =
            HeldBalance(total = 0.0, bids = emptyList())

        override suspend fun getTransactions() =
            emptyList<WalletTransaction>()

        override suspend fun topUp(amount: Double) =
            error("Not used in WalletBalanceManagerTest")

        override suspend fun getPaymentCard(): PaymentCard? = null

        override suspend fun registerPaymentCard(
            input: PaymentCardInput
        ) = error("Not used in WalletBalanceManagerTest")

        override suspend fun updatePaymentCard(
            input: PaymentCardInput
        ) = error("Not used in WalletBalanceManagerTest")

        override suspend fun deletePaymentCard() {
            error("Not used in WalletBalanceManagerTest")
        }
    }

    /**
     * Crea un gestor de saldo asociado a una sesión autenticada de prueba.
     */
    private fun createManager(
        repository: WalletRepository,
        authenticated: Boolean = true,
        sessionGeneration: Long = 1L
    ): WalletBalanceManager {
        val sessionManager = mockk<SessionManager>()

        every { sessionManager.isAuthenticated() } returns authenticated
        every { sessionManager.getSessionGeneration() } returns sessionGeneration

        return WalletBalanceManager(
            repository = repository,
            sessionManager = sessionManager
        )
    }

    @Test
    fun `initial balance is null`() {
        val repository = FakeWalletRepository()
        val manager = createManager(repository)

        assertNull(manager.balance.value)
        assertEquals(0, repository.getBalanceCalls)
    }

    @Test
    fun `refresh loads balance from repository`() = runBlocking {
        val repository = FakeWalletRepository()
        repository.balance = WalletBalance(250.0)

        val manager = createManager(repository)

        manager.refresh()

        assertEquals(250.0, manager.balance.value!!, 0.0)
        assertEquals(1, repository.getBalanceCalls)
    }

    @Test
    fun `refresh updates existing balance`() = runBlocking {
        val repository = FakeWalletRepository()
        val manager = createManager(repository)

        manager.update(100.0)

        repository.balance = WalletBalance(300.0)
        manager.refresh()

        assertEquals(300.0, manager.balance.value!!, 0.0)
        assertEquals(1, repository.getBalanceCalls)
    }

    @Test
    fun `refresh keeps previous balance when repository fails`() = runBlocking {
        val repository = FakeWalletRepository()
        val manager = createManager(repository)

        manager.update(150.0)
        repository.balanceError = IllegalStateException("Network error")

        manager.refresh()

        assertEquals(150.0, manager.balance.value!!, 0.0)
        assertEquals(1, repository.getBalanceCalls)
    }

    @Test
    fun `refresh propagates cancellation`() = runBlocking {
        val repository = FakeWalletRepository()
        val manager = createManager(repository)

        repository.balanceError = CancellationException("Request cancelled")

        val exception = assertThrows(CancellationException::class.java) {
            runBlocking {
                manager.refresh()
            }
        }

        assertEquals("Request cancelled", exception.message)
    }

    @Test
    fun `update changes current balance`() {
        val repository = FakeWalletRepository()
        val manager = createManager(repository)

        manager.update(450.0)

        assertEquals(450.0, manager.balance.value!!, 0.0)
        assertEquals(0, repository.getBalanceCalls)
    }

    @Test
    fun `clear resets balance to null`() {
        val repository = FakeWalletRepository()
        val manager = createManager(repository)

        manager.update(450.0)
        manager.clear()

        assertNull(manager.balance.value)
    }

    @Test
    fun `refresh can load balance after clear`() = runBlocking {
        val repository = FakeWalletRepository()
        val manager = createManager(repository)

        manager.update(450.0)
        manager.clear()

        repository.balance = WalletBalance(200.0)
        manager.refresh()

        assertEquals(200.0, manager.balance.value!!, 0.0)
        assertEquals(1, repository.getBalanceCalls)
    }

    @Test
    fun `refresh without authenticated session does not request balance`() =
        runBlocking {
            val repository = FakeWalletRepository()
            val manager = createManager(
                repository = repository,
                authenticated = false
            )

            manager.refresh()

            assertNull(manager.balance.value)
            assertEquals(0, repository.getBalanceCalls)
        }

    @Test
    fun `clear removes previously cached balance`() {
        val repository = FakeWalletRepository()
        val manager = createManager(repository)

        manager.update(350.0)

        assertEquals(350.0, manager.balance.value!!, 0.0)

        manager.clear()

        assertNull(manager.balance.value)
    }
}
