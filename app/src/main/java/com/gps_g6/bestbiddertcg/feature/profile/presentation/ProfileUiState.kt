package com.gps_g6.bestbiddertcg.feature.profile.presentation

data class ProfileUiState(
    val username: String = "",
    val email: String = "",
    val description: String? = null,
    val avatarNum: Int? = null,

    val cardsCount: Int = 0,
    val auctionsCount: Int = 0,
    val bidsCount: Int = 0,
    val collection: List<CollectionCardUiModel> = emptyList(),
    val isLoadingCards: Boolean = false,
    val cardsError: ProfileCardsError? = null,
    val auctions: List<AuctionUiModel> = emptyList(),

    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
    val isSaved: Boolean = false,
    val bids: List<AuctionUiModel> = emptyList(),
    val isLoadingAuctions: Boolean = false,
    val isLoadingBids: Boolean = false,
    val auctionsLoadError: Boolean = false,
    val bidsLoadError: Boolean = false
)

data class CollectionCardUiModel(
    val id: String,
    val name: String,
    val imageUrl: String? = null
)

typealias AuctionUiModel = com.gps_g6.bestbiddertcg.feature.auction.presentation.AuctionUiModel

enum class ProfileTab {
    COLLECTION,
    AUCTIONS,
    BIDS
}
