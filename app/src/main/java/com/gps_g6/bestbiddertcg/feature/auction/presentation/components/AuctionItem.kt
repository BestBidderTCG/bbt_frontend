package com.gps_g6.bestbiddertcg.feature.auction.presentation.components

import com.gps_g6.bestbiddertcg.core.ui.format.formatEuro
import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.gps_g6.bestbiddertcg.R
import com.gps_g6.bestbiddertcg.core.network.NetworkModule
import com.gps_g6.bestbiddertcg.core.ui.theme.AppCornerRadius
import com.gps_g6.bestbiddertcg.core.ui.theme.AppSpacing
import com.gps_g6.bestbiddertcg.core.ui.theme.BestBidderTCGTheme
import com.gps_g6.bestbiddertcg.core.ui.theme.Border
import com.gps_g6.bestbiddertcg.core.ui.theme.Primary
import com.gps_g6.bestbiddertcg.core.ui.theme.Surface as AppSurface
import com.gps_g6.bestbiddertcg.core.ui.theme.TextPrimary
import com.gps_g6.bestbiddertcg.core.ui.theme.TextSecondary
import com.gps_g6.bestbiddertcg.feature.auction.domain.model.AuctionStatus
import com.gps_g6.bestbiddertcg.feature.auction.presentation.AuctionUiModel
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.semantics.clearAndSetSemantics

// Representa una subasta con la información de su carta.
@Composable
fun AuctionItem(
    cardName: String,
    cardImage: String?,
    currentBid: Double,
    remainingTime: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {},
    @DrawableRes bellIconRes: Int = R.drawable.ic_bell,
    onBellClick: (() -> Unit)? = null,
    onHeartClick: (() -> Unit)? = null,
    boosted: Boolean = false
) {
    AuctionItemContent(
        cardName = cardName,
        cardImage = cardImage,
        price = formatEuro(currentBid),
        detail = remainingTime,
        status = null,
        modifier = modifier,
        onClick = onClick,
        bellIconRes = bellIconRes,
        onBellClick = onBellClick,
        onHeartClick = onHeartClick,
        boosted = boosted
    )
}

// Variante que recibe una subasta con estado.
@Composable
fun AuctionItem(
    auction: AuctionUiModel,
    modifier: Modifier = Modifier,
    cardImage: String? = auction.imageUrl,
    onClick: () -> Unit = {},
    @DrawableRes bellIconRes: Int = R.drawable.ic_bell,
    onBellClick: (() -> Unit)? = null,
    onHeartClick: (() -> Unit)? = null
) {
    AuctionItemContent(
        cardName = auction.cardName,
        cardImage = cardImage,
        price = auction.price,
        detail = auction.detail,
        status = auction.status,
        modifier = modifier,
        onClick = onClick,
        bellIconRes = bellIconRes,
        onBellClick = onBellClick,
        onHeartClick = onHeartClick,
        boosted = auction.boosted
    )
}

@Composable
private fun AuctionItemContent(
    cardName: String,
    cardImage: String?,
    price: String,
    detail: String,
    status: AuctionStatus?,
    modifier: Modifier,
    onClick: () -> Unit,
    @DrawableRes bellIconRes: Int,
    onBellClick: (() -> Unit)?,
    onHeartClick: (() -> Unit)?,
    boosted: Boolean
) {
    val showStatus = status != null
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(AppCornerRadius.medium),
        color = AppSurface,
        border = BorderStroke(1.dp, Border)
    ) {
        Column(
            modifier = if (showStatus) Modifier.padding(horizontal = AppSpacing.s, vertical = 10.dp)
            else Modifier.padding(AppSpacing.s),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            AuctionBoostIndicator(
                modifier = if (boosted) {
                    Modifier
                } else {
                    Modifier
                        .alpha(0f)
                        .clearAndSetSemantics {}
                },
                labelRes = R.string.auction_boost_featured
            )

            Spacer(modifier = Modifier.height(AppSpacing.s))

            val imageModifier = if (showStatus) {
                Modifier.fillMaxWidth().aspectRatio(140f / 196f)
                    .clip(RoundedCornerShape(AppCornerRadius.small))
            } else Modifier.fillMaxWidth().height(180.dp)

            if (cardImage.isNullOrBlank() || LocalInspectionMode.current) {
                Image(
                    painter = painterResource(R.drawable.sample_piplup),
                    contentDescription = cardName,
                    modifier = imageModifier,
                    contentScale = ContentScale.Fit
                )
            } else {
                AsyncImage(
                    model = cardImage,
                    imageLoader = NetworkModule.imageLoader(LocalContext.current),
                    contentDescription = cardName,
                    modifier = imageModifier,
                    contentScale = ContentScale.Fit,
                    placeholder = painterResource(R.drawable.sample_piplup),
                    error = painterResource(R.drawable.sample_piplup),
                    fallback = painterResource(R.drawable.sample_piplup)
                )
            }

            Spacer(modifier = Modifier.height(AppSpacing.s))

            // Nombre de la carta.
            Text(
                text = cardName,
                color = TextPrimary,
                style = if (showStatus) MaterialTheme.typography.labelMedium.copy(lineHeight = 17.sp)
                else MaterialTheme.typography.titleSmall,
                fontWeight = if (showStatus) FontWeight.SemiBold else FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(if (showStatus) AppSpacing.s else AppSpacing.xs))

            // Indica si se muestra el precio inicial o la puja actual.
            Text(
                text = stringResource(
                    if (status == AuctionStatus.UPCOMING)
                        R.string.auction_starting_price else R.string.auction_current_bid
                ),
                color = TextSecondary,
                style = if (showStatus) MaterialTheme.typography.bodySmall.copy(lineHeight = 15.sp)
                else MaterialTheme.typography.bodySmall
            )

            // Importe correspondiente.
            Text(
                text = price,
                color = Primary,
                style = if (showStatus) MaterialTheme.typography.bodyLarge.copy(lineHeight = 19.sp)
                else MaterialTheme.typography.titleMedium,
                fontWeight = if (showStatus) FontWeight.SemiBold else FontWeight.Bold
            )

            if (status != null) {
                Spacer(modifier = Modifier.height(AppSpacing.s))
                AuctionStatusBadge(status, pill = true)
                Spacer(modifier = Modifier.height(AppSpacing.s))
                AuctionDetail(detail, status, iconSize = 14.dp, singleLine = true)
            } else {
                Spacer(modifier = Modifier.height(AppSpacing.xs))

                // Muestra el tiempo restante de la subasta.
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs)
                ) {
                    Image(
                        painter = painterResource(R.drawable.ic_clock),
                        contentDescription = "Tiempo restante",
                        modifier = Modifier.size(14.dp)
                    )

                    Text(
                        text = detail,
                        color = TextSecondary,
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 1
                    )
                }
            }

            // Fila de acciones: campana (notificaciones) y corazón (favorito).
            if (onBellClick != null && onHeartClick != null) {
                Spacer(modifier = Modifier.height(AppSpacing.s))
                HorizontalDivider(color = Border)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(40.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBellClick,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            painter = painterResource(bellIconRes),
                            contentDescription = "Notificaciones",
                            tint = Color.Unspecified,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    IconButton(
                        onClick = onHeartClick,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_favorites_filled),
                            contentDescription = "Quitar de favoritos",
                            tint = Color.Unspecified,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

// Vista previa de una subasta para comprobar su diseño.
@Preview(showBackground = true)
@Composable
private fun AuctionItemPreview() {
    BestBidderTCGTheme {
        AuctionItem(
            cardName = "Piplup",
            cardImage = "",
            currentBid = 0.67,
            remainingTime = "2 h 35 min",
            modifier = Modifier.padding(AppSpacing.s),
            onBellClick = {},
            onHeartClick = {}
        )
    }
}