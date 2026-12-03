package com.gps_g6.bestbiddertcg.feature.auction.presentation.create.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.gps_g6.bestbiddertcg.core.ui.theme.AppCornerRadius
import com.gps_g6.bestbiddertcg.core.ui.theme.AppSpacing
import com.gps_g6.bestbiddertcg.core.ui.theme.Background
import com.gps_g6.bestbiddertcg.core.ui.theme.Primary
import com.gps_g6.bestbiddertcg.core.ui.theme.Surface as AppSurface
import com.gps_g6.bestbiddertcg.core.ui.theme.TextPrimary
import com.gps_g6.bestbiddertcg.core.ui.theme.TextSecondary

@Composable
fun CreateAuctionConfirmationDialog(
    cardName: String,
    price: String,
    startDate: String,
    durationInDays: Int,
    isCreating: Boolean,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    errorMessage: String? = null
) {
    Dialog(
        onDismissRequest = {
            if (!isCreating) onDismiss()
        },
        properties = DialogProperties(
            dismissOnBackPress = !isCreating,
            dismissOnClickOutside = !isCreating,
            usePlatformDefaultWidth = true
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    color = AppSurface,
                    shape = RoundedCornerShape(AppCornerRadius.large)
                )
                .padding(AppSpacing.xl),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Icono de advertencia
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(
                        color = Color(0xFFFFF1D6),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "⚠",
                    color = Primary,
                    style = MaterialTheme.typography.headlineMedium
                )
            }

            Spacer(modifier = Modifier.height(AppSpacing.m))

            // Título
            Text(
                text = "¿Crear esta subasta?",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(AppSpacing.s))

            // Descripción
            Text(
                text = "Una vez creada, la subasta no podrá " +
                        "cancelarse. Podrás modificar sus datos " +
                        "mientras no haya comenzado.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(AppSpacing.xl))

            // Resumen de la subasta
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        color = Background,
                        shape = RoundedCornerShape(AppCornerRadius.medium)
                    )
                    .padding(AppSpacing.m),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.l)
            ) {
                AuctionSummaryRow(
                    label = "Carta",
                    value = cardName
                )

                AuctionSummaryRow(
                    label = "Precio inicial",
                    value = price
                )

                AuctionSummaryRow(
                    label = "Inicio",
                    value = startDate
                )

                AuctionSummaryRow(
                    label = "Duración",
                    value = "$durationInDays días"
                )
            }

            if (errorMessage != null) {
                Spacer(modifier = Modifier.height(AppSpacing.m))

                Text(
                    text = errorMessage,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(AppSpacing.xl))

            // Confirmar creación
            Button(
                onClick = onConfirm,
                enabled = !isCreating,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(AppCornerRadius.medium),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Primary,
                    contentColor = AppSurface
                )
            ) {
                if (isCreating) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        strokeWidth = 2.dp,
                        color = AppSurface
                    )
                } else {
                    Text(
                        text = "Confirmar creación",
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(modifier = Modifier.height(AppSpacing.s))

            // Volver al formulario
            OutlinedButton(
                onClick = onDismiss,
                enabled = !isCreating,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(AppCornerRadius.medium),
                border = BorderStroke(
                    width = 1.dp,
                    color = Primary
                ),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = Primary
                )
            ) {
                Text(
                    text = "Volver y revisar",
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun AuctionSummaryRow(
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary
        )

        Spacer(modifier = Modifier.width(AppSpacing.m))

        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = TextPrimary,
            textAlign = TextAlign.End
        )
    }
}