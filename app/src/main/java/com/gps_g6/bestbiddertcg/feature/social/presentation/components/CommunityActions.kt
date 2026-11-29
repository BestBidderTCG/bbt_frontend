package com.gps_g6.bestbiddertcg.feature.social.presentation.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.gps_g6.bestbiddertcg.R
import com.gps_g6.bestbiddertcg.core.ui.theme.AppCornerRadius
import com.gps_g6.bestbiddertcg.core.ui.theme.AppSpacing
import com.gps_g6.bestbiddertcg.core.ui.theme.Border
import com.gps_g6.bestbiddertcg.core.ui.theme.TextPrimary
import com.gps_g6.bestbiddertcg.core.ui.theme.Surface as AppSurface

@Composable
fun CommunityActions(
    followingCount: Int,
    followersCount: Int,
    onFollowingClick: () -> Unit,
    onFollowersClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.m)
    ) {
        CommunityAction(
            // Icono provisional: falta exportar UserCheck de Figma.
            iconRes = R.drawable.ic_profile_active,
            label = stringResource(R.string.social_following_count, followingCount),
            onClick = onFollowingClick,
            modifier = Modifier.weight(1f)
        )
        CommunityAction(
            iconRes = R.drawable.ic_social_active,
            label = stringResource(R.string.social_followers_count, followersCount),
            onClick = onFollowersClick,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun CommunityAction(
    @DrawableRes iconRes: Int,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier.height(48.dp),
        shape = RoundedCornerShape(AppCornerRadius.medium),
        color = AppSurface,
        border = BorderStroke(1.dp, Border)
    ) {
        Row(
            modifier = Modifier.padding(AppSpacing.s),
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.s, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = painterResource(iconRes),
                contentDescription = null,
                modifier = Modifier.size(18.dp),
                tint = Color.Unspecified
            )
            Text(text = label, color = TextPrimary, style = MaterialTheme.typography.labelMedium)
        }
    }
}
