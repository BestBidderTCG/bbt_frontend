package com.gps_g6.bestbiddertcg.feature.auction.presentation.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.gps_g6.bestbiddertcg.feature.auction.domain.model.BidHistoryItem
import androidx.compose.ui.tooling.preview.Preview
import com.gps_g6.bestbiddertcg.R
import com.gps_g6.bestbiddertcg.core.ui.theme.AppSpacing
import com.gps_g6.bestbiddertcg.core.ui.theme.AppTypography
import com.gps_g6.bestbiddertcg.core.ui.theme.Background
import com.gps_g6.bestbiddertcg.core.ui.theme.BestBidderTCGTheme
import com.gps_g6.bestbiddertcg.core.ui.theme.Surface as AppSurface
import com.gps_g6.bestbiddertcg.core.ui.theme.TextPrimary
import com.gps_g6.bestbiddertcg.feature.auction.domain.model.AuctionStatus
import com.gps_g6.bestbiddertcg.feature.auction.domain.model.NotificationMode
import com.gps_g6.bestbiddertcg.feature.auction.presentation.detail.components.AuctionBidSection
import com.gps_g6.bestbiddertcg.feature.auction.presentation.detail.components.AuctionCardHeader
import com.gps_g6.bestbiddertcg.feature.auction.presentation.detail.components.AuctionInfoSection
import com.gps_g6.bestbiddertcg.feature.auction.presentation.detail.components.AuctionSellerSection
import com.gps_g6.bestbiddertcg.feature.card.domain.model.CardCategory
import com.gps_g6.bestbiddertcg.feature.card.domain.model.CardCollection
import com.gps_g6.bestbiddertcg.feature.card.domain.model.CardCondition
import com.gps_g6.bestbiddertcg.feature.favorites.presentation.components.AuctionNotificationDialog

@Composable
fun AuctionDetailScreen(
    uiState: AuctionDetailUiState,
    onBackClick: () -> Unit,
    onFavoriteClick: () -> Unit,
    onEditClick: () -> Unit,
    onBidClick: () -> Unit,
    onHistoryClick: () -> Unit,
    onNotificationModeChange: (NotificationMode) -> Unit,
    modifier: Modifier = Modifier,
    onSellerClick: (() -> Unit)? = null,
    onBidderClick: (BidHistoryItem) -> Unit = {},
    onRetryHistory: () -> Unit = {},
    onBoostClick: (() -> Unit)? = null,
    onCountdownFinished: () -> Unit = {}
) {
    // Controla si el cuadro de notificaciones está abierto.
    var showNotificationDialog by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Background)
    ) {
        // Top bar
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = AppSurface
        ) {
            androidx.compose.foundation.layout.Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(AppSpacing.xxl + AppSpacing.xl),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBackClick) {
                    Icon(
                        painter = painterResource(R.drawable.ic_arrow_back),
                        contentDescription = "Volver",
                        tint = Color.Unspecified
                    )
                }

                Text(
                    text = if (uiState.isOwner) stringResource(R.string.auction_history_own_detail) else "Detalle de subasta",
                    style = AppTypography.headlineMedium,
                    color = TextPrimary
                )
            }
        }

        Spacer(modifier = Modifier.height(AppSpacing.l))

        when {
            uiState.isLoading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        color = TextPrimary
                    )
                }
            }

            uiState.errorMessage != null -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(AppSpacing.l),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = uiState.errorMessage,
                        style = AppTypography.bodyLarge,
                        color = TextPrimary
                    )
                }
            }

            else -> {
                // Scrollable auction content
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.l)
                ) {
                    AuctionCardHeader(
                        uiState = uiState,
                        onFavoriteClick = onFavoriteClick,
                        onEditClick = onEditClick,
                        onHistoryClick = onHistoryClick,
                        onBellClick = { showNotificationDialog = true }
                    )

                    AuctionBidSection(
                        uiState = uiState,
                        onBidClick = onBidClick,
                        onHistoryClick = onHistoryClick,
                        onBidderClick = onBidderClick,
                        onRetryHistory = onRetryHistory,
                        onBoostClick = onBoostClick,
                        onCountdownFinished = onCountdownFinished,
                        modifier = Modifier.padding(horizontal = AppSpacing.l)
                    )

                    AuctionInfoSection(
                        uiState = uiState,
                        modifier = Modifier.padding(horizontal = AppSpacing.l)
                    )

                    if (!uiState.isOwner) {
                        AuctionSellerSection(
                            uiState = uiState,
                            onSellerClick = onSellerClick,
                            modifier = Modifier.padding(horizontal = AppSpacing.l)
                        )
                    }

                    Spacer(modifier = Modifier.height(AppSpacing.s))
                }
            }
        }
    }

    // Cuadro para elegir qué notificaciones se reciben de esta subasta.
    if (showNotificationDialog) {
        AuctionNotificationDialog(
            cardName = uiState.cardName,
            selected = uiState.notificationMode,
            onDismiss = { showNotificationDialog = false },
            onSave = { mode ->
                onNotificationModeChange(mode)
                showNotificationDialog = false
            }
        )
    }
}

/**
 * Vista previa de la pantalla de detalle de subasta.
 */
@Preview(
    name = "Detalle - Activa de otro usuario",
    showBackground = true,
    showSystemUi = false
)
@Composable
private fun AuctionDetailScreenPreview() {
    BestBidderTCGTheme {
        AuctionDetailScreen(
            uiState = AuctionDetailUiState(
                cardName = "Piplup",
                cardCategory = CardCategory.POKEMON,
                cardCollection = CardCollection.POKEMON_151,
                cardNumber = "393",
                cardImage = "",
                status = AuctionStatus.ACTIVE,
                isOwner = false,
                currentBid = 45.0,
                startingPrice = 10.0,
                bidCount = 12,
                remainingTime = "2 h 35 min",
                cardCondition = CardCondition.GOOD,
                minimumIncrement = 1.0,
                publishedAt = "12/10/2026, 14h20",
                description = "Subasto la carta ya que la tengo repe :p",
                sellerName = "PokeCollector"
            ),
            onBackClick = {},
            onFavoriteClick = {},
            onEditClick = {},
            onBidClick = {},
            onHistoryClick = {},
            onNotificationModeChange = {}
        )
    }
}

/**
 * Vista previa del detalle cuando el usuario tiene la puja más alta.
 */
@Preview(
    name = "Detalle - Voy ganando",
    showBackground = true,
    showSystemUi = false
)
@Composable
private fun AuctionDetailWinningBidPreview() {
    BestBidderTCGTheme {
        AuctionDetailScreen(
            uiState = AuctionDetailUiState(
                cardName = "Piplup",
                cardCategory = CardCategory.POKEMON,
                cardCollection = CardCollection.POKEMON_151,
                cardNumber = "393",
                cardImage = "",
                status = AuctionStatus.ACTIVE,
                isOwner = false,
                isWinningBid = true,
                currentBid = 45.0,
                startingPrice = 10.0,
                bidCount = 12,
                remainingTime = "2 h 35 min",
                cardCondition = CardCondition.GOOD,
                minimumIncrement = 1.0,
                publishedAt = "12/10/2026, 14h20",
                description = "Subasto la carta ya que la tengo repe :p",
                sellerName = "PokeCollector"
            ),
            onBackClick = {},
            onFavoriteClick = {},
            onEditClick = {},
            onBidClick = {},
            onHistoryClick = {},
            onNotificationModeChange = {}
        )
    }
}