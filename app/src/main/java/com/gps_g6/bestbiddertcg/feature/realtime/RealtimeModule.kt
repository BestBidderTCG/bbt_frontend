package com.gps_g6.bestbiddertcg.feature.realtime

import com.gps_g6.bestbiddertcg.core.network.NetworkModule
import com.gps_g6.bestbiddertcg.feature.realtime.data.repository.RealtimeRepositoryImpl
import com.gps_g6.bestbiddertcg.feature.realtime.domain.repository.RealtimeRepository

object RealtimeModule {

    val repository: RealtimeRepository by lazy {
        RealtimeRepositoryImpl(
            client = NetworkModule.sseClient,
            url = NetworkModule.sseUrl
        )
    }
}