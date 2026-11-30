
package com.gps_g6.bestbiddertcg.core.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.gps_g6.bestbiddertcg.R
import com.gps_g6.bestbiddertcg.core.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateActionBottomSheet(
    onDismiss: () -> Unit,
    onCreateAuction: () -> Unit,
    onAddCard: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(
            skipPartiallyExpanded = true
        ),
        containerColor = Surface,
        shape = RoundedCornerShape(
            topStart = AppSpacing.xl,
            topEnd = AppSpacing.xl
        ),
        dragHandle = {
            BottomSheetDefaults.DragHandle()
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = AppSpacing.l,
                    end = AppSpacing.l,
                    bottom = AppSpacing.xl
                ),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.l)
        ) {
            Text(
                text = "¿Qué quieres hacer?",
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.m)
            ) {
                CreateActionItem(
                    title = "Crear subasta",
                    icon = R.drawable.ic_auction_active,
                    onClick = onCreateAuction,
                    modifier = Modifier.weight(1f)
                )

                CreateActionItem(
                    title = "Añadir carta",
                    icon = R.drawable.ic_add_image,
                    onClick = onAddCard,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun CreateActionItem(
    title: String,
    icon: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .height(98.dp)
            .clickable(onClick = onClick),
        color = Background,
        shape = RoundedCornerShape(AppCornerRadius.medium),
        border = BorderStroke(1.dp, Border)
    ) {
        Column(
            modifier = Modifier.padding(AppSpacing.m),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                painter = painterResource(icon),
                contentDescription = null,
                tint = Primary,
                modifier = Modifier.size(28.dp)
            )

            Spacer(modifier = Modifier.height(AppSpacing.m))

            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                color = TextPrimary,
                maxLines = 1
            )
        }
    }
}
