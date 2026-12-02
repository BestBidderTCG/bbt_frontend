package com.gps_g6.bestbiddertcg.feature.settings.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.gps_g6.bestbiddertcg.R
import com.gps_g6.bestbiddertcg.core.ui.components.AppTopBar
import com.gps_g6.bestbiddertcg.core.ui.theme.*
import com.gps_g6.bestbiddertcg.feature.auth.presentation.components.AuthPasswordField

@Composable
fun ChangePasswordScreen(
    currentPassword: String,
    onCurrentPasswordChange: (String) -> Unit,
    newPassword: String,
    onNewPasswordChange: (String) -> Unit,
    confirmPassword: String,
    onConfirmPasswordChange: (String) -> Unit,
    onSaveClick: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    isSaving: Boolean = false,
    currentPasswordError: Boolean = false,
    newPasswordError: Boolean = false,
    confirmPasswordError: Boolean = false
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Background)
    ) {
        AppTopBar(
            title = stringResource(
                R.string.settings_change_password
            ),
            navigationIcon = R.drawable.ic_arrow_back,
            navigationDescription = stringResource(
                R.string.common_back
            ),
            onNavigationClick = onBackClick
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = AppSpacing.l)
                .padding(top = AppSpacing.xxl)
        ) {
            Text(
                text = stringResource(
                    R.string.settings_change_password_heading
                ),
                style = AppTypography.headlineMedium,
                color = TextPrimary
            )

            Spacer(modifier = Modifier.height(AppSpacing.s))

            Text(
                text = stringResource(
                    R.string.settings_change_password_description
                ),
                style = AppTypography.bodyMedium,
                color = TextSecondary
            )

            Spacer(modifier = Modifier.height(AppSpacing.xxl))

            AuthPasswordField(
                value = currentPassword,
                onValueChange = onCurrentPasswordChange,
                label = stringResource(
                    R.string.settings_current_password
                ),
                placeholder = stringResource(
                    R.string.settings_password_placeholder
                ),
                enabled = !isSaving,
                isError = currentPasswordError
            )

            if (currentPasswordError) {
                Spacer(modifier = Modifier.height(AppSpacing.xs))
                Text(
                    text = stringResource(
                        R.string.settings_current_password_error
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Spacer(modifier = Modifier.height(AppSpacing.l))

            AuthPasswordField(
                value = newPassword,
                onValueChange = onNewPasswordChange,
                label = stringResource(
                    R.string.settings_new_password
                ),
                placeholder = stringResource(
                    R.string.settings_password_placeholder
                ),
                enabled = !isSaving,
                isError = newPasswordError
            )

            if (newPasswordError) {
                Spacer(modifier = Modifier.height(AppSpacing.xs))
                Text(
                    text = stringResource(
                        R.string.settings_new_password_error
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Spacer(modifier = Modifier.height(AppSpacing.l))

            AuthPasswordField(
                value = confirmPassword,
                onValueChange = onConfirmPasswordChange,
                label = stringResource(
                    R.string.settings_confirm_password
                ),
                placeholder = stringResource(
                    R.string.settings_password_placeholder
                ),
                enabled = !isSaving,
                isError = confirmPasswordError
            )

            if (confirmPasswordError) {
                Spacer(modifier = Modifier.height(AppSpacing.xs))
                Text(
                    text = stringResource(
                        R.string.settings_confirm_password_error
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Spacer(modifier = Modifier.height(AppSpacing.xl))

            Button(
                onClick = onSaveClick,
                enabled = !isSaving,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(
                    AppCornerRadius.medium
                ),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Primary,
                    contentColor = Surface
                )
            ) {
                Text(
                    text = stringResource(
                        if (isSaving) {
                            R.string.common_saving
                        } else {
                            R.string.settings_save_password
                        }
                    ),
                    style = AppTypography.labelMedium
                )
            }

            Spacer(modifier = Modifier.height(AppSpacing.xl))
        }
    }
}

@Preview(
    name = "Change Password",
    showBackground = true,
    showSystemUi = true
)
@Composable
private fun ChangePasswordScreenPreview() {
    BestBidderTCGTheme {
        var currentPassword by remember {
            mutableStateOf("")
        }

        var newPassword by remember {
            mutableStateOf("")
        }

        var confirmPassword by remember {
            mutableStateOf("")
        }

        ChangePasswordScreen(
            currentPassword = currentPassword,
            onCurrentPasswordChange = {
                currentPassword = it
            },
            newPassword = newPassword,
            onNewPasswordChange = {
                newPassword = it
            },
            confirmPassword = confirmPassword,
            onConfirmPasswordChange = {
                confirmPassword = it
            },
            onSaveClick = {},
            onBackClick = {}
        )
    }
}