package com.gps_g6.bestbiddertcg.feature.settings.presentation

import androidx.compose.runtime.Composable
import com.gps_g6.bestbiddertcg.R
import com.gps_g6.bestbiddertcg.core.ui.components.LegalDocumentScreen
import com.gps_g6.bestbiddertcg.core.ui.components.LegalSection

@Composable
fun TermsAndConditionsScreen(onBackClick: () -> Unit) {
    LegalDocumentScreen(
        title = R.string.terms_title,
        version = R.string.terms_version,
        sections = listOf(
            LegalSection(R.string.terms_section_1_title, R.string.terms_section_1_body),
            LegalSection(R.string.terms_section_2_title, R.string.terms_section_2_body),
            LegalSection(R.string.terms_section_3_title, R.string.terms_section_3_body),
            LegalSection(R.string.terms_section_4_title, R.string.terms_section_4_body),
            LegalSection(R.string.terms_section_5_title, R.string.terms_section_5_body),
            LegalSection(R.string.terms_section_6_title, R.string.terms_section_6_body),
            LegalSection(R.string.terms_section_7_title, R.string.terms_section_7_body),
            LegalSection(R.string.terms_section_8_title, R.string.terms_section_8_body),
            LegalSection(R.string.terms_section_9_title, R.string.terms_section_9_body),
            LegalSection(R.string.terms_section_10_title, R.string.terms_section_10_body),
            LegalSection(R.string.terms_section_11_title, R.string.terms_section_11_body),
            LegalSection(R.string.terms_section_12_title, R.string.terms_section_12_body),
            LegalSection(R.string.terms_section_13_title, R.string.terms_section_13_body),
            LegalSection(R.string.terms_section_14_title, R.string.terms_section_14_body),
            LegalSection(R.string.terms_section_15_title, R.string.terms_section_15_body)
        ),
        onBackClick = onBackClick
    )
}