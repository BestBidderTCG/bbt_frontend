package com.gps_g6.bestbiddertcg.feature.auth.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.ClickableText
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.gps_g6.bestbiddertcg.R
import com.gps_g6.bestbiddertcg.core.ui.components.AppTopBar
import com.gps_g6.bestbiddertcg.core.ui.theme.*
import com.gps_g6.bestbiddertcg.feature.auth.presentation.components.AuthPasswordField

@Composable
fun RegisterScreen(
    email: String,
    onEmailChange: (String) -> Unit,
    password: String,
    onPasswordChange: (String) -> Unit,
    confirmPassword: String,
    onConfirmPasswordChange: (String) -> Unit,
    onContinueClick: () -> Unit,
    onLoginClick: () -> Unit,
    onBackClick: () -> Unit,
    emailError: Boolean = false,
    passwordError: Boolean = false,
    confirmPasswordError: Boolean = false,
    emailAvailabilityError: String? = null,
    isCheckingAvailability: Boolean = false,
    termsAccepted: Boolean = false,
    termsError: Boolean = false,
    onTermsAcceptedChange: (Boolean) -> Unit = {},
    onTermsClick: () -> Unit = {},
    onPrivacyClick: () -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .windowInsetsPadding(WindowInsets.displayCutout)
    ) {
        // Fixed top bar
        AppTopBar(
            title = stringResource(R.string.auth_create_account),
            navigationIcon = R.drawable.ic_arrow_back,
            navigationDescription = stringResource(R.string.common_back),
            onNavigationClick = onBackClick
        )

        // Scrollable form
        Column(
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = AppSpacing.xl)
        ) {
            Spacer(
                modifier = Modifier.height(
                    AppSpacing.xxl + AppSpacing.xxl + AppSpacing.l
                )
            )

            // Main heading
            Text(
                text = stringResource(R.string.register_greeting),
                style = MaterialTheme.typography.headlineMedium,
                color = TextPrimary
            )

            Spacer(modifier = Modifier.height(AppSpacing.s))

            Text(
                text = stringResource(R.string.register_description),
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )

            Spacer(modifier = Modifier.height(AppSpacing.xxl))

            // Email
            Text(
                text = stringResource(R.string.auth_email_label),
                style = MaterialTheme.typography.labelMedium,
                color = TextPrimary
            )

            Spacer(modifier = Modifier.height(AppSpacing.s))

            OutlinedTextField(
                value = email,
                onValueChange = onEmailChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                placeholder = {
                    Text(
                        text = stringResource(R.string.auth_email_label),
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                },
                textStyle = MaterialTheme.typography.bodyMedium.copy(
                    color = TextPrimary
                ),
                singleLine = true,
                isError = emailError || emailAvailabilityError != null,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email
                ),
                shape = RoundedCornerShape(AppCornerRadius.medium),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Primary,
                    unfocusedBorderColor = Border,
                    cursorColor = Primary,
                    focusedContainerColor = Surface,
                    unfocusedContainerColor = Surface
                )
            )

            if (emailError) {
                Spacer(modifier = Modifier.height(AppSpacing.xs))

                Text(
                    text = stringResource(R.string.register_email_error),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }

            if (emailAvailabilityError != null) {
                Spacer(modifier = Modifier.height(AppSpacing.xs))

                Text(
                    text = emailAvailabilityError,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Spacer(modifier = Modifier.height(AppSpacing.l))

            // Password
            AuthPasswordField(
                value = password,
                onValueChange = onPasswordChange,
                label = stringResource(R.string.auth_password_label),
                placeholder = stringResource(R.string.register_password_hint)
            )

            if (passwordError) {
                Spacer(modifier = Modifier.height(AppSpacing.xs))

                Text(
                    text = stringResource(R.string.register_password_error),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Spacer(modifier = Modifier.height(AppSpacing.l))

            // Confirm password
            AuthPasswordField(
                value = confirmPassword,
                onValueChange = onConfirmPasswordChange,
                label = stringResource(R.string.register_confirm_password),
                placeholder = stringResource(R.string.register_confirm_hint)
            )

            if (confirmPasswordError) {
                Spacer(modifier = Modifier.height(AppSpacing.xs))

                Text(
                    text = stringResource(
                        R.string.register_confirm_password_error
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Spacer(modifier = Modifier.height(AppSpacing.xxl))

            // Terms and conditions
            val termsText = stringResource(R.string.register_accept_terms)
            val termsLink = stringResource(R.string.register_terms_link)

            val annotatedTerms = buildAnnotatedString {
                val start = termsText.indexOf(termsLink)

                if (start >= 0) {
                    append(termsText.substring(0, start))

                    pushStringAnnotation(
                        tag = "TERMS",
                        annotation = "terms"
                    )

                    withStyle(
                        SpanStyle(
                            color = Primary,
                            textDecoration = TextDecoration.Underline
                        )
                    ) {
                        append(termsLink)
                    }

                    pop()

                    append(termsText.substring(start + termsLink.length))
                } else {
                    append(termsText)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs)
            ) {
                Checkbox(
                    checked = termsAccepted,
                    onCheckedChange = onTermsAcceptedChange,
                    colors = CheckboxDefaults.colors(
                        checkedColor = Primary,
                        uncheckedColor = TextSecondary
                    )
                )

                ClickableText(
                    text = annotatedTerms,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = TextPrimary
                    ),
                    onClick = { offset ->
                        annotatedTerms
                            .getStringAnnotations(
                                tag = "TERMS",
                                start = offset,
                                end = offset
                            )
                            .firstOrNull()
                            ?.let { onTermsClick() }
                    }
                )
            }

            if (termsError) {
                Spacer(modifier = Modifier.height(AppSpacing.xs))

                Text(
                    text = stringResource(R.string.register_terms_required),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Spacer(modifier = Modifier.height(AppSpacing.m))

            // Política de privacidad
            val privacyText = stringResource(R.string.register_privacy_info)
            val privacyLink = stringResource(R.string.settings_privacy_policy)

            val annotatedPrivacy = buildAnnotatedString {
                val start = privacyText.indexOf(privacyLink)

                if (start >= 0) {
                    append(privacyText.substring(0, start))

                    pushStringAnnotation(
                        tag = "PRIVACY",
                        annotation = "privacy"
                    )

                    withStyle(
                        SpanStyle(
                            color = Primary,
                            textDecoration = TextDecoration.Underline
                        )
                    ) {
                        append(privacyLink)
                    }

                    pop()

                    append(privacyText.substring(start + privacyLink.length))
                } else {
                    append(privacyText)
                }
            }

            ClickableText(
                text = annotatedPrivacy,
                modifier = Modifier.fillMaxWidth(),
                style = MaterialTheme.typography.bodySmall.copy(
                    color = TextSecondary
                ),
                onClick = { offset ->
                    annotatedPrivacy
                        .getStringAnnotations(
                            tag = "PRIVACY",
                            start = offset,
                            end = offset
                        )
                        .firstOrNull()
                        ?.let { onPrivacyClick() }
                }
            )

            Spacer(modifier = Modifier.height(AppSpacing.xxl))

            // Continue
            Button(
                onClick = onContinueClick,
                enabled = !isCheckingAvailability,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(AppCornerRadius.medium),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                if (isCheckingAvailability) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text(
                        text = stringResource(R.string.common_continue),
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }

            Spacer(modifier = Modifier.height(AppSpacing.m))

            // Login link
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.auth_existing_account),
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )

                Spacer(modifier = Modifier.width(AppSpacing.xs))

                TextButton(
                    onClick = onLoginClick,
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Text(
                        text = stringResource(R.string.auth_login_link),
                        style = MaterialTheme.typography.labelMedium,
                        color = Primary
                    )
                }
            }

            Spacer(modifier = Modifier.height(AppSpacing.xl))
        }
    }
}

@Preview(
    name = "Register Screen",
    showBackground = true,
    showSystemUi = true
)
@Composable
private fun RegisterScreenPreview() {
    BestBidderTCGTheme {
        RegisterScreen(
            email = "",
            onEmailChange = {},
            password = "",
            onPasswordChange = {},
            confirmPassword = "",
            onConfirmPasswordChange = {},
            onContinueClick = {},
            onLoginClick = {},
            onBackClick = {}
        )
    }
}
