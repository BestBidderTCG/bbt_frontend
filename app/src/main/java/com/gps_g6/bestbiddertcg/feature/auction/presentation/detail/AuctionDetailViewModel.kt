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
import com.gps_g6.bestbiddertcg.feature.auction.domain.model.BidHistoryItem
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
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
    private val profileManager: ProfileManager,
    private val getAuctionBidHistoryUseCase: GetAuctionBidHistoryUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuctionDetailUiState(isLoading = true))
    val uiState: StateFlow<AuctionDetailUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null

    fun loadAuction(auctionId: String) {
        loadJob?.cancel()
        if (auctionId.isBlank()) {
            _uiState.update {
                it.copy(
                    isLoading = false,
                    errorMessage = "El identificador de la subasta no es válido."
                )
            }
            return
        }

        loadJob = viewModelScope.launch {
            _uiState.update {
                it.copy(isLoading = true, errorMessage = null)
            }

            try {
                val detail = getAuctionDetailUseCase(auctionId)
                val currentProfile = try {
                    profileManager.loadProfile()
                } catch (exception: CancellationException) {
                    throw exception
                } catch (exception: Exception) {
                    null
                }

                val history = if (detail.status == AuctionStatus.UPCOMING) {
                    emptyList()
                } else {
                    try {
                        getAuctionBidHistoryUseCase(detail.id).sortedByDescending { it.amount }
                    } catch (exception: CancellationException) {
                        throw exception
                    } catch (exception: Exception) {
                        null
                    }
                }

                _uiState.value = detail.toUiState(
                    currentUserId = currentProfile?.id,
                    history = history
                )
            } catch (exception: CancellationException) {
                throw exception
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
        android.util.Log.d("FAV", "click auctionId='$auctionId' isFavorite=${currentState.isFavorite}")
        if (auctionId.isBlank()) return

        val previousFavorite = currentState.isFavorite
        val previousMode = currentState.notificationMode
        val nextFavorite = !previousFavorite

        _uiState.update {
            it.copy(
                isFavorite = nextFavorite,
                notificationMode = if (nextFavorite) NotificationMode.DEFAULT else it.notificationMode
            )
        }
        viewModelScope.launch {
            try {
                if (nextFavorite) {
                    manageFavoriteAuctionUseCase(auctionId, NotificationMode.DEFAULT)
                } else {
                    manageFavoriteAuctionUseCase(auctionId)
                }
                android.util.Log.d("FAV", "OK backend")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                android.util.Log.e("FAV", "FALLO backend", e)
                // Revertimos al estado anterior al click.
                _uiState.update {
                    it.copy(
                        isFavorite = previousFavorite,
                        notificationMode = previousMode
                    )
                }
            }
        }
    }

    fun onNotificationModeChange(mode: NotificationMode) {
        val current = _uiState.value
        android.util.Log.d(
            "NOTIF",
            "change mode=$mode auctionId='${current.auctionId}' isFavorite=${current.isFavorite}"
        )
        if (current.auctionId.isBlank() || !current.isFavorite) return

        val previous = current.notificationMode
        _uiState.update { it.copy(notificationMode = mode) }

        viewModelScope.launch {
            try {
                manageFavoriteAuctionUseCase.update(current.auctionId, mode)
                android.util.Log.d("NOTIF", "OK backend")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                android.util.Log.e("NOTIF", "FALLO backend", e)
                _uiState.update { it.copy(notificationMode = previous) }
            }
        }
    }

    /** No creador cuando la subasta es propia. */
    private fun AuctionDetail.isOwnedBy(currentUserId: String?): Boolean =
        creatorId == null || (currentUserId != null && creatorId == currentUserId)

    private fun AuctionDetail.toUiState(
        currentUserId: String?,
        history: List<BidHistoryItem>?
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

        val historyError = status != AuctionStatus.UPCOMING && (
                history == null || (!isOwner && currentUserId == null) || history.size.toLong() != bidCount ||
                        (bidCount > 0 && history.firstOrNull()?.amount != lastBid)
                )
        val leadingBid = history?.firstOrNull()
        val isWinningBid = status == AuctionStatus.ACTIVE && !isOwner &&
                !historyError && currentUserId != null && leadingBid?.bidderId == currentUserId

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
            errorMessage = null,
            finishedAt = formatDate(endInstant),
            currentUserId = currentUserId,
            bidHistory = history.orEmpty(),
            bidHistoryError = historyError,
            notificationMode = notificationMode ?: NotificationMode.DEFAULT,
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