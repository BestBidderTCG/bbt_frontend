package com.gps_g6.bestbiddertcg.feature.profile.presentation.edit.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.gps_g6.bestbiddertcg.R
import com.gps_g6.bestbiddertcg.core.ui.theme.*

@Composable
fun DiscardChangesDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    Dialog(
        onDismissRequest = onDismiss
    ) {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .background(
                    color = Surface,
                    shape = RoundedCornerShape(AppCornerRadius.large)
                )
                .border(
                    width = 1.dp,
                    color = Border,
                    shape = RoundedCornerShape(AppCornerRadius.large)
                )
                .padding(AppSpacing.xl),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(AppSpacing.m)
        ) {
            // Warning icon
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(
                        color = PrimaryLight,
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(R.drawable.ic_warning_red),
                    contentDescription = null,
                    modifier = Modifier.size(22.dp),
                    colorFilter = androidx.compose.ui.graphics.ColorFilter.tint(Primary)
                )
            }

            // Dialog title
            Text(
                text = stringResource(
                    R.string.edit_profile_discard_title
                ),
                style = AppTypography.headlineMedium,
                color = TextPrimary,
                textAlign = TextAlign.Center
            )

            // Dialog message
            Text(
                text = stringResource(
                    R.string.edit_profile_discard_message
                ),
                style = AppTypography.bodyMedium,
                color = TextSecondary,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(AppSpacing.xs))

            // Continue editing button
            OutlinedButton(
                onClick = onDismiss,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(AppCornerRadius.medium),
                border = androidx.compose.foundation.BorderStroke(
                    1.dp,
                    Primary
                ),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = Primary
                )
            ) {
                Text(
                    text = stringResource(
                        R.string.edit_profile_discard_cancel
                    ),
                    style = AppTypography.labelMedium
                )
            }

            // Discard changes button
            Button(
                onClick = onConfirm,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(AppCornerRadius.medium),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Primary,
                    contentColor = Surface
                )
            ) {
                Text(
                    text = stringResource(
                        R.string.edit_profile_discard_confirm
                    ),
                    style = AppTypography.labelMedium
                )
            }
        }
    }
}

@Preview(
    name = "Discard Changes Dialog",
    showBackground = true
)
@Composable
private fun DiscardChangesDialogPreview() {
    BestBidderTCGTheme {
        DiscardChangesDialog(
            onConfirm = {},
            onDismiss = {}
        )
    }
}
