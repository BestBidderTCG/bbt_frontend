package com.gps_g6.bestbiddertcg.feature.auction.presentation.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gps_g6.bestbiddertcg.feature.auction.domain.model.AuctionDetail
import com.gps_g6.bestbiddertcg.feature.auction.domain.model.AuctionStatus
import com.gps_g6.bestbiddertcg.feature.auction.domain.model.NotificationMode
import com.gps_g6.bestbiddertcg.feature.auction.domain.usecase.GetAuctionDetailUseCase
import com.gps_g6.bestbiddertcg.feature.auction.domain.usecase.ManageFavoriteAuctionUseCase
import com.gps_g6.bestbiddertcg.feature.profile.session.ProfileManager
import com.gps_g6.bestbiddertcg.feature.auction.domain.usecase.GetAuctionBidHistoryUseCase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

class AuctionDetailViewModel(
    private val getAuctionDetailUseCase: GetAuctionDetailUseCase,
    private val manageFavoriteAuctionUseCase: ManageFavoriteAuctionUseCase,
    private val profileManager: ProfileManager
    private val profileManager: ProfileManager,
    private val getAuctionBidHistoryUseCase: GetAuctionBidHistoryUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuctionDetailUiState(isLoading = true))
    val uiState: StateFlow<AuctionDetailUiState> = _uiState.asStateFlow()

    fun loadAuction(auctionId: String) {
        if (auctionId.isBlank()) {
            _uiState.update {
                it.copy(
                    isLoading = false,
                    errorMessage = "El identificador de la subasta no es válido."
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(isLoading = true, errorMessage = null)
            }

            try {
                val detail = getAuctionDetailUseCase(auctionId)
                val currentProfile = runCatching {
                    profileManager.loadProfile()
                }.getOrNull()

                _uiState.value = detail.toUiState(
                    currentUserId = currentProfile?.id,
                    isWinningBid = isLeadingBidder(
                        detail = detail,
                        currentUserId = currentProfile?.id
                    )
                )
            } catch (exception: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "No se ha podido cargar el detalle de la subasta."
                    )
                }
            }
        }
    }

    fun onFavoriteClick() {
        val currentState = _uiState.value
        val auctionId = currentState.auctionId
        if (auctionId.isBlank()) return

        val nextFavorite = !currentState.isFavorite

        // 1. Cambia el estado en la UI al momento (corazón vacío <-> lleno)
        _uiState.update { it.copy(isFavorite = nextFavorite) }

        // 2. Llama al endpoint en segundo plano
        viewModelScope.launch {
            try {
                if (nextFavorite) {
                    // Añadir a favoritos (ajusta al nombre de tu método/endpoint de añadir)
                    manageFavoriteAuctionUseCase(auctionId, NotificationMode.DEFAULT)
                } else {
                    // Quitar de favoritos (DELETE /{auctionId}/favorite)
                    manageFavoriteAuctionUseCase(auctionId)
                }
            } catch (e: Exception) {
                // Si falla la petición, vuelve a dejar el corazón como estaba
                _uiState.update { it.copy(isFavorite = currentState.isFavorite) }
            }
        }
    }

    /**
     * Comprueba si la subasta pertenece al usuario actual.
     * Si el creador no está identificado, no se considera propia.
     */
    private fun AuctionDetail.isOwnedBy(currentUserId: String?): Boolean =
        currentUserId != null && creatorId != null && creatorId == currentUserId

    /**
     * Indica si el usuario tiene la puja más alta de una subasta activa.
     * Si el historial no se puede consultar, se asume que no va ganando
     * para no bloquear el botón de pujar.
     */
    private suspend fun isLeadingBidder(
        detail: AuctionDetail,
        currentUserId: String?
    ): Boolean {
        if (
            currentUserId == null ||
            detail.status != AuctionStatus.ACTIVE ||
            detail.bidCount == 0L ||
            detail.isOwnedBy(currentUserId)
        ) {
            return false
        }

        return try {
            getAuctionBidHistoryUseCase(detail.id)
                .firstOrNull()
                ?.bidderId == currentUserId
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            false
        }
    }

    private fun AuctionDetail.toUiState(
        currentUserId: String?,
        isWinningBid: Boolean
    ): AuctionDetailUiState {
        val startInstant = Instant.ofEpochMilli(startedAt)
        val endInstant = Instant.ofEpochMilli(endsAt)
        val now = Instant.now()

        val isUpcoming = status == AuctionStatus.UPCOMING
        val isOwner = isOwnedBy(currentUserId)

        val remainingTime = if (isUpcoming) {
            formatDuration(startInstant.toEpochMilli() - now.toEpochMilli())
        } else {
            formatDuration(endInstant.toEpochMilli() - now.toEpochMilli())
        }

        return AuctionDetailUiState(
            auctionId = id,
            cardName = cardName,
            cardImage = cardImage,
            cardCategory = cardCategory,
            cardCollection = cardCollection,
            cardNumber = cardNumber?.toString().orEmpty(),
            status = status,
            isOwner = isOwner,
            isWinningBid = isWinningBid,
            currentBid = lastBid ?: minPrize,
            startingPrice = minPrize,
            bidCount = bidCount.toInt(),
            remainingTime = remainingTime,
            cardCondition = cardState,
            minimumIncrement = increment,
            publishedAt = formatDate(startInstant),
            scheduledStart = formatDate(startInstant),
            duration = formatAuctionDuration(endsAt - startedAt),
            description = description.orEmpty(),
            sellerId = creatorId,
            sellerName = creatorUsername.orEmpty(),
            sellerAvatar = creatorAvatarNum ?: 0,
            isFavorite = isFavorite,
            isLoading = false,
            errorMessage = null
        )
    }

    private fun formatDate(instant: Instant): String {
        val formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")
            .withZone(ZoneId.systemDefault())

        return formatter.format(instant)
    }

    private fun formatDuration(milliseconds: Long): String {
        if (milliseconds <= 0) return "00:00:00"

        val totalSeconds = milliseconds / 1000
        val days = totalSeconds / 86400
        val hours = (totalSeconds % 86400) / 3600
        val minutes = (totalSeconds % 3600) / 60
        val seconds = totalSeconds % 60

        return if (days > 0) {
            "${days}d ${hours}h ${minutes}m"
        } else {
            "%02d:%02d:%02d".format(hours, minutes, seconds)
        }
    }

    private fun formatAuctionDuration(milliseconds: Long): String {
        val days = (milliseconds / 86_400_000).toInt()

        return when (days) {
            1 -> "1 día"
            in 2..7 -> "$days días"
            else -> "Duración no válida"
        }
    }
}