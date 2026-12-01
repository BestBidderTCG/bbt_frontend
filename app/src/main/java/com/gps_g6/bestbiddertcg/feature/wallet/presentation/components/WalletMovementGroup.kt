package com.gps_g6.bestbiddertcg.feature.wallet.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.gps_g6.bestbiddertcg.core.ui.theme.*
import com.gps_g6.bestbiddertcg.feature.wallet.presentation.model.WalletMovementUiModel

@Composable
fun WalletMovementGroup(
    date: String,
    movements: List<WalletMovementUiModel>,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(AppSpacing.s)
    ) {
        Text(
            text = date,
            style = AppTypography.bodySmall,
            color = TextSecondary
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(AppCornerRadius.medium),
            colors = CardDefaults.cardColors(containerColor = Surface),
            border = BorderStroke(1.dp, Border)
        ) {
            Column(
                modifier = Modifier.padding(horizontal = AppSpacing.m)
            ) {
                movements.forEachIndexed { index, movement ->
                    WalletMovementItem(movement = movement)

                    if (index < movements.lastIndex) {
                        HorizontalDivider(
                            color = Border,
                            modifier = Modifier.padding(vertical = AppSpacing.xs)
                        )
                    }
                }
            }
        }
    }
}
