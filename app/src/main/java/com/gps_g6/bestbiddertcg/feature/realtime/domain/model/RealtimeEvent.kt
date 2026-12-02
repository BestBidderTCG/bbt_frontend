package com.gps_g6.bestbiddertcg.feature.realtime.domain.model

data class RealtimeEvent(
    val type: RealtimeEventType,
    val data: Map<String, String>
)