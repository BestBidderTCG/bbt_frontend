package com.gps_g6.bestbiddertcg.feature.wallet.di

import com.gps_g6.bestbiddertcg.core.network.NetworkModule
import com.gps_g6.bestbiddertcg.feature.wallet.data.WalletRepositoryImpl
import com.gps_g6.bestbiddertcg.feature.wallet.data.remote.PaymentCardApi
import com.gps_g6.bestbiddertcg.feature.wallet.data.remote.WalletApi
import com.gps_g6.bestbiddertcg.feature.wallet.domain.repository.WalletRepository
import com.gps_g6.bestbiddertcg.feature.wallet.domain.usecase.DeletePaymentCardUseCase
import com.gps_g6.bestbiddertcg.feature.wallet.domain.usecase.GetHeldBalanceUseCase
import com.gps_g6.bestbiddertcg.feature.wallet.domain.usecase.GetPaymentCardUseCase
import com.gps_g6.bestbiddertcg.feature.wallet.domain.usecase.GetWalletBalanceUseCase
import com.gps_g6.bestbiddertcg.feature.wallet.domain.usecase.GetWalletTransactionsUseCase
import com.gps_g6.bestbiddertcg.feature.wallet.domain.usecase.RegisterPaymentCardUseCase
import com.gps_g6.bestbiddertcg.feature.wallet.domain.usecase.TopUpWalletUseCase
import com.gps_g6.bestbiddertcg.feature.wallet.domain.usecase.UpdatePaymentCardUseCase
import com.gps_g6.bestbiddertcg.feature.wallet.session.WalletBalanceManager

object WalletModule {

    private val walletApi: WalletApi by lazy {
        NetworkModule.retrofit.create(WalletApi::class.java)
    }

    private val paymentCardApi: PaymentCardApi by lazy {
        NetworkModule.retrofit.create(PaymentCardApi::class.java)
    }

    val walletRepository: WalletRepository by lazy {
        WalletRepositoryImpl(
            walletApi = walletApi,
            paymentCardApi = paymentCardApi
        )
    }

    val balanceManager: WalletBalanceManager by lazy {
        WalletBalanceManager(
            repository = walletRepository,
            sessionManager = NetworkModule.sessionManager
        )
    }

    val getWalletBalanceUseCase by lazy {
        GetWalletBalanceUseCase(walletRepository)
    }

    val getHeldBalanceUseCase by lazy {
        GetHeldBalanceUseCase(walletRepository)
    }

    val getWalletTransactionsUseCase by lazy {
        GetWalletTransactionsUseCase(walletRepository)
    }

    val topUpWalletUseCase by lazy {
        TopUpWalletUseCase(walletRepository)
    }

    val getPaymentCardUseCase by lazy {
        GetPaymentCardUseCase(walletRepository)
    }

    val registerPaymentCardUseCase by lazy {
        RegisterPaymentCardUseCase(walletRepository)
    }

    val updatePaymentCardUseCase by lazy {
        UpdatePaymentCardUseCase(walletRepository)
    }

    val deletePaymentCardUseCase by lazy {
        DeletePaymentCardUseCase(walletRepository)
    }
}
