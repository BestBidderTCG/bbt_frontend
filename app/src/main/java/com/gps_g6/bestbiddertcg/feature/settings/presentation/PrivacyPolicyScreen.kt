package com.gps_g6.bestbiddertcg.feature.settings.presentation

import androidx.compose.runtime.Composable
import com.gps_g6.bestbiddertcg.R
import com.gps_g6.bestbiddertcg.core.ui.components.LegalDocumentScreen
import com.gps_g6.bestbiddertcg.core.ui.components.LegalSection

@Composable
fun PrivacyPolicyScreen(onBackClick: () -> Unit) {
    LegalDocumentScreen(
        title = R.string.privacy_policy_title,
        version = R.string.privacy_policy_version,
        sections = listOf(
            LegalSection(R.string.privacy_section_1_title, R.string.privacy_section_1_body),
            LegalSection(R.string.privacy_section_2_title, R.string.privacy_section_2_body),
            LegalSection(R.string.privacy_section_3_title, R.string.privacy_section_3_body),
            LegalSection(R.string.privacy_section_4_title, R.string.privacy_section_4_body),
            LegalSection(R.string.privacy_section_5_title, R.string.privacy_section_5_body),
            LegalSection(R.string.privacy_section_6_title, R.string.privacy_section_6_body),
            LegalSection(R.string.privacy_section_7_title, R.string.privacy_section_7_body),
            LegalSection(R.string.privacy_section_8_title, R.string.privacy_section_8_body),
            LegalSection(R.string.privacy_section_9_title, R.string.privacy_section_9_body),
            LegalSection(R.string.privacy_section_10_title, R.string.privacy_section_10_body),
            LegalSection(R.string.privacy_section_11_title, R.string.privacy_section_11_body),
            LegalSection(R.string.privacy_section_12_title, R.string.privacy_section_12_body),
            LegalSection(R.string.privacy_section_13_title, R.string.privacy_section_13_body)
        ),
        onBackClick = onBackClick
    )
}