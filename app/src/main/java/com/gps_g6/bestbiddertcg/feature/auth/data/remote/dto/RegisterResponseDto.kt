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
    val email: String? = null,
    val description: String? = null,
    val avatarNum: Int? = null,
    val createdAt: String? = null,
    val auctionCount: Int? = null,
    val bidCount: Int? = null,
    val cardCount: Int? = null
)