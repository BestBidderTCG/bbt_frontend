package com.gps_g6.bestbiddertcg.feature.auction.presentation.bid

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gps_g6.bestbiddertcg.feature.auction.domain.usecase.PlaceBidUseCase
import com.gps_g6.bestbiddertcg.feature.auction.presentation.detail.AuctionDetailUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.HttpException
import com.gps_g6.bestbiddertcg.feature.auction.domain.model.AuctionDetail
import com.gps_g6.bestbiddertcg.feature.auction.domain.model.AuctionStatus
import com.gps_g6.bestbiddertcg.feature.auction.domain.usecase.GetAuctionDetailUseCase
import kotlinx.coroutines.CancellationException

/**
 * ViewModel para la realización de pujas.
 */
class PlaceBidViewModel(
    private val placeBidUseCase: PlaceBidUseCase,
    private val getAuctionDetailUseCase: GetAuctionDetailUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(PlaceBidUiState())
    val uiState: StateFlow<PlaceBidUiState> = _uiState.asStateFlow()

    /**
     * Inicializa la pantalla con los datos de la subasta seleccionada.
     */
    fun initialize(auction: AuctionDetailUiState) {

        _uiState.update {
            it.copy(
                auctionId = auction.auctionId,
                cardName = auction.cardName,
                cardImage = auction.cardImage,
                boosted = auction.boosted,
                cardCategory = auction.cardCategory?.name ?: "",
                currentBid = auction.currentBid,
                hasBids = auction.bidCount > 0,
                minimumIncrement = auction.minimumIncrement,
                remainingTime = auction.remainingTime,
                isAuctionFinished = auction.status == AuctionStatus.FINISHED,
                errorMessage = null,
                bidAmount = "",
                hasOutbid = false,
                isLoading = false,
                isBidSuccessful = false
            )
        }
    }

    /**
     * Actualiza el importe introducido por el usuario.
     */
    fun updateBidAmount(value: String) {
        val filtered = value.filter {
            it.isDigit() || it == '.' || it == ','
        }

        _uiState.update {
            it.copy(
                bidAmount = filtered,
                errorMessage = null
            )
        }
    }

    /**
     * Envía la puja al backend.
     */
    fun placeBid() {
        val state = _uiState.value

        if (state.isLoading || state.isAuctionFinished) return

        val amount = state.parsedBidAmount

        if (amount == null || amount < state.minimumAllowedBid) {
            _uiState.update {
                it.copy(errorMessage = "Introduce un importe válido.")
            }
            return
        }

        if (state.auctionId.isBlank()) {
            _uiState.update {
                it.copy(errorMessage = "No se ha podido identificar la subasta.")
            }
            return
        }

        // Se marca "cargando" ANTES de lanzar la corrutina para que una
        // segunda pulsación inmediata no envíe la puja dos veces.
        _uiState.update {
            it.copy(
                isLoading = true,
                hasOutbid = false,
                errorMessage = null
            )
        }

        viewModelScope.launch {
            try {
                placeBidUseCase(
                    auctionId = state.auctionId,
                    amount = amount
                )

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isBidSuccessful = true
                    )
                }
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: HttpException) {
                handleHttpError(state.auctionId, exception)
            } catch (exception: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = GENERIC_ERROR_MESSAGE
                    )
                }
            }
        }
    }

    /**
     * Limpia el resultado cuando la pantalla ya lo ha gestionado.
     */
    fun onBidSuccessfulHandled() {
        _uiState.update {
            it.copy(isBidSuccessful = false)
        }
    }

    private suspend fun handleHttpError(
        auctionId: String,
        exception: HttpException
    ) {
        // Un 5xx no trae un mensaje apto para el usuario.
        val backendMessage = if (exception.code() in 400..499) {
            parseBidErrorMessage(readErrorBody(exception))
        } else {
            null
        }

        val latestAuction = fetchLatestAuction(auctionId)

        _uiState.update { current ->
            current
                .withLatestAuction(latestAuction)
                .copy(
                    isLoading = false,
                    errorMessage = backendMessage ?: GENERIC_ERROR_MESSAGE
                )
        }
    }

    private fun readErrorBody(exception: HttpException): String? =
        try {
            exception.response()?.errorBody()?.string()
        } catch (ioException: Exception) {
            null
        }

    private suspend fun fetchLatestAuction(auctionId: String): AuctionDetail? =
        try {
            getAuctionDetailUseCase(auctionId)
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            null
        }

    private companion object {
        const val GENERIC_ERROR_MESSAGE =
            "No se ha podido realizar la puja. Inténtalo de nuevo."
    }
}

private fun PlaceBidUiState.withLatestAuction(
    latest: AuctionDetail?
): PlaceBidUiState {
    if (latest == null) return this

    val latestBid = latest.lastBid ?: latest.minPrize
    val latestHasBids = latest.bidCount > 0
    val isFinished = latest.status == AuctionStatus.FINISHED
    val hasChanged = latestBid != currentBid || latestHasBids != hasBids

    return copy(
        currentBid = latestBid,
        boosted = latest.boosted,
        hasBids = latestHasBids,
        minimumIncrement = latest.increment,
        isAuctionFinished = isFinished,
        hasOutbid = hasChanged && !isFinished,
        bidAmount = if (hasChanged) "" else bidAmount
    )
}