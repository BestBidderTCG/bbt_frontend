package com.gps_g6.bestbiddertcg.feature.card.presentation.edit

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gps_g6.bestbiddertcg.feature.card.data.local.CardImageReader
import com.gps_g6.bestbiddertcg.feature.card.domain.model.CardCategory
import com.gps_g6.bestbiddertcg.feature.card.domain.model.CardCollection
import com.gps_g6.bestbiddertcg.feature.card.domain.model.CardCondition
import com.gps_g6.bestbiddertcg.feature.card.domain.model.UpdateCard
import com.gps_g6.bestbiddertcg.feature.card.domain.usecase.GetCardDetailsUseCase
import com.gps_g6.bestbiddertcg.feature.card.domain.usecase.UpdateCardUseCase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class EditCardViewModel(
    private val getCardDetailsUseCase: GetCardDetailsUseCase,
    private val updateCardUseCase: UpdateCardUseCase,
    private val imageReader: CardImageReader
) : ViewModel() {

    private val _uiState = MutableStateFlow(EditCardUiState())
    val uiState = _uiState.asStateFlow()

    fun loadCard(cardId: String) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(isLoading = true, errorMessage = null)
            }

            try {
                val card = getCardDetailsUseCase(cardId)

                _uiState.update {
                    it.copy(
                        card = card,
                        isLoading = false
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "No se ha podido cargar la carta."
                    )
                }
            }
        }
    }

    fun updateCard(
        imageUri: Uri?,
        name: String,
        category: CardCategory,
        collection: CardCollection?,
        number: String,
        condition: CardCondition,
        description: String
    ) {
        val cardId = _uiState.value.card?.id ?: return
        if (_uiState.value.isSaving) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(isSaving = true, errorMessage = null)
            }

            try {
                val parsedNumber = if (number.isBlank()) {
                    null
                } else {
                    number.trim().toIntOrNull()
                        ?: throw IllegalArgumentException(
                            "La numeración debe ser un número entero válido."
                        )
                }

                val image = imageUri?.let { imageReader.read(it) }

                updateCardUseCase(
                    cardId = cardId,
                    card = UpdateCard(
                        name = name,
                        category = category,
                        collection = collection,
                        num = parsedNumber,
                        state = condition,
                        description = description
                            .trim()
                            .takeIf { it.isNotEmpty() }
                    ),
                    image = image
                )

                _uiState.update {
                    it.copy(
                        isSaving = false,
                        isSaved = true
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        errorMessage = when (e) {
                            is IllegalArgumentException ->
                                e.message ?: "Datos de carta no válidos."
                            else ->
                                "No se han podido guardar los cambios."
                        }
                    )
                }
            }
        }
    }
}
