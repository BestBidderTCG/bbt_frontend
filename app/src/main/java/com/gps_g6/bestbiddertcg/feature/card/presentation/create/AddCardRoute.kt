package com.gps_g6.bestbiddertcg.feature.card.presentation.create

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gps_g6.bestbiddertcg.feature.card.data.CardModule
import com.gps_g6.bestbiddertcg.feature.card.data.local.CardImageReader

@Composable
fun AddCardRoute(
    onBackClick: () -> Unit,
    onCardCreated: () -> Unit
) {
    val context = LocalContext.current

    val factory = remember(context) {
        AddCardViewModelFactory(
            createCardUseCase = CardModule.createCardUseCase,
            imageReader = CardImageReader(
                context.applicationContext.contentResolver
            )
        )
    }

    val viewModel: AddCardViewModel = viewModel(factory = factory)
    val uiState by viewModel.uiState.collectAsState()

    val goBack = {
        if (!uiState.isCreating) {
            onBackClick()
        }
    }

    BackHandler(onBack = goBack)

    LaunchedEffect(uiState.createdCardId) {
        if (uiState.createdCardId != null) {
            viewModel.onCardCreatedHandled()
            onCardCreated()
        }
    }

    AddCardScreen(
        onBackClick = goBack,
        isCreating = uiState.isCreating,
        errorMessage = uiState.errorMessage,
        onCreateCard = viewModel::createCard
    )
}
