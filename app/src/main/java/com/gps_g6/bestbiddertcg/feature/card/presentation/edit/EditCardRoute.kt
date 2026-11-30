package com.gps_g6.bestbiddertcg.feature.card.presentation.edit

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gps_g6.bestbiddertcg.feature.card.data.CardModule
import com.gps_g6.bestbiddertcg.feature.card.data.local.CardImageReader
import com.gps_g6.bestbiddertcg.feature.card.presentation.create.AddCardScreen

@Composable
fun EditCardRoute(
    cardId: String,
    onBackClick: () -> Unit,
    onCardUpdated: () -> Unit
) {
    val context = LocalContext.current

    val factory = remember(context) {
        EditCardViewModelFactory(
            getCardDetailsUseCase = CardModule.getCardDetailsUseCase,
            updateCardUseCase = CardModule.updateCardUseCase,
            imageReader = CardImageReader(
                context.applicationContext.contentResolver
            )
        )
    }

    val viewModel: EditCardViewModel = viewModel(factory = factory)
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(cardId) {
        viewModel.loadCard(cardId)
    }

    LaunchedEffect(uiState.isSaved) {
        if (uiState.isSaved) {
            onCardUpdated()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(
                WindowInsets.statusBars.union(WindowInsets.displayCutout)
            )
    ) {
        when {
            uiState.isLoading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            uiState.card == null -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = uiState.errorMessage
                            ?: "No se ha podido cargar la carta."
                    )
                }
            }

            else -> {
                AddCardScreen(
                    onBackClick = onBackClick,
                    initialCard = uiState.card,
                    isCreating = uiState.isSaving,
                    errorMessage = uiState.errorMessage,
                    onUpdateCard = viewModel::updateCard
                )
            }
        }
    }

}
