package com.gps_g6.bestbiddertcg.feature.wallet.domain.usecase

import com.gps_g6.bestbiddertcg.feature.wallet.domain.repository.WalletRepository

class GetPaymentCardUseCase(
    private val repository: WalletRepository
) {
    suspend operator fun invoke() = repository.getPaymentCard()
}