package com.gps_g6.bestbiddertcg.feature.auction.presentation.update

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gps_g6.bestbiddertcg.feature.auction.data.AuctionModule

@Composable
fun UpdateAuctionRoute(
    auctionId: String,
    onBackClick: () -> Unit,
    onAuctionUpdated: () -> Unit
) {
    val factory = remember(auctionId) {
        UpdateAuctionViewModelFactory(
            auctionId = auctionId,
            getAuctionDetailUseCase = AuctionModule.getAuctionDetailUseCase,
            updateAuctionUseCase = AuctionModule.updateAuctionUseCase
        )
    }

    val viewModel: UpdateAuctionViewModel = viewModel(
        key = "update_auction_$auctionId",
        factory = factory
    )

    val uiState by viewModel.uiState.collectAsState()

    val goBack = {
        if (!uiState.isSaving) {
            onBackClick()
        }
    }

    BackHandler(onBack = goBack)

    LaunchedEffect(Unit) {
        viewModel.start()
    }

    LaunchedEffect(uiState.isSaved) {
        if (uiState.isSaved) {
            viewModel.onSavedHandled()
            onAuctionUpdated()
        }
    }

    UpdateAuctionScreen(
        uiState = uiState,
        onBackClick = goBack,
        onRetry = viewModel::load,
        onStartingPriceChange = viewModel::updateStartingPrice,
        onDescriptionChange = viewModel::updateDescription,
        onDurationSelected = viewModel::updateDuration,
        onStartDateTimeChange = viewModel::updateStartDateTime,
        onSaveChanges = viewModel::saveChanges
    )
}
