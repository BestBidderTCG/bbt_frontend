package com.gps_g6.bestbiddertcg.feature.social.data

import com.gps_g6.bestbiddertcg.core.network.NetworkModule.resolveImageUrl
import com.gps_g6.bestbiddertcg.feature.auction.domain.model.AuctionStatus
import com.gps_g6.bestbiddertcg.feature.card.domain.model.CardCategory
import com.gps_g6.bestbiddertcg.feature.social.data.remote.SocialApi
import com.gps_g6.bestbiddertcg.feature.social.data.remote.dto.*
import com.gps_g6.bestbiddertcg.feature.social.domain.model.*
import com.gps_g6.bestbiddertcg.feature.social.domain.repository.SocialRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope

class SocialRepositoryImpl(private val api: SocialApi) : SocialRepository {
    override suspend fun getFeed(): SocialFeed = coroutineScope {
        val stats = async { api.myStats().toDomain() }
        val following = async { allPages(api::following) }
        val followers = async { allPages(api::followers) }
        val auctions = async { api.feed().map { dto ->
            SocialAuction(dto.id, dto.id, dto.cardName, resolveImageUrl(dto.cardImage),
                dto.currentBid, AuctionStatus.fromBackend(dto.status), remainingDays = dto.remainingDays, boosted = dto.boosted)
        } }
        SocialFeed(stats.await(), following.await(), followers.await(), auctions.await())
    }

    override suspend fun getCollector(id: String): PublicCollector = coroutineScope {
        val user = async { api.collector(id) }
        val stats = async { api.stats(id).toDomain() }
        val cards = async {
            api.cards(id).map { dto ->
                // Si no categoria rara, se ve en todas
                val category = CardCategory.entries.firstOrNull {
                    it.apiValue.equals(dto.category, ignoreCase = true) ||
                            it.name.equals(dto.category, ignoreCase = true)
                }
                SocialCard(dto.id, dto.name, resolveImageUrl(dto.image), category)
            }
        }
        val auctions = async {
            try {
                api.auctions(id).filterNot { it.status == "CANCELLED" }.map { dto ->
                    val status = AuctionStatus.fromBackend(dto.status)
                    SocialAuction(dto.id, dto.id, dto.cardName, resolveImageUrl(dto.cardImage),
                        if (status == AuctionStatus.UPCOMING) dto.minPrize else dto.currentBid,
                        status, startsAt = dto.startedAt, endsAt = dto.endsAt, winner = dto.winnerUsername, boosted = dto.boosted)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                null
            }
        }
        val bids = async { api.bids(id).filterNot { it.status == "CANCELLED" }.mapIndexed { index, dto ->
            // Una subasta puede aparecer varias veces
            SocialAuction("${dto.auctionId}-$index", dto.auctionId, dto.cardName,
                resolveImageUrl(dto.cardImage), dto.amount, AuctionStatus.fromBackend(dto.status),
                isBid = true, winning = dto.iAmWinning, boosted = dto.boosted)
        } }
        val profile = user.await()
        val publicAuctions = auctions.await()
        PublicCollector(profile.id, profile.username, profile.avatarNum, profile.description,
            stats.await(), cards.await(), publicAuctions.orEmpty(), bids.await(),
            auctionsUnavailable = publicAuctions == null)
    }

    override suspend fun setFollowing(id: String, following: Boolean) {
        if (following) api.follow(id) else api.unfollow(id)
    }

    private suspend fun allPages(fetch: suspend (Int, Int) -> List<FollowListItemDto>): List<SocialCollector> {
        val users = linkedMapOf<String, SocialCollector>()
        var page = 0
        val size = 50
        while (true) {
            val rows = fetch(page, size)
            val before = users.size
            rows.forEach { users[it.id] = SocialCollector(it.id, it.username, it.avatarNum, it.followedByMe) }
            if (rows.size < size || users.size == before) break
            page++
        }
        return users.values.toList()
    }

    private fun FollowStatsDto.toDomain() = SocialStats(followersCount, followingCount, following)
}