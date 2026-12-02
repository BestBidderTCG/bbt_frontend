package com.gps_g6.bestbiddertcg.feature.realtime.presentation

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.setValue
import com.gps_g6.bestbiddertcg.feature.realtime.domain.model.RealtimeEventType

/**
 * Realiza el seguimiento de las invalidaciones de datos pendientes para la sesión autenticada actual.
 *
 * Las revisiones conservan los cambios mientras las pantallas no se muestran.
 * Cada pantalla confirma su revisión cuando la actualización REST finaliza correctamente.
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
     * Invalidates every section after an SSE reconnection.
     */
    fun invalidateAll() {
        exploreRevision++
        favoritesRevision++
        socialRevision++
    }

    fun pendingExplore(): Long? =
        exploreRevision.takeIf { it > handledExploreRevision }

    fun pendingFavorites(): Long? =
        favoritesRevision.takeIf { it > handledFavoritesRevision }

    fun pendingSocial(): Long? =
        socialRevision.takeIf { it > handledSocialRevision }

    fun confirmExplore(revision: Long) {
        handledExploreRevision = maxOf(
            handledExploreRevision,
            minOf(revision, exploreRevision)
        )
    }

    fun confirmFavorites(revision: Long) {
        handledFavoritesRevision = maxOf(
            handledFavoritesRevision,
            minOf(revision, favoritesRevision)
        )
    }

    fun confirmSocial(revision: Long) {
        handledSocialRevision = maxOf(
            handledSocialRevision,
            minOf(revision, socialRevision)
        )
    }
}
