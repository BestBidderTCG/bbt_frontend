package com.gps_g6.bestbiddertcg.feature.social.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gps_g6.bestbiddertcg.R
import com.gps_g6.bestbiddertcg.core.ui.components.EmptyState
import com.gps_g6.bestbiddertcg.core.ui.theme.*

@Composable
fun SocialEmptyState(hasFollowing: Boolean, onExploreClick: () -> Unit, modifier: Modifier = Modifier) {
    EmptyState(
        title = stringResource(if (hasFollowing) R.string.social_empty_auctions_title
        else R.string.social_empty_following_title),
        description = stringResource(if (hasFollowing) R.string.social_empty_auctions_description
        else R.string.social_empty_following_description),
        actionLabel = stringResource(R.string.social_explore_auctions),
        onAction = onExploreClick,
        modifier = modifier.padding(top = AppSpacing.xl),
        horizontalPadding = 0.dp,
        descriptionStyle = MaterialTheme.typography.bodyMedium.copy(lineHeight = 17.sp),
        textAlign = TextAlign.Center,
        buttonModifier = Modifier.height(48.dp).width(170.dp),
        buttonContentPadding = PaddingValues(horizontal = AppSpacing.s),
        icon = {
            Box(
                modifier = Modifier.size(75.dp).background(PrimaryLight, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(if (hasFollowing) R.drawable.ic_auction_active
                    else R.drawable.ic_social_active),
                    contentDescription = null,
                    modifier = Modifier.size(40.dp),
                    tint = Color.Unspecified
                )
            }
        }
    )
}
