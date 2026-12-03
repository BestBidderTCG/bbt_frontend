package com.gps_g6.bestbiddertcg.feature.card.presentation.create

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.gps_g6.bestbiddertcg.R
import com.gps_g6.bestbiddertcg.core.network.NetworkModule
import com.gps_g6.bestbiddertcg.core.ui.components.AppTopBar
import com.gps_g6.bestbiddertcg.core.ui.theme.AppCornerRadius
import com.gps_g6.bestbiddertcg.core.ui.theme.AppSpacing
import com.gps_g6.bestbiddertcg.core.ui.theme.Background
import com.gps_g6.bestbiddertcg.core.ui.theme.Error
import com.gps_g6.bestbiddertcg.core.ui.theme.Primary
import com.gps_g6.bestbiddertcg.core.ui.theme.Surface as AppSurface
import com.gps_g6.bestbiddertcg.core.ui.components.form.DropdownField
import com.gps_g6.bestbiddertcg.core.ui.components.form.FormCard
import com.gps_g6.bestbiddertcg.core.ui.components.form.FormInput
import com.gps_g6.bestbiddertcg.core.ui.components.form.SearchDropdownField
import com.gps_g6.bestbiddertcg.feature.card.domain.model.Card
import com.gps_g6.bestbiddertcg.feature.card.presentation.create.components.CardImagePicker
import com.gps_g6.bestbiddertcg.feature.card.domain.model.CardCategory
import com.gps_g6.bestbiddertcg.feature.card.domain.model.CardCollection
import com.gps_g6.bestbiddertcg.feature.card.domain.model.CardCondition
import kotlinx.coroutines.launch


@Composable
fun AddCardScreen(
    onBackClick: () -> Unit,
    isCreating: Boolean = false,
    errorMessage: String? = null,
    onCreateCard: (
        Uri,
        String,
        CardCategory,
        CardCollection?,
        String,
        CardCondition,
        String
    ) -> Unit = { _, _, _, _, _, _, _ -> },
    initialCard: Card? = null,
    onUpdateCard: (
        Uri?,
        String,
        CardCategory,
        CardCollection?,
        String,
        CardCondition,
        String
    ) -> Unit = { _, _, _, _, _, _, _ -> }
) {

    val isEditing = initialCard != null

    var selectedImageUri by rememberSaveable(initialCard?.id) {
        mutableStateOf<String?>(null)
    }
    var name by rememberSaveable(initialCard?.id) {
        mutableStateOf(initialCard?.name.orEmpty())
    }
    var number by rememberSaveable(initialCard?.id) {
        mutableStateOf(initialCard?.num?.toString().orEmpty())
    }
    var description by rememberSaveable(initialCard?.id) {
        mutableStateOf(initialCard?.description.orEmpty())
    }
    var selectedCategory by rememberSaveable(initialCard?.id) {
        mutableStateOf(initialCard?.category)
    }
    var selectedCondition by rememberSaveable(initialCard?.id) {
        mutableStateOf(initialCard?.state)
    }
    var selectedCollection by rememberSaveable(initialCard?.id) {
        mutableStateOf(initialCard?.collection)
    }
    var validationAttempted by rememberSaveable(initialCard?.id) {
        mutableStateOf(false)
    }

    val scope = rememberCoroutineScope()

    val imageRequester = remember { BringIntoViewRequester() }
    val nameRequester = remember { BringIntoViewRequester() }
    val categoryRequester = remember { BringIntoViewRequester() }
    val conditionRequester = remember { BringIntoViewRequester() }

    val imageError = validationAttempted &&
            selectedImageUri == null &&
            initialCard?.image.isNullOrBlank()
    val nameError = validationAttempted && name.isBlank()
    val categoryError = validationAttempted && selectedCategory == null
    val conditionError = validationAttempted && selectedCondition == null

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
    ) {
        AppTopBar(
            title = if (isEditing) "Editar carta" else "Añadir carta",
            applyTopInset = false,
            navigationIcon = R.drawable.ic_arrow_back,
            navigationDescription = "Volver",
            onNavigationClick = onBackClick
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(AppSpacing.l)
        ) {
            FormCard {
                Box(
                    modifier = Modifier.bringIntoViewRequester(imageRequester)
                ) {
                    CardImagePicker(
                        selectedImage = selectedImageUri?.let(Uri::parse),
                        onImageSelected = {
                            selectedImageUri = it?.toString()
                        },
                        isError = imageError,
                        existingImageUrl = initialCard?.image
                            ?.let(NetworkModule::resolveImageUrl)
                    )
                }

                if (imageError) {
                    Spacer(modifier = Modifier.height(AppSpacing.xs))

                    Text(
                        text = "Debes seleccionar una imagen.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Error
                    )
                }

                Spacer(Modifier.height(AppSpacing.l))

                Box(
                    modifier = Modifier.bringIntoViewRequester(nameRequester)
                ) {
                    FormInput(
                        label = "Nombre de la carta",
                        value = name,
                        onValueChange = { name = it },
                        placeholder = "Ej. Piplup",
                        isError = nameError,
                        errorMessage = "Introduce el nombre de la carta."
                    )
                }

                Box(
                    modifier = Modifier.bringIntoViewRequester(categoryRequester)
                ) {
                    CardOptionDropdown(
                        label = "Categoría",
                        placeholder = "Selecciona una categoría",
                        value = selectedCategory?.let { stringResource(it.labelRes) },
                        options = CardCategory.entries.toList(),
                        optionLabel = { stringResource(it.labelRes) },
                        onSelect = { category ->
                            if (category != null && selectedCategory != category) {
                                selectedCategory = category
                                selectedCollection = null
                            }
                        },
                        isError = categoryError,
                        errorMessage = "Selecciona una categoría."
                    )
                }

                CardCollectionDropdown(
                    category = selectedCategory,
                    selectedCollection = selectedCollection,
                    onSelect = { selectedCollection = it }
                )

                FormInput(
                    label = "Numeración (opcional)",
                    value = number,
                    onValueChange = { number = it },
                    placeholder = "Ej. 001"
                )

                Box(
                    modifier = Modifier.bringIntoViewRequester(conditionRequester)
                ) {
                    CardOptionDropdown(
                        label = "Estado de conservación",
                        placeholder = "Seleccionar estado",
                        value = selectedCondition?.let { stringResource(it.labelRes) },
                        options = CardCondition.entries.toList(),
                        optionLabel = { stringResource(it.labelRes) },
                        onSelect = { condition ->
                            if (condition != null) {
                                selectedCondition = condition
                            }
                        },
                        isError = conditionError,
                        errorMessage = "Selecciona un estado."
                    )
                }

                FormInput(
                    label = "Descripción de la carta (opcional)",
                    value = description,
                    onValueChange = { description = it },
                    placeholder = "Información adicional...",
                    multiline = true
                )
            }

            if (errorMessage != null) {
                Spacer(modifier = Modifier.height(AppSpacing.m))

                Text(
                    text = errorMessage,
                    style = MaterialTheme.typography.bodySmall,
                    color = Error
                )
            }
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = AppSurface,
            shadowElevation = 4.dp
        ) {
            Button(
                onClick = {
                    validationAttempted = true

                    val imageUri = selectedImageUri?.let(Uri::parse)
                    val category = selectedCategory
                    val condition = selectedCondition

                    val firstInvalidField = when {
                        imageUri == null && initialCard?.image.isNullOrBlank() -> imageRequester
                        name.isBlank() -> nameRequester
                        category == null -> categoryRequester
                        condition == null -> conditionRequester
                        else -> null
                    }

                    if (firstInvalidField != null) {
                        scope.launch {
                            withFrameNanos { }
                            firstInvalidField.bringIntoView()
                        }
                    } else if (category != null && condition != null) {
                        if (isEditing) {
                            onUpdateCard(
                                imageUri,
                                name,
                                category,
                                selectedCollection,
                                number,
                                condition,
                                description
                            )
                        } else if (imageUri != null) {
                            onCreateCard(
                                imageUri,
                                name,
                                category,
                                selectedCollection,
                                number,
                                condition,
                                description
                            )
                        }
                    }
                },
                enabled = !isCreating,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = AppSpacing.l, vertical = AppSpacing.m)
                    .height(48.dp),
                shape = RoundedCornerShape(AppCornerRadius.medium),
                colors = ButtonDefaults.buttonColors(containerColor = Primary)
            ) {
                Text(
                    text = when {
                        isCreating && isEditing -> "Guardando cambios..."
                        isCreating -> "Añadiendo carta..."
                        isEditing -> "Guardar cambios"
                        else -> "Añadir carta"
                    },
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.SemiBold
                    )
                )
            }
        }
    }
}

@Composable
internal fun <T> CardOptionDropdown(
    label: String,
    placeholder: String,
    value: String?,
    options: List<T>,
    optionLabel: @Composable (T) -> String,
    onSelect: (T?) -> Unit,
    isError: Boolean = false,
    errorMessage: String? = null,
    allowClear: Boolean = false
) {
    var expanded by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxWidth()) {
        DropdownField(
            label = label,
            placeholder = value ?: placeholder,
            onClick = { expanded = true },
            isError = isError,
            errorMessage = errorMessage,
            isSelected = value != null
        )

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.fillMaxWidth(0.90f)
        ) {
            if (allowClear && value != null) {
                DropdownMenuItem(
                    text = { Text("Ninguna categoría") },
                    onClick = {
                        onSelect(null)
                        expanded = false
                    }
                )
            }

            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(optionLabel(option)) },
                    onClick = {
                        onSelect(option)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
internal fun CardCollectionDropdown(
    category: CardCategory?,
    selectedCollection: CardCollection?,
    onSelect: (CardCollection?) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }

    val collections = category
        ?.let { CardCollection.forCategory(it) }
        .orEmpty()
        .map { it to stringResource(it.labelRes) }

    val filteredCollections = collections.filter { (_, label) ->
        label.contains(searchQuery, ignoreCase = true)
    }

    Box(modifier = Modifier.fillMaxWidth()) {
        SearchDropdownField(
            label = "Colección (opcional)",
            placeholder = when {
                category == null -> "Selecciona primero una categoría"
                selectedCollection != null ->
                    stringResource(selectedCollection.labelRes)
                else -> "Buscar colección..."
            },
            enabled = category != null,
            isSelected = selectedCollection != null,
            onClick = {
                searchQuery = ""
                expanded = true
            }
        )

        DropdownMenu(
            expanded = expanded && category != null,
            onDismissRequest = {
                expanded = false
                searchQuery = ""
            },
            modifier = Modifier.widthIn(min = 260.dp)
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Buscar colección...") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent
                )
            )

            if (selectedCollection != null) {
                DropdownMenuItem(
                    text = { Text("Ninguna colección") },
                    onClick = {
                        onSelect(null)
                        expanded = false
                        searchQuery = ""
                    }
                )
            }

            if (filteredCollections.isEmpty()) {
                DropdownMenuItem(
                    text = { Text("No se encontraron colecciones") },
                    enabled = false,
                    onClick = {}
                )
            } else {
                filteredCollections.forEach { (collection, label) ->
                    DropdownMenuItem(
                        text = { Text(label) },
                        onClick = {
                            onSelect(collection)
                            expanded = false
                            searchQuery = ""
                        }
                    )
                }
            }
        }
    }
}
