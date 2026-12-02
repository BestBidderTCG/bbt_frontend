package com.gps_g6.bestbiddertcg.feature.favorites.presentation

import com.gps_g6.bestbiddertcg.feature.auction.domain.model.AuctionSummary
import com.gps_g6.bestbiddertcg.feature.auction.domain.model.NotificationMode
import com.gps_g6.bestbiddertcg.feature.auction.domain.usecase.GetFavoritesUseCase
import com.gps_g6.bestbiddertcg.feature.auction.domain.usecase.ManageFavoriteAuctionUseCase
import com.gps_g6.bestbiddertcg.feature.card.domain.model.CardCategory
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class FavoritesViewModelTest {

    private val categoryA = CardCategory.POKEMON
    private val categoryB = CardCategory.entries.first { it != CardCategory.POKEMON }

    private val favoritesFlow = MutableStateFlow<List<AuctionSummary>>(emptyList())

    private val notificationModesFlow =
        MutableStateFlow<Map<String, NotificationMode>>(emptyMap())
    private val manage = mockk<ManageFavoriteAuctionUseCase>(relaxed = true) {
        every { favorites } returns favoritesFlow
        every { notificationModes } returns notificationModesFlow
    }
    private val getFavorites = mockk<GetFavoritesUseCase>(relaxed = true)

    // Solo necesitamos id y categoría.
    private fun auction(auctionId: String, category: CardCategory?): AuctionSummary =
        mockk {
            every { id } returns auctionId
            every { cardCategory } returns category
        }

    @Before
    fun setUp() {
        Dispatchers.setMain(StandardTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun viewModel() = FavoritesViewModel(getFavorites, manage)

    private fun kotlinx.coroutines.test.TestScope.collectAuctions(vm: FavoritesViewModel) {
        // `auctions` usa WhileSubscribed: hace falta un colector para que emita.
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            vm.auctions.collect {}
        }
    }

    @Test
    fun withoutCategory_showsAllFavorites() = runTest {
        favoritesFlow.value = listOf(auction("1", categoryA), auction("2", categoryB))
        val vm = viewModel()
        collectAuctions(vm)
        advanceUntilIdle()

        assertEquals(listOf("1", "2"), vm.auctions.value.map { it.id })
    }

    @Test
    fun withCategory_showsOnlyThatCategory() = runTest {
        favoritesFlow.value = listOf(
            auction("1", categoryA),
            auction("2", categoryB),
            auction("3", categoryA)
        )
        val vm = viewModel()
        collectAuctions(vm)

        vm.onCategorySelected(categoryA)
        advanceUntilIdle()

        assertEquals(listOf("1", "3"), vm.auctions.value.map { it.id })
    }

    @Test
    fun selectingAll_afterCategory_showsEverythingAgain() = runTest {
        favoritesFlow.value = listOf(auction("1", categoryA), auction("2", categoryB))
        val vm = viewModel()
        collectAuctions(vm)

        vm.onCategorySelected(categoryA)
        vm.onCategorySelected(null)
        advanceUntilIdle()

        assertEquals(listOf("1", "2"), vm.auctions.value.map { it.id })
    }

    @Test
    fun removingFavorite_updatesFilteredList() = runTest {
        favoritesFlow.value = listOf(auction("1", categoryA), auction("2", categoryA))
        val vm = viewModel()
        collectAuctions(vm)
        vm.onCategorySelected(categoryA)
        advanceUntilIdle()

        // El repositorio quita la subasta y emite la lista nueva.
        favoritesFlow.value = favoritesFlow.value.filterNot { it.id == "1" }
        advanceUntilIdle()

        assertEquals(listOf("2"), vm.auctions.value.map { it.id })
    }

    @Test
    fun onHeartClick_callsRemoveWithAuctionId() = runTest {
        val vm = viewModel()

        vm.onHeartClick("42")
        advanceUntilIdle()

        coVerify { manage.invoke("42") }
    }

    @Test
    fun notificationModes_exposesRepositoryModes() = runTest {
        notificationModesFlow.value = mapOf(
            "1" to NotificationMode.NONE,
            "2" to NotificationMode.ALL
        )

        val vm = viewModel()
        advanceUntilIdle()

        assertEquals(
            notificationModesFlow.value,
            vm.notificationModes.value
        )
    }

    @Test
    fun updateNotificationMode_callsUseCase() = runTest {
        val vm = viewModel()

        vm.updateNotificationMode("42", NotificationMode.ALL)
        advanceUntilIdle()

        coVerify(exactly = 1) {
            manage.update("42", NotificationMode.ALL)
        }
    }

    @Test
    fun updateNotificationMode_doesNotChangeStateWhenUpdateFails() = runTest {
        notificationModesFlow.value =
            mapOf("42" to NotificationMode.BASIC)

        coEvery {
            manage.update("42", NotificationMode.ALL)
        } throws RuntimeException("backend error")

        val vm = viewModel()

        vm.updateNotificationMode("42", NotificationMode.ALL)
        advanceUntilIdle()

        assertEquals(
            NotificationMode.BASIC,
            vm.notificationModes.value["42"]
        )
    }

    @Test
    fun successfulRefresh_returnsTrue() = runTest {
        val vm = viewModel()
        advanceUntilIdle()

        val result = vm.loadAuctions()
        advanceUntilIdle()

        assertTrue(result.await())
        assertFalse(vm.isLoading.value)
        assertEquals(null, vm.error.value)

        coVerify(exactly = 2) {
            getFavorites.invoke()
        }
    }

    @Test
    fun failedRefresh_returnsFalse() = runTest {
        val vm = viewModel()
        advanceUntilIdle()

        coEvery {
            getFavorites.invoke()
        } throws java.io.IOException("Network error")

        val result = vm.loadAuctions()
        advanceUntilIdle()

        assertFalse(result.await())
        assertFalse(vm.isLoading.value)
        assertNotNull(vm.error.value)
    }

}