package com.gps_g6.bestbiddertcg.feature.profile.domain.usecase

import com.gps_g6.bestbiddertcg.feature.card.domain.model.CardCategory
import com.gps_g6.bestbiddertcg.feature.profile.domain.repository.ProfileRepository

class UpdatePreferencesUseCase(private val repository: ProfileRepository) {
    suspend operator fun invoke(preferences: Set<CardCategory>): Set<CardCategory> =
        repository.updatePreferences(preferences)
}