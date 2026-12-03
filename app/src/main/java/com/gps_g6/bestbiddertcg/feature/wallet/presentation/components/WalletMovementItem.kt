package com.gps_g6.bestbiddertcg.feature.wallet.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.gps_g6.bestbiddertcg.core.ui.theme.*
import com.gps_g6.bestbiddertcg.feature.wallet.presentation.model.WalletMovementUiModel

@Composable
fun WalletMovementItem(
    movement: WalletMovementUiModel,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = AppSpacing.m),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .background(PrimaryLight, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(movement.icon),
                contentDescription = null,
                tint = movement.iconTint,
                modifier = Modifier.size(18.dp)
            )
        }

        Spacer(modifier = Modifier.width(AppSpacing.m))

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.xs)
        ) {
            Text(
                text = movement.title,
                style = AppTypography.labelMedium,
                color = TextPrimary
            )

            if (movement.description.isNotBlank()) {
                Text(
                    text = movement.description,
                    style = AppTypography.bodySmall,
                    color = TextSecondary
                )
            }
        }

        Text(
            text = movement.amount,
            style = AppTypography.labelMedium,
            color = when {
                movement.isPositive -> Success
                movement.isMuted -> TextSecondary
                else -> TextPrimary
            }
        )
    }
}
