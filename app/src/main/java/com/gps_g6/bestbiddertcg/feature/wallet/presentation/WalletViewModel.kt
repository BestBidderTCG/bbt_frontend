package com.gps_g6.bestbiddertcg.feature.wallet.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gps_g6.bestbiddertcg.R
import com.gps_g6.bestbiddertcg.core.ui.theme.Success
import com.gps_g6.bestbiddertcg.core.ui.theme.TextPrimary
import com.gps_g6.bestbiddertcg.core.ui.theme.TextSecondary
import com.gps_g6.bestbiddertcg.feature.wallet.domain.model.PaymentCardInput
import com.gps_g6.bestbiddertcg.feature.wallet.domain.usecase.DeletePaymentCardUseCase
import com.gps_g6.bestbiddertcg.feature.wallet.domain.usecase.GetHeldBalanceUseCase
import com.gps_g6.bestbiddertcg.feature.wallet.domain.usecase.GetPaymentCardUseCase
import com.gps_g6.bestbiddertcg.feature.wallet.domain.usecase.GetWalletBalanceUseCase
import com.gps_g6.bestbiddertcg.feature.wallet.domain.usecase.GetWalletTransactionsUseCase
import com.gps_g6.bestbiddertcg.feature.wallet.domain.usecase.RegisterPaymentCardUseCase
import com.gps_g6.bestbiddertcg.feature.wallet.domain.usecase.TopUpWalletUseCase
import com.gps_g6.bestbiddertcg.feature.wallet.domain.usecase.UpdatePaymentCardUseCase
import com.gps_g6.bestbiddertcg.feature.wallet.presentation.model.WalletMovementGroupUiModel
import com.gps_g6.bestbiddertcg.feature.wallet.presentation.model.WalletMovementUiModel
import com.gps_g6.bestbiddertcg.feature.wallet.session.WalletBalanceManager
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import org.json.JSONObject
import retrofit2.HttpException

class WalletViewModel(
    private val getWalletBalanceUseCase: GetWalletBalanceUseCase,
    private val getHeldBalanceUseCase: GetHeldBalanceUseCase,
    private val getWalletTransactionsUseCase: GetWalletTransactionsUseCase,
    private val topUpWalletUseCase: TopUpWalletUseCase,
    private val getPaymentCardUseCase: GetPaymentCardUseCase,
    private val registerPaymentCardUseCase: RegisterPaymentCardUseCase,
    private val balanceManager: WalletBalanceManager,
    private val updatePaymentCardUseCase: UpdatePaymentCardUseCase,
    private val deletePaymentCardUseCase: DeletePaymentCardUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(WalletUiState())
    val uiState = _uiState.asStateFlow()

    init {
        loadWallet()
    }

    fun loadWallet() {
        viewModelScope.launch {
            _uiState.update {
                it.copy(isLoading = true, error = null)
            }

            try {
                refreshWalletData()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = "No se ha podido cargar el monedero."
                    )
                }
            }
        }
    }

    private suspend fun refreshWalletData() {
        val balance = getWalletBalanceUseCase()
        balanceManager.update(balance.amount)
        val heldBalance = getHeldBalanceUseCase()
        val transactions = getWalletTransactionsUseCase()
        val paymentCard = getPaymentCardUseCase()

        _uiState.update {
            it.copy(
                availableBalance = balance.amount,
                heldBalance = heldBalance.total,
                paymentCard = paymentCard,
                transactions = transactions,
                isLoading = false,
                error = null
            )
        }
    }

    fun topUp(amount: Double) {
        if (amount <= 0.0) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isTopUpLoading = true,
                    error = null,
                    operationSuccess = null
                )
            }

            try {
                topUpWalletUseCase(amount)
                refreshWalletData()

                _uiState.update {
                    it.copy(operationSuccess = true)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: HttpException) {
                val errorMessage = if (e.code() == 400) {
                    runCatching {
                        val responseBody = e.response()?.errorBody()?.string()
                        JSONObject(responseBody ?: "").optString("message")
                    }.getOrNull()?.takeIf {
                        it.isNotBlank() && it != "null"
                    } ?: "No se ha podido añadir saldo."
                } else {
                    "No se ha podido añadir saldo."
                }

                _uiState.update {
                    it.copy(
                        error = errorMessage,
                        operationSuccess = false
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        error = "No se ha podido añadir saldo.",
                        operationSuccess = false
                    )
                }
            } finally {
                _uiState.update {
                    it.copy(isTopUpLoading = false)
                }
            }
        }
    }

    fun registerPaymentCard(input: PaymentCardInput) {
        updateCardOperation {
            registerPaymentCardUseCase(input)
        }
    }

    fun updatePaymentCard(input: PaymentCardInput) {
        updateCardOperation {
            updatePaymentCardUseCase(input)
        }
    }

    fun deletePaymentCard() {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isCardLoading = true,
                    error = null,
                    operationSuccess = null
                )
            }

            try {
                deletePaymentCardUseCase()
                refreshWalletData()

                _uiState.update {
                    it.copy(operationSuccess = true)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isCardLoading = false,
                        error = "No se ha podido eliminar la tarjeta.",
                        operationSuccess = false
                    )
                }
            }

            finally {
                _uiState.update {
                    it.copy(isCardLoading = false)
                }
            }
        }
    }

    private fun updateCardOperation(
        operation: suspend () -> Unit
    ) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isCardLoading = true,
                    error = null,
                    operationSuccess = null
                )
            }

            try {
                operation()
                refreshWalletData()

                _uiState.update {
                    it.copy(operationSuccess = true)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        error = "No se ha podido guardar la tarjeta.",
                        operationSuccess = false
                    )
                }
            }

            finally {
                _uiState.update {
                    it.copy(isCardLoading = false)
                }
            }
        }
    }

    fun consumeOperationResult() {
        _uiState.update {
            it.copy(operationSuccess = null)
        }
    }

    fun getMovementGroups(): List<WalletMovementGroupUiModel> {
        val currencyFormat = NumberFormat.getCurrencyInstance(
            Locale("es", "ES")
        )

        return _uiState.value.transactions
            .groupBy {
                it.createdAt.substringBefore("T")
            }
            .map { (date, transactions) ->
                WalletMovementGroupUiModel(
                    date = formatDate(date),
                    movements = transactions.map { transaction ->
                        val isPositive = transaction.type in listOf(
                            "TOP_UP",
                            "BID_REFUND",
                            "AUCTION_SALE"
                        )

                        val iconData = when (transaction.type) {
                            "TOP_UP" ->
                                R.drawable.ic_arrow_reload to Success

                            "BID_HOLD" ->
                                R.drawable.ic_lock to TextSecondary

                            "BID_REFUND" ->
                                R.drawable.ic_unlock to Success

                            "AUCTION_PURCHASE" ->
                                R.drawable.ic_trophy to TextPrimary

                            "AUCTION_SALE" ->
                                R.drawable.ic_auction_active to Success

                            "AUCTION_BOOST" ->
                                R.drawable.ic_rocket to TextPrimary

                            else ->
                                R.drawable.ic_wallet to TextSecondary
                        }

                        val texts = movementTexts(transaction.type, transaction.description)

                        WalletMovementUiModel(
                            id = transaction.id,
                            title = texts.title,
                            description = texts.subtitle,
                            amount = (if (isPositive) "+" else "-") +
                                    currencyFormat.format(transaction.amount),
                            icon = iconData.first,
                            iconTint = iconData.second,
                            isPositive = isPositive,
                            isMuted = transaction.type == "BID_HOLD"
                        )
                    }
                )
            }
    }

    private fun formatDate(value: String): String {
        return try {
            val date = LocalDate.parse(value)
            val today = LocalDate.now()
            val formatted = date.format(
                DateTimeFormatter.ofPattern("d 'de' MMMM", Locale("es", "ES"))
            )

            when (date) {
                today -> "Hoy, $formatted"
                today.minusDays(1) -> "Ayer, $formatted"
                else -> formatted
            }
        } catch (e: Exception) {
            value
        }
    }
}
