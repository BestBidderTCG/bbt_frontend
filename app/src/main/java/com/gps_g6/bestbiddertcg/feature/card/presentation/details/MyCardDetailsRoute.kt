package com.gps_g6.bestbiddertcg.feature.card.presentation.details

import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gps_g6.bestbiddertcg.R
import com.gps_g6.bestbiddertcg.core.ui.components.ConfirmationDialog
import com.gps_g6.bestbiddertcg.core.ui.theme.Error
import com.gps_g6.bestbiddertcg.feature.card.data.CardModule

@Composable
fun MyCardDetailsRoute(
    cardId: String,
    onBackClick: () -> Unit,
    onAuctionClick: (String) -> Unit,
    onEditCardClick: (String) -> Unit,
    onCreateAuctionClick: (String) -> Unit,
    onDeleteCardClick: (String) -> Unit,
    readOnly: Boolean = false,
    cardUpdated: Boolean = false,
    onCardUpdateHandled: () -> Unit = {}
) {
    val factory = remember(cardId) {
        object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(
                modelClass: Class<T>
            ): T {
                return MyCardDetailsViewModel(
                    cardId = cardId,
                    getCardDetailsUseCase =
                        CardModule.getCardDetailsUseCase,
                    deleteCardUseCase =
                        CardModule.deleteCardUseCase
                ) as T
            }
        }
    }

    val viewModel: MyCardDetailsViewModel = viewModel(
        key = "card-details-$cardId",
        factory = factory
    )

    var showDeleteDialog by rememberSaveable {
        mutableStateOf(false)
    }

    val isDeleting by viewModel.isDeleting.collectAsState()
    val isDeleted by viewModel.isDeleted.collectAsState()
    val deleteError by viewModel.deleteError.collectAsState()

    LaunchedEffect(cardUpdated) {
        if (cardUpdated) {
            viewModel.loadCard()
            onCardUpdateHandled()
        }
    }

    LaunchedEffect(isDeleted) {
        if (isDeleted) {
            onDeleteCardClick(cardId)
        }
    }

    val uiState by viewModel.uiState.collectAsState()

    MyCardDetailsScreen(
        uiState = uiState,
        onBackClick = onBackClick,
        onRetryClick = viewModel::loadCard,
        onAuctionClick = onAuctionClick,
        onEditCardClick = { onEditCardClick(cardId) },
        onCreateAuctionClick = { onCreateAuctionClick(cardId) },
        onDeleteCardClick = {
            viewModel.clearDeleteError()
            showDeleteDialog = true
        },
        readOnly = readOnly
    )

    if (showDeleteDialog) {
        val card = (
                uiState as? MyCardDetailsUiState.Success
                )?.card

        if (card != null && !readOnly) {
            ConfirmationDialog(
                title = "¿Eliminar carta?",
                message = "¿Quieres eliminar ${card.name} de tu colección?",
                additionalMessage = deleteError
                    ?: "Esta acción no se puede deshacer.",
                confirmText = if (isDeleting) "Eliminando..." else "Eliminar",
                cancelText = "Cancelar",
                buttonColor = Error,
                iconRes = R.drawable.ic_delete,
                isConfirmEnabled = !isDeleting,
                onConfirm = {
                    viewModel.deleteCard()
                },
                onDismiss = {
                    if (!isDeleting) {
                        showDeleteDialog = false
                        viewModel.clearDeleteError()
                    }
                }
            )
        }
    }

}
