package com.gps_g6.bestbiddertcg.feature.wallet.presentation.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.gps_g6.bestbiddertcg.R
import com.gps_g6.bestbiddertcg.core.ui.theme.*
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WalletAddBalanceBottomSheet(
    availableBalance: Double,
    cardNumber: String,
    expirationDate: String,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit,
    isLoading: Boolean = false,
    errorMessage: String? = null,
    modifier: Modifier = Modifier
) {
    var amount by remember {
        mutableStateOf("")
    }

    val amountValue = amount
        .replace(",", ".")
        .toDoubleOrNull() ?: 0.0

    val balanceAfterTopUp = availableBalance + amountValue

    val currencyFormatter = remember {
        NumberFormat.getCurrencyInstance(
            Locale.forLanguageTag("es-ES")
        )
    }

    val formattedBalance = currencyFormatter.format(balanceAfterTopUp)
    val isAmountValid = amountValue > 0.0

    val sheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        modifier = modifier,
        containerColor = Surface,
        dragHandle = {
            BottomSheetDefaults.DragHandle()
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = AppSpacing.l,
                    end = AppSpacing.l,
                    bottom = AppSpacing.xl
                ),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.l)
        ) {
            Text(
                text = stringResource(R.string.wallet_add_balance_title),
                style = AppTypography.headlineMedium,
                color = TextPrimary
            )

            Column(
                verticalArrangement = Arrangement.spacedBy(AppSpacing.s)
            ) {
                Text(
                    text = stringResource(R.string.wallet_add_balance_amount),
                    style = AppTypography.labelMedium,
                    color = TextPrimary
                )

                OutlinedTextField(
                    value = amount,
                    onValueChange = { newValue ->
                        if (newValue.matches(Regex("^\\d*[.,]?\\d{0,2}$"))) {
                            amount = newValue
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    placeholder = {
                        Text(
                            text = "Importe máximo 1000 €",
                            color = TextSecondary
                        )
                    },
                    isError = errorMessage != null,
                    supportingText = {
                        if (errorMessage != null) {
                            Text(
                                text = errorMessage,
                                color = Error,
                                style = AppTypography.bodySmall
                            )
                        }
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Decimal
                    ),
                    shape = RoundedCornerShape(AppCornerRadius.medium),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Primary,
                        unfocusedBorderColor = Border,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    )
                )
            }

            Column(
                verticalArrangement = Arrangement.spacedBy(AppSpacing.s)
            ) {
                Text(
                    text = stringResource(R.string.wallet_add_balance_payment_method),
                    style = AppTypography.labelMedium,
                    color = TextPrimary
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            width = 1.dp,
                            color = Border,
                            shape = RoundedCornerShape(AppCornerRadius.medium)
                        )
                        .background(
                            color = Surface,
                            shape = RoundedCornerShape(AppCornerRadius.medium)
                        )
                        .padding(AppSpacing.m),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.m)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(
                                color = PrimaryLight,
                                shape = RoundedCornerShape(AppCornerRadius.small)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(R.drawable.ic_card),
                            contentDescription = null,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "···· $cardNumber",
                            style = AppTypography.bodyMedium.copy(
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = TextPrimary
                        )

                        Text(
                            text = stringResource(
                                R.string.wallet_add_balance_expiration,
                                expirationDate
                            ),
                            style = AppTypography.bodySmall,
                            color = TextSecondary
                        )
                    }

                    Image(
                        painter = painterResource(R.drawable.ic_check),
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            HorizontalDivider(color = Border)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.wallet_add_balance_result),
                    style = AppTypography.bodySmall,
                    color = TextSecondary
                )

                Text(
                    text = formattedBalance,
                    style = AppTypography.labelMedium,
                    color = TextPrimary
                )
            }

            Button(
                onClick = {
                    if (isAmountValid) {
                        onConfirm(amount)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                enabled = isAmountValid && !isLoading,
                shape = RoundedCornerShape(AppCornerRadius.medium),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Primary,
                    contentColor = Surface
                )
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        color = Surface,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(
                        text = stringResource(R.string.wallet_add_balance_confirm),
                        style = AppTypography.labelMedium
                    )
                }
            }
        }
    }
}

@Preview(
    showBackground = true,
    backgroundColor = 0xFFFFF9F5
)
@Composable
private fun WalletAddBalanceBottomSheetPreview() {
    BestBidderTCGTheme {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Background),
            contentAlignment = Alignment.BottomCenter
        ) {
            WalletAddBalanceBottomSheet(
                availableBalance = 125.50,
                cardNumber = "1234",
                expirationDate = "12/26",
                onConfirm = {},
                onDismiss = {}
            )
        }
    }
}
