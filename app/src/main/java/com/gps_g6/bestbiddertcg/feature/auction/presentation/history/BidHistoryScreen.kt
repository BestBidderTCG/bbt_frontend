package com.gps_g6.bestbiddertcg.feature.auction.presentation.history

import com.gps_g6.bestbiddertcg.core.ui.format.formatEuro
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.gps_g6.bestbiddertcg.R
import com.gps_g6.bestbiddertcg.core.network.NetworkModule
import com.gps_g6.bestbiddertcg.core.ui.components.AppTopBar
import com.gps_g6.bestbiddertcg.core.ui.components.EmptyState
import com.gps_g6.bestbiddertcg.core.ui.theme.*
import com.gps_g6.bestbiddertcg.core.ui.theme.Surface as AppSurface
import com.gps_g6.bestbiddertcg.feature.auction.domain.model.AuctionStatus
import com.gps_g6.bestbiddertcg.feature.auction.domain.model.BidHistoryItem
import com.gps_g6.bestbiddertcg.feature.auction.presentation.components.AuctionBoostIndicator
import com.gps_g6.bestbiddertcg.feature.auction.presentation.detail.AuctionDetailUiState
import com.gps_g6.bestbiddertcg.feature.auction.presentation.history.components.BidderRow

@Composable
fun BidHistoryScreen(
    uiState: AuctionDetailUiState,
    onBackClick: () -> Unit,
    onBidderClick: (BidHistoryItem) -> Unit,
    onBidClick: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxSize().background(Background)) {
        AppTopBar(
            title = stringResource(R.string.auction_history_title),
            navigationIcon = R.drawable.ic_arrow_back,
            navigationDescription = stringResource(R.string.common_back),
            onNavigationClick = onBackClick
        )
        when {
            uiState.isLoading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Primary)
            }
            uiState.errorMessage != null -> HistoryError(onRetry)
            !uiState.canViewHistory -> Box(Modifier.fillMaxSize().padding(AppSpacing.l), contentAlignment = Alignment.Center) {
                Text(stringResource(R.string.auction_history_unavailable), color = TextSecondary, textAlign = TextAlign.Center)
            }
            else -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(AppSpacing.l),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.s)
            ) {
                item { HistoryAuctionSummary(uiState) }
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = AppSpacing.s),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(stringResource(R.string.auction_history_section), color = TextPrimary, style = AppTypography.labelMedium)
                        Text(pluralStringResource(R.plurals.auction_history_bid_count, uiState.bidCount, uiState.bidCount), color = TextSecondary, style = AppTypography.bodySmall)
                    }
                }
                when {
                    uiState.bidHistoryError -> item { HistoryError(onRetry) }
                    uiState.bidHistory.isEmpty() -> item { HistoryEmpty(uiState, onBidClick) }
                    else -> itemsIndexed(uiState.bidHistory) { index, bidder ->
                        val isMe = uiState.isMyBid(bidder)
                        val indicator = uiState.bidIndicatorRes(index)?.let { stringResource(it) }
                        Surface(
                            color = AppSurface,
                            shape = RoundedCornerShape(AppCornerRadius.medium),
                            border = BorderStroke(1.dp, Border)
                        ) {
                            BidderRow(bidder, onClick = { onBidderClick(bidder) }, isCurrentUser = isMe, indicator = indicator)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HistoryAuctionSummary(uiState: AuctionDetailUiState) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = AppSurface,
        shape = RoundedCornerShape(AppCornerRadius.medium),
        border = BorderStroke(1.dp, Border)
    ) {
        Row(
            modifier = Modifier.padding(AppSpacing.m),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.m)
        ) {
            val imageModifier = Modifier.size(width = 56.dp, height = 80.dp)
                .clip(RoundedCornerShape(AppCornerRadius.small))
            if (LocalInspectionMode.current) {
                androidx.compose.foundation.Image(painterResource(R.drawable.sample_piplup), uiState.cardName, imageModifier, contentScale = ContentScale.Fit)
            } else {
                AsyncImage(
                    model = uiState.cardImage,
                    imageLoader = NetworkModule.imageLoader(LocalContext.current),
                    contentDescription = uiState.cardName,
                    modifier = imageModifier,
                    contentScale = ContentScale.Fit,
                    error = painterResource(R.drawable.ic_collection_inactive),
                    fallback = painterResource(R.drawable.ic_collection_inactive)
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
                Text(uiState.cardName, color = TextPrimary, style = AppTypography.bodyMedium, fontWeight = FontWeight.SemiBold)
                if (uiState.boosted) AuctionBoostIndicator()
                Text(stringResource(uiState.priceLabelRes), color = TextSecondary, style = AppTypography.bodySmall)
                Text(formatEuro(uiState.displayedPrice), color = Primary, style = AppTypography.headlineMedium)
            }
        }
    }
}

@Composable
private fun HistoryEmpty(uiState: AuctionDetailUiState, onBidClick: () -> Unit) {
    val canBid = uiState.canBidFromEmptyHistory
    EmptyState(
        title = stringResource(R.string.auction_history_empty),
        description = stringResource(when {
            uiState.status == AuctionStatus.FINISHED -> R.string.auction_history_finished_empty_message
            uiState.isOwner -> R.string.auction_history_owner_empty
            else -> R.string.auction_history_other_empty
        }),
        actionLabel = stringResource(R.string.auction_history_bid),
        onAction = onBidClick,
        showAction = canBid,
        textAlign = TextAlign.Center,
        modifier = Modifier.padding(top = AppSpacing.xxl),
        icon = {
            Box(Modifier.size(72.dp).background(PrimaryLight, CircleShape), contentAlignment = Alignment.Center) {
                Icon(painterResource(R.drawable.ic_bid_orange), null, Modifier.size(32.dp), tint = Primary)
            }
        }
    )
}

@Composable
private fun HistoryError(onRetry: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(AppSpacing.l),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(AppSpacing.s)
    ) {
        Text(stringResource(R.string.auction_history_load_error), color = TextSecondary, textAlign = TextAlign.Center)
        TextButton(onClick = onRetry) { Text(stringResource(R.string.common_retry)) }
    }
}