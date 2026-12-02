package com.gps_g6.bestbiddertcg.feature.wallet.data.remote

import com.gps_g6.bestbiddertcg.feature.wallet.data.remote.dto.*
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface WalletApi {

    @GET("api/wallet/balance")
    suspend fun getBalance(): BalanceDto

    @GET("api/wallet/held")
    suspend fun getHeldBalance(): HeldBalanceDto

    @GET("api/wallet/transactions")
    suspend fun getTransactions(): List<WalletTransactionDto>

    @POST("api/wallet/top-up")
    suspend fun topUp(
        @Body request: TopUpRequestDto
    ): WalletTransactionDto
}