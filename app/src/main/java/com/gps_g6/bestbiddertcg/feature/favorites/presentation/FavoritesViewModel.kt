package com.gps_g6.bestbiddertcg.feature.favorites.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gps_g6.bestbiddertcg.feature.auction.domain.model.AuctionSummary
import com.gps_g6.bestbiddertcg.feature.auction.domain.model.NotificationMode
import com.gps_g6.bestbiddertcg.feature.auction.domain.usecase.GetFavoritesUseCase
import com.gps_g6.bestbiddertcg.feature.auction.domain.usecase.ManageFavoriteAuctionUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import com.gps_g6.bestbiddertcg.feature.card.domain.model.CardCategory
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// Gestiona los datos y estados de la pantalla Favorite.
class FavoritesViewModel(
    private val getFavoritesUseCase: GetFavoritesUseCase,
    private val manageFavoriteAuctionUseCase: ManageFavoriteAuctionUseCase
) : ViewModel() {

    private var loadJob: Deferred<Boolean>? = null
    private var loadRequestId = 0L

    // Categoría seleccionada (null = todas).
    private val _selectedCategory = MutableStateFlow<CardCategory?>(null)
    val selectedCategory: StateFlow<CardCategory?> = _selectedCategory.asStateFlow()

    // Favoritos del repositorio filtrados por categoría.
    // Se recalcula solo al añadir/quitar un favorito o al cambiar la categoría.
    val auctions: StateFlow<List<AuctionSummary>> =
        combine(manageFavoriteAuctionUseCase.favorites, _selectedCategory) { list, category ->
            if (category == null) list
            else list.filter { it.cardCategory == category }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    // true si el usuario tiene algún favorito, sin tener en cuenta la categoría.
    // Permite distinguir "no tengo favoritos" de "no tengo de esta categoría".
    val hasFavorites: StateFlow<Boolean> =
        manageFavoriteAuctionUseCase.favorites
            .map { it.isNotEmpty() }
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5_000),
                manageFavoriteAuctionUseCase.favorites.value.isNotEmpty()
            )

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    val notificationModes: StateFlow<Map<String, NotificationMode>> =
        manageFavoriteAuctionUseCase.notificationModes

    init {
        loadAuctions()

        // Sin favoritos no hay filtros visibles, así que no puede quedar
        // una categoría seleccionada que oculte el próximo favorito.
        viewModelScope.launch {
            manageFavoriteAuctionUseCase.favorites.collect { list ->
                if (list.isEmpty()) _selectedCategory.value = null
            }
        }
    }

    fun onCategorySelected(category: CardCategory?) {
        _selectedCategory.value = category
    }

    fun loadAuctionsIfIdle() {
        if (loadJob?.isActive != true) loadAuctions()
    }

    fun loadAuctions(): Deferred<Boolean> {
        loadJob?.cancel()
        val requestId = ++loadRequestId

        val job = viewModelScope.async {
            _isLoading.value = true
            _error.value = null

            try {
                getFavoritesUseCase.invoke()
                true
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                e.printStackTrace()
                _error.value = "No se han podido cargar las subastas."
                false
            } finally {
                if (requestId == loadRequestId) {
                    _isLoading.value = false
                }
            }
        }

        loadJob = job
        return job
    }

    // En la pantalla de favoritos todas son favoritas: el corazón quita.
    fun onHeartClick(auctionId: String) {
        viewModelScope.launch {
            runCatching { manageFavoriteAuctionUseCase.invoke(auctionId) }
                .onFailure { _error.value = "No se pudo quitar de favoritos" }
        }
    }

    fun updateNotificationMode(auctionId: String, mode: NotificationMode) {
        viewModelScope.launch {
            try {
                manageFavoriteAuctionUseCase.update(auctionId, mode)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _error.value = "No se pudo cambiar las notificaciones"
            }
        }
    }
}