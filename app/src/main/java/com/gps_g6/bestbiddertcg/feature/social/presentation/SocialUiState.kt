package com.gps_g6.bestbiddertcg.feature.social.presentation

import com.gps_g6.bestbiddertcg.feature.social.domain.model.PublicCollector
import com.gps_g6.bestbiddertcg.feature.social.domain.model.SocialFeed

data class SocialUiState(
    val feed: SocialFeed = SocialFeed(),
    val loading: Boolean = true,
    val error: String? = null,
    val collectorId: String? = null,
    val collector: PublicCollector? = null,
    val collectorLoading: Boolean = false,
    val collectorError: String? = null,
    val changingFollow: Boolean = false,
    val actionError: String? = null
)
