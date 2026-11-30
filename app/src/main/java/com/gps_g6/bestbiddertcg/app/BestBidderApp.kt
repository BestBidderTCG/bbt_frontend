package com.gps_g6.bestbiddertcg.app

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
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.remember
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import com.gps_g6.bestbiddertcg.feature.auction.presentation.detail.AuctionDetailViewModel
import com.gps_g6.bestbiddertcg.feature.auction.presentation.detail.AuctionDetailViewModelFactory
import com.gps_g6.bestbiddertcg.feature.profile.di.ProfileModule
import com.gps_g6.bestbiddertcg.feature.auction.presentation.detail.AuctionDetailScreen
import com.gps_g6.bestbiddertcg.core.ui.components.BottomNavigationBar
import com.gps_g6.bestbiddertcg.core.ui.components.MainTopBar
import com.gps_g6.bestbiddertcg.feature.auction.data.AuctionModule
import com.gps_g6.bestbiddertcg.feature.auction.domain.model.AuctionSummary
import com.gps_g6.bestbiddertcg.feature.auction.presentation.bid.PlaceBidRoute
import com.gps_g6.bestbiddertcg.feature.auction.presentation.bid.PlaceBidViewModel
import com.gps_g6.bestbiddertcg.feature.auction.presentation.bid.PlaceBidViewModelFactory
import com.gps_g6.bestbiddertcg.feature.auction.presentation.create.CreateAuctionRoute
import com.gps_g6.bestbiddertcg.feature.auction.presentation.detail.AuctionDetailScreen
import com.gps_g6.bestbiddertcg.feature.auction.presentation.detail.AuctionDetailViewModel
import com.gps_g6.bestbiddertcg.feature.auction.presentation.detail.AuctionDetailViewModelFactory
import com.gps_g6.bestbiddertcg.feature.explore.presentation.ExploreScreen
import com.gps_g6.bestbiddertcg.feature.explore.presentation.ExploreViewModel
import com.gps_g6.bestbiddertcg.feature.explore.presentation.ExploreViewModelFactory
import com.gps_g6.bestbiddertcg.feature.favorites.presentation.FavoritesScreen
import com.gps_g6.bestbiddertcg.feature.profile.di.ProfileModule
import com.gps_g6.bestbiddertcg.feature.profile.presentation.ProfileRoute
import com.gps_g6.bestbiddertcg.feature.social.presentation.*
import com.gps_g6.bestbiddertcg.feature.social.di.SocialModule
import com.gps_g6.bestbiddertcg.feature.social.presentation.components.SocialLoadState
import com.gps_g6.bestbiddertcg.core.ui.components.AppTopBar
import com.gps_g6.bestbiddertcg.feature.card.presentation.details.MyCardDetailsRoute
import com.gps_g6.bestbiddertcg.core.ui.components.ConfirmationDialog
import com.gps_g6.bestbiddertcg.R
import kotlinx.coroutines.launch

private sealed interface MainOverlay {
    data class Community(val tab: CommunityTab) : MainOverlay
    data class Collector(val user: CollectorUiModel) : MainOverlay
    data class Auction(val id: String) : MainOverlay
    data class PublicCard(val id: String) : MainOverlay
}

/**
 * Página principal de la aplicación.
 */
@Composable
fun BestBidderApp(
    onNotificationsClick: () -> Unit = {},
    onSettingsClick: () -> Unit = {},
    onCardClick: (String) -> Unit = {}
) {
    val pagerState = rememberPagerState(
        initialPage = AppPage.EXPLORE.ordinal,
        pageCount = { AppPage.entries.size }
    )
    val scope = rememberCoroutineScope()

    var isCreatingAuction by rememberSaveable {
        mutableStateOf(false)
    }

    var isPlacingBid by rememberSaveable {
        mutableStateOf(false)
    }

    var selectedAuction by remember {
        mutableStateOf<AuctionSummary?>(null)
    // Gestiona la navegación de Social
    var overlays by remember { mutableStateOf<List<MainOverlay>>(emptyList()) }
    val overlay = overlays.lastOrNull()
    val saveableHolder = rememberSaveableStateHolder()
    var pendingUnfollow by remember { mutableStateOf<CollectorUiModel?>(null) }

    fun open(destination: MainOverlay) {
        overlays = overlays + destination
    }

    fun back() {
        saveableHolder.removeState("overlay-${overlays.size}")
        overlays = overlays.dropLast(1)
    }

    val currentPage = AppPage.entries[pagerState.currentPage]
    val topBarTitle = stringResource(currentPage.titleRes)

    // Gestiona el estado de la pantalla Explore.
    val exploreViewModel: ExploreViewModel = viewModel(
        factory = ExploreViewModelFactory(AuctionModule.auctionRepository)
    )

    val socialViewModel: SocialViewModel = viewModel(
        factory = SocialViewModelFactory(SocialModule.repository)
    )
    val social by socialViewModel.uiState.collectAsState()
    val feed = social.feed
    val followingIds = feed.following.map { it.id }.toSet()
    val followerIds = feed.followers.map { it.id }.toSet()
    val followingCount = feed.stats.followingCount.coerceIn(0L, Int.MAX_VALUE.toLong()).toInt()
    val followersCount = feed.stats.followersCount.coerceIn(0L, Int.MAX_VALUE.toLong()).toInt()
    val snackbar = remember { SnackbarHostState() }

    val community = overlay is MainOverlay.Community
    val socialRoot = overlay == null && currentPage == AppPage.SOCIAL && !isCreatingAuction
    LaunchedEffect(community, socialRoot) {
        if (community || socialRoot) socialViewModel.loadFeed()
    }

    LaunchedEffect(social.actionError) {
        social.actionError?.let {
            snackbar.showSnackbar(it)
            socialViewModel.clearActionError()
        }
    }

    BackHandler(enabled = overlay != null) {
        back()
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbar) },
        topBar = {
            if (!isCreatingAuction && !isPlacingBid && selectedAuction == null) {
            if (!isCreatingAuction && overlay == null) {
                MainTopBar(
                    title = topBarTitle,
                    onNotificationsClick = onNotificationsClick,
                    onSettingsClick = onSettingsClick
                )
            }
        },
        bottomBar = {
            if (!isCreatingAuction && !isPlacingBid && selectedAuction == null) {
            if (!isCreatingAuction && overlay == null) {
                BottomNavigationBar(
                    selectedPage = AppPage.entries[pagerState.currentPage],
                    onPageSelected = { page ->
                        scope.launch {
                            pagerState.animateScrollToPage(page.ordinal)
                        }
                    },
                    onAddClick = {
                        isCreatingAuction = true
                    }
                )
            }
        }
    ) { innerPadding ->
        if (selectedAuction != null) {
            val auction = selectedAuction!!
        if (overlay != null) {
            Box(Modifier.fillMaxSize().padding(innerPadding)) {
                saveableHolder.SaveableStateProvider("overlay-${overlays.size}") {
                    when (overlay) {
                        is MainOverlay.Community -> CommunityScreen(
                            selectedTab = overlay.tab,
                            onTabSelected = {
                                overlays = overlays.dropLast(1) + MainOverlay.Community(it)
                            },
                            followingIds = followingIds,
                            followerIds = followerIds,
                            onBackClick = { back() },
                            onCollectorClick = { open(MainOverlay.Collector(it)) },
                            onFollowClick = { pendingUnfollow = it },
                            collectors = (feed.following + feed.followers)
                                .distinctBy { it.id }.map { it.toUi() },
                            followingCount = followingCount,
                            followersCount = followersCount,
                            loading = social.loading,
                            error = social.error,
                            followEnabled = !social.changingFollow && !social.loading,
                            onRetry = socialViewModel::loadFeed
                        )

                        is MainOverlay.Collector -> {
                            val id = overlay.user.id
                            LaunchedEffect(id) {
                                socialViewModel.loadCollector(id)
                            }

                            val publicProfile = social.collector?.takeIf { it.id == id }
                            val collectorError = social.collectorError.takeIf { social.collectorId == id }

                            if (publicProfile == null || collectorError != null) {
                                Column {
                                    AppTopBar(
                                        title = overlay.user.username,
                                        navigationIcon = R.drawable.ic_arrow_back,
                                        navigationDescription = stringResource(R.string.common_back),
                                        onNavigationClick = { back() }
                                    )
                                    SocialLoadState(
                                        loading = social.collectorId != id || social.collectorLoading,
                                        error = collectorError,
                                        onRetry = { socialViewModel.loadCollector(id) }
                                    )
                                }
                            } else {
                                val collector = CollectorUiModel(
                                    id, publicProfile.username, publicProfile.avatarNum
                                )
                                CollectorProfileScreen(
                                    collector = collector,
                                    following = publicProfile.stats.following,
                                    onBackClick = { back() },
                                    onFollowClick = {
                                        if (publicProfile.stats.following) {
                                            pendingUnfollow = collector
                                        } else {
                                            socialViewModel.setFollowing(id, true)
                                        }
                                    },
                                    profile = publicProfile.toProfileUi(),
                                    bids = publicProfile.bids.map { it.toUi() },
                                    auctionsUnavailable = publicProfile.auctionsUnavailable,
                                    onRetryAuctions = { socialViewModel.loadCollector(id) },
                                    followEnabled = !social.changingFollow && !social.collectorLoading,
                                    onCardClick = { open(MainOverlay.PublicCard(it.id)) },
                                    onAuctionClick = { open(MainOverlay.Auction(it.auctionId)) }
                                )
                            }
                        }

            val detailViewModel: AuctionDetailViewModel = viewModel(
                key = "auction_detail_${auction.id}",
                factory = AuctionDetailViewModelFactory(
                    getAuctionDetailUseCase = AuctionModule.getAuctionDetailUseCase,
                    profileManager = ProfileModule.profileManager,
                    getAuctionBidHistoryUseCase = AuctionModule.getAuctionBidHistoryUseCase
                )
            )
                        is MainOverlay.Auction -> {
                            val detailViewModel: AuctionDetailViewModel = viewModel(
                                key = "auction_detail_${overlay.id}",
                                factory = AuctionDetailViewModelFactory(
                                    getAuctionDetailUseCase = AuctionModule.getAuctionDetailUseCase,
                                    profileManager = ProfileModule.profileManager
                                )
                            )

                            val detailUiState by detailViewModel.uiState.collectAsState()

                            LaunchedEffect(overlay.id) {
                                detailViewModel.loadAuction(overlay.id)
                            }

                            val sellerClick: (() -> Unit)? = detailUiState.sellerId
                                ?.takeIf {
                                    !detailUiState.isLoading && !detailUiState.isOwner &&
                                            detailUiState.errorMessage == null
                                }?.let { id ->
                                    {
                                        open(MainOverlay.Collector(CollectorUiModel(
                                            id,
                                            detailUiState.sellerName,
                                            detailUiState.sellerAvatar.takeIf { it > 0 }
                                        )))
                                    }
                                }

            if (isPlacingBid) {
                val placeBidViewModel: PlaceBidViewModel = viewModel(
                    key = "place_bid_${auction.id}",
                    factory = PlaceBidViewModelFactory(
                        placeBidUseCase = AuctionModule.placeBidUseCase,
                        getAuctionDetailUseCase = AuctionModule.getAuctionDetailUseCase
                    )
                )

                // Al salir sin pujar se recarga el detalle solo si la subasta ha
                // cambiado (puja superada o subasta finalizada).
                val closeBidScreen: () -> Unit = {
                    val bidState = placeBidViewModel.uiState.value
                    isPlacingBid = false
                    if (bidState.hasOutbid || bidState.isAuctionFinished) {
                        detailViewModel.loadAuction(auction.id)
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
                        detailViewModel.loadAuction(auction.id)
                    }
                )
            } else {
                BackHandler {
                    selectedAuction = null
                }

                AuctionDetailScreen(
                    uiState = detailUiState,
                    onBackClick = {
                        selectedAuction = null
                    },
                    onFavoriteClick = {},
                    onEditClick = {},
                    onBidClick = {
                        isPlacingBid = true
                    },
                    onHistoryClick = {},
                    modifier = Modifier.padding(innerPadding)
                )
            }
                            AuctionDetailScreen(
                                uiState = detailUiState,
                                onBackClick = { back() },
                                onFavoriteClick = {},
                                onEditClick = {},
                                onBidClick = {},
                                onHistoryClick = {},
                                onSellerClick = sellerClick
                            )
                        }

                        is MainOverlay.PublicCard -> MyCardDetailsRoute(
                            cardId = overlay.id,
                            onBackClick = { back() },
                            onAuctionClick = { open(MainOverlay.Auction(it)) },
                            onEditCardClick = {},
                            onCreateAuctionClick = {},
                            onDeleteCardClick = {},
                            readOnly = true
                        )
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
                        exploreViewModel.loadAuctions()
                        socialViewModel.loadFeed()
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
                    AppPage.EXPLORE -> ExploreScreen(
                        viewModel = exploreViewModel,
                        onAuctionClick = { auction ->
                            open(MainOverlay.Auction(auction.id))
                        }
                    )

                    AppPage.SOCIAL -> {
                        if (social.loading || social.error != null) {
                            SocialLoadState(
                                loading = social.loading,
                                error = social.error,
                                onRetry = socialViewModel::loadFeed
                            )
                        } else {
                            SocialScreen(
                                followingCount = followingCount,
                                followersCount = followersCount,
                                auctions = feed.auctions.map { it.toUi() },
                                onFollowingClick = { open(MainOverlay.Community(CommunityTab.FOLLOWING)) },
                                onFollowersClick = { open(MainOverlay.Community(CommunityTab.FOLLOWERS)) },
                                onExploreClick = {
                                    scope.launch {
                                        pagerState.animateScrollToPage(AppPage.EXPLORE.ordinal)
                                    }
                                },
                                onAuctionClick = { open(MainOverlay.Auction(it.auctionId)) }
                            )
                        }
                    }
                    AppPage.FAVORITES -> FavoritesScreen()
                    AppPage.PROFILE -> ProfileRoute(
                        onCardClick = onCardClick
                    )
                }
            }
        }
    }
    pendingUnfollow?.let { collector ->
        ConfirmationDialog(title = stringResource(R.string.social_unfollow_title),
            message = stringResource(R.string.social_unfollow_message, collector.username),
            confirmText = stringResource(R.string.social_unfollow),
            cancelText = stringResource(R.string.social_cancel),
            onConfirm = {
                pendingUnfollow = null
                socialViewModel.setFollowing(collector.id, false)
            },
            onDismiss = { pendingUnfollow = null })
    }
}
