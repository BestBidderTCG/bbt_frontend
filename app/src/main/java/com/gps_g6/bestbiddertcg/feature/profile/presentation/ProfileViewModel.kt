package com.gps_g6.bestbiddertcg.feature.profile.presentation

import androidx.lifecycle.ViewModel
import com.gps_g6.bestbiddertcg.feature.auction.domain.usecase.GetMyAuctionsUseCase
import com.gps_g6.bestbiddertcg.feature.auction.domain.usecase.GetMyBidsUseCase
import com.gps_g6.bestbiddertcg.feature.auction.presentation.toActivityUi
import androidx.lifecycle.viewModelScope
import com.gps_g6.bestbiddertcg.core.network.NetworkModule
import com.gps_g6.bestbiddertcg.feature.card.domain.usecase.GetMyCardsUseCase
import com.gps_g6.bestbiddertcg.feature.profile.domain.model.Profile
import com.gps_g6.bestbiddertcg.feature.profile.session.ProfileManager
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

class ProfileViewModel(
    private val profileManager: ProfileManager,
    private val getMyCardsUseCase: GetMyCardsUseCase,
    private val getMyAuctionsUseCase: GetMyAuctionsUseCase,
    private val getMyBidsUseCase: GetMyBidsUseCase,
    private val initialCardsRevision: Long = 0L,
    private val initialAuctionsRevision: Long = 0L,
    private val initialBidsRevision: Long = 0L
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        ProfileUiState(isLoading = true)
    )

    val uiState = _uiState.asStateFlow()

    private var loadInProgress = false
    private var cardsLoadInProgress = false

    private var lastCardsRevision = initialCardsRevision
    private var cardsRefreshPending = false

    private var lastAuctionsRevision = initialAuctionsRevision
    private var auctionsRefreshPending = false

    private var lastBidsRevision = initialBidsRevision
    private var bidsRefreshPending = false

    /**
     * Actualiza las subastas propias cuando se detectan cambios
     * posteriores a la última revisión conocida.
     */
    fun onAuctionsRevisionChanged(revision: Long) {
        if (revision <= lastAuctionsRevision) return

        lastAuctionsRevision = revision

        if (_uiState.value.isLoadingAuctions) {
            auctionsRefreshPending = true
        } else {
            loadMyAuctions()
        }
    }

    /**
     * Actualiza la colección cuando se detectan cambios posteriores
     * a la última revisión conocida.
     */
    fun onCardsRevisionChanged(revision: Long) {
        if (revision <= lastCardsRevision) return

        lastCardsRevision = revision

        if (cardsLoadInProgress) {
            cardsRefreshPending = true
        } else {
            loadMyCards()
        }

        // Crear una subasta bloquea la carta y añade una subasta al perfil
        loadMyAuctions()
    }

    /**
     * Actualiza las pujas propias cuando se detecta
     * una modificación posterior a la última revisión conocida.
     */
    fun onBidsRevisionChanged(revision: Long) {
        if (revision <= lastBidsRevision) return

        lastBidsRevision = revision

        if (_uiState.value.isLoadingBids) {
            bidsRefreshPending = true
        } else {
            loadMyBids()
        }
    }

    init {
        observeProfile()
        loadProfile()
        loadMyCards()
        loadMyAuctions()
        loadMyBids()
    }

    private fun observeProfile() {
        viewModelScope.launch {
            profileManager.profile.collect { profile ->

                if (profile != null) {
                    _uiState.update {
                        it.withProfile(profile)
                    }
                } else {
                    _uiState.update {
                        it.copy(
                            username = "",
                            email = "",
                            description = null,
                            avatarNum = null
                        )
                    }
                }
            }
        }
    }

    fun loadProfile(
        forceRefresh: Boolean = false
    ) {
        if (loadInProgress) return

        loadInProgress = true

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    errorMessage = null
                )
            }

            try {
                val profile = profileManager.loadProfile(
                    forceRefresh = forceRefresh
                )

                _uiState.update {
                    it.withProfile(profile).copy(
                        isLoading = false,
                        errorMessage = null
                    )
                }

            } catch (e: CancellationException) {
                throw e

            } catch (e: HttpException) {
                val message = when (e.code()) {
                    401, 403 ->
                        "No se ha podido acceder al perfil. Inicia sesión de nuevo."

                    404 ->
                        "No se ha encontrado el perfil."

                    in 500..599 ->
                        "El servidor no está disponible en este momento."

                    else ->
                        "No se ha podido cargar el perfil."
                }

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = message
                    )
                }

            } catch (e: IOException) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "No se ha podido conectar con el servidor."
                    )
                }

            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "Ha ocurrido un error al cargar el perfil."
                    )
                }

            } finally {
                loadInProgress = false
            }
        }
    }

    fun loadMyCards() {
        if (cardsLoadInProgress) return

        cardsLoadInProgress = true

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoadingCards = true,
                    cardsError = null
                )
            }

            try {
                val cards = getMyCardsUseCase()

                val collection = cards.map { card ->
                    CollectionCardUiModel(
                        id = card.id,
                        name = card.name,
                        imageUrl = NetworkModule.resolveImageUrl(card.image),
                        category = card.category
                    )
                }

                _uiState.update {
                    it.copy(
                        collection = collection,
                        cardsCount = collection.size,
                        isLoadingCards = false,
                        cardsError = null
                    )
                }

            } catch (e: CancellationException) {
                throw e

            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoadingCards = false,
                        cardsError = ProfileCardsError.LOAD_FAILED
                    )
                }
            } finally {
                cardsLoadInProgress = false

                if (cardsRefreshPending) {
                    cardsRefreshPending = false
                    loadMyCards()
                }
            }
        }
    }

    fun loadMyAuctions() {
        if (_uiState.value.isLoadingAuctions) return

        _uiState.update {
            it.copy(
                isLoadingAuctions = true,
                auctionsLoadError = false
            )
        }

        viewModelScope.launch {
            try {
                val auctions = getMyAuctionsUseCase()
                    .map { it.toActivityUi() }

                _uiState.update {
                    it.copy(
                        auctions = auctions,
                        auctionsCount = auctions.size,
                        isLoadingAuctions = false,
                        auctionsLoadError = false
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoadingAuctions = false,
                        auctionsLoadError = true
                    )
                }
            } finally {
                if (auctionsRefreshPending) {
                    auctionsRefreshPending = false
                    loadMyAuctions()
                }
            }
        }
    }

    fun loadMyBids() {
        if (_uiState.value.isLoadingBids) return

        _uiState.update {
            it.copy(
                isLoadingBids = true,
                bidsLoadError = false
            )
        }

        viewModelScope.launch {
            try {
                val bids = getMyBidsUseCase()
                    .map { it.toActivityUi() }

                _uiState.update {
                    it.copy(
                        bids = bids,
                        bidsCount = bids.size,
                        isLoadingBids = false,
                        bidsLoadError = false
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoadingBids = false,
                        bidsLoadError = true
                    )
                }
            } finally {
                if (bidsRefreshPending) {
                    bidsRefreshPending = false
                    loadMyBids()
                }
            }
        }
    }

    private fun ProfileUiState.withProfile(
        profile: Profile
    ): ProfileUiState {
        return copy(
            username = profile.username,
            email = profile.email,
            description = profile.description,
            avatarNum = profile.avatarNum
        )
    }
}