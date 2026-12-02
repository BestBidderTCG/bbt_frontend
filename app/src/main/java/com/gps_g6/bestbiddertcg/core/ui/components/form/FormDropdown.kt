package com.gps_g6.bestbiddertcg.core.ui.components.form

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.gps_g6.bestbiddertcg.core.ui.theme.AppCornerRadius
import com.gps_g6.bestbiddertcg.core.ui.theme.AppSpacing
import com.gps_g6.bestbiddertcg.core.ui.theme.Border
import com.gps_g6.bestbiddertcg.core.ui.theme.Error
import com.gps_g6.bestbiddertcg.core.ui.theme.Surface
import com.gps_g6.bestbiddertcg.core.ui.theme.TextPrimary
import com.gps_g6.bestbiddertcg.core.ui.theme.TextSecondary

@Composable
fun DropdownField(
    label: String,
    placeholder: String,
    onClick: () -> Unit = {},
    isError: Boolean = false,
    errorMessage: String? = null,
    isSelected: Boolean = false
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = AppSpacing.m)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = TextPrimary
        )

        Spacer(modifier = Modifier.height(AppSpacing.s))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
                .clip(RoundedCornerShape(AppCornerRadius.large))
                .background(Surface)
                .border(
                    width = 1.dp,
                    color = if (isError) Error else Border,
                    shape = RoundedCornerShape(AppCornerRadius.large)
                )
                .clickable(onClick = onClick)
                .padding(horizontal = AppSpacing.l),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = placeholder,
                style = MaterialTheme.typography.bodyLarge,
                color = if (isSelected) TextPrimary else TextSecondary,
                modifier = Modifier.weight(1f)
            )

            ChevronDown()
        }

        if (isError && errorMessage != null) {
            Spacer(modifier = Modifier.height(AppSpacing.xs))

            Text(
                text = errorMessage,
                style = MaterialTheme.typography.bodySmall,
                color = Error
            )
        }
    }
}

@Composable
fun SearchDropdownField(
    label: String,
    placeholder: String,
    onClick: () -> Unit = {},
    enabled: Boolean = true,
    isSelected: Boolean = false
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = AppSpacing.m)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = TextPrimary
        )

        Spacer(modifier = Modifier.height(AppSpacing.s))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
                .alpha(if (enabled) 1f else 0.5f)
                .clip(RoundedCornerShape(AppCornerRadius.large))
                .background(Surface)
                .border(
                    width = 1.dp,
                    color = Border,
                    shape = RoundedCornerShape(AppCornerRadius.large)
                )
                .clickable(enabled = enabled, onClick = onClick)
                .padding(horizontal = AppSpacing.l),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SearchSymbol()

            Spacer(modifier = Modifier.width(AppSpacing.m))

            Text(
                text = placeholder,
                style = MaterialTheme.typography.bodyLarge,
                color = if (isSelected) TextPrimary else TextSecondary,
                modifier = Modifier.weight(1f)
            )

            ChevronDown()
        }
    }
}

@Composable
private fun SearchSymbol() {
    Canvas(
        modifier = Modifier.size(24.dp)
    ) {
        drawCircle(
            color = TextSecondary,
            radius = size.width * 0.30f,
            center = Offset(
                size.width * 0.42f,
                size.height * 0.42f
            ),
            style = Stroke(width = 2.dp.toPx())
        )

        drawLine(
            color = TextSecondary,
            start = Offset(
                size.width * 0.64f,
                size.height * 0.64f
            ),
            end = Offset(
                size.width * 0.90f,
                size.height * 0.90f
            ),
            strokeWidth = 2.dp.toPx()
        )
    }
}

@Composable
private fun ChevronDown() {
    Canvas(
        modifier = Modifier.size(20.dp)
    ) {
        val path = Path().apply {
            moveTo(size.width * 0.2f, size.height * 0.35f)
            lineTo(size.width * 0.5f, size.height * 0.65f)
            lineTo(size.width * 0.8f, size.height * 0.35f)
        }

        drawPath(
            path = path,
            color = TextSecondary,
            style = Stroke(width = 2.dp.toPx())
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun DropdownFieldPreview() {
    DropdownField(
        label = "Colección",
        placeholder = "Selecciona una colección"
    )
}

@Preview(showBackground = true)
@Composable
private fun SearchDropdownFieldPreview() {
    SearchDropdownField(
        label = "Carta",
        placeholder = "Busca una carta"
    )
}