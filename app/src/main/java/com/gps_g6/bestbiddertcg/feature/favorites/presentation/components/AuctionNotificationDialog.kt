package com.gps_g6.bestbiddertcg.feature.favorites.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.gps_g6.bestbiddertcg.R
import com.gps_g6.bestbiddertcg.core.ui.theme.AppCornerRadius
import com.gps_g6.bestbiddertcg.core.ui.theme.AppSpacing
import com.gps_g6.bestbiddertcg.core.ui.theme.Primary
import com.gps_g6.bestbiddertcg.core.ui.theme.PrimaryLight
import com.gps_g6.bestbiddertcg.core.ui.theme.Surface as AppSurface
import com.gps_g6.bestbiddertcg.core.ui.theme.TextPrimary
import com.gps_g6.bestbiddertcg.core.ui.theme.TextSecondary
import com.gps_g6.bestbiddertcg.feature.auction.domain.model.NotificationMode

/**
 * Cuadro para elegir qué notificaciones se reciben de una subasta.
 */
@Composable
fun AuctionNotificationDialog(
    cardName: String,
    selected: NotificationMode,
    onDismiss: () -> Unit,
    onSave: (NotificationMode) -> Unit
) {
    var current by remember(selected) { mutableStateOf(selected) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(AppCornerRadius.large),
            color = AppSurface
        ) {
            Column(
                modifier = Modifier.padding(AppSpacing.l),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(AppSpacing.m)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(PrimaryLight, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_bell),
                        contentDescription = null,
                        tint = Color.Unspecified,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Text(
                    text = "Notificaciones",
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary
                )

                Text(
                    text = "Elige qué avisos quieres recibir sobre la subasta de $cardName.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    textAlign = TextAlign.Center
                )

                Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.s)) {
                    NotificationOption(
                        title = stringResource(R.string.auction_notification_none),
                        description = stringResource(R.string.auction_notification_none_description),
                        selected = current == NotificationMode.NONE,
                        onSelect = { current = NotificationMode.NONE }
                    )
                    NotificationOption(
                        title = stringResource(R.string.auction_notification_basic),
                        description = stringResource(R.string.auction_notification_basic_description),
                        selected = current == NotificationMode.BASIC,
                        onSelect = { current = NotificationMode.BASIC }
                    )
                    NotificationOption(
                        title = stringResource(R.string.auction_notification_all),
                        description = stringResource(R.string.auction_notification_all_description),
                        selected = current == NotificationMode.ALL,
                        onSelect = { current = NotificationMode.ALL }
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.m)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                        border = BorderStroke(1.dp, Primary),
                        shape = RoundedCornerShape(AppCornerRadius.medium),
                    ) {
                        Text(stringResource(R.string.common_cancel), color = Primary)
                    }

                    Button(
                        onClick = { onSave(current) },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = Primary),
                        shape = RoundedCornerShape(AppCornerRadius.medium),
                    ) {
                        Text(stringResource(R.string.common_save), color = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
private fun NotificationOption(
    title: String,
    description: String,
    selected: Boolean,
    onSelect: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .selectable(selected = selected, onClick = onSelect, role = Role.RadioButton),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.s)
    ) {
        RadioButton(
            selected = selected,
            onClick = null,
            colors = RadioButtonDefaults.colors(selectedColor = Primary)
        )
        Column {
            Text(title, style = MaterialTheme.typography.labelMedium, color = TextPrimary)
            Text(description, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        }
    }
}