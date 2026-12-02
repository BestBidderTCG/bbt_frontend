package com.gps_g6.bestbiddertcg.feature.profile.presentation.edit

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.gps_g6.bestbiddertcg.R
import com.gps_g6.bestbiddertcg.core.ui.components.AppTopBar
import com.gps_g6.bestbiddertcg.core.ui.theme.*
import com.gps_g6.bestbiddertcg.feature.card.domain.model.CardCategory
import com.gps_g6.bestbiddertcg.feature.profile.presentation.components.ProfileAvatarImage
import com.gps_g6.bestbiddertcg.feature.profile.presentation.edit.components.DiscardChangesDialog
import androidx.activity.compose.BackHandler
import com.gps_g6.bestbiddertcg.feature.profile.presentation.edit.EditProfileUsernameError

@Composable
fun EditProfileScreen(
    username: String,
    onUsernameChange: (String) -> Unit,
    description: String,
    onDescriptionChange: (String) -> Unit,
    avatarNum: Int?,
    onAvatarClick: () -> Unit,
    selectedPreferences: Set<CardCategory>,
    onPreferenceToggle: (CardCategory) -> Unit,
    onSaveClick: () -> Unit,
    onBackClick: () -> Unit,
    hasUnsavedChanges: Boolean = false,
    isSaving: Boolean = false,
    usernameError: EditProfileUsernameError? = null,
    errorMessage: String? = null,
    modifier: Modifier = Modifier
) {
    var showDiscardDialog by rememberSaveable {
        mutableStateOf(false)
    }

    BackHandler(enabled = hasUnsavedChanges && !isSaving) {
        showDiscardDialog = true
    }

    val preferences = CardCategory.entries

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Background)
    ) {
        AppTopBar(
            title = stringResource(R.string.edit_profile_title),
            navigationIcon = R.drawable.ic_arrow_back,
            navigationDescription = stringResource(R.string.common_back),
            onNavigationClick = {
                if (hasUnsavedChanges) {
                    showDiscardDialog = true
                } else {
                    onBackClick()
                }
            }
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = AppSpacing.l)
        ) {
            Spacer(modifier = Modifier.height(AppSpacing.xl))

            // Profile avatar
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onAvatarClick),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                ProfileAvatarImage(
                    avatarNum = avatarNum,
                    modifier = Modifier.size(88.dp)
                )

                Spacer(modifier = Modifier.height(AppSpacing.m))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Image(
                        painter = painterResource(R.drawable.ic_edit),
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )

                    Text(
                        text = stringResource(
                            R.string.edit_profile_change_avatar
                        ),
                        style = AppTypography.labelMedium,
                        color = Primary
                    )
                }
            }

            Spacer(modifier = Modifier.height(AppSpacing.xl))

            // Profile information
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(AppCornerRadius.large),
                colors = CardDefaults.cardColors(
                    containerColor = Surface
                ),
                border = BorderStroke(1.dp, Border)
            ) {
                Column(
                    modifier = Modifier.padding(AppSpacing.l),
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.m)
                ) {
                    Text(
                        text = stringResource(
                            R.string.edit_profile_information
                        ),
                        style = AppTypography.labelMedium,
                        color = TextPrimary
                    )

                    // Username
                    Column(
                        verticalArrangement = Arrangement.spacedBy(AppSpacing.s)
                    ) {
                        Text(
                            text = stringResource(
                                R.string.edit_profile_username
                            ),
                            style = AppTypography.bodyMedium,
                            color = TextPrimary
                        )

                        OutlinedTextField(
                            value = username,
                            onValueChange = onUsernameChange,
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            isError = usernameError != null,
                            textStyle = AppTypography.bodyMedium,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Text
                            ),
                            placeholder = {
                                Text(
                                    text = stringResource(R.string.edit_profile_username_hint),
                                    style = AppTypography.bodyMedium,
                                    color = TextSecondary
                                )
                            },
                            shape = RoundedCornerShape(AppCornerRadius.medium),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Primary,
                                unfocusedBorderColor = Border,
                                cursorColor = Primary,
                                focusedContainerColor = Surface,
                                unfocusedContainerColor = Surface,
                                errorBorderColor = Error,
                                errorCursorColor = Error
                            )
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            val usernameErrorText = when (usernameError) {
                                EditProfileUsernameError.EMPTY ->
                                    stringResource(R.string.edit_profile_username_error_empty)

                                EditProfileUsernameError.INVALID_FORMAT ->
                                    stringResource(R.string.edit_profile_username_error_invalid)

                                EditProfileUsernameError.TAKEN ->
                                    stringResource(R.string.edit_profile_username_error_taken)

                                null -> stringResource(R.string.edit_profile_username_help)
                            }

                            Text(
                                text = usernameErrorText,
                                modifier = Modifier.weight(1f),
                                style = AppTypography.bodySmall,
                                color = if (usernameError != null) Error else TextSecondary
                            )

                            Spacer(modifier = Modifier.width(AppSpacing.s))

                            Text(
                                text = "${username.length}/50",
                                style = AppTypography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }

                    // Description
                    Column(
                        verticalArrangement = Arrangement.spacedBy(AppSpacing.s)
                    ) {
                        Text(
                            text = stringResource(
                                R.string.edit_profile_description
                            ),
                            style = AppTypography.bodyMedium,
                            color = TextPrimary
                        )

                        OutlinedTextField(
                            value = description,
                            onValueChange = onDescriptionChange,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 104.dp),
                            textStyle = AppTypography.bodyMedium,
                            placeholder = {
                                Text(
                                    text = stringResource(
                                        R.string.edit_profile_description_hint
                                    ),
                                    style = AppTypography.bodyMedium,
                                    color = TextSecondary
                                )
                            },
                            shape = RoundedCornerShape(
                                AppCornerRadius.medium
                            ),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Primary,
                                unfocusedBorderColor = Border,
                                cursorColor = Primary,
                                focusedContainerColor = Surface,
                                unfocusedContainerColor = Surface
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(AppSpacing.l))

            // Collection preferences
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(AppCornerRadius.large),
                colors = CardDefaults.cardColors(
                    containerColor = Surface
                ),
                border = BorderStroke(1.dp, Border)
            ) {
                Column(
                    modifier = Modifier.padding(AppSpacing.l),
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.m)
                ) {
                    Text(
                        text = stringResource(
                            R.string.edit_profile_preferences
                        ),
                        style = AppTypography.labelMedium,
                        color = TextPrimary
                    )

                    Text(
                        text = stringResource(
                            R.string.edit_profile_preferences_description
                        ),
                        style = AppTypography.bodySmall,
                        color = TextSecondary
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(
                            AppSpacing.s,
                            Alignment.CenterHorizontally
                        ),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        preferences.forEach { preference ->
                            PreferenceChip(
                                title = stringResource(preference.labelRes),
                                selected = preference in selectedPreferences,
                                onClick = {
                                    onPreferenceToggle(preference)
                                }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(AppSpacing.xl))
        }

        if (errorMessage != null) {
            Text(
                text = errorMessage,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = AppSpacing.l),
                style = AppTypography.bodySmall,
                color = Error
            )
        }

        // Save button
        Button(
            onClick = onSaveClick,
            enabled = hasUnsavedChanges && !isSaving,
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = AppSpacing.l,
                    vertical = AppSpacing.m
                )
                .height(48.dp),
            shape = RoundedCornerShape(AppCornerRadius.medium),
            colors = ButtonDefaults.buttonColors(
                containerColor = Primary,
                contentColor = Surface
            )
        ) {
            if (isSaving) {
                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        color = Surface,
                        strokeWidth = 2.dp
                    )

                    Spacer(modifier = Modifier.width(AppSpacing.s))

                    Text(
                        text = stringResource(R.string.common_saving),
                        style = AppTypography.labelMedium
                    )
                }
            } else {
                Text(
                    text = stringResource(R.string.edit_profile_save),
                    style = AppTypography.labelMedium
                )
            }
        }
    }

    // Discard changes dialog
    if (showDiscardDialog) {
        DiscardChangesDialog(
            onConfirm = {
                showDiscardDialog = false
                onBackClick()
            },
            onDismiss = {
                showDiscardDialog = false
            }
        )
    }
}

@Composable
private fun PreferenceChip(
    title: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .heightIn(min = 32.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(50),
        color = if (selected) PrimaryLight else Surface,
        border = BorderStroke(
            1.dp,
            if (selected) Primary else Border
        )
    ) {
        Box(
            modifier = Modifier.padding(
                horizontal = 10.dp,
                vertical = 5.dp
            ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = title,
                style = AppTypography.bodyMedium,
                color = if (selected) Primary else TextPrimary,
                textAlign = TextAlign.Center,
                maxLines = 1
            )
        }
    }
}

@Preview(
    name = "Edit Profile",
    showBackground = true,
    showSystemUi = true
)
@Composable
private fun EditProfileScreenPreview() {
    BestBidderTCGTheme {
        var username by remember {
            mutableStateOf("entrenadora_tcg")
        }

        var description by remember {
            mutableStateOf("Amo a Piplup")
        }

        var selectedPreferences by remember {
            mutableStateOf(setOf(CardCategory.POKEMON, CardCategory.RIFTBOUND))
        }

        EditProfileScreen(
            username = username,
            onUsernameChange = {
                username = it
            },
            description = description,
            onDescriptionChange = {
                description = it
            },
            avatarNum = 1,
            onAvatarClick = {},
            selectedPreferences = selectedPreferences,
            onPreferenceToggle = { preference ->
                selectedPreferences = if (preference in selectedPreferences) {
                    selectedPreferences - preference
                } else {
                    selectedPreferences + preference
                }
            },
            onSaveClick = {},
            onBackClick = {},
            hasUnsavedChanges = true
        )
    }
}
