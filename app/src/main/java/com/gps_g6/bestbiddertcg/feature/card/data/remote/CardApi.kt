package com.gps_g6.bestbiddertcg.feature.card.data.remote

import com.gps_g6.bestbiddertcg.feature.card.data.remote.dto.CardDto
import com.gps_g6.bestbiddertcg.feature.card.data.remote.dto.CardSummaryDto
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path

interface CardApi {

    @GET("api/card/user/my-cards")
    suspend fun getMyCards(): List<CardSummaryDto>

    @GET("api/card/{id}")
    suspend fun getCardDetails(
        @Path("id") cardId: String
    ): CardDto

    @Multipart
    @POST("api/card/create")
    suspend fun createCard(
        @Part("data") data: RequestBody,
        @Part image: MultipartBody.Part
    ): CardDto

    @Multipart
    @PUT("api/card/{id}")
    suspend fun updateCard(
        @Path("id") cardId: String,
        @Part("data") data: RequestBody,
        @Part image: MultipartBody.Part? = null
    ): CardDto

    @DELETE("api/card/{id}")
    suspend fun deleteCard(
        @Path("id") cardId: String
    )

}
