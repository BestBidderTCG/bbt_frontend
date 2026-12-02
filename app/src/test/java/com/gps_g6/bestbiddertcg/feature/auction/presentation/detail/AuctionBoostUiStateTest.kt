package com.gps_g6.bestbiddertcg.feature.auction.presentation.detail

import com.gps_g6.bestbiddertcg.feature.auction.domain.model.AuctionStatus
import org.junit.Assert.*
import org.junit.Test

class AuctionBoostUiStateTest {
    @Test
    fun `only own active or upcoming unboosted auctions can be boosted`() {
        for (owner in listOf(false, true)) {
            for (status in AuctionStatus.entries) {
                for (boosted in listOf(false, true)) {
                    val state = AuctionDetailUiState(isOwner = owner, status = status, boosted = boosted)
                    assertEquals(owner && status != AuctionStatus.FINISHED && !boosted, state.canBoost)
                }
            }
        }
    }

    @Test
    fun `cannot boost while loading or showing detail error`() {
        val state = AuctionDetailUiState(isOwner = true)
        assertFalse(state.copy(isLoading = true).canBoost)
        assertFalse(state.copy(errorMessage = "Error").canBoost)
    }
}