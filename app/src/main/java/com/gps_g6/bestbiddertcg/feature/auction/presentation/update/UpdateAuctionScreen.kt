package com.gps_g6.bestbiddertcg.feature.auction.presentation.update

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.gps_g6.bestbiddertcg.R
import com.gps_g6.bestbiddertcg.core.ui.components.AppTopBar
import com.gps_g6.bestbiddertcg.core.ui.components.form.FormCard
import com.gps_g6.bestbiddertcg.core.ui.components.form.FormInput
import com.gps_g6.bestbiddertcg.core.ui.components.form.SectionTitle
import com.gps_g6.bestbiddertcg.core.ui.theme.AppCornerRadius
import com.gps_g6.bestbiddertcg.core.ui.theme.AppSpacing
import com.gps_g6.bestbiddertcg.core.ui.theme.Background
import com.gps_g6.bestbiddertcg.core.ui.theme.BestBidderTCGTheme
import com.gps_g6.bestbiddertcg.core.ui.theme.Error as ErrorColor
import com.gps_g6.bestbiddertcg.core.ui.theme.Primary
import com.gps_g6.bestbiddertcg.core.ui.theme.Surface as AppSurface
import com.gps_g6.bestbiddertcg.core.ui.theme.TextPrimary
import com.gps_g6.bestbiddertcg.core.ui.theme.TextSecondary
import com.gps_g6.bestbiddertcg.feature.auction.presentation.create.components.DurationSelector
import com.gps_g6.bestbiddertcg.feature.auction.presentation.create.components.EstimatedEndDate
import com.gps_g6.bestbiddertcg.feature.auction.presentation.create.components.StartDatePickerDialog
import com.gps_g6.bestbiddertcg.feature.auction.presentation.create.components.StartTimePickerDialog
import com.gps_g6.bestbiddertcg.feature.auction.presentation.update.components.AuctionCardReadOnly
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter

private val dateTimeFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy, HH'h'mm")

/**
 * Pantalla de edición de subastas.
 * Igual que la de creación, pero con la carta ya fijada y el botón "Guardar cambios".
 */
@Composable
fun UpdateAuctionScreen(
    uiState: UpdateAuctionUiState,
    onBackClick: () -> Unit,
    onRetry: () -> Unit,
    onStartingPriceChange: (String) -> Unit,
    onDescriptionChange: (String) -> Unit,
    onDurationSelected: (Int) -> Unit,
    onStartDateTimeChange: (LocalDate, LocalTime) -> Unit,
    onSaveChanges: () -> Unit
) {

    // Selector de fecha y hora (primero fecha, luego hora).
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }
    var pickedDate by remember { mutableStateOf<LocalDate?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
    ) {

        AppTopBar(
            title = "Editar subasta",
            navigationIcon = R.drawable.ic_arrow_back,
            navigationDescription = stringResource(R.string.common_back),
            onNavigationClick = onBackClick
        )

        when {
            uiState.isLoading -> {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = Primary)
                }
            }

            uiState.loadError != null -> {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(AppSpacing.l),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = uiState.loadError,
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextSecondary
                    )

                    Spacer(modifier = Modifier.height(AppSpacing.l))

                    Button(
                        onClick = onRetry,
                        shape = RoundedCornerShape(AppCornerRadius.medium),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Primary,
                            contentColor = AppSurface
                        )
                    ) {
                        Text("Reintentar")
                    }
                }
            }

            else -> {
                // Scrollable content
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(
                            horizontal = AppSpacing.l,
                            vertical = AppSpacing.l
                        ),
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.xl)
                ) {

                    // Card (ya seleccionada, no se puede cambiar)
                    FormCard {

                        SectionTitle("Carta a subastar")

                        Spacer(modifier = Modifier.height(AppSpacing.m))

                        AuctionCardReadOnly(
                            cardName = uiState.cardName,
                            cardImage = uiState.cardImage,
                            cardCategory = uiState.cardCategory
                        )

                        Spacer(modifier = Modifier.height(AppSpacing.s))

                        Text(
                            text = "La carta de una subasta no se puede cambiar.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }

                    // Auction details
                    FormCard {

                        SectionTitle("Detalles de la subasta")

                        Spacer(modifier = Modifier.height(AppSpacing.m))

                        FormInput(
                            label = "Precio inicial (€)",
                            value = uiState.startingPrice,
                            onValueChange = onStartingPriceChange,
                            placeholder = "0,00",
                            keyboardType = KeyboardType.Decimal
                        )

                        FormInput(
                            label = "Descripción de la subasta (opcional)",
                            value = uiState.description,
                            onValueChange = onDescriptionChange,
                            placeholder = "Añade información sobre la subasta...",
                            multiline = true
                        )
                    }

                    // Auction schedule
                    FormCard {

                        SectionTitle("Programación")

                        Spacer(modifier = Modifier.height(AppSpacing.m))

                        DateTimeField(
                            value = dateTimeFormatter.format(uiState.startDateTime),
                            onClick = { showDatePicker = true }
                        )

                        Spacer(modifier = Modifier.height(AppSpacing.s))

                        Text(
                            text = "Intervalos de 15 minutos",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )

                        Spacer(modifier = Modifier.height(AppSpacing.xl))

                        DurationSelector(
                            selectedDuration = uiState.durationInDays,
                            onDurationSelected = onDurationSelected
                        )

                        Spacer(modifier = Modifier.height(AppSpacing.xxl))

                        EstimatedEndDate(
                            dateText = dateTimeFormatter.format(
                                uiState.startDateTime.plusDays(uiState.durationInDays.toLong())
                            )
                        )
                    }
                }

                // Fixed bottom area
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = AppSurface,
                    shadowElevation = 4.dp
                ) {
                    Column(
                        modifier = Modifier.padding(
                            horizontal = AppSpacing.l,
                            vertical = AppSpacing.m
                        )
                    ) {

                        uiState.errorMessage?.let { message ->
                            Text(
                                text = message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = ErrorColor,
                                modifier = Modifier.padding(bottom = AppSpacing.s)
                            )
                        }

                        Button(
                            onClick = onSaveChanges,
                            enabled = !uiState.isSaving && uiState.isEditable,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(60.dp),
                            shape = RoundedCornerShape(AppCornerRadius.medium),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Primary,
                                contentColor = AppSurface
                            )
                        ) {
                            if (uiState.isSaving) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(24.dp),
                                    color = AppSurface,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Text(
                                    text = "Guardar cambios",
                                    style = MaterialTheme.typography.bodyLarge.copy(
                                        fontWeight = FontWeight.SemiBold
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDatePicker) {
        StartDatePickerDialog(
            initialDate = uiState.startDateTime.toLocalDate(),
            onDateSelected = { date ->
                pickedDate = date
                showDatePicker = false
                showTimePicker = true
            },
            onDismiss = { showDatePicker = false }
        )
    }

    if (showTimePicker) {
        StartTimePickerDialog(
            initialTime = uiState.startDateTime.toLocalTime(),
            onTimeSelected = { time ->
                onStartDateTimeChange(
                    pickedDate ?: uiState.startDateTime.toLocalDate(),
                    time
                )
                showTimePicker = false
            },
            onDismiss = { showTimePicker = false }
        )
    }
}

/**
 * Campo de fecha y hora de inicio.
 */
@Composable
private fun DateTimeField(
    value: String,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = "Fecha y hora de inicio",
            style = MaterialTheme.typography.bodyLarge,
            color = TextPrimary
        )

        Spacer(modifier = Modifier.height(AppSpacing.s))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
                .clip(RoundedCornerShape(AppCornerRadius.large))
                .background(AppSurface)
                .clickable(onClick = onClick)
                .padding(horizontal = AppSpacing.l),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.bodyLarge,
                color = TextPrimary,
                modifier = Modifier.weight(1f)
            )

            Icon(
                painter = painterResource(R.drawable.ic_calendar),
                contentDescription = "Seleccionar fecha y hora",
                tint = TextSecondary,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun UpdateAuctionScreenPreview() {
    BestBidderTCGTheme {
        UpdateAuctionScreen(
            uiState = UpdateAuctionUiState(
                isLoading = false,
                cardName = "Piplup",
                startingPrice = "10.00",
                description = "Subasta de ejemplo para la preview.",
                startDateTime = LocalDateTime.of(2026, 11, 10, 18, 0),
                durationInDays = 3
            ),
            onBackClick = {},
            onRetry = {},
            onStartingPriceChange = {},
            onDescriptionChange = {},
            onDurationSelected = {},
            onStartDateTimeChange = { _, _ -> },
            onSaveChanges = {}
        )
    }
}
