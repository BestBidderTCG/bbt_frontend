package com.gps_g6.bestbiddertcg.feature.card.presentation.edit

import android.net.Uri
import com.gps_g6.bestbiddertcg.feature.card.data.local.CardImageReader
import com.gps_g6.bestbiddertcg.feature.card.domain.model.*
import com.gps_g6.bestbiddertcg.feature.card.domain.usecase.GetCardDetailsUseCase
import com.gps_g6.bestbiddertcg.feature.card.domain.usecase.UpdateCardUseCase
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class EditCardViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    private lateinit var getCardDetailsUseCase: GetCardDetailsUseCase
    private lateinit var updateCardUseCase: UpdateCardUseCase
    private lateinit var imageReader: CardImageReader

    private val imageUri = mockk<Uri>()

    private val image = CardImageUpload(
        bytes = byteArrayOf(1, 2, 3),
        fileName = "updated.jpg",
        mimeType = "image/jpeg"
    )

    private val card = Card(
        id = "card-1",
        ownerId = "user-1",
        name = "Piplup",
        image = "/uploads/piplup.jpg",
        category = CardCategory.POKEMON,
        collection = CardCollection.POKEMON_151,
        num = 393,
        state = CardCondition.GOOD,
        description = "Descripción original"
    )

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        getCardDetailsUseCase = mockk()
        updateCardUseCase = mockk()
        imageReader = mockk()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel() = EditCardViewModel(
        getCardDetailsUseCase = getCardDetailsUseCase,
        updateCardUseCase = updateCardUseCase,
        imageReader = imageReader
    )

    private fun updateCard(
        viewModel: EditCardViewModel,
        imageUri: Uri? = null,
        number: String = "394",
        description: String = "Descripción actualizada"
    ) {
        viewModel.updateCard(
            imageUri = imageUri,
            name = "Piplup actualizado",
            category = CardCategory.POKEMON,
            collection = CardCollection.POKEMON_151,
            number = number,
            condition = CardCondition.GOOD,
            description = description
        )
    }

    @Test
    fun `loads card correctly`() = runTest(testDispatcher) {
        coEvery {
            getCardDetailsUseCase("card-1")
        } returns card

        val viewModel = createViewModel()
        viewModel.loadCard("card-1")

        advanceUntilIdle()

        assertFalse(viewModel.uiState.value.isLoading)
        assertEquals(card, viewModel.uiState.value.card)
        assertNull(viewModel.uiState.value.errorMessage)

        coVerify(exactly = 1) {
            getCardDetailsUseCase("card-1")
        }
    }

    @Test
    fun `loading error is displayed`() = runTest(testDispatcher) {
        coEvery {
            getCardDetailsUseCase("card-1")
        } throws IOException("Network unavailable")

        val viewModel = createViewModel()
        viewModel.loadCard("card-1")

        advanceUntilIdle()

        assertFalse(viewModel.uiState.value.isLoading)
        assertEquals(
            "No se ha podido cargar la carta.",
            viewModel.uiState.value.errorMessage
        )
    }

    @Test
    fun `cannot update before loading card`() = runTest(testDispatcher) {
        val viewModel = createViewModel()

        updateCard(viewModel)
        advanceUntilIdle()

        assertFalse(viewModel.uiState.value.isSaved)

        coVerify(exactly = 0) {
            updateCardUseCase(any(), any(), any())
        }
    }

    @Test
    fun `updates card without new image`() = runTest(testDispatcher) {
        coEvery { getCardDetailsUseCase("card-1") } returns card
        coEvery {
            updateCardUseCase(any(), any(), null)
        } returns card

        val viewModel = createViewModel()
        viewModel.loadCard("card-1")
        advanceUntilIdle()

        updateCard(viewModel)
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value.isSaved)
        assertFalse(viewModel.uiState.value.isSaving)
        assertNull(viewModel.uiState.value.errorMessage)

        coVerify(exactly = 1) {
            updateCardUseCase(
                "card-1",
                match {
                    it.name == "Piplup actualizado" &&
                            it.num == 394 &&
                            it.description == "Descripción actualizada"
                },
                null
            )
        }

        coVerify(exactly = 0) {
            imageReader.read(any())
        }
    }

    @Test
    fun `updates card with new image`() = runTest(testDispatcher) {
        coEvery { getCardDetailsUseCase("card-1") } returns card
        coEvery { imageReader.read(imageUri) } returns image
        coEvery {
            updateCardUseCase(any(), any(), image)
        } returns card

        val viewModel = createViewModel()
        viewModel.loadCard("card-1")
        advanceUntilIdle()

        updateCard(viewModel, imageUri = imageUri)
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value.isSaved)

        coVerify(exactly = 1) {
            imageReader.read(imageUri)
        }

        coVerify(exactly = 1) {
            updateCardUseCase("card-1", any(), image)
        }
    }

    @Test
    fun `empty optional fields become null`() = runTest(testDispatcher) {
        coEvery { getCardDetailsUseCase("card-1") } returns card
        coEvery {
            updateCardUseCase(any(), any(), null)
        } returns card

        val viewModel = createViewModel()
        viewModel.loadCard("card-1")
        advanceUntilIdle()

        updateCard(
            viewModel,
            number = "",
            description = "   "
        )
        advanceUntilIdle()

        coVerify(exactly = 1) {
            updateCardUseCase(
                "card-1",
                match {
                    it.num == null && it.description == null
                },
                null
            )
        }
    }

    @Test
    fun `invalid number prevents update`() = runTest(testDispatcher) {
        coEvery { getCardDetailsUseCase("card-1") } returns card

        val viewModel = createViewModel()
        viewModel.loadCard("card-1")
        advanceUntilIdle()

        updateCard(viewModel, number = "abc")
        advanceUntilIdle()

        assertFalse(viewModel.uiState.value.isSaving)
        assertFalse(viewModel.uiState.value.isSaved)
        assertEquals(
            "La numeración debe ser un número entero válido.",
            viewModel.uiState.value.errorMessage
        )

        coVerify(exactly = 0) {
            updateCardUseCase(any(), any(), any())
        }
    }

    @Test
    fun `update failure shows error`() = runTest(testDispatcher) {
        coEvery { getCardDetailsUseCase("card-1") } returns card
        coEvery {
            updateCardUseCase(any(), any(), null)
        } throws IOException("Network unavailable")

        val viewModel = createViewModel()
        viewModel.loadCard("card-1")
        advanceUntilIdle()

        updateCard(viewModel)
        advanceUntilIdle()

        assertFalse(viewModel.uiState.value.isSaving)
        assertFalse(viewModel.uiState.value.isSaved)
        assertEquals(
            "No se han podido guardar los cambios.",
            viewModel.uiState.value.errorMessage
        )
    }
}
