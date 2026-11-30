package com.gps_g6.bestbiddertcg.feature.favorites.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gps_g6.bestbiddertcg.feature.auction.domain.model.AuctionSummary
import com.gps_g6.bestbiddertcg.feature.auction.domain.model.NotificationMode
import com.gps_g6.bestbiddertcg.feature.auction.domain.usecase.GetFavouritesUseCase
import com.gps_g6.bestbiddertcg.feature.auction.domain.usecase.ManageFavoriteAuctionUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch



// Gestiona los datos y estados de la pantalla Favourite.
class FavouritesViewModel(
    private val getFavouritesUseCase: GetFavouritesUseCase,
    private val manageFavoriteAuctionUseCase: ManageFavoriteAuctionUseCase
) : ViewModel() {

    private var allAuctions: List<AuctionSummary> = emptyList()

    private val _auctions = MutableStateFlow<List<AuctionSummary>>(emptyList())
    val auctions: StateFlow<List<AuctionSummary>> = _auctions.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private val _notificationModes = MutableStateFlow<Map<String, NotificationMode>>(emptyMap())
    val notificationModes: StateFlow<Map<String, NotificationMode>> = _notificationModes

    init {
        loadAuctions()
    }

    fun loadAuctions() {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null

            try {
                allAuctions = getFavouritesUseCase.invoke()
                _auctions.value = allAuctions
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                e.printStackTrace()
                _error.value = "No se han podido cargar las subastas."
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun updateNotificationMode(auctionId: String, mode: NotificationMode) {
        viewModelScope.launch {
            // 1. Guardamos el valor anterior por si falla
            val previous = _notificationModes.value

            // 2. Actualizamos la UI al momento
            _notificationModes.value = previous + (auctionId to mode)

            // 3. Llamamos al PATCH; si falla, volvemos atrás
            runCatching { manageFavoriteAuctionUseCase.update(auctionId, mode) }
                .onFailure {
                    _notificationModes.value = previous
                    _error.value = "No se pudo cambiar las notificaciones"
                }
        }
    }



}