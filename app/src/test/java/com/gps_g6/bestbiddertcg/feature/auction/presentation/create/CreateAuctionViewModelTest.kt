package com.gps_g6.bestbiddertcg.feature.auction.presentation.create

import android.net.Uri
import com.gps_g6.bestbiddertcg.feature.auction.domain.model.Auction
import com.gps_g6.bestbiddertcg.feature.auction.domain.model.AuctionStatus
import com.gps_g6.bestbiddertcg.feature.auction.domain.model.CreateAuction
import com.gps_g6.bestbiddertcg.feature.auction.domain.usecase.CreateAuctionUseCase
import com.gps_g6.bestbiddertcg.feature.card.data.local.CardImageReader
import com.gps_g6.bestbiddertcg.feature.card.domain.model.Card
import com.gps_g6.bestbiddertcg.feature.card.domain.model.CardCategory
import com.gps_g6.bestbiddertcg.feature.card.domain.model.CardCollection
import com.gps_g6.bestbiddertcg.feature.card.domain.model.CardImageUpload
import com.gps_g6.bestbiddertcg.feature.card.domain.model.CardSummary
import com.gps_g6.bestbiddertcg.feature.card.domain.model.CardCondition
import com.gps_g6.bestbiddertcg.feature.card.domain.usecase.CreateCardUseCase
import com.gps_g6.bestbiddertcg.feature.card.domain.usecase.GetMyCardsUseCase
import com.gps_g6.bestbiddertcg.feature.profile.domain.model.Profile
import com.gps_g6.bestbiddertcg.feature.profile.session.ProfileManager
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId

/**
 * Pruebas unitarias del ViewModel de creación de subastas.
 *
 * Comprueba las validaciones del formulario, la preparación de los datos
 * y el resultado de la creación de una subasta.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class CreateAuctionViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    private lateinit var createAuctionUseCase: CreateAuctionUseCase
    private lateinit var getMyCardsUseCase: GetMyCardsUseCase
    private lateinit var profileManager: ProfileManager
    private lateinit var createCardUseCase: CreateCardUseCase
    private lateinit var imageReader: CardImageReader
    private lateinit var viewModel: CreateAuctionViewModel

    private val testCard = CardSummary(
        id = "card-1",
        name = "Pikachu",
        image = "",
        category = CardCategory.POKEMON,
        inAuction = false
    )

    private val testProfile = Profile(
        id = "user-1",
        username = "testuser",
        email = "test@example.com",
        description = null,
        avatarNum = 1,
        createdAt = "2026-11-05T12:00:00"
    )

    private val testAuction = Auction(
        id = "auction-1",
        creatorId = "user-1",
        creatorUsername = "testuser",
        card = "Pikachu",
        category = CardCategory.POKEMON.apiValue,
        collection = CardCollection.POKEMON_151.apiValue,
        condition = CardCondition.NEAR_MINT,
        minPrize = 10.0,
        startedAt = "2026-11-16T10:15:00Z",
        durationInDays = 3,
        endsAt = "2026-11-19T10:15:00Z",
        status = AuctionStatus.UPCOMING,
    )

    /**
     * Configura el entorno de prueba.
     */
    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)

        createAuctionUseCase = mockk()
        getMyCardsUseCase = mockk()
        profileManager = mockk()
        createCardUseCase = mockk()
        imageReader = mockk()

        viewModel = CreateAuctionViewModel(
            createAuctionUseCase = createAuctionUseCase,
            getMyCardsUseCase = getMyCardsUseCase,
            profileManager = profileManager,
            createCardUseCase = createCardUseCase,
            imageReader = imageReader
        )

        mockkStatic(Uri::class)

        every {
            Uri.parse("content://test/card")
        } returns mockk<Uri>()
    }

    /**
     * Limpia el entorno de prueba.
     */
    @After
    fun tearDown() {
        unmockkStatic(Uri::class)
        Dispatchers.resetMain()
    }

    /**
     * Carga las cartas del usuario.
     */
    private fun TestScope.loadAvailableCard() {
        coEvery {
            getMyCardsUseCase()
        } returns listOf(testCard)

        viewModel.loadCards()
        advanceUntilIdle()
    }

    private fun newCardInput(
        imageUri: String? = "content://test/card",
        name: String = "Charizard",
        category: CardCategory? = CardCategory.POKEMON,
        condition: CardCondition? = CardCondition.NEAR_MINT,
        number: String = "25"
    ): NewAuctionCardInput {
        return NewAuctionCardInput(
            imageUri = imageUri,
            name = name,
            category = category,
            collection = CardCollection.POKEMON_151,
            number = number,
            condition = condition,
            description = "Carta de prueba"
        )
    }

    private fun configureNewCardCreation(): CardImageUpload {
        val image = mockk<CardImageUpload>()
        val createdCard = mockk<Card>()

        every { createdCard.id } returns "new-card-1"

        coEvery {
            imageReader.read(any())
        } returns image

        coEvery {
            createCardUseCase(any(), image)
        } returns createdCard

        coEvery {
            profileManager.loadProfile()
        } returns testProfile

        return image
    }

    private fun prepareValidAuction() {
        viewModel.updateStartingPrice("10")
        viewModel.updateStartDateTime(
            LocalDate.now().plusDays(1),
            LocalTime.NOON
        )
    }


    /**
     * Comprueba que los campos del formulario se actualizan correctamente.
     */
    @Test
    fun `form fields are updated correctly`() {
        val date = LocalDate.now().plusDays(1)

        viewModel.updateStartingPrice("12a,50€")
        viewModel.updateDescription("Test auction")
        viewModel.updateDuration(5)
        viewModel.updateStartDateTime(
            date,
            LocalTime.of(10, 7)
        )

        assertEquals("12,50", viewModel.uiState.value.startingPrice)
        assertEquals("Test auction", viewModel.uiState.value.description)
        assertEquals(5, viewModel.uiState.value.durationInDays)
        assertEquals(
            LocalDateTime.of(date, LocalTime.of(10, 15)),
            viewModel.uiState.value.startDateTime
        )
    }

    /**
     * Comprueba que no se permite crear una subasta sin seleccionar una carta.
     */
    @Test
    fun `auction creation without selected card is rejected`() {
        viewModel.createAuction()

        assertEquals(
            "Selecciona una carta.",
            viewModel.uiState.value.errorMessage
        )

        assertFalse(viewModel.uiState.value.isCreating)
    }

    /**
     * Comprueba que no se permite crear una subasta con un precio inválido.
     */
    @Test
    fun `auction creation with invalid price is rejected`() = runTest(testDispatcher) {
        loadAvailableCard()

        viewModel.selectCard(testCard)
        viewModel.updateStartingPrice("0")

        viewModel.createAuction()

        assertEquals(
            "Introduce un precio inicial válido.",
            viewModel.uiState.value.errorMessage
        )
        assertFalse(viewModel.uiState.value.isCreating)
    }


    /**
     * Comprueba que no se permite crear una subasta con una fecha pasada.
     */
    @Test
    fun `auction creation with past date is rejected`() = runTest(testDispatcher) {
        loadAvailableCard()

        viewModel.selectCard(testCard)
        viewModel.updateStartingPrice("10")
        viewModel.updateStartDateTime(
            LocalDate.now().minusDays(1),
            LocalTime.NOON
        )

        viewModel.createAuction()

        assertEquals(
            "La fecha de inicio ya ha pasado. Elige otra.",
            viewModel.uiState.value.errorMessage
        )
        assertFalse(viewModel.uiState.value.isCreating)
    }

    /**
     * Comprueba que una subasta se crea correctamente con los datos del formulario.
     */
    @Test
    fun `auction is created successfully`() = runTest(testDispatcher) {
        val date = LocalDate.now().plusDays(1)

        val expectedRequest = CreateAuction(
            creatorId = "user-1",
            creatorUsername = "testuser",
            cardId = "card-1",
            description = "Test auction",
            minPrize = 12.5,
            startedAt = LocalDateTime.of(
                date,
                LocalTime.of(10, 15)
            ).atZone(ZoneId.systemDefault()).toInstant().toString(),
            durationInDays = 5
        )

        coEvery {
            profileManager.loadProfile()
        } returns testProfile

        coEvery {
            createAuctionUseCase(expectedRequest)
        } returns testAuction

        coEvery {
            getMyCardsUseCase()
        } returns listOf(testCard.copy(inAuction = false))

        viewModel.loadCards()
        advanceUntilIdle()

        viewModel.selectCard(testCard)
        viewModel.updateStartingPrice("12,50")
        viewModel.updateDescription(" Test auction ")
        viewModel.updateDuration(5)
        viewModel.updateStartDateTime(
            date,
            LocalTime.of(10, 7)
        )

        viewModel.createAuction()
        advanceUntilIdle()

        assertEquals(
            testAuction,
            viewModel.uiState.value.createdAuction
        )
        assertFalse(viewModel.uiState.value.isCreating)
        assertNull(viewModel.uiState.value.errorMessage)

        coVerify(exactly = 1) {
            profileManager.loadProfile()
        }

        coVerify(exactly = 1) {
            createAuctionUseCase(expectedRequest)
        }

        coVerify(exactly = 1) {
            getMyCardsUseCase()
        }
    }

    /**
     * Comprueba que se gestiona un error durante la creación de la subasta.
     */
    @Test
    fun `auction creation error is handled correctly`() = runTest(testDispatcher) {
        coEvery {
            profileManager.loadProfile()
        } returns testProfile

        coEvery {
            createAuctionUseCase(any())
        } throws RuntimeException("Connection error")

        loadAvailableCard()

        viewModel.selectCard(testCard)
        viewModel.updateStartingPrice("10")

        viewModel.createAuction()
        advanceUntilIdle()

        assertFalse(viewModel.uiState.value.isCreating)
        assertNull(viewModel.uiState.value.createdAuction)
        assertEquals(
            "No se ha podido crear la subasta.",
            viewModel.uiState.value.errorMessage
        )

        coVerify(exactly = 1) {
            createAuctionUseCase(any())
        }
    }


    /**
     * Comprueba que se rechaza un precio con formato decimal incorrecto.
     */
    @Test
    fun `auction creation with malformed price is rejected`() = runTest(testDispatcher) {
        loadAvailableCard()

        viewModel.selectCard(testCard)
        viewModel.updateStartingPrice("10,50,30")

        viewModel.createAuction()

        assertEquals(
            "Introduce un precio inicial válido.",
            viewModel.uiState.value.errorMessage
        )
        assertFalse(viewModel.uiState.value.isCreating)
    }



    /**
     * Comprueba que la duración solo acepta valores entre 1 y 7 días.
     */
    @Test
    fun `invalid auction duration is ignored`() {
        viewModel.updateDuration(10)

        assertEquals(
            3,
            viewModel.uiState.value.durationInDays
        )
    }

    /**
     * Comprueba que no se permite crear una subasta sin precio inicial.
     */
    @Test
    fun `auction creation without price is rejected`() = runTest(testDispatcher) {
        loadAvailableCard()

        viewModel.selectCard(testCard)
        viewModel.updateStartingPrice("")

        viewModel.createAuction()

        assertEquals(
            "Introduce un precio inicial válido.",
            viewModel.uiState.value.errorMessage
        )
        assertFalse(viewModel.uiState.value.isCreating)
    }

    @Test
    fun `card already in auction cannot be selected`() {
        val unavailableCard = testCard.copy(inAuction = true)

        viewModel.selectCard(unavailableCard)

        assertNull(viewModel.uiState.value.selectedCard)
    }

    @Test
    fun `auction creation is rejected when selected card becomes unavailable`() =
        runTest(testDispatcher) {
            val availableCard = testCard.copy(inAuction = false)
            val unavailableCard = testCard.copy(inAuction = true)

            coEvery {
                getMyCardsUseCase()
            } returns listOf(availableCard) andThen listOf(unavailableCard)

            // Primera carga: la carta está disponible
            viewModel.loadCards()
            advanceUntilIdle()

            viewModel.selectCard(availableCard)
            assertEquals(
                availableCard,
                viewModel.uiState.value.selectedCard
            )

            // El listado se actualiza y la carta pasa a estar ocupada
            viewModel.loadCards()
            advanceUntilIdle()

            viewModel.updateStartingPrice("10")

            viewModel.createAuction()
            advanceUntilIdle()

            assertEquals(
                "La carta seleccionada ya no está disponible para subastar.",
                viewModel.uiState.value.errorMessage
            )

            assertNull(viewModel.uiState.value.createdAuction)

            coVerify(exactly = 0) {
                createAuctionUseCase(any())
            }

            coVerify(exactly = 2) {
                getMyCardsUseCase()
            }
        }

    @Test
    fun `new card is created before auction`() = runTest(testDispatcher) {
        configureNewCardCreation()

        coEvery {
            createAuctionUseCase(any())
        } returns testAuction

        prepareValidAuction()

        viewModel.createAuction(newCardInput())
        advanceUntilIdle()

        assertEquals(
            testAuction,
            viewModel.uiState.value.createdAuction
        )

        assertEquals(
            "new-card-1",
            viewModel.uiState.value.savedNewCardId
        )

        assertFalse(viewModel.uiState.value.isCreating)
        assertNull(viewModel.uiState.value.errorMessage)

        coVerify(exactly = 1) {
            createCardUseCase(
                match {
                    it.name == "Charizard" &&
                            it.category == CardCategory.POKEMON &&
                            it.num == 25
                },
                any()
            )
        }

        coVerify(exactly = 1) {
            createAuctionUseCase(
                match {
                    it.cardId == "new-card-1" &&
                            it.minPrize == 10.0
                }
            )
        }
    }

    @Test
    fun `auction is not created when new card creation fails`() =
        runTest(testDispatcher) {
            val image = mockk<CardImageUpload>()

            coEvery {
                profileManager.loadProfile()
            } returns testProfile

            coEvery {
                imageReader.read(any())
            } returns image

            coEvery {
                createCardUseCase(any(), any())
            } throws RuntimeException("Card creation failed")

            prepareValidAuction()

            viewModel.createAuction(newCardInput())
            advanceUntilIdle()

            assertNull(viewModel.uiState.value.createdAuction)
            assertNull(viewModel.uiState.value.savedNewCardId)
            assertFalse(viewModel.uiState.value.isCreating)

            coVerify(exactly = 1) {
                createCardUseCase(any(), any())
            }

            coVerify(exactly = 0) {
                createAuctionUseCase(any())
            }
        }

    @Test
    fun `created card is preserved when auction creation fails`() =
        runTest(testDispatcher) {
            configureNewCardCreation()

            coEvery {
                createAuctionUseCase(any())
            } throws RuntimeException("Auction creation failed")

            prepareValidAuction()

            viewModel.createAuction(newCardInput())
            advanceUntilIdle()

            assertEquals(
                "new-card-1",
                viewModel.uiState.value.savedNewCardId
            )

            assertNull(viewModel.uiState.value.createdAuction)
            assertFalse(viewModel.uiState.value.isCreating)

            assertEquals(
                "La carta se ha guardado, pero no se ha podido crear " +
                        "la subasta. Puedes reintentarlo sin duplicar la carta.",
                viewModel.uiState.value.errorMessage
            )

            coVerify(exactly = 1) {
                createCardUseCase(any(), any())
            }

            coVerify(exactly = 1) {
                createAuctionUseCase(any())
            }
        }

    @Test
    fun `retrying auction creation does not duplicate new card`() =
        runTest(testDispatcher) {
            configureNewCardCreation()

            coEvery {
                createAuctionUseCase(any())
            } throws RuntimeException("Temporary error") andThen testAuction

            prepareValidAuction()

            val cardInput = newCardInput()

            // Primer intento: se crea la carta, pero falla la subasta.
            viewModel.createAuction(cardInput)
            advanceUntilIdle()

            assertEquals(
                "new-card-1",
                viewModel.uiState.value.savedNewCardId
            )

            assertNull(viewModel.uiState.value.createdAuction)

            // Segundo intento: se reutiliza la carta existente.
            viewModel.createAuction(cardInput)
            advanceUntilIdle()

            assertEquals(
                testAuction,
                viewModel.uiState.value.createdAuction
            )

            assertNull(viewModel.uiState.value.errorMessage)

            coVerify(exactly = 1) {
                createCardUseCase(any(), any())
            }

            coVerify(exactly = 2) {
                createAuctionUseCase(
                    match { it.cardId == "new-card-1" }
                )
            }
        }

    @Test
    fun `new card without required fields is rejected`() =
        runTest(testDispatcher) {
            prepareValidAuction()

            viewModel.createAuction(
                newCardInput(imageUri = null)
            )

            assertEquals(
                "Debes seleccionar una imagen.",
                viewModel.uiState.value.errorMessage
            )

            viewModel.createAuction(
                newCardInput(name = "")
            )

            assertEquals(
                "Introduce el nombre de la carta.",
                viewModel.uiState.value.errorMessage
            )

            viewModel.createAuction(
                newCardInput(category = null)
            )

            assertEquals(
                "Selecciona una categoría.",
                viewModel.uiState.value.errorMessage
            )

            viewModel.createAuction(
                newCardInput(condition = null)
            )

            assertEquals(
                "Selecciona el estado de conservación.",
                viewModel.uiState.value.errorMessage
            )

            assertFalse(viewModel.uiState.value.isCreating)

            coVerify(exactly = 0) {
                createCardUseCase(any(), any())
            }

            coVerify(exactly = 0) {
                createAuctionUseCase(any())
            }
        }

}