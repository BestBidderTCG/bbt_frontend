package com.gps_g6.bestbiddertcg.feature.wallet.presentation

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.gps_g6.bestbiddertcg.R
import com.gps_g6.bestbiddertcg.core.ui.theme.*

@Composable
fun EditCardPaymentScreen(
    lastFourDigits: String,
    initialCardholder: String,
    initialExpirationDate: String,
    onBackClick: () -> Unit,
    onSaveChanges: (
        cardNumber: String,
        cardholder: String,
        expirationDate: String,
        cvv: String
    ) -> Unit,
    isLoading: Boolean = false,
    errorMessage: String? = null,
    modifier: Modifier = Modifier
) {
    var cardNumber by remember {
        mutableStateOf("")
    }

    var cardholder by remember(initialCardholder) {
        mutableStateOf(initialCardholder)
    }

    var expirationDate by remember(initialExpirationDate) {
        mutableStateOf(initialExpirationDate)
    }

    var cvv by remember {
        mutableStateOf("")
    }

    val formattedCardNumber = cardNumber
        .chunked(4)
        .joinToString(" ")

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Background)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Surface)
                .padding(horizontal = AppSpacing.s, vertical = AppSpacing.m),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBackClick,
                enabled = !isLoading
            ) {
                Image(
                    painter = painterResource(R.drawable.ic_arrow_back),
                    contentDescription = stringResource(R.string.common_back),
                    modifier = Modifier.size(24.dp)
                )
            }

            Text(
                text = stringResource(R.string.edit_card_title),
                style = AppTypography.titleMedium,
                color = TextPrimary
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = AppSpacing.l),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(AppSpacing.xl))

            Box(
                modifier = Modifier
                    .size(72.dp)
                    .background(PrimaryLight, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(R.drawable.ic_card),
                    contentDescription = null,
                    modifier = Modifier.size(32.dp)
                )
            }

            Spacer(modifier = Modifier.height(AppSpacing.l))

            Text(
                text = stringResource(R.string.wallet_add_card_description),
                style = AppTypography.bodySmall,
                color = TextSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = AppSpacing.l)
            )

            Spacer(modifier = Modifier.height(AppSpacing.xl))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(AppCornerRadius.medium),
                border = androidx.compose.foundation.BorderStroke(1.dp, Border),
                colors = CardDefaults.cardColors(containerColor = Surface)
            ) {
                Column(
                    modifier = Modifier.padding(AppSpacing.m),
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.m)
                ) {
                    Text(
                        text = stringResource(R.string.add_card_form_title),
                        style = AppTypography.labelMedium,
                        color = TextPrimary
                    )

                    CardPaymentField(
                        label = stringResource(R.string.add_card_number),
                        value = formattedCardNumber,
                        placeholder = "0000 0000 0000 0000",
                        keyboardType = KeyboardType.Number,
                        onValueChange = { value ->
                            cardNumber = value.filter { it.isDigit() }.take(16)
                        }
                    )

                    CardPaymentField(
                        label = stringResource(R.string.add_card_holder),
                        value = cardholder,
                        placeholder = stringResource(R.string.add_card_holder_hint),
                        keyboardType = KeyboardType.Text,
                        onValueChange = { cardholder = it }
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(AppSpacing.m)
                    ) {
                        Box(modifier = Modifier.weight(1f)) {
                            CardPaymentField(
                                label = stringResource(R.string.add_card_expiration),
                                value = expirationDate,
                                placeholder = "MM/AA",
                                keyboardType = KeyboardType.Number,
                                onValueChange = { value ->
                                    val digits = value.filter { it.isDigit() }.take(4)
                                    expirationDate = if (digits.length > 2) {
                                        "${digits.take(2)}/${digits.drop(2)}"
                                    } else {
                                        digits
                                    }
                                }
                            )
                        }

                        Box(modifier = Modifier.weight(1f)) {
                            CardPaymentField(
                                label = stringResource(R.string.add_card_cvv),
                                value = cvv,
                                placeholder = "123",
                                keyboardType = KeyboardType.Number,
                                onValueChange = { value ->
                                    cvv = value.filter { it.isDigit() }.take(3)
                                }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(AppSpacing.m))

            CardPaymentInfoMessage()

            if (errorMessage != null) {
                Spacer(modifier = Modifier.height(AppSpacing.m))

                Text(
                    text = errorMessage,
                    style = AppTypography.bodySmall,
                    color = Error,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(AppSpacing.l))
        }

        Button(
            onClick = {
                onSaveChanges(
                    cardNumber,
                    cardholder,
                    expirationDate,
                    cvv
                )
            },
            enabled = !isLoading,
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = AppSpacing.l,
                    vertical = AppSpacing.l
                )
                .height(48.dp),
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
                    text = stringResource(R.string.edit_card_save),
                    style = AppTypography.labelMedium
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun EditCardPaymentScreenPreview() {
    BestBidderTCGTheme {
        EditCardPaymentScreen(
            lastFourDigits = "1234",
            initialCardholder = "Ariana Grande",
            initialExpirationDate = "12/32",
            onBackClick = {},
            onSaveChanges = { _, _, _, _ -> }
        )
    }
}
