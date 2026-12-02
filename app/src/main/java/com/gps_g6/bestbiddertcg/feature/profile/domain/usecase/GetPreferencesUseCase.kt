package com.gps_g6.bestbiddertcg.feature.profile.domain.usecase

import com.gps_g6.bestbiddertcg.feature.card.domain.model.CardCategory
import com.gps_g6.bestbiddertcg.feature.profile.domain.repository.ProfileRepository

class GetPreferencesUseCase(private val repository: ProfileRepository) {
    suspend operator fun invoke(): Set<CardCategory> = repository.getPreferences()
}