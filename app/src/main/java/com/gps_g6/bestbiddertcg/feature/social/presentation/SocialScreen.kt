package com.gps_g6.bestbiddertcg.feature.social.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.gps_g6.bestbiddertcg.R
import com.gps_g6.bestbiddertcg.core.ui.theme.*
import com.gps_g6.bestbiddertcg.feature.social.presentation.components.CommunityActions
import com.gps_g6.bestbiddertcg.feature.auction.presentation.components.AuctionItem
import com.gps_g6.bestbiddertcg.feature.auction.presentation.AuctionUiModel
import com.gps_g6.bestbiddertcg.feature.social.presentation.components.SocialEmptyState

@Composable
fun SocialScreen(
    followingCount: Int,
    followersCount: Int,
    auctions: List<AuctionUiModel>,
    onFollowingClick: () -> Unit = {},
    onFollowersClick: () -> Unit = {},
    onExploreClick: () -> Unit = {},
    onAuctionClick: (AuctionUiModel) -> Unit = {}
) {
    Column(
        modifier = Modifier.fillMaxSize().background(Background).padding(AppSpacing.l),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.l)
    ) {
        CommunityActions(
            followingCount = followingCount,
            followersCount = followersCount,
            onFollowingClick = onFollowingClick,
            onFollowersClick = onFollowersClick
        )
        Text(
            text = stringResource(R.string.social_auctions),
            style = MaterialTheme.typography.headlineMedium,
            color = TextPrimary,
            modifier = Modifier.padding(horizontal = 10.dp)
        )
        if (followingCount == 0 || auctions.isEmpty()) {
            SocialEmptyState(
                hasFollowing = followingCount > 0,
                onExploreClick = onExploreClick,
                modifier = Modifier.weight(1f).verticalScroll(rememberScrollState())
            )
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier.fillMaxWidth().weight(1f),
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.m),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.m)
            ) {
                items(items = auctions, key = { it.id }) { auction ->
                    AuctionItem(auction = auction, onClick = { onAuctionClick(auction) })
                }
            }
        }
    }
}

@Preview(name = "Con subastas", showBackground = true, widthDp = 360, heightDp = 664)
@Composable
private fun SocialScreenPreview() {
    BestBidderTCGTheme { SocialScreen(24, 18, SocialSampleData.auctions) }
}

@Preview(name = "Sin seguidos", showBackground = true, widthDp = 360, heightDp = 664)
@Composable
private fun SocialEmptyFollowingPreview() {
    BestBidderTCGTheme { SocialScreen(followingCount = 0, followersCount = 18, auctions = emptyList()) }
}

@Preview(name = "Sin subastas", showBackground = true, widthDp = 360, heightDp = 664)
@Composable
private fun SocialEmptyAuctionsPreview() {
    BestBidderTCGTheme { SocialScreen(followingCount = 24, followersCount = 18, auctions = emptyList()) }
}
