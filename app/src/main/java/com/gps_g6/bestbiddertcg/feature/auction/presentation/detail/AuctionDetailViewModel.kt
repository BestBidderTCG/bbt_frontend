package com.gps_g6.bestbiddertcg.feature.auction.presentation.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gps_g6.bestbiddertcg.feature.auction.domain.model.AuctionDetail
import com.gps_g6.bestbiddertcg.feature.auction.domain.model.AuctionStatus
import com.gps_g6.bestbiddertcg.feature.auction.domain.model.BidHistoryItem
import com.gps_g6.bestbiddertcg.feature.auction.domain.model.NotificationMode
import com.gps_g6.bestbiddertcg.feature.auction.domain.usecase.BoostAuctionUseCase
import com.gps_g6.bestbiddertcg.feature.auction.domain.usecase.GetAuctionBidHistoryUseCase
import com.gps_g6.bestbiddertcg.feature.auction.domain.usecase.GetAuctionDetailUseCase
import com.gps_g6.bestbiddertcg.feature.auction.domain.usecase.GetBoostBalanceUseCase
import com.gps_g6.bestbiddertcg.feature.auction.domain.usecase.ManageFavoriteAuctionUseCase
import com.gps_g6.bestbiddertcg.feature.profile.session.ProfileManager
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

class AuctionDetailViewModel(
    private val getAuctionDetailUseCase: GetAuctionDetailUseCase,
    private val manageFavoriteAuctionUseCase: ManageFavoriteAuctionUseCase,
    private val profileManager: ProfileManager,
    private val getAuctionBidHistoryUseCase: GetAuctionBidHistoryUseCase,
    private val getBoostBalanceUseCase: GetBoostBalanceUseCase,
    private val boostAuctionUseCase: BoostAuctionUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuctionDetailUiState(isLoading = true))
    val uiState: StateFlow<AuctionDetailUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null
    private var balanceJob: Job? = null
    private var currentDetail: AuctionDetail? = null

    private val _boostDialog = MutableStateFlow<BoostAuctionUiState?>(null)
    val boostDialog: StateFlow<BoostAuctionUiState?> = _boostDialog.asStateFlow()

    private val _boostCompleted = MutableStateFlow(false)
    val boostCompleted: StateFlow<Boolean> = _boostCompleted.asStateFlow()

    fun onBoostCompletedHandled() {
        _boostCompleted.value = false
    }

    fun openBoostDialog() {
        val auction = _uiState.value

        if (
            !auction.canBoost ||
            auction.auctionId.isBlank() ||
            _boostDialog.value != null
        ) return

        _boostDialog.value = BoostAuctionUiState()

        balanceJob = viewModelScope.launch {
            try {
                val balance = getBoostBalanceUseCase()
                require(balance.isFinite() && balance >= 0.0)

                _boostDialog.value = BoostAuctionUiState(
                    balance = balance,
                    isLoading = false
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _boostDialog.value = BoostAuctionUiState(
                    isLoading = false,
                    errorMessage = "No se ha podido consultar el saldo. Vuelve a intentarlo."
                )
            }
        }
    }

    fun dismissBoostDialog() {
        if (_boostDialog.value?.isSubmitting == true) return

        balanceJob?.cancel()
        _boostDialog.value = null
    }

    fun confirmBoost() {
        val auction = _uiState.value
        val dialog = _boostDialog.value ?: return

        if (
            !auction.canBoost ||
            auction.auctionId.isBlank() ||
            !dialog.canConfirm
        ) return

        _boostDialog.value = dialog.copy(isSubmitting = true)

        viewModelScope.launch {
            try {
                boostAuctionUseCase(auction.auctionId)

                _uiState.update {
                    it.copy(boosted = true)
                }

                _boostDialog.value = null
                _boostCompleted.value = true

            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val code = (e as? HttpException)?.code()
                var confirmedBoosted = false

                if (code != 409) {
                    val latest = try {
                        getAuctionDetailUseCase(auction.auctionId)
                    } catch (cancelled: CancellationException) {
                        throw cancelled
                    } catch (ignored: Exception) {
                        null
                    }

                    if (latest != null) {
                        _uiState.value = latest.toUiState(
                            currentUserId = auction.currentUserId,
                            history = auction.bidHistory.takeUnless {
                                auction.bidHistoryError
                            }
                        )

                        confirmedBoosted = latest.boosted

                        if (confirmedBoosted) {
                            _boostCompleted.value = true
                        }
                    }
                }

                _boostDialog.value = dialog.copy(
                    balance = null,
                    isSubmitting = false,
                    errorMessage = when {
                        confirmedBoosted ->
                            "La subasta ya aparece potenciada. No se ha reenviado la operación."

                        code == 409 ->
                            "No tienes saldo suficiente para potenciar esta subasta."

                        code == 400 ->
                            "La subasta ya no se puede potenciar. Comprueba su estado."

                        else ->
                            "No se ha podido confirmar la potenciación. Consulta el estado de la subasta antes de volver a intentarlo."
                    }
                )
            }
        }
    }

    /**
     * Carga el detalle de la subasta.
     *
     * Las recargas normales se ignoran mientras hay una carga activa.
     * Las recargas forzadas permiten actualizar la información.
     */
    fun loadAuction(
        auctionId: String,
        force: Boolean = false
    ) {
        if (!force && loadJob?.isActive == true) return

        fetchAuction(
            auctionId = auctionId,
            silent = false
        )
    }

    /**
     * Se llama cuando el contador llega a cero.
     *
     * Actualiza inmediatamente el estado local y sincroniza
     * con el backend sin mostrar una nueva pantalla de carga.
     */
    fun onCountdownFinished() {
        val current = _uiState.value
        val detail = currentDetail ?: return

        if (
            current.isLoading ||
            current.errorMessage != null
        ) return

        val next = when (current.status) {
            AuctionStatus.UPCOMING -> AuctionStatus.ACTIVE
            AuctionStatus.ACTIVE -> AuctionStatus.FINISHED
            else -> return
        }

        val target = if (next == AuctionStatus.ACTIVE) {
            detail.endsAt
        } else {
            0L
        }

        _uiState.update {
            it.copy(
                status = next,
                countdownTargetMillis = target,
                remainingTime = if (target > 0) {
                    formatCountdown(
                        target - System.currentTimeMillis()
                    )
                } else {
                    it.remainingTime
                }
            )
        }

        fetchAuction(
            auctionId = current.auctionId,
            silent = true,
            staleStatus = current.status
        )
    }

    /**
     * Consulta el detalle de la subasta.
     *
     * Si silent es true, no muestra el indicador de carga.
     * staleStatus evita revertir una transición local cuando
     * el servidor todavía devuelve el estado anterior.
     */
    private fun fetchAuction(
        auctionId: String,
        silent: Boolean,
        staleStatus: AuctionStatus? = null
    ) {
        if (_boostDialog.value?.isSubmitting == true) return

        dismissBoostDialog()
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

        if (!silent) {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    errorMessage = null
                )
            }
        }

        loadJob = viewModelScope.launch {
            try {
                val detail = getAuctionDetailUseCase(auctionId)

                // Conservamos la transición local si el backend
                // todavía devuelve el estado anterior.
                if (
                    staleStatus != null &&
                    detail.status == staleStatus
                ) {
                    return@launch
                }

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
                        getAuctionBidHistoryUseCase(detail.id)
                            .sortedByDescending { it.amount }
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
                if (silent) return@launch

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

        android.util.Log.d(
            "FAV",
            "click auctionId='$auctionId' isFavorite=${currentState.isFavorite}"
        )

        if (auctionId.isBlank()) return

        val previousFavorite = currentState.isFavorite
        val previousMode = currentState.notificationMode
        val nextFavorite = !previousFavorite

        _uiState.update {
            it.copy(
                isFavorite = nextFavorite,
                notificationMode = if (nextFavorite) {
                    NotificationMode.DEFAULT
                } else {
                    it.notificationMode
                }
            )
        }

        viewModelScope.launch {
            try {
                if (nextFavorite) {
                    manageFavoriteAuctionUseCase(
                        auctionId,
                        NotificationMode.DEFAULT
                    )
                } else {
                    manageFavoriteAuctionUseCase(auctionId)
                }

                android.util.Log.d("FAV", "OK backend")

            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                android.util.Log.e("FAV", "FALLO backend", e)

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

        if (
            current.auctionId.isBlank() ||
            !current.isFavorite
        ) return

        val previous = current.notificationMode

        _uiState.update {
            it.copy(notificationMode = mode)
        }

        viewModelScope.launch {
            try {
                manageFavoriteAuctionUseCase.update(
                    current.auctionId,
                    mode
                )

                android.util.Log.d("NOTIF", "OK backend")

            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                android.util.Log.e("NOTIF", "FALLO backend", e)

                _uiState.update {
                    it.copy(notificationMode = previous)
                }
            }
        }
    }

    /**
     * Identifica si la subasta pertenece al usuario actual.
     */
    private fun AuctionDetail.isOwnedBy(
        currentUserId: String?
    ): Boolean =
        creatorId == null ||
                (currentUserId != null && creatorId == currentUserId)

    /**
     * Convierte el detalle recibido en el estado de la interfaz.
     */
    private fun AuctionDetail.toUiState(
        currentUserId: String?,
        history: List<BidHistoryItem>?
    ): AuctionDetailUiState {
        val startInstant = Instant.ofEpochMilli(startedAt)
        val endInstant = Instant.ofEpochMilli(endsAt)
        val now = Instant.now()

        val isUpcoming = status == AuctionStatus.UPCOMING
        val isOwner = isOwnedBy(currentUserId)

        currentDetail = this

        val countdownTarget = when (status) {
            AuctionStatus.UPCOMING -> startedAt
            AuctionStatus.ACTIVE -> endsAt
            else -> 0L
        }

        val remainingTime = formatCountdown(
            if (isUpcoming) {
                startedAt - now.toEpochMilli()
            } else {
                endsAt - now.toEpochMilli()
            }
        )

        val historyError =
            status != AuctionStatus.UPCOMING && (
                    history == null ||
                            (!isOwner && currentUserId == null) ||
                            history.size.toLong() != bidCount ||
                            (
                                    bidCount > 0 &&
                                            history.firstOrNull()?.amount != lastBid
                                    )
                    )

        val leadingBid = history?.firstOrNull()

        val isWinningBid =
            status == AuctionStatus.ACTIVE &&
                    !isOwner &&
                    !historyError &&
                    currentUserId != null &&
                    leadingBid?.bidderId == currentUserId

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
            countdownTargetMillis = countdownTarget,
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
            boosted = boosted,
            notificationMode = notificationMode
                ?: NotificationMode.DEFAULT
        )
    }

    private fun formatDate(instant: Instant): String {
        val formatter =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")
                .withZone(ZoneId.systemDefault())

        return formatter.format(instant)
    }

    private fun formatCountdown(milliseconds: Long): String {
        if (milliseconds <= 0) return "00:00:00"

        val totalSeconds = milliseconds / 1000
        val days = totalSeconds / 86_400
        val hours = (totalSeconds % 86_400) / 3_600
        val minutes = (totalSeconds % 3_600) / 60
        val seconds = totalSeconds % 60

        return if (days > 0) {
            "${days}d ${hours}h ${minutes}m"
        } else {
            "%02d:%02d:%02d".format(
                hours,
                minutes,
                seconds
            )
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