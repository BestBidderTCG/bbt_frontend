package com.gps_g6.bestbiddertcg.feature.card.data

import com.gps_g6.bestbiddertcg.feature.auction.domain.model.AuctionStatus
import com.gps_g6.bestbiddertcg.feature.card.data.remote.CardApi
import com.gps_g6.bestbiddertcg.feature.card.data.remote.dto.CardAuctionDto
import com.gps_g6.bestbiddertcg.feature.card.data.remote.dto.CardDto
import com.gps_g6.bestbiddertcg.feature.card.data.remote.dto.CardSummaryDto
import com.gps_g6.bestbiddertcg.feature.card.domain.model.CardCategory
import com.gps_g6.bestbiddertcg.feature.card.domain.model.CardCollection
import com.gps_g6.bestbiddertcg.feature.card.domain.model.CardCondition
import com.gps_g6.bestbiddertcg.feature.card.domain.model.CardImageUpload
import com.gps_g6.bestbiddertcg.feature.card.domain.model.CreateCard
import com.gps_g6.bestbiddertcg.feature.card.domain.model.UpdateCard
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okio.Buffer
import org.junit.Assert.*
import org.junit.Test
import java.io.IOException

class CardRepositoryImplTest {

    private val api = mockk<CardApi>()
    private val repository = CardRepositoryImpl(api)

    @Test
    fun `getMyCards maps API response to card summaries`() = runBlocking {
        coEvery { api.getMyCards() } returns listOf(
            CardSummaryDto(
                id = "card-1",
                name = "Piplup",
                image = "/uploads/piplup.jpg",
                category = "Pokémon",
                inAuction = false
            ),
            CardSummaryDto(
                id = "card-2",
                name = "Mox Diamond",
                image = "/uploads/mox.jpg",
                category = "Magic",
                inAuction = true
            )
        )

        val result = repository.getMyCards()

        assertEquals(2, result.size)

        assertEquals("card-1", result[0].id)
        assertEquals("Piplup", result[0].name)
        assertEquals("/uploads/piplup.jpg", result[0].image)
        assertEquals(CardCategory.POKEMON, result[0].category)
        assertFalse(result[0].inAuction)

        assertEquals("card-2", result[1].id)
        assertEquals("Mox Diamond", result[1].name)
        assertEquals(CardCategory.MAGIC, result[1].category)
        assertTrue(result[1].inAuction)

        coVerify(exactly = 1) {
            api.getMyCards()
        }
    }

    @Test
    fun `getMyCards returns empty collection`() = runBlocking {
        coEvery { api.getMyCards() } returns emptyList()

        val result = repository.getMyCards()

        assertTrue(result.isEmpty())

        coVerify(exactly = 1) {
            api.getMyCards()
        }
    }

    @Test
    fun `getMyCards propagates network errors`() = runBlocking {
        coEvery {
            api.getMyCards()
        } throws IOException("Connection failed")

        try {
            repository.getMyCards()
            fail("Expected IOException")
        } catch (_: IOException) {
            // El ViewModel gestiona los errores de red
        }

        coVerify(exactly = 1) {
            api.getMyCards()
        }
    }

    @Test
    fun `getCardDetails maps full card correctly`() = runBlocking {
        coEvery {
            api.getCardDetails("card-1")
        } returns CardDto(
            id = "card-1",
            ownerId = "user-1",
            name = "Piplup",
            image = "/uploads/piplup.jpg",
            category = "Pokémon",
            collection = "Surging Sparks",
            num = 393,
            state = "GOOD",
            description = "Carta de prueba",
            createdAt = "2026-11-21T17:10:54Z",
            auction = null
        )

        val result = repository.getCardDetails("card-1")

        assertEquals("card-1", result.id)
        assertEquals("user-1", result.ownerId)
        assertEquals("Piplup", result.name)
        assertEquals(CardCategory.POKEMON, result.category)
        assertEquals(CardCollection.SURGING_SPARKS, result.collection)
        assertEquals(393, result.num)
        assertEquals(CardCondition.GOOD, result.state)
        assertEquals("Carta de prueba", result.description)
        assertEquals("2026-11-21T17:10:54Z", result.createdAt)
        assertNull(result.auction)

        coVerify(exactly = 1) {
            api.getCardDetails("card-1")
        }
    }

    @Test
    fun `getCardDetails maps active auction correctly`() = runBlocking {
        coEvery {
            api.getCardDetails("card-1")
        } returns CardDto(
            id = "card-1",
            ownerId = "user-1",
            name = "Piplup",
            image = "/uploads/piplup.jpg",
            category = "Pokémon",
            state = "NEAR_MINT",
            auction = CardAuctionDto(
                id = "auction-1",
                status = "IN_PROGRESS"
            )
        )

        val result = repository.getCardDetails("card-1")

        assertEquals("auction-1", result.auction?.id)
        assertEquals(AuctionStatus.ACTIVE, result.auction?.status)
        assertEquals(CardCondition.NEAR_MINT, result.state)
    }

    @Test
    fun `getCardDetails propagates network errors`() = runBlocking {
        coEvery {
            api.getCardDetails("card-1")
        } throws IOException("Network unavailable")

        try {
            repository.getCardDetails("card-1")
            fail("Expected IOException")
        } catch (_: IOException) {
            // El ViewModel gestiona los errores
        }

        coVerify(exactly = 1) {
            api.getCardDetails("card-1")
        }
    }


    @Test
    fun `createCard sends JSON and image multipart`() = runBlocking {
        val card = CreateCard(
            name = "Piplup",
            category = CardCategory.POKEMON,
            collection = CardCollection.POKEMON_151,
            num = 393,
            state = CardCondition.GOOD,
            description = "Carta de prueba"
        )

        val image = CardImageUpload(
            bytes = byteArrayOf(1, 2, 3),
            fileName = "piplup.jpg",
            mimeType = "image/jpeg"
        )

        val response = CardDto(
            id = "card-1",
            ownerId = "user-1",
            name = "Piplup",
            image = "/uploads/piplup.jpg",
            category = "Pokémon",
            state = "GOOD"
        )

        coEvery {
            api.createCard(any(), any())
        } returns response

        val result = repository.createCard(card, image)

        assertEquals("card-1", result.id)
        assertEquals("Piplup", result.name)

        val dataSlot = io.mockk.slot<RequestBody>()
        val imageSlot = io.mockk.slot<MultipartBody.Part>()

        coVerify(exactly = 1) {
            api.createCard(
                capture(dataSlot),
                capture(imageSlot)
            )
        }

        val json = Json.parseToJsonElement(
            dataSlot.captured.readAsString()
        ).jsonObject

        assertEquals("Piplup", json["name"]?.jsonPrimitive?.content)
        assertEquals("393", json["num"]?.jsonPrimitive?.content)
        assertEquals("GOOD", json["state"]?.jsonPrimitive?.content)

        assertEquals(
            "application",
            dataSlot.captured.contentType()?.type
        )
        assertEquals(
            "json",
            dataSlot.captured.contentType()?.subtype
        )

        val imagePart = imageSlot.captured

        assertTrue(
            imagePart.headers.toString().contains("piplup.jpg")
        )
        assertTrue(
            imagePart.headers.toString().contains("name=\"image\"")
        )
        assertEquals(
            "image/jpeg",
            imagePart.body.contentType().toString()
        )

        val buffer = Buffer()
        imagePart.body.writeTo(buffer)
        assertArrayEquals(image.bytes, buffer.readByteArray())
    }


    @Test
    fun `updateCard sends null optional fields without image`() = runBlocking {
        val card = UpdateCard(
            name = "Piplup actualizado",
            category = CardCategory.POKEMON,
            collection = null,
            num = null,
            state = CardCondition.GOOD,
            description = null
        )

        val response = CardDto(
            id = "card-1",
            ownerId = "user-1",
            name = "Piplup actualizado",
            image = "/uploads/piplup.jpg",
            category = "Pokémon",
            state = "GOOD"
        )

        coEvery {
            api.updateCard("card-1", any(), null)
        } returns response

        val result = repository.updateCard("card-1", card, null)

        assertEquals("Piplup actualizado", result.name)

        val dataSlot = io.mockk.slot<RequestBody>()

        coVerify(exactly = 1) {
            api.updateCard("card-1", capture(dataSlot), null)
        }

        val json = Json.parseToJsonElement(
            dataSlot.captured.readAsString()
        ).jsonObject

        assertEquals(
            "Piplup actualizado",
            json["name"]?.jsonPrimitive?.content
        )

        assertTrue(json.containsKey("collection"))
        assertTrue(json.containsKey("num"))
        assertTrue(json.containsKey("description"))

        assertEquals("null", json["collection"].toString())
        assertEquals("null", json["num"].toString())
        assertEquals("null", json["description"].toString())
    }


    @Test
    fun `updateCard sends replacement image`() = runBlocking {
        val card = UpdateCard(
            name = "Piplup",
            category = CardCategory.POKEMON,
            collection = null,
            num = null,
            state = CardCondition.GOOD,
            description = null
        )

        val image = CardImageUpload(
            bytes = byteArrayOf(4, 5, 6),
            fileName = "updated.jpg",
            mimeType = "image/jpeg"
        )

        coEvery {
            api.updateCard("card-1", any(), any())
        } returns CardDto(
            id = "card-1",
            ownerId = "user-1",
            name = "Piplup",
            image = "/uploads/updated.jpg",
            category = "Pokémon",
            state = "GOOD"
        )

        val result = repository.updateCard("card-1", card, image)

        assertEquals("/uploads/updated.jpg", result.image)

        val imageSlot = io.mockk.slot<MultipartBody.Part>()

        coVerify(exactly = 1) {
            api.updateCard(
                "card-1",
                any(),
                capture(imageSlot)
            )
        }

        assertTrue(
            imageSlot.captured.headers.toString()
                .contains("updated.jpg")
        )

        val buffer = Buffer()
        imageSlot.captured.body.writeTo(buffer)

        assertArrayEquals(image.bytes, buffer.readByteArray())
    }


    @Test
    fun `deleteCard calls API with correct id`() = runBlocking {
        coEvery {
            api.deleteCard("card-1")
        } returns Unit

        repository.deleteCard("card-1")

        coVerify(exactly = 1) {
            api.deleteCard("card-1")
        }
    }

    @Test
    fun `deleteCard propagates API errors`() = runBlocking {
        coEvery {
            api.deleteCard("card-1")
        } throws IOException("Network unavailable")

        try {
            repository.deleteCard("card-1")
            fail("Expected IOException")
        } catch (_: IOException) {
            // El ViewModel gestionará el error
        }

        coVerify(exactly = 1) {
            api.deleteCard("card-1")
        }
    }

    private fun RequestBody.readAsString(): String {
        val buffer = Buffer()
        writeTo(buffer)
        return buffer.readUtf8()
    }

}