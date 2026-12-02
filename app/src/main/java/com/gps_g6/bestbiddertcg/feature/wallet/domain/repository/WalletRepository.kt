package com.gps_g6.bestbiddertcg.feature.wallet.domain.repository

import com.gps_g6.bestbiddertcg.feature.wallet.domain.model.HeldBalance
import com.gps_g6.bestbiddertcg.feature.wallet.domain.model.PaymentCard
import com.gps_g6.bestbiddertcg.feature.wallet.domain.model.PaymentCardInput
import com.gps_g6.bestbiddertcg.feature.wallet.domain.model.WalletBalance
import com.gps_g6.bestbiddertcg.feature.wallet.domain.model.WalletTransaction

interface WalletRepository {

    suspend fun getBalance(): WalletBalance

    suspend fun getHeldBalance(): HeldBalance

    suspend fun getTransactions(): List<WalletTransaction>

    suspend fun topUp(amount: Double): WalletTransaction

    suspend fun getPaymentCard(): PaymentCard?

    suspend fun registerPaymentCard(input: PaymentCardInput): PaymentCard

    suspend fun updatePaymentCard(input: PaymentCardInput): PaymentCard

    suspend fun deletePaymentCard()
}