package com.gps_g6.bestbiddertcg.feature.profile.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import coil3.compose.AsyncImage
import com.gps_g6.bestbiddertcg.core.network.NetworkModule
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.gps_g6.bestbiddertcg.core.ui.theme.*
import com.gps_g6.bestbiddertcg.feature.profile.presentation.AuctionUiModel
import com.gps_g6.bestbiddertcg.feature.profile.presentation.ProfileSampleData
import com.gps_g6.bestbiddertcg.R
import com.gps_g6.bestbiddertcg.feature.auction.domain.model.AuctionStatus
import com.gps_g6.bestbiddertcg.feature.auction.presentation.BidOutcome
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.gps_g6.bestbiddertcg.feature.auction.presentation.components.AuctionBoostIndicator
import com.gps_g6.bestbiddertcg.feature.auction.presentation.components.AuctionStatusBadge
import com.gps_g6.bestbiddertcg.feature.auction.presentation.components.AuctionDetail

@Composable
fun AuctionCard(
    auction: AuctionUiModel,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {},
    isOwnProfile: Boolean = false
) {
    val bidOutcome = auction.bidOutcome
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(AppCornerRadius.medium),
        colors = CardDefaults.cardColors(
            containerColor = Surface
        ),
        border = BorderStroke(1.dp, Border),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(AppSpacing.m),
            horizontalArrangement = Arrangement.spacedBy(
                AppSpacing.m
            )
        ) {
            AuctionCardImage(auction.cardName, auction.imageUrl)

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(
                    AppSpacing.s
                )
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Text(
                        text = auction.cardName,
                        style = if (bidOutcome != null) AppTypography.bodyLarge.copy(fontWeight = FontWeight.SemiBold)
                        else MaterialTheme.typography.labelMedium,
                        color = TextPrimary,
                        modifier = Modifier.weight(1f)
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(AppSpacing.s)
                    ) {
                        if (auction.boosted) AuctionBoostIndicator(labelRes = null)
                        AuctionStatusBadge(auction.status, pill = bidOutcome != null)
                    }
                }

                if (bidOutcome != null) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = auction.priceLabel ?: stringResource(R.string.profile_bid_amount),
                            style = AppTypography.bodyMedium,
                            color = TextSecondary
                        )
                        Text(
                            text = auction.price,
                            style = AppTypography.bodyLarge.copy(fontSize = 18.sp, fontWeight = FontWeight.SemiBold),
                            color = Primary
                        )
                    }
                    ProfileBidOutcome(bidOutcome, isOwnProfile)
                } else {
                    Text(
                        text = auction.priceLabel ?: when (auction.status) {
                            AuctionStatus.ACTIVE -> stringResource(R.string.auction_current_bid)
                            AuctionStatus.UPCOMING -> stringResource(R.string.auction_starting_price)
                            AuctionStatus.FINISHED -> stringResource(R.string.auction_winning_bid)
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )

                    Text(
                        text = auction.price,
                        style = MaterialTheme.typography.headlineMedium,
                        color = Primary
                    )

                    AuctionDetail(
                        detail = auction.detail,
                        status = auction.status
                    )
                }
            }
        }
    }
}

/** Pujas su propio resultado */
@Composable
private fun ProfileBidOutcome(outcome: BidOutcome, isOwnProfile: Boolean) {
    val (icon, label, color) = when (outcome) {
        BidOutcome.LEADING -> Triple(R.drawable.ic_check, if (isOwnProfile) R.string.profile_bid_you_lead else R.string.profile_bid_leading, Success)
        BidOutcome.OUTBID -> Triple(R.drawable.ic_bid_outbid, R.string.profile_bid_outbid, Error)
        BidOutcome.WON -> Triple(R.drawable.ic_check, if (isOwnProfile) R.string.profile_bid_you_won else R.string.profile_bid_won, Success)
        BidOutcome.LOST -> Triple(R.drawable.ic_bid_lost, R.string.profile_bid_lost, TextSecondary)
        BidOutcome.UNKNOWN -> Triple(R.drawable.ic_info, R.string.profile_bid_unknown, TextSecondary)
    }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs)
    ) {
        Icon(painterResource(icon), null, Modifier.size(16.dp), tint = color)
        Text(stringResource(label), style = AppTypography.bodyMedium, color = color)
    }
}

@Composable
private fun AuctionCardImage(
    name: String,
    imageUrl: String?
) {
    val imageModifier = Modifier.width(84.dp).aspectRatio(0.72f)
        .clip(RoundedCornerShape(AppCornerRadius.small))
    if (imageUrl.isNullOrBlank() || LocalInspectionMode.current) {
        Image(painterResource(R.drawable.sample_piplup), name,
            modifier = imageModifier, contentScale = ContentScale.Fit)
    } else {
        AsyncImage(model = imageUrl, contentDescription = name,
            imageLoader = NetworkModule.imageLoader(LocalContext.current),
            modifier = imageModifier, contentScale = ContentScale.Fit,
            placeholder = painterResource(R.drawable.sample_piplup),
            error = painterResource(R.drawable.sample_piplup))
    }
}

@Preview(showBackground = true)
@Composable
private fun AuctionCardPreview() {
    BestBidderTCGTheme {
        Column(
            modifier = Modifier.padding(AppSpacing.l),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.m)
        ) {
            ProfileSampleData.profile.auctions.forEach { auction ->
                AuctionCard(auction = auction)
            }
        }
    }
}

@Preview(name = "Perfil - estados de puja", showBackground = true, widthDp = 360)
@Composable
private fun ProfileBidCardsPreview() {
    BestBidderTCGTheme {
        Column(
            Modifier.background(Background).padding(AppSpacing.l),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.m)
        ) {
            listOf(BidOutcome.LEADING, BidOutcome.OUTBID, BidOutcome.WON, BidOutcome.LOST).forEachIndexed { index, outcome ->
                AuctionCard(
                    auction = AuctionUiModel(
                        id = "preview-$index", cardName = "Piplup",
                        price = listOf("45,00 €", "32,00 €", "45,00 €", "15,00 €")[index],
                        status = if (index < 2) AuctionStatus.ACTIVE else AuctionStatus.FINISHED,
                        detail = "", priceLabel = stringResource(R.string.profile_bid_latest),
                        bidOutcome = outcome
                    )
                )
            }
        }
    }
}