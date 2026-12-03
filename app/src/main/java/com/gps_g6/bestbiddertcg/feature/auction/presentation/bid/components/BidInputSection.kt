
package com.gps_g6.bestbiddertcg.feature.auction.presentation.bid.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.gps_g6.bestbiddertcg.R
import com.gps_g6.bestbiddertcg.core.ui.format.formatEuro
import com.gps_g6.bestbiddertcg.core.ui.theme.AppCornerRadius
import com.gps_g6.bestbiddertcg.core.ui.theme.AppSpacing
import com.gps_g6.bestbiddertcg.core.ui.theme.AppTypography
import com.gps_g6.bestbiddertcg.core.ui.theme.BestBidderTCGTheme
import com.gps_g6.bestbiddertcg.core.ui.theme.Border
import com.gps_g6.bestbiddertcg.core.ui.theme.Primary
import com.gps_g6.bestbiddertcg.core.ui.theme.Surface as AppSurface
import com.gps_g6.bestbiddertcg.core.ui.theme.TextPrimary
import com.gps_g6.bestbiddertcg.core.ui.theme.TextSecondary
import java.util.Locale

@Composable
fun BidInputSection(
    bidAmount: String,
    minimumAllowedBid: Double,
    walletBalance: Double?,
    isWalletBalanceLoading: Boolean,
    walletBalanceError: Boolean,
    hasBids: Boolean,
    onBidAmountChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val hasInsufficientBalance = walletBalance != null &&
            bidAmount.replace(',', '.').toDoubleOrNull()
                ?.let { it > walletBalance } == true

    val parsedAmount = bidAmount.replace(',', '.').toDoubleOrNull()
    val isBelowMinimum = parsedAmount != null && parsedAmount < minimumAllowedBid

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = AppSurface,
        shape = RoundedCornerShape(AppCornerRadius.large),
        border = BorderStroke(1.dp, Border)
    ) {
        Column(
            modifier = Modifier.padding(AppSpacing.l),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.m)
        ) {
            // Available wallet balance
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_wallet),
                    contentDescription = null,
                    tint = Color.Unspecified,
                    modifier = Modifier.size(20.dp)
                )

                Spacer(modifier = Modifier.width(AppSpacing.s))

                Text(
                    text = "Saldo disponible",
                    color = TextSecondary,
                    style = AppTypography.bodyLarge
                )

                Spacer(modifier = Modifier.weight(1f))

                when {
                    isWalletBalanceLoading -> {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp
                        )
                    }

                    walletBalance != null -> {
                        Text(
                            text = formatEuro(walletBalance),
                            color = TextPrimary,
                            style = AppTypography.bodyLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    else -> {
                        Text(
                            text = "No disponible",
                            color = MaterialTheme.colorScheme.error,
                            style = AppTypography.bodyMedium
                        )
                    }
                }
            }

            HorizontalDivider(color = Border)

            // Bid amount
            Text(
                text = "Tu puja (€)",
                color = TextPrimary,
                style = AppTypography.bodyLarge
            )

            OutlinedTextField(
                value = bidAmount,
                onValueChange = { value ->
                    if (value.matches(Regex("^\\d*([.,]\\d{0,2})?$"))) {
                        onBidAmountChange(value)
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                placeholder = {
                    Text(
                        text = String.format(
                            Locale.forLanguageTag("es-ES"),
                            "%.2f",
                            minimumAllowedBid
                        )
                    )
                },
                singleLine = true,
                isError = hasInsufficientBalance || walletBalanceError || isBelowMinimum,
                colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Primary,
                    unfocusedBorderColor = Border,
                    focusedLabelColor = Primary,
                    cursorColor = Primary
                ),
                shape = RoundedCornerShape(AppCornerRadius.medium),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Decimal
                )
            )

            // Validation messages
            when {
                walletBalanceError -> {
                    Text(
                        text = "No se ha podido consultar tu saldo.",
                        color = MaterialTheme.colorScheme.error,
                        style = AppTypography.bodyMedium
                    )
                }

                hasInsufficientBalance -> {
                    Text(
                        text = "No tienes saldo suficiente para realizar esta puja.",
                        color = MaterialTheme.colorScheme.error,
                        style = AppTypography.bodyMedium
                    )
                }

                isBelowMinimum -> {
                    Text(
                        text = "La puja mínima es ${formatEuro(minimumAllowedBid)}.",
                        color = MaterialTheme.colorScheme.error,
                        style = AppTypography.bodyMedium
                    )
                }

                else -> {
                    Text(
                        text = if (hasBids) {
                            "Introduce un importe igual o superior a ${formatEuro(minimumAllowedBid)}."
                        } else {
                            "Eres el primero en pujar: puedes pujar desde el precio de salida (${formatEuro(minimumAllowedBid)})."
                        },
                        color = TextSecondary,
                        style = AppTypography.bodyMedium
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 440)
@Composable
private fun BidInputSectionPreview() {
    BestBidderTCGTheme {
        BidInputSection(
            bidAmount = "46,00",
            minimumAllowedBid = 46.00,
            walletBalance = 80.0,
            isWalletBalanceLoading = false,
            walletBalanceError = false,
            hasBids = true,
            onBidAmountChange = {}
        )
    }
}
