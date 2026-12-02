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
import com.gps_g6.bestbiddertcg.feature.wallet.di.WalletModule
import java.text.NumberFormat
import java.util.Locale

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

    val balance by WalletModule.balanceManager.balance.collectAsState()

    val formattedBalance = balance?.let {
        NumberFormat.getCurrencyInstance(Locale("es", "ES")).format(it)
    }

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
        onWalletClick = onWalletClick,
        walletBalance = formattedBalance
    )
}