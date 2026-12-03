package com.gps_g6.bestbiddertcg.feature.social.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.gps_g6.bestbiddertcg.R
import com.gps_g6.bestbiddertcg.core.ui.components.AppTopBar
import com.gps_g6.bestbiddertcg.core.ui.components.AppTabItem
import com.gps_g6.bestbiddertcg.core.ui.theme.*
import com.gps_g6.bestbiddertcg.feature.profile.presentation.ProfileUiState
import com.gps_g6.bestbiddertcg.feature.profile.presentation.CollectionCardUiModel
import com.gps_g6.bestbiddertcg.feature.profile.presentation.components.ProfileHeader
import com.gps_g6.bestbiddertcg.feature.profile.presentation.components.ProfileCollection
import com.gps_g6.bestbiddertcg.feature.profile.presentation.components.ProfileAuctions
import com.gps_g6.bestbiddertcg.feature.auction.presentation.AuctionUiModel
import com.gps_g6.bestbiddertcg.feature.social.presentation.components.SocialLoadState

private enum class CollectorTab { COLLECTION, AUCTIONS, BIDS }

/** Perfil público datos del ViewModel. */
@Composable
fun CollectorProfileScreen(
    collector: CollectorUiModel,
    following: Boolean,
    onBackClick: () -> Unit,
    onFollowClick: () -> Unit,
    profile: ProfileUiState,
    bids: List<AuctionUiModel>,
    modifier: Modifier = Modifier,
    followEnabled: Boolean = true,
    onCardClick: (CollectionCardUiModel) -> Unit = {},
    onAuctionClick: (AuctionUiModel) -> Unit = {},
    auctionsUnavailable: Boolean = false,
    onRetryAuctions: () -> Unit = {}
) {
    var tab by rememberSaveable(collector.id) { mutableStateOf(CollectorTab.COLLECTION) }
    val shownProfile = profile.copy(username = collector.username, avatarNum = collector.avatarNum, email = "")
    Column(modifier.fillMaxSize().background(Background)) {
        AppTopBar(
            title = collector.username,
            applyTopInset = false,
            navigationIcon = R.drawable.ic_arrow_back,
            navigationDescription = stringResource(R.string.common_back),
            onNavigationClick = onBackClick
        )

        ProfileHeader(profile = shownProfile, onEditClick = {}, showEmail = false,
            modifier = Modifier.padding(AppSpacing.l), auctionsCountAvailable = !auctionsUnavailable, actionContent = {
                val shape = RoundedCornerShape(AppCornerRadius.medium)
                if (following) {
                    OutlinedButton(onClick = onFollowClick, enabled = followEnabled, modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = shape, border = BorderStroke(1.dp, Primary)) { Text(stringResource(R.string.social_unfollow), color = Primary) }
                } else {
                    Button(onClick = onFollowClick, enabled = followEnabled, modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = shape, colors = ButtonDefaults.buttonColors(containerColor = Primary)) { Text(stringResource(R.string.social_follow)) }
                }
            })
        Row(Modifier.fillMaxWidth().padding(horizontal = AppSpacing.l), horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
            CollectorTab.entries.forEach { item ->
                val label = when (item) {
                    CollectorTab.COLLECTION -> R.string.collection_string
                    CollectorTab.AUCTIONS -> R.string.social_auctions
                    CollectorTab.BIDS -> R.string.profile_bids
                }
                val icon = when (item) {
                    CollectorTab.COLLECTION -> R.drawable.ic_collection_active
                    CollectorTab.AUCTIONS -> R.drawable.ic_auction_active
                    CollectorTab.BIDS -> R.drawable.ic_bid
                }
                AppTabItem(title = stringResource(label), iconRes = icon, selected = tab == item,
                    onClick = { tab = item }, modifier = Modifier.weight(1f), height = 48.dp)
            }
        }
        Box(Modifier.fillMaxWidth().weight(1f)) {
            when (tab) {
                CollectorTab.COLLECTION -> ProfileCollection(
                    cards = shownProfile.collection,
                    onCardClick = onCardClick,
                    emptyMessageRes = R.string.social_public_empty_collection
                )
                CollectorTab.AUCTIONS -> when {
                    auctionsUnavailable -> SocialLoadState(false, stringResource(R.string.social_public_auctions_unavailable), onRetryAuctions)
                    shownProfile.auctions.isNotEmpty() -> ProfileAuctions(shownProfile.auctions, onAuctionClick = onAuctionClick)
                    else -> PublicEmpty(R.string.social_public_empty_auctions)
                }
                CollectorTab.BIDS -> if (bids.isNotEmpty()) ProfileAuctions(bids, onAuctionClick = onAuctionClick) else PublicEmpty(R.string.social_public_empty_bids)
            }
        }
    }
}

@Composable private fun PublicEmpty(label: Int) {
    Box(Modifier.fillMaxSize().padding(AppSpacing.l), contentAlignment = Alignment.Center) {
        Text(stringResource(label), color = TextSecondary, style = MaterialTheme.typography.bodyMedium)
    }
}

@Preview(name = "Perfil público - con descripción", widthDp = 360, heightDp = 800)
@Composable
private fun CollectorProfilePreview() {
    BestBidderTCGTheme {
        val collector = CommunitySampleData.collectors.first()
        val profile = CommunitySampleData.profileFor(collector)
        CollectorProfileScreen(collector, false, {}, {}, profile, profile.auctions)
    }
}

@Preview(name = "Perfil público - sin descripción", widthDp = 360, heightDp = 800)
@Composable
private fun CollectorProfileWithoutDescriptionPreview() {
    val collector = CommunitySampleData.collectors.first()
    BestBidderTCGTheme {
        CollectorProfileScreen(
            collector = collector,
            following = true,
            onBackClick = {},
            onFollowClick = {},
            profile = CommunitySampleData.profileFor(collector).copy(description = null),
            bids = CommunitySampleData.profileFor(collector).auctions
        )
    }
}