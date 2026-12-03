
package com.gps_g6.bestbiddertcg.feature.explore.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gps_g6.bestbiddertcg.feature.auction.domain.model.AuctionSort
import com.gps_g6.bestbiddertcg.feature.auction.domain.model.AuctionStatus
import com.gps_g6.bestbiddertcg.feature.auction.domain.model.AuctionSummary
import com.gps_g6.bestbiddertcg.feature.auction.domain.repository.AuctionRepository
import com.gps_g6.bestbiddertcg.feature.card.domain.model.CardCategory
import com.gps_g6.bestbiddertcg.feature.explore.presentation.components.AuctionFilterOptions
import com.gps_g6.bestbiddertcg.feature.explore.presentation.components.AuctionStatusFilter
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.flow.asStateFlow

/**
 * Filtros de estado de subastas en la pantalla explore, los guardamos para que no se pierdan en el ordenado.
 */
private data class ExploreFilters(
    val query: String? = null,
    val endingWithinDays: Int? = null,
    val minPrice: Double? = null,
    val maxPrice: Double? = null,
    val condition: String? = null,
    val collection: String? = null,
    val category: String? = null,
    val active: Boolean? = null
)

/**
 * Estado de los filtros tal y como los ve la pantalla (búsqueda, categoría y opciones del sheet).
 * Vive en el ViewModel para no perderse al cambiar de pestaña.
 */
data class ExploreUiFilters(
    val query: String = "",
    val category: CardCategory? = null,
    val options: AuctionFilterOptions = AuctionFilterOptions()
)

// Gestiona los datos y estados de la pantalla Explore.
class ExploreViewModel(
    private val auctionRepository: AuctionRepository
) : ViewModel() {

    private var allAuctions: List<AuctionSummary> = emptyList()
    private var filters = ExploreFilters()
    private var loadJob: Deferred<Boolean>? = null
    private var loadRequestId = 0L
    private val _auctions = MutableStateFlow<List<AuctionSummary>>(emptyList())
    val auctions: StateFlow<List<AuctionSummary>> = _auctions.asStateFlow()

    private val _sort = MutableStateFlow(AuctionSort.POPULAR)
    val sort: StateFlow<AuctionSort> = _sort.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private val _uiFilters = MutableStateFlow(ExploreUiFilters())
    val uiFilters: StateFlow<ExploreUiFilters> = _uiFilters.asStateFlow()

    /**
     * Actualiza el estado de la UI y reaplica todos los filtros de una sola vez.
     */
    fun updateUiFilters(transform: (ExploreUiFilters) -> ExploreUiFilters) {
        val f = transform(_uiFilters.value)
        _uiFilters.value = f

        applyFilters(
            query = f.query,
            active = when (f.options.status) {
                AuctionStatusFilter.ACTIVE -> true
                AuctionStatusFilter.UPCOMING -> false
                null -> null
            },
            endingWithinDays = f.options.endingWithinDays,
            minPrice = f.options.minPrice.takeIf { it > 0.0 },
            maxPrice = f.options.maxPrice,
            condition = f.options.condition?.apiValue,
            collection = null,
            category = f.category?.apiValue
        )
    }

    init {
        loadAuctions()
    }

    fun markAuctionBoosted(auctionId: String) {
        allAuctions = allAuctions.map { if (it.id == auctionId) it.copy(boosted = true) else it }
        _auctions.value = filterAuctions(allAuctions)
    }

    fun onAuctionBoosted(auctionId: String) {
        markAuctionBoosted(auctionId)
        loadAuctions()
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
                allAuctions = auctionRepository.getAllAuctions(_sort.value)
                _auctions.value = filterAuctions(allAuctions)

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

    fun changeSort(newSort: AuctionSort) {
        if (newSort == _sort.value) return

        _sort.value = newSort
        loadAuctions()
    }

    fun applyFilters(
        query: String? = filters.query,
        active: Boolean? = filters.active,
        endingWithinDays: Int? = filters.endingWithinDays,
        minPrice: Double? = filters.minPrice,
        maxPrice: Double? = filters.maxPrice,
        condition: String? = filters.condition,
        collection: String? = filters.collection,
        category: String? = filters.category
    ) {
        filters = ExploreFilters(
            query = query?.trim()?.takeIf { it.isNotEmpty() },
            active = active,
            endingWithinDays = endingWithinDays,
            minPrice = minPrice,
            maxPrice = maxPrice,
            condition = condition?.trim()?.takeIf { it.isNotEmpty() },
            collection = collection?.trim()?.takeIf { it.isNotEmpty() && it != "Todas" },
            category = category?.trim()?.takeIf { it.isNotEmpty() && it != "Todas" }
        )
        _auctions.value = filterAuctions(allAuctions)
    }

    fun clearFilters() {
        _uiFilters.value = ExploreUiFilters()
        filters = ExploreFilters()
        _auctions.value = filterAuctions(allAuctions)
    }

    private fun filterAuctions(auctions: List<AuctionSummary>): List<AuctionSummary> {
        val f = filters
        return auctions.filter { auction ->
            (f.query == null || auction.cardName.contains(f.query, ignoreCase = true)) &&
                    (f.minPrice == null || auction.currentBid >= f.minPrice) &&
                    (f.maxPrice == null || auction.currentBid <= f.maxPrice) &&
                    (f.condition == null || auction.cardState.apiValue.equals(f.condition, ignoreCase = true)) &&
                    (f.category == null ||
                            auction.cardCategory?.apiValue.equals(f.category, ignoreCase = true)) &&
                    (f.collection == null ||
                            auction.cardCollection?.apiValue.equals(f.collection, ignoreCase = true)) &&
                    (f.active == null || auction.status == if (f.active) {
                        AuctionStatus.ACTIVE
                    } else {
                        AuctionStatus.UPCOMING
                    }) &&
                    (f.endingWithinDays == null || auction.remainingDays <= maxOf(f.endingWithinDays, 1))
        }
    }
}