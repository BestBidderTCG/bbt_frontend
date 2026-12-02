package com.gps_g6.bestbiddertcg.feature.auth.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class RegisterResponseDto(
    val accessToken: String,
    val refreshToken: String,
    val user: RegisteredUserDto
)

@Serializable
data class RegisteredUserDto(
    val id: String,
    val username: String,
    val email: String? = null
)