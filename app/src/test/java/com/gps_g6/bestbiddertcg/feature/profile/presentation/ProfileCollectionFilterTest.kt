package com.gps_g6.bestbiddertcg.feature.profile.presentation

import com.gps_g6.bestbiddertcg.feature.card.domain.model.CardCategory
import org.junit.Assert.*
import org.junit.Test

class ProfileCollectionFilterTest {
    private val cards = listOf(
        CollectionCardUiModel("1", "Charizard", category = CardCategory.POKEMON),
        CollectionCardUiModel("2", "Black Lotus", category = CardCategory.MAGIC),
        CollectionCardUiModel("3", "Jinx", category = CardCategory.RIFTBOUND),
        CollectionCardUiModel("4", "Charizard", category = CardCategory.POKEMON),
        CollectionCardUiModel("5", "Otra")
    )

    @Test fun `all preserves order and unknown categories`() {
        assertEquals(cards, cards.filterByCategory(null))
    }

    @Test fun `filters each category without removing duplicate names`() {
        assertEquals(listOf("1", "4"), cards.filterByCategory(CardCategory.POKEMON).map { it.id })
        assertEquals(listOf("2"), cards.filterByCategory(CardCategory.MAGIC).map { it.id })
        assertEquals(listOf("3"), cards.filterByCategory(CardCategory.RIFTBOUND).map { it.id })
    }

    @Test fun `category without matching cards is empty`() {
        assertTrue(cards.take(1).filterByCategory(CardCategory.MAGIC).isEmpty())
    }
}