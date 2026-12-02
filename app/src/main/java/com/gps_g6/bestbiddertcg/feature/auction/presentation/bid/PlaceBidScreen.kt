
package com.gps_g6.bestbiddertcg.feature.auction.presentation.bid

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.gps_g6.bestbiddertcg.R
import com.gps_g6.bestbiddertcg.core.ui.theme.BestBidderTCGTheme
import com.gps_g6.bestbiddertcg.core.ui.theme.Surface as AppSurface
import com.gps_g6.bestbiddertcg.core.ui.theme.*
import com.gps_g6.bestbiddertcg.feature.auction.presentation.bid.components.*

@Composable
fun PlaceBidScreen(
    uiState: PlaceBidUiState,
    onBackClick: () -> Unit,
    onBidAmountChange: (String) -> Unit,
    onConfirmBid: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showConfirmationDialog by remember {
        mutableStateOf(false)
    }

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
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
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
                    text = "Realizar puja",
                    style = AppTypography.headlineMedium,
                    color = TextPrimary
                )
            }
        }

        // Scrollable content
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(AppSpacing.l),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.l)
        ) {
            BidAuctionCard(
                cardName = uiState.cardName,
                cardCategory = uiState.cardCategory,
                cardImage = uiState.cardImage,
                remainingTime = uiState.remainingTime,
                boosted = uiState.boosted
            )

            if (uiState.hasOutbid) {
                BidOutbidSection()
            }

            BidAmountSection(
                currentBid = uiState.currentBid,
                hasBids = uiState.hasBids,
                minimumIncrement = uiState.minimumIncrement,
                minimumAllowedBid = uiState.minimumAllowedBid
            )

            // Wallet balance and bid input in the same card
            BidInputSection(
                bidAmount = uiState.bidAmount,
                minimumAllowedBid = uiState.minimumAllowedBid,
                walletBalance = uiState.walletBalance,
                isWalletBalanceLoading = uiState.isWalletBalanceLoading,
                walletBalanceError = uiState.walletBalanceError,
                hasBids = uiState.hasBids,
                onBidAmountChange = onBidAmountChange
            )

            if (uiState.errorMessage != null) {
                BidErrorSection(message = uiState.errorMessage)
            } else {
                BidWarningSection()
            }
        }

        // Fixed bottom button
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = AppSurface,
            shadowElevation = 4.dp
        ) {
            Button(
                onClick = {
                    showConfirmationDialog = true
                },
                enabled = uiState.canPlaceBid,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = AppSpacing.l,
                        vertical = AppSpacing.m
                    )
                    .height(60.dp),
                shape = RoundedCornerShape(AppCornerRadius.medium),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFD0440A)
                )
            ) {
                if (uiState.isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(
                        text = "Continuar",
                        style = AppTypography.titleMedium
                    )
                }
            }
        }
    }

    // Confirmation dialog
    if (showConfirmationDialog) {
        BidConfirmationDialog(
            bidAmount = uiState.parsedBidAmount ?: 0.0,
            onConfirm = {
                showConfirmationDialog = false
                onConfirmBid()
            },
            onDismiss = {
                showConfirmationDialog = false
            }
        )
    }

    if (uiState.isAuctionFinished) {
        AuctionFinishedDialog(
            onDismiss = onBackClick
        )
    }
}

@Preview(
    name = "Realizar puja",
    showBackground = true,
    showSystemUi = false,
    widthDp = 440,
    heightDp = 900
)
@Composable
private fun PlaceBidScreenPreview() {
    BestBidderTCGTheme {
        PlaceBidScreen(
            uiState = PlaceBidUiState(
                auctionId = "123",
                cardName = "Piplup",
                cardImage = null,
                cardCategory = "Pokémon",
                currentBid = 45.00,
                minimumIncrement = 1.00,
                remainingTime = "2 h 35 min",
                bidAmount = "45,00",
                walletBalance = 80.0,
                isWalletBalanceLoading = false,
                walletBalanceError = false
            ),
            onBackClick = {},
            onBidAmountChange = {},
            onConfirmBid = {}
        )
    }
}
