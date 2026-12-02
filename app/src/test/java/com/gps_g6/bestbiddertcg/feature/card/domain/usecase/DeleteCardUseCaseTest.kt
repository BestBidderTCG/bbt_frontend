package com.gps_g6.bestbiddertcg.feature.card.domain.usecase

import com.gps_g6.bestbiddertcg.feature.card.domain.repository.CardRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import java.io.IOException

class DeleteCardUseCaseTest {

    private val repository = mockk<CardRepository>()
    private val useCase = DeleteCardUseCase(repository)

    @Test
    fun `deletes card successfully`() = runBlocking {
        coEvery {
            repository.deleteCard("card-1")
        } returns Unit

        useCase("card-1")

        coVerify(exactly = 1) {
            repository.deleteCard("card-1")
        }
    }

    @Test
    fun `rejects blank card id`() = runBlocking {
        try {
            useCase("   ")
            fail("Expected IllegalArgumentException")
        } catch (_: IllegalArgumentException) {
            // El identificador es obligatorio
        }

        coVerify(exactly = 0) {
            repository.deleteCard(any())
        }
    }

    @Test
    fun `propagates repository errors`() = runBlocking {
        coEvery {
            repository.deleteCard("card-1")
        } throws IOException("Network unavailable")

        try {
            useCase("card-1")
            fail("Expected IOException")
        } catch (_: IOException) {
            // El error debe propagarse
        }

        coVerify(exactly = 1) {
            repository.deleteCard("card-1")
        }
    }
}
