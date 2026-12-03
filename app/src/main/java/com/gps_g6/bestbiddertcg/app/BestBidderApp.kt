package com.gps_g6.bestbiddertcg.app

import com.gps_g6.bestbiddertcg.feature.auction.presentation.components.BoostAuctionDialog
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gps_g6.bestbiddertcg.R
import com.gps_g6.bestbiddertcg.core.ui.components.AppTopBar
import com.gps_g6.bestbiddertcg.core.ui.components.CreateActionBottomSheet
import com.gps_g6.bestbiddertcg.feature.auction.presentation.detail.AuctionDetailViewModel
import com.gps_g6.bestbiddertcg.feature.auction.presentation.detail.AuctionDetailViewModelFactory
import com.gps_g6.bestbiddertcg.feature.profile.di.ProfileModule
import com.gps_g6.bestbiddertcg.feature.auction.presentation.detail.AuctionDetailScreen
import com.gps_g6.bestbiddertcg.feature.auction.presentation.history.BidHistoryScreen
import com.gps_g6.bestbiddertcg.feature.auction.domain.model.BidHistoryItem
import com.gps_g6.bestbiddertcg.core.ui.components.BottomNavigationBar
import com.gps_g6.bestbiddertcg.core.ui.components.ConfirmationDialog
import com.gps_g6.bestbiddertcg.core.ui.components.MainTopBar
import com.gps_g6.bestbiddertcg.feature.auction.data.AuctionModule
import com.gps_g6.bestbiddertcg.feature.auction.presentation.bid.PlaceBidRoute
import com.gps_g6.bestbiddertcg.feature.auction.presentation.bid.PlaceBidViewModel
import com.gps_g6.bestbiddertcg.feature.auction.presentation.bid.PlaceBidViewModelFactory
import com.gps_g6.bestbiddertcg.feature.auction.presentation.create.CreateAuctionRoute
import com.gps_g6.bestbiddertcg.feature.auction.presentation.update.UpdateAuctionRoute
import com.gps_g6.bestbiddertcg.feature.card.presentation.create.AddCardRoute
import com.gps_g6.bestbiddertcg.feature.card.presentation.details.MyCardDetailsRoute
import com.gps_g6.bestbiddertcg.feature.explore.presentation.ExploreScreen
import com.gps_g6.bestbiddertcg.feature.explore.presentation.ExploreViewModel
import com.gps_g6.bestbiddertcg.feature.explore.presentation.ExploreViewModelFactory
import com.gps_g6.bestbiddertcg.feature.favorites.presentation.FavoritesScreen
import com.gps_g6.bestbiddertcg.feature.notification.domain.model.NotificationDestination
import com.gps_g6.bestbiddertcg.feature.favorites.presentation.FavoritesViewModel
import com.gps_g6.bestbiddertcg.feature.favorites.presentation.FavoritesViewModelFactory
import com.gps_g6.bestbiddertcg.feature.profile.presentation.ProfileRoute
import com.gps_g6.bestbiddertcg.feature.wallet.di.WalletModule
import com.gps_g6.bestbiddertcg.feature.social.di.SocialModule
import com.gps_g6.bestbiddertcg.feature.social.presentation.*
import com.gps_g6.bestbiddertcg.feature.social.presentation.components.SocialLoadState
import com.gps_g6.bestbiddertcg.feature.auction.domain.usecase.GetFavoritesUseCase
import com.gps_g6.bestbiddertcg.feature.auction.domain.usecase.ManageFavoriteAuctionUseCase
import com.gps_g6.bestbiddertcg.feature.realtime.domain.model.RealtimeEvent
import com.gps_g6.bestbiddertcg.feature.realtime.domain.model.RealtimeEventType
import com.gps_g6.bestbiddertcg.feature.realtime.domain.model.RealtimePayloadKeys
import com.gps_g6.bestbiddertcg.feature.realtime.presentation.RealtimeInvalidationTracker
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

private sealed interface MainOverlay {
    data class Community(val tab: CommunityTab) : MainOverlay
    data class Collector(val user: CollectorUiModel) : MainOverlay
    data class Auction(val id: String) : MainOverlay
    data class PublicCard(val id: String) : MainOverlay
    data object OwnProfile : MainOverlay
}

/**
 * Página principal de la aplicación.
 */
@Composable
fun BestBidderApp(
    invalidations: RealtimeInvalidationTracker,
    realtimeEvents: Flow<RealtimeEvent>,
    connectionGeneration: Long,
    onSettingsClick: () -> Unit = {},
    onCardClick: (String) -> Unit = {},
    onEditProfileClick: () -> Unit = {},
    onWalletClick: () -> Unit = {},
    notificationDestination: NotificationDestination? = null,
    onNotificationHandled: () -> Unit = {},
    pendingAuctionId: String? = null,
    onPendingAuctionHandled: () -> Unit = {}
) {
    val pagerState = rememberPagerState(
        initialPage = AppPage.EXPLORE.ordinal,
        pageCount = { AppPage.entries.size }
    )

    val scope = rememberCoroutineScope()

    var isCreatingAuction by rememberSaveable {
        mutableStateOf(false)
    }

    var showCreateActions by rememberSaveable {
        mutableStateOf(false)
    }

    var isAddingCard by rememberSaveable {
        mutableStateOf(false)
    }

    // Gestiona la navegación de Social y los detalles de subastas.
    var overlays by remember {
        mutableStateOf<List<MainOverlay>>(emptyList())
    }

    var isPlacingBid by rememberSaveable {
        mutableStateOf(false)
    }

    val overlay = overlays.lastOrNull()
    val saveableHolder = rememberSaveableStateHolder()

    var pendingUnfollow by remember {
        mutableStateOf<CollectorUiModel?>(null)
    }

    fun open(destination: MainOverlay) {
        overlays = overlays + destination
    }

    fun back() {
        saveableHolder.removeState("overlay-${overlays.size}")
        overlays = overlays.dropLast(1)
    }

    // Acciones de los estados vacíos del perfil. Si el perfil está abierto como
    // overlay hay que cerrarlo primero, porque los formularios solo se muestran
    // cuando no hay overlay.
    fun startAddCard() {
        overlays = emptyList()
        isAddingCard = true
    }

    fun startCreateAuction() {
        overlays = emptyList()
        isCreatingAuction = true
    }

    fun goToExplore() {
        overlays = emptyList()
        scope.launch {
            pagerState.animateScrollToPage(AppPage.EXPLORE.ordinal)
        }
    }

    LaunchedEffect(pendingAuctionId) {
        pendingAuctionId?.let { auctionId ->
            open(MainOverlay.Auction(auctionId))
            onPendingAuctionHandled()
        }
    }

    LaunchedEffect(notificationDestination) {
        val destination = notificationDestination
            ?: return@LaunchedEffect

        val newOverlay = when (destination) {
            is NotificationDestination.Auction -> {
                MainOverlay.Auction(destination.auctionId)
            }

            is NotificationDestination.UserProfile -> {
                MainOverlay.Collector(
                    CollectorUiModel(
                        id = destination.userId,
                        username = "",
                        avatarNum = null
                    )
                )
            }
        }

        // Cerramos posibles formularios o flujos anteriores
        isCreatingAuction = false
        isAddingCard = false
        isPlacingBid = false
        showCreateActions = false

        // Abrimos el destino de la notificación
        // Sustituimos el overlay anterior para evitar acumular
        // pantallas independientes al pulsar varias notificaciones
        overlays = listOf(newOverlay)

        onNotificationHandled()
    }

    val settledPage = AppPage.entries[pagerState.settledPage]
    val topBarTitle = stringResource(settledPage.titleRes)

    // ViewModel de Explore.
    val exploreViewModel: ExploreViewModel = viewModel(
        factory = ExploreViewModelFactory(
            AuctionModule.auctionRepository
        )
    )

    val favoriteViewModel: FavoritesViewModel = viewModel(
        factory = FavoritesViewModelFactory(
            getFavoritesUseCase = GetFavoritesUseCase(AuctionModule.auctionRepository),
            manageFavoriteAuctionsUseCase = ManageFavoriteAuctionUseCase(AuctionModule.auctionRepository)
        )
    )

    // ViewModel de Social.
    val socialViewModel: SocialViewModel = viewModel(
        factory = SocialViewModelFactory(
            SocialModule.repository
        )
    )

    LaunchedEffect(settledPage, overlay, invalidations, exploreViewModel) {
        if (settledPage != AppPage.EXPLORE || overlay != null) {
            return@LaunchedEffect
        }

        snapshotFlow { invalidations.exploreRevision }.collect {
            while (true) {
                val revision = invalidations.pendingExplore() ?: break
                val success = exploreViewModel.loadAuctions().await()
                if (!success) break
                invalidations.confirmExplore(revision)
            }
        }
    }

    LaunchedEffect(settledPage, overlay, invalidations, favoriteViewModel) {
        if (settledPage != AppPage.FAVORITES || overlay != null) {
            return@LaunchedEffect
        }

        snapshotFlow { invalidations.favoritesRevision }.collect {
            while (true) {
                val revision = invalidations.pendingFavorites() ?: break
                val success = favoriteViewModel.loadAuctions().await()
                if (!success) break
                invalidations.confirmFavorites(revision)
            }
        }
    }

    val social by socialViewModel.uiState.collectAsState()

    val feed = social.feed

    val followingIds = feed.following.map { it.id }.toSet()
    val followerIds = feed.followers.map { it.id }.toSet()

    val followingCount = feed.stats.followingCount
        .coerceIn(0L, Int.MAX_VALUE.toLong())
        .toInt()

    val followersCount = feed.stats.followersCount
        .coerceIn(0L, Int.MAX_VALUE.toLong())
        .toInt()

    val snackbar = remember {
        SnackbarHostState()
    }

    val socialSelected = settledPage == AppPage.SOCIAL

    LaunchedEffect(settledPage, overlay, invalidations, socialViewModel) {
        if (settledPage != AppPage.SOCIAL || overlay != null) {
            return@LaunchedEffect
        }

        snapshotFlow { invalidations.socialRevision }.collect {
            if (invalidations.pendingSocial() == null) {
                socialViewModel.loadFeedIfIdle()
                return@collect
            }

            while (true) {
                val revision = invalidations.pendingSocial() ?: break
                val success = socialViewModel.loadFeed().await()
                if (!success) break
                invalidations.confirmSocial(revision)
            }
        }
    }

    // Muestra los errores de las acciones sociales.
    LaunchedEffect(social.actionError) {
        social.actionError?.let {
            snackbar.showSnackbar(it)
            socialViewModel.clearActionError()
        }
    }

    // Navegación hacia atrás de los overlays.
    BackHandler(enabled = overlay != null && !isPlacingBid) {
        back()
    }

    Scaffold(
        snackbarHost = {
            SnackbarHost(snackbar)
        },
        topBar = {
            if (
                !isCreatingAuction &&
                !isAddingCard &&
                !isPlacingBid &&
                overlay == null
            ) {
                MainTopBar(
                    title = topBarTitle,
                    onSettingsClick = onSettingsClick
                )
            }
        },
        bottomBar = {
            if (
                !isCreatingAuction &&
                !isAddingCard &&
                !isPlacingBid &&
                overlay == null
            ) {
                BottomNavigationBar(
                    selectedPage = AppPage.entries[pagerState.currentPage],
                    onPageSelected = { page ->
                        scope.launch {
                            pagerState.animateScrollToPage(page.ordinal)
                        }
                    },
                    onAddClick = {
                        showCreateActions = true
                    }
                )
            }
        }
    ) { innerPadding ->

        if (overlay != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                saveableHolder.SaveableStateProvider(
                    "overlay-${overlays.size}"
                ) {
                    when (overlay) {

                        is MainOverlay.Community -> {
                            CommunityScreen(
                                selectedTab = overlay.tab,
                                onTabSelected = {
                                    overlays = overlays.dropLast(1) +
                                            MainOverlay.Community(it)
                                },
                                followingIds = followingIds,
                                followerIds = followerIds,
                                onBackClick = {
                                    back()
                                },
                                onCollectorClick = {
                                    open(MainOverlay.Collector(it))
                                },
                                onFollowClick = {
                                    pendingUnfollow = it
                                },
                                collectors = (feed.following + feed.followers)
                                    .distinctBy { it.id }
                                    .map { it.toUi() },
                                followingCount = followingCount,
                                followersCount = followersCount,
                                loading = social.loading,
                                error = social.error,
                                followEnabled = !social.changingFollow &&
                                        !social.loading,
                                onRetry = socialViewModel::loadFeed
                            )
                        }

                        is MainOverlay.Collector -> {
                            val collectorId = overlay.user.id

                            LaunchedEffect(collectorId) {
                                socialViewModel.loadCollector(collectorId)
                            }

                            LaunchedEffect(realtimeEvents, collectorId) {
                                realtimeEvents.collect { event ->
                                    if (
                                        event.type == RealtimeEventType.FOLLOWERS_CHANGED &&
                                        event.data[RealtimePayloadKeys.USER_ID] == collectorId
                                    ) {
                                        socialViewModel.loadCollector(collectorId)
                                    }
                                }
                            }

                            val publicProfile = social.collector
                                ?.takeIf { it.id == collectorId }

                            val collectorError = social.collectorError
                                .takeIf {
                                    social.collectorId == collectorId
                                }

                            if (
                                publicProfile == null ||
                                collectorError != null
                            ) {
                                Column {
                                    AppTopBar(
                                        title = overlay.user.username,
                                        navigationIcon = R.drawable.ic_arrow_back,
                                        navigationDescription = stringResource(
                                            R.string.common_back
                                        ),
                                        onNavigationClick = {
                                            back()
                                        }
                                    )

                                    SocialLoadState(
                                        loading = social.collectorId != collectorId ||
                                                social.collectorLoading,
                                        error = collectorError,
                                        onRetry = {
                                            socialViewModel.loadCollector(
                                                collectorId
                                            )
                                        }
                                    )
                                }
                            } else {
                                val collector = CollectorUiModel(
                                    collectorId,
                                    publicProfile.username,
                                    publicProfile.avatarNum
                                )

                                CollectorProfileScreen(
                                    collector = collector,
                                    following = publicProfile.stats.following,
                                    onBackClick = {
                                        back()
                                    },
                                    onFollowClick = {
                                        if (publicProfile.stats.following) {
                                            pendingUnfollow = collector
                                        } else {
                                            socialViewModel.setFollowing(
                                                collectorId,
                                                true
                                            )
                                        }
                                    },
                                    profile = publicProfile.toProfileUi(),
                                    bids = publicProfile.bids.map {
                                        it.toUi()
                                    },
                                    auctionsUnavailable = publicProfile.auctionsUnavailable,
                                    onRetryAuctions = {
                                        socialViewModel.loadCollector(
                                            collectorId
                                        )
                                    },
                                    followEnabled = !social.changingFollow &&
                                            !social.collectorLoading,
                                    onCardClick = {
                                        open(
                                            MainOverlay.PublicCard(it.id)
                                        )
                                    },
                                    onAuctionClick = {
                                        open(
                                            MainOverlay.Auction(it.auctionId)
                                        )
                                    }
                                )
                            }
                        }

                        is MainOverlay.Auction -> {
                            val auctionId = overlay.id
                            var showingHistory by rememberSaveable(auctionId) {
                                mutableStateOf(false)
                            }

                            // Pantalla de edición de la subasta (solo propias y próximas).
                            var isEditingAuction by rememberSaveable(auctionId) {
                                mutableStateOf(false)
                            }

                            val detailViewModel: AuctionDetailViewModel = viewModel(
                                key = "auction_detail_$auctionId",
                                factory = AuctionDetailViewModelFactory(
                                    getAuctionDetailUseCase = AuctionModule.getAuctionDetailUseCase,
                                    manageFavoriteAuctionUseCase = AuctionModule.manageFavoriteAuctionUseCase,
                                    profileManager = ProfileModule.profileManager,
                                    getAuctionBidHistoryUseCase = AuctionModule.getAuctionBidHistoryUseCase,
                                    getBoostBalanceUseCase = AuctionModule.getBoostBalanceUseCase,
                                    boostAuctionUseCase = AuctionModule.boostAuctionUseCase
                                )
                            )

                            val detailUiState by detailViewModel.uiState.collectAsState()
                            val boostDialog by detailViewModel.boostDialog.collectAsState()
                            val boostCompleted by detailViewModel.boostCompleted.collectAsState()

                            LaunchedEffect(detailUiState.auctionId, detailUiState.boosted) {
                                if (detailUiState.auctionId == auctionId && detailUiState.boosted) {
                                    exploreViewModel.markAuctionBoosted(auctionId)
                                    socialViewModel.markAuctionBoosted(auctionId)
                                }
                            }

                            LaunchedEffect(boostCompleted) {
                                if (boostCompleted) {
                                    exploreViewModel.onAuctionBoosted(auctionId)
                                    socialViewModel.markAuctionBoosted(auctionId)
                                    WalletModule.balanceManager.refresh()
                                    detailViewModel.onBoostCompletedHandled()
                                }
                            }

                            LaunchedEffect(auctionId, connectionGeneration) {
                                detailViewModel.loadAuction(auctionId)
                            }

                            LaunchedEffect(realtimeEvents, auctionId, detailViewModel) {
                                realtimeEvents.collect { event ->
                                    if (isEditingAuction) return@collect

                                    val affectsAuction = when (event.type) {
                                        RealtimeEventType.AUCTION_UPDATED,
                                        RealtimeEventType.AUCTION_STARTED,
                                        RealtimeEventType.AUCTION_ENDED,
                                        RealtimeEventType.BID_PLACED -> {
                                            event.data[RealtimePayloadKeys.AUCTION_ID] == auctionId
                                        }

                                        else -> false
                                    }

                                    if (affectsAuction) {
                                        detailViewModel.loadAuction(auctionId, force = true)
                                    }
                                }
                            }

                            // Permite acceder al perfil público del vendedor.
                            val sellerClick: (() -> Unit)? = detailUiState.sellerId
                                ?.takeIf {
                                    !detailUiState.isLoading &&
                                            !detailUiState.isOwner &&
                                            detailUiState.errorMessage == null
                                }
                                ?.let { sellerId ->
                                    {
                                        open(
                                            MainOverlay.Collector(
                                                CollectorUiModel(
                                                    sellerId,
                                                    detailUiState.sellerName,
                                                    detailUiState.sellerAvatar.takeIf {
                                                        it > 0
                                                    }
                                                )
                                            )
                                        )
                                    }
                                }

                            val bidderClick: (BidHistoryItem) -> Unit = { bidder ->
                                if (bidder.bidderId == detailUiState.currentUserId) {
                                    open(MainOverlay.OwnProfile)
                                } else {
                                    open(
                                        MainOverlay.Collector(
                                            CollectorUiModel(
                                                bidder.bidderId,
                                                bidder.bidderName,
                                                bidder.bidderAvatar
                                            )
                                        )
                                    )
                                }
                            }

                            BackHandler(enabled = showingHistory && !isPlacingBid) {
                                showingHistory = false
                            }

                            if (isPlacingBid) {

                                // ViewModel de las pujas.
                                val placeBidViewModel: PlaceBidViewModel = viewModel(
                                    key = "place_bid_$auctionId",
                                    factory = PlaceBidViewModelFactory(
                                        placeBidUseCase = AuctionModule.placeBidUseCase,
                                        getAuctionDetailUseCase = AuctionModule.getAuctionDetailUseCase,
                                        getWalletBalanceUseCase = WalletModule.getWalletBalanceUseCase,
                                        balanceManager = WalletModule.balanceManager
                                    )
                                )

                                // Cierra la pantalla de pujas y actualiza
                                // el detalle si la subasta ha cambiado.
                                val closeBidScreen: () -> Unit = {
                                    val bidState =
                                        placeBidViewModel.uiState.value

                                    isPlacingBid = false

                                    if (
                                        bidState.hasOutbid ||
                                        bidState.isAuctionFinished
                                    ) {
                                        detailViewModel.loadAuction(auctionId, force = true)
                                    }
                                }

                                BackHandler {
                                    closeBidScreen()
                                }

                                PlaceBidRoute(
                                    auction = detailUiState,
                                    viewModel = placeBidViewModel,
                                    onBackClick = closeBidScreen,
                                    onBidSuccessful = {
                                        isPlacingBid = false
                                        ProfileModule.invalidateBids()
                                        detailViewModel.loadAuction(auctionId, force = true)
                                        if (socialSelected) socialViewModel.loadFeed()
                                    }
                                )

                            } else if (isEditingAuction) {

                                UpdateAuctionRoute(
                                    auctionId = auctionId,
                                    onBackClick = { isEditingAuction = false },
                                    onAuctionUpdated = {
                                        isEditingAuction = false
                                        ProfileModule.invalidateAuctions()
                                        detailViewModel.loadAuction(auctionId, force = true)
                                        exploreViewModel.loadAuctions()
                                        if (socialSelected) socialViewModel.loadFeed()
                                    }
                                )

                            } else if (showingHistory) {
                                BidHistoryScreen(
                                    uiState = detailUiState,
                                    onBackClick = { showingHistory = false },
                                    onBidderClick = bidderClick,
                                    onBidClick = { isPlacingBid = true },
                                    onRetry = { detailViewModel.loadAuction(auctionId) }
                                )
                            } else {

                                // Detalle normal de la subasta.
                                AuctionDetailScreen(
                                    uiState = detailUiState,
                                    onBackClick = {
                                        back()
                                    },
                                    onFavoriteClick = detailViewModel::onFavoriteClick,
                                    onEditClick = { isEditingAuction = true },
                                    onBidClick = {
                                        isPlacingBid = true
                                    },
                                    onHistoryClick = { showingHistory = true },
                                    // Conecta el popup de notificaciones con el ViewModel.
                                    onNotificationModeChange = detailViewModel::onNotificationModeChange,
                                    onSellerClick = sellerClick,
                                    onBidderClick = bidderClick,
                                    onRetryHistory = { detailViewModel.loadAuction(auctionId) },
                                    onBoostClick = detailViewModel::openBoostDialog,
                                    onCountdownFinished = detailViewModel::onCountdownFinished
                                )
                                boostDialog?.let { dialog ->
                                    BoostAuctionDialog(
                                        balance = dialog.balance,
                                        onConfirm = detailViewModel::confirmBoost,
                                        onDismiss = detailViewModel::dismissBoostDialog,
                                        isLoading = dialog.isLoading,
                                        isSubmitting = dialog.isSubmitting,
                                        errorMessage = dialog.errorMessage
                                    )
                                }
                            }
                        }

                        MainOverlay.OwnProfile -> {
                            Column {
                                AppTopBar(
                                    title = stringResource(R.string.auction_history_my_profile),
                                    navigationIcon = R.drawable.ic_arrow_back,
                                    navigationDescription = stringResource(R.string.common_back),
                                    onNavigationClick = { back() }
                                )
                                ProfileRoute(
                                    onCardClick = onCardClick,
                                    onAuctionClick = { open(MainOverlay.Auction(it)) },
                                    onEditProfileClick = onEditProfileClick,
                                    onWalletClick = onWalletClick,
                                    onAddCardClick = ::startAddCard,
                                    onCreateAuctionClick = ::startCreateAuction,
                                    onExploreAuctionsClick = ::goToExplore
                                )
                            }
                        }

                        is MainOverlay.PublicCard -> {
                            MyCardDetailsRoute(
                                cardId = overlay.id,
                                onBackClick = {
                                    back()
                                },
                                onAuctionClick = {
                                    open(MainOverlay.Auction(it))
                                },
                                onEditCardClick = {},
                                onCreateAuctionClick = {},
                                onDeleteCardClick = {},
                                readOnly = true
                            )
                        }
                    }
                }
            }

        } else if (isCreatingAuction) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                CreateAuctionRoute(
                    onBackClick = {
                        isCreatingAuction = false
                    },
                    onAuctionCreated = {
                        isCreatingAuction = false
                        // Refresca el perfil (subastas y estado de la carta)
                        ProfileModule.invalidateCards()
                        ProfileModule.invalidateAuctions()
                        exploreViewModel.loadAuctions()
                        if (socialSelected) socialViewModel.loadFeed()
                    }
                )
            }

        } else if (isAddingCard) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                AddCardRoute(
                    onBackClick = {
                        isAddingCard = false
                    },
                    onCardCreated = {
                        isAddingCard = false
                        ProfileModule.invalidateCards()
                        exploreViewModel.loadAuctions()
                    }
                )
            }

        } else {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) { page ->
                when (AppPage.entries[page]) {

                    AppPage.EXPLORE -> {
                        ExploreScreen(
                            viewModel = exploreViewModel,
                            onAuctionClick = { auction ->
                                open(
                                    MainOverlay.Auction(auction.id)
                                )
                            }
                        )
                    }

                    AppPage.SOCIAL -> {
                        if (
                            social.loading ||
                            social.error != null
                        ) {
                            SocialLoadState(
                                loading = social.loading,
                                error = social.error,
                                onRetry = socialViewModel::loadFeed
                            )
                        } else {
                            SocialScreen(
                                followingCount = followingCount,
                                followersCount = followersCount,
                                auctions = feed.auctions.map {
                                    it.toUi()
                                },
                                onFollowingClick = {
                                    open(
                                        MainOverlay.Community(
                                            CommunityTab.FOLLOWING
                                        )
                                    )
                                },
                                onFollowersClick = {
                                    open(
                                        MainOverlay.Community(
                                            CommunityTab.FOLLOWERS
                                        )
                                    )
                                },
                                onExploreClick = {
                                    scope.launch {
                                        pagerState.animateScrollToPage(
                                            AppPage.EXPLORE.ordinal
                                        )
                                    }
                                },
                                onAuctionClick = {
                                    open(
                                        MainOverlay.Auction(it.auctionId)
                                    )
                                }
                            )
                        }
                    }

                    AppPage.FAVORITES -> FavoritesScreen(
                        viewModel = favoriteViewModel,
                        onAuctionClick = { auction ->
                            open(MainOverlay.Auction(auction.id))
                        },
                        onExploreClick = {
                            scope.launch {
                                pagerState.animateScrollToPage(AppPage.EXPLORE.ordinal)
                            }
                        }
                    )

                    AppPage.PROFILE -> {
                        saveableHolder.SaveableStateProvider("main-profile") {
                            ProfileRoute(
                                onCardClick = onCardClick,
                                onAuctionClick = { open(MainOverlay.Auction(it)) },
                                onEditProfileClick = onEditProfileClick,
                                onWalletClick = onWalletClick,
                                onAddCardClick = ::startAddCard,
                                onCreateAuctionClick = ::startCreateAuction,
                                onExploreAuctionsClick = ::goToExplore
                            )
                        }
                    }
                }
            }
        }

    }

    if (showCreateActions) {
        CreateActionBottomSheet(
            onDismiss = {
                showCreateActions = false
            },
            onCreateAuction = {
                showCreateActions = false
                isCreatingAuction = true
            },
            onAddCard = {
                showCreateActions = false
                isAddingCard = true
            }
        )
    }

    pendingUnfollow?.let { collector ->
        ConfirmationDialog(
            title = stringResource(R.string.social_unfollow_title),
            message = stringResource(
                R.string.social_unfollow_message,
                collector.username
            ),
            confirmText = stringResource(R.string.social_unfollow),
            cancelText = stringResource(R.string.social_cancel),
            onConfirm = {
                pendingUnfollow = null

                socialViewModel.setFollowing(
                    collector.id,
                    false
                )
            },
            onDismiss = {
                pendingUnfollow = null
            }
        )
    }
}