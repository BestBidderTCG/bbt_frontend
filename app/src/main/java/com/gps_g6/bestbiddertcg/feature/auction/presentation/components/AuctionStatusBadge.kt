package com.gps_g6.bestbiddertcg.feature.auction.presentation.components

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.gps_g6.bestbiddertcg.R
import com.gps_g6.bestbiddertcg.core.ui.theme.*
import com.gps_g6.bestbiddertcg.feature.auction.domain.model.AuctionStatus

/** Indicador compartido por la tarjeta horizontal y la cuadrícula. */
@Composable
fun AuctionStatusBadge(status: AuctionStatus, pill: Boolean = false) {
    val label = when (status) {
        AuctionStatus.ACTIVE -> stringResource(R.string.auction_status_active)
        AuctionStatus.UPCOMING -> stringResource(R.string.auction_status_upcoming)
        AuctionStatus.FINISHED -> stringResource(R.string.auction_status_finished)
    }
    val color = when (status) {
        AuctionStatus.ACTIVE -> Success
        AuctionStatus.UPCOMING -> Primary
        AuctionStatus.FINISHED -> if (pill) Color(0xFF374151) else TextSecondary
    }
    val background = if (pill) when (status) {
        AuctionStatus.ACTIVE -> Color(0xFFDCFCE7)
        AuctionStatus.UPCOMING -> PrimaryLight
        AuctionStatus.FINISHED -> Color(0xFFF3F4F6)
    } else color.copy(alpha = 0.10f)
    Surface(
        shape = if (pill) CircleShape else RoundedCornerShape(AppCornerRadius.small),
        color = background
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(
                horizontal = if (pill) AppSpacing.m else AppSpacing.s,
                vertical = if (pill) 5.dp else AppSpacing.xs
            ),
            style = MaterialTheme.typography.bodySmall,
            color = color
        )
    }
}
