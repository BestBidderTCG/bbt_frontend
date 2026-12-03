package com.gps_g6.bestbiddertcg.feature.favorites.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.gps_g6.bestbiddertcg.R
import com.gps_g6.bestbiddertcg.core.ui.components.EmptyState as SharedEmptyState
import com.gps_g6.bestbiddertcg.core.ui.theme.AppSpacing
import com.gps_g6.bestbiddertcg.core.ui.theme.Background
import com.gps_g6.bestbiddertcg.core.ui.theme.BestBidderTCGTheme
import com.gps_g6.bestbiddertcg.core.ui.theme.Border
import com.gps_g6.bestbiddertcg.core.ui.theme.Primary
import com.gps_g6.bestbiddertcg.core.ui.theme.PrimaryLight
import com.gps_g6.bestbiddertcg.core.ui.theme.Surface as AppSurface
import com.gps_g6.bestbiddertcg.core.ui.theme.TextPrimary
import com.gps_g6.bestbiddertcg.core.ui.theme.TextSecondary
import com.gps_g6.bestbiddertcg.feature.auction.domain.model.AuctionSummary
import com.gps_g6.bestbiddertcg.feature.auction.domain.model.NotificationMode
import com.gps_g6.bestbiddertcg.feature.auction.presentation.components.AuctionItem
import com.gps_g6.bestbiddertcg.feature.card.domain.model.CardCategory
import com.gps_g6.bestbiddertcg.feature.explore.presentation.components.AuctionFilterOptions
import com.gps_g6.bestbiddertcg.feature.explore.presentation.components.AuctionFilterSheet
import com.gps_g6.bestbiddertcg.feature.favorites.presentation.components.AuctionNotificationDialog

/**
 * Pantalla de favoritos de la aplicacion.
 */
@Composable
fun FavoritesScreen(
    viewModel: FavoritesViewModel,
    onAuctionClick: (AuctionSummary) -> Unit = {},
    onExploreClick: () -> Unit = {}
) {
    val auctions by viewModel.auctions.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var filterOptions by remember { mutableStateOf(AuctionFilterOptions()) }
    var showFilterSheet by remember { mutableStateOf(false) }
    val selectedCategory by viewModel.selectedCategory.collectAsState()
    val hasFavorites by viewModel.hasFavorites.collectAsState()
    val notificationModes by viewModel.notificationModes.collectAsState()

    // Subasta cuyo cuadro de notificaciones está abierto (null = cerrado).
    var notificationTarget by remember { mutableStateOf<AuctionSummary?>(null) }

    FavoriteContent(
        auctions = auctions,
        hasFavorites = hasFavorites,
        isLoading = isLoading,
        error = error,
        searchQuery = searchQuery,
        onSearchQueryChange = { query -> searchQuery = query },
        onFiltersClick = { showFilterSheet = true },
        onClearFilters = {
            searchQuery = ""
            filterOptions = AuctionFilterOptions(endingWithinDays = null)
            viewModel.onCategorySelected(null)   // antes: selectedCategory = null
        },
        selectedCategory = selectedCategory,
        onCategorySelected = viewModel::onCategorySelected,
        onAuctionClick = onAuctionClick,
        onExploreClick = onExploreClick,
        notificationModes = notificationModes,
        onBellClick = { auction -> notificationTarget = auction },
        // En favoritos todas las subastas son favoritas: el corazón la quita.
        onHeartClick = { auction -> viewModel.onHeartClick(auction.id) }
    )

    if (showFilterSheet) {
        AuctionFilterSheet(
            initialFilters = filterOptions,
            onDismiss = { showFilterSheet = false },
            onApply = { options ->
                filterOptions = options
                showFilterSheet = false
            }
        )
    }

    notificationTarget?.let { auction ->
        AuctionNotificationDialog(
            cardName = auction.cardName,
            selected = notificationModes[auction.id.toString()] ?: NotificationMode.DEFAULT,
            onDismiss = { notificationTarget = null },
            onSave = { mode ->
                viewModel.updateNotificationMode(auction.id, mode)
                notificationTarget = null
            }
        )
    }
}


/**
 * Filtros de categorias de cartas.
 */
@Composable
private fun CardCategoryFilters(
    selectedCategory: CardCategory?,
    onCategorySelected: (CardCategory?) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.s),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val categories = listOf<CardCategory?>(null) + CardCategory.entries

        categories.forEach { category ->
            val isSelected = category == selectedCategory

            Surface(
                onClick = { onCategorySelected(category) },
                shape = RoundedCornerShape(50),
                color = if (isSelected) PrimaryLight else AppSurface,
                border = BorderStroke(
                    1.dp,
                    if (isSelected) PrimaryLight else Border
                )
            ) {
                Text(
                    text = category?.let { stringResource(it.labelRes) } ?: "Todas",
                    modifier = Modifier.padding(
                        horizontal = AppSpacing.m,
                        vertical = AppSpacing.s
                    ),
                    style = MaterialTheme.typography.labelMedium,
                    color = if (isSelected) Primary else TextPrimary
                )
            }
        }
    }
}

/**
 * Estado vacio. Se usa tanto cuando no hay ningún favorito como cuando
 * no hay favoritos en la categoría elegida; en ambos casos el botón lleva a Explorar.
 */
@Composable
private fun EmptyState(
    title: String,
    description: String,
    onExploreClick: () -> Unit
) {
    SharedEmptyState(
        title = title,
        textAlign = TextAlign.Center,
        description = description,
        actionLabel = stringResource(R.string.favorites_empty_action),
        onAction = onExploreClick,
        icon = {
            Image(
                painter = painterResource(R.drawable.ic_favorites_x),
                contentDescription = null,
                modifier = Modifier.size(75.dp)
            )
        }
    )
}

/**
 * Contenido de la pantalla de favoritos.
 */
@Composable
private fun FavoriteContent(
    auctions: List<AuctionSummary>,
    hasFavorites: Boolean,
    isLoading: Boolean,
    error: String?,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onFiltersClick: () -> Unit,
    onClearFilters: () -> Unit,
    selectedCategory: CardCategory?,
    onCategorySelected: (CardCategory?) -> Unit,
    onAuctionClick: (AuctionSummary) -> Unit,
    onExploreClick: () -> Unit,
    notificationModes: Map<String, NotificationMode>,
    onBellClick: (AuctionSummary) -> Unit,
    onHeartClick: (AuctionSummary) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = AppSpacing.l)
        ) {

            Spacer(modifier = Modifier.height(AppSpacing.m))

            // Sin ningún favorito no hay nada que filtrar: no se muestran categorías.
            if (hasFavorites) {
                CardCategoryFilters(
                    selectedCategory = selectedCategory,
                    onCategorySelected = onCategorySelected
                )

                Spacer(modifier = Modifier.height(AppSpacing.l))
            }

            SectionHeader()
            Spacer(modifier = Modifier.height(AppSpacing.xxl))

            when {
                // Muestra el estado de carga
                isLoading -> {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                }

                // Muestra el estado de error
                error != null -> {
                    Text(
                        text = error,
                        color = TextSecondary,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                // Hay favoritos, pero ninguno en la categoría elegida
                auctions.isEmpty() && hasFavorites -> {
                    EmptyState(
                        title = stringResource(R.string.favorites_empty_category_title),
                        description = stringResource(
                            R.string.favorites_empty_category_description,
                            selectedCategory?.let { stringResource(it.labelRes) }.orEmpty()
                        ),
                        onExploreClick = onExploreClick
                    )
                }

                // No hay ningún favorito
                auctions.isEmpty() -> {
                    EmptyState(
                        title = stringResource(R.string.favorites_empty_title),
                        description = stringResource(R.string.favorites_empty_description),
                        onExploreClick = onExploreClick
                    )
                }

                // Muestra las subastas favoritas
                else -> {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(AppSpacing.m),
                        verticalArrangement = Arrangement.spacedBy(AppSpacing.m)
                    ) {
                        items(
                            items = auctions,
                            key = { auction -> auction.id }
                        ) { auction ->
                            val mode = notificationModes[auction.id.toString()]
                                ?: NotificationMode.DEFAULT

                            AuctionItem(
                                cardName = auction.cardName,
                                cardImage = auction.cardImage,
                                currentBid = auction.currentBid,
                                boosted = auction.boosted,
                                remainingTime = formatRemainingDays(auction.remainingDays),
                                onClick = { onAuctionClick(auction) },
                                bellIconRes = when (mode) {
                                    NotificationMode.NONE -> R.drawable.ic_bell_none
                                    NotificationMode.BASIC -> R.drawable.ic_bell
                                    NotificationMode.ALL -> R.drawable.ic_bell_all
                                },
                                onBellClick = { onBellClick(auction) },
                                onHeartClick = { onHeartClick(auction) }
                            )
                        }
                    }
                }
            }
        }
    }
}

// Da formato a los días que faltan para que termine la subasta.
private fun formatRemainingDays(days: Int): String = when {
    days <= 0 -> "Finalizada"
    days == 1 -> "1 día"
    else -> "$days días"
}

/**
 * Vista previa de la pantalla de favoritos.
 */
@Preview(showBackground = true)
@Composable
private fun FavoritesScreenPreview() {
    BestBidderTCGTheme {
        FavoriteContent(
            auctions = emptyList(),
            hasFavorites = false,
            isLoading = false,
            error = null,
            searchQuery = "",
            onSearchQueryChange = {},
            onFiltersClick = {},
            onClearFilters = {},
            selectedCategory = null,
            onCategorySelected = {},
            onAuctionClick = {},
            onExploreClick = {},
            notificationModes = emptyMap(),
            onBellClick = {},
            onHeartClick = {}
        )
    }
}

@Preview(name = "Favoritos - categoría vacía", showBackground = true)
@Composable
private fun FavoritesCategoryEmptyPreview() {
    BestBidderTCGTheme {
        FavoriteContent(
            auctions = emptyList(),
            hasFavorites = true,
            isLoading = false,
            error = null,
            searchQuery = "",
            onSearchQueryChange = {},
            onFiltersClick = {},
            onClearFilters = {},
            selectedCategory = CardCategory.MAGIC,
            onCategorySelected = {},
            onAuctionClick = {},
            onExploreClick = {},
            notificationModes = emptyMap(),
            onBellClick = {},
            onHeartClick = {}
        )
    }
}

/**
 * Encabezado de seccion en la pantalla explore.
 */
@Composable
private fun SectionHeader(
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "Subastas Favoritas",
            style = MaterialTheme.typography.headlineMedium,
            color = TextPrimary
        )


    }
}