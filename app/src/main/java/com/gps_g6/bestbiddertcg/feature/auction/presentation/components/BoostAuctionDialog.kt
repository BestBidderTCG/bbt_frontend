package com.gps_g6.bestbiddertcg.feature.auction.presentation.components

import androidx.compose.ui.window.DialogProperties
import com.gps_g6.bestbiddertcg.feature.auction.domain.model.AUCTION_BOOST_COST
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.gps_g6.bestbiddertcg.R
import com.gps_g6.bestbiddertcg.core.ui.format.formatEuro
import com.gps_g6.bestbiddertcg.core.ui.theme.*
import com.gps_g6.bestbiddertcg.core.ui.theme.Surface as AppSurface

@Composable
fun BoostAuctionDialog(
    balance: Double?, onConfirm: () -> Unit, onDismiss: () -> Unit,
    isLoading: Boolean = false, isSubmitting: Boolean = false, errorMessage: String? = null
) {
    Dialog(onDismissRequest = { if (!isSubmitting) onDismiss() },
        properties = DialogProperties(dismissOnBackPress = !isSubmitting, dismissOnClickOutside = !isSubmitting)) {
        BoostAuctionDialogContent(balance, onConfirm, onDismiss, isLoading, isSubmitting, errorMessage)
    }
}

@Composable
internal fun BoostAuctionDialogContent(
    balance: Double?, onConfirm: () -> Unit, onDismiss: () -> Unit,
    isLoading: Boolean = false, isSubmitting: Boolean = false, errorMessage: String? = null
) {
    val sufficient = balance != null && balance.isFinite() && balance >= AUCTION_BOOST_COST
    val canConfirm = sufficient && !isLoading && errorMessage == null
    val shape = RoundedCornerShape(AppCornerRadius.medium)
    androidx.compose.material3.Surface(shape = RoundedCornerShape(AppCornerRadius.large), color = AppSurface) {
        Column(
            Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(AppSpacing.l),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(AppSpacing.m)
        ) {
            Box(Modifier.size(44.dp).background(PrimaryLight, CircleShape), contentAlignment = Alignment.Center) {
                Icon(painterResource(R.drawable.ic_rocket), null, Modifier.size(24.dp), tint = Primary)
            }
            Text(stringResource(R.string.auction_boost_title), style = AppTypography.headlineMedium,
                color = TextPrimary, textAlign = TextAlign.Center)
            Text(stringResource(R.string.auction_boost_description), style = AppTypography.bodySmall,
                color = TextSecondary, textAlign = TextAlign.Center)
            androidx.compose.material3.Surface(shape = shape, color = Background, border = BorderStroke(1.dp, Border)) {
                Column(Modifier.fillMaxWidth().padding(AppSpacing.m), verticalArrangement = Arrangement.spacedBy(AppSpacing.s)) {
                    BoostAmountRow(stringResource(R.string.auction_boost_cost), AUCTION_BOOST_COST, highlighted = true)
                    HorizontalDivider(color = Border)
                    if (isLoading) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp).align(Alignment.CenterHorizontally), color = Primary)
                        Text(stringResource(R.string.auction_boost_loading_balance), style = AppTypography.bodySmall)
                    } else if (balance != null) {
                        BoostAmountRow(stringResource(R.string.auction_boost_balance), balance)
                        if (sufficient) BoostAmountRow(stringResource(R.string.auction_boost_remaining), balance - AUCTION_BOOST_COST, bold = true)
                    }
                }
            }
            if (errorMessage != null || (!isLoading && balance != null && !sufficient)) {
                Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
                    Icon(painterResource(R.drawable.ic_info), null, Modifier.size(16.dp), tint = Error)
                    Text(errorMessage ?: stringResource(R.string.auction_boost_insufficient), color = Error, style = AppTypography.bodySmall)
                }
            }
            if (isSubmitting) {
                CircularProgressIndicator(color = Primary, modifier = Modifier.size(24.dp))
                Text(stringResource(R.string.auction_boost_submitting), style = AppTypography.bodySmall)
            } else if (canConfirm) {
                BoxWithConstraints(Modifier.fillMaxWidth()) {
                    if (maxWidth < 220.dp) {
                        Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.s)) {
                            OutlinedButton(onClick = onDismiss, modifier = Modifier.fillMaxWidth(), shape = shape, border = BorderStroke(1.dp, Primary)) {
                                Text(stringResource(R.string.common_cancel), color = Primary)
                            }
                            Button(onClick = onConfirm, modifier = Modifier.fillMaxWidth(), shape = shape, colors = ButtonDefaults.buttonColors(containerColor = Primary)) {
                                Text(stringResource(R.string.auction_boost_confirm))
                            }
                        }
                    } else {
                        Row(horizontalArrangement = Arrangement.spacedBy(AppSpacing.s)) {
                            OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f).heightIn(min = 48.dp), shape = shape,
                                contentPadding = PaddingValues(horizontal = AppSpacing.s), border = BorderStroke(1.dp, Primary)) {
                                Text(stringResource(R.string.common_cancel), color = Primary)
                            }
                            Button(onClick = onConfirm, modifier = Modifier.weight(1f).heightIn(min = 48.dp), shape = shape,
                                contentPadding = PaddingValues(horizontal = AppSpacing.s), colors = ButtonDefaults.buttonColors(containerColor = Primary)) {
                                Text(stringResource(R.string.auction_boost_confirm))
                            }
                        }
                    }
                }
            } else {
                Button(onClick = onDismiss, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp), shape = shape,
                    colors = ButtonDefaults.buttonColors(containerColor = Primary)) {
                    Text(stringResource(R.string.common_cancel))
                }
            }
        }
    }
}

@Composable
private fun BoostAmountRow(label: String, amount: Double, highlighted: Boolean = false, bold: Boolean = false) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(AppSpacing.s), verticalAlignment = Alignment.CenterVertically) {
        Text(label, modifier = Modifier.weight(1f), color = if (highlighted) TextPrimary else TextSecondary, style = AppTypography.bodySmall)
        Text(formatEuro(amount), color = if (highlighted) Primary else TextPrimary,
            style = AppTypography.bodyMedium, fontWeight = if (highlighted || bold) FontWeight.SemiBold else FontWeight.Normal)
    }
}