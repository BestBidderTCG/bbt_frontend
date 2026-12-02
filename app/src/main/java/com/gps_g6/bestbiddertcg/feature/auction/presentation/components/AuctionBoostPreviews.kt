package com.gps_g6.bestbiddertcg.feature.auction.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.unit.dp
import com.gps_g6.bestbiddertcg.core.ui.theme.*
import com.gps_g6.bestbiddertcg.feature.auction.domain.model.AUCTION_BOOST_COST
import com.gps_g6.bestbiddertcg.feature.auction.domain.model.AuctionStatus
import com.gps_g6.bestbiddertcg.feature.auction.domain.model.BidHistoryItem
import com.gps_g6.bestbiddertcg.feature.auction.presentation.AuctionUiModel
import com.gps_g6.bestbiddertcg.feature.auction.presentation.BidOutcome
import com.gps_g6.bestbiddertcg.feature.auction.presentation.bid.PlaceBidScreen
import com.gps_g6.bestbiddertcg.feature.auction.presentation.bid.PlaceBidUiState
import com.gps_g6.bestbiddertcg.feature.auction.presentation.detail.AuctionDetailScreen
import com.gps_g6.bestbiddertcg.feature.auction.presentation.detail.AuctionDetailUiState
import com.gps_g6.bestbiddertcg.feature.auction.presentation.history.BidHistoryScreen
import com.gps_g6.bestbiddertcg.feature.card.domain.model.CardCategory
import com.gps_g6.bestbiddertcg.feature.card.domain.model.CardCollection
import com.gps_g6.bestbiddertcg.feature.card.domain.model.CardCondition
import com.gps_g6.bestbiddertcg.feature.profile.presentation.ProfileSampleData
import com.gps_g6.bestbiddertcg.feature.profile.presentation.ProfileScreen
import com.gps_g6.bestbiddertcg.feature.profile.presentation.ProfileTab
import com.gps_g6.bestbiddertcg.feature.profile.presentation.components.AuctionCard
import com.gps_g6.bestbiddertcg.feature.social.presentation.SocialScreen
import com.gps_g6.bestbiddertcg.feature.social.presentation.CollectorProfileScreen
import com.gps_g6.bestbiddertcg.feature.social.presentation.CommunitySampleData

private val detailSample = AuctionDetailUiState(
    auctionId = "preview", cardName = "Piplup", cardCategory = CardCategory.POKEMON,
    cardCollection = CardCollection.POKEMON_151, cardNumber = "393", isOwner = true,
    status = AuctionStatus.ACTIVE, startingPrice = 10.0, currentBid = 10.0,
    remainingTime = "2 h 35 min", cardCondition = CardCondition.GOOD,
    minimumIncrement = 1.0, publishedAt = "12/10/2026, 14h20", scheduledStart = "18/11/2026, 18h00",
    duration = "3 días", description = "Subasto la carta ya que la tengo repe :p", sellerName = "Petunia"
)

class AuctionBoostPreviewProvider : PreviewParameterProvider<AuctionDetailUiState> {
    override val values = sequenceOf(true, false).flatMap { owner ->
        AuctionStatus.entries.asSequence().flatMap { status ->
            sequenceOf(false, true).map { boosted -> detailSample.copy(isOwner = owner, status = status, boosted = boosted) }
        }
    } + sequenceOf(false, true).map { boosted ->
        detailSample.copy(boosted = boosted, currentBid = 45.0, bidCount = 1,
            bidHistory = listOf(BidHistoryItem("preview-bidder", "ColeccionistaTCG", 1, 45.0)))
    }
}

@Preview(name = "PBI 15 - Detalle: todos los estados", showBackground = true, widthDp = 360, heightDp = 800)
@Composable
private fun BoostDetailPreview(@PreviewParameter(AuctionBoostPreviewProvider::class) state: AuctionDetailUiState) {
    BestBidderTCGTheme {
        var detail by remember(state) { mutableStateOf(state) }
        var balance by remember(state) { mutableStateOf(15.0) }
        var showDialog by remember(state) { mutableStateOf(false) }
        AuctionDetailScreen(
            uiState = detail,
            onBackClick = {},
            onFavoriteClick = {},
            onEditClick = {},
            onBidClick = {},
            onHistoryClick = {},
            onNotificationModeChange = {},
            onBoostClick = { showDialog = true }
        )
        if (showDialog) BoostAuctionDialog(balance, onConfirm = {
            balance -= AUCTION_BOOST_COST
            detail = detail.copy(boosted = true)
            showDialog = false
        }, onDismiss = { showDialog = false })
    }
}

@Preview(name = "PBI 15 - Confirmación 15 euros", showBackground = true, widthDp = 320)
@Composable
private fun BoostConfirmPreview() {
    BestBidderTCGTheme { BoostAuctionDialogContent(15.0, {}, {}) }
}

@Preview(name = "PBI 15 - Saldo insuficiente", showBackground = true, widthDp = 320)
@Composable
private fun BoostInsufficientPreview() {
    BestBidderTCGTheme { BoostAuctionDialogContent(2.5, {}, {}) }
}

@Preview(name = "PBI 15 - Saldo exacto", showBackground = true, widthDp = 320)
@Composable
private fun BoostExactBalancePreview() {
    BestBidderTCGTheme { BoostAuctionDialogContent(3.0, {}, {}) }
}

private val listSample = listOf(
    AuctionUiModel("1", "Piplup", "45,00 €", AuctionStatus.ACTIVE, "2 h 35 min", boosted = true),
    AuctionUiModel("2", "Piplup", "10,00 €", AuctionStatus.UPCOMING, "Inicio en 2 días", boosted = true),
    AuctionUiModel("3", "Piplup", "10,00 €", AuctionStatus.ACTIVE, "2 h 35 min"),
    AuctionUiModel("4", "Piplup", "18,00 €", AuctionStatus.UPCOMING, "Inicio en 2 días")
)
private val bidSample = listOf(
    listSample[0].copy(id = "bid1", bidOutcome = BidOutcome.LEADING),
    listSample[2].copy(id = "bid2", bidOutcome = BidOutcome.OUTBID),
    listSample[0].copy(id = "bid3", auctionId = "finished-1", status = AuctionStatus.FINISHED, bidOutcome = BidOutcome.WON),
    listSample[2].copy(id = "bid4", auctionId = "finished-2", status = AuctionStatus.FINISHED, bidOutcome = BidOutcome.LOST)
)

@Preview(name = "PBI 15 - Explorar: tarjetas", showBackground = true, widthDp = 360)
@Composable
private fun BoostExploreCardsPreview() {
    BestBidderTCGTheme {
        Column(Modifier.background(Background).padding(AppSpacing.l), verticalArrangement = Arrangement.spacedBy(AppSpacing.m)) {
            listSample.chunked(2).forEach { pair ->
                Row(horizontalArrangement = Arrangement.spacedBy(AppSpacing.m)) {
                    pair.forEach { auction ->
                        AuctionItem(cardName = auction.cardName, cardImage = auction.imageUrl,
                            currentBid = if (auction.status == AuctionStatus.UPCOMING) 10.0 else 45.0,
                            remainingTime = auction.detail, boosted = auction.boosted,
                            modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Preview(name = "PBI 15 - Favoritos: tarjetas", showBackground = true, widthDp = 360)
@Composable
private fun BoostFavoritesCardsPreview() {
    BestBidderTCGTheme {
        Row(Modifier.background(Background).padding(AppSpacing.l), horizontalArrangement = Arrangement.spacedBy(AppSpacing.m)) {
            listOf(listSample[0], listSample[2]).forEach { auction ->
                AuctionItem(cardName = auction.cardName, cardImage = auction.imageUrl,
                    currentBid = 45.0, remainingTime = auction.detail, boosted = auction.boosted,
                    modifier = Modifier.weight(1f), onBellClick = {}, onHeartClick = {})
            }
        }
    }
}

@Preview(name = "PBI 15 - Social", showBackground = true, widthDp = 360, heightDp = 800)
@Composable
private fun BoostSocialPreview() {
    BestBidderTCGTheme { SocialScreen(24, 18, listSample) }
}

@Preview(name = "PBI 15 - Mis subastas", showBackground = true, widthDp = 360, heightDp = 800)
@Composable
private fun BoostOwnAuctionsPreview() {
    BestBidderTCGTheme { ProfileScreen(profile = ProfileSampleData.profile.copy(auctions = listSample, bids = bidSample), initialTab = ProfileTab.AUCTIONS) }
}

@Preview(name = "PBI 15 - Mis pujas", showBackground = true, widthDp = 360, heightDp = 800)
@Composable
private fun BoostOwnBidsPreview() {
    BestBidderTCGTheme { ProfileScreen(profile = ProfileSampleData.profile.copy(auctions = listSample, bids = bidSample), initialTab = ProfileTab.BIDS) }
}

@Preview(name = "PBI 15 - Perfil ajeno interactivo", showBackground = true, widthDp = 360, heightDp = 800)
@Composable
private fun BoostCollectorPreview() {
    BestBidderTCGTheme {
        val collector = CommunitySampleData.collectors.first()
        CollectorProfileScreen(collector, false, {}, {}, CommunitySampleData.profileFor(collector).copy(auctions = listSample), bidSample)
    }
}

@Preview(name = "PBI 15 - Subastas y pujas ajenas: tarjetas", showBackground = true, widthDp = 360)
@Composable
private fun BoostPublicCardsPreview() {
    BestBidderTCGTheme {
        Column(Modifier.background(Background).padding(AppSpacing.l), verticalArrangement = Arrangement.spacedBy(AppSpacing.s)) {
            (listSample.take(2) + bidSample.take(2)).forEach { AuctionCard(it, isOwnProfile = false) }
        }
    }
}

@Preview(name = "PBI 15 - Historial", showBackground = true, widthDp = 360, heightDp = 800)
@Composable
private fun BoostHistoryPreview() {
    BestBidderTCGTheme { BidHistoryScreen(detailSample.copy(boosted = true), {}, {}, {}, {}) }
}

@Preview(name = "PBI 15 - Realizar puja", showBackground = true, widthDp = 360, heightDp = 800)
@Composable
private fun BoostBiddingPreview() {
    BestBidderTCGTheme {
        PlaceBidScreen(PlaceBidUiState(cardName = "Piplup", cardCategory = "Pokémon", currentBid = 45.0,
            hasBids = true, minimumIncrement = 1.0, remainingTime = "2 h 35 min", boosted = true), {}, {}, {})
    }
}