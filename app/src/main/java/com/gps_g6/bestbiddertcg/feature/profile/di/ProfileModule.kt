package com.gps_g6.bestbiddertcg.feature.profile.di

import com.gps_g6.bestbiddertcg.core.network.NetworkModule
import com.gps_g6.bestbiddertcg.feature.profile.data.ProfileRepositoryImpl
import com.gps_g6.bestbiddertcg.feature.profile.data.remote.ProfileApi
import com.gps_g6.bestbiddertcg.feature.profile.domain.repository.ProfileRepository
import com.gps_g6.bestbiddertcg.feature.profile.session.ProfileManager
import com.gps_g6.bestbiddertcg.feature.profile.domain.usecase.GetPreferencesUseCase
import com.gps_g6.bestbiddertcg.feature.profile.domain.usecase.UpdatePreferencesUseCase
import com.gps_g6.bestbiddertcg.feature.profile.domain.usecase.UpdateProfileUseCase

object ProfileModule {

    private val profileApi: ProfileApi by lazy {
        NetworkModule.retrofit.create(ProfileApi::class.java)
    }

    val profileRepository: ProfileRepository by lazy {
        ProfileRepositoryImpl(profileApi)
    }

    val profileManager: ProfileManager by lazy {
        ProfileManager(
            repository = profileRepository,
            sessionManager = NetworkModule.sessionManager
        )
    }

    val getPreferencesUseCase by lazy { GetPreferencesUseCase(profileRepository) }
    val updatePreferencesUseCase by lazy { UpdatePreferencesUseCase(profileRepository) }
    val updateProfileUseCase by lazy { UpdateProfileUseCase(profileManager) }
}
