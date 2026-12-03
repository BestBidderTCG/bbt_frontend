package com.gps_g6.bestbiddertcg.feature.profile.di

import com.gps_g6.bestbiddertcg.core.network.NetworkModule
import com.gps_g6.bestbiddertcg.feature.profile.data.ProfileRepositoryImpl
import com.gps_g6.bestbiddertcg.feature.profile.data.remote.ProfileApi
import com.gps_g6.bestbiddertcg.feature.profile.domain.repository.ProfileRepository
import com.gps_g6.bestbiddertcg.feature.profile.session.ProfileManager
import com.gps_g6.bestbiddertcg.feature.profile.domain.usecase.GetPreferencesUseCase
import com.gps_g6.bestbiddertcg.feature.profile.domain.usecase.UpdatePreferencesUseCase
import com.gps_g6.bestbiddertcg.feature.profile.domain.usecase.UpdateProfileUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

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

    private val _cardsRevision = MutableStateFlow(0L)
    val cardsRevision = _cardsRevision.asStateFlow()

    /**
     * Notifica que la colección del usuario autenticado ha cambiado.
     */
    fun invalidateCards() {
        _cardsRevision.update { it + 1 }
    }

    private val _auctionsRevision = MutableStateFlow(0L)
    val auctionsRevision = _auctionsRevision.asStateFlow()

    /**
     * Notifica que las subastas propias del usuario han cambiado.
     */
    fun invalidateAuctions() {
        _auctionsRevision.update { it + 1 }
    }

    private val _bidsRevision = MutableStateFlow(0L)
    val bidsRevision = _bidsRevision.asStateFlow()

    /**
     * Notifica que las pujas del usuario autenticado han cambiado.
     */
    fun invalidateBids() {
        _bidsRevision.update { it + 1 }
    }

}
