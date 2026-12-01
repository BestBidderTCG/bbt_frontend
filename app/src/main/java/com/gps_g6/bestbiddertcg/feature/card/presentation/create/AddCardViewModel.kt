package com.gps_g6.bestbiddertcg.feature.card.presentation.create

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gps_g6.bestbiddertcg.feature.card.data.local.CardImageReader
import com.gps_g6.bestbiddertcg.feature.card.domain.model.CardCategory
import com.gps_g6.bestbiddertcg.feature.card.domain.model.CardCollection
import com.gps_g6.bestbiddertcg.feature.card.domain.model.CardCondition
import com.gps_g6.bestbiddertcg.feature.card.domain.model.CreateCard
import com.gps_g6.bestbiddertcg.feature.card.domain.usecase.CreateCardUseCase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AddCardViewModel(
    private val createCardUseCase: CreateCardUseCase,
    private val imageReader: CardImageReader
) : ViewModel() {

    private val _uiState = MutableStateFlow(AddCardUiState())
    val uiState = _uiState.asStateFlow()

    fun createCard(
        imageUri: Uri,
        name: String,
        category: CardCategory,
        collection: CardCollection?,
        number: String,
        condition: CardCondition,
        description: String
    ) {
        if (_uiState.value.isCreating) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(isCreating = true, errorMessage = null)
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

                val image = imageReader.read(imageUri)

                val card = createCardUseCase(
                    card = CreateCard(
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
                        isCreating = false,
                        createdCardId = card.id
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isCreating = false,
                        errorMessage = when (e) {
                            is IllegalArgumentException ->
                                e.message ?: "Datos de carta no válidos."
                            else ->
                                "No se ha podido añadir la carta. Inténtalo de nuevo."
                        }
                    )
                }
            }
        }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    fun onCardCreatedHandled() {
        _uiState.update { it.copy(createdCardId = null) }
    }
}
