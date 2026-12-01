package com.gps_g6.bestbiddertcg.feature.wallet.domain.usecase

import com.gps_g6.bestbiddertcg.feature.wallet.domain.model.PaymentCardInput
import com.gps_g6.bestbiddertcg.feature.wallet.domain.repository.WalletRepository

class RegisterPaymentCardUseCase(
    private val repository: WalletRepository
) {
    suspend operator fun invoke(input: PaymentCardInput) =
        repository.registerPaymentCard(input)
}