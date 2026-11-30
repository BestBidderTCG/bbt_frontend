package com.gps_g6.bestbiddertcg.feature.social.domain.repository

import com.gps_g6.bestbiddertcg.feature.social.domain.model.PublicCollector
import com.gps_g6.bestbiddertcg.feature.social.domain.model.SocialFeed

interface SocialRepository {
    suspend fun getFeed(): SocialFeed
    suspend fun getCollector(id: String): PublicCollector
    suspend fun setFollowing(id: String, following: Boolean)
}
