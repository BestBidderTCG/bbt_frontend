package com.gps_g6.bestbiddertcg.feature.realtime.domain.repository

import com.gps_g6.bestbiddertcg.feature.realtime.domain.model.RealtimeEvent
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

interface RealtimeRepository {
    val connectionGeneration: StateFlow<Long>

    fun observeEvents(): Flow<RealtimeEvent>
}