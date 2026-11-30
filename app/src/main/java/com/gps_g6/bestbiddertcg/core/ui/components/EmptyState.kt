package com.gps_g6.bestbiddertcg.core.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import com.gps_g6.bestbiddertcg.core.ui.theme.*

/** Estructura común para las pantallas sin resultados. */
@Composable
fun EmptyState(
    title: String,
    description: String,
    actionLabel: String,
    onAction: () -> Unit,
    icon: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    descriptionStyle: TextStyle = MaterialTheme.typography.bodySmall,
    textAlign: TextAlign = TextAlign.Unspecified,
    horizontalPadding: Dp = AppSpacing.l,
    buttonModifier: Modifier = Modifier,
    showAction: Boolean = true,
    buttonContentPadding: PaddingValues = ButtonDefaults.ContentPadding
) {
    Column(
        modifier = modifier.fillMaxWidth().padding(horizontal = horizontalPadding),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        icon()
        Spacer(Modifier.height(AppSpacing.l))
        Text(title, style = MaterialTheme.typography.headlineMedium,
            color = TextPrimary, textAlign = textAlign)
        Spacer(Modifier.height(AppSpacing.s))
        Text(description, style = descriptionStyle, color = TextSecondary, textAlign = textAlign)
        if (showAction) {
            Spacer(Modifier.height(AppSpacing.l))
            Button(
                onClick = onAction,
                modifier = buttonModifier,
                contentPadding = buttonContentPadding,
                shape = RoundedCornerShape(AppCornerRadius.medium),
                colors = ButtonDefaults.buttonColors(containerColor = Primary)
            ) {
                Text(actionLabel, style = MaterialTheme.typography.labelMedium, color = Surface)
            }
        }
    }
}
