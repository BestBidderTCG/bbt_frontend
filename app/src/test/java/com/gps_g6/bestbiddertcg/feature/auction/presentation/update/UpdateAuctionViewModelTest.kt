package com.gps_g6.bestbiddertcg.feature.auction.presentation.update

import com.gps_g6.bestbiddertcg.feature.auction.domain.model.Auction
import com.gps_g6.bestbiddertcg.feature.auction.domain.model.AuctionActivity
import com.gps_g6.bestbiddertcg.feature.auction.domain.model.AuctionDetail
import com.gps_g6.bestbiddertcg.feature.auction.domain.model.AuctionSort
import com.gps_g6.bestbiddertcg.feature.auction.domain.model.AuctionStatus
import com.gps_g6.bestbiddertcg.feature.auction.domain.model.AuctionSummary
import com.gps_g6.bestbiddertcg.feature.auction.domain.model.Bid
import com.gps_g6.bestbiddertcg.feature.auction.domain.model.BidHistoryItem
import com.gps_g6.bestbiddertcg.feature.auction.domain.model.CreateAuction
import com.gps_g6.bestbiddertcg.feature.auction.domain.model.NotificationMode
import com.gps_g6.bestbiddertcg.feature.auction.domain.model.UpdateAuction
import com.gps_g6.bestbiddertcg.feature.auction.domain.repository.AuctionRepository
import com.gps_g6.bestbiddertcg.feature.auction.domain.usecase.GetAuctionDetailUseCase
import com.gps_g6.bestbiddertcg.feature.auction.domain.usecase.UpdateAuctionUseCase
import com.gps_g6.bestbiddertcg.feature.card.domain.model.CardCategory
import com.gps_g6.bestbiddertcg.feature.card.domain.model.CardCollection
import com.gps_g6.bestbiddertcg.feature.card.domain.model.CardCondition
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId

@OptIn(ExperimentalCoroutinesApi::class)
class UpdateAuctionViewModelTest {

    private val dispatcher = UnconfinedTestDispatcher()
    private lateinit var repository: FakeAuctionRepository

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        repository = FakeAuctionRepository()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    // ---------- Helpers ----------

    private fun createViewModel() = UpdateAuctionViewModel(
        auctionId = AUCTION_ID,
        getAuctionDetailUseCase = GetAuctionDetailUseCase(repository),
        updateAuctionUseCase = UpdateAuctionUseCase(repository)
    )

    /** ViewModel ya cargado con una subasta editable. */
    private fun loadedViewModel(detail: AuctionDetail = detail()): UpdateAuctionViewModel {
        repository.detail = detail
        return createViewModel().also { it.start() }
    }

    // ---------- Carga ----------

    @Test
    fun `start carga la subasta y rellena el formulario`() {
        val viewModel = loadedViewModel(
            detail(minPrize = 10.0, description = "Carta repe", durationDays = 3)
        )

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertNull(state.loadError)
        assertEquals("Piplup", state.cardName)
        assertEquals("10.00", state.startingPrice)
        assertEquals("Carta repe", state.description)
        assertEquals(3, state.durationInDays)
        assertTrue(state.isEditable)
        assertNull(state.errorMessage)
    }

    @Test
    fun `la descripcion nula se carga como vacia`() {
        val viewModel = loadedViewModel(detail(description = null))

        assertEquals("", viewModel.uiState.value.description)
    }

    @Test
    fun `el precio se carga con dos decimales y punto`() {
        assertEquals("7.50", loadedViewModel(detail(minPrize = 7.5)).uiState.value.startingPrice)
        assertEquals("1234.50", loadedViewModel(detail(minPrize = 1234.5)).uiState.value.startingPrice)
        assertEquals("1.00", loadedViewModel(detail(minPrize = 1.0)).uiState.value.startingPrice)
    }

    @Test
    fun `la fecha de inicio se carga en la zona horaria local`() {
        val startedAt = System.currentTimeMillis() + 2 * DAY_MILLIS
        val viewModel = loadedViewModel(detail(startedAt = startedAt))

        assertEquals(
            LocalDateTime.ofInstant(Instant.ofEpochMilli(startedAt), ZoneId.systemDefault()),
            viewModel.uiState.value.startDateTime
        )
    }

    @Test
    fun `la duracion se limita entre 1 y 7 dias`() {
        assertEquals(7, loadedViewModel(detail(durationDays = 20)).uiState.value.durationInDays)
        assertEquals(1, loadedViewModel(detail(durationDays = 0)).uiState.value.durationInDays)
    }

    @Test
    fun `la duracion se redondea al dia mas cercano`() {
        val startedAt = System.currentTimeMillis() + 2 * DAY_MILLIS

        val roundedUp = detail(startedAt = startedAt)
            .copy(endsAt = startedAt + (2.6 * DAY_MILLIS).toLong())
        assertEquals(3, loadedViewModel(roundedUp).uiState.value.durationInDays)

        val roundedDown = detail(startedAt = startedAt)
            .copy(endsAt = startedAt + (2.4 * DAY_MILLIS).toLong())
        assertEquals(2, loadedViewModel(roundedDown).uiState.value.durationInDays)
    }

    @Test
    fun `si falla la carga se muestra loadError`() {
        repository.loadError = RuntimeException("sin red")
        val viewModel = createViewModel()

        viewModel.start()

        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
        assertNotNull(state.loadError)
    }

    @Test
    fun `load permite reintentar tras un error`() {
        repository.loadError = RuntimeException("sin red")
        val viewModel = createViewModel()
        viewModel.start()

        repository.loadError = null
        repository.detail = detail()
        viewModel.load()

        val state = viewModel.uiState.value
        assertNull(state.loadError)
        assertEquals("Piplup", state.cardName)
    }

    @Test
    fun `start no vuelve a cargar si ya esta cargada`() {
        val viewModel = loadedViewModel()
        viewModel.updateDescription("Editado por el usuario")

        viewModel.start()

        assertEquals(1, repository.loadCalls)
        assertEquals("Editado por el usuario", viewModel.uiState.value.description)
    }

    @Test
    fun `start no lanza una segunda carga mientras la primera sigue en curso`() {
        val gate = CompletableDeferred<Unit>()
        repository.loadGate = gate
        repository.detail = detail()
        val viewModel = createViewModel()

        viewModel.start()
        viewModel.start()

        assertEquals(1, repository.loadCalls)
        assertTrue(viewModel.uiState.value.isLoading)

        gate.complete(Unit)

        assertFalse(viewModel.uiState.value.isLoading)
        assertEquals("Piplup", viewModel.uiState.value.cardName)
    }

    @Test
    fun `una subasta que no es proxima no es editable`() {
        val viewModel = loadedViewModel(detail(status = AuctionStatus.ACTIVE))

        val state = viewModel.uiState.value
        assertFalse(state.isEditable)
        assertNotNull(state.errorMessage)
    }

    @Test
    fun `solo las subastas proximas son editables`() {
        AuctionStatus.values().forEach { status ->
            val state = loadedViewModel(detail(status = status)).uiState.value

            assertEquals(
                "Estado $status",
                status == AuctionStatus.UPCOMING,
                state.isEditable
            )
        }
    }

    // ---------- Edición de campos ----------

    @Test
    fun `updateStartingPrice solo admite digitos y separadores`() {
        val viewModel = loadedViewModel()

        viewModel.updateStartingPrice("1a2,5€")

        assertEquals("12,5", viewModel.uiState.value.startingPrice)
    }

    @Test
    fun `updateStartingPrice descarta el signo menos`() {
        val viewModel = loadedViewModel()

        viewModel.updateStartingPrice("-5")

        assertEquals("5", viewModel.uiState.value.startingPrice)
    }

    @Test
    fun `updateDuration ignora valores fuera de 1 a 7`() {
        val viewModel = loadedViewModel(detail(durationDays = 3))

        viewModel.updateDuration(0)
        viewModel.updateDuration(8)
        assertEquals(3, viewModel.uiState.value.durationInDays)

        viewModel.updateDuration(5)
        assertEquals(5, viewModel.uiState.value.durationInDays)
    }

    @Test
    fun `updateDuration acepta los limites 1 y 7`() {
        val viewModel = loadedViewModel(detail(durationDays = 3))

        viewModel.updateDuration(1)
        assertEquals(1, viewModel.uiState.value.durationInDays)

        viewModel.updateDuration(7)
        assertEquals(7, viewModel.uiState.value.durationInDays)
    }

    @Test
    fun `updateStartDateTime ajusta la hora al siguiente cuarto`() {
        val viewModel = loadedViewModel()
        val date = LocalDate.now().plusDays(5)

        viewModel.updateStartDateTime(date, LocalTime.of(10, 7))
        assertEquals(LocalTime.of(10, 15), viewModel.uiState.value.startDateTime.toLocalTime())

        viewModel.updateStartDateTime(date, LocalTime.of(10, 15))
        assertEquals(LocalTime.of(10, 15), viewModel.uiState.value.startDateTime.toLocalTime())

        viewModel.updateStartDateTime(date, LocalTime.of(10, 16))
        assertEquals(LocalTime.of(10, 30), viewModel.uiState.value.startDateTime.toLocalTime())
    }

    @Test
    fun `editar un campo limpia el mensaje de error`() {
        val viewModel = loadedViewModel()
        viewModel.showError("Error")

        viewModel.updateStartingPrice("5")

        assertNull(viewModel.uiState.value.errorMessage)
    }

    @Test
    fun `cambiar la fecha limpia el mensaje de error`() {
        val viewModel = loadedViewModel()
        viewModel.showError("Error")

        viewModel.updateStartDateTime(LocalDate.now().plusDays(3), LocalTime.of(12, 0))

        assertNull(viewModel.uiState.value.errorMessage)
    }

    @Test
    fun `showError publica el mensaje`() {
        val viewModel = loadedViewModel()

        viewModel.showError("Algo falla")

        assertEquals("Algo falla", viewModel.uiState.value.errorMessage)
    }

    // ---------- Guardado: validaciones ----------

    @Test
    fun `no guarda con precio invalido`() {
        val viewModel = loadedViewModel()

        viewModel.updateStartingPrice("")
        viewModel.saveChanges()
        assertNotNull(viewModel.uiState.value.errorMessage)

        viewModel.updateStartingPrice("0")
        viewModel.saveChanges()
        assertNotNull(viewModel.uiState.value.errorMessage)

        assertEquals(0, repository.updateCalls)
        assertFalse(viewModel.uiState.value.isSaved)
    }

    @Test
    fun `ningun formato de precio invalido llega al repositorio`() {
        val viewModel = loadedViewModel()

        listOf("", "0", ".", ",", "0,00", "1.2.3", "1,2,3").forEach { invalid ->
            viewModel.updateStartingPrice(invalid)
            viewModel.saveChanges()

            assertEquals(
                "Precio '$invalid'",
                "Introduce un precio inicial válido.",
                viewModel.uiState.value.errorMessage
            )
        }

        assertEquals(0, repository.updateCalls)
    }

    @Test
    fun `acepta precio con coma o con punto`() {
        val withComma = loadedViewModel()
        withComma.updateStartingPrice("12,5")
        withComma.saveChanges()
        assertEquals(12.5, repository.lastUpdate!!.minPrize, 0.0001)

        val withDot = loadedViewModel()
        withDot.updateStartingPrice("12.5")
        withDot.saveChanges()
        assertEquals(12.5, repository.lastUpdate!!.minPrize, 0.0001)

        val integer = loadedViewModel()
        integer.updateStartingPrice("7")
        integer.saveChanges()
        assertEquals(7.0, repository.lastUpdate!!.minPrize, 0.0001)
    }

    @Test
    fun `no guarda si la nueva fecha de inicio ya ha pasado`() {
        val viewModel = loadedViewModel()

        viewModel.updateStartDateTime(LocalDate.now().minusDays(1), LocalTime.of(10, 0))
        viewModel.saveChanges()

        assertNotNull(viewModel.uiState.value.errorMessage)
        assertEquals(0, repository.updateCalls)
    }

    @Test
    fun `tras un error de fecha pasada se puede corregir y guardar`() {
        val viewModel = loadedViewModel()

        viewModel.updateStartDateTime(LocalDate.now().minusDays(1), LocalTime.of(10, 0))
        viewModel.saveChanges()
        assertEquals(0, repository.updateCalls)

        viewModel.updateStartDateTime(LocalDate.now().plusDays(3), LocalTime.of(10, 0))
        viewModel.saveChanges()

        assertEquals(1, repository.updateCalls)
        assertTrue(viewModel.uiState.value.isSaved)
        assertNull(viewModel.uiState.value.errorMessage)
    }

    @Test
    fun `permite guardar si la fecha original esta en el pasado y no se toca`() {
        val startedAt = System.currentTimeMillis() - 60_000L
        val viewModel = loadedViewModel(detail(startedAt = startedAt))

        viewModel.saveChanges()

        assertEquals(1, repository.updateCalls)
        assertEquals(
            Instant.ofEpochMilli(startedAt).toString(),
            repository.lastUpdate?.startedAt
        )
        assertTrue(viewModel.uiState.value.isSaved)
    }

    @Test
    fun `no guarda si la subasta no es editable`() {
        val viewModel = loadedViewModel(detail(status = AuctionStatus.FINISHED))

        viewModel.saveChanges()

        assertEquals(0, repository.updateCalls)
    }

    @Test
    fun `no guarda ninguna subasta que no sea proxima`() {
        listOf(AuctionStatus.ACTIVE, AuctionStatus.FINISHED).forEach { status ->
            loadedViewModel(detail(status = status)).saveChanges()
        }

        assertEquals(0, repository.updateCalls)
    }

    @Test
    fun `no guarda mientras la subasta se esta cargando`() {
        // Sin llamar a start(): el estado inicial sigue en isLoading = true.
        val viewModel = createViewModel()

        viewModel.saveChanges()

        assertEquals(0, repository.updateCalls)
    }

    @Test
    fun `si la carga fallo no se puede guardar`() {
        repository.loadError = RuntimeException("sin red")
        val viewModel = createViewModel()
        viewModel.start()

        viewModel.saveChanges()

        assertEquals(0, repository.updateCalls)
        assertFalse(viewModel.uiState.value.isSaved)
    }

    // ---------- Guardado: envío ----------

    @Test
    fun `guarda con los datos del formulario`() {
        val viewModel = loadedViewModel()
        val newDate = LocalDate.now().plusDays(5)

        viewModel.updateStartingPrice("12,5")
        viewModel.updateDescription("  Nueva descripcion  ")
        viewModel.updateDuration(5)
        viewModel.updateStartDateTime(newDate, LocalTime.of(18, 0))
        viewModel.saveChanges()

        val request = repository.lastUpdate
        assertNotNull(request)
        assertEquals(AUCTION_ID, request!!.auctionId)
        assertEquals(12.5, request.minPrize, 0.0001)
        assertEquals("Nueva descripcion", request.description)
        assertEquals(5, request.durationInDays)
        // La fecha se envía en UTC (ISO-8601).
        assertTrue(request.startedAt.endsWith("Z"))
        assertTrue(viewModel.uiState.value.isSaved)
        assertFalse(viewModel.uiState.value.isSaving)
    }

    @Test
    fun `la nueva fecha de inicio se envia en UTC`() {
        val viewModel = loadedViewModel()
        val date = LocalDate.now().plusDays(5)

        viewModel.updateStartDateTime(date, LocalTime.of(18, 0))
        viewModel.saveChanges()

        val expected = LocalDateTime.of(date, LocalTime.of(18, 0))
            .atZone(ZoneId.systemDefault())
            .toInstant()
            .toString()
        assertEquals(expected, repository.lastUpdate?.startedAt)
    }

    @Test
    fun `guardar sin tocar nada reenvia los valores originales`() {
        val startedAt = System.currentTimeMillis() + 2 * DAY_MILLIS
        val viewModel = loadedViewModel(
            detail(
                minPrize = 10.0,
                description = "Descripcion",
                durationDays = 3,
                startedAt = startedAt
            )
        )

        viewModel.saveChanges()

        val request = repository.lastUpdate
        assertNotNull(request)
        assertEquals(AUCTION_ID, request!!.auctionId)
        assertEquals(10.0, request.minPrize, 0.0001)
        assertEquals("Descripcion", request.description)
        assertEquals(3, request.durationInDays)
        assertEquals(Instant.ofEpochMilli(startedAt).toString(), request.startedAt)
    }

    @Test
    fun `una descripcion en blanco se envia como cadena vacia`() {
        val viewModel = loadedViewModel()

        viewModel.updateDescription("   ")
        viewModel.saveChanges()

        // Nunca null: con null el campo se omite del JSON y el backend
        // entiende "no cambiar la descripción".
        assertEquals("", repository.lastUpdate?.description)
    }

    @Test
    fun `vaciar una descripcion existente envia cadena vacia`() {
        val viewModel = loadedViewModel(detail(description = "Descripcion antigua"))

        viewModel.updateDescription("")
        viewModel.saveChanges()

        val request = repository.lastUpdate
        assertNotNull(request)
        assertNotNull(request!!.description)
        assertEquals("", request.description)
    }

    @Test
    fun `una descripcion nula se reenvia como cadena vacia`() {
        val viewModel = loadedViewModel(detail(description = null))

        viewModel.saveChanges()

        assertEquals("", repository.lastUpdate?.description)
    }

    @Test
    fun `una descripcion solo con espacios y saltos de linea se envia vacia`() {
        val viewModel = loadedViewModel()

        viewModel.updateDescription(" \n\t \n ")
        viewModel.saveChanges()

        assertEquals("", repository.lastUpdate?.description)
    }

    @Test
    fun `la descripcion conserva los saltos de linea interiores`() {
        val viewModel = loadedViewModel()

        viewModel.updateDescription("Linea 1\nLinea 2")
        viewModel.saveChanges()

        assertEquals("Linea 1\nLinea 2", repository.lastUpdate?.description)
    }

    @Test
    fun `onSavedHandled limpia el flag de guardado`() {
        val viewModel = loadedViewModel()
        viewModel.saveChanges()
        assertTrue(viewModel.uiState.value.isSaved)

        viewModel.onSavedHandled()

        assertFalse(viewModel.uiState.value.isSaved)
    }

    @Test
    fun `guardar con exito limpia un error previo`() {
        val viewModel = loadedViewModel()
        viewModel.showError("Error viejo")

        viewModel.saveChanges()

        assertTrue(viewModel.uiState.value.isSaved)
        assertNull(viewModel.uiState.value.errorMessage)
    }

    @Test
    fun `si falla el guardado muestra error y permite reintentar`() {
        val viewModel = loadedViewModel()
        repository.updateError = RuntimeException("500")

        viewModel.saveChanges()

        var state = viewModel.uiState.value
        assertFalse(state.isSaving)
        assertFalse(state.isSaved)
        assertNotNull(state.errorMessage)

        repository.updateError = null
        viewModel.saveChanges()

        state = viewModel.uiState.value
        assertTrue(state.isSaved)
        assertNull(state.errorMessage)
        assertEquals(2, repository.updateCalls)
    }

    @Test
    fun `si falla el guardado se conserva lo que el usuario habia editado`() {
        val viewModel = loadedViewModel()
        repository.updateError = RuntimeException("500")
        viewModel.updateStartingPrice("99")
        viewModel.updateDescription("Mi texto")
        viewModel.updateDuration(6)

        viewModel.saveChanges()

        val state = viewModel.uiState.value
        assertEquals("No se han podido guardar los cambios.", state.errorMessage)
        assertEquals("99", state.startingPrice)
        assertEquals("Mi texto", state.description)
        assertEquals(6, state.durationInDays)
    }

    @Test
    fun `no lanza dos guardados a la vez`() {
        val viewModel = loadedViewModel()
        val gate = CompletableDeferred<Unit>()
        repository.updateGate = gate

        viewModel.saveChanges()
        assertTrue(viewModel.uiState.value.isSaving)

        viewModel.saveChanges()
        assertEquals(1, repository.updateCalls)

        gate.complete(Unit)
        assertFalse(viewModel.uiState.value.isSaving)
        assertTrue(viewModel.uiState.value.isSaved)
    }

    // ---------- Fixtures ----------

    private fun detail(
        status: AuctionStatus = AuctionStatus.UPCOMING,
        minPrize: Double = 10.0,
        description: String? = "Descripcion",
        durationDays: Int = 3,
        startedAt: Long = System.currentTimeMillis() + 2 * DAY_MILLIS
    ) = AuctionDetail(
        id = AUCTION_ID,
        status = status,
        cardName = "Piplup",
        cardImage = null,
        cardCategory = CardCategory.POKEMON,
        cardCollection = CardCollection.POKEMON_151,
        cardNumber = 393,
        cardState = CardCondition.GOOD,
        minPrize = minPrize,
        increment = 1.0,
        lastBid = null,
        bidCount = 0,
        startedAt = startedAt,
        endsAt = startedAt + durationDays * DAY_MILLIS,
        description = description,
        creatorId = "user-1",
        creatorUsername = "PokeCollector",
        creatorAvatarNum = 1,
        isFavorite = false
    )

    private companion object {
        const val AUCTION_ID = "auction-1"
        const val DAY_MILLIS = 86_400_000L
    }
}

/**
 * Repositorio falso: solo implementa lo que usa el ViewModel.
 */
private class FakeAuctionRepository : AuctionRepository {

    var detail: AuctionDetail? = null
    var loadError: Throwable? = null
    var loadGate: CompletableDeferred<Unit>? = null
    var loadCalls = 0

    var updateError: Throwable? = null
    var updateGate: CompletableDeferred<Unit>? = null
    var updateCalls = 0
    var lastUpdate: UpdateAuction? = null

    override suspend fun getAuctionById(auctionId: String): AuctionDetail {
        loadCalls++
        loadGate?.await()
        loadError?.let { throw it }
        return requireNotNull(detail) { "detail no configurado en el test" }
    }

    override suspend fun updateAuction(request: UpdateAuction) {
        updateCalls++
        lastUpdate = request
        updateGate?.await()
        updateError?.let { throw it }
    }

    // ---- Sin uso en estos tests ----
    override val favorites: StateFlow<List<AuctionSummary>>
        get() = unused()
    override val favoriteNotificationModes: StateFlow<Map<String, NotificationMode>>
        get() = unused()

    override suspend fun getAllAuctions(sort: AuctionSort): List<AuctionSummary> = unused()
    override suspend fun createAuction(request: CreateAuction): Auction = unused()
    override suspend fun getBoostBalance(): Double = unused()
    override suspend fun boostAuction(auctionId: String): Double = unused()
    override suspend fun placeBid(auctionId: String, amount: Double): Bid = unused()
    override suspend fun getBidHistory(auctionId: String): List<BidHistoryItem> = unused()
    override suspend fun getMyAuctions(): List<AuctionActivity> = unused()
    override suspend fun getMyBids(): List<AuctionActivity> = unused()
    override suspend fun getFavorites(): List<AuctionSummary> = unused()
    override suspend fun removeFavorite(auctionId: String) = unused()
    override suspend fun addFavoriteNotificationMode(
        auction: AuctionSummary,
        mode: NotificationMode
    ) = unused()
    override suspend fun addFavoriteNotificationMode(
        auctionId: String,
        mode: NotificationMode
    ) = unused()
    override suspend fun changeFavoriteNotificationMode(
        auctionId: String,
        mode: NotificationMode
    ) = unused()

    private fun unused(): Nothing = error("No se usa en estos tests")
}