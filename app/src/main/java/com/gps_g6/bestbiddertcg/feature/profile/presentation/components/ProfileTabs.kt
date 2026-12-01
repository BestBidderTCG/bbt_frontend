
package com.gps_g6.bestbiddertcg.feature.profile.presentation.components

import com.gps_g6.bestbiddertcg.core.ui.components.AppTabItem
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.gps_g6.bestbiddertcg.R
import com.gps_g6.bestbiddertcg.core.ui.theme.*
import com.gps_g6.bestbiddertcg.feature.profile.presentation.ProfileTab

@Composable
fun ProfileTabs(
    selectedTab: ProfileTab,
    onTabSelected: (ProfileTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs)
    ) {
        AppTabItem(
            title = stringResource(R.string.collection_string),
            iconRes = if (selectedTab == ProfileTab.COLLECTION) {
                R.drawable.ic_collection_active
            } else {
                R.drawable.ic_collection_inactive
            },
            selected = selectedTab == ProfileTab.COLLECTION,
            onClick = { onTabSelected(ProfileTab.COLLECTION) },
            modifier = Modifier.weight(1f),
            height = 48.dp
        )

        AppTabItem(
            title = stringResource(R.string.profile_tab_auctions),
            iconRes = if (selectedTab == ProfileTab.AUCTIONS) {
                R.drawable.ic_auction_active
            } else {
                R.drawable.ic_auction_inactive
            },
            selected = selectedTab == ProfileTab.AUCTIONS,
            onClick = { onTabSelected(ProfileTab.AUCTIONS) },
            modifier = Modifier.weight(1f),
            height = 48.dp
        )

        AppTabItem(
            title = stringResource(R.string.profile_bids),
            iconRes = R.drawable.ic_bid,
            selected = selectedTab == ProfileTab.BIDS,
            onClick = { onTabSelected(ProfileTab.BIDS) },
            modifier = Modifier.weight(1f),
            height = 48.dp
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ProfileTabsPreview() {
    BestBidderTCGTheme {
        ProfileTabs(
            selectedTab = ProfileTab.AUCTIONS,
            onTabSelected = {},
            modifier = Modifier.padding(horizontal = AppSpacing.l)
        )
    }
}
