package com.gps_g6.bestbiddertcg.feature.realtime.presentation

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.setValue
import com.gps_g6.bestbiddertcg.feature.realtime.domain.model.RealtimeEventType

/**
 * Realiza el seguimiento de las invalidaciones de datos pendientes para la sesión autenticada actual.
 *
 * Las revisiones conservan los cambios mientras las pantallas no se muestran.
 * Cada pantalla confirma su revisión cuando comienza a actualizarse.
 */
class RealtimeInvalidationTracker {

    var exploreRevision by mutableLongStateOf(0L)
        private set

    var favoritesRevision by mutableLongStateOf(0L)
        private set

    var socialRevision by mutableLongStateOf(0L)
        private set

    private var handledExploreRevision = 0L
    private var handledFavoritesRevision = 0L
    private var handledSocialRevision = 0L

    fun onEvent(type: RealtimeEventType) {
        when (type) {
            RealtimeEventType.AUCTION_CREATED -> {
                exploreRevision++
            }

            RealtimeEventType.AUCTION_UPDATED,
            RealtimeEventType.AUCTION_STARTED,
            RealtimeEventType.AUCTION_ENDED,
            RealtimeEventType.BID_PLACED -> {
                exploreRevision++
                favoritesRevision++
            }

            RealtimeEventType.FOLLOWERS_CHANGED -> {
                socialRevision++
            }

            RealtimeEventType.BALANCE_CHANGED -> Unit
        }
    }

    /**
     * A new SSE connection may follow a period without receiving events.
     * All relevant sections must be synchronized when needed.
     */
    fun invalidateAll() {
        exploreRevision++
        favoritesRevision++
        socialRevision++
    }

    fun consumeExplore(): Boolean {
        if (handledExploreRevision == exploreRevision) return false

        handledExploreRevision = exploreRevision
        return true
    }

    fun consumeFavorites(): Boolean {
        if (handledFavoritesRevision == favoritesRevision) return false

        handledFavoritesRevision = favoritesRevision
        return true
    }

    fun consumeSocial(): Boolean {
        if (handledSocialRevision == socialRevision) return false

        handledSocialRevision = socialRevision
        return true
    }
}
