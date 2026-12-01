package com.gps_g6.bestbiddertcg.feature.profile.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class PreferencesDto(
    val pokemon: Boolean,
    val riftbound: Boolean,
    val magic: Boolean
)