package com.gps_g6.bestbiddertcg.feature.wallet.domain.usecase

import com.gps_g6.bestbiddertcg.feature.wallet.domain.repository.WalletRepository

class TopUpWalletUseCase(
    private val repository: WalletRepository
) {
    suspend operator fun invoke(amount: Double) = repository.topUp(amount)
}