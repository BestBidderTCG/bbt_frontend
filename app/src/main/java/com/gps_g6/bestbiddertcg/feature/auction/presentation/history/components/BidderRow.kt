package com.gps_g6.bestbiddertcg.feature.auction.presentation.history.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.gps_g6.bestbiddertcg.R
import com.gps_g6.bestbiddertcg.core.ui.theme.*
import com.gps_g6.bestbiddertcg.feature.auction.domain.model.BidHistoryItem
import com.gps_g6.bestbiddertcg.feature.profile.presentation.components.ProfileAvatarImage
import java.util.Locale

@Composable
fun BidderRow(
    bidder: BidHistoryItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isCurrentUser: Boolean = false,
    indicator: String? = null,
    showAmount: Boolean = true
) {
    Row(
        modifier = modifier.fillMaxWidth().clickable(onClick = onClick).padding(AppSpacing.m),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.m)
    ) {
        ProfileAvatarImage(
            avatarNum = bidder.bidderAvatar,
            modifier = Modifier.size(44.dp)
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.xs)
        ) {
            Text(
                text = if (isCurrentUser) stringResource(R.string.auction_history_you) else bidder.bidderName,
                color = TextPrimary,
                style = AppTypography.bodyMedium,
                fontWeight = FontWeight.SemiBold
            )
            if (indicator != null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs)
                ) {
                    Icon(painterResource(R.drawable.ic_check), null, Modifier.size(14.dp), tint = Success)
                    Text(indicator, color = Success, style = AppTypography.bodySmall)
                }
            }
            if (showAmount) {
                Text(
                    String.format(Locale.forLanguageTag("es-ES"), "%.2f €", bidder.amount),
                    color = Primary,
                    style = AppTypography.labelMedium
                )
            }
        }
        if (showAmount) {
            VerticalDivider(modifier = Modifier.height(48.dp), color = Border)
        }
        Icon(
            painter = painterResource(R.drawable.ic_chevron_right_text_secondary),
            contentDescription = stringResource(R.string.auction_history_view_profile),
            modifier = Modifier.size(20.dp),
            tint = TextSecondary
        )
    }
}
