package com.gps_g6.bestbiddertcg.feature.wallet.presentation

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gps_g6.bestbiddertcg.feature.wallet.di.WalletModule
import com.gps_g6.bestbiddertcg.feature.wallet.domain.model.PaymentCardInput
import com.gps_g6.bestbiddertcg.feature.wallet.presentation.components.WalletAddBalanceBottomSheet
import com.gps_g6.bestbiddertcg.feature.wallet.presentation.components.WalletDeleteCardDialog

import java.text.NumberFormat
import java.util.Locale

private enum class WalletDestination {
    HOME,
    ADD_CARD,
    EDIT_CARD
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WalletRoute(
    onBackClick: () -> Unit,
    onAddBalanceClick: () -> Unit,
    onAddCardClick: () -> Unit,
    onEditCardClick: () -> Unit
) {
    val factory = remember {
        object : ViewModelProvider.Factory {

            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(
                modelClass: Class<T>
            ): T {
                require(
                    modelClass.isAssignableFrom(
                        WalletViewModel::class.java
                    )
                )

                return WalletViewModel(
                    getWalletBalanceUseCase =
                        WalletModule.getWalletBalanceUseCase,
                    getHeldBalanceUseCase =
                        WalletModule.getHeldBalanceUseCase,
                    getWalletTransactionsUseCase =
                        WalletModule.getWalletTransactionsUseCase,
                    topUpWalletUseCase =
                        WalletModule.topUpWalletUseCase,
                    balanceManager =
                        WalletModule.balanceManager,
                    getPaymentCardUseCase =
                        WalletModule.getPaymentCardUseCase,
                    registerPaymentCardUseCase =
                        WalletModule.registerPaymentCardUseCase,
                    updatePaymentCardUseCase =
                        WalletModule.updatePaymentCardUseCase,
                    deletePaymentCardUseCase =
                        WalletModule.deletePaymentCardUseCase
                ) as T
            }
        }
    }

    val viewModel: WalletViewModel = viewModel(
        factory = factory
    )

    val uiState by viewModel.uiState.collectAsState()

    var destination by remember {
        mutableStateOf(WalletDestination.HOME)
    }

    var showTopUpSheet by remember {
        mutableStateOf(false)
    }

    var showDeleteCardDialog by remember {
        mutableStateOf(false)
    }

    LaunchedEffect(uiState.operationSuccess) {
        when (uiState.operationSuccess) {
            true -> {
                destination = WalletDestination.HOME
                showTopUpSheet = false
                showDeleteCardDialog = false
                viewModel.consumeOperationResult()
            }

            false -> {
                viewModel.consumeOperationResult()
            }

            null -> Unit
        }
    }

    val currencyFormat = remember {
        NumberFormat.getCurrencyInstance(Locale("es", "ES"))
    }

    val card = uiState.paymentCard

    val expirationDate = card?.let {
        "%02d/%02d".format(
            Locale.ROOT,
            it.expiryMonth,
            it.expiryYear % 100
        )
    }

    fun createPaymentCardInput(
        cardNumber: String,
        cardholder: String,
        expiration: String,
        cvv: String
    ): PaymentCardInput? {
        val parts = expiration.split("/")
        if (parts.size != 2) return null

        val month = parts[0].toIntOrNull() ?: return null
        val shortYear = parts[1].toIntOrNull() ?: return null

        if (month !in 1..12) return null

        val year = if (shortYear < 100) {
            2000 + shortYear
        } else {
            shortYear
        }

        val cleanCardNumber = cardNumber.filter { it.isDigit() }
        val cleanCvv = cvv.filter { it.isDigit() }

        if (cleanCardNumber.length != 16) return null
        if (cleanCvv.length != 3) return null
        if (cardholder.isBlank()) return null

        return PaymentCardInput(
            cardNumber = cleanCardNumber,
            holderName = cardholder.trim(),
            expiryMonth = month,
            expiryYear = year,
            cvv = cleanCvv
        )
    }

    when (destination) {
        WalletDestination.HOME -> {
            WalletScreen(
                availableBalance = currencyFormat.format(
                    uiState.availableBalance
                ),
                heldBalance = currencyFormat.format(
                    uiState.heldBalance
                ),
                cardNumber = card?.maskedNumber,
                expirationDate = expirationDate?.let {
                    "Caduca $it"
                },
                movementGroups = viewModel.getMovementGroups(),
                onBackClick = onBackClick,
                onAddBalanceClick = {
                    if (card != null) {
                        showTopUpSheet = true
                    } else {
                        destination = WalletDestination.ADD_CARD
                    }
                },
                onAddCardClick = {
                    destination = WalletDestination.ADD_CARD
                },
                onEditCardClick = {
                    destination = WalletDestination.EDIT_CARD
                },
                onDeleteCardClick = {
                    showDeleteCardDialog = true
                },
                isLoading = uiState.isLoading,
                errorMessage = uiState.error
            )
        }

        WalletDestination.ADD_CARD -> {
            AddCardPaymentScreen(
                onBackClick = {
                    destination = WalletDestination.HOME
                },
                onSaveCard = { number, holder, expiration, cvv ->
                    val input = createPaymentCardInput(
                        number,
                        holder,
                        expiration,
                        cvv
                    )

                    if (input != null) {
                        viewModel.registerPaymentCard(input)
                    }
                },
                isLoading = uiState.isCardLoading,
                errorMessage = uiState.error
            )
        }

        WalletDestination.EDIT_CARD -> {
            if (card != null && expirationDate != null) {
                EditCardPaymentScreen(
                    lastFourDigits = card.maskedNumber
                        .filter { it.isDigit() }
                        .takeLast(4),
                    initialCardholder = card.holderName,
                    initialExpirationDate = expirationDate,
                    onBackClick = {
                        destination = WalletDestination.HOME
                    },
                    onSaveChanges = { number, holder, expiration, cvv ->
                        val input = createPaymentCardInput(
                            number,
                            holder,
                            expiration,
                            cvv
                        )

                        if (input != null) {
                            viewModel.updatePaymentCard(input)
                        }
                    },
                    isLoading = uiState.isCardLoading,
                    errorMessage = uiState.error
                )
            } else {
                destination = WalletDestination.HOME
            }
        }
    }

    if (showTopUpSheet && card != null && expirationDate != null) {
        WalletAddBalanceBottomSheet(
            availableBalance = uiState.availableBalance,
            cardNumber = card.maskedNumber
                .filter { it.isDigit() }
                .takeLast(4),
            expirationDate = expirationDate,
            onConfirm = { amount ->
                val value = amount
                    .replace(",", ".")
                    .toDoubleOrNull()

                if (value != null && value > 0.0) {
                    viewModel.topUp(value)
                }
            },
            onDismiss = {
                if (!uiState.isTopUpLoading) {
                    showTopUpSheet = false
                }
            },
            isLoading = uiState.isTopUpLoading,
            errorMessage = uiState.error
        )
    }

    if (showDeleteCardDialog) {
        WalletDeleteCardDialog(
            onConfirm = {
                viewModel.deletePaymentCard()
            },
            onDismiss = {
                if (!uiState.isCardLoading) {
                    showDeleteCardDialog = false
                }
            },
            isLoading = uiState.isCardLoading,
            errorMessage = uiState.error
        )
    }
}
