package com.gps_g6.bestbiddertcg.feature.social.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gps_g6.bestbiddertcg.feature.social.domain.repository.SocialRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SocialViewModel(private val repository: SocialRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(SocialUiState())
    val uiState = _uiState.asStateFlow()
    private var feedJob: Deferred<Boolean>? = null
    private var feedRequestId = 0L
    private var collectorJob: Job? = null
    private var feedLoaded = false

    fun markAuctionBoosted(auctionId: String) {
        _uiState.update { current ->
            val collector = current.collector
            current.copy(
                feed = current.feed.copy(auctions = current.feed.auctions.map {
                    if (it.auctionId == auctionId) it.copy(boosted = true) else it
                }),
                collector = collector?.copy(
                    auctions = collector.auctions.map { if (it.auctionId == auctionId) it.copy(boosted = true) else it },
                    bids = collector.bids.map { if (it.auctionId == auctionId) it.copy(boosted = true) else it }
                )
            )
        }
    }

    fun loadFeedIfIdle(refresh: Boolean = false) {
        if ((!refresh && feedLoaded) || feedJob?.isActive == true) return
        loadFeed()
    }

    fun loadFeed(): Deferred<Boolean> {
        feedJob?.cancel()

        val requestId = ++feedRequestId

        _uiState.update {
            it.copy(loading = true, error = null)
        }

        val job = viewModelScope.async {
            try {
                val feed = repository.getFeed()

                if (requestId == feedRequestId) {
                    feedLoaded = true

                    _uiState.update {
                        it.copy(
                            feed = feed,
                            loading = false
                        )
                    }
                }

                true
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (requestId == feedRequestId) {
                    _uiState.update {
                        it.copy(
                            loading = false,
                            error = "No se ha podido cargar tu comunidad."
                        )
                    }
                }

                false
            }
        }

        feedJob = job
        return job
    }

    fun loadCollector(id: String) {
        collectorJob?.cancel()
        _uiState.update { it.copy(collectorId = id, collector = if (it.collectorId == id) it.collector else null, collectorLoading = true, collectorError = null) }
        collectorJob = viewModelScope.launch {
            try {
                val collector = repository.getCollector(id)
                _uiState.update { it.copy(collector = collector, collectorLoading = false) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { it.copy(collectorLoading = false, collectorError = "No se ha podido cargar el perfil del coleccionista.") }
            }
        }
    }

    fun setFollowing(id: String, following: Boolean) {
        if (_uiState.value.changingFollow) return
        _uiState.update { it.copy(changingFollow = true, actionError = null) }
        viewModelScope.launch {
            try {
                repository.setFollowing(id, following)
                refreshAfterFollow(id)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { it.copy(actionError = "No se ha podido actualizar el seguimiento. Inténtalo de nuevo.") }
                // Si se pierde se vuelve a pedir
                refreshAfterFollow(id)
            } finally {
                _uiState.update { it.copy(changingFollow = false) }
            }
        }
    }

    private suspend fun refreshAfterFollow(id: String) {
        loadFeed()
        val currentFeedJob = feedJob
        val currentCollectorJob = if (_uiState.value.collectorId == id) {
            loadCollector(id)
            collectorJob
        } else null
        currentFeedJob?.join()
        currentCollectorJob?.join()
    }

    fun clearActionError() = _uiState.update { it.copy(actionError = null) }
}