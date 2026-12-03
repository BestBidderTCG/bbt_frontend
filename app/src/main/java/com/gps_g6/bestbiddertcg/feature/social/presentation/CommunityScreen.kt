package com.gps_g6.bestbiddertcg.feature.social.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.gps_g6.bestbiddertcg.R
import com.gps_g6.bestbiddertcg.core.ui.components.AppTabItem
import com.gps_g6.bestbiddertcg.core.ui.components.AppTopBar
import com.gps_g6.bestbiddertcg.core.ui.components.EmptyState
import com.gps_g6.bestbiddertcg.feature.social.presentation.components.SocialLoadState
import com.gps_g6.bestbiddertcg.core.ui.theme.*
import com.gps_g6.bestbiddertcg.core.ui.theme.Surface as AppSurface
import com.gps_g6.bestbiddertcg.feature.profile.presentation.components.ProfileAvatarImage

@Composable
fun CommunityScreen(
    selectedTab: CommunityTab,
    onTabSelected: (CommunityTab) -> Unit,
    followingIds: Set<String>,
    followerIds: Set<String>,
    onBackClick: () -> Unit,
    onCollectorClick: (CollectorUiModel) -> Unit,
    onFollowClick: (CollectorUiModel) -> Unit,
    collectors: List<CollectorUiModel>,
    modifier: Modifier = Modifier,
    followingCount: Int = followingIds.size,
    followersCount: Int = followerIds.size,
    loading: Boolean = false,
    error: String? = null,
    followEnabled: Boolean = true,
    onRetry: () -> Unit = {}
) {
    val visibleIds = if (selectedTab == CommunityTab.FOLLOWING) followingIds else followerIds
    val collectorsById = collectors.associateBy { it.id }
    val visibleCollectors = visibleIds.mapNotNull { collectorsById[it] }
    Column(modifier.fillMaxSize().background(Background)) {
        AppTopBar(title = stringResource(R.string.social_community),
            applyTopInset = false,
            navigationIcon = R.drawable.ic_arrow_back,
            navigationDescription = stringResource(R.string.common_back),
            onNavigationClick = onBackClick)
        Row(Modifier.fillMaxWidth().background(AppSurface)) {
            AppTabItem(title = stringResource(R.string.social_following_tab, followingCount),
                selected = selectedTab == CommunityTab.FOLLOWING,
                onClick = { onTabSelected(CommunityTab.FOLLOWING) },
                modifier = Modifier.weight(1f), height = 48.dp, inactiveIndicator = TextSecondary)
            AppTabItem(title = stringResource(R.string.social_followers_tab, followersCount),
                selected = selectedTab == CommunityTab.FOLLOWERS,
                onClick = { onTabSelected(CommunityTab.FOLLOWERS) },
                modifier = Modifier.weight(1f), height = 48.dp, inactiveIndicator = TextSecondary)
        }
        if (loading || error != null) {
            SocialLoadState(loading, error, onRetry)
        } else if (visibleCollectors.isEmpty()) {
            val following = selectedTab == CommunityTab.FOLLOWING
            EmptyState(title = stringResource(if (following) R.string.social_empty_following_title else R.string.social_no_followers),
                description = stringResource(if (following) R.string.social_community_empty_following else R.string.social_community_empty_followers),
                actionLabel = "", onAction = {}, showAction = false,
                modifier = Modifier.padding(top = 64.dp), textAlign = TextAlign.Center,
                descriptionStyle = MaterialTheme.typography.bodyMedium,
                icon = { Box(Modifier.size(75.dp).background(PrimaryLight, CircleShape), contentAlignment = Alignment.Center) {
                    Icon(painterResource(R.drawable.ic_social_active), null, Modifier.size(40.dp), tint = Color.Unspecified)
                } })
        } else {
            LazyColumn(contentPadding = PaddingValues(AppSpacing.l),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.s)) {
                items(visibleCollectors, key = { it.id }) { collector ->
                    CollectorRow(
                        collector = collector,
                        showUnfollowAction = selectedTab == CommunityTab.FOLLOWING,
                        followEnabled = followEnabled,
                        onClick = { onCollectorClick(collector) },
                        onUnfollowClick = { onFollowClick(collector) }
                    )
                }
            }
        }
    }
}

@Composable
private fun CollectorRow(
    collector: CollectorUiModel,
    showUnfollowAction: Boolean,
    followEnabled: Boolean,
    onClick: () -> Unit,
    onUnfollowClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(AppCornerRadius.medium),
        colors = CardDefaults.cardColors(containerColor = AppSurface),
        border = BorderStroke(1.dp, Border)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(AppSpacing.s),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f).clickable(onClick = onClick)
                    .padding(start = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.l)
            ) {
                ProfileAvatarImage(collector.avatarNum, Modifier.size(44.dp))
                Text(
                    text = collector.username,
                    style = MaterialTheme.typography.labelMedium,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
            }

            if (showUnfollowAction) {
                IconButton(onClick = onUnfollowClick, enabled = followEnabled, modifier = Modifier.size(48.dp)) {
                    Icon(
                        painter = painterResource(R.drawable.ic_user_x),
                        contentDescription = stringResource(R.string.social_unfollow_user, collector.username),
                        tint = com.gps_g6.bestbiddertcg.core.ui.theme.Error,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Box(Modifier.width(1.dp).height(28.dp).background(Border))
            }

            IconButton(onClick = onClick, modifier = Modifier.size(48.dp)) {
                Icon(
                    painter = painterResource(R.drawable.ic_chevron_right_text_secondary),
                    contentDescription = stringResource(R.string.social_view_profile, collector.username),
                    tint = TextSecondary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun CommunityPreview(tab: CommunityTab, empty: Boolean = false) {
    var selected by rememberSaveable { mutableStateOf(tab) }
    BestBidderTCGTheme { CommunityScreen(selected, { selected = it },
        if (empty && tab == CommunityTab.FOLLOWING) emptySet() else CommunitySampleData.followingIds,
        if (empty && tab == CommunityTab.FOLLOWERS) emptySet() else CommunitySampleData.followerIds,
        {}, {}, {}, CommunitySampleData.collectors) }
}

@Preview(name = "Seguidos", widthDp = 360, heightDp = 800)
@Composable private fun FollowingPreview() = CommunityPreview(CommunityTab.FOLLOWING)
@Preview(name = "Seguidores", widthDp = 360, heightDp = 800)
@Composable private fun FollowersPreview() = CommunityPreview(CommunityTab.FOLLOWERS)
@Preview(name = "Sin seguidos", widthDp = 360, heightDp = 800)
@Composable private fun EmptyFollowingPreview() = CommunityPreview(CommunityTab.FOLLOWING, true)
@Preview(name = "Sin seguidores", widthDp = 360, heightDp = 800)
@Composable private fun EmptyFollowersPreview() = CommunityPreview(CommunityTab.FOLLOWERS, true)
