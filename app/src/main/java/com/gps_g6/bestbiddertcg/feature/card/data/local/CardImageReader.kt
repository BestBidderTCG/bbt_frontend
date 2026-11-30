package com.gps_g6.bestbiddertcg.feature.card.data.local

import android.content.ContentResolver
import android.net.Uri
import android.provider.OpenableColumns
import com.gps_g6.bestbiddertcg.feature.card.domain.model.CardImageUpload
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class CardImageReader(
    private val contentResolver: ContentResolver
) {
    suspend fun read(uri: Uri): CardImageUpload = withContext(Dispatchers.IO) {
        val mimeType = contentResolver.getType(uri)
            ?: throw IllegalArgumentException(
                "No se ha podido identificar el formato de la imagen."
            )

        require(mimeType.startsWith("image/")) {
            "El archivo seleccionado no es una imagen."
        }

        val fileName = contentResolver.query(
            uri,
            arrayOf(OpenableColumns.DISPLAY_NAME),
            null,
            null,
            null
        )?.use { cursor ->
            if (cursor.moveToFirst()) {
                cursor.getString(0)
            } else {
                null
            }
        } ?: "carta.jpg"

        val bytes = contentResolver.openInputStream(uri)?.use {
            it.readBytes()
        } ?: throw IllegalArgumentException(
            "No se ha podido leer la imagen seleccionada."
        )

        require(bytes.isNotEmpty()) {
            "La imagen seleccionada está vacía."
        }

        CardImageUpload(
            bytes = bytes,
            fileName = fileName,
            mimeType = mimeType
        )
    }
}
