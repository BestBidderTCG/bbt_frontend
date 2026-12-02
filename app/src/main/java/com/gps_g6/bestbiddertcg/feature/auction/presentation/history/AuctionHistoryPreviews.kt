package com.gps_g6.bestbiddertcg.feature.auction.presentation.history

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.gps_g6.bestbiddertcg.core.ui.theme.BestBidderTCGTheme
import com.gps_g6.bestbiddertcg.feature.auction.domain.model.AuctionStatus
import com.gps_g6.bestbiddertcg.feature.auction.domain.model.BidHistoryItem
import com.gps_g6.bestbiddertcg.feature.auction.presentation.detail.AuctionDetailScreen
import com.gps_g6.bestbiddertcg.feature.auction.presentation.detail.AuctionDetailUiState
import com.gps_g6.bestbiddertcg.feature.card.domain.model.CardCategory
import com.gps_g6.bestbiddertcg.feature.card.domain.model.CardCollection
import com.gps_g6.bestbiddertcg.feature.card.domain.model.CardCondition

private val sampleBids = listOf(
    BidHistoryItem("collector", "PokeCollector", 1, 45.0),
    BidHistoryItem("me", "Mi usuario", 1, 40.0),
    BidHistoryItem("collector", "PokeCollector", 1, 35.0),
    BidHistoryItem("petunia", "Petunia", 1, 25.0),
    BidHistoryItem("me", "Mi usuario", 1, 15.0)
)

private fun sample(status: AuctionStatus, owner: Boolean, hasBids: Boolean, winning: Boolean = false): AuctionDetailUiState {
    val history = if (!hasBids) emptyList() else sampleBids.mapIndexed { index, bid ->
        when {
            owner && bid.bidderId == "me" -> bid.copy(bidderId = "petunia", bidderName = "Petunia")
            winning && index == 0 -> bid.copy(bidderId = "me", bidderName = "Mi usuario")
            else -> bid
        }
    }
    return AuctionDetailUiState(
        auctionId = "sample", cardName = "Piplup", cardCategory = CardCategory.POKEMON,
        cardCollection = CardCollection.POKEMON_151, cardNumber = "393", status = status,
        isOwner = owner, isWinningBid = winning && status == AuctionStatus.ACTIVE,
        currentBid = if (hasBids) 45.0 else 10.0, startingPrice = 10.0, bidCount = history.size,
        remainingTime = "2 h 35 min", cardCondition = CardCondition.GOOD,
        minimumIncrement = 1.0, publishedAt = "12/10/2026, 14h20",
        scheduledStart = "18/11/2026, 18h00", duration = "3 días", finishedAt = "18/11/2026, 18h00",
        description = "Subasto la carta ya que la tengo repe :p", sellerName = "Petunia", sellerAvatar = 1,
        currentUserId = "me", bidHistory = history
    )
}

class AuctionDetailPreviewProvider : PreviewParameterProvider<AuctionDetailUiState> {
    override val values = sequenceOf(
        sample(AuctionStatus.UPCOMING, true, false),
        sample(AuctionStatus.ACTIVE, true, false),
        sample(AuctionStatus.ACTIVE, true, true),
        sample(AuctionStatus.FINISHED, true, true),
        sample(AuctionStatus.FINISHED, true, false),
        sample(AuctionStatus.UPCOMING, false, false),
        sample(AuctionStatus.ACTIVE, false, false),
        sample(AuctionStatus.ACTIVE, false, true),
        sample(AuctionStatus.ACTIVE, false, true, true),
        sample(AuctionStatus.FINISHED, false, true, true),
        sample(AuctionStatus.FINISHED, false, true),
        sample(AuctionStatus.FINISHED, false, false)
    )
}

class BidHistoryPreviewProvider : PreviewParameterProvider<AuctionDetailUiState> {
    override val values = AuctionDetailPreviewProvider().values.filter { it.canViewHistory } +
            sequenceOf(sample(AuctionStatus.ACTIVE, false, true).copy(bidHistoryError = true))
}

@Preview(name = "Detalle de subasta - estados", showBackground = true, widthDp = 360, heightDp = 800)
@Composable
private fun DetailStatesPreview(@PreviewParameter(AuctionDetailPreviewProvider::class) state: AuctionDetailUiState) {
    BestBidderTCGTheme {
        AuctionDetailScreen(
            uiState = state,
            onBackClick = {},
            onFavoriteClick = {},
            onEditClick = {},
            onBidClick = {},
            onHistoryClick = {},
            onNotificationModeChange = {}
        )
    }
}

@Preview(name = "Historial - estados", showBackground = true, widthDp = 360, heightDp = 800)
@Composable
private fun HistoryStatesPreview(@PreviewParameter(BidHistoryPreviewProvider::class) state: AuctionDetailUiState) {
    BestBidderTCGTheme {
        BidHistoryScreen(state, {}, {}, {}, {})
    }
}