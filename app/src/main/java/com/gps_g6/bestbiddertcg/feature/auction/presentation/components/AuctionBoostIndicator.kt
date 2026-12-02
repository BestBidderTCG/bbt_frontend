package com.gps_g6.bestbiddertcg.feature.auction.presentation.components

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.gps_g6.bestbiddertcg.R
import com.gps_g6.bestbiddertcg.core.ui.theme.AppSpacing
import com.gps_g6.bestbiddertcg.core.ui.theme.AppTypography
import com.gps_g6.bestbiddertcg.core.ui.theme.Primary

/** Indicador compartido por todas las representaciones de una subasta. */
@Composable
fun AuctionBoostIndicator(
    modifier: Modifier = Modifier,
    @StringRes labelRes: Int? = R.string.auction_boost_label
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs)
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_rocket),
            contentDescription = if (labelRes == null) stringResource(R.string.auction_boost_label) else null,
            modifier = Modifier.size(16.dp),
            tint = Primary
        )
        if (labelRes != null) {
            Text(stringResource(labelRes), style = AppTypography.bodyMedium,
                color = Primary, fontWeight = FontWeight.Medium)
        }
    }
}