package com.gps_g6.bestbiddertcg.feature.realtime.domain.repository

import com.gps_g6.bestbiddertcg.feature.realtime.domain.model.RealtimeEvent
import kotlinx.coroutines.flow.Flow

interface RealtimeRepository {
    fun observeEvents(): Flow<RealtimeEvent>
}