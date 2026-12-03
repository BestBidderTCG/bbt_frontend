package com.gps_g6.bestbiddertcg.feature.auth.data.remote

import com.gps_g6.bestbiddertcg.feature.auth.data.remote.dto.*
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface AuthApi {

    @POST("api/auth/register")
    suspend fun register(
        @Body request: RegisterRequestDto
    ): RegisterResponseDto

    @POST("api/auth/login")
    suspend fun login(
        @Body request: LoginRequestDto
    ): LoginResponseDto

    @POST("api/auth/logout")
    suspend fun logout(
        @Body request: LogoutRequestDto
    )

    @POST("api/auth/refresh")
    suspend fun refresh(
        @Body request: RefreshRequestDto
    ): LoginResponseDto

    @GET("api/auth/check-email")
    suspend fun checkEmail(
        @Query("email") email: String
    ): AvailabilityResponseDto

    @GET("api/auth/check-username")
    suspend fun checkUsername(
        @Query("username") username: String
    ): AvailabilityResponseDto

}
