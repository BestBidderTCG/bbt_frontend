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

class UpdateCardUseCaseTest {

    private val repository = mockk<CardRepository>()
    private val useCase = UpdateCardUseCase(repository)

    private val cardId = "card-1"

    private val card = UpdateCard(
        name = "Piplup actualizado",
        category = CardCategory.POKEMON,
        collection = CardCollection.POKEMON_151,
        num = 393,
        state = CardCondition.GOOD,
        description = "Descripción actualizada"
    )

    private val updatedCard = Card(
        id = cardId,
        ownerId = "user-1",
        name = card.name,
        image = "/uploads/piplup.jpg",
        category = card.category,
        collection = card.collection,
        num = card.num,
        state = card.state,
        description = card.description
    )

    private val newImage = CardImageUpload(
        bytes = byteArrayOf(4, 5, 6),
        fileName = "new-piplup.jpg",
        mimeType = "image/jpeg"
    )

    @Test
    fun `updates card without replacing image`() = runBlocking {
        coEvery {
            repository.updateCard(cardId, card, null)
        } returns updatedCard

        val result = useCase(cardId, card)

        assertEquals(updatedCard, result)

        coVerify(exactly = 1) {
            repository.updateCard(cardId, card, null)
        }
    }

    @Test
    fun `updates card with a new image`() = runBlocking {
        coEvery {
            repository.updateCard(cardId, card, newImage)
        } returns updatedCard

        val result = useCase(cardId, card, newImage)

        assertEquals(updatedCard, result)

        coVerify(exactly = 1) {
            repository.updateCard(cardId, card, newImage)
        }
    }

    @Test
    fun `trims card name before updating`() = runBlocking {
        val cardWithSpaces = card.copy(name = "  Piplup actualizado  ")

        coEvery {
            repository.updateCard(cardId, card, null)
        } returns updatedCard

        useCase(cardId, cardWithSpaces)

        coVerify(exactly = 1) {
            repository.updateCard(cardId, card, null)
        }
    }

    @Test
    fun `rejects blank card id`() = runBlocking {
        try {
            useCase("   ", card)
            fail("Expected IllegalArgumentException")
        } catch (_: IllegalArgumentException) {
            // El identificador es obligatorio
        }

        coVerify(exactly = 0) {
            repository.updateCard(any(), any(), any())
        }
    }

    @Test
    fun `rejects blank card name`() = runBlocking {
        try {
            useCase(cardId, card.copy(name = " "))
            fail("Expected IllegalArgumentException")
        } catch (_: IllegalArgumentException) {
            // El nombre es obligatorio
        }

        coVerify(exactly = 0) {
            repository.updateCard(any(), any(), any())
        }
    }

    @Test
    fun `rejects collection from another category`() = runBlocking {
        val invalidCard = card.copy(
            collection = CardCollection.RIFTBOUND_ORIGINS
        )

        try {
            useCase(cardId, invalidCard)
            fail("Expected IllegalArgumentException")
        } catch (_: IllegalArgumentException) {
            // La colección no corresponde a la categoría
        }

        coVerify(exactly = 0) {
            repository.updateCard(any(), any(), any())
        }
    }

    @Test
    fun `accepts null optional fields`() = runBlocking {
        val cardWithoutOptionalFields = card.copy(
            collection = null,
            num = null,
            description = null
        )

        coEvery {
            repository.updateCard(cardId, cardWithoutOptionalFields, null)
        } returns updatedCard.copy(
            collection = null,
            num = null,
            description = null
        )

        useCase(cardId, cardWithoutOptionalFields)

        coVerify(exactly = 1) {
            repository.updateCard(cardId, cardWithoutOptionalFields, null)
        }
    }

    @Test
    fun `propagates repository errors`() = runBlocking {
        coEvery {
            repository.updateCard(cardId, card, null)
        } throws IOException("Network unavailable")

        try {
            useCase(cardId, card)
            fail("Expected IOException")
        } catch (_: IOException) {
            // El ViewModel gestionará el error
        }

        coVerify(exactly = 1) {
            repository.updateCard(cardId, card, null)
        }
    }
}
