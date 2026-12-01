
package com.gps_g6.bestbiddertcg.feature.wallet.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.gps_g6.bestbiddertcg.R
import com.gps_g6.bestbiddertcg.core.ui.components.AppTopBar
import com.gps_g6.bestbiddertcg.core.ui.theme.*
import com.gps_g6.bestbiddertcg.feature.wallet.presentation.components.*
import com.gps_g6.bestbiddertcg.feature.wallet.presentation.model.WalletMovementGroupUiModel
import com.gps_g6.bestbiddertcg.feature.wallet.presentation.model.WalletMovementUiModel

@Composable
fun WalletScreen(
    availableBalance: String,
    heldBalance: String,
    cardNumber: String?,
    expirationDate: String?,
    movementGroups: List<WalletMovementGroupUiModel>,
    onBackClick: () -> Unit,
    onAddBalanceClick: () -> Unit,
    onAddCardClick: () -> Unit,
    onEditCardClick: () -> Unit,
    onDeleteCardClick: () -> Unit,
    isLoading: Boolean = false,
    errorMessage: String? = null,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Background)
    ) {
        AppTopBar(
            title = stringResource(R.string.wallet_title),
            navigationIcon = R.drawable.ic_arrow_back,
            navigationDescription = stringResource(R.string.common_back),
            onNavigationClick = onBackClick
        )

        if (isLoading) {
            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth(),
                color = Primary,
                trackColor = PrimaryLight
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = AppSpacing.l)
                .padding(top = AppSpacing.l),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.l)
        ) {
            if (errorMessage != null) {
                Text(
                    text = errorMessage,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            color = Error.copy(alpha = 0.08f),
                            shape = RoundedCornerShape(AppCornerRadius.medium)
                        )
                        .padding(AppSpacing.m),
                    style = AppTypography.bodyMedium,
                    color = Error
                )
            }

            WalletBalanceCard(
                availableBalance = availableBalance,
                heldBalance = heldBalance,
                onAddBalanceClick = onAddBalanceClick
            )

            Column(
                verticalArrangement = Arrangement.spacedBy(AppSpacing.s)
            ) {
                WalletSectionTitle(
                    title = stringResource(R.string.wallet_my_card)
                )

                if (cardNumber != null && expirationDate != null) {
                    WalletPaymentCard(
                        cardNumber = cardNumber,
                        expirationDate = expirationDate,
                        onEditClick = onEditCardClick,
                        onDeleteClick = onDeleteCardClick
                    )
                } else {
                    WalletEmptyCard(
                        onAddCardClick = onAddCardClick
                    )
                }
            }

            Column(
                verticalArrangement = Arrangement.spacedBy(AppSpacing.m)
            ) {
                WalletSectionTitle(
                    title = stringResource(R.string.wallet_history)
                )

                val visibleGroups = movementGroups.filter {
                    it.movements.isNotEmpty()
                }

                if (visibleGroups.isEmpty()) {
                    WalletEmptyMovements()
                } else {
                    visibleGroups.forEach { group ->
                        WalletMovementGroup(
                            date = group.date,
                            movements = group.movements
                        )
                    }
                }
            }

            Spacer(
                modifier = Modifier.height(AppSpacing.l)
            )
        }
    }
}

// PREVIEW DATA

@Composable
private fun WalletPreviewContent(
    hasCard: Boolean,
    hasMovements: Boolean
) {
    val todayMovements = listOf(
        WalletMovementUiModel(
            id = "1",
            title = "Subasta potenciada",
            description = "Piplup",
            amount = "-5,00 €",
            icon = R.drawable.ic_rocket,
            iconTint = TextPrimary,
            isPositive = false
        ),
        WalletMovementUiModel(
            id = "2",
            title = "Recarga de saldo",
            description = "Tarjeta .... 1234",
            amount = "+50,00 €",
            icon = R.drawable.ic_arrow_reload,
            iconTint = Success,
            isPositive = true
        ),
        WalletMovementUiModel(
            id = "3",
            title = "Saldo retenido",
            description = "Puja en Piplup",
            amount = "-45,00 €",
            icon = R.drawable.ic_lock,
            iconTint = TextSecondary,
            isPositive = false
        )
    )

    val previousMovements = listOf(
        WalletMovementUiModel(
            id = "4",
            title = "Saldo liberado",
            description = "Puja superada en Charizard",
            amount = "+32,00 €",
            icon = R.drawable.ic_unlock,
            iconTint = Success,
            isPositive = true
        ),
        WalletMovementUiModel(
            id = "5",
            title = "Subasta ganada",
            description = "Pikachu Surf",
            amount = "-28,00 €",
            icon = R.drawable.ic_trophy,
            iconTint = TextPrimary,
            isPositive = false
        ),
        WalletMovementUiModel(
            id = "6",
            title = "Subasta vendida",
            description = "Sprigatito",
            amount = "+65,00 €",
            icon = R.drawable.ic_auction_active,
            iconTint = Success,
            isPositive = true
        )
    )

    val previewGroups = if (hasMovements) {
        listOf(
            WalletMovementGroupUiModel(
                date = "Hoy, 22 de noviembre",
                movements = todayMovements
            ),
            WalletMovementGroupUiModel(
                date = "20 de noviembre",
                movements = previousMovements
            )
        )
    } else {
        emptyList()
    }

    BestBidderTCGTheme {
        WalletScreen(
            availableBalance = "125,50 €",
            heldBalance = "45,00 €",
            cardNumber = if (hasCard) "•••• 1234" else null,
            expirationDate = if (hasCard) "Caduca 12/28" else null,
            movementGroups = previewGroups,
            onBackClick = {},
            onAddBalanceClick = {},
            onAddCardClick = {},
            onEditCardClick = {},
            onDeleteCardClick = {}
        )
    }
}

@Preview(
    name = "Wallet - Populated",
    showBackground = true,
    showSystemUi = true
)
@Composable
private fun WalletPopulatedPreview() {
    WalletPreviewContent(
        hasCard = true,
        hasMovements = true
    )
}

@Preview(
    name = "Wallet - Empty",
    showBackground = true,
    showSystemUi = true
)
@Composable
private fun WalletEmptyPreview() {
    WalletPreviewContent(
        hasCard = false,
        hasMovements = false
    )
}

@Preview(
    name = "Wallet - No Movements",
    showBackground = true,
    showSystemUi = true
)
@Composable
private fun WalletNoMovementsPreview() {
    WalletPreviewContent(
        hasCard = true,
        hasMovements = false
    )
}

@Preview(
    name = "Wallet - No Card",
    showBackground = true,
    showSystemUi = true
)
@Composable
private fun WalletNoCardPreview() {
    WalletPreviewContent(
        hasCard = false,
        hasMovements = true
    )
}
