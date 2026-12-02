package com.gps_g6.bestbiddertcg.feature.social.presentation

import com.gps_g6.bestbiddertcg.feature.auction.presentation.AuctionUiModel
import com.gps_g6.bestbiddertcg.feature.auction.presentation.toActivityUi
import com.gps_g6.bestbiddertcg.feature.profile.presentation.CollectionCardUiModel
import com.gps_g6.bestbiddertcg.feature.profile.presentation.ProfileUiState
import com.gps_g6.bestbiddertcg.feature.social.domain.model.*

fun SocialCollector.toUi() = CollectorUiModel(id, username, avatarNum)

fun PublicCollector.toProfileUi() = ProfileUiState(
    username = username, avatarNum = avatarNum, description = description,
    cardsCount = cards.size, auctionsCount = auctions.size, bidsCount = bids.size,
    collection = cards.map { CollectionCardUiModel(it.id, it.name, it.imageUrl, it.category) },
    auctions = auctions.map { it.toUi() }
)

fun SocialAuction.toUi(): AuctionUiModel = toActivityUi()
