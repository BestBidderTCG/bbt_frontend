package com.gps_g6.bestbiddertcg.feature.wallet.data.remote

import com.gps_g6.bestbiddertcg.feature.wallet.data.remote.dto.PaymentCardDto
import com.gps_g6.bestbiddertcg.feature.wallet.data.remote.dto.PaymentCardRequestDto
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT

interface PaymentCardApi {

    @GET("api/payment-card")
    suspend fun getPaymentCard(): PaymentCardDto

    @POST("api/payment-card")
    suspend fun registerPaymentCard(
        @Body request: PaymentCardRequestDto
    ): PaymentCardDto

    @PUT("api/payment-card")
    suspend fun updatePaymentCard(
        @Body request: PaymentCardRequestDto
    ): PaymentCardDto

    @DELETE("api/payment-card")
    suspend fun deletePaymentCard()
}