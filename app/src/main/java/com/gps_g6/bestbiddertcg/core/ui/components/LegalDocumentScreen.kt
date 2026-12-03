package com.gps_g6.bestbiddertcg.core.ui.components

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.gps_g6.bestbiddertcg.R
import com.gps_g6.bestbiddertcg.core.ui.theme.*
import com.gps_g6.bestbiddertcg.core.ui.theme.Surface as AppSurface

data class LegalSection(
    @StringRes val title: Int,
    @StringRes val body: Int
)

@Composable
fun LegalDocumentScreen(
    @StringRes title: Int,
    @StringRes version: Int,
    sections: List<LegalSection>,
    onBackClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .windowInsetsPadding(WindowInsets.displayCutout)
    ) {
        AppTopBar(
            title = stringResource(title),
            navigationIcon = R.drawable.ic_arrow_back,
            navigationDescription = stringResource(R.string.common_back),
            onNavigationClick = onBackClick
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = AppSpacing.l, vertical = AppSpacing.xl)
        ) {
            Text(
                text = stringResource(version),
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )

            Spacer(modifier = Modifier.height(AppSpacing.m))

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Border, RoundedCornerShape(AppCornerRadius.medium)),
                shape = RoundedCornerShape(AppCornerRadius.medium),
                color = AppSurface
            ) {
                Column(modifier = Modifier.padding(AppSpacing.l)) {
                    sections.forEachIndexed { index, section ->
                        if (index > 0) {
                            Spacer(modifier = Modifier.height(AppSpacing.xl))
                        }

                        Text(
                            text = stringResource(section.title),
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary
                        )

                        Spacer(modifier = Modifier.height(AppSpacing.s))

                        Text(
                            text = stringResource(section.body),
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(AppSpacing.xl))
        }
    }
}