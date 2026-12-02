package com.gps_g6.bestbiddertcg.feature.wallet.presentation.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.gps_g6.bestbiddertcg.R
import com.gps_g6.bestbiddertcg.core.ui.theme.*

@Composable
fun WalletEmptyMovements(
    modifier: Modifier = Modifier
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_no_movements),
            contentDescription = null,
            modifier = Modifier.size(56.dp),
            tint = androidx.compose.ui.graphics.Color.Unspecified
        )

        Text(
            text = stringResource(R.string.wallet_no_movements),
            style = AppTypography.labelMedium,
            color = TextPrimary,
            textAlign = TextAlign.Center
        )

        Text(
            text = stringResource(R.string.wallet_no_movements_description),
            style = AppTypography.bodySmall,
            color = TextSecondary,
            textAlign = TextAlign.Center
        )
    }
}