package com.gps_g6.bestbiddertcg.feature.card.presentation.create.components

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.gps_g6.bestbiddertcg.R
import com.gps_g6.bestbiddertcg.core.ui.theme.AppCornerRadius
import com.gps_g6.bestbiddertcg.core.ui.theme.AppSpacing
import com.gps_g6.bestbiddertcg.core.ui.theme.Background
import com.gps_g6.bestbiddertcg.core.ui.theme.Border
import com.gps_g6.bestbiddertcg.core.ui.theme.Error
import com.gps_g6.bestbiddertcg.core.ui.theme.Primary
import com.gps_g6.bestbiddertcg.core.ui.theme.TextPrimary
import com.gps_g6.bestbiddertcg.core.ui.theme.TextSecondary

@Composable
fun CardImagePicker(
    selectedImage: Uri?,
    onImageSelected: (Uri?) -> Unit,
    isError: Boolean = false,
    existingImageUrl: String? = null
) {
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri ->
            // Cancelar el selector no debe borrar una imagen ya seleccionada
            if (uri != null) onImageSelected(uri)
        }
    )
    val openPicker = {
        launcher.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
        )
    }

    val displayedImage: Any? = selectedImage ?: existingImageUrl

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(if (displayedImage == null) 120.dp else 222.dp),
        shape = RoundedCornerShape(AppCornerRadius.medium),
        color = Background,
        border = BorderStroke(
            1.dp,
            if (isError) Error else Border
        )
    ) {
        if (displayedImage == null) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable(onClick = openPicker),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_add_image),
                    contentDescription = null,
                    tint = Primary,
                    modifier = Modifier.size(28.dp)
                )
                Spacer(Modifier.height(AppSpacing.s))
                Text("Añadir imagen", color = TextPrimary)
                Spacer(Modifier.height(AppSpacing.xs))
                Text("Selecciona una imagen de la carta", color = TextSecondary)
            }
        } else {
            Box(modifier = Modifier.fillMaxSize()) {
                AsyncImage(
                    model = displayedImage,
                    contentDescription = "Imagen seleccionada de la carta",
                    modifier = Modifier
                        .fillMaxHeight()
                        .width(160.dp)
                        .align(Alignment.Center),
                    contentScale = ContentScale.Fit
                )

                Column(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(AppSpacing.s),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    IconButton(
                        onClick = openPicker,
                        modifier = Modifier.size(40.dp)
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_add_image),
                            contentDescription = "Cambiar imagen",
                            tint = Primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    if (existingImageUrl == null || selectedImage != null) {
                        IconButton(
                            onClick = { onImageSelected(null) },
                            modifier = Modifier.size(40.dp)
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_delete),
                                contentDescription = "Eliminar imagen seleccionada",
                                tint = Primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}