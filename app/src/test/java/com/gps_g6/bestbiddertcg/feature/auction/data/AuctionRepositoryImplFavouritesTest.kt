package com.gps_g6.bestbiddertcg.feature.auction.data

import com.gps_g6.bestbiddertcg.feature.auction.data.remote.AuctionApi
import com.gps_g6.bestbiddertcg.feature.auction.domain.model.AuctionSummary
import com.gps_g6.bestbiddertcg.feature.auction.domain.model.NotificationMode
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Tests de la lista de favoritos en memoria del repositorio.
 * La API es un mock "relaxed": responde OK a todo salvo que el test diga lo contrario.
 */
class AuctionRepositoryImplFavouritesTest {

    private val api = mockk<AuctionApi>(relaxed = true)
    private val repository = AuctionRepositoryImpl(api)

    // Solo necesitamos el id de la subasta.
    private fun auction(auctionId: String): AuctionSummary =
        mockk { every { id } returns auctionId }

    private fun ids() = repository.favourites.value.map { it.id }

    @Test
    fun add_withBackendOk_addsAuctionToList() = runTest {
        repository.addFavoriteNotificationMode(auction("1"), NotificationMode.BASIC)

        assertEquals(listOf("1"), ids())
    }

    @Test
    fun add_keepsInsertionOrder_newOnesGoLast() = runTest {
        repository.addFavoriteNotificationMode(auction("1"), NotificationMode.BASIC)
        repository.addFavoriteNotificationMode(auction("2"), NotificationMode.BASIC)

        assertEquals(listOf("1", "2"), ids())
    }

    @Test
    fun add_sameAuctionTwice_noDuplicates() = runTest {
        repository.addFavoriteNotificationMode(auction("1"), NotificationMode.BASIC)
        repository.addFavoriteNotificationMode(auction("1"), NotificationMode.BASIC)

        assertEquals(listOf("1"), ids())
    }

    @Test
    fun add_whenBackendFails_listUnchangedAndErrorPropagates() = runTest {
        coEvery { api.addFavorite(any(), any()) } throws RuntimeException("backend error")

        val result = runCatching {
            repository.addFavoriteNotificationMode(auction("1"), NotificationMode.BASIC)
        }

        assertTrue(result.isFailure)
        assertTrue(ids().isEmpty())
    }

    @Test
    fun remove_withBackendOk_removesAuctionFromList() = runTest {
        repository.addFavoriteNotificationMode(auction("1"), NotificationMode.BASIC)
        repository.addFavoriteNotificationMode(auction("2"), NotificationMode.BASIC)

        repository.removeFavorite("1")

        assertEquals(listOf("2"), ids())
    }

    @Test
    fun remove_whenBackendFails_keepsAuctionAndErrorPropagates() = runTest {
        repository.addFavoriteNotificationMode(auction("1"), NotificationMode.BASIC)
        coEvery { api.removeFavorite(any()) } throws RuntimeException("backend error")

        val result = runCatching { repository.removeFavorite("1") }

        assertTrue(result.isFailure)
        assertEquals(listOf("1"), ids())
    }
}
