package com.gps_g6.bestbiddertcg.feature.auction.data

import com.gps_g6.bestbiddertcg.feature.auction.data.remote.AuctionApi
import com.gps_g6.bestbiddertcg.feature.auction.data.remote.dto.AuctionSummaryDto
import com.gps_g6.bestbiddertcg.feature.auction.domain.model.AuctionSummary
import com.gps_g6.bestbiddertcg.feature.auction.domain.model.NotificationMode
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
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

    private fun favouriteDto(
        id: String,
        mode: NotificationMode
    ): AuctionSummaryDto {
        val json = """
        {
            "id": "$id",
            "cardName": "Charizard ex",
            "cardImage": "",
            "currentBid": 65.0,
            "remainingDays": 3,
            "cardState": "NEAR_MINT",
            "cardCategory": "Pokémon",
            "cardCollection": "Pokémon 151",
            "cardNumber": 6,
            "status": "IN_PROGRESS",
            "notificationMode": "${mode.name}"
        }
    """.trimIndent()

        return Json.decodeFromString<AuctionSummaryDto>(json)
    }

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

    @Test
    fun getFavourites_restoresModesAndPreservesOrder() = runTest {
        // Backend devuelve primero el favorito más reciente.
        coEvery { api.getFavourites() } returns listOf(
            favouriteDto("3", NotificationMode.ALL),
            favouriteDto("2", NotificationMode.NONE),
            favouriteDto("1", NotificationMode.BASIC)
        )

        repository.getFavourites()

        // La app muestra primero el favorito más antiguo.
        assertEquals(listOf("1", "2", "3"), ids())

        assertEquals(
            mapOf(
                "1" to NotificationMode.BASIC,
                "2" to NotificationMode.NONE,
                "3" to NotificationMode.ALL
            ),
            repository.favouriteNotificationModes.value
        )
    }

    @Test
    fun add_withBackendOk_storesNotificationMode() = runTest {
        repository.addFavoriteNotificationMode(
            auction("1"),
            NotificationMode.ALL
        )

        assertEquals(
            NotificationMode.ALL,
            repository.favouriteNotificationModes.value["1"]
        )

        coVerify(exactly = 1) {
            api.addFavorite("1", "ALL")
        }
    }

    @Test
    fun changeMode_withBackendOk_updatesMode() = runTest {
        repository.addFavoriteNotificationMode(
            auction("1"),
            NotificationMode.BASIC
        )

        repository.changeFavoriteNotificationMode(
            "1",
            NotificationMode.NONE
        )

        assertEquals(
            NotificationMode.NONE,
            repository.favouriteNotificationModes.value["1"]
        )

        coVerify(exactly = 1) {
            api.changeFavoriteNotificationMode("1", "NONE")
        }
    }

    @Test
    fun changeMode_whenBackendFails_keepsPreviousMode() = runTest {
        repository.addFavoriteNotificationMode(
            auction("1"),
            NotificationMode.BASIC
        )

        coEvery {
            api.changeFavoriteNotificationMode("1", "ALL")
        } throws RuntimeException("backend error")

        val result = runCatching {
            repository.changeFavoriteNotificationMode(
                "1",
                NotificationMode.ALL
            )
        }

        assertTrue(result.isFailure)

        assertEquals(
            NotificationMode.BASIC,
            repository.favouriteNotificationModes.value["1"]
        )
    }

    @Test
    fun remove_withBackendOk_removesNotificationMode() = runTest {
        repository.addFavoriteNotificationMode(
            auction("1"),
            NotificationMode.ALL
        )

        repository.removeFavorite("1")

        assertTrue(repository.favourites.value.isEmpty())
        assertTrue(repository.favouriteNotificationModes.value.isEmpty())
    }

    @Test
    fun remove_whenBackendFails_keepsNotificationMode() = runTest {
        repository.addFavoriteNotificationMode(
            auction("1"),
            NotificationMode.ALL
        )

        coEvery {
            api.removeFavorite("1")
        } throws RuntimeException("backend error")

        val result = runCatching {
            repository.removeFavorite("1")
        }

        assertTrue(result.isFailure)

        assertEquals(
            NotificationMode.ALL,
            repository.favouriteNotificationModes.value["1"]
        )
    }

}
