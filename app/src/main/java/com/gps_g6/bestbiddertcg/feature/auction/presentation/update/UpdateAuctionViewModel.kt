package com.gps_g6.bestbiddertcg.feature.auction.presentation.update

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gps_g6.bestbiddertcg.feature.auction.domain.model.AuctionStatus
import com.gps_g6.bestbiddertcg.feature.auction.domain.model.UpdateAuction
import com.gps_g6.bestbiddertcg.feature.auction.domain.usecase.GetAuctionDetailUseCase
import com.gps_g6.bestbiddertcg.feature.auction.domain.usecase.UpdateAuctionUseCase
import com.gps_g6.bestbiddertcg.feature.auction.presentation.create.snapUpToQuarterHour
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import kotlin.math.roundToInt

/**
 * ViewModel para la edición de subastas.
 * Carga la subasta existente y guarda los cambios.
 */
class UpdateAuctionViewModel(
    private val auctionId: String,
    private val getAuctionDetailUseCase: GetAuctionDetailUseCase,
    private val updateAuctionUseCase: UpdateAuctionUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(UpdateAuctionUiState())
    val uiState: StateFlow<UpdateAuctionUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null

    // Fecha de inicio original, para no exigir "futuro" si el usuario no la toca.
    private var originalStartDateTime: LocalDateTime? = null

    /**
     * Carga la subasta la primera vez. Si ya está cargada (p. ej. tras rotar
     * la pantalla) no pisa lo que el usuario haya editado.
     */
    fun start() {
        if (originalStartDateTime != null || loadJob?.isActive == true) return
        load()
    }

    fun load() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _uiState.value = UpdateAuctionUiState(isLoading = true)

            try {
                val detail = getAuctionDetailUseCase(auctionId)

                val start = LocalDateTime.ofInstant(
                    Instant.ofEpochMilli(detail.startedAt),
                    ZoneId.systemDefault()
                )
                originalStartDateTime = start

                val days = ((detail.endsAt - detail.startedAt) / MILLIS_PER_DAY)
                    .roundToInt()
                    .coerceIn(1, 7)

                val editable = detail.status == AuctionStatus.UPCOMING

                _uiState.value = UpdateAuctionUiState(
                    isLoading = false,
                    cardName = detail.cardName,
                    cardImage = detail.cardImage,
                    cardCategory = detail.cardCategory,
                    startingPrice = String.format(java.util.Locale.US, "%.2f", detail.minPrize),
                    description = detail.description.orEmpty(),
                    startDateTime = start,
                    durationInDays = days,
                    isEditable = editable,
                    errorMessage = if (editable) null else NOT_EDITABLE_MESSAGE
                )
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                _uiState.value = UpdateAuctionUiState(
                    isLoading = false,
                    loadError = "No se ha podido cargar la subasta."
                )
            }
        }
    }

    fun updateStartingPrice(value: String) {
        // Solo dígitos y separador decimal (admite coma o punto).
        val filtered = value.filter { it.isDigit() || it == '.' || it == ',' }
        _uiState.update { it.copy(startingPrice = filtered, errorMessage = null) }
    }

    fun updateDescription(value: String) {
        _uiState.update { it.copy(description = value) }
    }

    fun updateDuration(days: Int) {
        if (days in 1..7) {
            _uiState.update { it.copy(durationInDays = days) }
        }
    }

    /**
     * Actualiza la fecha de inicio. La hora se ajusta al siguiente bloque de 15 minutos.
     */
    fun updateStartDateTime(date: LocalDate, time: LocalTime) {
        val snapped = LocalDateTime.of(date, time).snapUpToQuarterHour()
        _uiState.update { it.copy(startDateTime = snapped, errorMessage = null) }
    }

    fun showError(message: String) {
        _uiState.update { it.copy(errorMessage = message) }
    }

    /**
     * Valida el formulario y guarda los cambios.
     * La fecha de inicio se envía en UTC.
     */
    fun saveChanges() {
        val state = _uiState.value
        if (state.isSaving || state.isLoading || !state.isEditable) return

        val price = state.startingPrice.replace(',', '.').toDoubleOrNull()
        val startInstant = state.startDateTime
            .atZone(ZoneId.systemDefault())
            .toInstant()

        if (price == null || price <= 0.0) {
            showError("Introduce un precio inicial válido.")
            return
        }

        // Solo se exige fecha futura si el usuario ha cambiado la fecha de inicio.
        val startChanged = state.startDateTime != originalStartDateTime
        if (startChanged && startInstant.isBefore(Instant.now())) {
            showError("La fecha de inicio ya ha pasado. Elige otra.")
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, errorMessage = null) }

            try {
                updateAuctionUseCase(
                    UpdateAuction(
                        auctionId = auctionId,
                        // Cadena vacía (no null): con null el campo se omite del JSON y el
                        // backend interpreta "no tocar la descripción".
                        description = state.description.trim(),
                        minPrize = price,
                        startedAt = startInstant.toString(),
                        durationInDays = state.durationInDays
                    )
                )

                _uiState.update { it.copy(isSaving = false, isSaved = true) }
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        errorMessage = "No se han podido guardar los cambios."
                    )
                }
            }
        }
    }

    /**
     * La pantalla ya ha reaccionado al guardado.
     */
    fun onSavedHandled() {
        _uiState.update { it.copy(isSaved = false) }
    }

    private companion object {
        const val MILLIS_PER_DAY = 86_400_000.0
        const val NOT_EDITABLE_MESSAGE =
            "Solo se pueden editar subastas que aún no han empezado."
    }
}