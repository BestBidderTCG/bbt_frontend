package com.gps_g6.bestbiddertcg.feature.wallet.session

import com.gps_g6.bestbiddertcg.feature.wallet.domain.repository.WalletRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class WalletBalanceManager(
    private val repository: WalletRepository
) {
    private val _balance = MutableStateFlow<Double?>(null)
    val balance = _balance.asStateFlow()

    suspend fun refresh() {
        try {
            _balance.value = repository.getBalance().amount
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
        }
    }

    fun update(amount: Double) {
        _balance.value = amount
    }

    fun clear() {
        _balance.value = null
    }
}