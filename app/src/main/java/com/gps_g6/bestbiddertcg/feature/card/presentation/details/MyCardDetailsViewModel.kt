package com.gps_g6.bestbiddertcg.feature.card.presentation.details

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gps_g6.bestbiddertcg.core.network.NetworkModule
import com.gps_g6.bestbiddertcg.feature.card.domain.usecase.GetCardDetailsUseCase
import com.gps_g6.bestbiddertcg.feature.auction.domain.model.AuctionStatus
import com.gps_g6.bestbiddertcg.feature.card.domain.usecase.DeleteCardUseCase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MyCardDetailsViewModel(
    private val cardId: String,
    private val getCardDetailsUseCase: GetCardDetailsUseCase,
    private val deleteCardUseCase: DeleteCardUseCase
) : ViewModel() {

    private val _uiState =
        MutableStateFlow<MyCardDetailsUiState>(
            MyCardDetailsUiState.Loading
        )

    val uiState = _uiState.asStateFlow()

    private val _isDeleting = MutableStateFlow(false)
    val isDeleting = _isDeleting.asStateFlow()

    private val _isDeleted = MutableStateFlow(false)
    val isDeleted = _isDeleted.asStateFlow()

    private val _deleteError = MutableStateFlow<String?>(null)
    val deleteError = _deleteError.asStateFlow()

    init {
        loadCard()
    }

    fun loadCard() {
        viewModelScope.launch {
            _uiState.value = MyCardDetailsUiState.Loading

            try {
                val card = getCardDetailsUseCase(cardId)

                val availability = when (card.auction?.status) {
                    AuctionStatus.ACTIVE,
                    AuctionStatus.UPCOMING -> CardAvailability.InAuction(
                        auctionId = card.auction.id,
                        status = card.auction.status
                    )

                    else -> CardAvailability.Available
                }

                _uiState.value = MyCardDetailsUiState.Success(
                    MyCardDetailsUiModel(
                        id = card.id,
                        name = card.name,
                        imageUrl = NetworkModule.resolveImageUrl(card.image),
                        category = card.category,
                        collection = card.collection,
                        number = card.num,
                        condition = card.state,
                        description = card.description,
                        publishedAt = card.createdAt,
                        availability = availability
                    )
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.value = MyCardDetailsUiState.Error
            }
        }
    }

    fun deleteCard() {
        if (_isDeleting.value || _isDeleted.value) return

        val currentCard = (
                _uiState.value as? MyCardDetailsUiState.Success
                )?.card ?: return

        if (currentCard.availability !is CardAvailability.Available) {
            _deleteError.value = "No se puede eliminar una carta en subasta."
            return
        }

        viewModelScope.launch {
            _isDeleting.value = true
            _deleteError.value = null

            try {
                deleteCardUseCase(cardId)
                _isDeleted.value = true
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _deleteError.value =
                    "No se ha podido eliminar la carta. Inténtalo de nuevo."
            } finally {
                _isDeleting.value = false
            }
        }
    }

    fun clearDeleteError() {
        _deleteError.value = null
    }

}
