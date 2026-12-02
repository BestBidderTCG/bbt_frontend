package com.gps_g6.bestbiddertcg.feature.auction.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.gps_g6.bestbiddertcg.R
import com.gps_g6.bestbiddertcg.core.ui.theme.AppCornerRadius
import com.gps_g6.bestbiddertcg.core.ui.theme.AppSpacing
import com.gps_g6.bestbiddertcg.core.ui.theme.Primary
import com.gps_g6.bestbiddertcg.core.ui.theme.PrimaryLight
import com.gps_g6.bestbiddertcg.feature.auction.domain.model.AuctionStatus
import com.gps_g6.bestbiddertcg.feature.auction.presentation.detail.AuctionDetailUiState

@Composable
fun AuctionBoostSection(uiState: AuctionDetailUiState, onBoostClick: (() -> Unit)?) {
    if (!uiState.isOwner || uiState.status == AuctionStatus.FINISHED) return
    val shape = RoundedCornerShape(AppCornerRadius.medium)
    if (uiState.boosted) {
        Surface(modifier = Modifier.fillMaxWidth(), shape = shape, color = PrimaryLight) {
            Box(Modifier.heightIn(min = 48.dp).padding(AppSpacing.s), contentAlignment = Alignment.Center) {
                AuctionBoostIndicator(labelRes = R.string.auction_boost_done)
            }
        }
    } else if (uiState.canBoost && onBoostClick != null) {
        OutlinedButton(
            onClick = onBoostClick,
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
            shape = shape,
            border = BorderStroke(1.dp, Primary)
        ) {
            AuctionBoostIndicator(labelRes = R.string.auction_boost_title)
        }
    }
}