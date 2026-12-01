package com.gps_g6.bestbiddertcg.feature.auction.presentation.detail.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.gps_g6.bestbiddertcg.R
import com.gps_g6.bestbiddertcg.core.ui.theme.*
import com.gps_g6.bestbiddertcg.core.ui.theme.Surface as AppSurface
import com.gps_g6.bestbiddertcg.feature.auction.domain.model.BidHistoryItem
import com.gps_g6.bestbiddertcg.feature.auction.domain.model.AuctionStatus
import com.gps_g6.bestbiddertcg.feature.auction.presentation.detail.AuctionDetailUiState
import com.gps_g6.bestbiddertcg.feature.auction.presentation.history.components.BidderRow

@Composable
fun AuctionResultSection(
    uiState: AuctionDetailUiState,
    onBidderClick: (BidHistoryItem) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (uiState.status != AuctionStatus.FINISHED) return
    val winner = uiState.leadingBid
    val confirmedWinner = winner != null && !uiState.bidHistoryError
    val success = confirmedWinner && (uiState.isOwner || uiState.isCurrentUserWinner)
    val title = when {
        uiState.bidHistoryError -> R.string.auction_history_auction_finished
        !uiState.hasBids -> R.string.auction_history_finished_empty
        success && uiState.isOwner -> R.string.auction_history_sold
        success -> R.string.auction_history_you_won_auction
        else -> R.string.auction_history_auction_finished
    }
    val icon = when {
        success -> R.drawable.ic_check
        else -> R.drawable.ic_info
    }
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = AppSurface,
        shape = RoundedCornerShape(AppCornerRadius.medium),
        border = BorderStroke(1.dp, Border)
    ) {
        Column(
            modifier = Modifier.padding(AppSpacing.l),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.s)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(AppSpacing.s)) {
                Icon(painterResource(icon), null, Modifier.size(16.dp), tint = if (success) Success else TextSecondary)
                Text(stringResource(title), color = if (success) Success else TextPrimary, style = AppTypography.labelMedium)
            }
            when {
                uiState.bidHistoryError || (uiState.hasBids && winner == null) -> {
                    Text(stringResource(R.string.auction_history_result_error), color = TextSecondary, style = AppTypography.bodySmall)
                    TextButton(onClick = onRetry) { Text(stringResource(R.string.common_retry)) }
                }
                !uiState.hasBids -> Text(
                    stringResource(if (uiState.isOwner) R.string.auction_history_card_remains else R.string.auction_history_finished_empty_message),
                    color = TextSecondary, style = AppTypography.bodySmall
                )
                uiState.isCurrentUserWinner -> Text(
                    stringResource(R.string.auction_history_card_won), color = TextSecondary, style = AppTypography.bodySmall
                )
                winner != null -> {
                    Text(stringResource(R.string.auction_history_winning_bid), color = TextSecondary, style = AppTypography.bodySmall)
                    BidderRow(bidder = winner, showAmount = false, onClick = { onBidderClick(winner) })
                }
            }
        }
    }
}
