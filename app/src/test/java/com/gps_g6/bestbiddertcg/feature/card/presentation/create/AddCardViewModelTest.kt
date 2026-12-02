package com.gps_g6.bestbiddertcg.feature.card.presentation.create

import android.net.Uri
import com.gps_g6.bestbiddertcg.feature.card.data.local.CardImageReader
import com.gps_g6.bestbiddertcg.feature.card.domain.model.*
import com.gps_g6.bestbiddertcg.feature.card.domain.usecase.CreateCardUseCase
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
class AddCardViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    private lateinit var createCardUseCase: CreateCardUseCase
    private lateinit var imageReader: CardImageReader

    private val imageUri = mockk<Uri>()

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

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        createCardUseCase = mockk()
        imageReader = mockk()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel() = AddCardViewModel(
        createCardUseCase = createCardUseCase,
        imageReader = imageReader
    )

    private fun createCard(
        viewModel: AddCardViewModel,
        number: String = "393",
        description: String = "Carta de prueba"
    ) {
        viewModel.createCard(
            imageUri = imageUri,
            name = "Piplup",
            category = CardCategory.POKEMON,
            collection = CardCollection.POKEMON_151,
            number = number,
            condition = CardCondition.GOOD,
            description = description
        )
    }

    @Test
    fun `initial state is empty`() = runTest(testDispatcher) {
        val viewModel = createViewModel()

        assertFalse(viewModel.uiState.value.isCreating)
        assertNull(viewModel.uiState.value.createdCardId)
        assertNull(viewModel.uiState.value.errorMessage)
    }

    @Test
    fun `creates card successfully`() = runTest(testDispatcher) {
        coEvery { imageReader.read(imageUri) } returns image

        coEvery {
            createCardUseCase(any(), image)
        } returns createdCard

        val viewModel = createViewModel()
        createCard(viewModel)

        advanceUntilIdle()

        assertFalse(viewModel.uiState.value.isCreating)
        assertEquals("card-1", viewModel.uiState.value.createdCardId)
        assertNull(viewModel.uiState.value.errorMessage)

        coVerify(exactly = 1) {
            createCardUseCase(
                match {
                    it.name == "Piplup" &&
                            it.num == 393 &&
                            it.description == "Carta de prueba"
                },
                image
            )
        }
    }

    @Test
    fun `empty optional fields become null`() = runTest(testDispatcher) {
        coEvery { imageReader.read(imageUri) } returns image

        coEvery {
            createCardUseCase(any(), image)
        } returns createdCard

        val viewModel = createViewModel()

        createCard(
            viewModel,
            number = " ",
            description = "   "
        )

        advanceUntilIdle()

        coVerify(exactly = 1) {
            createCardUseCase(
                match {
                    it.num == null && it.description == null
                },
                image
            )
        }
    }

    @Test
    fun `invalid number shows validation error`() = runTest(testDispatcher) {
        val viewModel = createViewModel()

        createCard(viewModel, number = "abc")
        advanceUntilIdle()

        assertFalse(viewModel.uiState.value.isCreating)
        assertEquals(
            "La numeración debe ser un número entero válido.",
            viewModel.uiState.value.errorMessage
        )
        assertNull(viewModel.uiState.value.createdCardId)

        coVerify(exactly = 0) {
            createCardUseCase(any(), any())
        }
    }

    @Test
    fun `repository error shows generic message`() = runTest(testDispatcher) {
        coEvery { imageReader.read(imageUri) } returns image

        coEvery {
            createCardUseCase(any(), image)
        } throws IOException("Network unavailable")

        val viewModel = createViewModel()
        createCard(viewModel)

        advanceUntilIdle()

        assertFalse(viewModel.uiState.value.isCreating)
        assertNull(viewModel.uiState.value.createdCardId)
        assertEquals(
            "No se ha podido añadir la carta. Inténtalo de nuevo.",
            viewModel.uiState.value.errorMessage
        )
    }

    @Test
    fun `clearError removes previous error`() = runTest(testDispatcher) {
        val viewModel = createViewModel()

        createCard(viewModel, number = "abc")
        advanceUntilIdle()

        assertNotNull(viewModel.uiState.value.errorMessage)

        viewModel.clearError()

        assertNull(viewModel.uiState.value.errorMessage)
    }

    @Test
    fun `created card event can be consumed`() = runTest(testDispatcher) {
        coEvery { imageReader.read(imageUri) } returns image
        coEvery { createCardUseCase(any(), image) } returns createdCard

        val viewModel = createViewModel()

        createCard(viewModel)
        advanceUntilIdle()

        assertEquals("card-1", viewModel.uiState.value.createdCardId)

        viewModel.onCardCreatedHandled()

        assertNull(viewModel.uiState.value.createdCardId)
    }
}
