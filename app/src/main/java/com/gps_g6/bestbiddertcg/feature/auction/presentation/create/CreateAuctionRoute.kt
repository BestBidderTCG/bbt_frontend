package com.gps_g6.bestbiddertcg.feature.auction.presentation.create

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gps_g6.bestbiddertcg.feature.auction.data.AuctionModule
import com.gps_g6.bestbiddertcg.feature.card.data.CardModule
import com.gps_g6.bestbiddertcg.feature.card.data.local.CardImageReader
import com.gps_g6.bestbiddertcg.feature.profile.di.ProfileModule

@Composable
fun CreateAuctionRoute(
    onBackClick: () -> Unit,
    onAuctionCreated: () -> Unit,
    lockedCardId: String? = null
) {
    val context = LocalContext.current

    val factory = remember(context) {
        CreateAuctionViewModelFactory(
            createAuctionUseCase = AuctionModule.createAuctionUseCase,
            getMyCardsUseCase = CardModule.getMyCardsUseCase,
            profileManager = ProfileModule.profileManager,
            createCardUseCase = CardModule.createCardUseCase,
            imageReader = CardImageReader(
                context.applicationContext.contentResolver
            )
        )
    }

    val viewModel: CreateAuctionViewModel = viewModel(
        factory = factory
    )

    val uiState by viewModel.uiState.collectAsState()

    val goBack = {
        if (!uiState.isCreating) {
            onBackClick()
        }
    }

    BackHandler(onBack = goBack)

    LaunchedEffect(lockedCardId) {
        viewModel.start(lockedCardId)
    }

    LaunchedEffect(uiState.createdAuction) {
        if (uiState.createdAuction != null) {
            viewModel.onAuctionCreatedHandled()
            onAuctionCreated()
        }
    }

    CreateAuctionScreen(
        uiState = uiState,
        onBackClick = goBack,
        onLoadCards = viewModel::loadCards,
        onCardSelected = viewModel::selectCard,
        onStartingPriceChange = viewModel::updateStartingPrice,
        onDescriptionChange = viewModel::updateDescription,
        onDurationSelected = viewModel::updateDuration,
        onStartDateTimeChange = viewModel::updateStartDateTime,
        onCreateAuction = { newCard ->
            viewModel.createAuction(newCard)
        },
        onShowError = viewModel::showError
    )
}