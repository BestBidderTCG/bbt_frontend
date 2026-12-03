package com.gps_g6.bestbiddertcg.feature.auction.presentation.create

import android.net.Uri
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.material3.TextButton
import com.gps_g6.bestbiddertcg.core.network.NetworkModule
import com.gps_g6.bestbiddertcg.feature.auction.presentation.update.components.AuctionCardReadOnly
import com.gps_g6.bestbiddertcg.R
import com.gps_g6.bestbiddertcg.core.ui.components.AppTopBar
import com.gps_g6.bestbiddertcg.feature.auction.presentation.create.components.CreateAuctionConfirmationDialog
import com.gps_g6.bestbiddertcg.core.ui.theme.AppCornerRadius
import com.gps_g6.bestbiddertcg.core.ui.theme.AppSpacing
import com.gps_g6.bestbiddertcg.core.ui.theme.Background
import com.gps_g6.bestbiddertcg.core.ui.theme.BestBidderTCGTheme
import com.gps_g6.bestbiddertcg.core.ui.theme.Error as ErrorColor
import com.gps_g6.bestbiddertcg.core.ui.theme.Primary
import com.gps_g6.bestbiddertcg.core.ui.theme.PrimaryLight
import com.gps_g6.bestbiddertcg.core.ui.theme.Surface as AppSurface
import com.gps_g6.bestbiddertcg.core.ui.theme.TextPrimary
import com.gps_g6.bestbiddertcg.core.ui.theme.TextSecondary
import com.gps_g6.bestbiddertcg.feature.auction.presentation.create.components.CardPickerBottomSheet
import com.gps_g6.bestbiddertcg.feature.auction.presentation.create.components.DurationSelector
import com.gps_g6.bestbiddertcg.feature.auction.presentation.create.components.EstimatedEndDate
import com.gps_g6.bestbiddertcg.core.ui.components.form.FormCard
import com.gps_g6.bestbiddertcg.core.ui.components.form.FormInput
import com.gps_g6.bestbiddertcg.core.ui.components.form.SectionTitle
import com.gps_g6.bestbiddertcg.feature.auction.presentation.create.components.SelectedAuctionCard
import com.gps_g6.bestbiddertcg.feature.auction.presentation.create.components.SelectionPlaceholder
import com.gps_g6.bestbiddertcg.feature.auction.presentation.create.components.StartDatePickerDialog
import com.gps_g6.bestbiddertcg.feature.auction.presentation.create.components.StartTimePickerDialog
import com.gps_g6.bestbiddertcg.feature.card.domain.model.CardCategory
import com.gps_g6.bestbiddertcg.feature.card.domain.model.CardCollection
import com.gps_g6.bestbiddertcg.feature.card.domain.model.CardCondition
import com.gps_g6.bestbiddertcg.feature.card.domain.model.CardSummary
import com.gps_g6.bestbiddertcg.feature.card.presentation.create.CardCollectionDropdown
import com.gps_g6.bestbiddertcg.feature.card.presentation.create.CardOptionDropdown
import com.gps_g6.bestbiddertcg.feature.card.presentation.create.components.CardImagePicker
import java.time.Instant
import java.time.LocalTime
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private val dateTimeFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy, HH'h'mm")

/**
 * Pantalla de creacion de subastas.
 */
@Composable
fun CreateAuctionScreen(
    uiState: CreateAuctionUiState,
    onBackClick: () -> Unit,
    onLoadCards: () -> Unit,
    onCardSelected: (CardSummary) -> Unit,
    onStartingPriceChange: (String) -> Unit,
    onDescriptionChange: (String) -> Unit,
    onDurationSelected: (Int) -> Unit,
    onStartDateTimeChange: (LocalDate, LocalTime) -> Unit,
    onCreateAuction: (NewAuctionCardInput?) -> Unit,
    onShowError: (String) -> Unit
) {

    var selectedMode by rememberSaveable {
        mutableStateOf("collection")
    }

    var selectedImageUri by rememberSaveable {
        mutableStateOf<String?>(null)
    }

    var cardName by rememberSaveable {
        mutableStateOf("")
    }

    var cardNumber by rememberSaveable {
        mutableStateOf("")
    }

    var cardDescription by rememberSaveable {
        mutableStateOf("")
    }

    var selectedCategory by remember {
        mutableStateOf<CardCategory?>(null)
    }

    var selectedCollection by remember {
        mutableStateOf<CardCollection?>(null)
    }

    var selectedCondition by remember {
        mutableStateOf<CardCondition?>(null)
    }

    var cardValidationAttempted by rememberSaveable {
        mutableStateOf(false)
    }

    var showConfirmation by rememberSaveable {
        mutableStateOf(false)
    }

    // Selector de fecha y hora (primero fecha, luego hora).
    var showDatePicker by remember { mutableStateOf(false) }
    var showCardPicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }
    var pickedDate by remember { mutableStateOf<LocalDate?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
    ) {

        AppTopBar(
            title = stringResource(R.string.create_auction_title),
            applyTopInset = false,
            navigationIcon = R.drawable.ic_arrow_back,
            navigationDescription = stringResource(R.string.common_back),
            onNavigationClick = onBackClick
        )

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

            // Card selection
            FormCard {

                SectionTitle("Carta a subastar")

                Spacer(modifier = Modifier.height(AppSpacing.m))

                val isCardLocked = uiState.lockedCardId != null

                // Mode selector (oculto si la carta viene fijada desde su detalle)
                if (!isCardLocked) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .background(
                                Background,
                                RoundedCornerShape(AppCornerRadius.medium)
                            )
                            .padding(AppSpacing.s),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AuctionModeTab(
                            text = "Mi colección",
                            selected = selectedMode == "collection",
                            modifier = Modifier.weight(1f)
                        ) {
                            if (uiState.savedNewCardId == null) {
                                selectedMode = "collection"
                            }
                        }

                        AuctionModeTab(
                            text = "Nueva carta",
                            selected = selectedMode == "new",
                            modifier = Modifier.weight(1f)
                        ) {
                            if (uiState.savedNewCardId == null) {
                                selectedMode = "new"
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(AppSpacing.l))
                }

                if (isCardLocked) {

                    val lockedCard = uiState.selectedCard
                    val lockedCardError = uiState.cardsError

                    when {
                        lockedCard != null -> {
                            AuctionCardReadOnly(
                                cardName = lockedCard.name,
                                cardImage = NetworkModule.resolveImageUrl(
                                    lockedCard.image
                                ),
                                cardCategory = lockedCard.category
                            )
                        }

                        uiState.isLoadingCards -> {
                            Box(
                                modifier = Modifier.fillMaxWidth(),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(color = Primary)
                            }
                        }

                        else -> {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = lockedCardError
                                        ?: "No se ha podido cargar la carta.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = ErrorColor
                                )

                                TextButton(onClick = onLoadCards) {
                                    Text("Reintentar")
                                }
                            }
                        }
                    }

                } else if (selectedMode == "collection") {

                    val selectedCard = uiState.selectedCard

                    if (selectedCard == null) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(AppCornerRadius.medium))
                                .clickable {
                                    onLoadCards()
                                    showCardPicker = true
                                }
                        ) {
                            SelectionPlaceholder(
                                icon = R.drawable.ic_grid,
                                title = "Seleccionar de mi colección",
                                description = "Elige una carta que ya tengas registrada"
                            )
                        }
                    } else {
                        SelectedAuctionCard(
                            card = selectedCard,
                            onClick = {
                                onLoadCards()
                                showCardPicker = true
                            }
                        )
                    }

                } else if (uiState.savedNewCardId != null) {

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Background,
                                RoundedCornerShape(AppCornerRadius.medium)
                            )
                            .padding(AppSpacing.l),
                        verticalArrangement = Arrangement.spacedBy(AppSpacing.s)
                    ) {
                        Text(
                            text = "Carta registrada correctamente",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = TextPrimary
                        )

                        Text(
                            text = cardName,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary
                        )

                        Text(
                            text = "La carta ya se ha añadido a tu colección. " +
                                    "Puedes revisar los datos de la subasta y " +
                                    "reintentar su creación sin duplicar la carta.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }

                } else {

                    CardImagePicker(
                        selectedImage = selectedImageUri?.let(Uri::parse),
                        onImageSelected = { uri ->
                            selectedImageUri = uri?.toString()
                        },
                        isError = cardValidationAttempted &&
                                selectedImageUri == null
                    )

                    if (cardValidationAttempted && selectedImageUri == null) {
                        Spacer(modifier = Modifier.height(AppSpacing.xs))

                        Text(
                            text = "Debes seleccionar una imagen.",
                            style = MaterialTheme.typography.bodySmall,
                            color = ErrorColor
                        )
                    }

                    Spacer(modifier = Modifier.height(AppSpacing.l))

                    FormInput(
                        label = "Nombre de la carta",
                        value = cardName,
                        onValueChange = { cardName = it },
                        placeholder = "Ej. Piplup",
                        isError = cardValidationAttempted && cardName.isBlank(),
                        errorMessage = "Introduce el nombre de la carta."
                    )

                    CardOptionDropdown(
                        label = "Categoría",
                        placeholder = "Selecciona una categoría",
                        value = selectedCategory?.let {
                            stringResource(it.labelRes)
                        },
                        options = CardCategory.entries.toList(),
                        optionLabel = { stringResource(it.labelRes) },
                        onSelect = { category ->
                            if (category != selectedCategory) {
                                selectedCategory = category
                                selectedCollection = null
                            }
                        },
                        isError = cardValidationAttempted &&
                                selectedCategory == null,
                        errorMessage = "Selecciona una categoría."
                    )

                    CardCollectionDropdown(
                        category = selectedCategory,
                        selectedCollection = selectedCollection,
                        onSelect = { selectedCollection = it }
                    )

                    FormInput(
                        label = "Numeración (opcional)",
                        value = cardNumber,
                        onValueChange = { cardNumber = it },
                        placeholder = "Ej. 001",
                        isError = cardValidationAttempted &&
                                cardNumber.isNotBlank() &&
                                cardNumber.trim().toIntOrNull() == null,
                        errorMessage = "Introduce un número entero válido."
                    )

                    CardOptionDropdown(
                        label = "Estado de conservación",
                        placeholder = "Seleccionar estado",
                        value = selectedCondition?.let {
                            stringResource(it.labelRes)
                        },
                        options = CardCondition.entries.toList(),
                        optionLabel = { stringResource(it.labelRes) },
                        onSelect = { condition ->
                            selectedCondition = condition
                        },
                        isError = cardValidationAttempted &&
                                selectedCondition == null,
                        errorMessage = "Selecciona un estado."
                    )

                    FormInput(
                        label = "Descripción de la carta (opcional)",
                        value = cardDescription,
                        onValueChange = { cardDescription = it },
                        placeholder = "Información adicional...",
                        multiline = true
                    )
                }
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
                    onClick = {
                        if (selectedMode == "collection") {
                            if (uiState.selectedCard == null) {
                                onShowError("Selecciona una carta.")
                                return@Button
                            }

                            val available = uiState.cards.any { card ->
                                card.id == uiState.selectedCard.id && !card.inAuction
                            }

                            if (!available) {
                                onShowError(
                                    "La carta seleccionada ya no está disponible para subastar."
                                )
                                return@Button
                            }
                        } else {
                            cardValidationAttempted = true

                            when {
                                selectedImageUri == null -> {
                                    onShowError("Debes seleccionar una imagen.")
                                    return@Button
                                }

                                cardName.isBlank() -> {
                                    onShowError("Introduce el nombre de la carta.")
                                    return@Button
                                }

                                selectedCategory == null -> {
                                    onShowError("Selecciona una categoría.")
                                    return@Button
                                }

                                selectedCondition == null -> {
                                    onShowError("Selecciona el estado de conservación.")
                                    return@Button
                                }

                                cardNumber.isNotBlank() &&
                                        cardNumber.trim().toIntOrNull() == null -> {
                                    onShowError("Introduce una numeración válida.")
                                    return@Button
                                }
                            }
                        }

                        val price = uiState.startingPrice
                            .replace(',', '.')
                            .toDoubleOrNull()

                        if (price == null || !price.isFinite() || price <= 0.0) {
                            onShowError("Introduce un precio inicial válido.")
                            return@Button
                        }

                        val startInstant = uiState.startDateTime
                            .atZone(ZoneId.systemDefault())
                            .toInstant()

                        if (startInstant.isBefore(Instant.now())) {
                            onShowError("La fecha de inicio ya ha pasado. Elige otra.")
                            return@Button
                        }

                        showConfirmation = true
                    },
                    enabled = !uiState.isCreating,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(60.dp),
                    shape = RoundedCornerShape(AppCornerRadius.medium),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Primary,
                        contentColor = AppSurface
                    )
                ) {
                    if (uiState.isCreating) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            color = AppSurface,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text(
                            text = "Crear subasta",
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontWeight = FontWeight.SemiBold
                            )
                        )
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

    if (showCardPicker) {
        CardPickerBottomSheet(
            cards = uiState.cards,
            selectedCardId = uiState.selectedCard?.id,
            isLoading = uiState.isLoadingCards,
            errorMessage = uiState.cardsError,
            onConfirm = { card ->
                onCardSelected(card)
                showCardPicker = false
            },
            onRetry = onLoadCards,
            onDismiss = {
                showCardPicker = false
            }
        )
    }

    if (showConfirmation) {
        val newCard = if (selectedMode == "new") {
            NewAuctionCardInput(
                imageUri = selectedImageUri,
                name = cardName,
                category = selectedCategory,
                collection = selectedCollection,
                number = cardNumber,
                condition = selectedCondition,
                description = cardDescription
            )
        } else {
            null
        }

        val cardNameForConfirmation = newCard?.name
            ?: uiState.selectedCard?.name.orEmpty()

        val price = uiState.startingPrice
            .replace(',', '.')
            .toDoubleOrNull() ?: 0.0

        val formattedPrice = String.format(
            Locale.forLanguageTag("es-ES"),
            "%.2f €",
            price
        )

        CreateAuctionConfirmationDialog(
            cardName = cardNameForConfirmation,
            price = formattedPrice,
            startDate = dateTimeFormatter.format(uiState.startDateTime),
            durationInDays = uiState.durationInDays,
            isCreating = uiState.isCreating,
            errorMessage = uiState.errorMessage,
            onConfirm = {
                onCreateAuction(newCard)
            },
            onDismiss = {
                if (!uiState.isCreating) {
                    showConfirmation = false
                }
            }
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

/**
 * Pestaña de seleccion del modo de carta.
 */
@Composable
private fun AuctionModeTab(
    text: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxHeight()
            .background(
                if (selected) {
                    PrimaryLight
                } else {
                    Color.Transparent
                },
                RoundedCornerShape(AppCornerRadius.small)
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyLarge.copy(
                fontWeight = if (selected) {
                    FontWeight.SemiBold
                } else {
                    FontWeight.Normal
                }
            ),
            color = if (selected) Primary else TextSecondary
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun CreateAuctionScreenPreview() {
    BestBidderTCGTheme {
        CreateAuctionScreen(
            uiState = CreateAuctionSampleData.uiState,
            onBackClick = {},
            onLoadCards = {},
            onCardSelected = {},
            onStartingPriceChange = {},
            onDescriptionChange = {},
            onDurationSelected = {},
            onStartDateTimeChange = { _, _ -> },
            onCreateAuction = { _ -> },
            onShowError = {}
        )
    }
}