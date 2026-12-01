package com.gps_g6.bestbiddertcg.feature.card.domain.usecase

import com.gps_g6.bestbiddertcg.feature.card.domain.model.*
import com.gps_g6.bestbiddertcg.feature.card.domain.repository.CardRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import java.io.IOException

class CreateCardUseCaseTest {

    private val repository = mockk<CardRepository>()
    private val useCase = CreateCardUseCase(repository)

    private val card = CreateCard(
        name = "Piplup",
        category = CardCategory.POKEMON,
        collection = CardCollection.POKEMON_151,
        num = 393,
        state = CardCondition.GOOD,
        description = "Carta de prueba"
    )

    private val image = CardImageUpload(
        bytes = byteArrayOf(1, 2, 3),
        fileName = "piplup.jpg",
        mimeType = "image/jpeg"
    )

    private val createdCard = Card(
        id = "card-1",
        ownerId = "user-1",
        name = "Piplup",
        image = "/uploads/piplup.jpg",
        category = CardCategory.POKEMON,
        collection = CardCollection.POKEMON_151,
        num = 393,
        state = CardCondition.GOOD,
        description = "Carta de prueba"
    )

    @Test
    fun `creates a valid card`() = runBlocking {
        coEvery {
            repository.createCard(card, image)
        } returns createdCard

        val result = useCase(card, image)

        assertEquals(createdCard, result)

        coVerify(exactly = 1) {
            repository.createCard(card, image)
        }
    }

    @Test
    fun `trims card name before creating`() = runBlocking {
        val cardWithSpaces = card.copy(name = "  Piplup  ")

        coEvery {
            repository.createCard(card, image)
        } returns createdCard

        val result = useCase(cardWithSpaces, image)

        assertEquals(createdCard, result)

        coVerify(exactly = 1) {
            repository.createCard(card, image)
        }
    }

    @Test
    fun `rejects blank card name`() = runBlocking {
        try {
            useCase(card.copy(name = "   "), image)
            fail("Expected IllegalArgumentException")
        } catch (_: IllegalArgumentException) {
            // El nombre es obligatorio
        }

        coVerify(exactly = 0) {
            repository.createCard(any(), any())
        }
    }

    @Test
    fun `rejects empty image`() = runBlocking {
        val emptyImage = image.copy(bytes = byteArrayOf())

        try {
            useCase(card, emptyImage)
            fail("Expected IllegalArgumentException")
        } catch (_: IllegalArgumentException) {
            // La imagen es obligatoria
        }

        coVerify(exactly = 0) {
            repository.createCard(any(), any())
        }
    }

    @Test
    fun `rejects collection from another category`() = runBlocking {
        val invalidCard = card.copy(
            collection = CardCollection.RIFTBOUND_ORIGINS
        )

        try {
            useCase(invalidCard, image)
            fail("Expected IllegalArgumentException")
        } catch (_: IllegalArgumentException) {
            // La colección no corresponde a la categoría
        }

        coVerify(exactly = 0) {
            repository.createCard(any(), any())
        }
    }

    @Test
    fun `propagates repository errors`() = runBlocking {
        coEvery {
            repository.createCard(card, image)
        } throws IOException("Network unavailable")

        try {
            useCase(card, image)
            fail("Expected IOException")
        } catch (_: IOException) {
            // El ViewModel gestionará el error
        }

        coVerify(exactly = 1) {
            repository.createCard(card, image)
        }
    }
}
