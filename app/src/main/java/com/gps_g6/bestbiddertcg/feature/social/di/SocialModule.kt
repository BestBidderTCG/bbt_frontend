package com.gps_g6.bestbiddertcg.feature.social.di

import com.gps_g6.bestbiddertcg.feature.social.data.SocialRepositoryImpl

import com.gps_g6.bestbiddertcg.core.network.NetworkModule
import com.gps_g6.bestbiddertcg.feature.social.data.remote.SocialApi
import com.gps_g6.bestbiddertcg.feature.social.domain.repository.SocialRepository

object SocialModule {
    val repository: SocialRepository by lazy {
        SocialRepositoryImpl(NetworkModule.retrofit.create(SocialApi::class.java))
    }
}
