package com.gps_g6.bestbiddertcg.feature.profile.presentation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gps_g6.bestbiddertcg.feature.card.data.CardModule
import com.gps_g6.bestbiddertcg.feature.profile.di.ProfileModule

@Composable
fun ProfileRoute(
    onCardClick: (String) -> Unit = {},
    onAuctionClick: (String) -> Unit = {},
    onEditProfileClick: () -> Unit = {},
    onWalletClick: () -> Unit = {}
) {

    val factory = remember {
        object : ViewModelProvider.Factory {

            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(
                modelClass: Class<T>
            ): T {
                require(
                    modelClass.isAssignableFrom(
                        ProfileViewModel::class.java
                    )
                )

                return ProfileViewModel(
                    profileManager = ProfileModule.profileManager,
                    getMyCardsUseCase = CardModule.getMyCardsUseCase
                ) as T
            }
        }
    }

    val viewModel: ProfileViewModel = viewModel(
        factory = factory
    )

    val uiState by viewModel.uiState.collectAsState()

    ProfileScreen(
        profile = uiState,
        onEditProfile = onEditProfileClick,
        onRetryClick = {
            viewModel.loadProfile(forceRefresh = true)
        },
        onCardClick = { card ->
            onCardClick(card.id)
        },
        onAuctionClick = { auction ->
            onAuctionClick(auction.id)
        },
        onRetryCardsClick = {
            viewModel.loadMyCards()
        },
        onWalletClick = onWalletClick
    )
}