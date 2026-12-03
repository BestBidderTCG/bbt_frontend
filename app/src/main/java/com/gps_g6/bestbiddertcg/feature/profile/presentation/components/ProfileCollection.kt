package com.gps_g6.bestbiddertcg.feature.profile.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.Image
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.gps_g6.bestbiddertcg.core.ui.theme.*
import com.gps_g6.bestbiddertcg.core.network.NetworkModule
import com.gps_g6.bestbiddertcg.feature.card.domain.model.CardCategory
import com.gps_g6.bestbiddertcg.feature.profile.presentation.CollectionCardUiModel
import com.gps_g6.bestbiddertcg.feature.profile.presentation.filterByCategory
import com.gps_g6.bestbiddertcg.feature.profile.presentation.ProfileSampleData
import com.gps_g6.bestbiddertcg.R
import com.gps_g6.bestbiddertcg.core.ui.components.RemoteCardImage


@Composable
fun ProfileCollection(
    cards: List<CollectionCardUiModel>,
    modifier: Modifier = Modifier,
    onCardClick: (CollectionCardUiModel) -> Unit = {},
    onAddCardClick: () -> Unit = {}
) {
    var selectedCategory by rememberSaveable { mutableStateOf<CardCategory?>(null) }
    val visibleCards = cards.filterByCategory(selectedCategory)

    if (cards.isEmpty()) {
        ProfileEmptyState(
            modifier = modifier,
            iconRes = R.drawable.ic_collection_none,
            title = stringResource(R.string.profile_empty_collection_title),
            description = stringResource(R.string.profile_empty_collection_description),
            actionLabel = stringResource(R.string.profile_empty_collection_action),
            onActionClick = onAddCardClick
        )
        return
    }

    Column(modifier = modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = AppSpacing.l),
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.s),
            verticalAlignment = Alignment.CenterVertically
        ) {
            listOf(null, CardCategory.POKEMON, CardCategory.MAGIC, CardCategory.RIFTBOUND).forEach { category ->
                FilterChip(
                    selected = selectedCategory == category,
                    onClick = { selectedCategory = category },
                    label = {
                        Text(stringResource(category?.labelRes ?: R.string.profile_collection_all))
                    },
                    shape = RoundedCornerShape(50),
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        labelColor = TextPrimary,
                        selectedContainerColor = PrimaryLight,
                        selectedLabelColor = Primary
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = selectedCategory == category,
                        borderColor = Border,
                        selectedBorderColor = Primary
                    )
                )
            }
        }

        if (visibleCards.isEmpty()) {
            val categoryName = stringResource(
                requireNotNull(selectedCategory).labelRes
            )

            ProfileEmptyState(
                modifier = Modifier.weight(1f),
                iconRes = R.drawable.ic_search_x,
                title = stringResource(R.string.profile_empty_category_title),
                description = stringResource(
                    R.string.profile_empty_category_description,
                    categoryName
                ),
                actionLabel = stringResource(R.string.profile_empty_collection_action),
                onActionClick = onAddCardClick
            )
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                modifier = Modifier.fillMaxWidth().weight(1f),
                contentPadding = PaddingValues(
                    horizontal = AppSpacing.l,
                    vertical = AppSpacing.m
                ),
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.s),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.s)
            ) {
                items(items = visibleCards, key = { it.id }) { card ->
                    CollectionCard(card = card, onClick = { onCardClick(card) })
                }
            }
        }
    }
}

@Composable
private fun CollectionCard(
    card: CollectionCardUiModel,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(0.72f),
        shape = RoundedCornerShape(AppCornerRadius.small),
        color = PrimaryLight,
        border = BorderStroke(1.dp, Border)
    ) {
        RemoteCardImage(
            imageUrl = card.imageUrl,
            contentDescription = card.name,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Fit
        )
    }
}

@Preview(showBackground =  true, heightDp = 600)
@Composable
private fun ProfileCollectionPreview() {
    BestBidderTCGTheme {
        ProfileCollection(
            cards = ProfileSampleData.profile.collection
        )
    }
}