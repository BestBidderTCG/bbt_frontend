package com.gps_g6.bestbiddertcg.feature.profile.data.remote

import com.gps_g6.bestbiddertcg.feature.profile.data.remote.dto.AccountDeletionCheckDto
import com.gps_g6.bestbiddertcg.feature.profile.data.remote.dto.AccountDeletionStatusDto
import com.gps_g6.bestbiddertcg.feature.profile.data.remote.dto.PreferencesDto
import com.gps_g6.bestbiddertcg.feature.profile.data.remote.dto.ProfileDto
import com.gps_g6.bestbiddertcg.feature.profile.data.remote.dto.UpdateProfileRequestDto
import com.gps_g6.bestbiddertcg.feature.settings.data.remote.dto.ChangePasswordRequestDto
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.PUT

interface ProfileApi {

    @GET("api/users/me")
    suspend fun getCurrentProfile(): ProfileDto

    @PATCH("api/users/me")
    suspend fun updateProfile(
        @Body request: UpdateProfileRequestDto
    ): ProfileDto

    @GET("api/users/me/deletion-check")
    suspend fun checkAccountDeletion(): AccountDeletionCheckDto

    @DELETE("api/users/me")
    suspend fun requestAccountDeletion(): AccountDeletionStatusDto

    @GET("api/users/me/preferences")
    suspend fun getPreferences(): PreferencesDto

    @PUT("api/users/me/preferences")
    suspend fun updatePreferences(@Body request: PreferencesDto): PreferencesDto

    @PATCH("api/users/me/password")
    suspend fun changePassword(
        @Body request: ChangePasswordRequestDto
    )
}
