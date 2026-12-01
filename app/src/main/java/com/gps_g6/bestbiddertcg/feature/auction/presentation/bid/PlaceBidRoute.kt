package com.gps_g6.bestbiddertcg.feature.auction.presentation.bid

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.gps_g6.bestbiddertcg.feature.auction.presentation.detail.AuctionDetailUiState

@Composable
fun PlaceBidRoute(
    auction: AuctionDetailUiState,
    viewModel: PlaceBidViewModel,
    onBackClick: () -> Unit,
    onBidSuccessful: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(auction.auctionId) {
        viewModel.initialize(auction)
    }

    LaunchedEffect(uiState.isBidSuccessful) {
        if (uiState.isBidSuccessful) {
            viewModel.onBidSuccessfulHandled()
            onBidSuccessful()
        }
    }

    PlaceBidScreen(
        uiState = uiState,
        onBackClick = onBackClick,
        onBidAmountChange = viewModel::updateBidAmount,
        onConfirmBid = viewModel::placeBid
    )
}