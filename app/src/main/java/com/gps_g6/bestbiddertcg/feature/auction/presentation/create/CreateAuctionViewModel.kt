package com.gps_g6.bestbiddertcg.feature.auction.presentation.create

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gps_g6.bestbiddertcg.feature.auction.domain.model.CreateAuction
import com.gps_g6.bestbiddertcg.feature.auction.domain.usecase.CreateAuctionUseCase
import com.gps_g6.bestbiddertcg.feature.card.data.local.CardImageReader
import com.gps_g6.bestbiddertcg.feature.card.domain.model.CardSummary
import com.gps_g6.bestbiddertcg.feature.card.domain.model.CreateCard
import com.gps_g6.bestbiddertcg.feature.card.domain.usecase.CreateCardUseCase
import com.gps_g6.bestbiddertcg.feature.card.domain.usecase.GetMyCardsUseCase
import com.gps_g6.bestbiddertcg.feature.profile.session.ProfileManager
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
import kotlin.coroutines.cancellation.CancellationException

/**
 * ViewModel para la creación de subastas.
 */
class CreateAuctionViewModel(
    private val createAuctionUseCase: CreateAuctionUseCase,
    private val getMyCardsUseCase: GetMyCardsUseCase,
    private val profileManager: ProfileManager,
    private val createCardUseCase: CreateCardUseCase? = null,
    private val imageReader: CardImageReader? = null
) : ViewModel() {

    private val _uiState = MutableStateFlow(CreateAuctionUiState())
    val uiState: StateFlow<CreateAuctionUiState> = _uiState.asStateFlow()

    /**
     * Reinicia el formulario y carga las cartas del usuario.
     * Se llama cada vez que se abre la pantalla.
     */
    fun start(lockedCardId: String? = null) {
        _uiState.value = CreateAuctionUiState(
            isLoadingCards = true,
            lockedCardId = lockedCardId
        )
        loadCards()
    }

    /**
     * Carga las cartas de la colección del usuario.
     * Si hay una carta fijada, la deja seleccionada automáticamente.
     */
    fun loadCards() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingCards = true, cardsError = null) }

            try {
                val cards = getMyCardsUseCase()

                _uiState.update { state ->
                    val lockedId = state.lockedCardId

                    if (lockedId == null) {
                        state.copy(cards = cards, isLoadingCards = false)
                    } else {
                        val lockedCard = cards.firstOrNull { it.id == lockedId }

                        state.copy(
                            cards = cards,
                            isLoadingCards = false,
                            selectedCard = lockedCard?.takeIf { !it.inAuction },
                            cardsError = when {
                                lockedCard == null ->
                                    "No se ha encontrado la carta."

                                lockedCard.inAuction ->
                                    "Esta carta ya está en una subasta."

                                else -> null
                            }
                        )
                    }
                }
            } catch (exception: Exception) {
                _uiState.update {
                    it.copy(
                        isLoadingCards = false,
                        cardsError = "No se han podido cargar tus cartas."
                    )
                }
            }
        }
    }

    fun selectCard(card: CardSummary) {
        if (card.inAuction || _uiState.value.lockedCardId != null) return

        _uiState.update {
            it.copy(
                selectedCard = card,
                errorMessage = null
            )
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
     * Valida el formulario y crea la subasta.
     * La fecha de inicio se envía en UTC.
     */
    fun createAuction(newCard: NewAuctionCardInput? = null) {
        val state = _uiState.value
        if (state.isCreating) return

        if (newCard == null && state.selectedCard == null) {
            showError("Selecciona una carta.")
            return
        }

        val price = state.startingPrice
            .replace(',', '.')
            .toDoubleOrNull()

        val startInstant = state.startDateTime
            .atZone(ZoneId.systemDefault())
            .toInstant()

        if (price == null || !price.isFinite() || price <= 0.0) {
            showError("Introduce un precio inicial válido.")
            return
        }

        if (startInstant.isBefore(Instant.now())) {
            showError("La fecha de inicio ya ha pasado. Elige otra.")
            return
        }

        if (newCard == null) {
            val selectedCard = state.selectedCard

            if (selectedCard == null) {
                showError("Selecciona una carta.")
                return
            }

            val latestCard = state.cards.firstOrNull {
                it.id == selectedCard.id
            }

            if (latestCard == null || latestCard.inAuction) {
                showError(
                    "La carta seleccionada ya no está disponible para subastar."
                )
                return
            }
        } else if (state.savedNewCardId == null) {
            if (newCard.imageUri == null) {
                showError("Debes seleccionar una imagen.")
                return
            }

            if (newCard.name.isBlank()) {
                showError("Introduce el nombre de la carta.")
                return
            }

            if (newCard.category == null) {
                showError("Selecciona una categoría.")
                return
            }

            if (newCard.condition == null) {
                showError("Selecciona el estado de conservación.")
                return
            }

            if (newCard.number.isNotBlank() &&
                newCard.number.trim().toIntOrNull() == null
            ) {
                showError("La numeración debe ser un número entero válido.")
                return
            }
        }

        _uiState.update {
            it.copy(
                isCreating = true,
                errorMessage = null
            )
        }

        viewModelScope.launch {
            try {
                val profile = profileManager.loadProfile()

                val cardId = if (newCard == null) {
                    state.selectedCard!!.id
                } else {
                    state.savedNewCardId ?: run {
                        val category = requireNotNull(newCard.category)
                        val condition = requireNotNull(newCard.condition)
                        val imageUri = requireNotNull(newCard.imageUri)

                        val cardUseCase = requireNotNull(createCardUseCase)
                        val reader = requireNotNull(imageReader)

                        val createdCard = cardUseCase(
                            card = CreateCard(
                                name = newCard.name,
                                category = category,
                                collection = newCard.collection,
                                num = newCard.number.trim()
                                    .takeIf { it.isNotEmpty() }
                                    ?.toInt(),
                                state = condition,
                                description = newCard.description
                                    .trim()
                                    .takeIf { it.isNotEmpty() }
                            ),
                            image = reader.read(Uri.parse(imageUri))
                        )

                        // La carta ya existe en el backend
                        // Conservar su ID evita duplicados si falla la subasta
                        _uiState.update {
                            it.copy(savedNewCardId = createdCard.id)
                        }

                        createdCard.id
                    }
                }

                val auction = createAuctionUseCase(
                    CreateAuction(
                        creatorId = profile.id,
                        creatorUsername = profile.username,
                        cardId = cardId,
                        description = state.description
                            .trim()
                            .ifBlank { null },
                        minPrize = price,
                        startedAt = startInstant.toString(),
                        durationInDays = state.durationInDays
                    )
                )

                _uiState.update {
                    it.copy(
                        isCreating = false,
                        createdAuction = auction
                    )
                }

            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                _uiState.update {
                    it.copy(
                        isCreating = false,
                        errorMessage = when {
                            newCard != null &&
                                    it.savedNewCardId != null ->
                                "La carta se ha guardado, pero no se ha podido crear " +
                                        "la subasta. Puedes reintentarlo sin duplicar la carta."

                            exception is IllegalArgumentException ->
                                exception.message ?: "Datos no válidos."

                            else ->
                                "No se ha podido crear la subasta."
                        }
                    )
                }
            }
        }
    }

    /**
     * La pantalla ya ha reaccionado a la subasta creada.
     */
    fun onAuctionCreatedHandled() {
        _uiState.update { it.copy(createdAuction = null) }
    }
}